package com.example.data

import com.example.model.HasilKuis
import com.example.model.PdfReadMode
import com.example.model.ProgresKuisSementara
import com.example.model.StatusBacaMateri
import com.example.model.StatusPenilaian

/**
 * Kontrak penyimpanan status belajar Sistem Sekolah.
 * Implementasi saat ini menggunakan data lokal in-memory dan siap diganti
 * dengan implementasi Firebase Firestore pada tahap integrasi berikutnya.
 */
interface PelajariaLearningRepository {
    fun getStatusBacaList(): List<StatusBacaMateri>
    fun getProgresKuisList(): List<ProgresKuisSementara>
    fun getHasilKuisList(): List<HasilKuis>

    fun tandaiMateriDibaca(
        muridId: String,
        materiId: String,
        waktuDibaca: String = "Baru saja",
    ): List<StatusBacaMateri>

    fun simpanProgresBacaPdf(
        muridId: String,
        materiId: String,
        halamanTerakhir: Int,
        modeBacaTerakhir: PdfReadMode,
        waktuTerakhirDibukaMillis: Long = System.currentTimeMillis(),
        waktuDibaca: String = "Baru saja",
    ): List<StatusBacaMateri>

    fun simpanProgresKuisSementara(
        muridId: String,
        materiId: String,
        jawabanSementara: Map<String, Int>,
    ): List<ProgresKuisSementara>

    fun simpanHasilKuis(
        muridId: String,
        materiId: String,
        skor: Int,
        jawabanMurid: Map<String, Int>,
        waktuSelesai: String = "Baru saja",
    ): Pair<List<HasilKuis>, List<ProgresKuisSementara>>

    fun simpanHasilKuisLengkap(
        muridId: String,
        materiId: String,
        skor: Int,
        jawabanMurid: Map<String, Int>,
        jawabanKompleksMurid: Map<String, Set<Int>> = emptyMap(),
        jawabanTeksMurid: Map<String, String> = emptyMap(),
        nilaiPerSoal: Map<String, Int> = emptyMap(),
        statusPenilaian: StatusPenilaian = StatusPenilaian.SELESAI_DINILAI,
        catatanKoreksiGuru: String = "",
        waktuSelesai: String = "Baru saja",
    ): Pair<List<HasilKuis>, List<ProgresKuisSementara>>

    fun nilaiEsaiManual(
        hasilKuisId: String,
        skorBaru: Int,
        nilaiPerSoalBaru: Map<String, Int>,
        catatanKoreksiGuru: String,
    ): List<HasilKuis>

    fun hapusDataBelajarMurid(muridId: String)
    fun hapusDataBelajarMateri(materiId: String)
}

class LocalPelajariaLearningRepository(
    initialStatusBaca: List<StatusBacaMateri> = DummyData.statusBacaAwal,
    initialProgresKuis: List<ProgresKuisSementara> = emptyList(),
    initialHasilKuis: List<HasilKuis> = DummyData.hasilKuisAwal,
) : PelajariaLearningRepository {

    private var statusBacaList = initialStatusBaca
    private var progresKuisList = initialProgresKuis
    private var hasilKuisList = initialHasilKuis

    override fun getStatusBacaList(): List<StatusBacaMateri> = statusBacaList

    override fun getProgresKuisList(): List<ProgresKuisSementara> = progresKuisList

    override fun getHasilKuisList(): List<HasilKuis> = hasilKuisList

    override fun tandaiMateriDibaca(
        muridId: String,
        materiId: String,
        waktuDibaca: String,
    ): List<StatusBacaMateri> {
        val sudahAda = statusBacaList.any {
            it.muridId == muridId && it.materiId == materiId && it.sudahDibaca
        }
        if (!sudahAda) {
            val baru = StatusBacaMateri(
                id = "sb-${muridId}-${materiId}",
                muridId = muridId,
                materiId = materiId,
                sudahDibaca = true,
                waktuDibaca = waktuDibaca,
                waktuTerakhirDibukaMillis = System.currentTimeMillis(),
            )
            statusBacaList = listOf(baru) + statusBacaList
        }
        return statusBacaList
    }

    override fun simpanProgresBacaPdf(
        muridId: String,
        materiId: String,
        halamanTerakhir: Int,
        modeBacaTerakhir: PdfReadMode,
        waktuTerakhirDibukaMillis: Long,
        waktuDibaca: String,
    ): List<StatusBacaMateri> {
        val existing = statusBacaList.find { it.muridId == muridId && it.materiId == materiId }
        val updatedEntry = (existing ?: StatusBacaMateri(
            id = "sb-${muridId}-${materiId}",
            muridId = muridId,
            materiId = materiId,
            sudahDibaca = true,
            waktuDibaca = waktuDibaca,
        )).copy(
            sudahDibaca = true,
            waktuDibaca = waktuDibaca,
            halamanTerakhir = halamanTerakhir.coerceAtLeast(0),
            modeBacaTerakhir = modeBacaTerakhir,
            waktuTerakhirDibukaMillis = waktuTerakhirDibukaMillis,
        )
        val filtered = statusBacaList.filterNot { it.muridId == muridId && it.materiId == materiId }
        statusBacaList = listOf(updatedEntry) + filtered
        return statusBacaList
    }

    override fun simpanProgresKuisSementara(
        muridId: String,
        materiId: String,
        jawabanSementara: Map<String, Int>,
    ): List<ProgresKuisSementara> {
        if (jawabanSementara.isEmpty()) return progresKuisList
        val filtered = progresKuisList.filterNot {
            it.muridId == muridId && it.materiId == materiId
        }
        val baru = ProgresKuisSementara(
            muridId = muridId,
            materiId = materiId,
            jawabanSementara = jawabanSementara,
        )
        progresKuisList = listOf(baru) + filtered
        return progresKuisList
    }

    override fun simpanHasilKuis(
        muridId: String,
        materiId: String,
        skor: Int,
        jawabanMurid: Map<String, Int>,
        waktuSelesai: String,
    ): Pair<List<HasilKuis>, List<ProgresKuisSementara>> {
        return simpanHasilKuisLengkap(
            muridId = muridId,
            materiId = materiId,
            skor = skor,
            jawabanMurid = jawabanMurid,
            waktuSelesai = waktuSelesai,
        )
    }

    override fun simpanHasilKuisLengkap(
        muridId: String,
        materiId: String,
        skor: Int,
        jawabanMurid: Map<String, Int>,
        jawabanKompleksMurid: Map<String, Set<Int>>,
        jawabanTeksMurid: Map<String, String>,
        nilaiPerSoal: Map<String, Int>,
        statusPenilaian: StatusPenilaian,
        catatanKoreksiGuru: String,
        waktuSelesai: String,
    ): Pair<List<HasilKuis>, List<ProgresKuisSementara>> {
        val filteredHasil = hasilKuisList.filterNot {
            it.muridId == muridId && it.materiId == materiId
        }
        val hasilBaru = HasilKuis(
            id = "hk-${System.currentTimeMillis()}",
            muridId = muridId,
            materiId = materiId,
            skor = skor,
            jawabanMurid = jawabanMurid,
            jawabanKompleksMurid = jawabanKompleksMurid,
            jawabanTeksMurid = jawabanTeksMurid,
            nilaiPerSoal = nilaiPerSoal,
            statusPenilaian = statusPenilaian,
            catatanKoreksiGuru = catatanKoreksiGuru,
            waktuSelesai = waktuSelesai,
        )
        hasilKuisList = listOf(hasilBaru) + filteredHasil
        progresKuisList = progresKuisList.filterNot {
            it.muridId == muridId && it.materiId == materiId
        }
        return hasilKuisList to progresKuisList
    }

    override fun nilaiEsaiManual(
        hasilKuisId: String,
        skorBaru: Int,
        nilaiPerSoalBaru: Map<String, Int>,
        catatanKoreksiGuru: String,
    ): List<HasilKuis> {
        hasilKuisList = hasilKuisList.map { item ->
            if (item.id == hasilKuisId) {
                item.copy(
                    skor = skorBaru,
                    nilaiPerSoal = nilaiPerSoalBaru,
                    statusPenilaian = StatusPenilaian.SELESAI_DINILAI,
                    catatanKoreksiGuru = catatanKoreksiGuru.trim(),
                )
            } else {
                item
            }
        }
        return hasilKuisList
    }

    override fun hapusDataBelajarMurid(muridId: String) {
        statusBacaList = statusBacaList.filterNot { it.muridId == muridId }
        progresKuisList = progresKuisList.filterNot { it.muridId == muridId }
        hasilKuisList = hasilKuisList.filterNot { it.muridId == muridId }
    }

    override fun hapusDataBelajarMateri(materiId: String) {
        statusBacaList = statusBacaList.filterNot { it.materiId == materiId }
        progresKuisList = progresKuisList.filterNot { it.materiId == materiId }
        hasilKuisList = hasilKuisList.filterNot { it.materiId == materiId }
    }
}
