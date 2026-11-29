package com.example

import com.example.data.GradingEngine
import com.example.model.HasilKuis
import com.example.model.KondisiTampilKunci
import com.example.model.MateriTugas
import com.example.model.Soal
import com.example.model.StatusPenilaian
import com.example.model.TipeSoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GradingEngineTest {

    @Test
    fun `auto grading correctly scores objective questions`() {
        val soalPg = Soal(
            id = "s-pg",
            tipeSoal = TipeSoal.PILIHAN_GANDA,
            pilihan = listOf("A", "B", "C"),
            kunciJawabanIndex = 1,
        )
        val soalBs = Soal(
            id = "s-bs",
            tipeSoal = TipeSoal.BENAR_SALAH,
            pilihan = listOf("Benar", "Salah"),
            kunciJawabanIndex = 0,
        )
        val soalPgk = Soal(
            id = "s-pgk",
            tipeSoal = TipeSoal.PILIHAN_GANDA_KOMPLEKS,
            pilihan = listOf("O1", "O2", "O3", "O4"),
            kunciJawabanIndices = setOf(0, 2),
        )
        val soalIsian = Soal(
            id = "s-isian",
            tipeSoal = TipeSoal.ISIAN_SINGKAT,
            kunciJawabanTeks = "Fotosintesis",
        )

        val daftarSoal = listOf(soalPg, soalBs, soalPgk, soalIsian)

        // All correct
        val resultAllCorrect = GradingEngine.evaluateSubmission(
            daftarSoal = daftarSoal,
            jawabanPilihan = mapOf("s-pg" to 1, "s-bs" to 0),
            jawabanKompleks = mapOf("s-pgk" to setOf(0, 2)),
            jawabanTeks = mapOf("s-isian" to "  fotosintesis  "),
            kondisiTampilKunci = KondisiTampilKunci.SETELAH_SELESAI,
        )

        assertEquals(100, resultAllCorrect.finalScore)
        assertEquals(StatusPenilaian.SELESAI_DINILAI, resultAllCorrect.statusPenilaian)
        assertFalse(resultAllCorrect.hasPendingEssay)
        assertTrue(resultAllCorrect.canDisplayKeyToStudent)

        // Partial correct: PG correct (100), BS wrong (0), PGK partial/wrong (0), Isian correct (100)
        // Total 200 / 400 = 50%
        val resultPartial = GradingEngine.evaluateSubmission(
            daftarSoal = daftarSoal,
            jawabanPilihan = mapOf("s-pg" to 1, "s-bs" to 1),
            jawabanKompleks = mapOf("s-pgk" to setOf(0)), // incomplete selection -> 0
            jawabanTeks = mapOf("s-isian" to "FOTOSINTESIS"),
            kondisiTampilKunci = KondisiTampilKunci.SETELAH_SELESAI,
        )
        assertEquals(50, resultPartial.finalScore)
    }

    @Test
    fun `essay questions trigger MENUNGGU_KOREKSI_ESAI and manual teacher scoring updates final score`() {
        val soalPg = Soal(id = "s-1", tipeSoal = TipeSoal.PILIHAN_GANDA, pilihan = listOf("A", "B"), kunciJawabanIndex = 0)
        val soalEsai = Soal(id = "s-2", tipeSoal = TipeSoal.URAIAN, pertanyaan = "Jelaskan proses fotosintesis")

        val materi = MateriTugas(
            id = "m-tugas-1",
            daftarSoal = listOf(soalPg, soalEsai),
            kondisiTampilKunci = KondisiTampilKunci.SETELAH_DINILAI_GURU,
        )

        val eval = GradingEngine.evaluateSubmission(
            daftarSoal = materi.daftarSoal,
            jawabanPilihan = mapOf("s-1" to 0),
            jawabanKompleks = emptyMap(),
            jawabanTeks = mapOf("s-2" to "Tumbuhan membuat makanan dengan klorofil dan cahaya."),
            kondisiTampilKunci = materi.kondisiTampilKunci,
        )

        assertTrue(eval.hasPendingEssay)
        assertEquals(StatusPenilaian.MENUNGGU_KOREKSI_ESAI, eval.statusPenilaian)
        // Key should be LOCKED because status is still MENUNGGU_KOREKSI_ESAI
        assertFalse(eval.canDisplayKeyToStudent)

        val submission = HasilKuis(
            id = "hasil-1",
            materiId = materi.id,
            muridId = "murid-1",
            skor = eval.finalScore,
            jawabanMurid = mapOf("s-1" to 0),
            jawabanTeksMurid = mapOf("s-2" to "Tumbuhan membuat makanan dengan klorofil dan cahaya."),
            nilaiPerSoal = eval.questionEvaluations.mapValues { it.value.earnedScore },
            statusPenilaian = eval.statusPenilaian,
        )

        // Teacher reviews essay and awards 90 / 100
        val gradedSubmission = GradingEngine.applyTeacherEssayGrading(
            materi = materi,
            currentHasil = submission,
            essayScores = mapOf("s-2" to 90),
            catatanGuru = "Penjelasan sangat bagus dan tepat!",
        )

        assertEquals(StatusPenilaian.SELESAI_DINILAI, gradedSubmission.statusPenilaian)
        // Total: 100 (PG) + 90 (Esai) = 190 / 200 = 95%
        assertEquals(95, gradedSubmission.skor)
        assertEquals("Penjelasan sangat bagus dan tepat!", gradedSubmission.catatanKoreksiGuru)

        // After teacher grading, key becomes visible under SETELAH_DINILAI_GURU
        assertTrue(GradingEngine.isKeyVisible(materi.kondisiTampilKunci, gradedSubmission.statusPenilaian))
    }

    @Test
    fun `isKeyVisible strictly respects TIDAK_DITAMPILKAN policy`() {
        assertFalse(GradingEngine.isKeyVisible(KondisiTampilKunci.TIDAK_DITAMPILKAN, StatusPenilaian.SELESAI_DINILAI))
        assertFalse(GradingEngine.isKeyVisible(KondisiTampilKunci.TIDAK_DITAMPILKAN, StatusPenilaian.MENUNGGU_KOREKSI_ESAI))
    }
}
