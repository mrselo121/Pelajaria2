package com.example.ui.guru

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.AndroidPdfDocumentRepository
import com.example.data.PdfDocumentRepository
import com.example.data.PdfValidationHelper
import com.example.model.ImportedPdfState
import com.example.model.JenisPembelajaran
import com.example.model.Kelas
import com.example.model.MetodeBuatMateri
import com.example.model.SlideMateri
import com.example.model.Soal
import com.example.model.StatusPublikasiMateri
import com.example.model.TemaSlide
import com.example.model.TipeSoal
import com.example.ui.components.CustomTopBar
import com.example.ui.components.MapelThemeHelper
import com.example.ui.components.PelajariaCard
import com.example.ui.components.SlideMateriViewer
import com.example.ui.components.SlideThemeHelper
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import kotlinx.coroutines.launch

private data class DraftSlideItem(
    val id: String,
    val judulSlide: String = "",
    val isiSlide: String = "",
    val gambarUri: String? = null,
    val gambarResKey: String? = null,
)

private data class DraftSoalItem(
    val id: String,
    val pertanyaan: String = "",
    val tipeSoal: TipeSoal = TipeSoal.PILIHAN_GANDA,
    val pilihan: List<String> = listOf("", "", "", ""),
    val kunciJawabanIndex: Int? = 0,
    val kunciJawabanIndices: Set<Int> = setOf(0),
    val kunciJawabanTeks: String = "",
    val kunciTerverifikasi: Boolean = true,
    val pembahasan: String = "",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TambahMateriScreen(
    defaultMapel: String? = null,
    availableKelas: List<Kelas> = emptyList(),
    initialKelasId: String = "",
    availableMapel: List<String> = listOf("IPA", "Matematika", "Bahasa Indonesia", "IPS"),
    importedPdfState: ImportedPdfState = ImportedPdfState(),
    onPdfSelected: (uriString: String, repository: PdfDocumentRepository) -> Unit = { _, _ -> },
    onPdfPageChanged: (Int) -> Unit = {},
    onHapusPdf: () -> Unit = {},
    onClearPdfError: () -> Unit = {},
    onSimpanPdfClick: (
        repository: PdfDocumentRepository,
        kelasId: String,
        mapel: String,
        judul: String,
        deskripsi: String,
        statusPublikasi: StatusPublikasiMateri,
    ) -> Unit = { _, _, _, _, _, _ -> },
    onBackClick: () -> Unit,
    onTerbitkanClick: (
        mapel: String,
        judul: String,
        temaSlide: TemaSlide,
        daftarSlide: List<SlideMateri>,
        sertakanSoal: Boolean,
        daftarSoal: List<Soal>,
    ) -> Unit,
) {
    val context = LocalContext.current
    val pdfRepository = remember(context) {
        AndroidPdfDocumentRepository(context.applicationContext)
    }
    var metodePembuatan by remember {
        mutableStateOf(
            if (importedPdfState.document != null || importedPdfState.errorMessage != null) {
                MetodeBuatMateri.IMPOR_PDF
            } else {
                MetodeBuatMateri.MANUAL
            },
        )
    }
    val daftarMapel = remember(availableMapel) {
        availableMapel.ifEmpty { listOf("IPA", "Matematika", "Bahasa Indonesia", "IPS") }
    }
    val initialMapel = remember(defaultMapel) {
        daftarMapel.find { it.equals(defaultMapel?.trim(), ignoreCase = true) } ?: daftarMapel.first()
    }

    var kelasTerpilihId by remember(availableKelas, initialKelasId) {
        mutableStateOf(
            initialKelasId.ifBlank { availableKelas.firstOrNull()?.id.orEmpty() },
        )
    }
    var mapelTerpilih by remember { mutableStateOf(initialMapel) }
    var judulMateri by remember { mutableStateOf("") }
    var deskripsiPdf by remember { mutableStateOf("") }
    var statusPublikasiPdf by remember { mutableStateOf(StatusPublikasiMateri.DITERBITKAN) }
    var temaTerpilih by remember {
        mutableStateOf(
            if (initialMapel.equals("IPA", ignoreCase = true)) TemaSlide.NATURE else TemaSlide.MODERN,
        )
    }
    var jenisPublikasi by remember { mutableStateOf(JenisPembelajaran.MATERI_SAJA) }

    LaunchedEffect(importedPdfState.document?.uriString) {
        val doc = importedPdfState.document
        if (doc != null && judulMateri.isBlank()) {
            judulMateri = PdfValidationHelper.deriveDefaultTitle(doc.fileName)
        }
    }

    var nextSlideCounter by remember { mutableIntStateOf(4) }
    val daftarSlideDraft = remember {
        mutableStateListOf(
            DraftSlideItem(
                id = "slide-draft-1",
                judulSlide = "",
                isiSlide = "",
            ),
            DraftSlideItem(
                id = "slide-draft-2",
                judulSlide = "Pengantar Materi",
                isiSlide = "",
            ),
            DraftSlideItem(
                id = "slide-draft-3",
                judulSlide = "Kesimpulan",
                isiSlide = "",
            ),
        )
    }

    var nextSoalCounter by remember { mutableIntStateOf(2) }
    val daftarSoalDraft = remember {
        mutableStateListOf(DraftSoalItem(id = "soal-draft-1"))
    }

    var activeImagePickerSlideIndex by remember { mutableStateOf<Int?>(null) }
    var showPreviewDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val targetIndex = activeImagePickerSlideIndex
        if (uri != null && targetIndex != null && targetIndex in daftarSlideDraft.indices) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            daftarSlideDraft[targetIndex] = daftarSlideDraft[targetIndex].copy(
                gambarUri = uri.toString(),
                gambarResKey = null,
            )
        }
        activeImagePickerSlideIndex = null
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun buildSlides(): List<SlideMateri> = daftarSlideDraft.mapIndexed { idx, draft ->
        val resolvedTitle = when {
            draft.judulSlide.isNotBlank() -> draft.judulSlide.trim()
            idx == 0 -> judulMateri.trim().ifEmpty { "Sampul Materi" }
            else -> "Bagian $idx"
        }
        SlideMateri(
            id = draft.id,
            urutan = idx + 1,
            judulSlide = resolvedTitle,
            isiSlide = draft.isiSlide.trim(),
            gambarUri = draft.gambarUri,
            gambarResKey = draft.gambarResKey,
            adalahSampul = idx == 0,
        )
    }

    fun validateAndPublish() {
        if (judulMateri.isBlank()) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Judul materi wajib diisi.")
            }
            return
        }
        val slideKosongIndex = daftarSlideDraft.indexOfFirst {
            it.isiSlide.isBlank() && it.judulSlide.isBlank() && it.gambarUri == null && it.gambarResKey == null
        }
        if (daftarSlideDraft.isEmpty() || slideKosongIndex >= 0) {
            coroutineScope.launch {
                val nomor = if (slideKosongIndex >= 0) slideKosongIndex + 1 else 1
                snackbarHostState.showSnackbar("Isi judul atau materi pada Slide $nomor terlebih dahulu.")
            }
            return
        }
        val adaIsiMateri = daftarSlideDraft.any { it.isiSlide.isNotBlank() }
        if (!adaIsiMateri) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Tuliskan isi materi pada minimal satu slide.")
            }
            return
        }

        val sertakanSoal = jenisPublikasi == JenisPembelajaran.MATERI_DAN_SOAL
        if (sertakanSoal) {
            if (daftarSoalDraft.isEmpty()) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Tambahkan minimal 1 soal latihan.")
                }
                return
            }
            val soalPertanyaanKosong = daftarSoalDraft.indexOfFirst { it.pertanyaan.isBlank() }
            if (soalPertanyaanKosong >= 0) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Pertanyaan pada Soal ${soalPertanyaanKosong + 1} belum diisi.",
                    )
                }
                return
            }
            val soalPilihanKosong = daftarSoalDraft.indexOfFirst { draft ->
                (draft.tipeSoal == TipeSoal.PILIHAN_GANDA ||
                    draft.tipeSoal == TipeSoal.BENAR_SALAH ||
                    draft.tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS) &&
                    (draft.pilihan.size < 2 || draft.pilihan.any { it.isBlank() })
            }
            if (soalPilihanKosong >= 0) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Lengkapi semua pilihan jawaban pada Soal ${soalPilihanKosong + 1}.",
                    )
                }
                return
            }
            val soalBelumPilihKunci = daftarSoalDraft.indexOfFirst { draft ->
                when (draft.tipeSoal) {
                    TipeSoal.PILIHAN_GANDA, TipeSoal.BENAR_SALAH ->
                        draft.kunciJawabanIndex == null || draft.kunciJawabanIndex !in draft.pilihan.indices
                    TipeSoal.PILIHAN_GANDA_KOMPLEKS ->
                        draft.kunciJawabanIndices.isEmpty() || draft.kunciJawabanIndices.any { it !in draft.pilihan.indices }
                    TipeSoal.ISIAN_SINGKAT, TipeSoal.URAIAN -> false
                }
            }
            if (soalBelumPilihKunci >= 0) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Tentukan kunci jawaban benar pada Soal ${soalBelumPilihKunci + 1} sebelum menerbitkan.",
                    )
                }
                return
            }
        }

        val soalList = if (sertakanSoal) {
            daftarSoalDraft.mapIndexed { idx, draft ->
                val cleanOptions = when (draft.tipeSoal) {
                    TipeSoal.PILIHAN_GANDA, TipeSoal.PILIHAN_GANDA_KOMPLEKS ->
                        draft.pilihan.map { it.trim() }
                    TipeSoal.BENAR_SALAH ->
                        draft.pilihan.take(2).ifEmpty { listOf("Benar", "Salah") }.map { it.trim() }
                    TipeSoal.ISIAN_SINGKAT, TipeSoal.URAIAN -> emptyList()
                }
                val resolvedIndex = if (cleanOptions.isNotEmpty()) {
                    (draft.kunciJawabanIndex ?: 0).coerceIn(0, cleanOptions.lastIndex)
                } else {
                    0
                }
                val resolvedIndices = if (draft.tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS) {
                    draft.kunciJawabanIndices.filter { it in cleanOptions.indices }.toSet()
                } else {
                    emptySet()
                }
                Soal(
                    id = "soal-${System.currentTimeMillis()}-$idx",
                    pertanyaan = draft.pertanyaan.trim(),
                    tipeSoal = draft.tipeSoal,
                    pilihan = cleanOptions,
                    kunciJawabanIndex = resolvedIndex,
                    kunciJawabanIndices = resolvedIndices,
                    kunciJawabanTeks = draft.kunciJawabanTeks.trim(),
                    kunciTerverifikasi = if (cleanOptions.isNotEmpty()) {
                        true
                    } else {
                        draft.kunciTerverifikasi || draft.kunciJawabanTeks.isNotBlank()
                    },
                    pembahasan = draft.pembahasan.trim().ifEmpty {
                        "Pembahasan belum ditambahkan oleh guru."
                    },
                )
            }
        } else {
            emptyList()
        }

        onTerbitkanClick(
            mapelTerpilih,
            judulMateri.trim(),
            temaTerpilih,
            buildSlides(),
            sertakanSoal,
            soalList,
        )
    }

    fun validateAndSavePdf() {
        if (importedPdfState.document == null) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Pilih dokumen PDF terlebih dahulu.")
            }
            return
        }
        if (judulMateri.isBlank()) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Judul materi PDF wajib diisi.")
            }
            return
        }
        onSimpanPdfClick(
            pdfRepository,
            kelasTerpilihId,
            mapelTerpilih,
            judulMateri.trim(),
            deskripsiPdf.trim(),
            statusPublikasiPdf,
        )
    }

    Scaffold(
        containerColor = SoftOffWhite,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CustomTopBar(
                title = "Tambah Materi",
                subtitle = if (metodePembuatan == MetodeBuatMateri.MANUAL) {
                    "Buat slide interaktif untuk murid"
                } else {
                    "Unggah & bagikan dokumen PDF"
                },
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Surface(
                color = CardWhite,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (metodePembuatan == MetodeBuatMateri.MANUAL) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = { showPreviewDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("pratinjau_materi_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, RoyalBlue),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = RoyalBlue,
                                    containerColor = CardWhite,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pratinjau",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Button(
                                onClick = { validateAndPublish() },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 52.dp)
                                    .testTag("terbitkan_materi_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBlue,
                                    contentColor = Color.White,
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 2.dp,
                                    pressedElevation = 0.dp,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Terbitkan Materi",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { validateAndSavePdf() },
                            enabled = importedPdfState.document != null &&
                                !importedPdfState.isLoading &&
                                !importedPdfState.isUploading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .heightIn(min = 52.dp)
                                .testTag("simpan_materi_pdf_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalBlue,
                                contentColor = Color.White,
                                disabledContainerColor = Slate100,
                                disabledContentColor = Slate500,
                            ),
                        ) {
                            Icon(
                                imageVector = if (statusPublikasiPdf == StatusPublikasiMateri.DITERBITKAN) {
                                    Icons.Rounded.Send
                                } else {
                                    Icons.Rounded.Save
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    importedPdfState.isUploading -> "Menyimpan Dokumen PDF..."
                                    statusPublikasiPdf == StatusPublikasiMateri.DITERBITKAN -> "Simpan & Bagikan PDF"
                                    else -> "Simpan PDF sebagai Draf"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Pilihan Metode Pembuatan Materi: Buat Manual vs Impor PDF
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Metode Pembuatan Materi",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Susun slide secara manual atau impor dokumen PDF dari perangkat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            JenisPublikasiOptionCard(
                                title = MetodeBuatMateri.MANUAL.label,
                                subtitle = "Tulis slide & soal",
                                icon = Icons.Rounded.EditNote,
                                selected = metodePembuatan == MetodeBuatMateri.MANUAL,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("metode_buat_manual"),
                                onClick = { metodePembuatan = MetodeBuatMateri.MANUAL },
                            )
                            JenisPublikasiOptionCard(
                                title = MetodeBuatMateri.IMPOR_PDF.label,
                                subtitle = "Pilih & lihat PDF",
                                icon = Icons.Rounded.PictureAsPdf,
                                selected = metodePembuatan == MetodeBuatMateri.IMPOR_PDF,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("metode_impor_pdf"),
                                onClick = { metodePembuatan = MetodeBuatMateri.IMPOR_PDF },
                            )
                        }
                    }
                }

                if (metodePembuatan == MetodeBuatMateri.IMPOR_PDF) {
                    item {
                        PdfImportSection(
                            importedPdfState = importedPdfState,
                            onPdfSelected = onPdfSelected,
                            onPageChanged = onPdfPageChanged,
                            onHapusPdf = onHapusPdf,
                            onClearError = onClearPdfError,
                            pdfRepositoryOverride = pdfRepository,
                        )
                    }

                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Informasi & Distribusi PDF",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lengkapi detail materi agar murid dapat membacanya dalam Mode Dokumen maupun Mode Slide.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )

                            if (availableKelas.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Target Kelas",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    availableKelas.forEach { kelas ->
                                        val selected = kelas.id == kelasTerpilihId
                                        FilterChip(
                                            selected = selected,
                                            onClick = { kelasTerpilihId = kelas.id },
                                            label = {
                                                Text(
                                                    text = kelas.nama,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                )
                                            },
                                            shape = RoundedCornerShape(50.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = SoftOffWhite,
                                                selectedContainerColor = RoyalBlueSoft,
                                                selectedLabelColor = RoyalBlue,
                                            ),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Mata Pelajaran",
                                style = MaterialTheme.typography.labelLarge,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                daftarMapel.forEach { mapel ->
                                    val selected = mapelTerpilih == mapel
                                    val style = MapelThemeHelper.getStyle(mapel)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { mapelTerpilih = mapel },
                                        modifier = Modifier.testTag("pdf_mapel_chip_$mapel"),
                                        label = {
                                            Text(
                                                text = mapel,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = style.icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        shape = RoundedCornerShape(50.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = SoftOffWhite,
                                            labelColor = Slate700,
                                            iconColor = Slate500,
                                            selectedContainerColor = style.backgroundColor,
                                            selectedLabelColor = style.accentColor,
                                            selectedLeadingIconColor = style.accentColor,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = CardBorder,
                                            selectedBorderColor = style.accentColor.copy(alpha = 0.6f),
                                        ),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = judulMateri,
                                onValueChange = { judulMateri = it },
                                label = { Text("Judul Materi PDF") },
                                placeholder = { Text("Contoh: Modul Ekosistem Bab 3") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_judul_pdf"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalBlue,
                                    unfocusedBorderColor = CardBorder,
                                ),
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = deskripsiPdf,
                                onValueChange = { deskripsiPdf = it },
                                label = { Text("Deskripsi Materi (Opsional)") },
                                placeholder = { Text("Petunjuk singkat atau catatan untuk murid...") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_deskripsi_pdf"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalBlue,
                                    unfocusedBorderColor = CardBorder,
                                ),
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Status Publikasi",
                                style = MaterialTheme.typography.labelLarge,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                JenisPublikasiOptionCard(
                                    title = StatusPublikasiMateri.DITERBITKAN.label,
                                    subtitle = "Langsung terlihat murid",
                                    icon = Icons.Rounded.Public,
                                    selected = statusPublikasiPdf == StatusPublikasiMateri.DITERBITKAN,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("status_pdf_diterbitkan"),
                                    onClick = { statusPublikasiPdf = StatusPublikasiMateri.DITERBITKAN },
                                )
                                JenisPublikasiOptionCard(
                                    title = StatusPublikasiMateri.DRAF.label,
                                    subtitle = "Simpan dulu di arsip",
                                    icon = Icons.Rounded.Save,
                                    selected = statusPublikasiPdf == StatusPublikasiMateri.DRAF,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("status_pdf_draf"),
                                    onClick = { statusPublikasiPdf = StatusPublikasiMateri.DRAF },
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                } else {
                // Card 1: Mata Pelajaran, Judul Materi, & Tema Slide
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Mata Pelajaran",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            daftarMapel.forEach { mapel ->
                                val selected = mapelTerpilih == mapel
                                val style = MapelThemeHelper.getStyle(mapel)
                                FilterChip(
                                    selected = selected,
                                    onClick = { mapelTerpilih = mapel },
                                    modifier = Modifier.testTag("mapel_chip_$mapel"),
                                    label = {
                                        Text(
                                            text = mapel,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = style.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    shape = RoundedCornerShape(50.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = SoftOffWhite,
                                        labelColor = Slate700,
                                        iconColor = Slate500,
                                        selectedContainerColor = style.backgroundColor,
                                        selectedLabelColor = style.accentColor,
                                        selectedLeadingIconColor = style.accentColor,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = CardBorder,
                                        selectedBorderColor = style.accentColor.copy(alpha = 0.6f),
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Judul Materi",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = judulMateri,
                            onValueChange = { judulMateri = it },
                            placeholder = {
                                Text("Contoh: Bagian Tumbuhan dan Fungsinya")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_judul_materi"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalBlue,
                                unfocusedBorderColor = CardBorder,
                            ),
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Tema Slide",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tema diterapkan secara konsisten di seluruh halaman slide.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val temaRows = TemaSlide.entries.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            temaRows.forEach { rowThemes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowThemes.forEach { tema ->
                                        TemaSlideOptionCard(
                                            tema = tema,
                                            selected = temaTerpilih == tema,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("tema_slide_${tema.name}"),
                                            onClick = { temaTerpilih = tema },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Section Header: Editor Halaman Slide
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Halaman Slide (${daftarSlideDraft.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate900,
                            )
                            Text(
                                text = "Slide 1 menjadi sampul, geser urutan atau tambah halaman sesuai kebutuhan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                    }
                }

                // Daftar Slide Editor Cards
                itemsIndexed(daftarSlideDraft, key = { _, slide -> slide.id }) { index, slideDraft ->
                    AnimatedVisibility(visible = true) {
                        SlideEditorCard(
                            index = index,
                            totalSlides = daftarSlideDraft.size,
                            judulMateriInduk = judulMateri,
                            slideDraft = slideDraft,
                            onUpdate = { updated ->
                                daftarSlideDraft[index] = updated
                            },
                            onMoveUp = {
                                if (index > 0) {
                                    val moved = daftarSlideDraft.removeAt(index)
                                    daftarSlideDraft.add(index - 1, moved)
                                }
                            },
                            onMoveDown = {
                                if (index < daftarSlideDraft.lastIndex) {
                                    val moved = daftarSlideDraft.removeAt(index)
                                    daftarSlideDraft.add(index + 1, moved)
                                }
                            },
                            onDelete = {
                                if (daftarSlideDraft.size > 1) {
                                    daftarSlideDraft.removeAt(index)
                                }
                            },
                            onPickImageClick = {
                                activeImagePickerSlideIndex = index
                            },
                            onRemoveImageClick = {
                                daftarSlideDraft[index] = slideDraft.copy(
                                    gambarUri = null,
                                    gambarResKey = null,
                                )
                            },
                        )
                    }
                }

                // Tombol Tambah Slide
                item {
                    OutlinedButton(
                        onClick = {
                            daftarSlideDraft.add(
                                DraftSlideItem(
                                    id = "slide-draft-$nextSlideCounter",
                                    judulSlide = "",
                                    isiSlide = "",
                                ),
                            )
                            nextSlideCounter += 1
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("tambah_slide_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, RoyalBlue),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = RoyalBlue,
                            containerColor = CardWhite,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tambah Slide",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Card Jenis Publikasi (Materi Saja / Materi + Soal)
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Jenis Publikasi",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pilih apakah materi hanya untuk dibaca atau disertai latihan soal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            JenisPublikasiOptionCard(
                                title = "Materi Saja",
                                subtitle = "Bacaan tanpa soal",
                                icon = Icons.Rounded.AutoStories,
                                selected = jenisPublikasi == JenisPembelajaran.MATERI_SAJA,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("opsi_materi_saja"),
                                onClick = { jenisPublikasi = JenisPembelajaran.MATERI_SAJA },
                            )
                            JenisPublikasiOptionCard(
                                title = "Materi + Soal",
                                subtitle = "Dengan latihan soal",
                                icon = Icons.Rounded.Quiz,
                                selected = jenisPublikasi == JenisPembelajaran.MATERI_DAN_SOAL,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("opsi_materi_dan_soal"),
                                onClick = {
                                    jenisPublikasi = JenisPembelajaran.MATERI_DAN_SOAL
                                    if (daftarSoalDraft.isEmpty()) {
                                        daftarSoalDraft.add(DraftSoalItem(id = "soal-draft-$nextSoalCounter"))
                                        nextSoalCounter += 1
                                    }
                                },
                            )
                        }
                    }
                }

                // Bagian Tambahan: Pembuat Soal (jika Materi + Soal)
                if (jenisPublikasi == JenisPembelajaran.MATERI_DAN_SOAL) {
                    item {
                        val unverifiedCount = daftarSoalDraft.count { !it.kunciTerverifikasi }
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                text = "Daftar Soal (${daftarSoalDraft.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate900,
                            )
                            Text(
                                text = if (unverifiedCount > 0) {
                                    "$unverifiedCount soal belum memiliki kunci terverifikasi. Ketuk huruf pilihan untuk menetapkan kunci jawaban."
                                } else {
                                    "Periksa soal atau ketuk huruf pilihan untuk menandai jawaban benar."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (unverifiedCount > 0) AccentAmber else Slate500,
                            )
                        }
                    }

                    itemsIndexed(daftarSoalDraft, key = { _, item -> item.id }) { index, soalDraft ->
                        AnimatedVisibility(visible = true) {
                            SoalEditorCard(
                                nomor = index + 1,
                                soalDraft = soalDraft,
                                canDelete = true,
                                onUpdate = { updated ->
                                    daftarSoalDraft[index] = updated
                                },
                                onDelete = {
                                    daftarSoalDraft.removeAt(index)
                                    if (daftarSoalDraft.isEmpty()) {
                                        jenisPublikasi = JenisPembelajaran.MATERI_SAJA
                                    }
                                },
                            )
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                daftarSoalDraft.add(DraftSoalItem(id = "soal-draft-$nextSoalCounter"))
                                nextSoalCounter += 1
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("tambah_soal_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, RoyalBlue),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = RoyalBlue,
                                containerColor = CardWhite,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tambah Soal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
                }
            }
        }
    }

    // Dialog Pilihan Gambar Pendukung Slide (Galeri HP via Photo Picker atau Ilustrasi Bawaan)
    if (activeImagePickerSlideIndex != null) {
        val targetIndex = activeImagePickerSlideIndex!!
        AlertDialog(
            onDismissRequest = { activeImagePickerSlideIndex = null },
            containerColor = CardWhite,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Pilih Gambar Slide ${targetIndex + 1}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalBlueSoft,
                        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pilih_gambar_galeri"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = RoyalBlue,
                            )
                            Column {
                                Text(
                                    text = "Pilih dari Galeri HP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Unggah foto atau diagram milik Anda",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate700,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Atau gunakan ilustrasi cepat Pelajaria:",
                        style = MaterialTheme.typography.labelLarge,
                        color = Slate500,
                        modifier = Modifier.padding(top = 4.dp),
                    )

                    val presets = listOf(
                        "tumbuhan" to "Ilustrasi Tumbuhan & Alam",
                        "belajar" to "Ilustrasi Membaca & Belajar",
                        "kegiatan" to "Ilustrasi Aktivitas Kelas",
                    )
                    presets.forEach { (key, label) ->
                        Surface(
                            onClick = {
                                if (targetIndex in daftarSlideDraft.indices) {
                                    daftarSlideDraft[targetIndex] = daftarSlideDraft[targetIndex].copy(
                                        gambarResKey = key,
                                        gambarUri = null,
                                    )
                                }
                                activeImagePickerSlideIndex = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = SoftOffWhite,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pilih_ilustrasi_$key"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeImagePickerSlideIndex = null }) {
                    Text("Batal", color = Slate500)
                }
            },
        )
    }

    // Pratinjau Guru Full-Screen Dialog (menggunakan SlideMateriViewer yang sama persis dengan Murid)
    if (showPreviewDialog) {
        Dialog(
            onDismissRequest = { showPreviewDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Scaffold(
                containerColor = SoftOffWhite,
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardWhite)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            IconButton(
                                onClick = { showPreviewDialog = false },
                                modifier = Modifier.testTag("tutup_pratinjau_icon"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup Pratinjau",
                                    tint = Slate900,
                                )
                            }
                            Column {
                                Text(
                                    text = "Pratinjau Tampilan Murid",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Geser kiri/kanan untuk memeriksa setiap slide",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                            }
                        }

                        TextButton(
                            onClick = {
                                showPreviewDialog = false
                                validateAndPublish()
                            },
                            modifier = Modifier.testTag("pratinjau_terbitkan_button"),
                        ) {
                            Text(
                                text = "Terbitkan",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalBlue,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                },
            ) { previewPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(previewPadding)
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SlideMateriViewer(
                        slides = buildSlides(),
                        tema = temaTerpilih,
                        mapel = mapelTerpilih,
                        judulMateri = judulMateri.trim().ifEmpty { "Judul Materi" },
                        catatanGuru = if (jenisPublikasi == JenisPembelajaran.MATERI_DAN_SOAL) {
                            "Setelah membaca slide, murid dapat mengerjakan ${daftarSoalDraft.size} soal latihan."
                        } else {
                            null
                        },
                        isPreviewMode = true,
                        adaSoal = jenisPublikasi == JenisPembelajaran.MATERI_DAN_SOAL,
                        jumlahSoal = daftarSoalDraft.size,
                        onBackToListClick = { showPreviewDialog = false },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TemaSlideOptionCard(
    tema: TemaSlide,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = SlideThemeHelper.getPalette(tema)
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.backgroundTop else SoftOffWhite,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) palette.accentColor else CardBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = palette.accentSoftColor,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = palette.icon,
                            contentDescription = null,
                            tint = palette.accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(palette.accentColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
            Text(
                text = tema.label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) palette.accentColor else Slate900,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = tema.deskripsi,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SlideEditorCard(
    index: Int,
    totalSlides: Int,
    judulMateriInduk: String,
    slideDraft: DraftSlideItem,
    onUpdate: (DraftSlideItem) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onPickImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit,
) {
    val drawableRes = SlideThemeHelper.resolveDrawableRes(slideDraft.gambarResKey)
    val hasImage = !slideDraft.gambarUri.isNullOrBlank() || drawableRes != null

    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPillBadge(
                    text = if (index == 0) "Slide 1 • Sampul" else "Slide ${index + 1}",
                    textColor = RoyalBlue,
                    backgroundColor = RoyalBlueSoft,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = index > 0,
                    modifier = Modifier.testTag("slide_naik_${slideDraft.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Naikkan Urutan Slide ${index + 1}",
                        tint = if (index > 0) Slate700 else Slate500.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = index < totalSlides - 1,
                    modifier = Modifier.testTag("slide_turun_${slideDraft.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = "Turunkan Urutan Slide ${index + 1}",
                        tint = if (index < totalSlides - 1) Slate700 else Slate500.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (totalSlides > 1) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("hapus_slide_${slideDraft.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus Slide ${index + 1}",
                            tint = ErrorRed,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = slideDraft.judulSlide,
            onValueChange = { onUpdate(slideDraft.copy(judulSlide = it)) },
            label = { Text(if (index == 0) "Judul Sampul Slide" else "Judul Slide") },
            placeholder = {
                Text(
                    if (index == 0) {
                        judulMateriInduk.ifBlank { "Kosongkan untuk pakai Judul Materi" }
                    } else {
                        "Contoh: Penjelasan Bagian Pertama"
                    },
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_judul_slide_${slideDraft.id}"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorder,
            ),
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = slideDraft.isiSlide,
            onValueChange = { onUpdate(slideDraft.copy(isiSlide = it)) },
            label = { Text("Isi Materi Slide") },
            placeholder = {
                Text(
                    if (index == 0) {
                        "Tuliskan pengantar singkat sampul materi di sini..."
                    } else {
                        "Tuliskan materi pembelajaran di sini..."
                    },
                )
            },
            minLines = 3,
            maxLines = 7,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_isi_slide_${slideDraft.id}"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorder,
            ),
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (hasImage) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SoftOffWhite,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    if (!slideDraft.gambarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = slideDraft.gambarUri,
                            contentDescription = "Gambar pendukung slide",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 90.dp, max = 160.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    } else if (drawableRes != null) {
                        Image(
                            painter = painterResource(id = drawableRes),
                            contentDescription = "Ilustrasi pendukung slide",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 90.dp, max = 160.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = onPickImageClick) {
                            Text("Ganti Gambar", color = RoyalBlue)
                        }
                        TextButton(onClick = onRemoveImageClick) {
                            Text("Hapus Gambar", color = ErrorRed)
                        }
                    }
                }
            }
        } else {
            OutlinedButton(
                onClick = onPickImageClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tambah_gambar_slide_${slideDraft.id}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Slate700,
                    containerColor = SoftOffWhite,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tambah Gambar Pendukung (Opsional)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun JenisPublikasiOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) RoyalBlueSoft else SoftOffWhite,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) RoyalBlue else CardBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) RoyalBlue else Slate500,
                    modifier = Modifier.size(22.dp),
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(RoyalBlue, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) RoyalBlue else Slate900,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoalEditorCard(
    nomor: Int,
    soalDraft: DraftSoalItem,
    canDelete: Boolean,
    onUpdate: (DraftSoalItem) -> Unit,
    onDelete: () -> Unit,
) {
    val optionLetters = remember { listOf("A", "B", "C", "D", "E", "F") }
    val hasChoiceOptions = soalDraft.tipeSoal == TipeSoal.PILIHAN_GANDA ||
        soalDraft.tipeSoal == TipeSoal.BENAR_SALAH ||
        soalDraft.tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS

    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPillBadge(
                    text = "Soal $nomor",
                    textColor = RoyalBlue,
                    backgroundColor = RoyalBlueSoft,
                )
                if (!soalDraft.kunciTerverifikasi) {
                    StatusPillBadge(
                        text = "Kunci Belum Diverifikasi",
                        textColor = AccentAmber,
                        backgroundColor = AccentAmberSoft,
                    )
                }
            }

            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("hapus_soal_button_${soalDraft.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus Soal $nomor",
                        tint = ErrorRed,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tipe Soal",
            style = MaterialTheme.typography.labelMedium,
            color = Slate700,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TipeSoal.entries.forEach { tipe ->
                val selected = soalDraft.tipeSoal == tipe
                FilterChip(
                    selected = selected,
                    onClick = {
                        val updatedOptions = when (tipe) {
                            TipeSoal.PILIHAN_GANDA, TipeSoal.PILIHAN_GANDA_KOMPLEKS -> when {
                                soalDraft.pilihan.size >= 2 -> soalDraft.pilihan.take(6)
                                else -> listOf("", "", "", "")
                            }
                            TipeSoal.BENAR_SALAH -> listOf("Benar", "Salah")
                            TipeSoal.ISIAN_SINGKAT, TipeSoal.URAIAN -> emptyList()
                        }
                        val updatedIndex = when (tipe) {
                            TipeSoal.PILIHAN_GANDA, TipeSoal.BENAR_SALAH ->
                                soalDraft.kunciJawabanIndex?.takeIf { it in updatedOptions.indices }
                            TipeSoal.PILIHAN_GANDA_KOMPLEKS, TipeSoal.ISIAN_SINGKAT, TipeSoal.URAIAN -> null
                        }
                        val updatedIndices = if (tipe == TipeSoal.PILIHAN_GANDA_KOMPLEKS) {
                            soalDraft.kunciJawabanIndices.filter { it in updatedOptions.indices }.toSet()
                                .ifEmpty { setOf(0) }
                        } else {
                            emptySet()
                        }
                        onUpdate(
                            soalDraft.copy(
                                tipeSoal = tipe,
                                pilihan = updatedOptions,
                                kunciJawabanIndex = updatedIndex,
                                kunciJawabanIndices = updatedIndices,
                            ),
                        )
                    },
                    label = {
                        Text(
                            text = tipe.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SoftOffWhite,
                        labelColor = Slate700,
                        selectedContainerColor = RoyalBlueSoft,
                        selectedLabelColor = RoyalBlue,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = soalDraft.pertanyaan,
            onValueChange = { onUpdate(soalDraft.copy(pertanyaan = it)) },
            label = { Text("Pertanyaan") },
            placeholder = { Text("Tuliskan pertanyaan soal...") },
            minLines = 2,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_pertanyaan_${soalDraft.id}"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorder,
            ),
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (hasChoiceOptions) {
            Text(
                text = if (soalDraft.tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS) {
                    "Pilihan Jawaban & Kunci Benar (Bisa lebih dari 1)"
                } else {
                    "Pilihan Jawaban & Kunci Benar"
                },
                style = MaterialTheme.typography.labelLarge,
                color = Slate700,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            val isMultiSelect = soalDraft.tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS
            val canEditOptions = soalDraft.tipeSoal == TipeSoal.PILIHAN_GANDA || isMultiSelect

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                soalDraft.pilihan.forEachIndexed { idx, opsiText ->
                    val letter = optionLetters.getOrElse(idx) { "${idx + 1}" }
                    val isKunci = if (isMultiSelect) {
                        idx in soalDraft.kunciJawabanIndices
                    } else {
                        soalDraft.kunciJawabanIndex == idx && soalDraft.kunciTerverifikasi
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isKunci) EmeraldGreen else Slate100)
                                .clickable {
                                    if (isMultiSelect) {
                                        val nextSet = soalDraft.kunciJawabanIndices.toMutableSet().apply {
                                            if (contains(idx)) remove(idx) else add(idx)
                                        }
                                        onUpdate(
                                            soalDraft.copy(
                                                kunciJawabanIndices = nextSet,
                                                kunciTerverifikasi = nextSet.isNotEmpty(),
                                            ),
                                        )
                                    } else {
                                        onUpdate(
                                            soalDraft.copy(
                                                kunciJawabanIndex = idx,
                                                kunciTerverifikasi = true,
                                            ),
                                        )
                                    }
                                }
                                .testTag("kunci_${soalDraft.id}_$letter"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isKunci) Color.White else Slate700,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        OutlinedTextField(
                            value = opsiText,
                            onValueChange = { newText ->
                                val updatedList = soalDraft.pilihan.toMutableList().apply {
                                    set(idx, newText)
                                }
                                onUpdate(soalDraft.copy(pilihan = updatedList))
                            },
                            label = {
                                Text(
                                    text = if (isKunci) "Pilihan $letter (Jawaban Benar)" else "Pilihan $letter",
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_pilihan_${soalDraft.id}_$letter"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (isKunci) EmeraldGreen else RoyalBlue,
                                unfocusedBorderColor = if (isKunci) EmeraldGreen.copy(alpha = 0.5f) else CardBorder,
                                focusedLabelColor = if (isKunci) EmeraldGreen else RoyalBlue,
                            ),
                        )

                        if (canEditOptions && soalDraft.pilihan.size > 2) {
                            IconButton(
                                onClick = {
                                    val updatedList = soalDraft.pilihan.toMutableList().apply {
                                        removeAt(idx)
                                    }
                                    val adjustedKey = when {
                                        soalDraft.kunciJawabanIndex == null -> null
                                        soalDraft.kunciJawabanIndex == idx -> null
                                        soalDraft.kunciJawabanIndex > idx -> soalDraft.kunciJawabanIndex - 1
                                        else -> soalDraft.kunciJawabanIndex
                                    }
                                    val adjustedMulti = soalDraft.kunciJawabanIndices
                                        .filter { it != idx }
                                        .map { if (it > idx) it - 1 else it }
                                        .toSet()
                                    onUpdate(
                                        soalDraft.copy(
                                            pilihan = updatedList,
                                            kunciJawabanIndex = adjustedKey,
                                            kunciJawabanIndices = adjustedMulti,
                                            kunciTerverifikasi = if (isMultiSelect) adjustedMulti.isNotEmpty() else adjustedKey != null,
                                        ),
                                    )
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus Pilihan $letter",
                                    tint = Slate500,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (canEditOptions && soalDraft.pilihan.size < 6) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = {
                        onUpdate(soalDraft.copy(pilihan = soalDraft.pilihan + ""))
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah Pilihan (${optionLetters.getOrElse(soalDraft.pilihan.size) { "" }})")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val hasKey = if (isMultiSelect) {
                soalDraft.kunciJawabanIndices.any { it in soalDraft.pilihan.indices }
            } else {
                soalDraft.kunciJawabanIndex != null &&
                    soalDraft.kunciJawabanIndex in soalDraft.pilihan.indices &&
                    soalDraft.kunciTerverifikasi
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = if (hasKey) EmeraldGreenSoft else AccentAmberSoft,
            ) {
                Text(
                    text = if (hasKey) {
                        if (isMultiSelect) {
                            val keys = soalDraft.kunciJawabanIndices.sorted().joinToString(", ") {
                                optionLetters.getOrElse(it) { "${it + 1}" }
                            }
                            "Jawaban benar: Pilihan $keys"
                        } else {
                            val keyLetter = optionLetters.getOrElse(soalDraft.kunciJawabanIndex!!) { "${soalDraft.kunciJawabanIndex + 1}" }
                            "Jawaban benar: Pilihan $keyLetter"
                        }
                    } else {
                        "Ketuk huruf pilihan di atas untuk memilih jawaban benar."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasKey) EmeraldGreen else AccentAmber,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        } else {
            OutlinedTextField(
                value = soalDraft.kunciJawabanTeks,
                onValueChange = {
                    onUpdate(
                        soalDraft.copy(
                            kunciJawabanTeks = it,
                            kunciTerverifikasi = it.isNotBlank(),
                        ),
                    )
                },
                label = { Text("Kunci / Panduan Jawaban") },
                placeholder = {
                    Text(
                        if (soalDraft.kunciTerverifikasi) {
                            "Tuliskan jawaban singkat atau poin kunci uraian..."
                        } else {
                            "Kunci jawaban tidak tercantum di PDF (opsional untuk diisi guru)..."
                        },
                    )
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_kunci_teks_${soalDraft.id}"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldGreen,
                    unfocusedBorderColor = if (soalDraft.kunciTerverifikasi) EmeraldGreen.copy(alpha = 0.5f) else CardBorder,
                ),
            )
            if (!soalDraft.kunciTerverifikasi) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = AccentAmberSoft,
                ) {
                    Text(
                        text = "Kunci jawaban belum ditemukan di PDF. Anda dapat mengisi panduan jawaban atau membiarkannya terbuka.",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentAmber,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = soalDraft.pembahasan,
            onValueChange = { onUpdate(soalDraft.copy(pembahasan = it)) },
            label = { Text("Pembahasan Jawaban (Opsional)") },
            placeholder = { Text("Jelaskan alasan jawaban tersebut benar...") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_pembahasan_${soalDraft.id}"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorder,
            ),
        )
    }
}
