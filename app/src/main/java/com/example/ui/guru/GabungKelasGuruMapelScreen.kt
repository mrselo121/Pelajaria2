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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.model.Kelas
import com.example.model.PenugasanGuruMapel
import com.example.model.StatusPenugasan
import com.example.ui.PelajariaUiState
import com.example.ui.components.CustomTopBar
import com.example.ui.components.MapelBadge
import com.example.ui.components.MapelThemeHelper
import com.example.ui.components.PelajariaCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GabungKelasGuruMapelScreen(
    uiState: PelajariaUiState,
    onBackClick: () -> Unit,
    onCariKelas: (String) -> Kelas?,
    onKirimPermintaan: (kelasId: String, mapelTerpilih: List<String>) -> Unit,
    onSimulasikanDisetujui: (penugasanId: String) -> Unit,
    onBukaDashboardKelas: (kelasId: String) -> Unit,
    onMessageShown: () -> Unit,
) {
    var kodeKelas by remember { mutableStateOf("PLJ4B829") }
    val selectedMapel = remember { mutableStateListOf<String>() }
    val snackbarHostState = remember { SnackbarHostState() }

    val kelasDitemukan = remember(kodeKelas, uiState.daftarKelasSekolah) {
        onCariKelas(kodeKelas)
    }

    val availableMapel = remember {
        listOf("IPA", "Matematika", "Bahasa Indonesia", "IPS")
    }

    LaunchedEffect(uiState.pendingTeacherMessage) {
        val msg = uiState.pendingTeacherMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onMessageShown()
        }
    }

    Scaffold(
        containerColor = SoftOffWhite,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CustomTopBar(
                title = "Penugasan Kelas",
                subtitle = uiState.akunGuruMapel.nama,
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
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Card 1: Cari & Ajukan Gabung Kelas via Kode
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Gabung Kelas dengan Kode",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Satu kelas memiliki satu kode kelas. Masukkan kode dari pihak sekolah, lalu pilih mata pelajaran yang Anda ampu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = kodeKelas,
                            onValueChange = { kodeKelas = it.uppercase().take(12) },
                            label = { Text("Kode Kelas") },
                            placeholder = { Text("Contoh: PLJ4B829 atau PLJ5A314") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_kode_kelas_guru_mapel"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalBlue,
                                unfocusedBorderColor = CardBorder,
                            ),
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuickCodePill(
                                label = "Kelas 4B (PLJ4B829)",
                                onClick = { kodeKelas = "PLJ4B829" },
                            )
                            QuickCodePill(
                                label = "Kelas 5A (PLJ5A314)",
                                onClick = { kodeKelas = "PLJ5A314" },
                            )
                        }

                        if (kelasDitemukan != null) {
                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = RoyalBlueSoft,
                                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Kelas Ditemukan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = kelasDitemukan.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Slate900,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "Wali Kelas: ${kelasDitemukan.waliKelas}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate700,
                                        )
                                    }

                                    StatusPillBadge(
                                        text = "${kelasDitemukan.jumlahMurid} Murid",
                                        textColor = RoyalBlue,
                                        backgroundColor = CardWhite,
                                        icon = Icons.Rounded.Group,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Pilih Mata Pelajaran yang Ingin Diampu",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate900,
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                availableMapel.forEach { mapel ->
                                    val isSelected = selectedMapel.contains(mapel)
                                    val style = MapelThemeHelper.getStyle(mapel)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) selectedMapel.remove(mapel)
                                            else selectedMapel.add(mapel)
                                        },
                                        modifier = Modifier.testTag("pilih_mapel_chip_$mapel"),
                                        label = {
                                            Text(
                                                text = mapel,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = style.icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = CardWhite,
                                            selectedContainerColor = style.backgroundColor,
                                            selectedLabelColor = style.accentColor,
                                            selectedLeadingIconColor = style.accentColor,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = CardBorder,
                                            selectedBorderColor = style.accentColor,
                                        ),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            PrimaryButton(
                                text = "Kirim Permintaan Bergabung",
                                icon = Icons.Rounded.Send,
                                enabled = selectedMapel.isNotEmpty(),
                                testTag = "kirim_permintaan_guru_mapel_button",
                                onClick = {
                                    onKirimPermintaan(kelasDitemukan.id, selectedMapel.toList())
                                    selectedMapel.clear()
                                },
                            )
                        } else if (kodeKelas.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Kode kelas belum ditemukan. Coba PLJ4B829 atau PLJ5A314.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                    }
                }

                val penugasanGuruAktif = uiState.daftarPenugasanGuruMapel.filter {
                    it.guruId == uiState.akunGuruMapel.id
                }

                // Section Header: Daftar Penugasan
                item {
                    Text(
                        text = "Kelas & Penugasan Anda (${penugasanGuruAktif.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                }

                items(penugasanGuruAktif, key = { it.id }) { penugasan ->
                    val kelasObj = uiState.daftarKelasSekolah.find { it.id == penugasan.kelasId }
                    if (kelasObj != null) {
                        PenugasanCard(
                            kelas = kelasObj,
                            penugasan = penugasan,
                            onSimulasikanDisetujui = { onSimulasikanDisetujui(penugasan.id) },
                            onBukaDashboard = { onBukaDashboardKelas(kelasObj.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCodePill(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50.dp),
        color = SoftOffWhite,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = RoyalBlue,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PenugasanCard(
    kelas: Kelas,
    penugasan: PenugasanGuruMapel,
    onSimulasikanDisetujui: () -> Unit,
    onBukaDashboard: () -> Unit,
) {
    val isApproved = penugasan.status == StatusPenugasan.DISETUJUI

    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = kelas.nama,
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900,
                )
                Text(
                    text = "Kode: ${kelas.kodeKelas} • ${kelas.waliKelas}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
            }

            if (isApproved) {
                StatusPillBadge(
                    text = "Disetujui",
                    textColor = EmeraldGreen,
                    backgroundColor = EmeraldGreenSoft,
                    icon = Icons.Rounded.CheckCircle,
                )
            } else {
                StatusPillBadge(
                    text = "Menunggu Persetujuan",
                    textColor = AccentAmberDark,
                    backgroundColor = AccentAmberSoft,
                    icon = Icons.Rounded.HourglassTop,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Mata Pelajaran Diampu:",
            style = MaterialTheme.typography.labelSmall,
            color = Slate500,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            penugasan.mapelDiampu.forEach { mapel ->
                MapelBadge(mapel = mapel)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isApproved) {
            Button(
                onClick = onBukaDashboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("buka_dashboard_guru_mapel_${kelas.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = "Masuk Dashboard ${kelas.nama}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            OutlinedButton(
                onClick = onSimulasikanDisetujui,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("simulasi_persetujuan_button_${penugasan.id}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldGreen),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGreen),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Simulasikan Persetujuan Sekolah",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
