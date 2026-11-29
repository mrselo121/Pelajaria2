package com.example.navigation

object ScreenRoutes {
    // Entry & System Selection
    const val SPLASH = "splash"
    const val PILIH_SISTEM = "pilih_sistem"

    // Sistem Sekolah
    const val PILIH_PERAN = "pilih_peran"

    // Alur Wali Kelas / Guru Kelas (existing)
    const val DASHBOARD_GURU = "dashboard_guru"
    const val KELOLA_KELAS_GURU = "kelola_kelas_guru"
    const val ARSIP_MATERI_WALI = "arsip_materi_wali"
    const val DETAIL_MATERI_GURU = "detail_materi_guru/{materiId}"
    fun detailMateriGuru(materiId: String): String = "detail_materi_guru/$materiId"

    const val TAMBAH_MATERI = "tambah_materi?kelasId={kelasId}&defaultMapel={defaultMapel}&isWaliKelas={isWaliKelas}"
    fun tambahMateri(
        kelasId: String = "",
        defaultMapel: String = "",
        isWaliKelas: Boolean = true,
    ): String = "tambah_materi?kelasId=$kelasId&defaultMapel=$defaultMapel&isWaliKelas=$isWaliKelas"

    const val REKAP_NILAI_GURU = "rekap_nilai_guru/{materiId}"
    fun rekapNilaiGuru(materiId: String): String = "rekap_nilai_guru/$materiId"

    // Alur Guru Mata Pelajaran
    const val LOGIN_GURU_MAPEL = "login_guru_mapel"
    const val GABUNG_KELAS_GURU_MAPEL = "gabung_kelas_guru_mapel"
    const val DASHBOARD_GURU_MAPEL = "dashboard_guru_mapel"
    const val ARSIP_MATERI_MAPEL = "arsip_materi_mapel"

    // Alur Bank Soal, Generator Template & Buat Tugas
    const val BANK_SOAL = "bank_soal"
    const val GENERATOR_TEMPLATE = "generator_template"
    const val BUAT_TUGAS = "buat_tugas?kelasId={kelasId}&mapel={mapel}"
    fun buatTugas(kelasId: String = "", mapel: String = ""): String = "buat_tugas?kelasId=$kelasId&mapel=$mapel"

    // Alur Murid
    const val LOGIN_MURID = "login_murid"
    const val GABUNG_KELAS = "gabung_kelas"
    const val BERANDA_MURID = "beranda_murid"
    const val BACA_MATERI = "baca_materi/{materiId}"
    fun bacaMateri(materiId: String): String = "baca_materi/$materiId"
    const val KUIS_MURID = "kuis_murid/{materiId}"
    fun kuisMurid(materiId: String): String = "kuis_murid/$materiId"

    // Alur Orang Tua Sekolah
    const val MASUK_ORTU = "masuk_ortu"
    const val PANTAU_ANAK = "pantau_anak"

    // Sistem TK
    const val PILIH_PERAN_TK = "pilih_peran_tk"
    const val LOGIN_GURU_TK = "login_guru_tk/{role}"
    fun loginGuruTk(roleName: String): String = "login_guru_tk/$roleName"
    const val PILIH_KELAS_PENDAMPING = "pilih_kelas_pendamping"
    const val DASHBOARD_GURU_TK = "dashboard_guru_tk"
    const val MASUK_ORTU_TK = "masuk_ortu_tk"
    const val PANTAU_ANAK_TK = "pantau_anak_tk"
}
