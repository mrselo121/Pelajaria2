package com.example.model

data class Kelas(
    val id: String = "",
    val nama: String = "",
    val kodeKelas: String = "",
    val jumlahMurid: Int = 0,
    val waliKelas: String = "",
)

enum class TipeSoal(val label: String) {
    PILIHAN_GANDA("Pilihan Ganda"),
    BENAR_SALAH("Benar / Salah"),
    PILIHAN_GANDA_KOMPLEKS("Pilihan Ganda Kompleks"),
    ISIAN_SINGKAT("Isian Singkat"),
    URAIAN("Esai"),
}

enum class TingkatKesulitan(val label: String) {
    MUDAH("Mudah"),
    SEDANG("Sedang"),
    SULIT("Sulit"),
}

enum class StatusPenilaian(val label: String) {
    MENUNGGU_KOREKSI_ESAI("Menunggu Penilaian Guru"),
    SELESAI_DINILAI("Sudah Dinilai"),
}

enum class KondisiTampilKunci(val label: String) {
    SETELAH_SELESAI("Tampilkan Setelah Selesai"),
    SETELAH_DINILAI_GURU("Tampilkan Setelah Dinilai Guru"),
    TIDAK_DITAMPILKAN("Sembunyikan Kunci Jawaban"),
}

enum class StatusPublikasiMateri(val label: String) {
    DITERBITKAN("Diterbitkan"),
    DRAF("Draf"),
}

data class Soal(
    val id: String = "",
    val pertanyaan: String = "",
    val tipeSoal: TipeSoal = TipeSoal.PILIHAN_GANDA,
    val pilihan: List<String> = emptyList(),
    val kunciJawabanIndex: Int = 0,
    val kunciJawabanIndices: Set<Int> = emptySet(),
    val kunciJawabanTeks: String = "",
    val kunciTerverifikasi: Boolean = true,
    val pembahasan: String = "",
    val gambarUri: String? = null,
    val gambarResKey: String? = null,
)

enum class JenisPembelajaran {
    MATERI_SAJA,
    MATERI_DAN_SOAL,
}

enum class TemaSlide(
    val label: String,
    val deskripsi: String,
) {
    NATURE("Nature", "Nuansa hijau alami"),
    MODERN("Modern", "Minimalis bernuansa biru"),
    PLAYFUL("Playful", "Warna ceria ramah anak"),
    CLASSIC("Classic", "Hangat dan fokus teks"),
}

data class SlideMateri(
    val id: String = "",
    val urutan: Int = 1,
    val judulSlide: String = "",
    val isiSlide: String = "",
    val gambarUri: String? = null,
    val gambarResKey: String? = null,
    val adalahSampul: Boolean = false,
)

enum class StatusMembaca(val label: String) {
    BELUM_DIBACA("Belum Dibaca"),
    SUDAH_DIBACA("Sudah Dibaca"),
}

enum class StatusPengerjaanSoal(val label: String) {
    BELUM_DIKERJAKAN("Belum Dikerjakan"),
    SEDANG_DIKERJAKAN("Sedang Dikerjakan"),
    SELESAI("Selesai"),
}

enum class FilterJenisMateri(val label: String) {
    SEMUA("Semua"),
    MATERI_SAJA("Materi Saja"),
    MATERI_DAN_SOAL("Materi + Soal"),
}

enum class UrutanMateri(val label: String) {
    TERBARU("Terbaru"),
    TERLAMA("Terlama"),
}

data class MateriTugas(
    val id: String = "",
    val kelasId: String = "",
    val mapel: String = "",
    val judul: String = "",
    val deskripsi: String = "",
    val pengantar: String = "",
    val ringkasanPoin: List<String> = emptyList(),
    val catatanGuru: String? = null,
    val daftarSoal: List<Soal> = emptyList(),
    val tanggalTerbit: String = "",
    val publishedAtMillis: Long = 0L,
    val pembuatId: String = "wali-kelas-4b",
    val namaPembuat: String = "Ibu Sari Wulandari, S.Pd.",
    val temaSlide: TemaSlide = TemaSlide.MODERN,
    val daftarSlide: List<SlideMateri> = emptyList(),
    val pdfAttachment: PdfDocumentInfo? = null,
    val statusPublikasi: StatusPublikasiMateri = StatusPublikasiMateri.DITERBITKAN,
    val kondisiTampilKunci: KondisiTampilKunci = KondisiTampilKunci.SETELAH_SELESAI,
    val sumberBankSoalCount: Int = 0,
    val sumberTemplateCount: Int = 0,
) {
    val adaSoal: Boolean
        get() = daftarSoal.isNotEmpty()

    val isPdfMateri: Boolean
        get() = pdfAttachment != null

    val deskripsiEfektif: String
        get() = deskripsi.ifBlank { pengantar }

    val jenisPembelajaran: JenisPembelajaran
        get() = if (adaSoal) JenisPembelajaran.MATERI_DAN_SOAL else JenisPembelajaran.MATERI_SAJA

    val slidesEfektif: List<SlideMateri>
        get() {
            if (daftarSlide.isNotEmpty()) {
                return daftarSlide.sortedBy { it.urutan }
            }
            val hasil = mutableListOf<SlideMateri>()
            hasil.add(
                SlideMateri(
                    id = "${id}-sampul",
                    urutan = 1,
                    judulSlide = judul,
                    isiSlide = deskripsiEfektif,
                    adalahSampul = true,
                ),
            )
            ringkasanPoin.forEachIndexed { idx, poin ->
                hasil.add(
                    SlideMateri(
                        id = "${id}-poin-$idx",
                        urutan = idx + 2,
                        judulSlide = "Poin ${idx + 1}",
                        isiSlide = poin,
                    ),
                )
            }
            return hasil
        }
}

data class Murid(
    val id: String = "",
    val kelasId: String = "kelas-4b",
    val nama: String = "",
    val namaLengkap: String = "",
    val kodeOrtu: String = "",
    val avatarColorIndex: Int = 0,
    val nis: String = "",
    val password: String = "",
)

data class StatusBacaMateri(
    val id: String = "",
    val muridId: String = "",
    val materiId: String = "",
    val sudahDibaca: Boolean = true,
    val waktuDibaca: String = "",
    val halamanTerakhir: Int = 0,
    val modeBacaTerakhir: PdfReadMode = PdfReadMode.DOKUMEN,
    val waktuTerakhirDibukaMillis: Long = 0L,
)

data class ProgresKuisSementara(
    val muridId: String = "",
    val materiId: String = "",
    val jawabanSementara: Map<String, Int> = emptyMap(),
    val jawabanKompleksSementara: Map<String, Set<Int>> = emptyMap(),
    val jawabanTeksSementara: Map<String, String> = emptyMap(),
)

data class HasilKuis(
    val id: String = "",
    val muridId: String = "",
    val materiId: String = "",
    val skor: Int = 0,
    val jawabanMurid: Map<String, Int> = emptyMap(),
    val jawabanKompleksMurid: Map<String, Set<Int>> = emptyMap(),
    val jawabanTeksMurid: Map<String, String> = emptyMap(),
    val nilaiPerSoal: Map<String, Int> = emptyMap(),
    val statusPenilaian: StatusPenilaian = StatusPenilaian.SELESAI_DINILAI,
    val catatanKoreksiGuru: String = "",
    val waktuSelesai: String = "",
)

enum class StatusPenugasan(val label: String) {
    MENUNGGU_PERSETUJUAN("Menunggu Persetujuan"),
    DISETUJUI("Disetujui"),
}

data class AkunGuruMapel(
    val id: String = "",
    val nama: String = "",
    val email: String = "",
    val nip: String = "",
)

data class PenugasanGuruMapel(
    val id: String = "",
    val guruId: String = "",
    val kelasId: String = "",
    val mapelDiampu: List<String> = emptyList(),
    val status: StatusPenugasan = StatusPenugasan.MENUNGGU_PERSETUJUAN,
    val tanggalPengajuan: String = "",
)
