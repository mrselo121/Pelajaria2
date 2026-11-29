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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AkunGuruMapel
import com.example.model.Murid
import com.example.model.PenugasanGuruMapel
import com.example.model.StatusPenugasan
import com.example.ui.PelajariaUiState
import com.example.ui.components.MapelBadge
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

private enum class KelolaCategory(val label: String) {
    MURID("Kelola Murid"),
    GURU_MAPEL("Kelola Guru Mapel"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaKelasScreen(
    uiState: PelajariaUiState,
    onBackToRole: () -> Unit,
    onSelectTab: (GuruTab) -> Unit,
    onTambahMurid: (String, String, String, String, String) -> Boolean,
    onEditMurid: (String, String, String, String, String, String) -> Boolean,
    onHapusMurid: (String) -> Unit,
    onTambahGuruMapel: (String, String, String, List<String>) -> Boolean,
    onEditGuruMapel: (String, String, String, String, List<String>) -> Boolean,
    onSetujuiGuruMapel: (String) -> Unit,
    onHapusGuruMapel: (String) -> Unit,
    onMessageShown: () -> Unit,
) {
    var activeCategory by remember { mutableStateOf(KelolaCategory.MURID) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog states for Murid
    var showMuridFormDialog by remember { mutableStateOf(false) }
    var editingMurid by remember { mutableStateOf<Murid?>(null) }
    var viewingMurid by remember { mutableStateOf<Murid?>(null) }
    var deletingMurid by remember { mutableStateOf<Murid?>(null) }

    // Dialog states for Guru Mapel
    var showGuruFormDialog by remember { mutableStateOf(false) }
    var editingPair by remember { mutableStateOf<Pair<AkunGuruMapel, PenugasanGuruMapel>?>(null) }
    var viewingPair by remember { mutableStateOf<Pair<AkunGuruMapel, PenugasanGuruMapel>?>(null) }
    var deletingPair by remember { mutableStateOf<Pair<AkunGuruMapel, PenugasanGuruMapel>?>(null) }

    val muridKelas = remember(uiState.daftarMurid, uiState.kelas.id) {
        uiState.daftarMurid.filter { it.kelasId == uiState.kelas.id }
    }

    val penugasanKelas = remember(uiState.daftarPenugasanGuruMapel, uiState.kelas.id) {
        uiState.daftarPenugasanGuruMapel.filter { it.kelasId == uiState.kelas.id }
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
                            text = "Kelola Kelas",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900,
                        )
                        Text(
                            text = uiState.kelas.nama,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onSelectTab(GuruTab.DASHBOARD) },
                        modifier = Modifier.testTag("kelola_back_button"),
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
                        onClick = onBackToRole,
                        modifier = Modifier.testTag("kelola_switch_role_button"),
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
                selectedTab = GuruTab.KELOLA,
                isWaliKelas = true,
                onSelectTab = onSelectTab,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (activeCategory == KelolaCategory.MURID) {
                        editingMurid = null
                        showMuridFormDialog = true
                    } else {
                        editingPair = null
                        showGuruFormDialog = true
                    }
                },
                modifier = Modifier.testTag("fab_kelola_tambah"),
                shape = RoundedCornerShape(16.dp),
                containerColor = RoyalBlue,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                text = {
                    Text(
                        text = if (activeCategory == KelolaCategory.MURID) {
                            "Tambah Murid"
                        } else {
                            "Tambah Guru Mapel"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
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
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Category Switcher (Murid vs Guru Mapel)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, CardBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            KelolaCategory.entries.forEach { category ->
                                val selected = activeCategory == category
                                Surface(
                                    onClick = { activeCategory = category },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kelola_category_${category.name}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) RoyalBlue else Color.Transparent,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp, horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (category == KelolaCategory.MURID) {
                                                Icons.Rounded.Group
                                            } else {
                                                Icons.Rounded.School
                                            },
                                            contentDescription = null,
                                            tint = if (selected) Color.White else Slate700,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = category.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else Slate700,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (activeCategory == KelolaCategory.MURID) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Daftar Murid (${muridKelas.size})",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Slate900,
                                )
                                Text(
                                    text = "Kelola data murid di ${uiState.kelas.nama}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                            }
                        }
                    }

                    if (muridKelas.isEmpty()) {
                        item {
                            PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Belum ada data murid di kelas ini.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Slate900,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tekan tombol \"Tambah Murid\" di kanan bawah untuk menambahkan murid baru.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                            }
                        }
                    } else {
                        items(muridKelas, key = { it.id }) { murid ->
                            KelolaMuridCard(
                                murid = murid,
                                onLihat = { viewingMurid = murid },
                                onEdit = {
                                    editingMurid = murid
                                    showMuridFormDialog = true
                                },
                                onHapus = { deletingMurid = murid },
                            )
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Guru Mata Pelajaran (${penugasanKelas.size})",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Slate900,
                                )
                                Text(
                                    text = "Guru mapel yang ditugaskan di ${uiState.kelas.nama}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                            }
                        }
                    }

                    if (penugasanKelas.isEmpty()) {
                        item {
                            PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Belum ada guru mata pelajaran ditugaskan.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Slate900,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tekan tombol \"Tambah Guru Mapel\" untuk menugaskan guru ke kelas ini.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                            }
                        }
                    } else {
                        items(penugasanKelas, key = { it.id }) { penugasan ->
                            val guru = uiState.daftarGuruMapel.find { it.id == penugasan.guruId }
                                ?: if (uiState.akunGuruMapel.id == penugasan.guruId) uiState.akunGuruMapel else null
                            if (guru != null) {
                                KelolaGuruMapelCard(
                                    guru = guru,
                                    penugasan = penugasan,
                                    onLihat = { viewingPair = guru to penugasan },
                                    onEdit = {
                                        editingPair = guru to penugasan
                                        showGuruFormDialog = true
                                    },
                                    onSetujui = { onSetujuiGuruMapel(penugasan.id) },
                                    onHapus = { deletingPair = guru to penugasan },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ---- Murid Dialogs ----
    if (showMuridFormDialog) {
        val current = editingMurid
        MuridFormDialog(
            initialMurid = current,
            onDismiss = {
                showMuridFormDialog = false
                editingMurid = null
            },
            onSave = { namaLengkap, namaPanggilan, nis, password, kodeOrtu ->
                if (current == null) {
                    onTambahMurid(namaLengkap, namaPanggilan, nis, password, kodeOrtu)
                } else {
                    onEditMurid(current.id, namaLengkap, namaPanggilan, nis, password, kodeOrtu)
                }
            },
        )
    }

    viewingMurid?.let { murid ->
        val jumlahBaca = uiState.daftarStatusBaca.count { it.muridId == murid.id && it.sudahDibaca }
        val jumlahSelesai = uiState.daftarHasilKuis.count { it.muridId == murid.id }
        MuridDetailDialog(
            murid = murid,
            jumlahMateriDibaca = jumlahBaca,
            jumlahKuisSelesai = jumlahSelesai,
            onDismiss = { viewingMurid = null },
            onEditClick = {
                viewingMurid = null
                editingMurid = murid
                showMuridFormDialog = true
            },
        )
    }

    deletingMurid?.let { murid ->
        KonfirmasiHapusDialog(
            judul = "Hapus Data Murid?",
            pesan = "Data murid \"${murid.namaLengkap}\" (NIS ${murid.nis}) beserta progres belajarnya akan dihapus dari ${uiState.kelas.nama}.",
            onDismiss = { deletingMurid = null },
            onConfirm = {
                onHapusMurid(murid.id)
                deletingMurid = null
            },
        )
    }

    // ---- Guru Mapel Dialogs ----
    if (showGuruFormDialog) {
        val pair = editingPair
        GuruMapelFormDialog(
            initialGuru = pair?.first,
            initialPenugasan = pair?.second,
            onDismiss = {
                showGuruFormDialog = false
                editingPair = null
            },
            onSave = { nama, email, nip, mapelList ->
                if (pair == null) {
                    onTambahGuruMapel(nama, email, nip, mapelList)
                } else {
                    onEditGuruMapel(pair.second.id, nama, email, nip, mapelList)
                }
            },
        )
    }

    viewingPair?.let { (guru, penugasan) ->
        val jumlahMateri = uiState.daftarMateri.count {
            it.kelasId == uiState.kelas.id && it.pembuatId == guru.id
        }
        GuruMapelDetailDialog(
            guru = guru,
            penugasan = penugasan,
            jumlahMateriTerbit = jumlahMateri,
            onDismiss = { viewingPair = null },
            onEditClick = {
                viewingPair = null
                editingPair = guru to penugasan
                showGuruFormDialog = true
            },
        )
    }

    deletingPair?.let { (guru, penugasan) ->
        KonfirmasiHapusDialog(
            judul = "Hapus Guru Mapel?",
            pesan = "Penugasan \"${guru.nama}\" pada ${uiState.kelas.nama} akan dihapus.",
            onDismiss = { deletingPair = null },
            onConfirm = {
                onHapusGuruMapel(penugasan.id)
                deletingPair = null
            },
        )
    }
}

@Composable
private fun KelolaMuridCard(
    murid: Murid,
    onLihat: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit,
) {
    val avatarColor = AvatarColors[murid.avatarColorIndex % AvatarColors.size]
    val initials = murid.namaLengkap
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifBlank { "M" }

    PelajariaCard(
        onClick = onLihat,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kelola_murid_card_${murid.id}"),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(avatarColor.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = avatarColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = murid.namaLengkap,
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate900,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "NIS: ${murid.nis.ifBlank { "-" }} • ${murid.kodeOrtu}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onLihat,
                modifier = Modifier
                    .weight(1f)
                    .testTag("lihat_murid_${murid.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CardBorder),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Slate700,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lihat", color = Slate700, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier
                    .weight(1f)
                    .testTag("edit_murid_${murid.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = RoyalBlue,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", color = RoyalBlue, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onHapus,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hapus_murid_${murid.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ErrorRed,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hapus", color = ErrorRed, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KelolaGuruMapelCard(
    guru: AkunGuruMapel,
    penugasan: PenugasanGuruMapel,
    onLihat: () -> Unit,
    onEdit: () -> Unit,
    onSetujui: () -> Unit,
    onHapus: () -> Unit,
) {
    val isApproved = penugasan.status == StatusPenugasan.DISETUJUI

    PelajariaCard(
        onClick = onLihat,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kelola_guru_mapel_card_${penugasan.id}"),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(RoyalBlueSoft, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = guru.nama,
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate900,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = guru.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusPillBadge(
                text = if (isApproved) "Disetujui" else "Menunggu",
                textColor = if (isApproved) EmeraldGreen else AccentAmberDark,
                backgroundColor = if (isApproved) EmeraldGreenSoft else AccentAmberSoft,
                icon = if (isApproved) Icons.Rounded.CheckCircle else Icons.Rounded.HourglassTop,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            penugasan.mapelDiampu.forEach { mapel ->
                MapelBadge(mapel = mapel)
            }
        }

        if (!isApproved) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onSetujui,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setujui_guru_mapel_${penugasan.id}"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Setujui Penugasan", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onLihat,
                modifier = Modifier
                    .weight(1f)
                    .testTag("lihat_guru_mapel_${penugasan.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CardBorder),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Slate700,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lihat", color = Slate700, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier
                    .weight(1f)
                    .testTag("edit_guru_mapel_${penugasan.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = RoyalBlue,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", color = RoyalBlue, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onHapus,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hapus_guru_mapel_${penugasan.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ErrorRed,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hapus", color = ErrorRed, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
