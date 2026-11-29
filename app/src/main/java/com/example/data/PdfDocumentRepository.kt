package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.util.LruCache
import com.example.model.PdfDocumentInfo
import com.example.model.PdfUploadResult
import com.example.model.PdfValidationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.roundToInt

sealed interface PdfPageRenderResult {
    data class Success(
        val bitmap: Bitmap,
        val pageWidth: Int = bitmap.width,
        val pageHeight: Int = bitmap.height,
    ) : PdfPageRenderResult

    data class Error(val message: String) : PdfPageRenderResult
}

interface PdfDocumentRepository {
    suspend fun validatePdf(uriString: String): PdfValidationResult

    suspend fun renderPage(
        uriString: String,
        pageIndex: Int,
        targetWidthPx: Int,
    ): PdfPageRenderResult

    suspend fun savePdfLocally(
        uriString: String,
        materiId: String,
    ): PdfUploadResult = PdfUploadResult.Error("Penyimpanan PDF lokal belum diimplementasikan.")

    suspend fun exportPdfToUri(
        sourceRef: String,
        destUriString: String,
    ): Result<Unit> = Result.failure(UnsupportedOperationException("Ekspor PDF belum didukung."))

    fun prefetchPages(
        uriString: String,
        pageIndices: List<Int>,
        targetWidthPx: Int,
    ) {
    }
}

object PdfValidationHelper {
    const val MAX_PDF_FILE_SIZE_BYTES = 20L * 1024L * 1024L
    private val PDF_MAGIC = "%PDF-".toByteArray(Charsets.US_ASCII)

    fun isAllowedMimeOrExtension(mimeType: String?, fileName: String): Boolean {
        val normalizedMime = mimeType?.trim()?.lowercase(Locale.ROOT)
        val hasPdfExtension = fileName.trim().lowercase(Locale.ROOT).endsWith(".pdf")
        return when {
            normalizedMime == "application/pdf" -> true
            normalizedMime == "application/octet-stream" && hasPdfExtension -> true
            normalizedMime == null && hasPdfExtension -> true
            else -> false
        }
    }

    fun hasPdfMagicHeader(headerBytes: ByteArray): Boolean {
        if (headerBytes.size < PDF_MAGIC.size) return false
        val limit = (headerBytes.size - PDF_MAGIC.size).coerceAtMost(1024)
        for (start in 0..limit) {
            var match = true
            for (offset in PDF_MAGIC.indices) {
                if (headerBytes[start + offset] != PDF_MAGIC[offset]) {
                    match = false
                    break
                }
            }
            if (match) return true
        }
        return false
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale("in", "ID"), "%.2f MB", mb)
            kb >= 1.0 -> String.format(Locale("in", "ID"), "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    fun sanitizeFileName(rawName: String): String {
        val cleaned = rawName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .trim()
            .ifBlank { "Materi.pdf" }
        return if (cleaned.lowercase(Locale.ROOT).endsWith(".pdf")) cleaned else "$cleaned.pdf"
    }

    fun deriveDefaultTitle(fileName: String): String {
        return fileName
            .substringAfterLast('/')
            .substringBeforeLast('.')
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { "Materi Dokumen PDF" }
    }

    fun computeSha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }

    fun buildDeduplicatedFileName(sha256Hex: String): String {
        val prefix = sha256Hex.take(16).ifBlank { "doc" }
        return "pdf_$prefix.pdf"
    }
}

/**
 * Cache halaman PDF berbasis memori dengan kapasitas terbatas agar aman untuk perangkat RAM rendah.
 * Catatan: tidak memanggil bitmap.recycle() saat evict agar aman bila Compose masih menggambar frame aktif.
 */
object PdfPageCache {
    private val maxCacheBytes: Int by lazy {
        val maxRuntimeKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt().coerceAtLeast(16 * 1024)
        val cacheKb = (maxRuntimeKb / 16).coerceIn(6 * 1024, 24 * 1024)
        cacheKb * 1024
    }

    private val cache: LruCache<String, Bitmap> by lazy {
        object : LruCache<String, Bitmap>(maxCacheBytes) {
            override fun sizeOf(key: String, value: Bitmap): Int {
                return value.allocationByteCount.coerceAtLeast(1)
            }
        }
    }

    fun buildKey(reference: String, pageIndex: Int, bucketWidthPx: Int): String {
        return "$reference#$pageIndex#$bucketWidthPx"
    }

    fun normalizeWidthBucket(targetWidthPx: Int): Int {
        val clamped = targetWidthPx.coerceIn(480, 1280)
        return ((clamped + 119) / 120) * 120
    }

    fun get(key: String): Bitmap? = cache.get(key)?.takeIf { !it.isRecycled }

    fun put(key: String, bitmap: Bitmap) {
        if (!bitmap.isRecycled) {
            cache.put(key, bitmap)
        }
    }

    fun clear() {
        cache.evictAll()
    }
}

class AndroidPdfDocumentRepository(
    context: Context,
) : PdfDocumentRepository {

    private val appContext = context.applicationContext
    private val renderMutex = Mutex()
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val pdfStorageDir: File
        get() = File(appContext.filesDir, "pelajaria_pdfs").apply {
            if (!exists()) mkdirs()
        }

    override suspend fun validatePdf(uriString: String): PdfValidationResult = withContext(Dispatchers.IO) {
        if (uriString.isBlank()) {
            return@withContext PdfValidationResult.Invalid("Lokasi file PDF tidak valid.")
        }

        val localFile = resolveLocalFile(uriString)
        if (localFile != null) {
            return@withContext validateLocalFile(uriString, localFile)
        }

        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            ?: return@withContext PdfValidationResult.Invalid("Format URI dokumen tidak valid.")

        val contentResolver = appContext.contentResolver
        val metadata = readDocumentMetadata(uri)
        val mimeType = runCatching { contentResolver.getType(uri) }.getOrNull()

        if (!PdfValidationHelper.isAllowedMimeOrExtension(mimeType, metadata.first)) {
            return@withContext PdfValidationResult.Invalid(
                "Hanya dokumen PDF (.pdf) yang didukung. File yang dipilih bukan PDF.",
            )
        }

        if (metadata.second > PdfValidationHelper.MAX_PDF_FILE_SIZE_BYTES) {
            return@withContext PdfValidationResult.Invalid(
                "Ukuran PDF melebihi batas maksimal 20 MB.",
            )
        }

        val headerValid = runCatching {
            contentResolver.openInputStream(uri)?.use { stream ->
                readAndCheckMagicHeader(stream)
            } ?: false
        }.getOrElse { false }

        if (!headerValid) {
            return@withContext PdfValidationResult.Invalid(
                "File bukan dokumen PDF yang valid atau tidak dapat dibaca.",
            )
        }

        return@withContext try {
            val descriptor = contentResolver.openFileDescriptor(uri, "r")
                ?: return@withContext PdfValidationResult.Invalid("Dokumen PDF gagal dibuka.")

            descriptor.use { pfd ->
                val resolvedSize = if (metadata.second > 0L) {
                    metadata.second
                } else {
                    pfd.statSize.coerceAtLeast(0L)
                }
                if (resolvedSize > PdfValidationHelper.MAX_PDF_FILE_SIZE_BYTES) {
                    return@withContext PdfValidationResult.Invalid(
                        "Ukuran PDF melebihi batas maksimal 20 MB.",
                    )
                }
                inspectWithPdfRenderer(
                    pfd = pfd,
                    uriString = uriString,
                    fileName = metadata.first,
                    fileSizeBytes = resolvedSize,
                    mimeType = mimeType ?: "application/pdf",
                    localFilePath = null,
                )
            }
        } catch (_: SecurityException) {
            PdfValidationResult.Invalid(
                "Dokumen PDF dilindungi kata sandi atau izin akses file ditolak.",
            )
        } catch (_: IOException) {
            PdfValidationResult.Invalid(
                "Dokumen PDF rusak atau tidak dapat dibaca.",
            )
        } catch (_: Exception) {
            PdfValidationResult.Invalid(
                "Gagal membuka dokumen PDF. Pastikan file tidak rusak.",
            )
        }
    }

    override suspend fun savePdfLocally(
        uriString: String,
        materiId: String,
    ): PdfUploadResult = withContext(Dispatchers.IO) {
        val validation = validatePdf(uriString)
        if (validation is PdfValidationResult.Invalid) {
            return@withContext PdfUploadResult.Error(validation.message)
        }
        val baseDoc = (validation as PdfValidationResult.Valid).document

        val tempFile = File(pdfStorageDir, "tmp_${materiId}_${System.currentTimeMillis()}.pdf")
        return@withContext try {
            val digest = MessageDigest.getInstance("SHA-256")
            var totalBytes = 0L

            openSourceInputStream(uriString)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > PdfValidationHelper.MAX_PDF_FILE_SIZE_BYTES) {
                            throw IllegalArgumentException("Ukuran file PDF melebihi batas maksimal 20 MB.")
                        }
                        digest.update(buffer, 0, read)
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: run {
                return@withContext PdfUploadResult.Error("File PDF sumber tidak dapat dibaca.")
            }

            val sha256Hex = digest.digest().joinToString("") { "%02x".format(it) }
            val targetFile = File(pdfStorageDir, PdfValidationHelper.buildDeduplicatedFileName(sha256Hex))
            if (targetFile.exists() && targetFile.length() == totalBytes) {
                tempFile.delete()
            } else {
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
            }

            PdfUploadResult.Success(
                baseDoc.copy(
                    fileName = PdfValidationHelper.sanitizeFileName(baseDoc.fileName),
                    fileSizeBytes = totalBytes.coerceAtLeast(baseDoc.fileSizeBytes),
                    localFilePath = targetFile.absolutePath,
                    fileHash = sha256Hex,
                ),
            )
        } catch (e: IllegalArgumentException) {
            tempFile.delete()
            PdfUploadResult.Error(e.message ?: "Ukuran file PDF terlalu besar.")
        } catch (_: SecurityException) {
            tempFile.delete()
            PdfUploadResult.Error("Izin membaca file PDF ditolak oleh sistem.")
        } catch (_: IOException) {
            tempFile.delete()
            PdfUploadResult.Error("Gagal menyimpan file PDF ke penyimpanan lokal aplikasi.")
        } catch (_: Exception) {
            tempFile.delete()
            PdfUploadResult.Error("Terjadi kendala saat menyiapkan dokumen PDF.")
        }
    }

    override suspend fun exportPdfToUri(
        sourceRef: String,
        destUriString: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val destUri = Uri.parse(destUriString)
            val input = openSourceInputStream(sourceRef)
                ?: throw IOException("File PDF sumber tidak ditemukan.")
            val output = appContext.contentResolver.openOutputStream(destUri)
                ?: throw IOException("Lokasi tujuan tidak dapat ditulis.")
            input.use { inStream ->
                output.use { outStream ->
                    inStream.copyTo(outStream, bufferSize = 16 * 1024)
                    outStream.flush()
                }
            }
        }
    }

    override suspend fun renderPage(
        uriString: String,
        pageIndex: Int,
        targetWidthPx: Int,
    ): PdfPageRenderResult = withContext(Dispatchers.IO) {
        val bucketWidth = PdfPageCache.normalizeWidthBucket(targetWidthPx)
        val cacheKey = PdfPageCache.buildKey(uriString, pageIndex, bucketWidth)
        PdfPageCache.get(cacheKey)?.let { cached ->
            return@withContext PdfPageRenderResult.Success(
                bitmap = cached,
                pageWidth = cached.width,
                pageHeight = cached.height,
            )
        }

        renderMutex.withLock {
            PdfPageCache.get(cacheKey)?.let { cached ->
                return@withLock PdfPageRenderResult.Success(
                    bitmap = cached,
                    pageWidth = cached.width,
                    pageHeight = cached.height,
                )
            }

            return@withLock try {
                val descriptor = openFileDescriptorForRead(uriString)
                    ?: return@withLock PdfPageRenderResult.Error("File PDF tidak dapat dibuka.")

                descriptor.use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        if (pageIndex !in 0 until renderer.pageCount) {
                            return@withLock PdfPageRenderResult.Error("Halaman PDF tidak ditemukan.")
                        }

                        renderer.openPage(pageIndex).use { page ->
                            val safeWidth = bucketWidth.coerceIn(480, 1280)
                            val pageWidth = page.width.coerceAtLeast(1)
                            val pageHeight = page.height.coerceAtLeast(1)
                            val scale = safeWidth.toFloat() / pageWidth.toFloat()
                            val targetHeight = (pageHeight * scale).roundToInt().coerceIn(1, 2200)

                            val bitmap = Bitmap.createBitmap(
                                safeWidth,
                                targetHeight,
                                Bitmap.Config.ARGB_8888,
                            )
                            bitmap.eraseColor(Color.WHITE)
                            page.render(
                                bitmap,
                                null,
                                null,
                                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY,
                            )
                            PdfPageCache.put(cacheKey, bitmap)
                            PdfPageRenderResult.Success(
                                bitmap = bitmap,
                                pageWidth = safeWidth,
                                pageHeight = targetHeight,
                            )
                        }
                    }
                }
            } catch (_: SecurityException) {
                PdfPageRenderResult.Error("Izin akses file PDF ditolak atau file terkunci.")
            } catch (_: IOException) {
                PdfPageRenderResult.Error("Halaman PDF rusak atau gagal dirender.")
            } catch (_: OutOfMemoryError) {
                PdfPageCache.clear()
                PdfPageRenderResult.Error("Memori perangkat penuh saat merender halaman PDF.")
            } catch (_: Exception) {
                PdfPageRenderResult.Error("Terjadi kendala saat menampilkan halaman PDF.")
            }
        }
    }

    override fun prefetchPages(
        uriString: String,
        pageIndices: List<Int>,
        targetWidthPx: Int,
    ) {
        if (uriString.isBlank() || pageIndices.isEmpty()) return
        val bucketWidth = PdfPageCache.normalizeWidthBucket(targetWidthPx)
        pageIndices.distinct().forEach { index ->
            if (index >= 0) {
                val key = PdfPageCache.buildKey(uriString, index, bucketWidth)
                if (PdfPageCache.get(key) == null) {
                    prefetchScope.launch {
                        renderPage(uriString, index, bucketWidth)
                    }
                }
            }
        }
    }

    private fun validateLocalFile(uriString: String, file: File): PdfValidationResult {
        if (!file.exists() || !file.canRead()) {
            return PdfValidationResult.Invalid("File PDF lokal tidak ditemukan atau tidak dapat dibaca.")
        }
        val size = file.length()
        if (size <= 0L) {
            return PdfValidationResult.Invalid("Dokumen PDF kosong.")
        }
        if (size > PdfValidationHelper.MAX_PDF_FILE_SIZE_BYTES) {
            return PdfValidationResult.Invalid("Ukuran PDF melebihi batas maksimal 20 MB.")
        }
        val headerValid = runCatching {
            FileInputStream(file).use { stream -> readAndCheckMagicHeader(stream) }
        }.getOrElse { false }
        if (!headerValid) {
            return PdfValidationResult.Invalid("File bukan dokumen PDF yang valid.")
        }
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                inspectWithPdfRenderer(
                    pfd = pfd,
                    uriString = uriString,
                    fileName = PdfValidationHelper.sanitizeFileName(file.name),
                    fileSizeBytes = size,
                    mimeType = "application/pdf",
                    localFilePath = file.absolutePath,
                )
            }
        } catch (_: Exception) {
            PdfValidationResult.Invalid("Dokumen PDF rusak atau dilindungi kata sandi.")
        }
    }

    private fun inspectWithPdfRenderer(
        pfd: ParcelFileDescriptor,
        uriString: String,
        fileName: String,
        fileSizeBytes: Long,
        mimeType: String,
        localFilePath: String?,
    ): PdfValidationResult {
        return PdfRenderer(pfd).use { renderer ->
            val pageCount = renderer.pageCount
            if (pageCount <= 0) {
                return PdfValidationResult.Invalid(
                    "Dokumen PDF kosong dan tidak memiliki halaman.",
                )
            }
            renderer.openPage(0).use { /* Verifikasi halaman pertama valid */ }
            PdfValidationResult.Valid(
                PdfDocumentInfo(
                    uriString = uriString,
                    fileName = fileName,
                    fileSizeBytes = fileSizeBytes,
                    pageCount = pageCount,
                    mimeType = mimeType,
                    localFilePath = localFilePath,
                ),
            )
        }
    }

    private fun readAndCheckMagicHeader(stream: InputStream): Boolean {
        val buffer = ByteArray(1024)
        val bytesRead = stream.read(buffer)
        return if (bytesRead <= 0) {
            false
        } else {
            PdfValidationHelper.hasPdfMagicHeader(buffer.copyOf(bytesRead))
        }
    }

    private fun resolveLocalFile(ref: String): File? {
        return when {
            ref.startsWith("/") -> File(ref)
            ref.startsWith("file://") -> runCatching { File(Uri.parse(ref).path.orEmpty()) }.getOrNull()
            else -> null
        }
    }

    private fun openSourceInputStream(ref: String): InputStream? {
        val localFile = resolveLocalFile(ref)
        if (localFile != null && localFile.exists()) {
            return FileInputStream(localFile)
        }
        val uri = runCatching { Uri.parse(ref) }.getOrNull() ?: return null
        return appContext.contentResolver.openInputStream(uri)
    }

    private fun openFileDescriptorForRead(ref: String): ParcelFileDescriptor? {
        val localFile = resolveLocalFile(ref)
        if (localFile != null && localFile.exists()) {
            return ParcelFileDescriptor.open(localFile, ParcelFileDescriptor.MODE_READ_ONLY)
        }
        val uri = runCatching { Uri.parse(ref) }.getOrNull() ?: return null
        return appContext.contentResolver.openFileDescriptor(uri, "r")
    }

    private fun readDocumentMetadata(uri: Uri): Pair<String, Long> {
        var displayName = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null } ?: "Dokumen.pdf"
        var fileSize = 0L

        runCatching {
            appContext.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let {
                            displayName = it
                        }
                    }
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        fileSize = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                    }
                }
            }
        }
        return displayName to fileSize
    }
}
