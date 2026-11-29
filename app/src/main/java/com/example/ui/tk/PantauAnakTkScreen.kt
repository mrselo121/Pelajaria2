package com.example.ui.tk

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.KategoriPerkembanganTk
import com.example.model.KehadiranTk
import com.example.ui.PelajariaUiState
import com.example.ui.components.CustomTopBar
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.SoftPurple
import com.example.ui.theme.SoftPurpleSoft

@Composable
fun PantauAnakTkScreen(
    uiState: PelajariaUiState,
    onBackClick: () -> Unit,
    onSwitchRoleClick: () -> Unit,
) {
    val anak = uiState.daftarAnakTk.find { it.id == uiState.selectedOrtuAnakTkId }
        ?: uiState.daftarAnakTk.first()
    val kelasTk = uiState.daftarKelasTk.find { it.id == anak.kelasTkId }
        ?: uiState.daftarKelasTk.first()
    val dokumentasiDibagikan = uiState.daftarDokumentasiTk.filter {
        it.kelasTkId == kelasTk.id && it.dibagikanKeOrtu
    }
    val catatanAnak = uiState.daftarCatatanPerkembanganTk.filter { it.anakId == anak.id }
    val pengumumanKelas = uiState.daftarPengumumanTk.filter { it.kelasTkId == kelasTk.id }

    val initials = anak.namaLengkap
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            CustomTopBar(
                title = "Perkembangan Anak TK",
                onBackClick = onBackClick,
                actions = {
                    TextButton(
                        onClick = onSwitchRoleClick,
                        modifier = Modifier.testTag("tk_ortu_switch_role_button"),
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
                // Child Profile + Class & Teachers Card
                item {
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
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                                            text = anak.namaLengkap,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Text(
                                            text = "${kelasTk.kelompok} — ${kelasTk.nama}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.92f),
                                        )
                                        Text(
                                            text = "Guru Kelas: ${kelasTk.guruKelasNama} • Pendamping: ${kelasTk.guruPendampingNama}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Kehadiran Hari Ini",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Slate900,
                                        )

                                        val (bg, fg, icon) = when (anak.kehadiranHariIni) {
                                            KehadiranTk.HADIR -> Triple(EmeraldGreenSoft, EmeraldGreen, Icons.Rounded.CheckCircle)
                                            KehadiranTk.IZIN -> Triple(AccentAmberSoft, AccentAmberDark, Icons.Rounded.Schedule)
                                            KehadiranTk.BELUM_HADIR -> Triple(Slate100, Slate500, Icons.Rounded.Schedule)
                                        }
                                        StatusPillBadge(
                                            text = anak.kehadiranHariIni.label,
                                            textColor = fg,
                                            backgroundColor = bg,
                                            icon = icon,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Pengumuman / Pesan dari Guru
                if (pengumumanKelas.isNotEmpty()) {
                    item {
                        Text(
                            text = "Pesan dari Guru Kelas",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                        )
                    }
                    items(pengumumanKelas, key = { it.id }) { info ->
                        TkPengumumanCard(pengumuman = info)
                    }
                }

                // Catatan Perkembangan Anak (3 Kategori PAUD, deskriptif & mudah dipahami)
                item {
                    Column {
                        Text(
                            text = "Perkembangan ${anak.namaPanggilan}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                        )
                        Text(
                            text = "Catatan pengamatan harian guru dengan bahasa sederhana",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                    }
                }

                items(KategoriPerkembanganTk.entries) { kategori ->
                    val catatanKategori = catatanAnak.filter { it.kategori == kategori }
                    val (bg, fg) = when (kategori) {
                        KategoriPerkembanganTk.NILAI_AGAMA -> EmeraldGreenSoft to EmeraldGreen
                        KategoriPerkembanganTk.JATI_DIRI -> AccentAmberSoft to AccentAmberDark
                        KategoriPerkembanganTk.LITERASI_STEAM -> SoftPurpleSoft to SoftPurple
                    }

                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChildCare,
                                    contentDescription = null,
                                    tint = fg,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = kategori.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = kategori.deskripsiSingkat,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (catatanKategori.isEmpty()) {
                            Text(
                                text = "Ananda mengikuti kegiatan dengan baik. Catatan terbaru sedang disiapkan oleh guru.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate700,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                catatanKategori.forEach { itemCatatan ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = SoftOffWhite,
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = itemCatatan.catatan,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Slate900,
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${itemCatatan.tanggal} • ${itemCatatan.namaPencatat}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Slate500,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Dokumentasi Kegiatan & Foto Aktivitas di Sekolah
                item {
                    Text(
                        text = "Dokumentasi Kegiatan di Sekolah (${dokumentasiDibagikan.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                }

                items(dokumentasiDibagikan, key = { it.id }) { dok ->
                    TkDokumentasiCard(dokumentasi = dok)
                }
            }
        }
    }
}
