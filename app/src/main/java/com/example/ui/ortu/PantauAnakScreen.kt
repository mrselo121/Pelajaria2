package com.example.ui.ortu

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.HasilKuis
import com.example.model.MateriTugas
import com.example.model.StatusMembaca
import com.example.model.StatusPengerjaanSoal
import com.example.ui.PelajariaUiState
import com.example.ui.components.CustomTopBar
import com.example.ui.components.MapelBadge
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SecondaryTealSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WarmOrangeSoft
import kotlin.math.roundToInt

@Composable
fun PantauAnakScreen(
    uiState: PelajariaUiState,
    onBackClick: () -> Unit,
    onSwitchRoleClick: () -> Unit,
) {
    val anak = uiState.selectedOrtuMurid
    val daftarMateri = uiState.daftarMateri
    val daftarTugasDenganSoal = daftarMateri.filter { it.adaSoal }
    val hasilAnakList = uiState.daftarHasilKuis.filter { it.muridId == anak.id }
    val jumlahSelesai = daftarTugasDenganSoal.count { materi ->
        hasilAnakList.any { it.materiId == materi.id }
    }
    val totalTugas = daftarTugasDenganSoal.size.coerceAtLeast(1)
    val progress = jumlahSelesai.toFloat() / totalTugas.toFloat()
    val rataRataNilai = if (hasilAnakList.isNotEmpty()) {
        hasilAnakList.map { it.skor }.average().roundToInt()
    } else {
        0
    }
    val materiTerbaru = daftarMateri.firstOrNull()

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            CustomTopBar(
                title = "Progres Belajar Anak",
                onBackClick = onBackClick,
                actions = {
                    TextButton(
                        onClick = onSwitchRoleClick,
                        modifier = Modifier.testTag("ortu_switch_role_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = SecondaryTeal,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ganti Peran",
                            style = MaterialTheme.typography.labelLarge,
                            color = SecondaryTeal,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Child Profile Summary Card
                item {
                    val initials = anak.namaLengkap
                        .split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 3.dp,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(SecondaryTeal, RoyalBlue),
                                    ),
                                )
                                .padding(20.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(56.dp),
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.22f),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = initials,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${anak.namaLengkap} • ${uiState.kelas.nama}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Wali Kelas: ${uiState.kelas.waliKelas}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Tugas Soal Diselesaikan",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Slate500,
                                                )
                                                Text(
                                                    text = "$jumlahSelesai dari ${daftarTugasDenganSoal.size} Tugas Selesai",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = Slate900,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }

                                            if (hasilAnakList.isNotEmpty()) {
                                                StatusPillBadge(
                                                    text = "Rata-rata: $rataRataNilai",
                                                    textColor = AccentAmber,
                                                    backgroundColor = AccentAmberSoft,
                                                    icon = Icons.Rounded.Star,
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(50.dp)),
                                            color = SecondaryTeal,
                                            trackColor = SecondaryTealSoft,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Highlight Card: Yang Dipelajari Minggu Ini
                if (materiTerbaru != null) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = SecondaryTealSoft,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoStories,
                                            contentDescription = null,
                                            tint = SecondaryTeal,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "Yang Dipelajari Minggu Ini",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MapelBadge(mapel = materiTerbaru.mapel)
                                Text(
                                    text = materiTerbaru.tanggalTerbit,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = materiTerbaru.judul,
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate900,
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = materiTerbaru.pengantar,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate700,
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Riwayat Tugas & Nilai Anak",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(daftarMateri, key = { it.id }) { materi ->
                    val hasil = hasilAnakList.find { it.materiId == materi.id }
                    val statusMembaca = uiState.getStatusMembaca(anak.id, materi.id)
                    val statusSoal = uiState.getStatusPengerjaanSoal(anak.id, materi.id)
                    OrtuRiwayatTugasCard(
                        materi = materi,
                        statusMembaca = statusMembaca,
                        statusSoal = statusSoal,
                        hasil = hasil,
                    )
                }
            }
        }
    }
}

@Composable
private fun OrtuRiwayatTugasCard(
    materi: MateriTugas,
    statusMembaca: StatusMembaca,
    statusSoal: StatusPengerjaanSoal,
    hasil: HasilKuis?,
) {
    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MapelBadge(mapel = materi.mapel)

            if (!materi.adaSoal) {
                if (statusMembaca == StatusMembaca.SUDAH_DIBACA) {
                    StatusPillBadge(
                        text = StatusMembaca.SUDAH_DIBACA.label,
                        textColor = EmeraldGreen,
                        backgroundColor = EmeraldGreenSoft,
                        icon = Icons.Rounded.MenuBook,
                    )
                } else {
                    StatusPillBadge(
                        text = StatusMembaca.BELUM_DIBACA.label,
                        textColor = Slate500,
                        backgroundColor = Slate100,
                        icon = Icons.Rounded.Schedule,
                    )
                }
            } else {
                when (statusSoal) {
                    StatusPengerjaanSoal.SELESAI -> {
                        StatusPillBadge(
                            text = "Selesai • Nilai ${hasil?.skor ?: 0}",
                            textColor = EmeraldGreen,
                            backgroundColor = EmeraldGreenSoft,
                            icon = Icons.Rounded.CheckCircle,
                        )
                    }
                    StatusPengerjaanSoal.SEDANG_DIKERJAKAN -> {
                        StatusPillBadge(
                            text = StatusPengerjaanSoal.SEDANG_DIKERJAKAN.label,
                            textColor = WarmOrange,
                            backgroundColor = WarmOrangeSoft,
                            icon = Icons.Rounded.EditNote,
                        )
                    }
                    StatusPengerjaanSoal.BELUM_DIKERJAKAN -> {
                        StatusPillBadge(
                            text = StatusPengerjaanSoal.BELUM_DIKERJAKAN.label,
                            textColor = WarmOrange,
                            backgroundColor = WarmOrangeSoft,
                            icon = Icons.Rounded.Schedule,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = materi.judul,
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(4.dp))

        val subtitleText = when {
            !materi.adaSoal -> "Materi Bacaan • Diterbitkan: ${materi.tanggalTerbit}"
            hasil != null -> "${statusMembaca.label} • Diselesaikan: ${hasil.waktuSelesai}"
            else -> "${statusMembaca.label} • ${materi.daftarSoal.size} soal latihan"
        }
        Text(
            text = subtitleText,
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
        )
    }
}
