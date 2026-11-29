package com.example

import com.example.data.DummyData
import com.example.data.PdfDocumentRepository
import com.example.data.PdfPageRenderResult
import com.example.data.PdfValidationHelper
import com.example.model.JenisPembelajaran
import com.example.model.KategoriPerkembanganTk
import com.example.model.PdfDocumentInfo
import com.example.model.PdfReadMode
import com.example.model.PdfUploadResult
import com.example.model.PdfValidationResult
import com.example.model.SlideMateri
import com.example.model.Soal
import com.example.model.StatusMembaca
import com.example.model.StatusPengerjaanSoal
import com.example.model.StatusPenugasan
import com.example.model.StatusPublikasiMateri
import com.example.model.TemaSlide
import com.example.model.TipeSoal
import com.example.ui.PelajariaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PelajariaViewModelTest {

    @Test
    fun `terbitkanMateri adds new materi with soal to top of list`() {
        val viewModel = PelajariaViewModel()
        val initialCount = viewModel.uiState.value.daftarMateri.size
        val sampleSoal = listOf(
            Soal(
                id = "s-test-1",
                pertanyaan = "Apa fungsi akar pada tumbuhan?",
                pilihan = listOf("Memasak makanan", "Menyerap air", "Menghasilkan biji", "Menangkap cahaya"),
                kunciJawabanIndex = 1,
                pembahasan = "Akar berfungsi menyerap air dan zat hara dari dalam tanah.",
            ),
        )

        viewModel.terbitkanMateri(
            mapel = "IPA",
            judul = "Bagian Tumbuhan dan Fungsinya",
            isiMateri = "Paragraf pembuka materi.\nParagraf kedua materi.\nParagraf ketiga materi.",
            sertakanLatihanSoal = true,
            daftarSoal = sampleSoal,
        )

        val state = viewModel.uiState.value
        assertEquals(initialCount + 1, state.daftarMateri.size)
        assertEquals("Bagian Tumbuhan dan Fungsinya", state.daftarMateri.first().judul)
        assertEquals("Paragraf pembuka materi.", state.daftarMateri.first().pengantar)
        assertEquals(2, state.daftarMateri.first().ringkasanPoin.size)
        assertEquals(1, state.daftarMateri.first().daftarSoal.size)
        assertFalse(state.pendingTeacherMessage.orEmpty().contains("AI", ignoreCase = true))
    }

    @Test
    fun `simpanHasilKuis calculates score and updates hasil list`() {
        val viewModel = PelajariaViewModel()
        val materi = DummyData.daftarMateriAwal.first()
        val jawabanBenarSemua = materi.daftarSoal.associate { it.id to it.kunciJawabanIndex }

        val skor = viewModel.simpanHasilKuis(
            materiId = materi.id,
            jawabanMurid = jawabanBenarSemua,
            daftarSoal = materi.daftarSoal,
        )

        assertEquals(100, skor)
        val saved = viewModel.getHasilMuridUntukMateri(
            muridId = viewModel.uiState.value.activeMurid.id,
            materiId = materi.id,
        )
        assertTrue(saved != null && saved.skor == 100)
    }

    @Test
    fun `guruMapel request flow searches class code, submits pending request, and approves`() {
        val viewModel = PelajariaViewModel()

        val kelas4b = viewModel.cariKelasSekolahByKode("PLJ4B829")
        assertNotNull(kelas4b)
        assertEquals("kelas-4b", kelas4b?.id)

        val kelas5a = viewModel.cariKelasSekolahByKode("PLJ5A314")
        assertNotNull(kelas5a)
        assertEquals("kelas-5a", kelas5a?.id)

        viewModel.kirimPermintaanGabungGuruMapel("kelas-5a", listOf("Matematika", "IPA"))
        val pending = viewModel.uiState.value.daftarPenugasanGuruMapel.find { it.kelasId == "kelas-5a" }
        assertNotNull(pending)
        assertEquals(StatusPenugasan.MENUNGGU_PERSETUJUAN, pending?.status)

        viewModel.simulasikanPersetujuanSekolah(pending!!.id)
        val approved = viewModel.uiState.value.daftarPenugasanGuruMapel.find { it.id == pending.id }
        assertEquals(StatusPenugasan.DISETUJUI, approved?.status)
    }

    @Test
    fun `guruPendampingTK can access assigned classes only and cannot access unassigned class`() {
        val viewModel = PelajariaViewModel()
        viewModel.loginGuruTk("gtk-rara")

        val assignedClasses = viewModel.getKelasTkUntukGuruAktif()
        assertEquals(2, assignedClasses.size)
        assertTrue(assignedClasses.any { it.id == "tk-matahari" })
        assertTrue(assignedClasses.any { it.id == "tk-pelangi" })
        assertFalse(assignedClasses.any { it.id == "tk-bintang" })

        viewModel.pilihKelasTk("tk-pelangi")
        assertEquals("tk-pelangi", viewModel.uiState.value.selectedKelasTkId)

        // Attempting to pick unassigned class should be ignored
        viewModel.pilihKelasTk("tk-bintang")
        assertEquals("tk-pelangi", viewModel.uiState.value.selectedKelasTkId)
    }

    @Test
    fun `sistemTK adds activity documentation and developmental note`() {
        val viewModel = PelajariaViewModel()
        viewModel.loginGuruTk("gtk-ani")
        val initialDocs = viewModel.uiState.value.daftarDokumentasiTk.size
        val initialNotes = viewModel.uiState.value.daftarCatatanPerkembanganTk.size

        viewModel.tambahDokumentasiTk(
            kelasTkId = "tk-matahari",
            judul = "Senam Pagi Ceria",
            deskripsi = "Anak-anak mengikuti gerakan senam dengan riang.",
            kategori = KategoriPerkembanganTk.JATI_DIRI,
            dibagikanKeOrtu = true,
            sertakanFotoSimulasi = true,
        )

        viewModel.tambahCatatanPerkembanganTk(
            anakId = "anak-tk-1",
            kelasTkId = "tk-matahari",
            kategori = KategoriPerkembanganTk.NILAI_AGAMA,
            catatan = "Arka selalu membantu merapikan mainan bersama teman.",
        )

        assertEquals(initialDocs + 1, viewModel.uiState.value.daftarDokumentasiTk.size)
        assertEquals(initialNotes + 1, viewModel.uiState.value.daftarCatatanPerkembanganTk.size)
    }

    @Test
    fun `materiSaja tracks read status without creating quiz result or score`() {
        val viewModel = PelajariaViewModel()
        val muridId = viewModel.uiState.value.activeMurid.id
        val materiBacaan = viewModel.uiState.value.daftarMateri.find { it.id == "materi-ipa-bacaan-1" }!!

        assertFalse(materiBacaan.adaSoal)
        assertEquals(JenisPembelajaran.MATERI_SAJA, materiBacaan.jenisPembelajaran)
        assertEquals(
            StatusMembaca.BELUM_DIBACA,
            viewModel.uiState.value.getStatusMembaca(muridId, materiBacaan.id),
        )

        viewModel.tandaiMateriDibaca(materiBacaan.id)

        assertEquals(
            StatusMembaca.SUDAH_DIBACA,
            viewModel.uiState.value.getStatusMembaca(muridId, materiBacaan.id),
        )
        assertNull(viewModel.getHasilMuridUntukMateri(muridId, materiBacaan.id))
    }

    @Test
    fun `materiDenganSoal separates reading status from quiz progress and preserves read status after completion`() {
        val viewModel = PelajariaViewModel()
        val muridId = viewModel.uiState.value.activeMurid.id
        val materiIpa = viewModel.uiState.value.daftarMateri.find { it.id == "materi-ipa-1" }!!

        assertTrue(materiIpa.adaSoal)
        assertEquals(JenisPembelajaran.MATERI_DAN_SOAL, materiIpa.jenisPembelajaran)
        assertEquals(StatusMembaca.BELUM_DIBACA, viewModel.uiState.value.getStatusMembaca(muridId, materiIpa.id))
        assertEquals(StatusPengerjaanSoal.BELUM_DIKERJAKAN, viewModel.uiState.value.getStatusPengerjaanSoal(muridId, materiIpa.id))

        // Membaca materi tidak otomatis menyelesaikan soal
        viewModel.tandaiMateriDibaca(materiIpa.id)
        assertEquals(StatusMembaca.SUDAH_DIBACA, viewModel.uiState.value.getStatusMembaca(muridId, materiIpa.id))
        assertEquals(StatusPengerjaanSoal.BELUM_DIKERJAKAN, viewModel.uiState.value.getStatusPengerjaanSoal(muridId, materiIpa.id))

        // Mengisi sebagian soal menandai status Sedang Dikerjakan
        val firstSoal = materiIpa.daftarSoal.first()
        viewModel.tandaiKuisSedangDikerjakan(
            materiId = materiIpa.id,
            jawabanSementara = mapOf(firstSoal.id to firstSoal.kunciJawabanIndex),
        )
        assertEquals(StatusPengerjaanSoal.SEDANG_DIKERJAKAN, viewModel.uiState.value.getStatusPengerjaanSoal(muridId, materiIpa.id))
        assertEquals(StatusMembaca.SUDAH_DIBACA, viewModel.uiState.value.getStatusMembaca(muridId, materiIpa.id))

        // Menyelesaikan soal tidak menghapus status Sudah Dibaca
        val semuaBenar = materiIpa.daftarSoal.associate { it.id to it.kunciJawabanIndex }
        val skor = viewModel.simpanHasilKuis(materiIpa.id, semuaBenar, materiIpa.daftarSoal)
        assertEquals(100, skor)
        assertEquals(StatusPengerjaanSoal.SELESAI, viewModel.uiState.value.getStatusPengerjaanSoal(muridId, materiIpa.id))
        assertEquals(StatusMembaca.SUDAH_DIBACA, viewModel.uiState.value.getStatusMembaca(muridId, materiIpa.id))
    }

    @Test
    fun `terbitkanMateri with sertakanLatihanSoal false creates Materi Saja without questions`() {
        val viewModel = PelajariaViewModel()
        viewModel.terbitkanMateri(
            mapel = "IPA",
            judul = "Bacaan Siklus Air",
            isiMateri = "Siklus air adalah perputaran air secara terus-menerus di bumi.",
            sertakanLatihanSoal = false,
            daftarSoal = listOf(
                Soal(
                    id = "s-ignored",
                    pertanyaan = "Pertanyaan",
                    pilihan = listOf("A", "B", "C", "D"),
                    kunciJawabanIndex = 0,
                    pembahasan = "Pembahasan",
                ),
            ),
        )

        val published = viewModel.uiState.value.daftarMateri.first()
        assertEquals("Bacaan Siklus Air", published.judul)
        assertFalse(published.adaSoal)
        assertTrue(published.daftarSoal.isEmpty())
    }

    @Test
    fun `terbitkanMateri preserves slide theme, order, and optional images`() {
        val viewModel = PelajariaViewModel()
        val slides = listOf(
            SlideMateri(
                id = "sl-1",
                urutan = 1,
                judulSlide = "Sampul Siklus Air",
                isiSlide = "Mari mengenal bagaimana air berputar di alam.",
                gambarResKey = "tumbuhan",
                adalahSampul = true,
            ),
            SlideMateri(
                id = "sl-2",
                urutan = 2,
                judulSlide = "Penguapan (Evaporasi)",
                isiSlide = "Air laut dan sungai menguap karena panas matahari.",
            ),
            SlideMateri(
                id = "sl-3",
                urutan = 3,
                judulSlide = "Kesimpulan",
                isiSlide = "Hujan mengembalikan air bersih ke daratan.",
            ),
        )

        viewModel.terbitkanMateri(
            mapel = "IPA",
            judul = "Siklus Air di Bumi",
            temaSlide = TemaSlide.NATURE,
            daftarSlide = slides,
            sertakanLatihanSoal = false,
            daftarSoal = emptyList(),
        )

        val published = viewModel.uiState.value.daftarMateri.first()
        assertEquals(TemaSlide.NATURE, published.temaSlide)
        assertEquals(3, published.slidesEfektif.size)
        assertEquals("Sampul Siklus Air", published.slidesEfektif[0].judulSlide)
        assertEquals("tumbuhan", published.slidesEfektif[0].gambarResKey)
        assertEquals(1, published.slidesEfektif[0].urutan)
        assertEquals(2, published.slidesEfektif[1].urutan)
        assertEquals(3, published.slidesEfektif[2].urutan)
        assertFalse(published.adaSoal)
    }

    @Test
    fun `waliKelas CRUD murid updates activeMurid, selectedOrtuMurid, class count, and cleans learning data`() {
        val viewModel = PelajariaViewModel()
        val initialCount = viewModel.uiState.value.daftarMurid.size

        // Tambah murid baru
        val added = viewModel.tambahMurid(
            namaLengkap = "Salsa Putri",
            namaPanggilan = "Salsa",
            nis = "20240199",
            password = "salsa123",
            kodeOrtu = "ORTU-9911",
        )
        assertTrue(added)
        assertEquals(initialCount + 1, viewModel.uiState.value.daftarMurid.size)
        assertEquals(initialCount + 1, viewModel.uiState.value.kelas.jumlahMurid)

        // Duplicate NIS rejected
        assertFalse(
            viewModel.tambahMurid(
                namaLengkap = "Duplikat",
                namaPanggilan = "Dup",
                nis = "20240199",
                password = "pass",
                kodeOrtu = "",
            ),
        )

        // Edit active student (Budi, murid-1) and confirm consistency
        val edited = viewModel.editMurid(
            muridId = "murid-1",
            namaLengkap = "Budi Santoso Updated",
            namaPanggilan = "Budi U",
            nis = "20240101",
            password = "newpass",
            kodeOrtu = "ORTU-4821",
        )
        assertTrue(edited)
        assertEquals("Budi Santoso Updated", viewModel.uiState.value.activeMurid.namaLengkap)
        assertEquals("Budi Santoso Updated", viewModel.uiState.value.selectedOrtuMurid.namaLengkap)

        // Hapus murid-1 cleans up hasil kuis & status baca and updates activeMurid fallback
        viewModel.hapusMurid("murid-1")
        assertFalse(viewModel.uiState.value.daftarMurid.any { it.id == "murid-1" })
        assertFalse(viewModel.uiState.value.daftarHasilKuis.any { it.muridId == "murid-1" })
        assertFalse(viewModel.uiState.value.daftarStatusBaca.any { it.muridId == "murid-1" })
        assertTrue(viewModel.uiState.value.activeMurid.id != "murid-1")
    }

    @Test
    fun `waliKelas CRUD guruMapel keeps penugasan and material author name consistent`() {
        val viewModel = PelajariaViewModel()
        val initialAssignments = viewModel.uiState.value.daftarPenugasanGuruMapel.size

        assertTrue(
            viewModel.tambahGuruMapelKeKelas(
                nama = "Pak Rudi Hartono",
                email = "rudi@pelajaria.sch.id",
                nip = "198501012010011009",
                mapelTerpilih = listOf("IPS", "Bahasa Indonesia"),
            ),
        )
        assertEquals(initialAssignments + 1, viewModel.uiState.value.daftarPenugasanGuruMapel.size)

        // Edit existing guru-mapel-1 (tugas-gm-1) and verify material author name updates
        assertTrue(
            viewModel.editGuruMapelDiKelas(
                penugasanId = "tugas-gm-1",
                nama = "Pak Andi Wijaya, M.Pd.",
                email = "andi.wijaya@pelajaria.sch.id",
                nip = "198904122015031002",
                mapelTerpilih = listOf("IPA", "IPS"),
            ),
        )
        assertEquals("Pak Andi Wijaya, M.Pd.", viewModel.uiState.value.akunGuruMapel.nama)
        val materiAndi = viewModel.getMateriById("materi-ipa-1")
        assertEquals("Pak Andi Wijaya, M.Pd.", materiAndi?.namaPembuat)

        // Hapus penugasan guru-mapel baru
        val penugasanRudi = viewModel.uiState.value.daftarPenugasanGuruMapel.find {
            it.mapelDiampu.contains("Bahasa Indonesia")
        }!!
        viewModel.hapusGuruMapelDariKelas(penugasanRudi.id)
        assertFalse(viewModel.uiState.value.daftarPenugasanGuruMapel.any { it.id == penugasanRudi.id })
    }

    @Test
    fun `arsipMateri enforces deletion authority for Wali Kelas and Guru Mapel`() {
        val viewModel = PelajariaViewModel()

        // Guru Mapel (Pak Andi) CANNOT delete material published by Ibu Sari (wali-kelas-4b)
        val materiIbuSari = viewModel.getMateriById("materi-ipa-bacaan-1")!!
        assertFalse(viewModel.canManageMateri(materiIbuSari, isWaliKelas = false))
        assertFalse(viewModel.hapusMateri("materi-ipa-bacaan-1", isWaliKelas = false))
        assertNotNull(viewModel.getMateriById("materi-ipa-bacaan-1"))

        // Guru Mapel (Pak Andi) CAN delete his own material (materi-ipa-1)
        val materiPakAndi = viewModel.getMateriById("materi-ipa-1")!!
        assertTrue(viewModel.canManageMateri(materiPakAndi, isWaliKelas = false))
        assertTrue(viewModel.hapusMateri("materi-ipa-1", isWaliKelas = false))
        assertNull(viewModel.getMateriById("materi-ipa-1"))

        // Wali Kelas 4B CANNOT delete material from Kelas 5A (outside authority)
        val materi5A = viewModel.getMateriById("materi-5a-ipa-1")!!
        assertFalse(viewModel.canManageMateri(materi5A, isWaliKelas = true))
        assertFalse(viewModel.hapusMateri("materi-5a-ipa-1", isWaliKelas = true))
        assertNotNull(viewModel.getMateriById("materi-5a-ipa-1"))

        // Wali Kelas 4B CAN delete material in Kelas 4B
        assertTrue(viewModel.canManageMateri(materiIbuSari, isWaliKelas = true))
        assertTrue(viewModel.hapusMateri("materi-ipa-bacaan-1", isWaliKelas = true))
        assertNull(viewModel.getMateriById("materi-ipa-bacaan-1"))
    }

    @Test
    fun `pdfValidationHelper validates mime type, extension, magic header, and formats size`() {
        assertTrue(PdfValidationHelper.isAllowedMimeOrExtension("application/pdf", "modul.pdf"))
        assertTrue(PdfValidationHelper.isAllowedMimeOrExtension("application/octet-stream", "modul.PDF"))
        assertTrue(PdfValidationHelper.isAllowedMimeOrExtension(null, "bahan_ajar.pdf"))
        assertFalse(PdfValidationHelper.isAllowedMimeOrExtension("image/png", "foto.png"))
        assertFalse(PdfValidationHelper.isAllowedMimeOrExtension("text/plain", "catatan.txt"))

        assertTrue(PdfValidationHelper.hasPdfMagicHeader("%PDF-1.7\n...".toByteArray()))
        assertTrue(PdfValidationHelper.hasPdfMagicHeader("  \r\n%PDF-1.4".toByteArray()))
        assertFalse(PdfValidationHelper.hasPdfMagicHeader("PNG\r\nnot pdf".toByteArray()))
        assertFalse(PdfValidationHelper.hasPdfMagicHeader(ByteArray(2)))

        assertEquals("0 B", PdfValidationHelper.formatFileSize(0L))
        assertEquals("512 B", PdfValidationHelper.formatFileSize(512L))
        assertEquals("250 KB", PdfValidationHelper.formatFileSize(250L * 1024L))
        assertTrue(PdfValidationHelper.formatFileSize(2L * 1024L * 1024L).endsWith("MB"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `pdfImport flow selects valid pdf, rejects invalid pdf, navigates pages, replaces, and deletes`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val docPertama = PdfDocumentInfo(
                uriString = "content://docs/modul_ipa.pdf",
                fileName = "Modul IPA Kelas 4.pdf",
                fileSizeBytes = 154_000L,
                pageCount = 5,
            )
            val docKedua = PdfDocumentInfo(
                uriString = "content://docs/latihan_matematika.pdf",
                fileName = "Latihan Matematika.pdf",
                fileSizeBytes = 92_500L,
                pageCount = 3,
            )

            val fakeRepo = object : PdfDocumentRepository {
                override suspend fun validatePdf(uriString: String): PdfValidationResult {
                    return when (uriString) {
                        docPertama.uriString -> PdfValidationResult.Valid(docPertama)
                        docKedua.uriString -> PdfValidationResult.Valid(docKedua)
                        "content://docs/not_pdf.png" -> PdfValidationResult.Invalid(
                            "Hanya dokumen PDF (.pdf) yang didukung. File yang dipilih bukan PDF.",
                        )
                        else -> PdfValidationResult.Invalid("Dokumen PDF rusak atau tidak dapat dibaca.")
                    }
                }

                override suspend fun renderPage(
                    uriString: String,
                    pageIndex: Int,
                    targetWidthPx: Int,
                ): PdfPageRenderResult {
                    return PdfPageRenderResult.Error("Not rendered in JVM unit test")
                }
            }

            val viewModel = PelajariaViewModel()

            // 1. Pilih non-PDF -> ditolak & dokumen tetap null
            viewModel.pilihDokumenPdf("content://docs/not_pdf.png", fakeRepo)
            var pdfState = viewModel.uiState.value.importedPdfState
            assertNull(pdfState.document)
            assertFalse(pdfState.isLoading)
            assertTrue(pdfState.errorMessage.orEmpty().contains("PDF"))

            // 2. Pilih PDF valid -> metadata tersimpan di halaman 0
            viewModel.pilihDokumenPdf(docPertama.uriString, fakeRepo)
            pdfState = viewModel.uiState.value.importedPdfState
            assertEquals(docPertama, pdfState.document)
            assertEquals(0, pdfState.currentPageIndex)
            assertNull(pdfState.errorMessage)

            // 3. Navigasi halaman + clamping batas halaman
            viewModel.pindahHalamanPdf(2)
            assertEquals(2, viewModel.uiState.value.importedPdfState.currentPageIndex)

            viewModel.pindahHalamanPdf(99)
            assertEquals(4, viewModel.uiState.value.importedPdfState.currentPageIndex)

            viewModel.pindahHalamanPdf(-3)
            assertEquals(0, viewModel.uiState.value.importedPdfState.currentPageIndex)

            // 4. Ganti PDF -> halaman direset ke 0 & metadata diperbarui
            viewModel.pindahHalamanPdf(3)
            viewModel.pilihDokumenPdf(docKedua.uriString, fakeRepo)
            pdfState = viewModel.uiState.value.importedPdfState
            assertEquals(docKedua, pdfState.document)
            assertEquals(0, pdfState.currentPageIndex)

            // 5. Hapus PDF -> state kembali kosong
            viewModel.hapusDokumenPdf()
            pdfState = viewModel.uiState.value.importedPdfState
            assertNull(pdfState.document)
            assertEquals(0, pdfState.currentPageIndex)
            assertNull(pdfState.errorMessage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `pdfValidationHelper computes deterministic sha256, deduplicated filename, and clean default title`() {
        val sampleBytes = "%PDF-1.7\nPelajaria Test".toByteArray()
        val hash1 = PdfValidationHelper.computeSha256Hex(sampleBytes)
        val hash2 = PdfValidationHelper.computeSha256Hex(sampleBytes)
        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
        assertEquals("pdf_${hash1.take(16)}.pdf", PdfValidationHelper.buildDeduplicatedFileName(hash1))
        assertEquals("Modul Matematika Bab 1", PdfValidationHelper.deriveDefaultTitle("Modul_Matematika-Bab_1.pdf"))
        assertEquals("Latihan.pdf", PdfValidationHelper.sanitizeFileName("/storage/emulated/0/Download/Latihan"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `simpanMateriPdf saves published and draft pdf materials cleanly without AI`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val selectedDoc = PdfDocumentInfo(
                uriString = "content://docs/matematika_pecahan.pdf",
                fileName = "Matematika_Pecahan.pdf",
                fileSizeBytes = 245_000L,
                pageCount = 12,
            )
            val savedDoc = selectedDoc.copy(
                localFilePath = "/data/user/0/com.aistudio.pelajaria.kxmpzq/files/pelajaria_pdfs/pdf_abcdef1234567890.pdf",
                fileHash = "abcdef1234567890abcdef1234567890",
            )
            val fakePdfRepo = object : PdfDocumentRepository {
                override suspend fun validatePdf(uriString: String) = PdfValidationResult.Valid(selectedDoc)
                override suspend fun renderPage(uriString: String, pageIndex: Int, targetWidthPx: Int) =
                    PdfPageRenderResult.Error("Not rendered in test")

                override suspend fun savePdfLocally(uriString: String, materiId: String): PdfUploadResult =
                    PdfUploadResult.Success(savedDoc)
            }

            val viewModel = PelajariaViewModel()
            val initialCount = viewModel.uiState.value.daftarMateri.size
            viewModel.pilihDokumenPdf(selectedDoc.uriString, fakePdfRepo)

            var callbackMateriId: String? = null
            viewModel.simpanMateriPdf(
                repository = fakePdfRepo,
                kelasId = "kelas-4b",
                mapel = "Matematika",
                judul = "Pecahan Sederhana",
                deskripsi = "Materi pengenalan pecahan untuk kelas 4B.",
                statusPublikasi = StatusPublikasiMateri.DITERBITKAN,
                pembuatId = "wali-kelas-4b",
                namaPembuat = "Ibu Sari",
            ) { saved ->
                callbackMateriId = saved.id
            }
            advanceUntilIdle()

            assertNotNull(callbackMateriId)
            assertEquals(initialCount + 1, viewModel.uiState.value.daftarMateri.size)
            val topMateri = viewModel.uiState.value.daftarMateri.first()
            assertEquals("Pecahan Sederhana", topMateri.judul)
            assertEquals("Matematika", topMateri.mapel)
            assertEquals("kelas-4b", topMateri.kelasId)
            assertEquals(StatusPublikasiMateri.DITERBITKAN, topMateri.statusPublikasi)
            assertEquals(savedDoc.localFilePath, topMateri.pdfAttachment?.localFilePath)
            assertEquals(savedDoc.localFilePath, topMateri.pdfAttachment?.readableReference)
            assertNull(viewModel.uiState.value.importedPdfState.document)
            assertFalse(viewModel.uiState.value.importedPdfState.isUploading)

            // Uji ubah status publikasi ke DRAF dan kembali ke DITERBITKAN
            viewModel.ubahStatusPublikasiMateri(topMateri.id, StatusPublikasiMateri.DRAF)
            assertEquals(
                StatusPublikasiMateri.DRAF,
                viewModel.getMateriById(topMateri.id)?.statusPublikasi,
            )
            viewModel.ubahStatusPublikasiMateri(topMateri.id, StatusPublikasiMateri.DITERBITKAN)
            assertEquals(
                StatusPublikasiMateri.DITERBITKAN,
                viewModel.getMateriById(topMateri.id)?.statusPublikasi,
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `simpanMateriPdf sets errorMessage and preserves selection when local save fails`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val selectedDoc = PdfDocumentInfo(
                uriString = "content://docs/besar.pdf",
                fileName = "Besar.pdf",
                fileSizeBytes = 25_000_000L,
                pageCount = 40,
            )
            val fakePdfRepo = object : PdfDocumentRepository {
                override suspend fun validatePdf(uriString: String) = PdfValidationResult.Valid(selectedDoc)
                override suspend fun renderPage(uriString: String, pageIndex: Int, targetWidthPx: Int) =
                    PdfPageRenderResult.Error("Not rendered")

                override suspend fun savePdfLocally(uriString: String, materiId: String): PdfUploadResult =
                    PdfUploadResult.Error("Ukuran file PDF melebihi batas maksimal 20 MB.")
            }

            val viewModel = PelajariaViewModel()
            val initialCount = viewModel.uiState.value.daftarMateri.size
            viewModel.pilihDokumenPdf(selectedDoc.uriString, fakePdfRepo)
            viewModel.simpanMateriPdf(
                repository = fakePdfRepo,
                kelasId = "kelas-4b",
                mapel = "IPA",
                judul = "Dokumen Besar",
                deskripsi = "",
                statusPublikasi = StatusPublikasiMateri.DITERBITKAN,
                pembuatId = "wali-kelas-4b",
                namaPembuat = "Ibu Sari",
            )
            advanceUntilIdle()

            assertEquals(initialCount, viewModel.uiState.value.daftarMateri.size)
            assertFalse(viewModel.uiState.value.importedPdfState.isUploading)
            assertNotNull(viewModel.uiState.value.importedPdfState.document)
            assertTrue(
                viewModel.uiState.value.importedPdfState.errorMessage.orEmpty().contains("20 MB"),
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `simpanProgresBacaPdf saves last page and mode for active student`() {
        val viewModel = PelajariaViewModel()
        val muridId = viewModel.uiState.value.activeMurid.id
        val materiId = "materi-ipa-1"

        viewModel.simpanProgresBacaPdf(
            materiId = materiId,
            halamanTerakhir = 6,
            modeBacaTerakhir = PdfReadMode.SLIDE,
        )

        val status = viewModel.uiState.value.daftarStatusBaca.find {
            it.muridId == muridId && it.materiId == materiId
        }
        assertNotNull(status)
        assertEquals(6, status?.halamanTerakhir)
        assertEquals(PdfReadMode.SLIDE, status?.modeBacaTerakhir)
        assertTrue(status?.sudahDibaca == true)
    }
}
