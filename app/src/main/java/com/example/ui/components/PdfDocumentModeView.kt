package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PdfDocumentRepository
import com.example.data.PdfPageCache
import com.example.data.PdfPageRenderResult
import com.example.model.PdfDocumentInfo
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PdfDocumentModeView(
    document: PdfDocumentInfo,
    currentPageIndex: Int,
    pdfRepository: PdfDocumentRepository,
    onPageChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safePageCount = document.pageCount.coerceAtLeast(1)
    val safeCurrentPage = currentPageIndex.coerceIn(0, safePageCount - 1)
    val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = safeCurrentPage)
    val coroutineScope = rememberCoroutineScope()
    var zoomScale by remember(document.readableReference) { mutableFloatStateOf(1f) }
    var lastScrolledFromScrollEvent by remember { mutableIntStateOf(safeCurrentPage) }

    LaunchedEffect(lazyListState, safePageCount) {
        snapshotFlow { lazyListState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { visibleIdx ->
                val clamped = visibleIdx.coerceIn(0, safePageCount - 1)
                lastScrolledFromScrollEvent = clamped
                onPageChanged(clamped)
            }
    }

    LaunchedEffect(safeCurrentPage) {
        if (safeCurrentPage != lastScrolledFromScrollEvent &&
            safeCurrentPage != lazyListState.firstVisibleItemIndex
        ) {
            lazyListState.scrollToItem(safeCurrentPage)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("pdf_document_mode_view"),
    ) {
        // Document Scroll Area
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Slate100),
        ) {
            val containerWidthDp = maxWidth
            val baseRenderWidthPx = constraints.maxWidth.coerceIn(480, 1280)
            val bucketWidthPx = PdfPageCache.normalizeWidthBucket(
                (baseRenderWidthPx * zoomScale.coerceAtMost(1.8f)).roundToInt(),
            )
            val horizontalScrollState = rememberScrollState()

            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .let { base ->
                        if (zoomScale > 1.05f) {
                            base.horizontalScroll(horizontalScrollState)
                        } else {
                            base
                        }
                    },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(
                    count = safePageCount,
                    key = { pageIdx -> "${document.readableReference}_doc_$pageIdx" },
                ) { pageIdx ->
                    val pageWidthDp = (containerWidthDp - 24.dp).coerceAtLeast(240.dp) * zoomScale
                    DocumentPageCard(
                        document = document,
                        pageIndex = pageIdx,
                        totalPages = safePageCount,
                        renderWidthPx = bucketWidthPx,
                        pdfRepository = pdfRepository,
                        onDoubleTapZoom = {
                            zoomScale = if (zoomScale > 1.1f) 1f else 1.75f
                        },
                        modifier = Modifier.width(pageWidthDp),
                    )
                }
            }
        }

        // Bottom Controls: Page Indicator, Prev/Next Jump, Zoom Controls
        Surface(
            color = CardWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = {
                            val target = (safeCurrentPage - 1).coerceAtLeast(0)
                            onPageChanged(target)
                            coroutineScope.launch { lazyListState.animateScrollToItem(target) }
                        },
                        enabled = safeCurrentPage > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pdf_doc_prev_page"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                            contentDescription = "Halaman sebelumnya",
                            tint = if (safeCurrentPage > 0) RoyalBlue else Slate500.copy(alpha = 0.4f),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalBlueSoft,
                        modifier = Modifier.testTag("pdf_doc_page_indicator"),
                    ) {
                        Text(
                            text = "Hal ${safeCurrentPage + 1}/$safePageCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalBlue,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }

                    IconButton(
                        onClick = {
                            val target = (safeCurrentPage + 1).coerceAtMost(safePageCount - 1)
                            onPageChanged(target)
                            coroutineScope.launch { lazyListState.animateScrollToItem(target) }
                        },
                        enabled = safeCurrentPage < safePageCount - 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pdf_doc_next_page"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                            contentDescription = "Halaman berikutnya",
                            tint = if (safeCurrentPage < safePageCount - 1) RoyalBlue else Slate500.copy(alpha = 0.4f),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(1f) },
                        enabled = zoomScale > 1.01f,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pdf_doc_zoom_out"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomOut,
                            contentDescription = "Perkecil tampilan",
                            tint = if (zoomScale > 1.01f) Slate900 else Slate500.copy(alpha = 0.4f),
                        )
                    }

                    TextButton(
                        onClick = { zoomScale = 1f },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pdf_doc_zoom_reset"),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                    ) {
                        Text(
                            text = "${(zoomScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate700,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    IconButton(
                        onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(2.5f) },
                        enabled = zoomScale < 2.49f,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pdf_doc_zoom_in"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "Perbesar tampilan",
                            tint = if (zoomScale < 2.49f) Slate900 else Slate500.copy(alpha = 0.4f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentPageCard(
    document: PdfDocumentInfo,
    pageIndex: Int,
    totalPages: Int,
    renderWidthPx: Int,
    pdfRepository: PdfDocumentRepository,
    onDoubleTapZoom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reference = document.readableReference
    var retryCounter by remember { mutableIntStateOf(0) }
    var renderedBitmap by remember(reference, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var aspectRatio by remember(reference, pageIndex) { mutableFloatStateOf(0.707f) }
    var isLoading by remember(reference, pageIndex, retryCounter) { mutableStateOf(true) }
    var errorMessage by remember(reference, pageIndex, retryCounter) { mutableStateOf<String?>(null) }

    LaunchedEffect(reference, pageIndex, renderWidthPx, retryCounter) {
        isLoading = true
        errorMessage = null
        when (val result = pdfRepository.renderPage(reference, pageIndex, renderWidthPx)) {
            is PdfPageRenderResult.Success -> {
                renderedBitmap = result.bitmap
                aspectRatio = (result.pageWidth.toFloat() / result.pageHeight.coerceAtLeast(1).toFloat())
                    .coerceIn(0.45f, 2.2f)
                isLoading = false
            }
            is PdfPageRenderResult.Error -> {
                errorMessage = result.message
                isLoading = false
            }
        }
    }

    Surface(
        modifier = modifier
            .pointerInput(reference, pageIndex) {
                detectTapGestures(onDoubleTap = { onDoubleTapZoom() })
            },
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    renderedBitmap != null -> {
                        Image(
                            bitmap = renderedBitmap!!.asImageBitmap(),
                            contentDescription = "Halaman ${pageIndex + 1} dari $totalPages (${document.fileName})",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                        )
                    }
                    errorMessage != null -> {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(30.dp),
                            )
                            Text(
                                text = errorMessage ?: "Gagal memuat halaman",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                textAlign = TextAlign.Center,
                            )
                            OutlinedButton(
                                onClick = { retryCounter += 1 },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalBlue),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Muat Ulang")
                            }
                        }
                    }
                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(color = RoyalBlue, modifier = Modifier.size(28.dp))
                            Text(
                                text = "Memuat halaman ${pageIndex + 1}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                    }
                }

                if (isLoading && renderedBitmap != null) {
                    CircularProgressIndicator(
                        color = RoyalBlue,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate100.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Halaman ${pageIndex + 1} dari $totalPages",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "Ketuk 2x untuk zoom",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                )
            }
        }
    }
}
