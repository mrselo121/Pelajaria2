package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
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
fun PdfSlideModeView(
    document: PdfDocumentInfo,
    currentPageIndex: Int,
    pdfRepository: PdfDocumentRepository,
    onPageChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safePageCount = document.pageCount.coerceAtLeast(1)
    val safePage = currentPageIndex.coerceIn(0, safePageCount - 1)
    val pagerState = rememberPagerState(
        initialPage = safePage,
        pageCount = { safePageCount },
    )
    val coroutineScope = rememberCoroutineScope()
    var zoomScale by remember(document.readableReference) { mutableFloatStateOf(1f) }
    var lastPagerReported by remember { mutableIntStateOf(safePage) }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                lastPagerReported = page
                zoomScale = 1f
                onPageChanged(page)
            }
    }

    LaunchedEffect(safePage) {
        if (safePage != lastPagerReported && safePage != pagerState.currentPage) {
            pagerState.scrollToPage(safePage)
        }
    }

    val activePage = pagerState.currentPage
    val progressTarget = (activePage + 1).toFloat() / safePageCount.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(stiffness = 380f),
        label = "pdf_slide_progress",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Slate100)
            .testTag("pdf_slide_mode_view"),
    ) {
        // Slide Header: Indicator + Zoom + Progress Bar
        Surface(
            color = CardWhite,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = RoyalBlueSoft,
                        modifier = Modifier.testTag("pdf_slide_indicator"),
                    ) {
                        Text(
                            text = "Slide ${activePage + 1} dari $safePageCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalBlue,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = { zoomScale = (zoomScale - 0.5f).coerceAtLeast(1f) },
                            enabled = zoomScale > 1.05f,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomOut,
                                contentDescription = "Perkecil slide",
                                tint = if (zoomScale > 1.05f) Slate900 else Slate500.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = "${(zoomScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate700,
                            fontWeight = FontWeight.Bold,
                        )
                        IconButton(
                            onClick = { zoomScale = (zoomScale + 0.5f).coerceAtMost(2f) },
                            enabled = zoomScale < 1.95f,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomIn,
                                contentDescription = "Perbesar slide",
                                tint = if (zoomScale < 1.95f) Slate900 else Slate500.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50.dp)),
                    color = RoyalBlue,
                    trackColor = RoyalBlueSoft,
                )
            }
        }

        // Slide Horizontal Pager (1 PDF Page = 1 Visual Slide, Proporsional Penuh)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val slideContainerWidthDp = maxWidth
            val baseRenderWidth = constraints.maxWidth.coerceIn(480, 1280)
            val bucketWidth = PdfPageCache.normalizeWidthBucket(
                (baseRenderWidth * zoomScale.coerceAtMost(1.8f)).roundToInt(),
            )

            // Prefetch halaman tetangga agar geser slide responsif
            LaunchedEffect(activePage, document.readableReference, bucketWidth) {
                val neighbors = buildList {
                    if (activePage - 1 >= 0) add(activePage - 1)
                    if (activePage + 1 < safePageCount) add(activePage + 1)
                }
                pdfRepository.prefetchPages(document.readableReference, neighbors, bucketWidth)
            }

            HorizontalPager(
                state = pagerState,
                userScrollEnabled = zoomScale <= 1.05f,
                pageSpacing = 12.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                key = { page -> "${document.readableReference}_slide_$page" },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("pdf_slide_horizontal_pager"),
            ) { pageIdx ->
                PdfSlidePageCard(
                    document = document,
                    pageIndex = pageIdx,
                    totalPages = safePageCount,
                    renderWidthPx = bucketWidth,
                    zoomScale = zoomScale,
                    viewportWidthDp = (slideContainerWidthDp - 24.dp).coerceAtLeast(220.dp),
                    pdfRepository = pdfRepository,
                    onDoubleTapZoom = {
                        zoomScale = if (zoomScale > 1.05f) 1f else 1.75f
                    },
                )
            }
        }

        // Bottom Slide Prev / Next Controls
        Surface(
            color = CardWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        if (activePage > 0) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(activePage - 1)
                            }
                        }
                    },
                    enabled = activePage > 0,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pdf_slide_prev_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (activePage > 0) RoyalBlue else CardBorder,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalBlue),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sebelumnya",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Button(
                    onClick = {
                        if (activePage < safePageCount - 1) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(activePage + 1)
                            }
                        }
                    },
                    enabled = activePage < safePageCount - 1,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pdf_slide_next_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlue,
                        contentColor = Color.White,
                        disabledContainerColor = Slate100,
                        disabledContentColor = Slate500,
                    ),
                ) {
                    Text(
                        text = "Berikutnya",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PdfSlidePageCard(
    document: PdfDocumentInfo,
    pageIndex: Int,
    totalPages: Int,
    renderWidthPx: Int,
    zoomScale: Float,
    viewportWidthDp: androidx.compose.ui.unit.Dp,
    pdfRepository: PdfDocumentRepository,
    onDoubleTapZoom: () -> Unit,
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

    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .let { base ->
                if (zoomScale > 1.05f) {
                    base
                        .horizontalScroll(hScroll)
                        .verticalScroll(vScroll)
                } else {
                    base
                }
            }
            .pointerInput(reference, pageIndex) {
                detectTapGestures(onDoubleTap = { onDoubleTapZoom() })
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = if (zoomScale > 1.05f) {
                Modifier
                    .width(viewportWidthDp * zoomScale)
                    .aspectRatio(aspectRatio)
            } else {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
            },
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder),
            shadowElevation = 4.dp,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    renderedBitmap != null -> {
                        Image(
                            bitmap = renderedBitmap!!.asImageBitmap(),
                            contentDescription = "Slide ${pageIndex + 1} dari $totalPages (${document.fileName})",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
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
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = errorMessage ?: "Slide PDF gagal dimuat.",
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
                                Text("Coba Lagi")
                            }
                        }
                    }
                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(color = RoyalBlue)
                            Text(
                                text = "Menyiapkan Slide ${pageIndex + 1}...",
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
        }
    }
}
