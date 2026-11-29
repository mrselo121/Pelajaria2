package com.example.model

enum class PeranPenggunaSekolah(val label: String) {
    ADMIN("Admin Sekolah"),
    WALI_KELAS("Wali Kelas"),
    GURU_MAPEL("Guru Mata Pelajaran"),
}

data class BankSoalItem(
    val id: String = "",
    val kelasTarget: String = "Kelas 4B",
    val kelasId: String = "kelas-4b",
    val mapel: String = "Matematika",
    val babAtauTopik: String = "Umum",
    val tingkatKesulitan: TingkatKesulitan = TingkatKesulitan.SEDANG,
    val tipeSoal: TipeSoal = TipeSoal.PILIHAN_GANDA,
    val pertanyaan: String = "",
    val pilihan: List<String> = emptyList(),
    val kunciJawabanIndex: Int = 0,
    val kunciJawabanIndices: Set<Int> = emptySet(),
    val kunciJawabanTeks: String = "",
    val pembahasan: String = "",
    val gambarUri: String? = null,
    val gambarResKey: String? = null,
    val pembuatId: String = "",
    val namaPembuat: String = "",
    val peranPembuat: PeranPenggunaSekolah = PeranPenggunaSekolah.WALI_KELAS,
    val sumberGenerator: Boolean = false,
    val dibuatPadaMillis: Long = System.currentTimeMillis(),
    val diperbaruiPadaMillis: Long = dibuatPadaMillis,
) {
    fun toSoalSnapshot(snapshotId: String): Soal {
        return Soal(
            id = snapshotId,
            pertanyaan = pertanyaan,
            tipeSoal = tipeSoal,
            pilihan = pilihan.toList(),
            kunciJawabanIndex = kunciJawabanIndex,
            kunciJawabanIndices = kunciJawabanIndices.toSet(),
            kunciJawabanTeks = kunciJawabanTeks,
            kunciTerverifikasi = true,
            pembahasan = pembahasan,
            gambarUri = gambarUri,
            gambarResKey = gambarResKey,
        )
    }
}

data class FilterBankSoal(
    val query: String = "",
    val kelasTarget: String? = null,
    val mapel: String? = null,
    val babAtauTopik: String? = null,
    val tingkatKesulitan: TingkatKesulitan? = null,
    val tipeSoal: TipeSoal? = null,
)
