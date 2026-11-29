package com.example.data

import com.example.model.BankSoalItem
import com.example.model.PeranPenggunaSekolah
import com.example.model.Soal
import com.example.model.TingkatKesulitan
import com.example.model.TipeSoal
import kotlin.random.Random

enum class KategoriMathTemplate(
    val label: String,
    val deskripsi: String,
) {
    PENJUMLAHAN("Penjumlahan", "Operasi tambah bilangan cacah dan soal cerita kontekstual"),
    PENGURANGAN("Pengurangan", "Operasi selisih nilai, pengurangan bersusun, dan sisa barang"),
    PERKALIAN("Perkalian", "Perkalian bilangan cacah, kelipatan, dan pembagian kelompok"),
    PEMBAGIAN("Pembagian", "Pembagian habis dan bersisa dengan jaminan pembagi bukan nol"),
    OPERASI_CAMPURAN("Operasi Campuran", "Aturan urutan operasi (kabataku) dan tanda kurung"),
    PECAHAN_SEDERHANA("Pecahan Sederhana", "Pecahan senilai, perbandingan, dan penjumlahan sejenis"),
}

data class GeneratedQuestionItem(
    val id: String = "",
    val template: KategoriMathTemplate = KategoriMathTemplate.PENJUMLAHAN,
    val tingkatKesulitan: TingkatKesulitan = TingkatKesulitan.SEDANG,
    val tipeSoal: TipeSoal = TipeSoal.PILIHAN_GANDA,
    val pertanyaan: String = "",
    val pilihan: List<String> = emptyList(),
    val kunciJawabanIndex: Int = 0,
    val kunciJawabanTeks: String = "",
    val pembahasan: String = "",
    val babAtauTopik: String = template.label,
) {
    fun toBankSoalItem(
        pembuatId: String,
        namaPembuat: String,
        peran: PeranPenggunaSekolah = PeranPenggunaSekolah.GURU_MAPEL,
    ): BankSoalItem {
        return BankSoalItem(
            id = id,
            kelasTarget = "Kelas 4B",
            kelasId = "kelas-4b",
            mapel = "Matematika",
            babAtauTopik = babAtauTopik,
            tingkatKesulitan = tingkatKesulitan,
            tipeSoal = tipeSoal,
            pertanyaan = pertanyaan,
            pilihan = pilihan,
            kunciJawabanIndex = kunciJawabanIndex,
            kunciJawabanIndices = if (tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS) setOf(kunciJawabanIndex) else emptySet(),
            kunciJawabanTeks = kunciJawabanTeks,
            pembahasan = pembahasan,
            pembuatId = pembuatId,
            namaPembuat = namaPembuat,
            peranPembuat = peran,
            sumberGenerator = true,
            dibuatPadaMillis = System.currentTimeMillis(),
        )
    }

    fun toSoal(snapshotId: String): Soal {
        return Soal(
            id = snapshotId,
            pertanyaan = pertanyaan,
            tipeSoal = tipeSoal,
            pilihan = pilihan.toList(),
            kunciJawabanIndex = kunciJawabanIndex,
            kunciJawabanIndices = setOf(kunciJawabanIndex),
            kunciJawabanTeks = kunciJawabanTeks,
            kunciTerverifikasi = true,
            pembahasan = pembahasan,
        )
    }
}

object MathTemplateGenerator {

    fun generate(
        kategori: KategoriMathTemplate,
        tingkatKesulitan: TingkatKesulitan,
        tipeSoal: TipeSoal,
        jumlah: Int,
        randomSeed: Long? = null,
    ): List<GeneratedQuestionItem> {
        val targetCount = jumlah.coerceIn(1, 30)
        val random = if (randomSeed != null) Random(randomSeed) else Random.Default
        val results = mutableListOf<GeneratedQuestionItem>()
        val seenQuestions = mutableSetOf<String>()

        var attempts = 0
        val maxAttempts = targetCount * 20

        while (results.size < targetCount && attempts < maxAttempts) {
            attempts++
            val item = generateSingle(
                kategori = kategori,
                tingkatKesulitan = tingkatKesulitan,
                tipeSoal = tipeSoal,
                random = random,
                index = results.size + 1,
            )
            if (seenQuestions.add(item.pertanyaan)) {
                results.add(item)
            }
        }

        return results
    }

    fun regenerateItem(item: GeneratedQuestionItem): GeneratedQuestionItem {
        val random = Random.Default
        return generateSingle(
            kategori = item.template,
            tingkatKesulitan = item.tingkatKesulitan,
            tipeSoal = item.tipeSoal,
            random = random,
            index = System.currentTimeMillis().toInt() % 1000,
        )
    }

    private fun generateSingle(
        kategori: KategoriMathTemplate,
        tingkatKesulitan: TingkatKesulitan,
        tipeSoal: TipeSoal,
        random: Random,
        index: Int,
    ): GeneratedQuestionItem {
        val rawData = when (kategori) {
            KategoriMathTemplate.PENJUMLAHAN -> generatePenjumlahan(tingkatKesulitan, random)
            KategoriMathTemplate.PENGURANGAN -> generatePengurangan(tingkatKesulitan, random)
            KategoriMathTemplate.PERKALIAN -> generatePerkalian(tingkatKesulitan, random)
            KategoriMathTemplate.PEMBAGIAN -> generatePembagian(tingkatKesulitan, random)
            KategoriMathTemplate.OPERASI_CAMPURAN -> generateOperasiCampuran(tingkatKesulitan, random)
            KategoriMathTemplate.PECAHAN_SEDERHANA -> generatePecahan(tingkatKesulitan, random)
        }

        val baseId = "gen-${kategori.name.lowercase()}-${System.currentTimeMillis()}-$index"

        return formatToQuestionType(
            id = baseId,
            kategori = kategori,
            tingkatKesulitan = tingkatKesulitan,
            tipeSoal = tipeSoal,
            rawData = rawData,
            random = random,
        )
    }

    private data class RawMathProblem(
        val questionPrompt: String,
        val numericAnswer: Int? = null,
        val textAnswer: String = numericAnswer?.toString() ?: "",
        val explanation: String,
        val distractorGenerator: () -> List<String>,
        val falseStatementPrompt: Pair<String, String>? = null, // question if false + wrong answer
    )

    // 1. Penjumlahan
    private fun generatePenjumlahan(kesulitan: TingkatKesulitan, random: Random): RawMathProblem {
        return when (kesulitan) {
            TingkatKesulitan.MUDAH -> {
                val a = random.nextInt(70) + 15 // 15..84
                val b = random.nextInt(70) + 12 // 12..81
                val hasil = a + b
                val isStory = random.nextBoolean()
                val prompt = if (isStory) {
                    val nama = listOf("Budi", "Siti", "Edo", "Rani").random(random)
                    val benda = listOf("kelereng", "buku tulis", "stiker kartun", "pensil warna").random(random)
                    "$nama memiliki $a $benda. Ayah membelikan lagi $b $benda. Berapa jumlah seluruh $benda $nama sekarang?"
                } else {
                    "Hasil dari $a + $b adalah..."
                }
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Penjumlahan: $a + $b = $hasil.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Hasil dari $a + $b adalah ${hasil + 10}." to "Pernyataan salah karena $a + $b = $hasil, bukan ${hasil + 10}.",
                )
            }

            TingkatKesulitan.SEDANG -> {
                val a = random.nextInt(400) + 120 // 120..519
                val b = random.nextInt(400) + 150 // 150..549
                val c = if (random.nextBoolean()) random.nextInt(200) + 50 else 0
                val hasil = a + b + c
                val prompt = if (c > 0) {
                    "Sebuah perpustakaan menerima kiriman buku sebanyak $a buku tematik, $b buku cerita, dan $c buku ensiklopedia. Total seluruh buku yang diterima adalah..."
                } else {
                    "Hasil penjumlahan dari $a + $b adalah..."
                }
                val stepExplain = if (c > 0) "$a + $b + $c = ${a + b} + $c = $hasil" else "$a + $b = $hasil"
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Langkah hitung: $stepExplain.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Hasil dari $prompt adalah ${hasil - 10}." to "Pernyataan salah. Perhitungan yang benar: $stepExplain.",
                )
            }

            TingkatKesulitan.SULIT -> {
                val a = random.nextInt(3500) + 1200 // 1200..4699
                val b = random.nextInt(4000) + 1500 // 1500..5499
                val hasil = a + b
                val prompt = "Pada hari Sabtu ada $a pengunjung museum anak, dan pada hari Minggu ada $b pengunjung. Berapakah jumlah total pengunjung museum selama dua hari tersebut?"
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Total pengunjung dihitung dengan menjumlahkan: $a + $b = $hasil orang.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Total pengunjung museum selama dua hari adalah ${hasil + 100} orang." to "Pernyataan salah karena $a + $b = $hasil.",
                )
            }
        }
    }

    // 2. Pengurangan
    private fun generatePengurangan(kesulitan: TingkatKesulitan, random: Random): RawMathProblem {
        return when (kesulitan) {
            TingkatKesulitan.MUDAH -> {
                val a = random.nextInt(60) + 40 // 40..99
                val b = random.nextInt(35) + 10 // 10..44 (always a > b)
                val hasil = a - b
                val prompt = "Hasil dari $a - $b adalah..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Pengurangan bilangan: $a - $b = $hasil.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Hasil pengurangan $a - $b adalah ${hasil + 5}." to "Pernyataan salah karena $a - $b = $hasil.",
                )
            }

            TingkatKesulitan.SEDANG -> {
                val a = random.nextInt(500) + 450 // 450..949
                val b = random.nextInt(350) + 100 // 100..449
                val hasil = a - b
                val prompt = "Paman memanen $a kg buah mangga. Sebanyak $b kg mangga telah terjual di pasar. Sisa buah mangga paman yang belum terjual adalah... kg"
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Sisa mangga = jumlah panen - jumlah terjual = $a kg - $b kg = $hasil kg.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Sisa buah mangga paman adalah ${hasil - 10} kg." to "Pernyataan salah karena $a - $b = $hasil kg.",
                )
            }

            TingkatKesulitan.SULIT -> {
                val a = random.nextInt(5000) + 4000 // 4000..8999
                val b = random.nextInt(3000) + 1200 // 1200..4199
                val hasil = a - b
                val prompt = "Tabungan Dika mula-mula sebesar Rp $a. Dika membeli perlengkapan sekolah seharga Rp $b. Sisa uang tabungan Dika adalah Rp..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Sisa tabungan = Rp $a - Rp $b = Rp $hasil.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Sisa tabungan Dika adalah Rp ${hasil + 200}." to "Pernyataan salah karena $a - $b = $hasil.",
                )
            }
        }
    }

    // 3. Perkalian
    private fun generatePerkalian(kesulitan: TingkatKesulitan, random: Random): RawMathProblem {
        return when (kesulitan) {
            TingkatKesulitan.MUDAH -> {
                val a = random.nextInt(8) + 3 // 3..10
                val b = random.nextInt(8) + 3 // 3..10
                val hasil = a * b
                val prompt = "Ibu menyiapkan $a piring kue. Setiap piring berisi $b buah kue bolu. Jumlah seluruh kue bolu yang disiapkan ibu adalah..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Perkalian sebagai penjumlahan berulang: $a piring x $b kue = $hasil buah kue.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Jumlah seluruh kue bolu adalah ${hasil + a} buah." to "Pernyataan salah karena $a x $b = $hasil.",
                )
            }

            TingkatKesulitan.SEDANG -> {
                val a = random.nextInt(25) + 12 // 12..36
                val b = random.nextInt(7) + 4   // 4..10
                val hasil = a * b
                val prompt = "Hasil perkalian dari $a x $b adalah..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Langkah bersusun: $a x $b = $hasil.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Hasil dari $a x $b adalah ${hasil + 10}." to "Pernyataan salah karena $a x $b = $hasil.",
                )
            }

            TingkatKesulitan.SULIT -> {
                val a = random.nextInt(60) + 25 // 25..84
                val b = random.nextInt(15) + 11 // 11..25
                val hasil = a * b
                val prompt = "Sebuah toko memiliki $a kardus susu kotak. Setiap kardus berisi $b kotak susu. Banyaknya susu kotak di toko tersebut adalah..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Hitung perkalian puluhan: $a x $b = $hasil kotak susu.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Banyaknya susu kotak di toko tersebut adalah ${hasil - 20} kotak." to "Pernyataan salah karena $a x $b = $hasil.",
                )
            }
        }
    }

    // 4. Pembagian (Guaranteed NO division by zero)
    private fun generatePembagian(kesulitan: TingkatKesulitan, random: Random): RawMathProblem {
        return when (kesulitan) {
            TingkatKesulitan.MUDAH -> {
                val b = random.nextInt(7) + 3 // pembagi: 3..9 (bukan nol)
                val hasil = random.nextInt(8) + 3 // 3..10
                val a = b * hasil
                val prompt = "Pak Guru memiliki $a pensil yang dibagikan sama banyak kepada $b kelompok siswa. Setiap kelompok akan mendapatkan... pensil."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Pembagian merata: $a dibagi $b = $a : $b = $hasil pensil per kelompok.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Setiap kelompok mendapatkan ${hasil + 2} pensil." to "Pernyataan salah karena $a : $b = $hasil.",
                )
            }

            TingkatKesulitan.SEDANG -> {
                val b = random.nextInt(10) + 4 // 4..13
                val hasil = random.nextInt(20) + 12 // 12..31
                val a = b * hasil
                val prompt = "Hasil dari $a : $b adalah..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Hitung pembagian: $a dibagi $b menghasilkan tepat $hasil karena $b x $hasil = $a.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Hasil dari $a : $b adalah ${hasil + 3}." to "Pernyataan salah karena $a : $b = $hasil.",
                )
            }

            TingkatKesulitan.SULIT -> {
                val b = random.nextInt(6) + 4 // 4..9 (bukan nol)
                val hasil = random.nextInt(25) + 15 // 15..39
                val sisa = random.nextInt(b - 1) + 1 // sisa 1..(b-1)
                val a = (b * hasil) + sisa
                val prompt = "Sebanyak $a butir telur akan dikemas ke dalam kotak-kotak yang masing-masing memuat $b butir telur. Berapa banyak kotak yang terisi penuh dan berapa butir telur yang tersisa?"
                val textAnswer = "$hasil kotak sisa $sisa butir"
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    textAnswer = textAnswer,
                    explanation = "Pembagian bersisa: $a : $b = $hasil dengan sisa $sisa ($b x $hasil = ${b * hasil}; $a - ${b * hasil} = $sisa).",
                    distractorGenerator = {
                        listOf(
                            "$hasil kotak sisa $sisa butir",
                            "${hasil + 1} kotak tanpa sisa",
                            "${hasil - 1} kotak sisa ${sisa + 1} butir",
                            "$hasil kotak sisa ${(sisa % (b - 1)) + 1} butir",
                        ).distinct().take(4)
                    },
                    falseStatementPrompt = "Kotak yang terisi penuh sebanyak ${hasil + 1} kotak tanpa ada sisa telur." to "Pernyataan salah. Yang benar adalah $hasil kotak penuh dan sisa $sisa butir.",
                )
            }
        }
    }

    // 5. Operasi Campuran (Kabataku)
    private fun generateOperasiCampuran(kesulitan: TingkatKesulitan, random: Random): RawMathProblem {
        return when (kesulitan) {
            TingkatKesulitan.MUDAH -> {
                val a = random.nextInt(50) + 30 // 30..79
                val b = random.nextInt(30) + 15 // 15..44
                val c = random.nextInt(20) + 10 // 10..29
                val hasil = a + b - c
                val prompt = "Hasil dari $a + $b - $c adalah..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Kerjakan berurutan dari kiri ke kanan: ($a + $b) - $c = ${a + b} - $c = $hasil.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Hasil dari $a + $b - $c adalah ${hasil + 10}." to "Pernyataan salah karena urutan hitung menghasilkan $hasil.",
                )
            }

            TingkatKesulitan.SEDANG -> {
                // Rule: perkalian/pembagian didahulukan sebelum tambah/kurang
                val a = random.nextInt(30) + 10 // 10..39
                val b = random.nextInt(7) + 3   // 3..9
                val c = random.nextInt(6) + 2   // 2..7
                val hasil = a + (b * c)
                val prompt = "Hasil dari $a + $b x $c adalah..."
                val wrongIfLeftToRight = (a + b) * c
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Sesuai aturan kabataku, perkalian harus dihitung terlebih dahulu:\n1. Hitung $b x $c = ${b * c}\n2. Lalu jumlahkan $a + ${b * c} = $hasil.",
                    distractorGenerator = {
                        val list = mutableListOf(hasil, wrongIfLeftToRight, hasil + 5, hasil - 5)
                        list.distinct().take(4).map { it.toString() }
                    },
                    falseStatementPrompt = "Hasil dari $a + $b x $c adalah $wrongIfLeftToRight." to "Pernyataan salah karena perkalian harus didahulukan: $b x $c = ${b * c}, lalu $a + ${b * c} = $hasil.",
                )
            }

            TingkatKesulitan.SULIT -> {
                // Tanda kurung
                val a = random.nextInt(20) + 15 // 15..34
                val b = random.nextInt(15) + 10 // 10..24
                val c = random.nextInt(5) + 2   // 2..6
                val d = random.nextInt(20) + 5  // 5..24
                val hasil = ((a + b) * c) - d
                val prompt = "Hasil dari ($a + $b) x $c - $d adalah..."
                RawMathProblem(
                    questionPrompt = prompt,
                    numericAnswer = hasil,
                    explanation = "Langkah pengerjaan:\n1. Selesaikan dalam kurung: $a + $b = ${a + b}\n2. Kalikan dengan $c: ${a + b} x $c = ${(a + b) * c}\n3. Kurangkan dengan $d: ${(a + b) * c} - $d = $hasil.",
                    distractorGenerator = { generateNumericDistractors(hasil, random, 4) },
                    falseStatementPrompt = "Hasil dari ($a + $b) x $c - $d adalah ${hasil + 15}." to "Pernyataan salah. Perhitungan benar bertahap menghasilkan $hasil.",
                )
            }
        }
    }

    // 6. Pecahan Sederhana
    private fun generatePecahan(kesulitan: TingkatKesulitan, random: Random): RawMathProblem {
        return when (kesulitan) {
            TingkatKesulitan.MUDAH -> {
                val pembilang = random.nextInt(3) + 1 // 1..3
                val penyebut = random.nextInt(4) + 4  // 4..7 (pembilang < penyebut)
                val pengali = random.nextInt(3) + 2   // 2..4
                val pembilangSenilai = pembilang * pengali
                val penyebutSenilai = penyebut * pengali

                val prompt = "Pecahan yang senilai dengan $pembilang/$penyebut adalah..."
                val correctText = "$pembilangSenilai/$penyebutSenilai"
                RawMathProblem(
                    questionPrompt = prompt,
                    textAnswer = correctText,
                    explanation = "Pecahan senilai diperoleh dengan mengalikan pembilang dan penyebut dengan angka yang sama ($pengali): ($pembilang x $pengali)/($penyebut x $pengali) = $pembilangSenilai/$penyebutSenilai.",
                    distractorGenerator = {
                        listOf(
                            correctText,
                            "${pembilangSenilai + 1}/$penyebutSenilai",
                            "$pembilangSenilai/${penyebutSenilai + 1}",
                            "${pembilang + 1}/$penyebut",
                        ).distinct().take(4)
                    },
                    falseStatementPrompt = "Pecahan $pembilang/$penyebut senilai dengan ${pembilangSenilai + 1}/$penyebutSenilai." to "Pernyataan salah karena $pembilang/$penyebut senilai dengan $correctText.",
                )
            }

            TingkatKesulitan.SEDANG -> {
                val penyebut = random.nextInt(5) + 6 // 6..10
                val p1 = random.nextInt(penyebut - 3) + 1
                val p2 = random.nextInt(penyebut - p1 - 1) + 1
                val hasilPembilang = p1 + p2
                val prompt = "Hasil penjumlahan pecahan $p1/$penyebut + $p2/$penyebut adalah..."
                val correctText = "$hasilPembilang/$penyebut"
                RawMathProblem(
                    questionPrompt = prompt,
                    textAnswer = correctText,
                    explanation = "Karena penyebutnya sudah sama ($penyebut), cukup jumlahkan pembilangnya: ($p1 + $p2)/$penyebut = $hasilPembilang/$penyebut.",
                    distractorGenerator = {
                        listOf(
                            correctText,
                            "$hasilPembilang/${penyebut * 2}", // common misconception: adding denominators
                            "${hasilPembilang + 1}/$penyebut",
                            "${hasilPembilang - 1}/$penyebut",
                        ).distinct().take(4)
                    },
                    falseStatementPrompt = "Hasil dari $p1/$penyebut + $p2/$penyebut adalah $hasilPembilang/${penyebut * 2}." to "Pernyataan salah karena pada pecahan berpenyebut sama, penyebut tidak ikut dijumlahkan. Yang benar adalah $correctText.",
                )
            }

            TingkatKesulitan.SULIT -> {
                val totalPotong = listOf(6, 8, 10, 12).random(random)
                val adikMakan = random.nextInt(totalPotong / 3) + 1
                val kakakMakan = random.nextInt(totalPotong / 3) + 1
                val sisaPotong = totalPotong - adikMakan - kakakMakan
                val prompt = "Ibu memotong sebuah kue tart menjadi $totalPotong bagian sama besar. Adik memakan $adikMakan potong dan Kakak memakan $kakakMakan potong. Berapakah bagian kue yang masih tersisa?"
                val correctText = "$sisaPotong/$totalPotong"
                RawMathProblem(
                    questionPrompt = prompt,
                    textAnswer = correctText,
                    explanation = "Kue utuh = $totalPotong/$totalPotong.\nKue yang sudah dimakan = $adikMakan/$totalPotong + $kakakMakan/$totalPotong = ${adikMakan + kakakMakan}/$totalPotong.\nSisa kue = $totalPotong/$totalPotong - ${adikMakan + kakakMakan}/$totalPotong = $sisaPotong/$totalPotong.",
                    distractorGenerator = {
                        listOf(
                            correctText,
                            "${adikMakan + kakakMakan}/$totalPotong",
                            "${sisaPotong - 1}/$totalPotong",
                            "${sisaPotong + 1}/$totalPotong",
                        ).distinct().take(4)
                    },
                    falseStatementPrompt = "Bagian kue yang masih tersisa adalah ${adikMakan + kakakMakan}/$totalPotong." to "Pernyataan salah. ${adikMakan + kakakMakan}/$totalPotong adalah kue yang dimakan, sedangkan sisanya adalah $correctText.",
                )
            }
        }
    }

    private fun generateNumericDistractors(correct: Int, random: Random, count: Int): List<String> {
        val options = mutableSetOf(correct)
        val deltas = listOf(1, -1, 10, -10, 2, -2, 5, -5, 100, -100).shuffled(random)
        for (delta in deltas) {
            val candidate = correct + delta
            if (candidate > 0) {
                options.add(candidate)
            }
            if (options.size >= count) break
        }
        var fallback = 1
        while (options.size < count) {
            options.add(correct + (fallback * 3))
            fallback++
        }
        return options.map { it.toString() }
    }

    private fun formatToQuestionType(
        id: String,
        kategori: KategoriMathTemplate,
        tingkatKesulitan: TingkatKesulitan,
        tipeSoal: TipeSoal,
        rawData: RawMathProblem,
        random: Random,
    ): GeneratedQuestionItem {
        return when (tipeSoal) {
            TipeSoal.PILIHAN_GANDA -> {
                val rawDistractors = rawData.distractorGenerator().toMutableList()
                if (!rawDistractors.contains(rawData.textAnswer)) {
                    rawDistractors.add(0, rawData.textAnswer)
                }
                val uniqueOptions = rawDistractors.distinct().take(4).shuffled(random)
                val correctIndex = uniqueOptions.indexOf(rawData.textAnswer).coerceAtLeast(0)

                GeneratedQuestionItem(
                    id = id,
                    template = kategori,
                    tingkatKesulitan = tingkatKesulitan,
                    tipeSoal = TipeSoal.PILIHAN_GANDA,
                    pertanyaan = rawData.questionPrompt,
                    pilihan = uniqueOptions,
                    kunciJawabanIndex = correctIndex,
                    kunciJawabanTeks = rawData.textAnswer,
                    pembahasan = rawData.explanation,
                )
            }

            TipeSoal.BENAR_SALAH -> {
                val shouldBeTrue = random.nextBoolean()
                val falsePrompt = rawData.falseStatementPrompt
                val isTrue = shouldBeTrue || falsePrompt == null

                val statement = if (isTrue) {
                    val basePrompt = rawData.questionPrompt
                        .removeSuffix(" adalah...")
                        .removeSuffix(" adalah... kg")
                        .removeSuffix(" adalah... butir")
                        .removeSuffix(" adalah Rp...")
                    "Hasil dari $basePrompt adalah ${rawData.textAnswer}."
                } else {
                    falsePrompt!!.first
                }

                val explanation = if (isTrue) {
                    "Pernyataan benar. ${rawData.explanation}"
                } else {
                    falsePrompt!!.second
                }

                GeneratedQuestionItem(
                    id = id,
                    template = kategori,
                    tingkatKesulitan = tingkatKesulitan,
                    tipeSoal = TipeSoal.BENAR_SALAH,
                    pertanyaan = statement,
                    pilihan = listOf("Benar", "Salah"),
                    kunciJawabanIndex = if (isTrue) 0 else 1,
                    kunciJawabanTeks = if (isTrue) "Benar" else "Salah",
                    pembahasan = explanation,
                )
            }

            TipeSoal.ISIAN_SINGKAT,
            TipeSoal.URAIAN,
            TipeSoal.PILIHAN_GANDA_KOMPLEKS,
            -> {
                GeneratedQuestionItem(
                    id = id,
                    template = kategori,
                    tingkatKesulitan = tingkatKesulitan,
                    tipeSoal = TipeSoal.ISIAN_SINGKAT,
                    pertanyaan = rawData.questionPrompt,
                    pilihan = emptyList(),
                    kunciJawabanIndex = 0,
                    kunciJawabanTeks = rawData.textAnswer,
                    pembahasan = rawData.explanation,
                )
            }
        }
    }
}
