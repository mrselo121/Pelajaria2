package com.example.model

enum class RoleTk(val label: String) {
    GURU_KELAS("Guru Kelas"),
    GURU_PENDAMPING("Guru Pendamping"),
}

enum class KehadiranTk(val label: String) {
    HADIR("Hadir"),
    IZIN("Izin"),
    BELUM_HADIR("Belum Hadir"),
}

enum class KategoriPerkembanganTk(
    val label: String,
    val labelSingkat: String,
    val deskripsiSingkat: String,
) {
    NILAI_AGAMA(
        label = "Nilai Agama dan Budi Pekerti",
        labelSingkat = "Agama & Budi Pekerti",
        deskripsiSingkat = "Kebiasaan berdoa, berbagi, dan bersikap santun",
    ),
    JATI_DIRI(
        label = "Jati Diri",
        labelSingkat = "Jati Diri",
        deskripsiSingkat = "Kemandirian, rasa percaya diri, dan gerak motorik",
    ),
    LITERASI_STEAM(
        label = "Dasar-Dasar Literasi, Matematika, Sains, Teknologi, Rekayasa, dan Seni",
        labelSingkat = "Literasi & Kreativitas",
        deskripsiSingkat = "Mengenal huruf, berhitung sederhana, alam, dan karya seni",
    ),
}

data class GuruTk(
    val id: String,
    val nama: String,
    val email: String,
    val role: RoleTk,
)

data class KelasTk(
    val id: String,
    val nama: String,
    val kelompok: String,
    val guruKelasId: String,
    val guruKelasNama: String,
    val guruPendampingId: String,
    val guruPendampingNama: String,
)

data class AnakTk(
    val id: String,
    val kelasTkId: String,
    val namaPanggilan: String,
    val namaLengkap: String,
    val kodeOrtu: String,
    val kehadiranHariIni: KehadiranTk,
    val avatarColorIndex: Int,
)

data class DokumentasiKegiatanTk(
    val id: String,
    val kelasTkId: String,
    val judul: String,
    val deskripsi: String,
    val kategori: KategoriPerkembanganTk,
    val tanggalWaktu: String,
    val namaPencatat: String,
    val dibagikanKeOrtu: Boolean = true,
    val hasPhoto: Boolean = true,
)

data class CatatanPerkembanganTk(
    val id: String,
    val anakId: String,
    val kelasTkId: String,
    val kategori: KategoriPerkembanganTk,
    val catatan: String,
    val tanggal: String,
    val namaPencatat: String,
)

data class PengumumanTk(
    val id: String,
    val kelasTkId: String,
    val judul: String,
    val isi: String,
    val pengirim: String,
    val tanggal: String,
)
