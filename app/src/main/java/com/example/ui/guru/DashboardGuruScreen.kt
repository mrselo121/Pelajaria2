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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.sp
import com.example.model.MateriTugas
import com.example.ui.PelajariaUiState
import com.example.ui.components.MapelBadge
import com.example.ui.components.MapelThemeHelper
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardGuruScreen(
    uiState: PelajariaUiState,
    onBackToRole: () -> Unit,
    onSelectTab: (GuruTab) -> Unit,
    onOpenTambahMateri: () -> Unit,
    onOpenRekapNilai: (String) -> Unit,
    onOpenBankSoal: () -> Unit = {},
    onOpenGeneratorTemplate: () -> Unit = {},
    onOpenBuatTugas: () -> Unit = {},
    onMessageShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val materiKelas = remember(uiState.daftarMateri, uiState.kelas.id) {
        uiState.daftarMateri
            .filter { it.kelasId == uiState.kelas.id }
            .sortedByDescending { it.publishedAtMillis }
    }
    val recentMateri = remember(materiKelas) { materiKelas.take(3) }

    LaunchedEffect(uiState.pendingTeacherMessage) {
        val message = uiState.pendingTeacherMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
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
                        text = "Dashboard Guru",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToRole,
                        modifier = Modifier.testTag("guru_back_button"),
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
                        onClick = onBackToRole,
                        modifier = Modifier.testTag("guru_switch_role_button"),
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
                selectedTab = GuruTab.DASHBOARD,
                isWaliKelas = true,
                onSelectTab = onSelectTab,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenTambahMateri,
                modifier = Modifier.testTag("fab_tambah_materi"),
                shape = RoundedCornerShape(16.dp),
                containerColor = RoyalBlue,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah Materi",
                    )
                },
                text = {
                    Text(
                        text = "Tambah Materi",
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    ClassHeroCard(
                        namaKelas = uiState.kelas.nama,
                        waliKelas = uiState.kelas.waliKelas,
                        jumlahMurid = uiState.kelas.jumlahMurid,
                        kodeKelas = uiState.kelas.kodeKelas,
                        onCopyKode = {
                            clipboardManager.setText(AnnotatedString(uiState.kelas.kodeKelas))
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Kode kelas disalin!")
                            }
                        },
                    )
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Evaluasi & Bank Soal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Slate900,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                onClick = onOpenBankSoal,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_btn_bank_soal"),
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, CardBorder),
                                shadowElevation = 1.dp,
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = RoyalBlueSoft,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.LibraryBooks,
                                                contentDescription = null,
                                                tint = RoyalBlue,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Bank Soal",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Slate900,
                                    )
                                }
                            }

                            Surface(
                                onClick = onOpenGeneratorTemplate,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_btn_generator"),
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, CardBorder),
                                shadowElevation = 1.dp,
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = AccentAmberSoft,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoFixHigh,
                                                contentDescription = null,
                                                tint = AccentAmber,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Generator",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Slate900,
                                    )
                                }
                            }

                            Surface(
                                onClick = onOpenBuatTugas,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_btn_buat_tugas"),
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, CardBorder),
                                shadowElevation = 1.dp,
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = EmeraldGreenSoft,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Quiz,
                                                contentDescription = null,
                                                tint = EmeraldGreen,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Buat Tugas",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Slate900,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Materi & Tugas Terbaru",
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate900,
                            )
                            Text(
                                text = "Menampilkan ${recentMateri.size} terbaru dari ${materiKelas.size} materi",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                        if (materiKelas.isNotEmpty()) {
                            TextButton(
                                onClick = { onSelectTab(GuruTab.MATERI) },
                                modifier = Modifier.testTag("dashboard_lihat_semua_materi"),
                            ) {
                                Text(
                                    text = "Lihat Arsip",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                if (recentMateri.isEmpty()) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Belum ada materi di ${uiState.kelas.nama}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tekan tombol \"Tambah Materi\" di kanan bawah untuk menerbitkan materi baru.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                    }
                } else {
                    items(recentMateri, key = { it.id }) { materi ->
                        val sudahBacaCount = uiState.daftarStatusBaca.count {
                            it.materiId == materi.id && it.sudahDibaca
                        }
                        val selesaiCount = uiState.daftarHasilKuis.count { it.materiId == materi.id }
                        GuruMateriCard(
                            materi = materi,
                            sudahBacaCount = sudahBacaCount,
                            selesaiCount = selesaiCount,
                            totalMuridSampel = uiState.daftarMurid.size,
                            onClick = { onOpenRekapNilai(materi.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassHeroCard(
    namaKelas: String,
    waliKelas: String,
    jumlahMurid: Int,
    kodeKelas: String,
    onCopyKode: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        Text(
                            text = namaKelas,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = waliKelas,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Color.White.copy(alpha = 0.20f),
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
                                text = "$jumlahMurid Murid",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }

                // Class Code Copy Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Kode Kelas untuk Murid",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500,
                            )
                            Text(
                                text = kodeKelas,
                                style = MaterialTheme.typography.headlineSmall,
                                color = RoyalBlue,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp,
                            )
                        }

                        Surface(
                            onClick = onCopyKode,
                            modifier = Modifier.testTag("copy_kode_kelas_button"),
                            shape = RoundedCornerShape(12.dp),
                            color = RoyalBlueSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Salin Kode Kelas",
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Salin",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalBlue,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuruMateriCard(
    materi: MateriTugas,
    sudahBacaCount: Int,
    selesaiCount: Int,
    totalMuridSampel: Int,
    onClick: () -> Unit,
) {
    val style = MapelThemeHelper.getStyle(materi.mapel)

    PelajariaCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guru_materi_card_${materi.id}"),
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

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = materi.judul,
            style = MaterialTheme.typography.titleLarge,
            color = Slate900,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = materi.pengantar,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate700,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (materi.adaSoal) {
                    StatusPillBadge(
                        text = "${materi.daftarSoal.size} Soal",
                        textColor = style.accentColor,
                        backgroundColor = style.backgroundColor,
                        icon = Icons.Rounded.Quiz,
                    )
                    StatusPillBadge(
                        text = "$sudahBacaCount/$totalMuridSampel Dibaca",
                        textColor = RoyalBlue,
                        backgroundColor = RoyalBlueSoft,
                        icon = Icons.Rounded.MenuBook,
                    )
                    StatusPillBadge(
                        text = "$selesaiCount/$totalMuridSampel Selesai",
                        textColor = EmeraldGreen,
                        backgroundColor = EmeraldGreenSoft,
                        icon = Icons.Rounded.CheckCircle,
                    )
                } else {
                    StatusPillBadge(
                        text = "Materi",
                        textColor = style.accentColor,
                        backgroundColor = style.backgroundColor,
                        icon = Icons.Rounded.AutoStories,
                    )
                    StatusPillBadge(
                        text = "$sudahBacaCount/$totalMuridSampel Sudah Dibaca",
                        textColor = EmeraldGreen,
                        backgroundColor = EmeraldGreenSoft,
                        icon = Icons.Rounded.CheckCircle,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = SoftOffWhite,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = if (materi.adaSoal) "Lihat Rekap Nilai" else "Lihat Status Membaca",
                        tint = Slate500,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
