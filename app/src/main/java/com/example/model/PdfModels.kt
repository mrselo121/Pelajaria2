package com.example.model

enum class MetodeBuatMateri(val label: String) {
    MANUAL("Buat Manual"),
    IMPOR_PDF("Dokumen PDF"),
}

enum class PdfReadMode(val label: String) {
    DOKUMEN("Mode Dokumen"),
    SLIDE("Mode Slide"),
}

data class PdfDocumentInfo(
    val uriString: String,
    val fileName: String,
    val fileSizeBytes: Long,
    val pageCount: Int,
    val mimeType: String = "application/pdf",
    val localFilePath: String? = null,
    val fileHash: String? = null,
) {
    val readableReference: String
        get() = localFilePath?.takeIf { it.isNotBlank() } ?: uriString
}

data class ImportedPdfState(
    val document: PdfDocumentInfo? = null,
    val currentPageIndex: Int = 0,
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface PdfValidationResult {
    data class Valid(val document: PdfDocumentInfo) : PdfValidationResult
    data class Invalid(val message: String) : PdfValidationResult
}

sealed interface PdfUploadResult {
    data class Success(val document: PdfDocumentInfo) : PdfUploadResult
    data class Error(val message: String) : PdfUploadResult
}
