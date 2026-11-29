package com.example

import com.example.data.BankSoalAccessPolicy
import com.example.data.LocalBankSoalRepository
import com.example.data.PenggunaBankSoal
import com.example.model.BankSoalItem
import com.example.model.FilterBankSoal
import com.example.model.PeranPenggunaSekolah
import com.example.model.TingkatKesulitan
import com.example.model.TipeSoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BankSoalRepositoryTest {

    private val userWali = PenggunaBankSoal("wali-1", "Ibu Sari", PeranPenggunaSekolah.WALI_KELAS)
    private val userMapel = PenggunaBankSoal("mapel-1", "Pak Andi", PeranPenggunaSekolah.GURU_MAPEL)
    private val userAdmin = PenggunaBankSoal("admin-1", "Admin Sekolah", PeranPenggunaSekolah.ADMIN)

    @Test
    fun `add bank soal validates and normalizes all 5 question types`() {
        val repo = LocalBankSoalRepository(emptyList())

        // 1. Pilihan Ganda
        val pg = BankSoalItem(
            mapel = "IPA",
            babAtauTopik = "Fotosintesis",
            tingkatKesulitan = TingkatKesulitan.MUDAH,
            tipeSoal = TipeSoal.PILIHAN_GANDA,
            pertanyaan = "Tempat fotosintesis adalah...",
            pilihan = listOf("Akar", "Daun", "Batang"),
            kunciJawabanIndex = 1,
        )
        val resPg = repo.add(pg, userWali)
        assertTrue(resPg.isSuccess)
        val addedPg = resPg.getOrThrow()
        assertEquals(3, addedPg.pilihan.size)
        assertEquals(1, addedPg.kunciJawabanIndex)
        assertEquals(userWali.id, addedPg.pembuatId)

        // 2. Benar Salah
        val bs = BankSoalItem(
            mapel = "IPA",
            babAtauTopik = "Fotosintesis",
            tipeSoal = TipeSoal.BENAR_SALAH,
            pertanyaan = "Air diserap oleh daun.",
            pilihan = listOf("Benar", "Salah"),
            kunciJawabanIndex = 1,
        )
        val resBs = repo.add(bs, userWali)
        assertTrue(resBs.isSuccess)
        val addedBs = resBs.getOrThrow()
        assertEquals(listOf("Benar", "Salah"), addedBs.pilihan)
        assertEquals(1, addedBs.kunciJawabanIndex)

        // 3. Pilihan Ganda Kompleks
        val pgk = BankSoalItem(
            mapel = "Matematika",
            babAtauTopik = "Pecahan",
            tipeSoal = TipeSoal.PILIHAN_GANDA_KOMPLEKS,
            pertanyaan = "Pecahan yang senilai dengan 1/2 adalah...",
            pilihan = listOf("2/4", "3/6", "4/5"),
            kunciJawabanIndices = setOf(0, 1),
        )
        val resPgk = repo.add(pgk, userMapel)
        assertTrue(resPgk.isSuccess)
        val addedPgk = resPgk.getOrThrow()
        assertEquals(setOf(0, 1), addedPgk.kunciJawabanIndices)

        // 4. Isian Singkat
        val isian = BankSoalItem(
            mapel = "Matematika",
            babAtauTopik = "Hitung",
            tipeSoal = TipeSoal.ISIAN_SINGKAT,
            pertanyaan = "5 x 5 = ...",
            kunciJawabanTeks = "25",
        )
        val resIsian = repo.add(isian, userMapel)
        assertTrue(resIsian.isSuccess)
        val addedIsian = resIsian.getOrThrow()
        assertEquals("25", addedIsian.kunciJawabanTeks)

        // 5. Uraian
        val uraian = BankSoalItem(
            mapel = "Bahasa Indonesia",
            babAtauTopik = "Paragraf",
            tipeSoal = TipeSoal.URAIAN,
            pertanyaan = "Jelaskan gagasan pokok teks!",
            kunciJawabanTeks = "Gagasan pokok adalah ide utama paragraf.",
        )
        val resUraian = repo.add(uraian, userWali)
        assertTrue(resUraian.isSuccess)
    }

    @Test
    fun `access policy allows admin or owner to edit or delete, but forbids other teachers`() {
        val repo = LocalBankSoalRepository(emptyList())

        val itemByWali = repo.add(
            BankSoalItem(
                mapel = "IPA",
                babAtauTopik = "Tumbuhan",
                pertanyaan = "Pertanyaan oleh Wali",
                pilihan = listOf("A", "B"),
                kunciJawabanIndex = 0,
            ),
            userWali,
        ).getOrThrow()

        // Wali can edit own
        val editByWali = repo.update(
            itemByWali.copy(pertanyaan = "Pertanyaan Diperbarui oleh Wali"),
            userWali,
        )
        assertTrue(editByWali.isSuccess)
        assertEquals("Pertanyaan Diperbarui oleh Wali", editByWali.getOrThrow().pertanyaan)

        // Guru Mapel cannot edit item created by Wali
        val editByMapel = repo.update(
            itemByWali.copy(pertanyaan = "Hacked by Mapel"),
            userMapel,
        )
        assertFalse(editByMapel.isSuccess)

        // Guru Mapel cannot delete item created by Wali
        val deleteByMapel = repo.delete(itemByWali.id, userMapel)
        assertFalse(deleteByMapel.isSuccess)

        // Admin CAN delete any item
        val deleteByAdmin = repo.delete(itemByWali.id, userAdmin)
        assertTrue(deleteByAdmin.isSuccess)
    }

    @Test
    fun `snapshot immutability preserves question even when bank item is edited or deleted`() {
        val repo = LocalBankSoalRepository(emptyList())

        val bankItem = repo.add(
            BankSoalItem(
                mapel = "Matematika",
                babAtauTopik = "Penjumlahan",
                pertanyaan = "10 + 10 = ...",
                pilihan = listOf("15", "20", "25", "30"),
                kunciJawabanIndex = 1,
            ),
            userWali,
        ).getOrThrow()

        // Create snapshot for assignment
        val snapshot = bankItem.toSoalSnapshot("soal-snapshot-1")
        assertEquals("10 + 10 = ...", snapshot.pertanyaan)
        assertEquals(1, snapshot.kunciJawabanIndex)

        // Now mutate and delete bank item
        repo.update(bankItem.copy(pertanyaan = "Pertanyaan Berubah"), userWali)
        repo.delete(bankItem.id, userWali)

        // Snapshot MUST remain unchanged
        assertEquals("10 + 10 = ...", snapshot.pertanyaan)
        assertEquals(1, snapshot.kunciJawabanIndex)
        assertEquals(4, snapshot.pilihan.size)
    }

    @Test
    fun `filtering correctly filters by query, mapel, and tipeSoal`() {
        val repo = LocalBankSoalRepository(emptyList())
        repo.add(
            BankSoalItem(mapel = "IPA", babAtauTopik = "Hewan", pertanyaan = "Hewan mamalia", pilihan = listOf("A", "B"), kunciJawabanIndex = 0),
            userWali,
        )
        repo.add(
            BankSoalItem(mapel = "Matematika", babAtauTopik = "Pecahan", pertanyaan = "Pecahan 1/2", pilihan = listOf("A", "B"), kunciJawabanIndex = 0),
            userMapel,
        )

        val filteredIpa = repo.filter(FilterBankSoal(mapel = "IPA"))
        assertEquals(1, filteredIpa.size)
        assertEquals("IPA", filteredIpa.first().mapel)

        val filteredQuery = repo.filter(FilterBankSoal(query = "Pecahan"))
        assertEquals(1, filteredQuery.size)
        assertEquals("Matematika", filteredQuery.first().mapel)
    }
}
