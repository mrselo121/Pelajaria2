package com.example.ui.guru

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PdfValidationHelper
import com.example.model.MateriTugas
import com.example.model.SlideMateri
import com.example.model.Soal
import com.example.model.StatusPublikasiMateri
import com.example.ui.components.CustomTopBar
import com.example.ui.components.MapelBadge
import com.example.ui.components.PdfDualReaderContainer
import com.example.ui.components.PelajariaCard
import com.example.ui.components.SlideMateriViewer
import com.example.ui.components.SlideThemeHelper
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SecondaryTealSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailMateriGuruScreen(
    materi: MateriTugas?,
    onBackClick: () -> Unit,
    onOpenRekapNilai: (String) -> Unit,
    onToggleStatusPublikasi: (String, StatusPublikasiMateri) -> Unit = { _, _ -> },
) {
    var showSlidePreview by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            CustomTopBar(
                title = "Detail Materi & Soal",
                subtitle = materi?.mapel,
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        if (materi == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Materi tidak ditemukan atau sudah dihapus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500,
                )
            }
            return@Scaffold
        }

        val slides = remember(materi) { materi.slidesEfektif }
        val themePalette = SlideThemeHelper.getPalette(materi.temaSlide)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MapelBadge(mapel = materi.mapel)
                            Text(
                                text = materi.tanggalTerbit,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = materi.judul,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Slate900,
                            fontWeight = FontWeight.ExtraBold,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (materi.isPdfMateri && materi.pdfAttachment != null) {
                                StatusPillBadge(
                                    text = "Dokumen PDF • ${materi.pdfAttachment.pageCount} Hal",
                                    textColor = ErrorRed,
                                    backgroundColor = ErrorRedSoft,
                                    icon = Icons.Rounded.PictureAsPdf,
                                )
                                StatusPillBadge(
                                    text = PdfValidationHelper.formatFileSize(materi.pdfAttachment.fileSizeBytes),
                                    textColor = Slate700,
                                    backgroundColor = Slate100,
                                    icon = Icons.Rounded.Description,
                                )
                            } else {
                                StatusPillBadge(
                                    text = if (materi.adaSoal) "Materi + Soal (${materi.daftarSoal.size})" else "Materi Saja",
                                    textColor = if (materi.adaSoal) RoyalBlue else SecondaryTeal,
                                    backgroundColor = if (materi.adaSoal) RoyalBlueSoft else SecondaryTealSoft,
                                    icon = if (materi.adaSoal) Icons.Rounded.Quiz else Icons.Rounded.AutoStories,
                                )
                                StatusPillBadge(
                                    text = "${slides.size} Slide",
                                    textColor = Slate700,
                                    backgroundColor = Slate100,
                                    icon = Icons.Rounded.Layers,
                                )
                                StatusPillBadge(
                                    text = "Tema ${materi.temaSlide.label}",
                                    textColor = themePalette.accentColor,
                                    backgroundColor = themePalette.accentSoftColor,
                                    icon = Icons.Rounded.Palette,
                                )
                            }
                            StatusPillBadge(
                                text = materi.statusPublikasi.label,
                                textColor = if (materi.statusPublikasi == StatusPublikasiMateri.DITERBITKAN) {
                                    EmeraldGreen
                                } else {
                                    AccentAmberDark
                                },
                                backgroundColor = if (materi.statusPublikasi == StatusPublikasiMateri.DITERBITKAN) {
                                    EmeraldGreenSoft
                                } else {
                                    AccentAmberSoft
                                },
                                icon = if (materi.statusPublikasi == StatusPublikasiMateri.DITERBITKAN) {
                                    Icons.Rounded.Public
                                } else {
                                    Icons.Rounded.Save
                                },
                            )
                        }

                        if (materi.deskripsiEfektif.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = materi.deskripsiEfektif,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate700,
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Slate500,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${if (materi.statusPublikasi == StatusPublikasiMateri.DITERBITKAN) "Diterbitkan" else "Disimpan"} oleh ${materi.namaPembuat}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { showSlidePreview = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_pratinjau_slide_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBlue,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (materi.isPdfMateri) "Buka PDF" else "Buka Slide",
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            OutlinedButton(
                                onClick = { onOpenRekapNilai(materi.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_rekap_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Assessment,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (materi.adaSoal) "Rekap Nilai" else "Status Baca",
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val nextStatus = if (materi.statusPublikasi == StatusPublikasiMateri.DITERBITKAN) {
                            StatusPublikasiMateri.DRAF
                        } else {
                            StatusPublikasiMateri.DITERBITKAN
                        }
                        OutlinedButton(
                            onClick = { onToggleStatusPublikasi(materi.id, nextStatus) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("toggle_status_publikasi_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorder),
                        ) {
                            Text(
                                text = if (nextStatus == StatusPublikasiMateri.DITERBITKAN) {
                                    "Terbitkan ke Murid"
                                } else {
                                    "Pindahkan ke Draf"
                                },
                                color = RoyalBlue,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                if (materi.isPdfMateri && materi.pdfAttachment != null) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Dokumen PDF Terlampir",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Nama file: ${materi.pdfAttachment.fileName}\nJumlah halaman: ${materi.pdfAttachment.pageCount} halaman\nKetuk \"Buka PDF\" di atas untuk membaca dalam Mode Dokumen, Mode Slide, atau mengunduh PDF.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate700,
                            )
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "Rincian Slide Materi (${slides.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    itemsIndexed(slides, key = { index, slide -> "${slide.id}-$index" }) { index, slide ->
                        DetailSlideCard(index = index + 1, slide = slide)
                    }
                }

                item {
                    Text(
                        text = if (materi.adaSoal) {
                            "Daftar Latihan Soal (${materi.daftarSoal.size})"
                        } else {
                            "Latihan Soal"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                if (!materi.adaSoal) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Materi ini berjenis Materi Saja dan tidak memiliki latihan soal.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate500,
                            )
                        }
                    }
                } else {
                    itemsIndexed(materi.daftarSoal, key = { index, soal -> "${soal.id}-$index" }) { index, soal ->
                        DetailSoalCard(nomor = index + 1, soal = soal)
                    }
                }
            }
        }
    }

    if (showSlidePreview && materi != null) {
        Dialog(
            onDismissRequest = { showSlidePreview = false },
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = materi.judul,
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (materi.isPdfMateri) {
                                    "Pratinjau Dokumen PDF (Mode Dokumen & Mode Slide)"
                                } else {
                                    "Tampilan Slide Murid • Tema ${materi.temaSlide.label}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                        IconButton(onClick = { showSlidePreview = false }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup Pratinjau",
                                tint = Slate900,
                            )
                        }
                    }

                    if (materi.isPdfMateri && materi.pdfAttachment != null) {
                        PdfDualReaderContainer(
                            document = materi.pdfAttachment,
                            judulMateri = materi.judul,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        SlideMateriViewer(
                            slides = materi.slidesEfektif,
                            tema = materi.temaSlide,
                            mapel = materi.mapel,
                            judulMateri = materi.judul,
                            catatanGuru = materi.catatanGuru,
                            isPreviewMode = true,
                            onBackToListClick = { showSlidePreview = false },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSlideCard(
    index: Int,
    slide: SlideMateri,
) {
    PelajariaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPillBadge(
                text = if (index == 1) "Slide $index • Sampul" else "Slide $index",
                textColor = RoyalBlue,
                backgroundColor = RoyalBlueSoft,
            )
            if (!slide.gambarUri.isNullOrBlank() || !slide.gambarResKey.isNullOrBlank()) {
                Text(
                    text = "Ada gambar pendukung",
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryTeal,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (slide.judulSlide.isNotBlank()) {
            Text(
                text = slide.judulSlide,
                style = MaterialTheme.typography.titleMedium,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        Text(
            text = slide.isiSlide,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate700,
        )
    }
}

@Composable
private fun DetailSoalCard(
    nomor: Int,
    soal: Soal,
) {
    val labels = listOf("A", "B", "C", "D", "E", "F")
    PelajariaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Soal $nomor",
                style = MaterialTheme.typography.labelMedium,
                color = RoyalBlue,
                fontWeight = FontWeight.Bold,
            )
            StatusPillBadge(
                text = soal.tipeSoal.label,
                textColor = RoyalBlue,
                backgroundColor = RoyalBlueSoft,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = soal.pertanyaan,
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (soal.pilihan.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                soal.pilihan.forEachIndexed { idx, opsi ->
                    val isCorrect = soal.kunciTerverifikasi && idx == soal.kunciJawabanIndex
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCorrect) EmeraldGreenSoft else CardWhite,
                        border = BorderStroke(1.dp, if (isCorrect) EmeraldGreen else CardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${labels.getOrElse(idx) { "${idx + 1}" }}. $opsi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCorrect) EmeraldGreen else Slate700,
                                fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Jawaban Benar",
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = if (soal.kunciJawabanTeks.isNotBlank()) EmeraldGreenSoft else Slate100,
                border = BorderStroke(
                    1.dp,
                    if (soal.kunciJawabanTeks.isNotBlank()) EmeraldGreen else CardBorder,
                ),
            ) {
                Text(
                    text = if (soal.kunciJawabanTeks.isNotBlank()) {
                        "Kunci / Panduan Jawaban: ${soal.kunciJawabanTeks}"
                    } else {
                        "Soal ${soal.tipeSoal.label} (jawaban terbuka diperiksa guru)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (soal.kunciJawabanTeks.isNotBlank()) EmeraldGreen else Slate700,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        if (soal.pembahasan.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Slate100,
            ) {
                Text(
                    text = "Pembahasan: ${soal.pembahasan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}
