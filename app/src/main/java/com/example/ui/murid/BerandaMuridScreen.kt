package com.example.ui.murid

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.HasilKuis
import com.example.model.MateriTugas
import com.example.model.StatusBacaMateri
import com.example.model.StatusMembaca
import com.example.model.StatusPengerjaanSoal
import com.example.model.StatusPublikasiMateri
import com.example.ui.PelajariaUiState
import com.example.ui.components.MapelThemeHelper
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WarmOrangeSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaMuridScreen(
    uiState: PelajariaUiState,
    onBackClick: () -> Unit,
    onSwitchRoleClick: () -> Unit,
    onOpenMateri: (String) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("Semua") }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val activeKelasMurid = remember(uiState.daftarKelasSekolah, uiState.activeMurid.kelasId, uiState.kelas) {
        uiState.daftarKelasSekolah.find { it.id == uiState.activeMurid.kelasId } ?: uiState.kelas
    }

    val filteredMateri = remember(
        uiState.daftarMateri,
        uiState.activeMurid.kelasId,
        selectedFilter,
    ) {
        val scopedForClass = uiState.daftarMateri.filter { materi ->
            materi.kelasId == uiState.activeMurid.kelasId &&
                materi.statusPublikasi == StatusPublikasiMateri.DITERBITKAN
        }
        if (selectedFilter == "Semua") {
            scopedForClass
        } else {
            scopedForClass.filter {
                it.mapel.equals(selectedFilter, ignoreCase = true)
            }
        }
    }

    Scaffold(
        containerColor = SoftOffWhite,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = activeKelasMurid.nama,
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("murid_back_button"),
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
                },
                actions = {
                    TextButton(
                        onClick = onSwitchRoleClick,
                        modifier = Modifier.testTag("murid_switch_role_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ganti Peran",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalBlue,
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SoftOffWhite,
                ),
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
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Cheerful Greeting Header
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 3.dp,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(RoyalBlue, SecondaryTeal),
                                    ),
                                )
                                .padding(20.dp),
                        ) {
                            Column {
                                Text(
                                    text = "Halo, ${uiState.activeMurid.nama}! Semangat Belajar 🚀",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Pilih pelajaran hari ini dan kumpulkan bintang sebanyak mungkin!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Surface(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(uiState.activeMurid.kodeOrtu))
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Kode Ortu ${uiState.activeMurid.kodeOrtu} disalin!")
                                        }
                                    },
                                    modifier = Modifier.testTag("copy_kode_ortu_chip"),
                                    shape = RoundedCornerShape(50.dp),
                                    color = Color.White.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "Kode Ortu: ${uiState.activeMurid.kodeOrtu}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = "Salin Kode Ortu",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter Chips per Mapel
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(MapelThemeHelper.filterOptions) { mapelOption ->
                            val isSelected = selectedFilter == mapelOption
                            val style = if (mapelOption == "Semua") null else MapelThemeHelper.getStyle(mapelOption)
                            val activeBg = style?.backgroundColor ?: RoyalBlueSoft
                            val activeText = style?.accentColor ?: RoyalBlue

                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = mapelOption },
                                modifier = Modifier.testTag("filter_chip_$mapelOption"),
                                label = {
                                    Text(
                                        text = mapelOption,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                leadingIcon = if (style != null) {
                                    {
                                        Icon(
                                            imageVector = style.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CardWhite,
                                    labelColor = Slate700,
                                    iconColor = Slate500,
                                    selectedContainerColor = activeBg,
                                    selectedLabelColor = activeText,
                                    selectedLeadingIconColor = activeText,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = CardBorder,
                                    selectedBorderColor = activeText.copy(alpha = 0.5f),
                                ),
                            )
                        }
                    }
                }

                // Section Label
                item {
                    Text(
                        text = "Pelajaran Untukmu (${filteredMateri.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }

                // Materi Cards
                items(filteredMateri, key = { it.id }) { materi ->
                    val statusBaca = uiState.daftarStatusBaca.find {
                        it.muridId == uiState.activeMurid.id && it.materiId == materi.id
                    }
                    val statusMembaca = uiState.getStatusMembaca(uiState.activeMurid.id, materi.id)
                    val statusSoal = uiState.getStatusPengerjaanSoal(uiState.activeMurid.id, materi.id)
                    val hasil = uiState.daftarHasilKuis.find {
                        it.muridId == uiState.activeMurid.id && it.materiId == materi.id
                    }
                    MuridMateriCard(
                        materi = materi,
                        statusBacaMateri = statusBaca,
                        statusMembaca = statusMembaca,
                        statusSoal = statusSoal,
                        hasil = hasil,
                        onClick = { onOpenMateri(materi.id) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MuridMateriCard(
    materi: MateriTugas,
    statusBacaMateri: StatusBacaMateri?,
    statusMembaca: StatusMembaca,
    statusSoal: StatusPengerjaanSoal,
    hasil: HasilKuis?,
    onClick: () -> Unit,
) {
    val style = MapelThemeHelper.getStyle(materi.mapel)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("murid_materi_card_${materi.id}"),
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Left Thick Accent Bar
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .fillMaxHeight()
                    .background(style.accentColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        modifier = Modifier.size(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = style.backgroundColor,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = style.label,
                                tint = style.accentColor,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = style.accentColor,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = materi.judul,
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = materi.tanggalTerbit,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (materi.isPdfMateri && materi.pdfAttachment != null) {
                            StatusPillBadge(
                                text = "PDF • ${materi.pdfAttachment.pageCount} Hal",
                                textColor = ErrorRed,
                                backgroundColor = ErrorRedSoft,
                                icon = Icons.Rounded.PictureAsPdf,
                            )
                            val lastPage = statusBacaMateri?.halamanTerakhir ?: 0
                            if (lastPage > 0) {
                                StatusPillBadge(
                                    text = "Hal ${lastPage + 1}/${materi.pdfAttachment.pageCount}",
                                    textColor = RoyalBlue,
                                    backgroundColor = RoyalBlueSoft,
                                )
                            }
                        }
                        if (!materi.adaSoal) {
                            // Materi Saja: Hanya tampilkan label Materi & status membaca (tanpa soal/skor)
                            if (!materi.isPdfMateri) {
                                StatusPillBadge(
                                    text = "Materi",
                                    textColor = style.accentColor,
                                    backgroundColor = style.backgroundColor,
                                    icon = Icons.Rounded.AutoStories,
                                )
                            }
                            if (statusMembaca == StatusMembaca.SUDAH_DIBACA) {
                                StatusPillBadge(
                                    text = StatusMembaca.SUDAH_DIBACA.label,
                                    textColor = EmeraldGreen,
                                    backgroundColor = EmeraldGreenSoft,
                                    icon = Icons.Rounded.CheckCircle,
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
                            // Materi + Soal: Status membaca dan status soal terpisah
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

                            when (statusSoal) {
                                StatusPengerjaanSoal.SELESAI -> {
                                    StatusPillBadge(
                                        text = "⭐ Skor: ${hasil?.skor ?: 0} • Selesai",
                                        textColor = AccentAmberDark,
                                        backgroundColor = AccentAmberSoft,
                                        icon = Icons.Rounded.Star,
                                    )
                                }
                                StatusPengerjaanSoal.SEDANG_DIKERJAKAN -> {
                                    StatusPillBadge(
                                        text = "Sedang Dikerjakan • ${materi.daftarSoal.size} Soal",
                                        textColor = WarmOrange,
                                        backgroundColor = WarmOrangeSoft,
                                        icon = Icons.Rounded.EditNote,
                                    )
                                }
                                StatusPengerjaanSoal.BELUM_DIKERJAKAN -> {
                                    StatusPillBadge(
                                        text = "${materi.daftarSoal.size} Soal • Belum Dikerjakan",
                                        textColor = style.accentColor,
                                        backgroundColor = style.backgroundColor,
                                        icon = Icons.Rounded.AutoAwesome,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (!materi.adaSoal) {
                        if (statusMembaca == StatusMembaca.SUDAH_DIBACA) {
                            Text(
                                text = "Baca Lagi",
                                style = MaterialTheme.typography.labelLarge,
                                color = style.accentColor,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = style.accentColor,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "Baca Materi",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        when (statusSoal) {
                            StatusPengerjaanSoal.SELESAI -> {
                                Text(
                                    text = "Baca Lagi",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = style.accentColor,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            StatusPengerjaanSoal.SEDANG_DIKERJAKAN -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = WarmOrange,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Lanjutkan",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            StatusPengerjaanSoal.BELUM_DIKERJAKAN -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = style.accentColor,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Pelajari",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp),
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
}
