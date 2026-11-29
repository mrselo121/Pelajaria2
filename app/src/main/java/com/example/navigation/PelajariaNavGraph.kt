package com.example.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.RoleTk
import com.example.ui.PelajariaViewModel
import com.example.ui.auth.PilihPeranScreen
import com.example.data.PenggunaBankSoal
import com.example.model.MateriTugas
import com.example.model.PeranPenggunaSekolah
import com.example.ui.auth.PilihSistemScreen
import com.example.ui.auth.SplashScreen
import com.example.ui.guru.ArsipMateriScreen
import com.example.ui.guru.BankSoalScreen
import com.example.ui.guru.BuatTugasScreen
import com.example.ui.guru.DashboardGuruMapelScreen
import com.example.ui.guru.DashboardGuruScreen
import com.example.ui.guru.DetailMateriGuruScreen
import com.example.ui.guru.GabungKelasGuruMapelScreen
import com.example.ui.guru.GeneratorTemplateScreen
import com.example.ui.guru.GuruTab
import com.example.ui.guru.KelolaKelasScreen
import com.example.ui.guru.LoginGuruMapelScreen
import com.example.ui.guru.RekapNilaiGuruScreen
import com.example.ui.guru.TambahMateriScreen
import com.example.ui.murid.BacaMateriScreen
import com.example.ui.murid.BerandaMuridScreen
import com.example.ui.murid.GabungKelasScreen
import com.example.ui.murid.KuisMuridScreen
import com.example.ui.murid.LoginMuridScreen
import com.example.ui.ortu.MasukOrtuScreen
import com.example.ui.ortu.PantauAnakScreen
import com.example.ui.tk.DashboardGuruTkScreen
import com.example.ui.tk.LoginGuruTkScreen
import com.example.ui.tk.MasukOrtuTkScreen
import com.example.ui.tk.PantauAnakTkScreen
import com.example.ui.tk.PilihKelasPendampingScreen
import com.example.ui.tk.PilihPeranTkScreen

@Composable
fun PelajariaNavGraph(
    viewModel: PelajariaViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val switchToSekolahRoleSelection: () -> Unit = {
        navController.popBackStack(ScreenRoutes.PILIH_PERAN, inclusive = false)
    }

    val switchToTkRoleSelection: () -> Unit = {
        navController.popBackStack(ScreenRoutes.PILIH_PERAN_TK, inclusive = false)
    }

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.SPLASH,
    ) {
        // Splash Screen
        composable(ScreenRoutes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(ScreenRoutes.PILIH_SISTEM) {
                        popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        // Pemilihan Sistem (Sekolah vs TK)
        composable(ScreenRoutes.PILIH_SISTEM) {
            PilihSistemScreen(
                onPilihSistemSekolah = {
                    navController.navigate(ScreenRoutes.PILIH_PERAN)
                },
                onPilihSistemTk = {
                    navController.navigate(ScreenRoutes.PILIH_PERAN_TK)
                },
            )
        }

        // ==================== SISTEM SEKOLAH ====================

        composable(ScreenRoutes.PILIH_PERAN) {
            PilihPeranScreen(
                onBackToSistem = { navController.popBackStack() },
                onPilihGuru = {
                    navController.navigate(ScreenRoutes.DASHBOARD_GURU)
                },
                onPilihGuruMapel = {
                    navController.navigate(ScreenRoutes.LOGIN_GURU_MAPEL)
                },
                onPilihMurid = {
                    navController.navigate(ScreenRoutes.LOGIN_MURID)
                },
                onPilihOrtu = {
                    navController.navigate(ScreenRoutes.MASUK_ORTU)
                },
            )
        }

        val navigateWaliTab: (GuruTab) -> Unit = { tab ->
            val targetRoute = when (tab) {
                GuruTab.DASHBOARD -> ScreenRoutes.DASHBOARD_GURU
                GuruTab.KELOLA -> ScreenRoutes.KELOLA_KELAS_GURU
                GuruTab.MATERI -> ScreenRoutes.ARSIP_MATERI_WALI
            }
            navController.navigate(targetRoute) {
                popUpTo(ScreenRoutes.DASHBOARD_GURU) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        val navigateGuruMapelTab: (GuruTab) -> Unit = { tab ->
            val targetRoute = when (tab) {
                GuruTab.DASHBOARD -> ScreenRoutes.DASHBOARD_GURU_MAPEL
                GuruTab.MATERI -> ScreenRoutes.ARSIP_MATERI_MAPEL
                GuruTab.KELOLA -> ScreenRoutes.DASHBOARD_GURU_MAPEL // Guru Mapel tidak memiliki menu Kelola
            }
            navController.navigate(targetRoute) {
                popUpTo(ScreenRoutes.DASHBOARD_GURU_MAPEL) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        // Alur Wali Kelas / Guru Kelas
        composable(ScreenRoutes.DASHBOARD_GURU) {
            DashboardGuruScreen(
                uiState = uiState,
                onBackToRole = switchToSekolahRoleSelection,
                onSelectTab = navigateWaliTab,
                onOpenTambahMateri = {
                    navController.navigate(
                        ScreenRoutes.tambahMateri(
                            kelasId = uiState.kelas.id,
                            isWaliKelas = true,
                        ),
                    )
                },
                onOpenRekapNilai = { materiId ->
                    navController.navigate(ScreenRoutes.rekapNilaiGuru(materiId))
                },
                onOpenBankSoal = {
                    navController.navigate(ScreenRoutes.BANK_SOAL)
                },
                onOpenGeneratorTemplate = {
                    navController.navigate(ScreenRoutes.GENERATOR_TEMPLATE)
                },
                onOpenBuatTugas = {
                    navController.navigate(
                        ScreenRoutes.buatTugas(
                            kelasId = uiState.kelas.id,
                            mapel = "Matematika",
                        ),
                    )
                },
                onMessageShown = {
                    viewModel.clearPendingTeacherMessage()
                },
            )
        }

        composable(ScreenRoutes.KELOLA_KELAS_GURU) {
            KelolaKelasScreen(
                uiState = uiState,
                onBackToRole = switchToSekolahRoleSelection,
                onSelectTab = navigateWaliTab,
                onTambahMurid = { namaLengkap, namaPanggilan, nis, password, kodeOrtu ->
                    viewModel.tambahMurid(namaLengkap, namaPanggilan, nis, password, kodeOrtu)
                },
                onEditMurid = { muridId, namaLengkap, namaPanggilan, nis, password, kodeOrtu ->
                    viewModel.editMurid(muridId, namaLengkap, namaPanggilan, nis, password, kodeOrtu)
                },
                onHapusMurid = { muridId ->
                    viewModel.hapusMurid(muridId)
                },
                onTambahGuruMapel = { nama, email, nip, mapelList ->
                    viewModel.tambahGuruMapelKeKelas(nama, email, nip, mapelList)
                },
                onEditGuruMapel = { penugasanId, nama, email, nip, mapelList ->
                    viewModel.editGuruMapelDiKelas(penugasanId, nama, email, nip, mapelList)
                },
                onSetujuiGuruMapel = { penugasanId ->
                    viewModel.setujuiPenugasanGuruMapelDiKelas(penugasanId)
                },
                onHapusGuruMapel = { penugasanId ->
                    viewModel.hapusGuruMapelDariKelas(penugasanId)
                },
                onMessageShown = {
                    viewModel.clearPendingTeacherMessage()
                },
            )
        }

        composable(ScreenRoutes.ARSIP_MATERI_WALI) {
            ArsipMateriScreen(
                uiState = uiState,
                isWaliKelas = true,
                canManageMateri = { materi ->
                    viewModel.canManageMateri(materi, isWaliKelas = true)
                },
                onBackToDashboard = { navigateWaliTab(GuruTab.DASHBOARD) },
                onSwitchRoleClick = switchToSekolahRoleSelection,
                onSelectTab = navigateWaliTab,
                onPilihKelasGuruMapel = {},
                onLihatMateri = { materiId ->
                    navController.navigate(ScreenRoutes.detailMateriGuru(materiId))
                },
                onHapusMateri = { materiId ->
                    viewModel.hapusMateri(materiId, isWaliKelas = true)
                },
                onMessageShown = {
                    viewModel.clearPendingTeacherMessage()
                },
            )
        }

        composable(
            route = ScreenRoutes.DETAIL_MATERI_GURU,
            arguments = listOf(navArgument("materiId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val materiId = backStackEntry.arguments?.getString("materiId").orEmpty()
            val materi = uiState.daftarMateri.find { it.id == materiId }
            DetailMateriGuruScreen(
                materi = materi,
                onBackClick = { navController.popBackStack() },
                onOpenRekapNilai = { id ->
                    navController.navigate(ScreenRoutes.rekapNilaiGuru(id))
                },
                onToggleStatusPublikasi = { id, statusBaru ->
                    viewModel.ubahStatusPublikasiMateri(id, statusBaru)
                },
            )
        }

        composable(
            route = ScreenRoutes.TAMBAH_MATERI,
            arguments = listOf(
                navArgument("kelasId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("defaultMapel") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("isWaliKelas") {
                    type = NavType.BoolType
                    defaultValue = true
                },
            ),
        ) { backStackEntry ->
            val kelasIdArg = backStackEntry.arguments?.getString("kelasId").orEmpty()
                .ifBlank { uiState.kelas.id }
            val defaultMapelArg = backStackEntry.arguments?.getString("defaultMapel").orEmpty()
            val isWaliKelasArg = backStackEntry.arguments?.getBoolean("isWaliKelas") ?: true
            val approvedAssignments = uiState.daftarPenugasanGuruMapel.filter {
                it.guruId == uiState.akunGuruMapel.id &&
                    it.status == com.example.model.StatusPenugasan.DISETUJUI
            }
            val scopedClasses = if (isWaliKelasArg) {
                listOf(uiState.kelas)
            } else {
                approvedAssignments.mapNotNull { assignment ->
                    uiState.daftarKelasSekolah.find { it.id == assignment.kelasId }
                }.ifEmpty { listOf(uiState.kelas) }
            }
            val scopedMapel = if (isWaliKelasArg) {
                listOf("IPA", "Matematika", "Bahasa Indonesia", "IPS")
            } else {
                approvedAssignments.flatMap { it.mapelDiampu }.distinct()
                    .ifEmpty { listOf("IPA", "Matematika", "Bahasa Indonesia", "IPS") }
            }
            TambahMateriScreen(
                defaultMapel = defaultMapelArg.ifBlank { null },
                availableKelas = scopedClasses,
                initialKelasId = kelasIdArg,
                availableMapel = scopedMapel,
                importedPdfState = uiState.importedPdfState,
                onPdfSelected = { uriString, repository ->
                    viewModel.pilihDokumenPdf(uriString, repository)
                },
                onPdfPageChanged = { pageIndex ->
                    viewModel.pindahHalamanPdf(pageIndex)
                },
                onHapusPdf = {
                    viewModel.hapusDokumenPdf()
                },
                onClearPdfError = {
                    viewModel.clearPdfError()
                },
                onSimpanPdfClick = { repository, targetKelasId, mapel, judul, deskripsi, statusPublikasi ->
                    val pembuatId = if (isWaliKelasArg) "wali-kelas-4b" else uiState.akunGuruMapel.id
                    val namaPembuat = if (isWaliKelasArg) uiState.kelas.waliKelas else uiState.akunGuruMapel.nama
                    viewModel.simpanMateriPdf(
                        repository = repository,
                        kelasId = targetKelasId,
                        mapel = mapel,
                        judul = judul,
                        deskripsi = deskripsi,
                        statusPublikasi = statusPublikasi,
                        pembuatId = pembuatId,
                        namaPembuat = namaPembuat,
                        onSuccess = {
                            navController.popBackStack()
                        },
                    )
                },
                onBackClick = { navController.popBackStack() },
                onTerbitkanClick = { mapel, judul, temaSlide, daftarSlide, sertakanSoal, daftarSoal ->
                    val pembuatId = if (isWaliKelasArg) "wali-kelas-4b" else uiState.akunGuruMapel.id
                    val namaPembuat = if (isWaliKelasArg) uiState.kelas.waliKelas else uiState.akunGuruMapel.nama
                    viewModel.terbitkanMateri(
                        mapel = mapel,
                        judul = judul,
                        sertakanLatihanSoal = sertakanSoal,
                        daftarSoal = daftarSoal,
                        kelasId = kelasIdArg,
                        temaSlide = temaSlide,
                        daftarSlide = daftarSlide,
                        pembuatId = pembuatId,
                        namaPembuat = namaPembuat,
                    )
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = ScreenRoutes.REKAP_NILAI_GURU,
            arguments = listOf(navArgument("materiId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val materiId = backStackEntry.arguments?.getString("materiId").orEmpty()
            val materi = uiState.daftarMateri.find { it.id == materiId }
            RekapNilaiGuruScreen(
                materi = materi,
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onBeriNilaiEsai = { hasilKuisId, essayScores, catatanGuru ->
                    viewModel.beriNilaiEsaiManual(materiId, hasilKuisId, essayScores, catatanGuru)
                },
            )
        }

        // Alur Guru Mata Pelajaran
        composable(ScreenRoutes.LOGIN_GURU_MAPEL) {
            LoginGuruMapelScreen(
                defaultNama = uiState.akunGuruMapel.nama,
                defaultEmail = uiState.akunGuruMapel.email,
                onBackClick = { navController.popBackStack() },
                onLoginSuccess = { nama, email ->
                    viewModel.loginGuruMapel(nama, email)
                    navController.navigate(ScreenRoutes.GABUNG_KELAS_GURU_MAPEL)
                },
            )
        }

        composable(ScreenRoutes.GABUNG_KELAS_GURU_MAPEL) {
            GabungKelasGuruMapelScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onCariKelas = { kode -> viewModel.cariKelasSekolahByKode(kode) },
                onKirimPermintaan = { kelasId, mapelList ->
                    viewModel.kirimPermintaanGabungGuruMapel(kelasId, mapelList)
                },
                onSimulasikanDisetujui = { penugasanId ->
                    viewModel.simulasikanPersetujuanSekolah(penugasanId)
                },
                onBukaDashboardKelas = { kelasId ->
                    viewModel.pilihKelasGuruMapel(kelasId)
                    navController.navigate(ScreenRoutes.DASHBOARD_GURU_MAPEL)
                },
                onMessageShown = { viewModel.clearPendingTeacherMessage() },
            )
        }

        composable(ScreenRoutes.DASHBOARD_GURU_MAPEL) {
            DashboardGuruMapelScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onSwitchRoleClick = switchToSekolahRoleSelection,
                onSelectTab = navigateGuruMapelTab,
                onPilihKelas = { kelasId -> viewModel.pilihKelasGuruMapel(kelasId) },
                onKelolaPenugasan = { navController.popBackStack() },
                onOpenTambahMateri = { kelasId, defaultMapel ->
                    navController.navigate(
                        ScreenRoutes.tambahMateri(
                            kelasId = kelasId,
                            defaultMapel = defaultMapel,
                            isWaliKelas = false,
                        ),
                    )
                },
                onOpenRekapNilai = { materiId ->
                    navController.navigate(ScreenRoutes.rekapNilaiGuru(materiId))
                },
                onOpenBankSoal = {
                    navController.navigate(ScreenRoutes.BANK_SOAL)
                },
                onOpenGeneratorTemplate = {
                    navController.navigate(ScreenRoutes.GENERATOR_TEMPLATE)
                },
                onOpenBuatTugas = { targetKelasId, defaultMapel ->
                    navController.navigate(
                        ScreenRoutes.buatTugas(
                            kelasId = targetKelasId,
                            mapel = defaultMapel,
                        ),
                    )
                },
                onMessageShown = { viewModel.clearPendingTeacherMessage() },
            )
        }

        composable(ScreenRoutes.ARSIP_MATERI_MAPEL) {
            ArsipMateriScreen(
                uiState = uiState,
                isWaliKelas = false,
                canManageMateri = { materi ->
                    viewModel.canManageMateri(materi, isWaliKelas = false)
                },
                onBackToDashboard = { navigateGuruMapelTab(GuruTab.DASHBOARD) },
                onSwitchRoleClick = switchToSekolahRoleSelection,
                onSelectTab = navigateGuruMapelTab,
                onPilihKelasGuruMapel = { kelasId ->
                    viewModel.pilihKelasGuruMapel(kelasId)
                },
                onLihatMateri = { materiId ->
                    navController.navigate(ScreenRoutes.detailMateriGuru(materiId))
                },
                onHapusMateri = { materiId ->
                    viewModel.hapusMateri(materiId, isWaliKelas = false)
                },
                onMessageShown = {
                    viewModel.clearPendingTeacherMessage()
                },
            )
        }

        // Alur Murid (Login NIS + Gabung Kelas + Beranda + Materi + Kuis)
        composable(ScreenRoutes.LOGIN_MURID) {
            LoginMuridScreen(
                onBackClick = { navController.popBackStack() },
                onLoginSubmit = { nis, password ->
                    viewModel.loginMuridDenganNis(nis, password)
                },
                onLoginSuccess = {
                    navController.navigate(ScreenRoutes.GABUNG_KELAS)
                },
            )
        }

        composable(ScreenRoutes.GABUNG_KELAS) {
            GabungKelasScreen(
                onBackClick = { navController.popBackStack() },
                onMasukKelas = { kodeKelas, namaPanggilan ->
                    viewModel.gabungSebagaiMurid(kodeKelas, namaPanggilan)
                    navController.navigate(ScreenRoutes.BERANDA_MURID)
                },
            )
        }

        composable(ScreenRoutes.BERANDA_MURID) {
            BerandaMuridScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onSwitchRoleClick = switchToSekolahRoleSelection,
                onOpenMateri = { materiId ->
                    navController.navigate(ScreenRoutes.bacaMateri(materiId))
                },
            )
        }

        composable(
            route = ScreenRoutes.BACA_MATERI,
            arguments = listOf(navArgument("materiId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val materiId = backStackEntry.arguments?.getString("materiId").orEmpty()
            val materi = uiState.daftarMateri.find { it.id == materiId }
            val hasilKuis = uiState.daftarHasilKuis.find {
                it.muridId == uiState.activeMurid.id && it.materiId == materiId
            }
            val statusBacaObj = uiState.daftarStatusBaca.find {
                it.muridId == uiState.activeMurid.id && it.materiId == materiId
            }
            val statusMembaca = uiState.getStatusMembaca(uiState.activeMurid.id, materiId)
            val statusSoal = uiState.getStatusPengerjaanSoal(uiState.activeMurid.id, materiId)
            BacaMateriScreen(
                materi = materi,
                hasilKuis = hasilKuis,
                statusBacaMateri = statusBacaObj,
                statusMembaca = statusMembaca,
                statusSoal = statusSoal,
                onMarkAsRead = { id ->
                    viewModel.tandaiMateriDibaca(id)
                },
                onSimpanProgresPdf = { id, pageIndex, mode ->
                    viewModel.simpanProgresBacaPdf(id, pageIndex, mode)
                },
                onBackClick = { navController.popBackStack() },
                onMulaiLatihan = { id ->
                    navController.navigate(ScreenRoutes.kuisMurid(id))
                },
            )
        }

        composable(
            route = ScreenRoutes.KUIS_MURID,
            arguments = listOf(navArgument("materiId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val materiId = backStackEntry.arguments?.getString("materiId").orEmpty()
            val materi = uiState.daftarMateri.find { it.id == materiId }
            val progresSementara = uiState.daftarProgresKuis.find {
                it.muridId == uiState.activeMurid.id && it.materiId == materiId
            }?.jawabanSementara.orEmpty()
            KuisMuridScreen(
                materi = materi,
                namaMurid = uiState.activeMurid.nama,
                initialJawabanSementara = progresSementara,
                onProgresBerubah = { jawabanSementara ->
                    viewModel.tandaiKuisSedangDikerjakan(
                        materiId = materiId,
                        jawabanSementara = jawabanSementara,
                    )
                },
                onCloseClick = { navController.popBackStack() },
                onSelesaiKuis = { jawabanMurid, daftarSoal ->
                    viewModel.simpanHasilKuis(
                        materiId = materiId,
                        jawabanMurid = jawabanMurid,
                        daftarSoal = daftarSoal,
                    )
                },
                onSelesaiKuisLengkap = { p, k, t, daftarSoal ->
                    viewModel.simpanHasilKuisLengkap(
                        materiId = materiId,
                        jawabanPilihan = p,
                        jawabanKompleks = k,
                        jawabanTeks = t,
                        daftarSoal = daftarSoal,
                    )
                },
                onKembaliKeBeranda = {
                    navController.popBackStack(ScreenRoutes.BERANDA_MURID, inclusive = false)
                },
            )
        }

        // Alur Orang Tua Sekolah
        composable(ScreenRoutes.MASUK_ORTU) {
            MasukOrtuScreen(
                onBackClick = { navController.popBackStack() },
                onLihatProgres = { kodePantau ->
                    viewModel.masukSebagaiOrtu(kodePantau)
                    navController.navigate(ScreenRoutes.PANTAU_ANAK)
                },
            )
        }

        composable(ScreenRoutes.PANTAU_ANAK) {
            PantauAnakScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onSwitchRoleClick = switchToSekolahRoleSelection,
            )
        }

        // ==================== SISTEM TK ====================

        composable(ScreenRoutes.PILIH_PERAN_TK) {
            PilihPeranTkScreen(
                onBackToSistem = { navController.popBackStack() },
                onPilihGuruKelas = {
                    navController.navigate(ScreenRoutes.loginGuruTk(RoleTk.GURU_KELAS.name))
                },
                onPilihGuruPendamping = {
                    navController.navigate(ScreenRoutes.loginGuruTk(RoleTk.GURU_PENDAMPING.name))
                },
                onPilihOrtuTk = {
                    navController.navigate(ScreenRoutes.MASUK_ORTU_TK)
                },
            )
        }

        composable(
            route = ScreenRoutes.LOGIN_GURU_TK,
            arguments = listOf(navArgument("role") { type = NavType.StringType }),
        ) { backStackEntry ->
            val roleArg = backStackEntry.arguments?.getString("role").orEmpty()
            val roleTk = runCatching { RoleTk.valueOf(roleArg) }.getOrDefault(RoleTk.GURU_KELAS)
            LoginGuruTkScreen(
                roleTk = roleTk,
                daftarGuruTk = uiState.daftarGuruTk,
                daftarKelasTk = uiState.daftarKelasTk,
                onBackClick = { navController.popBackStack() },
                onLoginSuccess = { guruId ->
                    viewModel.loginGuruTk(guruId)
                    if (roleTk == RoleTk.GURU_PENDAMPING) {
                        navController.navigate(ScreenRoutes.PILIH_KELAS_PENDAMPING)
                    } else {
                        navController.navigate(ScreenRoutes.DASHBOARD_GURU_TK)
                    }
                },
            )
        }

        composable(ScreenRoutes.PILIH_KELAS_PENDAMPING) {
            val kelasPenugasan = viewModel.getKelasTkUntukGuruAktif()
            PilihKelasPendampingScreen(
                uiState = uiState,
                kelasPenugasan = kelasPenugasan,
                onBackClick = { navController.popBackStack() },
                onPilihKelas = { kelasTkId ->
                    viewModel.pilihKelasTk(kelasTkId)
                    navController.navigate(ScreenRoutes.DASHBOARD_GURU_TK)
                },
            )
        }

        composable(ScreenRoutes.DASHBOARD_GURU_TK) {
            val kelasPenugasan = viewModel.getKelasTkUntukGuruAktif()
            val canSwitchClass = uiState.activeGuruTk.role == RoleTk.GURU_PENDAMPING && kelasPenugasan.size > 1
            DashboardGuruTkScreen(
                uiState = uiState,
                canSwitchClass = canSwitchClass,
                onBackClick = { navController.popBackStack() },
                onSwitchRoleClick = switchToTkRoleSelection,
                onChangeClassClick = {
                    navController.popBackStack(ScreenRoutes.PILIH_KELAS_PENDAMPING, inclusive = false)
                },
                onUbahKehadiran = { anakId, kehadiran ->
                    viewModel.ubahKehadiranAnakTk(anakId, kehadiran)
                },
                onTambahDokumentasi = { kelasTkId, judul, deskripsi, kategori, dibagikan, sertakanFoto ->
                    viewModel.tambahDokumentasiTk(
                        kelasTkId = kelasTkId,
                        judul = judul,
                        deskripsi = deskripsi,
                        kategori = kategori,
                        dibagikanKeOrtu = dibagikan,
                        sertakanFotoSimulasi = sertakanFoto,
                    )
                },
                onTambahCatatan = { anakId, kelasTkId, kategori, catatan ->
                    viewModel.tambahCatatanPerkembanganTk(
                        anakId = anakId,
                        kelasTkId = kelasTkId,
                        kategori = kategori,
                        catatan = catatan,
                    )
                },
                onTambahPengumuman = { kelasTkId, judul, isi ->
                    viewModel.tambahPengumumanTk(kelasTkId, judul, isi)
                },
                onMessageShown = { viewModel.clearPendingTkMessage() },
            )
        }

        composable(ScreenRoutes.MASUK_ORTU_TK) {
            MasukOrtuTkScreen(
                onBackClick = { navController.popBackStack() },
                onLihatPerkembangan = { kodeOrtu ->
                    viewModel.masukSebagaiOrtuTk(kodeOrtu)
                    navController.navigate(ScreenRoutes.PANTAU_ANAK_TK)
                },
            )
        }

        composable(ScreenRoutes.PANTAU_ANAK_TK) {
            PantauAnakTkScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onSwitchRoleClick = switchToTkRoleSelection,
            )
        }
    }
}
