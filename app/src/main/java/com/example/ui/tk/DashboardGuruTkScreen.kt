package com.example.ui.tk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnakTk
import com.example.model.CatatanPerkembanganTk
import com.example.model.DokumentasiKegiatanTk
import com.example.model.KategoriPerkembanganTk
import com.example.model.KehadiranTk
import com.example.model.PengumumanTk
import com.example.model.RoleTk
import com.example.ui.PelajariaUiState
import com.example.ui.components.PelajariaCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SecondaryTealSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.SoftPurple
import com.example.ui.theme.SoftPurpleSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardGuruTkScreen(
    uiState: PelajariaUiState,
    canSwitchClass: Boolean,
    onBackClick: () -> Unit,
    onSwitchRoleClick: () -> Unit,
    onChangeClassClick: () -> Unit,
    onUbahKehadiran: (anakId: String, kehadiran: KehadiranTk) -> Unit,
    onTambahDokumentasi: (
        kelasTkId: String,
        judul: String,
        deskripsi: String,
        kategori: KategoriPerkembanganTk,
        dibagikanKeOrtu: Boolean,
        sertakanFoto: Boolean,
    ) -> Unit,
    onTambahCatatan: (
        anakId: String,
        kelasTkId: String,
        kategori: KategoriPerkembanganTk,
        catatan: String,
    ) -> Unit,
    onTambahPengumuman: (kelasTkId: String, judul: String, isi: String) -> Unit,
    onMessageShown: () -> Unit,
) {
    val guru = uiState.activeGuruTk
    val kelasTk = uiState.daftarKelasTk.find { it.id == uiState.selectedKelasTkId }
        ?: uiState.daftarKelasTk.first()
    val anakKelas = uiState.daftarAnakTk.filter { it.kelasTkId == kelasTk.id }
    val dokumentasiKelas = uiState.daftarDokumentasiTk.filter { it.kelasTkId == kelasTk.id }
    val catatanKelas = uiState.daftarCatatanPerkembanganTk.filter { it.kelasTkId == kelasTk.id }
    val pengumumanKelas = uiState.daftarPengumumanTk.filter { it.kelasTkId == kelasTk.id }

    val jumlahHadir = anakKelas.count { it.kehadiranHariIni == KehadiranTk.HADIR }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Anak & Hadir", "Dokumentasi", "Perkembangan", "Info Ortu")

    var showDokumentasiDialog by remember { mutableStateOf(false) }
    var showCatatanDialog by remember { mutableStateOf(false) }
    var preselectedAnakForCatatan by remember { mutableStateOf<AnakTk?>(null) }
    var showPengumumanDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pendingTkMessage) {
        val msg = uiState.pendingTkMessage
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
                    Text(
                        text = if (guru.role == RoleTk.GURU_KELAS) "Guru Kelas TK" else "Guru Pendamping TK",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("tk_guru_back_button"),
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
                        modifier = Modifier.testTag("tk_guru_switch_role_button"),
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SoftOffWhite,
                ),
            )
        },
        floatingActionButton = {
            when (selectedTab) {
                0, 2 -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            preselectedAnakForCatatan = anakKelas.firstOrNull()
                            showCatatanDialog = true
                        },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("fab_tk_catatan"),
                        shape = RoundedCornerShape(16.dp),
                        containerColor = SecondaryTeal,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                        icon = { Icon(Icons.Rounded.EditNote, contentDescription = null) },
                        text = { Text("Catat Perkembangan", fontWeight = FontWeight.Bold) },
                    )
                }
                1 -> {
                    ExtendedFloatingActionButton(
                        onClick = { showDokumentasiDialog = true },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("fab_tk_dokumentasi"),
                        shape = RoundedCornerShape(16.dp),
                        containerColor = RoyalBlue,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                        icon = { Icon(Icons.Rounded.AddAPhoto, contentDescription = null) },
                        text = { Text("Tambah Dokumentasi", fontWeight = FontWeight.Bold) },
                    )
                }
                3 -> {
                    if (guru.role == RoleTk.GURU_KELAS) {
                        ExtendedFloatingActionButton(
                            onClick = { showPengumumanDialog = true },
                            modifier = Modifier
                                .navigationBarsPadding()
                                .testTag("fab_tk_pengumuman"),
                            shape = RoundedCornerShape(16.dp),
                            containerColor = SecondaryTeal,
                            contentColor = Color.White,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                            icon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
                            text = { Text("Buat Pengumuman", fontWeight = FontWeight.Bold) },
                        )
                    }
                }
            }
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
                    top = 8.dp,
                    bottom = 104.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Class Hero Card (consistent gradient style)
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
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${kelasTk.kelompok} — ${kelasTk.nama}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Guru Kelas: ${kelasTk.guruKelasNama}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.92f),
                                        )
                                        Text(
                                            text = "Pendamping: ${kelasTk.guruPendampingNama}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = Color.White.copy(alpha = 0.2f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Group,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "$jumlahHadir/${anakKelas.size} Hadir",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                            )
                                        }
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
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column {
                                            Text(
                                                text = "Bertugas Sebagai",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Slate500,
                                            )
                                            Text(
                                                text = "${guru.nama} (${guru.role.label})",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = SecondaryTeal,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }

                                        if (canSwitchClass) {
                                            Surface(
                                                onClick = onChangeClassClick,
                                                modifier = Modifier.testTag("tk_ganti_kelas_button"),
                                                shape = RoundedCornerShape(10.dp),
                                                color = SecondaryTealSoft,
                                            ) {
                                                Text(
                                                    text = "Ganti Kelas",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = SecondaryTeal,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section Tabs
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(tabs.size) { index ->
                            val selected = selectedTab == index
                            FilterChip(
                                selected = selected,
                                onClick = { selectedTab = index },
                                modifier = Modifier.testTag("tk_tab_$index"),
                                label = {
                                    Text(
                                        text = tabs[index],
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CardWhite,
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

                when (selectedTab) {
                    // TAB 0: Anak & Kehadiran
                    0 -> {
                        item {
                            Text(
                                text = "Daftar Anak (${anakKelas.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate900,
                            )
                        }
                        items(anakKelas, key = { it.id }) { anak ->
                            TkAnakRowCard(
                                anak = anak,
                                onUbahKehadiran = { status -> onUbahKehadiran(anak.id, status) },
                                onCatatPerkembangan = {
                                    preselectedAnakForCatatan = anak
                                    showCatatanDialog = true
                                },
                            )
                        }
                    }

                    // TAB 1: Dokumentasi Kegiatan
                    1 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Dokumentasi Kegiatan (${dokumentasiKelas.size})",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Slate900,
                                )
                            }
                        }
                        items(dokumentasiKelas, key = { it.id }) { dok ->
                            TkDokumentasiCard(dokumentasi = dok)
                        }
                    }

                    // TAB 2: Catatan Perkembangan
                    2 -> {
                        item {
                            Text(
                                text = "Catatan Perkembangan Anak (${catatanKelas.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate900,
                            )
                        }
                        items(catatanKelas, key = { it.id }) { catatan ->
                            val anakNama = anakKelas.find { it.id == catatan.anakId }?.namaLengkap ?: "Anak TK"
                            TkCatatanPerkembanganCard(
                                anakNama = anakNama,
                                catatan = catatan,
                            )
                        }
                    }

                    // TAB 3: Info & Pengumuman Ortu
                    3 -> {
                        item {
                            Text(
                                text = "Pesan & Pengumuman Orang Tua (${pengumumanKelas.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate900,
                            )
                        }
                        items(pengumumanKelas, key = { it.id }) { info ->
                            TkPengumumanCard(pengumuman = info)
                        }
                    }
                }
            }
        }
    }

    if (showDokumentasiDialog) {
        TambahDokumentasiDialog(
            onDismiss = { showDokumentasiDialog = false },
            onSave = { judul, deskripsi, kategori, dibagikan, hasPhoto ->
                onTambahDokumentasi(kelasTk.id, judul, deskripsi, kategori, dibagikan, hasPhoto)
                showDokumentasiDialog = false
                selectedTab = 1
            },
        )
    }

    if (showCatatanDialog && anakKelas.isNotEmpty()) {
        TambahCatatanPerkembanganDialog(
            daftarAnak = anakKelas,
            initialAnak = preselectedAnakForCatatan ?: anakKelas.first(),
            onDismiss = { showCatatanDialog = false },
            onSave = { anakId, kategori, catatan ->
                onTambahCatatan(anakId, kelasTk.id, kategori, catatan)
                showCatatanDialog = false
                selectedTab = 2
            },
        )
    }

    if (showPengumumanDialog) {
        TambahPengumumanTkDialog(
            onDismiss = { showPengumumanDialog = false },
            onSave = { judul, isi ->
                onTambahPengumuman(kelasTk.id, judul, isi)
                showPengumumanDialog = false
            },
        )
    }
}

@Composable
private fun TkAnakRowCard(
    anak: AnakTk,
    onUbahKehadiran: (KehadiranTk) -> Unit,
    onCatatPerkembangan: () -> Unit,
) {
    val avatarColor = AvatarColors[anak.avatarColorIndex % AvatarColors.size]
    val initials = anak.namaLengkap
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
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

                Column {
                    Text(
                        text = anak.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate900,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Kode Ortu: ${anak.kodeOrtu}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                    )
                }
            }

            Surface(
                onClick = onCatatPerkembangan,
                shape = RoundedCornerShape(10.dp),
                color = SecondaryTealSoft,
            ) {
                Text(
                    text = "Catat",
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryTeal,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KehadiranTk.entries.forEach { status ->
                val selected = anak.kehadiranHariIni == status
                val (bg, fg) = when (status) {
                    KehadiranTk.HADIR -> EmeraldGreenSoft to EmeraldGreen
                    KehadiranTk.IZIN -> AccentAmberSoft to AccentAmberDark
                    KehadiranTk.BELUM_HADIR -> Slate100 to Slate500
                }
                Surface(
                    onClick = { onUbahKehadiran(status) },
                    shape = RoundedCornerShape(50.dp),
                    color = if (selected) bg else SoftOffWhite,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) fg else CardBorder,
                    ),
                ) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) fg else Slate500,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun TkDokumentasiCard(
    dokumentasi: DokumentasiKegiatanTk,
) {
    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPillBadge(
                text = dokumentasi.kategori.labelSingkat,
                textColor = SecondaryTeal,
                backgroundColor = SecondaryTealSoft,
                icon = Icons.Rounded.ChildCare,
            )
            Text(
                text = dokumentasi.tanggalWaktu,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
            )
        }

        if (dokumentasi.hasPhoto) {
            Spacer(modifier = Modifier.height(12.dp))
            Image(
                painter = painterResource(id = R.drawable.img_tk_kegiatan),
                contentDescription = "Foto kegiatan ${dokumentasi.judul}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = dokumentasi.judul,
            style = MaterialTheme.typography.titleLarge,
            color = Slate900,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = dokumentasi.deskripsi,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate700,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Dicatat oleh ${dokumentasi.namaPencatat}",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
            )

            if (dokumentasi.dibagikanKeOrtu) {
                StatusPillBadge(
                    text = "Dibagikan ke Orang Tua",
                    textColor = EmeraldGreen,
                    backgroundColor = EmeraldGreenSoft,
                    icon = Icons.Rounded.CheckCircle,
                )
            }
        }
    }
}

@Composable
fun TkCatatanPerkembanganCard(
    anakNama: String,
    catatan: CatatanPerkembanganTk,
) {
    val (bg, fg) = when (catatan.kategori) {
        KategoriPerkembanganTk.NILAI_AGAMA -> EmeraldGreenSoft to EmeraldGreen
        KategoriPerkembanganTk.JATI_DIRI -> AccentAmberSoft to AccentAmberDark
        KategoriPerkembanganTk.LITERASI_STEAM -> SoftPurpleSoft to SoftPurple
    }

    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = anakNama,
                style = MaterialTheme.typography.titleMedium,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = catatan.tanggal,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = bg,
        ) {
            Text(
                text = catatan.kategori.label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = catatan.catatan,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate700,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Pengamat: ${catatan.namaPencatat}",
            style = MaterialTheme.typography.labelSmall,
            color = Slate500,
        )
    }
}

@Composable
fun TkPengumumanCard(
    pengumuman: PengumumanTk,
) {
    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPillBadge(
                text = "Info Kelas",
                textColor = RoyalBlue,
                backgroundColor = RoyalBlueSoft,
                icon = Icons.Rounded.Campaign,
            )
            Text(
                text = pengumuman.tanggal,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = pengumuman.judul,
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = pengumuman.isi,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate700,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = pengumuman.pengirim,
            style = MaterialTheme.typography.labelSmall,
            color = Slate500,
        )
    }
}

@Composable
private fun TambahDokumentasiDialog(
    onDismiss: () -> Unit,
    onSave: (
        judul: String,
        deskripsi: String,
        kategori: KategoriPerkembanganTk,
        dibagikanKeOrtu: Boolean,
        sertakanFoto: Boolean,
    ) -> Unit,
) {
    var judul by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf(KategoriPerkembanganTk.LITERASI_STEAM) }
    var dibagikan by remember { mutableStateOf(true) }
    var sertakanFoto by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = "Tambah Dokumentasi Kegiatan",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul Kegiatan") },
                    placeholder = { Text("Contoh: Bermain Plastisin Bentuk Hewan") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Cerita Aktivitas Anak") },
                    placeholder = { Text("Ceritakan kegiatan anak hari ini...") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Kategori Perkembangan:",
                    style = MaterialTheme.typography.labelLarge,
                    color = Slate900,
                )

                KategoriPerkembanganTk.entries.forEach { item ->
                    val selected = kategori == item
                    Surface(
                        onClick = { kategori = item },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SecondaryTealSoft else SoftOffWhite,
                        border = BorderStroke(1.dp, if (selected) SecondaryTeal else CardBorder),
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) SecondaryTeal else Slate700,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lampirkan Foto Kegiatan", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = sertakanFoto,
                        onCheckedChange = { sertakanFoto = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = RoyalBlue),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bagikan ke Orang Tua", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = dibagikan,
                        onCheckedChange = { dibagikan = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = SecondaryTeal),
                    )
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Simpan Dokumentasi",
                onClick = { onSave(judul, deskripsi, kategori, dibagikan, sertakanFoto) },
                testTag = "simpan_dokumentasi_tk_button",
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@Composable
private fun TambahCatatanPerkembanganDialog(
    daftarAnak: List<AnakTk>,
    initialAnak: AnakTk,
    onDismiss: () -> Unit,
    onSave: (anakId: String, kategori: KategoriPerkembanganTk, catatan: String) -> Unit,
) {
    var selectedAnakId by remember { mutableStateOf(initialAnak.id) }
    var kategori by remember { mutableStateOf(KategoriPerkembanganTk.JATI_DIRI) }
    var catatan by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = "Catat Perkembangan Anak",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Pilih Anak:",
                    style = MaterialTheme.typography.labelLarge,
                    color = Slate900,
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(daftarAnak, key = { it.id }) { anak ->
                        val selected = selectedAnakId == anak.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedAnakId = anak.id },
                            label = { Text(anak.namaPanggilan) },
                        )
                    }
                }

                Text(
                    text = "Aspek Perkembangan:",
                    style = MaterialTheme.typography.labelLarge,
                    color = Slate900,
                )

                KategoriPerkembanganTk.entries.forEach { item ->
                    val selected = kategori == item
                    Surface(
                        onClick = { kategori = item },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SecondaryTealSoft else SoftOffWhite,
                        border = BorderStroke(1.dp, if (selected) SecondaryTeal else CardBorder),
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) SecondaryTeal else Slate700,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan Deskriptif") },
                    placeholder = { Text("Tuliskan perkembangan anak dengan bahasa sederhana...") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Simpan Catatan",
                containerColor = SecondaryTeal,
                enabled = catatan.isNotBlank(),
                onClick = { onSave(selectedAnakId, kategori, catatan) },
                testTag = "simpan_catatan_tk_button",
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@Composable
private fun TambahPengumumanTkDialog(
    onDismiss: () -> Unit,
    onSave: (judul: String, isi: String) -> Unit,
) {
    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = "Buat Pesan Orang Tua",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul Pesan") },
                    placeholder = { Text("Contoh: Persiapan Kegiatan Bermain Air") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = isi,
                    onValueChange = { isi = it },
                    label = { Text("Isi Pengumuman") },
                    placeholder = { Text("Tulis pesan singkat untuk Ayah & Bunda...") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Kirim ke Orang Tua",
                containerColor = SecondaryTeal,
                enabled = judul.isNotBlank() && isi.isNotBlank(),
                onClick = { onSave(judul, isi) },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
