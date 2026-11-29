package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BankSoalRepository
import com.example.data.DummyData
import com.example.data.GradeCalculationResult
import com.example.data.GradingEngine
import com.example.data.LocalBankSoalRepository
import com.example.data.LocalPelajariaLearningRepository
import com.example.data.PdfDocumentRepository
import com.example.data.PelajariaLearningRepository
import com.example.data.PenggunaBankSoal
import com.example.model.AkunGuruMapel
import com.example.model.AnakTk
import com.example.model.BankSoalItem
import com.example.model.CatatanPerkembanganTk
import com.example.model.DokumentasiKegiatanTk
import com.example.model.FilterBankSoal
import com.example.model.GuruTk
import com.example.model.HasilKuis
import com.example.model.ImportedPdfState
import com.example.model.KategoriPerkembanganTk
import com.example.model.KehadiranTk
import com.example.model.Kelas
import com.example.model.KelasTk
import com.example.model.KondisiTampilKunci
import com.example.model.MateriTugas
import com.example.model.Murid
import com.example.model.PdfReadMode
import com.example.model.PdfUploadResult
import com.example.model.PdfValidationResult
import com.example.model.PengumumanTk
import com.example.model.PenugasanGuruMapel
import com.example.model.PeranPenggunaSekolah
import com.example.model.ProgresKuisSementara
import com.example.model.RoleTk
import com.example.model.SlideMateri
import com.example.model.Soal
import com.example.model.StatusBacaMateri
import com.example.model.StatusMembaca
import com.example.model.StatusPengerjaanSoal
import com.example.model.StatusPenugasan
import com.example.model.StatusPublikasiMateri
import com.example.model.TemaSlide
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class PelajariaUiState(
    // Sistem Sekolah State (existing fields preserved)
    val kelas: Kelas = DummyData.kelasUtama,
    val daftarKelasSekolah: List<Kelas> = DummyData.kelasSekolahList,
    val daftarMateri: List<MateriTugas> = DummyData.daftarMateriAwal,
    val daftarMurid: List<Murid> = DummyData.daftarMurid,
    val daftarStatusBaca: List<StatusBacaMateri> = DummyData.statusBacaAwal,
    val daftarProgresKuis: List<ProgresKuisSementara> = emptyList(),
    val daftarHasilKuis: List<HasilKuis> = DummyData.hasilKuisAwal,
    val activeMurid: Murid = DummyData.daftarMurid.first(),
    val selectedOrtuMurid: Murid = DummyData.daftarMurid.first(),
    val pendingTeacherMessage: String? = null,

    // Guru Mata Pelajaran State
    val akunGuruMapel: AkunGuruMapel = DummyData.akunGuruMapelDefault,
    val daftarGuruMapel: List<AkunGuruMapel> = DummyData.daftarGuruMapelAwal,
    val daftarPenugasanGuruMapel: List<PenugasanGuruMapel> = DummyData.penugasanGuruMapelAwal,
    val selectedGuruMapelKelasId: String = DummyData.kelasUtama.id,

    // Sistem TK State
    val daftarGuruTk: List<GuruTk> = DummyData.daftarGuruTk,
    val activeGuruTk: GuruTk = DummyData.daftarGuruTk.first(),
    val daftarKelasTk: List<KelasTk> = DummyData.daftarKelasTk,
    val selectedKelasTkId: String = DummyData.daftarKelasTk.first().id,
    val daftarAnakTk: List<AnakTk> = DummyData.daftarAnakTkAwal,
    val daftarDokumentasiTk: List<DokumentasiKegiatanTk> = DummyData.dokumentasiTkAwal,
    val daftarCatatanPerkembanganTk: List<CatatanPerkembanganTk> = DummyData.catatanPerkembanganTkAwal,
    val daftarPengumumanTk: List<PengumumanTk> = DummyData.pengumumanTkAwal,
    val selectedOrtuAnakTkId: String = DummyData.daftarAnakTkAwal.first().id,
    val pendingTkMessage: String? = null,

    // Impor & Pratinjau Dokumen PDF (Guru Tambah Materi)
    val importedPdfState: ImportedPdfState = ImportedPdfState(),

    // Bank Soal Sekolah
    val daftarBankSoal: List<BankSoalItem> = DummyData.bankSoalAwal,
    val filterBankSoal: FilterBankSoal = FilterBankSoal(),
) {
    fun getStatusMembaca(muridId: String, materiId: String): StatusMembaca {
        val sudah = daftarStatusBaca.any {
            it.muridId == muridId && it.materiId == materiId && it.sudahDibaca
        }
        return if (sudah) StatusMembaca.SUDAH_DIBACA else StatusMembaca.BELUM_DIBACA
    }

    fun getStatusPengerjaanSoal(muridId: String, materiId: String): StatusPengerjaanSoal {
        val selesai = daftarHasilKuis.any { it.muridId == muridId && it.materiId == materiId }
        if (selesai) return StatusPengerjaanSoal.SELESAI
        val sedang = daftarProgresKuis.any {
            it.muridId == muridId && it.materiId == materiId && it.jawabanSementara.isNotEmpty()
        }
        return if (sedang) StatusPengerjaanSoal.SEDANG_DIKERJAKAN else StatusPengerjaanSoal.BELUM_DIKERJAKAN
    }
}

class PelajariaViewModel(
    private val learningRepository: PelajariaLearningRepository = LocalPelajariaLearningRepository(),
    private val bankSoalRepository: BankSoalRepository = LocalBankSoalRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PelajariaUiState(
            daftarStatusBaca = learningRepository.getStatusBacaList(),
            daftarProgresKuis = learningRepository.getProgresKuisList(),
            daftarHasilKuis = learningRepository.getHasilKuisList(),
            daftarBankSoal = bankSoalRepository.getAll(),
        ),
    )
    val uiState: StateFlow<PelajariaUiState> = _uiState.asStateFlow()

    private var pdfLoadJob: Job? = null
    private var activePdfJobToken: Long = 0L

    // ==================== SISTEM SEKOLAH - EXISTING & READING/QUIZ STATUS FLOWS ====================

    fun loginMuridDenganNis(nis: String, password: String): Boolean {
        val cleanNis = nis.trim()
        val matched = _uiState.value.daftarMurid.find {
            it.nis == cleanNis && (password.isBlank() || it.password == password)
        }
        return if (matched != null) {
            _uiState.update { it.copy(activeMurid = matched) }
            true
        } else if (cleanNis.isBlank()) {
            true
        } else {
            false
        }
    }

    fun gabungSebagaiMurid(kodeKelas: String, namaPanggilan: String) {
        val trimmedName = namaPanggilan.trim().ifEmpty { _uiState.value.activeMurid.nama }
        _uiState.update { state ->
            val existing = state.daftarMurid.find {
                it.nama.equals(trimmedName, ignoreCase = true)
            }
            val updatedActive = existing ?: state.activeMurid.copy(
                nama = trimmedName,
                namaLengkap = "$trimmedName Santoso",
            )
            val updatedList = if (existing == null) {
                state.daftarMurid.map { murid ->
                    if (murid.id == state.activeMurid.id) updatedActive else murid
                }
            } else {
                state.daftarMurid
            }
            state.copy(
                activeMurid = updatedActive,
                daftarMurid = updatedList,
            )
        }
    }

    fun masukSebagaiOrtu(kodePantau: String) {
        val cleaned = kodePantau.trim().uppercase()
        _uiState.update { state ->
            val matched = state.daftarMurid.find {
                it.kodeOrtu.equals(cleaned, ignoreCase = true)
            } ?: state.activeMurid
            state.copy(selectedOrtuMurid = matched)
        }
    }

    fun tandaiMateriDibaca(materiId: String) {
        val muridId = _uiState.value.activeMurid.id
        val updatedStatusBaca = learningRepository.tandaiMateriDibaca(
            muridId = muridId,
            materiId = materiId,
        )
        _uiState.update { state ->
            state.copy(daftarStatusBaca = updatedStatusBaca)
        }
    }

    fun simpanProgresBacaPdf(
        materiId: String,
        halamanTerakhir: Int,
        modeBacaTerakhir: PdfReadMode,
    ) {
        val muridId = _uiState.value.activeMurid.id
        val updatedStatusBaca = learningRepository.simpanProgresBacaPdf(
            muridId = muridId,
            materiId = materiId,
            halamanTerakhir = halamanTerakhir,
            modeBacaTerakhir = modeBacaTerakhir,
        )
        _uiState.update { state ->
            state.copy(daftarStatusBaca = updatedStatusBaca)
        }
    }

    fun tandaiKuisSedangDikerjakan(materiId: String, jawabanSementara: Map<String, Int>) {
        val muridId = _uiState.value.activeMurid.id
        val updatedProgres = learningRepository.simpanProgresKuisSementara(
            muridId = muridId,
            materiId = materiId,
            jawabanSementara = jawabanSementara,
        )
        _uiState.update { state ->
            state.copy(daftarProgresKuis = updatedProgres)
        }
    }

    fun terbitkanMateri(
        mapel: String,
        judul: String,
        isiMateri: String = "",
        sertakanLatihanSoal: Boolean,
        daftarSoal: List<Soal>,
        kelasId: String = _uiState.value.kelas.id,
        temaSlide: TemaSlide = TemaSlide.MODERN,
        daftarSlide: List<SlideMateri> = emptyList(),
        pembuatId: String = "wali-kelas-4b",
        namaPembuat: String = _uiState.value.kelas.waliKelas,
    ) {
        val slidesTersusun = if (daftarSlide.isNotEmpty()) {
            daftarSlide.mapIndexed { idx, slide ->
                slide.copy(
                    id = slide.id.ifBlank { "slide-${System.currentTimeMillis()}-$idx" },
                    urutan = idx + 1,
                    adalahSampul = idx == 0,
                )
            }
        } else {
            val paragrafList = isiMateri
                .lines()
                .map { it.trim().removePrefix("•").removePrefix("-").trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { listOf("Materi pembelajaran kelas.") }
            listOf(
                SlideMateri(
                    id = "slide-${System.currentTimeMillis()}-0",
                    urutan = 1,
                    judulSlide = judul.trim().ifEmpty { "Topik Pelajaran Baru" },
                    isiSlide = paragrafList.first(),
                    adalahSampul = true,
                ),
            ) + paragrafList.drop(1).mapIndexed { idx, teks ->
                SlideMateri(
                    id = "slide-${System.currentTimeMillis()}-${idx + 1}",
                    urutan = idx + 2,
                    judulSlide = "Bagian ${idx + 1}",
                    isiSlide = teks,
                )
            }
        }

        val pengantarRingkas = slidesTersusun
            .firstOrNull { it.isiSlide.isNotBlank() }?.isiSlide
            ?: slidesTersusun.getOrNull(1)?.isiSlide
            ?: "Materi interaktif siap dipelajari."
        val ringkasanPoin = slidesTersusun
            .drop(1)
            .mapNotNull { it.isiSlide.takeIf { teks -> teks.isNotBlank() } }

        val targetKelas = _uiState.value.daftarKelasSekolah.find { it.id == kelasId } ?: _uiState.value.kelas
        val nowMillis = System.currentTimeMillis()

        val newMateri = MateriTugas(
            id = "materi-$nowMillis",
            kelasId = targetKelas.id,
            mapel = mapel.trim().ifEmpty { "IPA" },
            judul = judul.trim().ifEmpty { "Topik Pelajaran Baru" },
            pengantar = pengantarRingkas,
            ringkasanPoin = ringkasanPoin,
            catatanGuru = "Pelajari setiap slide dengan teliti${if (sertakanLatihanSoal) ", lalu kerjakan latihannya ya!" else "!"}",
            daftarSoal = if (sertakanLatihanSoal) daftarSoal else emptyList(),
            tanggalTerbit = "Baru saja",
            publishedAtMillis = nowMillis,
            pembuatId = pembuatId,
            namaPembuat = namaPembuat.ifBlank { targetKelas.waliKelas },
            temaSlide = temaSlide,
            daftarSlide = slidesTersusun,
        )

        _uiState.update { state ->
            state.copy(
                daftarMateri = listOf(newMateri) + state.daftarMateri,
                pendingTeacherMessage = "Materi \"${newMateri.judul}\" berhasil diterbitkan ke ${targetKelas.nama}!",
            )
        }
    }

    fun canManageMateri(materi: MateriTugas, isWaliKelas: Boolean): Boolean {
        val state = _uiState.value
        return if (isWaliKelas) {
            materi.kelasId == state.kelas.id
        } else {
            val isOwner = materi.pembuatId == state.akunGuruMapel.id
            val hasAssignment = state.daftarPenugasanGuruMapel.any { penugasan ->
                penugasan.guruId == state.akunGuruMapel.id &&
                    penugasan.kelasId == materi.kelasId &&
                    penugasan.status == StatusPenugasan.DISETUJUI &&
                    penugasan.mapelDiampu.any { it.equals(materi.mapel, ignoreCase = true) }
            }
            isOwner && hasAssignment
        }
    }

    fun hapusMateri(materiId: String, isWaliKelas: Boolean): Boolean {
        val state = _uiState.value
        val target = state.daftarMateri.find { it.id == materiId } ?: return false
        if (!canManageMateri(target, isWaliKelas)) {
            _uiState.update {
                it.copy(
                    pendingTeacherMessage = "Anda tidak memiliki kewenangan untuk menghapus materi milik guru lain.",
                )
            }
            return false
        }

        learningRepository.hapusDataBelajarMateri(materiId)
        _uiState.update { current ->
            current.copy(
                daftarMateri = current.daftarMateri.filterNot { it.id == materiId },
                daftarStatusBaca = learningRepository.getStatusBacaList(),
                daftarProgresKuis = learningRepository.getProgresKuisList(),
                daftarHasilKuis = learningRepository.getHasilKuisList(),
                pendingTeacherMessage = "Materi \"${target.judul}\" berhasil dihapus.",
            )
        }
        return true
    }

    // ==================== WALI KELAS - KELOLA MURID & GURU MAPEL CRUD ====================

    fun tambahMurid(
        namaLengkap: String,
        namaPanggilan: String,
        nis: String,
        password: String,
        kodeOrtu: String,
    ): Boolean {
        val cleanFullName = namaLengkap.trim()
        val cleanNis = nis.trim()
        if (cleanFullName.isBlank() || cleanNis.isBlank()) return false

        val stateNow = _uiState.value
        if (stateNow.daftarMurid.any { it.nis.equals(cleanNis, ignoreCase = true) }) {
            _uiState.update {
                it.copy(pendingTeacherMessage = "NIS $cleanNis sudah terdaftar di kelas ini.")
            }
            return false
        }

        val cleanShortName = namaPanggilan.trim().ifBlank {
            cleanFullName.split(" ").firstOrNull().orEmpty().ifBlank { cleanFullName }
        }
        val cleanKodeOrtu = kodeOrtu.trim().uppercase().ifBlank {
            "ORTU-${(1000..9999).random()}"
        }
        val cleanPassword = password.trim().ifBlank { "${cleanShortName.lowercase()}123" }

        val muridBaru = Murid(
            id = "murid-${System.currentTimeMillis()}",
            kelasId = stateNow.kelas.id,
            nama = cleanShortName,
            namaLengkap = cleanFullName,
            kodeOrtu = cleanKodeOrtu,
            avatarColorIndex = stateNow.daftarMurid.size % 5,
            nis = cleanNis,
            password = cleanPassword,
        )

        _uiState.update { state ->
            val updatedMuridList = state.daftarMurid + muridBaru
            val updatedJumlah = updatedMuridList.count { it.kelasId == state.kelas.id }
            val updatedKelas = state.kelas.copy(jumlahMurid = updatedJumlah)
            val updatedKelasSekolah = state.daftarKelasSekolah.map { k ->
                if (k.id == updatedKelas.id) updatedKelas else k
            }
            state.copy(
                daftarMurid = updatedMuridList,
                kelas = updatedKelas,
                daftarKelasSekolah = updatedKelasSekolah,
                pendingTeacherMessage = "Murid \"${muridBaru.namaLengkap}\" berhasil ditambahkan.",
            )
        }
        return true
    }

    fun editMurid(
        muridId: String,
        namaLengkap: String,
        namaPanggilan: String,
        nis: String,
        password: String,
        kodeOrtu: String,
    ): Boolean {
        val cleanFullName = namaLengkap.trim()
        val cleanNis = nis.trim()
        if (cleanFullName.isBlank() || cleanNis.isBlank()) return false

        val stateNow = _uiState.value
        val existing = stateNow.daftarMurid.find { it.id == muridId } ?: return false
        if (stateNow.daftarMurid.any { it.id != muridId && it.nis.equals(cleanNis, ignoreCase = true) }) {
            _uiState.update {
                it.copy(pendingTeacherMessage = "NIS $cleanNis sudah digunakan oleh murid lain.")
            }
            return false
        }

        val cleanShortName = namaPanggilan.trim().ifBlank {
            cleanFullName.split(" ").firstOrNull().orEmpty().ifBlank { cleanFullName }
        }
        val cleanKodeOrtu = kodeOrtu.trim().uppercase().ifBlank { existing.kodeOrtu }
        val cleanPassword = password.trim().ifBlank { existing.password }

        val updatedMurid = existing.copy(
            nama = cleanShortName,
            namaLengkap = cleanFullName,
            nis = cleanNis,
            password = cleanPassword,
            kodeOrtu = cleanKodeOrtu,
        )

        _uiState.update { state ->
            val updatedList = state.daftarMurid.map { if (it.id == muridId) updatedMurid else it }
            state.copy(
                daftarMurid = updatedList,
                activeMurid = if (state.activeMurid.id == muridId) updatedMurid else state.activeMurid,
                selectedOrtuMurid = if (state.selectedOrtuMurid.id == muridId) updatedMurid else state.selectedOrtuMurid,
                pendingTeacherMessage = "Data murid \"${updatedMurid.namaLengkap}\" berhasil diperbarui.",
            )
        }
        return true
    }

    fun hapusMurid(muridId: String) {
        val target = _uiState.value.daftarMurid.find { it.id == muridId } ?: return
        learningRepository.hapusDataBelajarMurid(muridId)

        _uiState.update { state ->
            val updatedList = state.daftarMurid.filterNot { it.id == muridId }
            val updatedJumlah = updatedList.count { it.kelasId == state.kelas.id }
            val updatedKelas = state.kelas.copy(jumlahMurid = updatedJumlah)
            val updatedKelasSekolah = state.daftarKelasSekolah.map { k ->
                if (k.id == updatedKelas.id) updatedKelas else k
            }
            val fallbackMurid = updatedList.firstOrNull() ?: Murid(
                id = "murid-empty",
                kelasId = state.kelas.id,
                nama = "Murid",
                namaLengkap = "Belum Ada Murid",
            )
            state.copy(
                daftarMurid = updatedList,
                kelas = updatedKelas,
                daftarKelasSekolah = updatedKelasSekolah,
                daftarStatusBaca = learningRepository.getStatusBacaList(),
                daftarProgresKuis = learningRepository.getProgresKuisList(),
                daftarHasilKuis = learningRepository.getHasilKuisList(),
                activeMurid = if (state.activeMurid.id == muridId) fallbackMurid else state.activeMurid,
                selectedOrtuMurid = if (state.selectedOrtuMurid.id == muridId) fallbackMurid else state.selectedOrtuMurid,
                pendingTeacherMessage = "Murid \"${target.namaLengkap}\" berhasil dihapus.",
            )
        }
    }

    fun tambahGuruMapelKeKelas(
        nama: String,
        email: String,
        nip: String,
        mapelTerpilih: List<String>,
    ): Boolean {
        val cleanNama = nama.trim()
        val cleanMapel = mapelTerpilih.distinct()
        if (cleanNama.isBlank() || cleanMapel.isEmpty()) return false

        val cleanEmail = email.trim().ifBlank {
            "${cleanNama.lowercase().replace(" ", ".").replace(",", "")}@pelajaria.sch.id"
        }
        val cleanNip = nip.trim().ifBlank { "199001012020031001" }
        val now = System.currentTimeMillis()
        val guruBaru = AkunGuruMapel(
            id = "guru-mapel-$now",
            nama = cleanNama,
            email = cleanEmail,
            nip = cleanNip,
        )

        _uiState.update { state ->
            val penugasanBaru = PenugasanGuruMapel(
                id = "tugas-gm-$now",
                guruId = guruBaru.id,
                kelasId = state.kelas.id,
                mapelDiampu = cleanMapel,
                status = StatusPenugasan.DISETUJUI,
                tanggalPengajuan = "Ditugaskan Wali Kelas",
            )
            state.copy(
                daftarGuruMapel = state.daftarGuruMapel + guruBaru,
                daftarPenugasanGuruMapel = listOf(penugasanBaru) + state.daftarPenugasanGuruMapel,
                pendingTeacherMessage = "Guru Mapel \"${guruBaru.nama}\" berhasil ditambahkan.",
            )
        }
        return true
    }

    fun editGuruMapelDiKelas(
        penugasanId: String,
        nama: String,
        email: String,
        nip: String,
        mapelTerpilih: List<String>,
    ): Boolean {
        val cleanNama = nama.trim()
        val cleanMapel = mapelTerpilih.distinct()
        if (cleanNama.isBlank() || cleanMapel.isEmpty()) return false

        val stateNow = _uiState.value
        val penugasan = stateNow.daftarPenugasanGuruMapel.find { it.id == penugasanId } ?: return false
        val guruLama = stateNow.daftarGuruMapel.find { it.id == penugasan.guruId }
            ?: if (stateNow.akunGuruMapel.id == penugasan.guruId) stateNow.akunGuruMapel else null
            ?: return false

        val guruDiperbarui = guruLama.copy(
            nama = cleanNama,
            email = email.trim().ifBlank { guruLama.email },
            nip = nip.trim().ifBlank { guruLama.nip },
        )

        _uiState.update { state ->
            val updatedGuruList = state.daftarGuruMapel.map {
                if (it.id == guruDiperbarui.id) guruDiperbarui else it
            }
            val updatedPenugasan = state.daftarPenugasanGuruMapel.map {
                if (it.id == penugasanId) it.copy(mapelDiampu = cleanMapel) else it
            }
            val updatedMateri = state.daftarMateri.map { materi ->
                if (materi.pembuatId == guruDiperbarui.id) {
                    materi.copy(namaPembuat = guruDiperbarui.nama)
                } else {
                    materi
                }
            }
            state.copy(
                daftarGuruMapel = updatedGuruList,
                akunGuruMapel = if (state.akunGuruMapel.id == guruDiperbarui.id) guruDiperbarui else state.akunGuruMapel,
                daftarPenugasanGuruMapel = updatedPenugasan,
                daftarMateri = updatedMateri,
                pendingTeacherMessage = "Data guru mapel \"${guruDiperbarui.nama}\" berhasil diperbarui.",
            )
        }
        return true
    }

    fun setujuiPenugasanGuruMapelDiKelas(penugasanId: String) {
        _uiState.update { state ->
            val updated = state.daftarPenugasanGuruMapel.map {
                if (it.id == penugasanId) {
                    it.copy(
                        status = StatusPenugasan.DISETUJUI,
                        tanggalPengajuan = "Disetujui Wali Kelas",
                    )
                } else {
                    it
                }
            }
            state.copy(
                daftarPenugasanGuruMapel = updated,
                pendingTeacherMessage = "Penugasan guru mata pelajaran disetujui.",
            )
        }
    }

    fun hapusGuruMapelDariKelas(penugasanId: String) {
        val stateNow = _uiState.value
        val targetPenugasan = stateNow.daftarPenugasanGuruMapel.find { it.id == penugasanId } ?: return
        val guruNama = stateNow.daftarGuruMapel.find { it.id == targetPenugasan.guruId }?.nama
            ?: "Guru Mapel"

        _uiState.update { state ->
            val remainingPenugasan = state.daftarPenugasanGuruMapel.filterNot { it.id == penugasanId }
            val stillAssignedElsewhere = remainingPenugasan.any { it.guruId == targetPenugasan.guruId }
            val updatedGuruList = if (!stillAssignedElsewhere && targetPenugasan.guruId != state.akunGuruMapel.id) {
                state.daftarGuruMapel.filterNot { it.id == targetPenugasan.guruId }
            } else {
                state.daftarGuruMapel
            }
            state.copy(
                daftarPenugasanGuruMapel = remainingPenugasan,
                daftarGuruMapel = updatedGuruList,
                pendingTeacherMessage = "Penugasan \"$guruNama\" dihapus dari ${state.kelas.nama}.",
            )
        }
    }

    fun clearPendingTeacherMessage() {
        _uiState.update { it.copy(pendingTeacherMessage = null) }
    }

    fun simpanHasilKuis(
        materiId: String,
        jawabanMurid: Map<String, Int>,
        daftarSoal: List<Soal>,
    ): Int {
        val hasil = simpanHasilKuisLengkap(
            materiId = materiId,
            jawabanPilihan = jawabanMurid,
            jawabanKompleks = emptyMap(),
            jawabanTeks = emptyMap(),
            daftarSoal = daftarSoal,
        )
        return hasil.skor
    }

    fun simpanHasilKuisLengkap(
        materiId: String,
        jawabanPilihan: Map<String, Int>,
        jawabanKompleks: Map<String, Set<Int>>,
        jawabanTeks: Map<String, String>,
        daftarSoal: List<Soal>,
    ): HasilKuis {
        val muridId = _uiState.value.activeMurid.id
        val materi = getMateriById(materiId)
        val kondisi = materi?.kondisiTampilKunci ?: KondisiTampilKunci.SETELAH_SELESAI
        val evalResult = GradingEngine.evaluateSubmission(
            daftarSoal = daftarSoal,
            jawabanPilihan = jawabanPilihan,
            jawabanKompleks = jawabanKompleks,
            jawabanTeks = jawabanTeks,
            kondisiTampilKunci = kondisi,
        )
        val nilaiPerSoal = evalResult.questionEvaluations.mapValues { it.value.earnedScore }
        val (updatedHasil, updatedProgres) = learningRepository.simpanHasilKuisLengkap(
            muridId = muridId,
            materiId = materiId,
            skor = evalResult.finalScore,
            jawabanMurid = jawabanPilihan,
            jawabanKompleksMurid = jawabanKompleks,
            jawabanTeksMurid = jawabanTeks,
            nilaiPerSoal = nilaiPerSoal,
            statusPenilaian = evalResult.statusPenilaian,
            catatanKoreksiGuru = "",
        )
        _uiState.update { state ->
            state.copy(
                daftarHasilKuis = updatedHasil,
                daftarProgresKuis = updatedProgres,
            )
        }
        return updatedHasil.first { it.muridId == muridId && it.materiId == materiId }
    }

    fun beriNilaiEsaiManual(
        materiId: String,
        hasilKuisId: String,
        essayScores: Map<String, Int>,
        catatanGuru: String,
    ) {
        val materi = getMateriById(materiId) ?: return
        val currentHasil = _uiState.value.daftarHasilKuis.find { it.id == hasilKuisId } ?: return
        val updatedHasil = GradingEngine.applyTeacherEssayGrading(
            materi = materi,
            currentHasil = currentHasil,
            essayScores = essayScores,
            catatanGuru = catatanGuru,
        )
        val updatedList = learningRepository.nilaiEsaiManual(
            hasilKuisId = hasilKuisId,
            skorBaru = updatedHasil.skor,
            nilaiPerSoalBaru = updatedHasil.nilaiPerSoal,
            catatanKoreksiGuru = updatedHasil.catatanKoreksiGuru,
        )
        _uiState.update { state ->
            state.copy(
                daftarHasilKuis = updatedList,
                pendingTeacherMessage = "Penilaian esai berhasil disimpan! Nilai akhir: ${updatedHasil.skor}.",
            )
        }
    }

    fun terbitkanTugas(
        tugas: MateriTugas,
        onSuccess: () -> Unit = {},
    ) {
        _uiState.update { state ->
            val existing = state.daftarMateri.find { it.id == tugas.id }
            val updatedMateriList = if (existing != null) {
                state.daftarMateri.map { if (it.id == tugas.id) tugas else it }
            } else {
                listOf(tugas) + state.daftarMateri
            }
            state.copy(
                daftarMateri = updatedMateriList,
                pendingTeacherMessage = "Tugas \"${tugas.judul}\" berhasil diterbitkan dengan ${tugas.daftarSoal.size} butir soal.",
            )
        }
        onSuccess()
    }

    fun getMateriById(materiId: String): MateriTugas? {
        return _uiState.value.daftarMateri.find { it.id == materiId }
    }

    fun getHasilMuridUntukMateri(muridId: String, materiId: String): HasilKuis? {
        return _uiState.value.daftarHasilKuis.find {
            it.muridId == muridId && it.materiId == materiId
        }
    }

    // ==================== GURU MATA PELAJARAN FLOWS ====================

    fun loginGuruMapel(nama: String, email: String) {
        val cleanNama = nama.trim().ifEmpty { DummyData.akunGuruMapelDefault.nama }
        val cleanEmail = email.trim().ifEmpty { DummyData.akunGuruMapelDefault.email }
        _uiState.update { state ->
            val updatedAkun = state.akunGuruMapel.copy(
                nama = cleanNama,
                email = cleanEmail,
            )
            val updatedDaftarGuru = state.daftarGuruMapel.map { guru ->
                if (guru.id == updatedAkun.id) updatedAkun else guru
            }
            state.copy(
                akunGuruMapel = updatedAkun,
                daftarGuruMapel = updatedDaftarGuru,
            )
        }
    }

    fun cariKelasSekolahByKode(kodeKelas: String): Kelas? {
        val normalized = kodeKelas.trim().uppercase()
        if (normalized == "PLJ4B829" || normalized == "PLJ829") {
            return _uiState.value.daftarKelasSekolah.find { it.id == "kelas-4b" }
        }
        return _uiState.value.daftarKelasSekolah.find {
            it.kodeKelas.equals(normalized, ignoreCase = true)
        }
    }

    fun kirimPermintaanGabungGuruMapel(kelasId: String, mapelTerpilih: List<String>) {
        if (mapelTerpilih.isEmpty()) return
        _uiState.update { state ->
            val existing = state.daftarPenugasanGuruMapel.find {
                it.guruId == state.akunGuruMapel.id && it.kelasId == kelasId
            }
            val updatedList = if (existing != null) {
                val mergedMapel = (existing.mapelDiampu + mapelTerpilih).distinct()
                state.daftarPenugasanGuruMapel.map {
                    if (it.id == existing.id) {
                        it.copy(
                            mapelDiampu = mergedMapel,
                            status = StatusPenugasan.MENUNGGU_PERSETUJUAN,
                            tanggalPengajuan = "Baru diajukan",
                        )
                    } else {
                        it
                    }
                }
            } else {
                val baru = PenugasanGuruMapel(
                    id = "tugas-gm-${System.currentTimeMillis()}",
                    guruId = state.akunGuruMapel.id,
                    kelasId = kelasId,
                    mapelDiampu = mapelTerpilih,
                    status = StatusPenugasan.MENUNGGU_PERSETUJUAN,
                    tanggalPengajuan = "Baru diajukan",
                )
                listOf(baru) + state.daftarPenugasanGuruMapel
            }
            state.copy(
                daftarPenugasanGuruMapel = updatedList,
                pendingTeacherMessage = "Permintaan bergabung dikirim. Status: Menunggu Persetujuan.",
            )
        }
    }

    fun simulasikanPersetujuanSekolah(penugasanId: String) {
        _uiState.update { state ->
            val updated = state.daftarPenugasanGuruMapel.map {
                if (it.id == penugasanId) {
                    it.copy(
                        status = StatusPenugasan.DISETUJUI,
                        tanggalPengajuan = "Disetujui pihak sekolah (Simulasi)",
                    )
                } else {
                    it
                }
            }
            val approvedTarget = updated.find { it.id == penugasanId }
            state.copy(
                daftarPenugasanGuruMapel = updated,
                selectedGuruMapelKelasId = approvedTarget?.kelasId ?: state.selectedGuruMapelKelasId,
                pendingTeacherMessage = "Penugasan kelas disetujui! Anda kini dapat mengelola mapel yang diampu.",
            )
        }
    }

    fun pilihKelasGuruMapel(kelasId: String) {
        _uiState.update { it.copy(selectedGuruMapelKelasId = kelasId) }
    }

    // ==================== SISTEM TK FLOWS ====================

    fun loginGuruTk(guruId: String) {
        _uiState.update { state ->
            val guru = state.daftarGuruTk.find { it.id == guruId } ?: state.daftarGuruTk.first()
            val defaultKelas = when (guru.role) {
                RoleTk.GURU_KELAS -> state.daftarKelasTk.find { it.guruKelasId == guru.id }
                RoleTk.GURU_PENDAMPING -> state.daftarKelasTk.find { it.guruPendampingId == guru.id }
            } ?: state.daftarKelasTk.first()
            state.copy(
                activeGuruTk = guru,
                selectedKelasTkId = defaultKelas.id,
            )
        }
    }

    fun pilihKelasTk(kelasTkId: String) {
        _uiState.update { state ->
            val guru = state.activeGuruTk
            val kelas = state.daftarKelasTk.find { it.id == kelasTkId }
            val allowed = when (guru.role) {
                RoleTk.GURU_KELAS -> kelas?.guruKelasId == guru.id
                RoleTk.GURU_PENDAMPING -> kelas?.guruPendampingId == guru.id
            }
            if (allowed) state.copy(selectedKelasTkId = kelasTkId) else state
        }
    }

    fun getKelasTkUntukGuruAktif(): List<KelasTk> {
        val state = _uiState.value
        val guru = state.activeGuruTk
        return when (guru.role) {
            RoleTk.GURU_KELAS -> state.daftarKelasTk.filter { it.guruKelasId == guru.id }
            RoleTk.GURU_PENDAMPING -> state.daftarKelasTk.filter { it.guruPendampingId == guru.id }
        }
    }

    fun ubahKehadiranAnakTk(anakId: String, kehadiran: KehadiranTk) {
        _uiState.update { state ->
            val updated = state.daftarAnakTk.map {
                if (it.id == anakId) it.copy(kehadiranHariIni = kehadiran) else it
            }
            state.copy(
                daftarAnakTk = updated,
                pendingTkMessage = "Kehadiran anak diperbarui menjadi ${kehadiran.label}.",
            )
        }
    }

    fun tambahDokumentasiTk(
        kelasTkId: String,
        judul: String,
        deskripsi: String,
        kategori: KategoriPerkembanganTk,
        dibagikanKeOrtu: Boolean,
        sertakanFotoSimulasi: Boolean,
    ) {
        val guruNama = _uiState.value.activeGuruTk.nama
        val baru = DokumentasiKegiatanTk(
            id = "dok-tk-${System.currentTimeMillis()}",
            kelasTkId = kelasTkId,
            judul = judul.trim().ifEmpty { "Kegiatan Bermain Bersama" },
            deskripsi = deskripsi.trim().ifEmpty { "Anak-anak mengikuti aktivitas pembelajaran dengan gembira." },
            kategori = kategori,
            tanggalWaktu = "Baru saja",
            namaPencatat = guruNama,
            dibagikanKeOrtu = dibagikanKeOrtu,
            hasPhoto = sertakanFotoSimulasi,
        )
        _uiState.update { state ->
            state.copy(
                daftarDokumentasiTk = listOf(baru) + state.daftarDokumentasiTk,
                pendingTkMessage = "Dokumentasi kegiatan \"${baru.judul}\" berhasil disimpan!",
            )
        }
    }

    fun tambahCatatanPerkembanganTk(
        anakId: String,
        kelasTkId: String,
        kategori: KategoriPerkembanganTk,
        catatan: String,
    ) {
        if (catatan.isBlank()) return
        val guruNama = _uiState.value.activeGuruTk.nama
        val baru = CatatanPerkembanganTk(
            id = "cp-tk-${System.currentTimeMillis()}",
            anakId = anakId,
            kelasTkId = kelasTkId,
            kategori = kategori,
            catatan = catatan.trim(),
            tanggal = "Baru saja",
            namaPencatat = guruNama,
        )
        _uiState.update { state ->
            state.copy(
                daftarCatatanPerkembanganTk = listOf(baru) + state.daftarCatatanPerkembanganTk,
                pendingTkMessage = "Catatan perkembangan anak berhasil disimpan!",
            )
        }
    }

    fun tambahPengumumanTk(kelasTkId: String, judul: String, isi: String) {
        if (judul.isBlank() || isi.isBlank()) return
        val stateNow = _uiState.value
        val kelas = stateNow.daftarKelasTk.find { it.id == kelasTkId }
        val baru = PengumumanTk(
            id = "info-tk-${System.currentTimeMillis()}",
            kelasTkId = kelasTkId,
            judul = judul.trim(),
            isi = isi.trim(),
            pengirim = "${stateNow.activeGuruTk.nama} (${kelas?.nama ?: "TK"})",
            tanggal = "Baru saja",
        )
        _uiState.update { state ->
            state.copy(
                daftarPengumumanTk = listOf(baru) + state.daftarPengumumanTk,
                pendingTkMessage = "Pesan untuk orang tua berhasil dibagikan!",
            )
        }
    }

    fun masukSebagaiOrtuTk(kodeOrtu: String) {
        val cleaned = kodeOrtu.trim().uppercase()
        _uiState.update { state ->
            val matched = state.daftarAnakTk.find {
                it.kodeOrtu.equals(cleaned, ignoreCase = true)
            } ?: state.daftarAnakTk.first()
            state.copy(selectedOrtuAnakTkId = matched.id)
        }
    }

    fun clearPendingTkMessage() {
        _uiState.update { it.copy(pendingTkMessage = null) }
    }

    // ==================== UNGGAH, VALIDASI & DISTRIBUSI PDF (TANPA AI) ====================

    fun pilihDokumenPdf(uriString: String, repository: PdfDocumentRepository) {
        val jobToken = ++activePdfJobToken
        pdfLoadJob?.cancel()

        _uiState.update { state ->
            state.copy(
                importedPdfState = ImportedPdfState(
                    document = null,
                    currentPageIndex = 0,
                    isLoading = true,
                    isUploading = false,
                    errorMessage = null,
                ),
            )
        }

        val newJob = viewModelScope.launch(start = CoroutineStart.LAZY) {
            try {
                when (val result = repository.validatePdf(uriString)) {
                    is PdfValidationResult.Valid -> {
                        if (activePdfJobToken != jobToken) return@launch
                        _uiState.update { state ->
                            state.copy(
                                importedPdfState = ImportedPdfState(
                                    document = result.document,
                                    currentPageIndex = 0,
                                    isLoading = false,
                                    isUploading = false,
                                    errorMessage = null,
                                ),
                            )
                        }
                    }

                    is PdfValidationResult.Invalid -> {
                        if (activePdfJobToken != jobToken) return@launch
                        _uiState.update { state ->
                            state.copy(
                                importedPdfState = ImportedPdfState(
                                    document = null,
                                    currentPageIndex = 0,
                                    isLoading = false,
                                    isUploading = false,
                                    errorMessage = result.message,
                                ),
                            )
                        }
                    }
                }
            } finally {
                if (activePdfJobToken == jobToken && pdfLoadJob === coroutineContext[Job]) {
                    pdfLoadJob = null
                }
            }
        }
        pdfLoadJob = newJob
        newJob.start()
    }

    fun pindahHalamanPdf(pageIndex: Int) {
        _uiState.update { state ->
            val doc = state.importedPdfState.document ?: return@update state
            val clampedIndex = pageIndex.coerceIn(0, (doc.pageCount - 1).coerceAtLeast(0))
            state.copy(
                importedPdfState = state.importedPdfState.copy(
                    currentPageIndex = clampedIndex,
                    errorMessage = null,
                ),
            )
        }
    }

    fun hapusDokumenPdf() {
        ++activePdfJobToken
        val jobToCancel = pdfLoadJob
        pdfLoadJob = null
        jobToCancel?.cancel()
        _uiState.update { state ->
            state.copy(importedPdfState = ImportedPdfState())
        }
    }

    fun clearPdfError() {
        _uiState.update { state ->
            state.copy(
                importedPdfState = state.importedPdfState.copy(errorMessage = null),
            )
        }
    }

    fun simpanMateriPdf(
        repository: PdfDocumentRepository,
        kelasId: String,
        mapel: String,
        judul: String,
        deskripsi: String,
        statusPublikasi: StatusPublikasiMateri,
        pembuatId: String,
        namaPembuat: String,
        onSuccess: (MateriTugas) -> Unit = {},
    ) {
        val currentPdfState = _uiState.value.importedPdfState
        val selectedDoc = currentPdfState.document ?: run {
            _uiState.update { state ->
                state.copy(
                    importedPdfState = state.importedPdfState.copy(
                        errorMessage = "Pilih file PDF terlebih dahulu sebelum menyimpan.",
                    ),
                )
            }
            return
        }
        if (currentPdfState.isUploading || currentPdfState.isLoading) return

        val jobToken = ++activePdfJobToken
        _uiState.update { state ->
            state.copy(
                importedPdfState = state.importedPdfState.copy(
                    isUploading = true,
                    errorMessage = null,
                ),
            )
        }

        val nowMillis = System.currentTimeMillis()
        val materiId = "materi-pdf-$nowMillis"

        val newJob = viewModelScope.launch(start = CoroutineStart.LAZY) {
            try {
                when (val uploadResult = repository.savePdfLocally(selectedDoc.uriString, materiId)) {
                    is PdfUploadResult.Success -> {
                        if (activePdfJobToken != jobToken) return@launch
                        val storedDoc = uploadResult.document
                        val targetKelas = _uiState.value.daftarKelasSekolah.find { it.id == kelasId }
                            ?: _uiState.value.kelas
                        val resolvedJudul = judul.trim().ifBlank {
                            storedDoc.fileName.substringBeforeLast('.').ifBlank { "Materi PDF" }
                        }
                        val resolvedDeskripsi = deskripsi.trim().ifBlank {
                            "Dokumen PDF (${storedDoc.pageCount} halaman) — baca dalam Mode Dokumen atau Mode Slide."
                        }
                        val newMateri = MateriTugas(
                            id = materiId,
                            kelasId = targetKelas.id,
                            mapel = mapel.trim().ifBlank { "IPA" },
                            judul = resolvedJudul,
                            deskripsi = resolvedDeskripsi,
                            pengantar = resolvedDeskripsi,
                            catatanGuru = "Baca dokumen PDF secara lengkap dalam Mode Dokumen atau Mode Slide.",
                            daftarSoal = emptyList(),
                            tanggalTerbit = "Baru saja",
                            publishedAtMillis = nowMillis,
                            pembuatId = pembuatId,
                            namaPembuat = namaPembuat.ifBlank { targetKelas.waliKelas },
                            pdfAttachment = storedDoc,
                            statusPublikasi = statusPublikasi,
                        )
                        _uiState.update { state ->
                            val statusText = if (statusPublikasi == StatusPublikasiMateri.DITERBITKAN) {
                                "Materi PDF \"${newMateri.judul}\" berhasil dibagikan ke ${targetKelas.nama}!"
                            } else {
                                "Materi PDF \"${newMateri.judul}\" disimpan sebagai Draf."
                            }
                            state.copy(
                                daftarMateri = listOf(newMateri) + state.daftarMateri,
                                importedPdfState = ImportedPdfState(),
                                pendingTeacherMessage = statusText,
                            )
                        }
                        onSuccess(newMateri)
                    }

                    is PdfUploadResult.Error -> {
                        if (activePdfJobToken != jobToken) return@launch
                        _uiState.update { state ->
                            state.copy(
                                importedPdfState = state.importedPdfState.copy(
                                    isUploading = false,
                                    errorMessage = uploadResult.message,
                                ),
                            )
                        }
                    }
                }
            } finally {
                if (activePdfJobToken == jobToken && pdfLoadJob === coroutineContext[Job]) {
                    pdfLoadJob = null
                }
            }
        }
        pdfLoadJob = newJob
        newJob.start()
    }

    fun ubahStatusPublikasiMateri(materiId: String, statusBaru: StatusPublikasiMateri) {
        _uiState.update { state ->
            val target = state.daftarMateri.find { it.id == materiId } ?: return@update state
            val updatedList = state.daftarMateri.map {
                if (it.id == materiId) it.copy(statusPublikasi = statusBaru) else it
            }
            val msg = if (statusBaru == StatusPublikasiMateri.DITERBITKAN) {
                "\"${target.judul}\" sekarang diterbitkan ke murid."
            } else {
                "\"${target.judul}\" dipindahkan ke Draf."
            }
            state.copy(
                daftarMateri = updatedList,
                pendingTeacherMessage = msg,
            )
        }
    }

    // ==================== BANK SOAL SEKOLAH ====================

    fun ubahFilterBankSoal(filter: FilterBankSoal) {
        _uiState.update { state ->
            state.copy(
                filterBankSoal = filter,
                daftarBankSoal = bankSoalRepository.filter(filter),
            )
        }
    }

    fun tambahSoalBankSoal(item: BankSoalItem, isWaliKelas: Boolean) {
        val user = if (isWaliKelas) {
            PenggunaBankSoal("wali-kelas-4b", _uiState.value.kelas.waliKelas, PeranPenggunaSekolah.WALI_KELAS)
        } else {
            PenggunaBankSoal(_uiState.value.akunGuruMapel.id, _uiState.value.akunGuruMapel.nama, PeranPenggunaSekolah.GURU_MAPEL)
        }
        bankSoalRepository.add(item, user).fold(
            onSuccess = {
                _uiState.update { state ->
                    state.copy(
                        daftarBankSoal = bankSoalRepository.filter(state.filterBankSoal),
                        pendingTeacherMessage = "Soal berhasil ditambahkan ke Bank Soal Sekolah.",
                    )
                }
            },
            onFailure = { err ->
                _uiState.update { state ->
                    state.copy(pendingTeacherMessage = err.message ?: "Gagal menambah soal.")
                }
            },
        )
    }

    fun editSoalBankSoal(item: BankSoalItem, isWaliKelas: Boolean) {
        val user = if (isWaliKelas) {
            PenggunaBankSoal("wali-kelas-4b", _uiState.value.kelas.waliKelas, PeranPenggunaSekolah.WALI_KELAS)
        } else {
            PenggunaBankSoal(_uiState.value.akunGuruMapel.id, _uiState.value.akunGuruMapel.nama, PeranPenggunaSekolah.GURU_MAPEL)
        }
        bankSoalRepository.update(item, user).fold(
            onSuccess = {
                _uiState.update { state ->
                    state.copy(
                        daftarBankSoal = bankSoalRepository.filter(state.filterBankSoal),
                        pendingTeacherMessage = "Soal berhasil diperbarui.",
                    )
                }
            },
            onFailure = { err ->
                _uiState.update { state ->
                    state.copy(pendingTeacherMessage = err.message ?: "Gagal memperbarui soal.")
                }
            },
        )
    }

    fun hapusSoalBankSoal(itemId: String, isWaliKelas: Boolean) {
        val user = if (isWaliKelas) {
            PenggunaBankSoal("wali-kelas-4b", _uiState.value.kelas.waliKelas, PeranPenggunaSekolah.WALI_KELAS)
        } else {
            PenggunaBankSoal(_uiState.value.akunGuruMapel.id, _uiState.value.akunGuruMapel.nama, PeranPenggunaSekolah.GURU_MAPEL)
        }
        bankSoalRepository.delete(itemId, user).fold(
            onSuccess = {
                _uiState.update { state ->
                    state.copy(
                        daftarBankSoal = bankSoalRepository.filter(state.filterBankSoal),
                        pendingTeacherMessage = "Soal berhasil dihapus dari Bank Soal.",
                    )
                }
            },
            onFailure = { err ->
                _uiState.update { state ->
                    state.copy(pendingTeacherMessage = err.message ?: "Gagal menghapus soal.")
                }
            },
        )
    }
}
