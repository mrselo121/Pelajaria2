package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AndroidPdfDocumentRepository
import com.example.data.PdfDocumentRepository
import com.example.data.PdfValidationHelper
import com.example.model.PdfDocumentInfo
import com.example.model.PdfReadMode
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import kotlinx.coroutines.launch

@Composable
fun PdfDualReaderContainer(
    document: PdfDocumentInfo,
    judulMateri: String,
    initialPageIndex: Int = 0,
    initialMode: PdfReadMode = PdfReadMode.DOKUMEN,
    showResumePrompt: Boolean = false,
    onProgressChanged: (pageIndex: Int, mode: PdfReadMode) -> Unit = { _, _ -> },
    pdfRepositoryOverride: PdfDocumentRepository? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val pdfRepository = remember(context, pdfRepositoryOverride) {
        pdfRepositoryOverride ?: AndroidPdfDocumentRepository(context.applicationContext)
    }

    val safeTotalPages = document.pageCount.coerceAtLeast(1)
    val clampedSavedPage = initialPageIndex.coerceIn(0, safeTotalPages - 1)
    var currentPageIndex by remember(document.readableReference) {
        mutableIntStateOf(if (showResumePrompt && clampedSavedPage > 0) 0 else clampedSavedPage)
    }
    var readMode by remember(document.readableReference) {
        mutableStateOf(initialMode)
    }
    var showFullscreen by remember { mutableStateOf(false) }
    var resumeBannerVisible by remember(document.readableReference) {
        mutableStateOf(showResumePrompt && clampedSavedPage > 0)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { destUri ->
        if (destUri != null) {
            coroutineScope.launch {
                val res = pdfRepository.exportPdfToUri(document.readableReference, destUri.toString())
                res.fold(
                    onSuccess = {
                        snackbarHostState.showSnackbar("PDF \"${document.fileName}\" berhasil diunduh.")
                    },
                    onFailure = { err ->
                        snackbarHostState.showSnackbar(err.localizedMessage ?: "Gagal mengunduh file PDF.")
                    },
                )
            }
        }
    }

    LaunchedEffect(currentPageIndex, readMode) {
        onProgressChanged(currentPageIndex, readMode)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Controls Bar: Mode Switcher + Download + Fullscreen
            PdfReaderToolbar(
                document = document,
                readMode = readMode,
                onModeSelected = { newMode ->
                    readMode = newMode
                },
                onDownloadClick = {
                    exportLauncher.launch(PdfValidationHelper.sanitizeFileName(document.fileName))
                },
                onFullscreenClick = { showFullscreen = true },
            )

            // Resume Reading Prompt (jika murid pernah membaca sampai halaman tertentu)
            if (resumeBannerVisible && clampedSavedPage > 0) {
                Surface(
                    color = RoyalBlueSoft,
                    border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("pdf_resume_banner"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Terakhir dibaca: Halaman ${clampedSavedPage + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate900,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = {
                                currentPageIndex = clampedSavedPage
                                readMode = initialMode
                                resumeBannerVisible = false
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("pdf_resume_button"),
                        ) {
                            Text(
                                text = "Lanjutkan",
                                color = RoyalBlue,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IconButton(
                            onClick = { resumeBannerVisible = false },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup pengingat",
                                tint = Slate500,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Dual Reader Content (tanpa re-download saat pindah mode, mempertahankan currentPageIndex)
            Box(modifier = Modifier.weight(1f)) {
                when (readMode) {
                    PdfReadMode.DOKUMEN -> {
                        PdfDocumentModeView(
                            document = document,
                            currentPageIndex = currentPageIndex,
                            pdfRepository = pdfRepository,
                            onPageChanged = { newPage ->
                                currentPageIndex = newPage
                            },
                        )
                    }
                    PdfReadMode.SLIDE -> {
                        PdfSlideModeView(
                            document = document,
                            currentPageIndex = currentPageIndex,
                            pdfRepository = pdfRepository,
                            onPageChanged = { newPage ->
                                currentPageIndex = newPage
                            },
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
        )
    }

    if (showFullscreen) {
        Dialog(
            onDismissRequest = { showFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = SoftOffWhite,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                ) {
                    Surface(
                        color = CardWhite,
                        border = BorderStroke(1.dp, CardBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = judulMateri,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${readMode.label} • Halaman ${currentPageIndex + 1} dari $safeTotalPages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500,
                                )
                            }
                            IconButton(
                                onClick = { showFullscreen = false },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pdf_fullscreen_close"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Keluar layar penuh",
                                    tint = Slate900,
                                )
                            }
                        }
                    }

                    PdfReaderToolbar(
                        document = document,
                        readMode = readMode,
                        onModeSelected = { readMode = it },
                        onDownloadClick = {
                            exportLauncher.launch(PdfValidationHelper.sanitizeFileName(document.fileName))
                        },
                        onFullscreenClick = null,
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        when (readMode) {
                            PdfReadMode.DOKUMEN -> PdfDocumentModeView(
                                document = document,
                                currentPageIndex = currentPageIndex,
                                pdfRepository = pdfRepository,
                                onPageChanged = { currentPageIndex = it },
                            )
                            PdfReadMode.SLIDE -> PdfSlideModeView(
                                document = document,
                                currentPageIndex = currentPageIndex,
                                pdfRepository = pdfRepository,
                                onPageChanged = { currentPageIndex = it },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfReaderToolbar(
    document: PdfDocumentInfo,
    readMode: PdfReadMode,
    onModeSelected: (PdfReadMode) -> Unit,
    onDownloadClick: () -> Unit,
    onFullscreenClick: (() -> Unit)?,
) {
    Surface(
        color = CardWhite,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusPillBadge(
                        text = "${document.pageCount} Hal",
                        textColor = RoyalBlue,
                        backgroundColor = RoyalBlueSoft,
                    )
                    Text(
                        text = document.fileName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDownloadClick,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("pdf_download_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Unduh dokumen PDF",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (onFullscreenClick != null) {
                        IconButton(
                            onClick = onFullscreenClick,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("pdf_fullscreen_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = "Buka layar penuh",
                                tint = Slate700,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // Segmented Switch: Mode Dokumen vs Mode Slide
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate100, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ModeSwitchButton(
                    label = PdfReadMode.DOKUMEN.label,
                    icon = Icons.Rounded.Description,
                    selected = readMode == PdfReadMode.DOKUMEN,
                    onClick = { onModeSelected(PdfReadMode.DOKUMEN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pdf_mode_dokumen_tab"),
                )
                ModeSwitchButton(
                    label = PdfReadMode.SLIDE.label,
                    icon = Icons.Rounded.Slideshow,
                    selected = readMode == PdfReadMode.SLIDE,
                    onClick = { onModeSelected(PdfReadMode.SLIDE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pdf_mode_slide_tab"),
                )
            }
        }
    }
}

@Composable
private fun ModeSwitchButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) RoyalBlue else Color.Transparent,
            contentColor = if (selected) Color.White else Slate700,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (selected) 2.dp else 0.dp,
            pressedElevation = 0.dp,
        ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
