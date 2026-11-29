package com.example.ui.tk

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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.KelasTk
import com.example.ui.PelajariaUiState
import com.example.ui.components.CustomTopBar
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SecondaryTealSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

@Composable
fun PilihKelasPendampingScreen(
    uiState: PelajariaUiState,
    kelasPenugasan: List<KelasTk>,
    onBackClick: () -> Unit,
    onPilihKelas: (String) -> Unit,
) {
    val guru = uiState.activeGuruTk

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            CustomTopBar(
                title = "Pilih Kelas Pendampingan",
                subtitle = guru.nama,
                onBackClick = onBackClick,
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
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SecondaryTealSoft,
                        border = BorderStroke(1.dp, SecondaryTeal.copy(alpha = 0.25f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = SecondaryTeal,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = "Penugasan Resmi Guru Pendamping",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SecondaryTeal,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Anda hanya dapat melihat dan membantu kelas TK yang ditetapkan kepada ${guru.nama}. Pilih salah satu kelas di bawah untuk mulai bertugas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate700,
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Kelas yang Anda Dampingi (${kelasPenugasan.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                }

                items(kelasPenugasan, key = { it.id }) { kelasTk ->
                    val jumlahAnak = uiState.daftarAnakTk.count { it.kelasTkId == kelasTk.id }
                    val isTkA = kelasTk.kelompok.contains("A")
                    val accent = if (isTkA) SecondaryTeal else RoyalBlue
                    val softBg = if (isTkA) SecondaryTealSoft else RoyalBlueSoft

                    PelajariaCard(
                        onClick = { onPilihKelas(kelasTk.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pendamping_kelas_card_${kelasTk.id}"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                modifier = Modifier.size(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = softBg,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChildCare,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                StatusPillBadge(
                                    text = kelasTk.kelompok,
                                    textColor = accent,
                                    backgroundColor = softBg,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${kelasTk.kelompok} — ${kelasTk.nama}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Guru Kelas: ${kelasTk.guruKelasNama}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate700,
                                )
                            }

                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = CircleShape,
                                color = SoftOffWhite,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                        contentDescription = "Masuk ${kelasTk.nama}",
                                        tint = Slate500,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPillBadge(
                                text = "$jumlahAnak Anak",
                                textColor = RoyalBlue,
                                backgroundColor = RoyalBlueSoft,
                                icon = Icons.Rounded.Group,
                            )
                            StatusPillBadge(
                                text = "Pendamping: ${kelasTk.guruPendampingNama}",
                                textColor = AccentAmberDark,
                                backgroundColor = AccentAmberSoft,
                            )
                        }
                    }
                }
            }
        }
    }
}
