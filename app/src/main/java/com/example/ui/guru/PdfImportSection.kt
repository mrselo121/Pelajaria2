package com.example.ui.guru

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AndroidPdfDocumentRepository
import com.example.data.PdfDocumentRepository
import com.example.data.PdfPageRenderResult
import com.example.data.PdfValidationHelper
import com.example.model.ImportedPdfState
import com.example.model.PdfDocumentInfo
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

@Composable
fun PdfImportSection(
    importedPdfState: ImportedPdfState,
    onPdfSelected: (uriString: String, repository: PdfDocumentRepository) -> Unit,
    onPageChanged: (Int) -> Unit,
    onHapusPdf: () -> Unit,
    onClearError: () -> Unit,
    pdfRepositoryOverride: PdfDocumentRepository? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val pdfRepository = remember(context, pdfRepositoryOverride) {
        pdfRepositoryOverride ?: AndroidPdfDocumentRepository(context.applicationContext)
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            onPdfSelected(uri.toString(), pdfRepository)
        }
    }

    fun launchPdfPicker() {
        onClearError()
        pdfPickerLauncher.launch(arrayOf("application/pdf"))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!importedPdfState.errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pdf_error_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ErrorRedSoft,
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = importedPdfState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorRed,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onClearError,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup pesan error",
                            tint = ErrorRed,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        when {
            importedPdfState.isLoading || importedPdfState.isUploading -> {
                PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        CircularProgressIndicator(color = RoyalBlue)
                        Text(
                            text = if (importedPdfState.isUploading) {
                                "Menyimpan dokumen PDF untuk dibagikan ke kelas..."
                            } else {
                                "Memeriksa dan memvalidasi dokumen PDF..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate700,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            importedPdfState.document == null -> {
                PdfEmptyPickerCard(
                    onPickPdfClick = { launchPdfPicker() },
                )
            }

            else -> {
                val doc = importedPdfState.document
                PdfInfoCard(
                    document = doc,
                    onGantiPdfClick = { launchPdfPicker() },
                    onHapusPdfClick = onHapusPdf,
                )

                PdfPreviewCard(
                    document = doc,
                    currentPageIndex = importedPdfState.currentPageIndex,
                    pdfRepository = pdfRepository,
                    onPageChanged = onPageChanged,
                )
            }
        }
    }
}

@Composable
private fun PdfEmptyPickerCard(
    onPickPdfClick: () -> Unit,
) {
    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(RoyalBlueSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(34.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Unggah Dokumen PDF",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Pilih modul ajar, LKS, atau bahan bacaan berformat .pdf. Dokumen akan dibagikan apa adanya ke murid dengan Mode Dokumen dan Mode Slide.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onPickPdfClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("pilih_file_pdf_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.UploadFile,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pilih File PDF",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftOffWhite,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = Slate500,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Tata letak asli PDF dipertahankan tanpa perubahan (maksimal 20 MB).",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate700,
                    )
                }
            }
        }
    }
}

@Composable
private fun PdfInfoCard(
    document: PdfDocumentInfo,
    onGantiPdfClick: () -> Unit,
    onHapusPdfClick: () -> Unit,
) {
    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(ErrorRedSoft, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = "Ikon Dokumen PDF",
                    tint = ErrorRed,
                    modifier = Modifier.size(26.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.fileName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate900,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("pdf_file_name"),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPillBadge(
                        text = PdfValidationHelper.formatFileSize(document.fileSizeBytes),
                        textColor = Slate700,
                        backgroundColor = Slate100,
                    )
                    StatusPillBadge(
                        text = "${document.pageCount} Halaman",
                        textColor = RoyalBlue,
                        backgroundColor = RoyalBlueSoft,
                        icon = Icons.Rounded.Description,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onGantiPdfClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("ganti_pdf_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Slate700,
                    containerColor = CardWhite,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ganti PDF",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            OutlinedButton(
                onClick = onHapusPdfClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("hapus_pdf_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ErrorRed,
                    containerColor = ErrorRedSoft.copy(alpha = 0.4f),
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hapus PDF",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun PdfPreviewCard(
    document: PdfDocumentInfo,
    currentPageIndex: Int,
    pdfRepository: PdfDocumentRepository,
    onPageChanged: (Int) -> Unit,
) {
    val safePageIndex = currentPageIndex.coerceIn(0, (document.pageCount - 1).coerceAtLeast(0))
    var renderedBitmap by remember(document.readableReference) { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember(document.readableReference, safePageIndex) { mutableStateOf(true) }
    var renderError by remember(document.readableReference, safePageIndex) { mutableStateOf<String?>(null) }

    DisposableEffect(document.readableReference) {
        onDispose {
            renderedBitmap = null
        }
    }

    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Pratinjau Dokumen",
                style = MaterialTheme.typography.titleMedium,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
            StatusPillBadge(
                text = "Halaman ${safePageIndex + 1} dari ${document.pageCount}",
                textColor = RoyalBlue,
                backgroundColor = RoyalBlueSoft,
                modifier = Modifier.testTag("pdf_page_indicator"),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Slate100),
            contentAlignment = Alignment.Center,
        ) {
            val targetWidthPx = constraints.maxWidth.coerceIn(480, 1280)

            LaunchedEffect(document.readableReference, safePageIndex, targetWidthPx) {
                isRendering = true
                renderError = null
                when (
                    val result = pdfRepository.renderPage(
                        document.readableReference,
                        safePageIndex,
                        targetWidthPx,
                    )
                ) {
                    is PdfPageRenderResult.Success -> {
                        renderedBitmap = result.bitmap
                        isRendering = false
                    }

                    is PdfPageRenderResult.Error -> {
                        renderedBitmap = null
                        renderError = result.message
                        isRendering = false
                    }
                }
            }

            when {
                isRendering && renderedBitmap == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(color = RoyalBlue)
                            Text(
                                text = "Memuat halaman ${safePageIndex + 1}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                    }
                }

                renderError != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = renderError ?: "Halaman gagal ditampilkan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErrorRed,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                renderedBitmap != null -> {
                    val bitmap = renderedBitmap!!
                    val ratio = (bitmap.width.toFloat() / bitmap.height.coerceAtLeast(1).toFloat())
                        .coerceIn(0.45f, 2.2f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio),
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, CardBorder),
                            shadowElevation = 2.dp,
                        ) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Pratinjau halaman ${safePageIndex + 1} dari ${document.fileName}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pdf_page_image"),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = { onPageChanged(safePageIndex - 1) },
                enabled = safePageIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pdf_prev_page_button"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sebelumnya",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                onClick = { onPageChanged(safePageIndex + 1) },
                enabled = safePageIndex < document.pageCount - 1,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pdf_next_page_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                    disabledContainerColor = Slate100,
                    disabledContentColor = Slate500,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Berikutnya",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
