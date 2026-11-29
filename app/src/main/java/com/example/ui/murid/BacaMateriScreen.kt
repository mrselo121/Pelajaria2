package com.example.ui.murid

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.HasilKuis
import com.example.model.MateriTugas
import com.example.model.PdfReadMode
import com.example.model.StatusBacaMateri
import com.example.model.StatusMembaca
import com.example.model.StatusPengerjaanSoal
import com.example.ui.components.PdfDualReaderContainer
import com.example.ui.components.SlideMateriViewer
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

@Composable
fun BacaMateriScreen(
    materi: MateriTugas?,
    hasilKuis: HasilKuis?,
    statusBacaMateri: StatusBacaMateri? = null,
    statusMembaca: StatusMembaca = StatusMembaca.BELUM_DIBACA,
    statusSoal: StatusPengerjaanSoal = StatusPengerjaanSoal.BELUM_DIKERJAKAN,
    onMarkAsRead: (String) -> Unit = {},
    onSimpanProgresPdf: (materiId: String, pageIndex: Int, mode: PdfReadMode) -> Unit = { _, _, _ -> },
    onBackClick: () -> Unit,
    onMulaiLatihan: (String) -> Unit,
) {
    if (materi == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Materi tidak ditemukan.")
        }
        return
    }

    LaunchedEffect(materi.id) {
        onMarkAsRead(materi.id)
    }

    val savedInitialPage = remember(materi.id) { statusBacaMateri?.halamanTerakhir ?: 0 }
    val savedInitialMode = remember(materi.id) { statusBacaMateri?.modeBacaTerakhir ?: PdfReadMode.DOKUMEN }

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftOffWhite)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("baca_materi_back_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(CardWhite, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = Slate900,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = materi.judul,
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (materi.isPdfMateri) {
                                "Pilih Mode Dokumen atau Mode Slide"
                            } else {
                                "Geser layar untuk membaca slide"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (statusMembaca == StatusMembaca.SUDAH_DIBACA) {
                    StatusPillBadge(
                        text = "Sudah Dibaca",
                        textColor = EmeraldGreen,
                        backgroundColor = EmeraldGreenSoft,
                        icon = Icons.Rounded.CheckCircle,
                    )
                }
            }
        },
        bottomBar = {
            if (materi.isPdfMateri && materi.adaSoal) {
                Surface(
                    color = CardWhite,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (hasilKuis != null || statusSoal == StatusPengerjaanSoal.SELESAI) {
                            StatusPillBadge(
                                text = "Latihan Selesai • Nilai: ${hasilKuis?.skor ?: 0}",
                                textColor = EmeraldGreen,
                                backgroundColor = EmeraldGreenSoft,
                                icon = Icons.Rounded.CheckCircle,
                            )
                        } else {
                            Button(
                                onClick = { onMulaiLatihan(materi.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("mulai_latihan_pdf_button"),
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
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (statusSoal == StatusPengerjaanSoal.SEDANG_DIKERJAKAN) {
                                        "Lanjutkan Latihan (${materi.daftarSoal.size} Soal)"
                                    } else {
                                        "Mulai Latihan (${materi.daftarSoal.size} Soal)"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .let { base ->
                    if (materi.isPdfMateri && materi.adaSoal) base else base.navigationBarsPadding()
                },
            contentAlignment = Alignment.TopCenter,
        ) {
            if (materi.isPdfMateri && materi.pdfAttachment != null) {
                PdfDualReaderContainer(
                    document = materi.pdfAttachment,
                    judulMateri = materi.judul,
                    initialPageIndex = savedInitialPage,
                    initialMode = savedInitialMode,
                    showResumePrompt = savedInitialPage > 0,
                    onProgressChanged = { pageIdx, mode ->
                        onSimpanProgresPdf(materi.id, pageIdx, mode)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                )
            } else {
                SlideMateriViewer(
                    slides = materi.slidesEfektif,
                    tema = materi.temaSlide,
                    mapel = materi.mapel,
                    judulMateri = materi.judul,
                    catatanGuru = materi.catatanGuru,
                    isPreviewMode = false,
                    adaSoal = materi.adaSoal,
                    jumlahSoal = materi.daftarSoal.size,
                    skorSelesai = if (hasilKuis != null || statusSoal == StatusPengerjaanSoal.SELESAI) {
                        hasilKuis?.skor ?: 0
                    } else {
                        null
                    },
                    sedangDikerjakan = statusSoal == StatusPengerjaanSoal.SEDANG_DIKERJAKAN,
                    onBackToListClick = onBackClick,
                    onMulaiLatihanClick = { onMulaiLatihan(materi.id) },
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                )
            }
        }
    }
}
