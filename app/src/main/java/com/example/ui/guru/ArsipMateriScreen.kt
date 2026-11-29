package com.example.ui.guru

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FilterJenisMateri
import com.example.model.MateriTugas
import com.example.model.StatusPenugasan
import com.example.model.StatusPublikasiMateri
import com.example.model.UrutanMateri
import com.example.ui.PelajariaUiState
import com.example.ui.components.MapelBadge
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArsipMateriScreen(
    uiState: PelajariaUiState,
    isWaliKelas: Boolean,
    canManageMateri: (MateriTugas) -> Boolean,
    onBackToDashboard: () -> Unit,
    onSwitchRoleClick: () -> Unit,
    onSelectTab: (GuruTab) -> Unit,
    onPilihKelasGuruMapel: (String) -> Unit,
    onLihatMateri: (String) -> Unit,
    onHapusMateri: (String) -> Boolean,
    onMessageShown: () -> Unit,
) {
    var selectedFilter by remember { mutableStateOf(FilterJenisMateri.SEMUA) }
    var selectedSort by remember { mutableStateOf(UrutanMateri.TERBARU) }
    var materiToDelete by remember { mutableStateOf<MateriTugas?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val approvedAssignments = remember(uiState.daftarPenugasanGuruMapel, uiState.akunGuruMapel.id) {
        uiState.daftarPenugasanGuruMapel.filter {
            it.guruId == uiState.akunGuruMapel.id && it.status == StatusPenugasan.DISETUJUI
        }
    }
    val activeAssignment = approvedAssignments.find { it.kelasId == uiState.selectedGuruMapelKelasId }
        ?: approvedAssignments.firstOrNull()
    val activeKelas = if (isWaliKelas) {
        uiState.kelas
    } else {
        uiState.daftarKelasSekolah.find { it.id == activeAssignment?.kelasId } ?: uiState.kelas
    }
    val mapelDiampu = activeAssignment?.mapelDiampu.orEmpty()

    val scopedMateri = remember(
        uiState.daftarMateri,
        isWaliKelas,
        activeKelas.id,
        mapelDiampu,
    ) {
        if (isWaliKelas) {
            uiState.daftarMateri.filter { it.kelasId == activeKelas.id }
        } else {
            uiState.daftarMateri.filter { materi ->
                materi.kelasId == activeKelas.id &&
                    mapelDiampu.any { it.equals(materi.mapel, ignoreCase = true) }
            }
        }
    }

    val displayedMateri = remember(scopedMateri, selectedFilter, selectedSort) {
        val filtered = when (selectedFilter) {
            FilterJenisMateri.SEMUA -> scopedMateri
            FilterJenisMateri.MATERI_SAJA -> scopedMateri.filter { !it.adaSoal }
            FilterJenisMateri.MATERI_DAN_SOAL -> scopedMateri.filter { it.adaSoal }
        }
        when (selectedSort) {
            UrutanMateri.TERBARU -> filtered.sortedByDescending { it.publishedAtMillis }
            UrutanMateri.TERLAMA -> filtered.sortedBy { it.publishedAtMillis }
        }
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
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Arsip Materi",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                        )
                        Text(
                            text = activeKelas.nama,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToDashboard,
                        modifier = Modifier.testTag("arsip_back_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(CardWhite, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali ke Dashboard",
                                tint = Slate900,
                            )
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = onSwitchRoleClick,
                        modifier = Modifier.testTag("arsip_switch_role_button"),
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
        bottomBar = {
            GuruBottomNavBar(
                selectedTab = GuruTab.MATERI,
                isWaliKelas = isWaliKelas,
                onSelectTab = onSelectTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!isWaliKelas && approvedAssignments.size > 1) {
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            items(approvedAssignments, key = { it.id }) { assignment ->
                                val kelasItem = uiState.daftarKelasSekolah.find { it.id == assignment.kelasId }
                                if (kelasItem != null) {
                                    val selected = kelasItem.id == activeKelas.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onPilihKelasGuruMapel(kelasItem.id) },
                                        label = {
                                            Text(
                                                text = "${kelasItem.nama} (${assignment.mapelDiampu.joinToString(", ")})",
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = CardWhite,
                                            selectedContainerColor = RoyalBlueSoft,
                                            selectedLabelColor = RoyalBlue,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = CardBorder,
                                            selectedBorderColor = RoyalBlue,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Kategori & Pengurutan
                item {
                    PelajariaCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Text(
                            text = "Filter Kategori",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate500,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilterJenisMateri.entries.forEach { filter ->
                                val selected = selectedFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedFilter = filter },
                                    modifier = Modifier.testTag("arsip_filter_${filter.name}"),
                                    label = {
                                        Text(
                                            text = filter.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = SoftOffWhite,
                                        selectedContainerColor = RoyalBlueSoft,
                                        selectedLabelColor = RoyalBlue,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = CardBorder,
                                        selectedBorderColor = RoyalBlue,
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = null,
                                    tint = Slate500,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Urutkan:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate500,
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                UrutanMateri.entries.forEach { sort ->
                                    val selected = selectedSort == sort
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedSort = sort },
                                        modifier = Modifier.testTag("arsip_sort_${sort.name}"),
                                        label = {
                                            Text(
                                                text = sort.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = SoftOffWhite,
                                            selectedContainerColor = SecondaryTealSoft,
                                            selectedLabelColor = SecondaryTeal,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = CardBorder,
                                            selectedBorderColor = SecondaryTeal,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Seluruh Materi (${displayedMateri.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                        )
                        Text(
                            text = if (isWaliKelas) "Kewenangan Wali Kelas" else "Mapel Diampu",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                        )
                    }
                }

                if (displayedMateri.isEmpty()) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Slate100,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.FolderOff,
                                            contentDescription = null,
                                            tint = Slate500,
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Belum ada materi yang sesuai filter",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Slate900,
                                    )
                                    Text(
                                        text = "Coba ubah filter kategori atau terbitkan materi baru dari Dashboard.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(displayedMateri, key = { it.id }) { materi ->
                        val canDelete = canManageMateri(materi)
                        ArsipMateriCard(
                            materi = materi,
                            canDelete = canDelete,
                            onLihat = { onLihatMateri(materi.id) },
                            onRequestDelete = { materiToDelete = materi },
                        )
                    }
                }
            }
        }
    }

    materiToDelete?.let { target ->
        KonfirmasiHapusDialog(
            judul = "Hapus Materi?",
            pesan = "Materi \"${target.judul}\" akan dihapus permanen dari daftar materi dan arsip kelas.",
            onDismiss = { materiToDelete = null },
            onConfirm = {
                onHapusMateri(target.id)
                materiToDelete = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArsipMateriCard(
    materi: MateriTugas,
    canDelete: Boolean,
    onLihat: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    PelajariaCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("arsip_materi_card_${materi.id}"),
        contentPadding = PaddingValues(16.dp),
    ) {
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

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = materi.judul,
            style = MaterialTheme.typography.titleLarge,
            color = Slate900,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (materi.isPdfMateri && materi.pdfAttachment != null) {
                StatusPillBadge(
                    text = "PDF • ${materi.pdfAttachment.pageCount} Hal",
                    textColor = ErrorRed,
                    backgroundColor = ErrorRedSoft,
                    icon = Icons.Rounded.PictureAsPdf,
                )
            } else {
                StatusPillBadge(
                    text = if (materi.adaSoal) "Materi + Soal (${materi.daftarSoal.size})" else "Materi Saja",
                    textColor = if (materi.adaSoal) RoyalBlue else SecondaryTeal,
                    backgroundColor = if (materi.adaSoal) RoyalBlueSoft else SecondaryTealSoft,
                    icon = if (materi.adaSoal) Icons.Rounded.Quiz else Icons.Rounded.AutoStories,
                )
                StatusPillBadge(
                    text = "${materi.slidesEfektif.size} Slide",
                    textColor = Slate700,
                    backgroundColor = Slate100,
                    icon = Icons.Rounded.Layers,
                )
            }
            if (materi.statusPublikasi == StatusPublikasiMateri.DRAF) {
                StatusPillBadge(
                    text = StatusPublikasiMateri.DRAF.label,
                    textColor = AccentAmberDark,
                    backgroundColor = AccentAmberSoft,
                    icon = Icons.Rounded.Save,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = Slate500,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "Oleh: ${materi.namaPembuat}",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onLihat,
                modifier = Modifier
                    .weight(1f)
                    .testTag("arsip_lihat_button_${materi.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Lihat",
                    color = RoyalBlue,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (canDelete) {
                OutlinedButton(
                    onClick = onRequestDelete,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("arsip_hapus_button_${materi.id}"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Hapus",
                        color = ErrorRed,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("arsip_locked_badge_${materi.id}"),
                    shape = RoundedCornerShape(10.dp),
                    color = Slate100,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Tidak dapat menghapus materi milik guru lain",
                            tint = Slate500,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Milik Guru Lain",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
