package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.SlideMateri
import com.example.model.TemaSlide
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import kotlinx.coroutines.launch

data class SlideThemePalette(
    val tema: TemaSlide,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val accentColor: Color,
    val accentSoftColor: Color,
    val titleColor: Color,
    val bodyColor: Color,
    val borderColor: Color,
    val decorColorPrimary: Color,
    val decorColorSecondary: Color,
    val icon: ImageVector,
)

object SlideThemeHelper {
    fun getPalette(tema: TemaSlide): SlideThemePalette = when (tema) {
        TemaSlide.NATURE -> SlideThemePalette(
            tema = tema,
            backgroundTop = Color(0xFFECFDF5),
            backgroundBottom = Color(0xFFFFFFFF),
            accentColor = Color(0xFF059669),
            accentSoftColor = Color(0xFFD1FAE5),
            titleColor = Color(0xFF064E3B),
            bodyColor = Color(0xFF1F2937),
            borderColor = Color(0xFFA7F3D0),
            decorColorPrimary = Color(0xFF10B981).copy(alpha = 0.16f),
            decorColorSecondary = Color(0xFF34D399).copy(alpha = 0.22f),
            icon = Icons.Rounded.Eco,
        )
        TemaSlide.MODERN -> SlideThemePalette(
            tema = tema,
            backgroundTop = Color(0xFFEFF6FF),
            backgroundBottom = Color(0xFFFFFFFF),
            accentColor = RoyalBlue,
            accentSoftColor = Color(0xFFDBEAFE),
            titleColor = Color(0xFF0F172A),
            bodyColor = Color(0xFF334155),
            borderColor = Color(0xFFBFDBFE),
            decorColorPrimary = RoyalBlue.copy(alpha = 0.10f),
            decorColorSecondary = Color(0xFF0D9488).copy(alpha = 0.14f),
            icon = Icons.Rounded.Layers,
        )
        TemaSlide.PLAYFUL -> SlideThemePalette(
            tema = tema,
            backgroundTop = Color(0xFFFFFBEB),
            backgroundBottom = Color(0xFFFFF7ED),
            accentColor = Color(0xFFEA580C),
            accentSoftColor = Color(0xFFFEF3C7),
            titleColor = Color(0xFF7C2D12),
            bodyColor = Color(0xFF292524),
            borderColor = Color(0xFFFDE68A),
            decorColorPrimary = Color(0xFFF59E0B).copy(alpha = 0.18f),
            decorColorSecondary = Color(0xFFFB7185).copy(alpha = 0.16f),
            icon = Icons.Rounded.Star,
        )
        TemaSlide.CLASSIC -> SlideThemePalette(
            tema = tema,
            backgroundTop = Color(0xFFFDFBF7),
            backgroundBottom = Color(0xFFF7F2E8),
            accentColor = Color(0xFF92400E),
            accentSoftColor = Color(0xFFFEF3C7).copy(alpha = 0.7f),
            titleColor = Color(0xFF292524),
            bodyColor = Color(0xFF44403C),
            borderColor = Color(0xFFE7DFD0),
            decorColorPrimary = Color(0xFFB45309).copy(alpha = 0.10f),
            decorColorSecondary = Color(0xFFD97706).copy(alpha = 0.12f),
            icon = Icons.Rounded.MenuBook,
        )
    }

    fun resolveDrawableRes(key: String?): Int? = when (key) {
        "tumbuhan" -> R.drawable.img_slide_tumbuhan
        "belajar" -> R.drawable.img_gabung_kelas
        "kegiatan" -> R.drawable.img_tk_kegiatan
        "keluarga" -> R.drawable.img_ortu_pantau
        else -> null
    }
}

@Composable
fun SlideMateriViewer(
    slides: List<SlideMateri>,
    tema: TemaSlide,
    mapel: String,
    judulMateri: String,
    catatanGuru: String? = null,
    isPreviewMode: Boolean = false,
    adaSoal: Boolean = false,
    jumlahSoal: Int = 0,
    skorSelesai: Int? = null,
    sedangDikerjakan: Boolean = false,
    onBackToListClick: () -> Unit = {},
    onMulaiLatihanClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val safeSlides = slides.ifEmpty {
        listOf(
            SlideMateri(
                id = "empty-slide",
                urutan = 1,
                judulSlide = judulMateri.ifBlank { "Materi Pembelajaran" },
                isiSlide = "Belum ada isi slide.",
                adalahSampul = true,
            ),
        )
    }

    val palette = SlideThemeHelper.getPalette(tema)
    val pagerState = rememberPagerState(pageCount = { safeSlides.size })
    val coroutineScope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isFirstPage = currentPage == 0
    val isLastPage = currentPage == safeSlides.lastIndex

    val progressTarget = (currentPage + 1).toFloat() / safeSlides.size.coerceAtLeast(1).toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(stiffness = 380f),
        label = "slide_progress",
    )

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Indicator Row (Page indicator + Progress bar)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MapelBadge(mapel = mapel)
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = palette.accentSoftColor,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = palette.icon,
                                contentDescription = null,
                                tint = palette.accentColor,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = tema.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, palette.borderColor),
                    modifier = Modifier.testTag("slide_page_indicator"),
                ) {
                    Text(
                        text = "${currentPage + 1}/${safeSlides.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = palette.accentColor,
                trackColor = palette.accentSoftColor.copy(alpha = 0.65f),
            )
        }

        // Swipeable Slide Pager
        HorizontalPager(
            state = pagerState,
            pageSpacing = 14.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("slide_horizontal_pager"),
        ) { pageIndex ->
            val slide = safeSlides[pageIndex]
            SlidePageCard(
                slide = slide,
                pageNumber = pageIndex + 1,
                totalPages = safeSlides.size,
                mapel = mapel,
                judulMateri = judulMateri,
                palette = palette,
                catatanGuru = if (pageIndex == safeSlides.lastIndex) catatanGuru else null,
            )
        }

        // Bottom Navigation & Last-Page Actions
        Surface(
            color = CardWhite,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, palette.borderColor.copy(alpha = 0.7f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // On last page in student mode, show reading/quiz status & Back to List
                if (isLastPage && !isPreviewMode) {
                    if (!adaSoal) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("badge_materi_sudah_dibaca"),
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldGreenSoft,
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Sudah Dibaca • Materi Pembelajaran",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldGreen,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    } else if (skorSelesai != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("badge_sudah_selesai"),
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldGreenSoft,
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Sudah Selesai • Nilai Kamu: $skorSelesai",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldGreen,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onMulaiLatihanClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("mulai_latihan_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentColor,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (sedangDikerjakan) {
                                    "Lanjutkan Latihan ($jumlahSoal Soal)"
                                } else {
                                    "Mulai Latihan ($jumlahSoal Soal)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Prev / Next or Back-to-List Navigation Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = {
                            if (!isFirstPage) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        page = currentPage - 1,
                                        animationSpec = spring(stiffness = 350f),
                                    )
                                }
                            }
                        },
                        enabled = !isFirstPage,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("slide_prev_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isFirstPage) palette.borderColor.copy(alpha = 0.5f) else palette.accentColor,
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = palette.accentColor,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Sebelumnya",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sebelumnya",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (!isLastPage) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        page = currentPage + 1,
                                        animationSpec = spring(stiffness = 350f),
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("slide_next_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentColor,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = "Berikutnya",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Berikutnya",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        Button(
                            onClick = onBackToListClick,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("slide_selesai_kembali_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPreviewMode) palette.accentColor else Slate900,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = if (isPreviewMode) "Tutup Pratinjau" else "Daftar Materi",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlidePageCard(
    slide: SlideMateri,
    pageNumber: Int,
    totalPages: Int,
    mapel: String,
    judulMateri: String,
    palette: SlideThemePalette,
    catatanGuru: String?,
) {
    val isCover = slide.adalahSampul || pageNumber == 1
    val drawableRes = SlideThemeHelper.resolveDrawableRes(slide.gambarResKey)
    val hasImage = !slide.gambarUri.isNullOrBlank() || drawableRes != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 6.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(
                width = if (palette.tema == TemaSlide.CLASSIC) 2.dp else 1.5.dp,
                color = palette.borderColor,
            ),
            shadowElevation = 4.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(palette.backgroundTop, palette.backgroundBottom),
                        ),
                    ),
            ) {
                // Decorative theme canvas artwork in background
                SlideThemeDecoration(
                    palette = palette,
                    modifier = Modifier.fillMaxSize(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    verticalArrangement = if (isCover) Arrangement.Center else Arrangement.Top,
                    horizontalAlignment = if (isCover) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                    if (isCover) {
                        // Sampul Slide Layout
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = CircleShape,
                            color = palette.accentSoftColor,
                            border = BorderStroke(1.5.dp, palette.accentColor.copy(alpha = 0.35f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = palette.icon,
                                    contentDescription = null,
                                    tint = palette.accentColor,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = palette.accentColor,
                        ) {
                            Text(
                                text = mapel.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = slide.judulSlide.ifBlank { judulMateri },
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.titleColor,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                        )

                        if (slide.isiSlide.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = slide.isiSlide,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                                color = palette.bodyColor,
                                textAlign = TextAlign.Center,
                            )
                        }

                        if (hasImage) {
                            Spacer(modifier = Modifier.height(18.dp))
                            SlideImageBox(
                                gambarUri = slide.gambarUri,
                                drawableRes = drawableRes,
                                contentDescription = slide.judulSlide.ifBlank { judulMateri },
                                palette = palette,
                            )
                        }

                        if (totalPages > 1) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = CardWhite.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, palette.borderColor),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Swipe,
                                        contentDescription = null,
                                        tint = palette.accentColor,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Geser untuk mulai membaca",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.accentColor,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    } else {
                        // Content Slide Layout
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.accentSoftColor,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        tint = palette.accentColor,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Halaman $pageNumber dari $totalPages",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.accentColor,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = slide.judulSlide.ifBlank { "Bagian $pageNumber" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.titleColor,
                            fontWeight = FontWeight.ExtraBold,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(palette.accentColor),
                        )

                        if (hasImage) {
                            Spacer(modifier = Modifier.height(16.dp))
                            SlideImageBox(
                                gambarUri = slide.gambarUri,
                                drawableRes = drawableRes,
                                contentDescription = slide.judulSlide,
                                palette = palette,
                            )
                        }

                        if (slide.isiSlide.isNotBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = slide.isiSlide,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 26.sp,
                                ),
                                color = palette.bodyColor,
                            )
                        }
                    }

                    // Show optional teacher note on the last slide
                    if (!catatanGuru.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = CardWhite.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "Catatan Guru",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Slate900,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = catatanGuru,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate700,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideImageBox(
    gambarUri: String?,
    drawableRes: Int?,
    contentDescription: String,
    palette: SlideThemePalette,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 220.dp),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, palette.borderColor),
    ) {
        when {
            !gambarUri.isNullOrBlank() -> {
                AsyncImage(
                    model = gambarUri,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 220.dp)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            }
            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 220.dp)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            }
        }
    }
}

@Composable
private fun SlideThemeDecoration(
    palette: SlideThemePalette,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (palette.tema) {
            TemaSlide.NATURE -> {
                // Soft rolling hills at bottom & leaf arcs at top-right
                val hillPath = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.88f)
                    quadraticTo(w * 0.35f, h * 0.80f, w * 0.72f, h * 0.90f)
                    quadraticTo(w * 0.88f, h * 0.94f, w, h * 0.86f)
                    lineTo(w, h)
                    close()
                }
                drawPath(hillPath, color = palette.decorColorPrimary)

                drawCircle(
                    color = palette.decorColorSecondary,
                    radius = w * 0.16f,
                    center = Offset(w * 0.92f, h * 0.08f),
                )
            }
            TemaSlide.MODERN -> {
                // Clean geometric corner circles & subtle diagonal line
                drawCircle(
                    color = palette.decorColorPrimary,
                    radius = w * 0.22f,
                    center = Offset(w * 0.96f, h * 0.06f),
                )
                drawCircle(
                    color = palette.decorColorSecondary,
                    radius = w * 0.14f,
                    center = Offset(w * 0.06f, h * 0.94f),
                )
                drawLine(
                    color = palette.decorColorPrimary,
                    start = Offset(w * 0.72f, 0f),
                    end = Offset(w, h * 0.22f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round,
                )
            }
            TemaSlide.PLAYFUL -> {
                // Cheerful floating bubbles & confetti dots
                drawCircle(
                    color = palette.decorColorPrimary,
                    radius = w * 0.15f,
                    center = Offset(w * 0.90f, h * 0.10f),
                )
                drawCircle(
                    color = palette.decorColorSecondary,
                    radius = w * 0.10f,
                    center = Offset(w * 0.10f, h * 0.12f),
                )
                drawCircle(
                    color = palette.decorColorPrimary,
                    radius = w * 0.12f,
                    center = Offset(w * 0.14f, h * 0.90f),
                )
                drawCircle(
                    color = palette.decorColorSecondary,
                    radius = 12f,
                    center = Offset(w * 0.82f, h * 0.84f),
                )
            }
            TemaSlide.CLASSIC -> {
                // Subtle classic inner frame ornament
                val inset = 22f
                drawRoundRect(
                    color = palette.decorColorPrimary,
                    topLeft = Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(w - inset * 2, h - inset * 2),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(32f, 32f),
                    style = Stroke(width = 3f),
                )
                drawCircle(
                    color = palette.decorColorSecondary,
                    radius = w * 0.08f,
                    center = Offset(w * 0.90f, h * 0.92f),
                )
            }
        }
    }
}
