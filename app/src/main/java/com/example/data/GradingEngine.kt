package com.example.data

import com.example.model.HasilKuis
import com.example.model.KondisiTampilKunci
import com.example.model.MateriTugas
import com.example.model.Soal
import com.example.model.StatusPenilaian
import com.example.model.TipeSoal
import java.util.Locale

data class QuestionEvaluation(
    val soalId: String,
    val isCorrect: Boolean,
    val earnedScore: Int,
    val maxScore: Int = 100,
    val isPendingTeacherReview: Boolean = false,
    val teacherComment: String? = null,
)

data class GradeCalculationResult(
    val finalScore: Int, // 0..100
    val statusPenilaian: StatusPenilaian,
    val questionEvaluations: Map<String, QuestionEvaluation>,
    val canDisplayKeyToStudent: Boolean,
    val hasPendingEssay: Boolean,
)

object GradingEngine {

    const val MAX_SCORE_PER_QUESTION = 100

    /**
     * Menilai jawaban siswa secara otomatis saat kuis selesai dikerjakan.
     * Soal objektif (PG, Benar-Salah, PG Kompleks, Isian Singkat) dinilai otomatis.
     * Soal esai/uraian ditandai MENUNGGU_KOREKSI_ESAI.
     */
    fun evaluateSubmission(
        daftarSoal: List<Soal>,
        jawabanPilihan: Map<String, Int>,
        jawabanKompleks: Map<String, Set<Int>>,
        jawabanTeks: Map<String, String>,
        kondisiTampilKunci: KondisiTampilKunci,
    ): GradeCalculationResult {
        if (daftarSoal.isEmpty()) {
            return GradeCalculationResult(
                finalScore = 0,
                statusPenilaian = StatusPenilaian.SELESAI_DINILAI,
                questionEvaluations = emptyMap(),
                canDisplayKeyToStudent = false,
                hasPendingEssay = false,
            )
        }

        val evaluations = mutableMapOf<String, QuestionEvaluation>()
        var hasPendingEssay = false

        for (soal in daftarSoal) {
            when (soal.tipeSoal) {
                TipeSoal.PILIHAN_GANDA -> {
                    val ans = jawabanPilihan[soal.id]
                    val isCorrect = ans != null && ans == soal.kunciJawabanIndex
                    evaluations[soal.id] = QuestionEvaluation(
                        soalId = soal.id,
                        isCorrect = isCorrect,
                        earnedScore = if (isCorrect) MAX_SCORE_PER_QUESTION else 0,
                    )
                }

                TipeSoal.BENAR_SALAH -> {
                    val ans = jawabanPilihan[soal.id]
                    val isCorrect = ans != null && ans == soal.kunciJawabanIndex
                    evaluations[soal.id] = QuestionEvaluation(
                        soalId = soal.id,
                        isCorrect = isCorrect,
                        earnedScore = if (isCorrect) MAX_SCORE_PER_QUESTION else 0,
                    )
                }

                TipeSoal.PILIHAN_GANDA_KOMPLEKS -> {
                    val ansSet = jawabanKompleks[soal.id] ?: emptySet()
                    val targetSet = soal.kunciJawabanIndices
                    // Strict set equality match: all correct answers selected, no extra, no missing
                    val isCorrect = ansSet.isNotEmpty() && ansSet == targetSet
                    evaluations[soal.id] = QuestionEvaluation(
                        soalId = soal.id,
                        isCorrect = isCorrect,
                        earnedScore = if (isCorrect) MAX_SCORE_PER_QUESTION else 0,
                    )
                }

                TipeSoal.ISIAN_SINGKAT -> {
                    val ansText = jawabanTeks[soal.id].orEmpty().trim().lowercase(Locale.ROOT)
                    val targetText = soal.kunciJawabanTeks.trim().lowercase(Locale.ROOT)
                    val isCorrect = ansText.isNotBlank() && (ansText == targetText || isNumericEquivalent(ansText, targetText))
                    evaluations[soal.id] = QuestionEvaluation(
                        soalId = soal.id,
                        isCorrect = isCorrect,
                        earnedScore = if (isCorrect) MAX_SCORE_PER_QUESTION else 0,
                    )
                }

                TipeSoal.URAIAN -> {
                    hasPendingEssay = true
                    evaluations[soal.id] = QuestionEvaluation(
                        soalId = soal.id,
                        isCorrect = false,
                        earnedScore = 0,
                        isPendingTeacherReview = true,
                    )
                }
            }
        }

        val totalEarned = evaluations.values.sumOf { it.earnedScore }
        val maxPossible = daftarSoal.size * MAX_SCORE_PER_QUESTION
        val scaledScore = if (maxPossible > 0) ((totalEarned.toDouble() / maxPossible.toDouble()) * 100.0).toInt() else 0

        val overallStatus = if (hasPendingEssay) {
            StatusPenilaian.MENUNGGU_KOREKSI_ESAI
        } else {
            StatusPenilaian.SELESAI_DINILAI
        }

        val canDisplayKey = isKeyVisible(kondisiTampilKunci, overallStatus)

        return GradeCalculationResult(
            finalScore = scaledScore.coerceIn(0, 100),
            statusPenilaian = overallStatus,
            questionEvaluations = evaluations,
            canDisplayKeyToStudent = canDisplayKey,
            hasPendingEssay = hasPendingEssay,
        )
    }

    /**
     * Memperbarui penilaian setelah guru memeriksa jawaban esai/uraian secara manual.
     */
    fun applyTeacherEssayGrading(
        materi: MateriTugas,
        currentHasil: HasilKuis,
        essayScores: Map<String, Int>, // nilai per soal esai (0..100)
        catatanGuru: String,
    ): HasilKuis {
        val daftarSoal = materi.daftarSoal
        if (daftarSoal.isEmpty()) return currentHasil

        val updatedNilaiPerSoal = currentHasil.nilaiPerSoal.toMutableMap()
        for ((soalId, score) in essayScores) {
            updatedNilaiPerSoal[soalId] = score.coerceIn(0, MAX_SCORE_PER_QUESTION)
        }

        val totalEarned = updatedNilaiPerSoal.values.sum()
        val maxPossible = daftarSoal.size * MAX_SCORE_PER_QUESTION
        val scaledScore = if (maxPossible > 0) {
            ((totalEarned.toDouble() / maxPossible.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        } else {
            0
        }

        return currentHasil.copy(
            skor = scaledScore,
            nilaiPerSoal = updatedNilaiPerSoal,
            statusPenilaian = StatusPenilaian.SELESAI_DINILAI,
            catatanKoreksiGuru = catatanGuru.trim(),
        )
    }

    /**
     * Menentukan apakah kunci jawaban & pembahasan boleh ditampilkan ke murid.
     */
    fun isKeyVisible(kondisi: KondisiTampilKunci, status: StatusPenilaian): Boolean {
        return when (kondisi) {
            KondisiTampilKunci.TIDAK_DITAMPILKAN -> false
            KondisiTampilKunci.SETELAH_DINILAI_GURU -> status == StatusPenilaian.SELESAI_DINILAI
            KondisiTampilKunci.SETELAH_SELESAI -> status == StatusPenilaian.SELESAI_DINILAI
        }
    }

    private fun isNumericEquivalent(a: String, b: String): Boolean {
        val valA = a.replace(',', '.').toDoubleOrNull() ?: return false
        val valB = b.replace(',', '.').toDoubleOrNull() ?: return false
        return valA == valB
    }
}
