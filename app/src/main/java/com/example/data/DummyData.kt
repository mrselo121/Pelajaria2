package com.example.data

import com.example.model.AkunGuruMapel
import com.example.model.AnakTk
import com.example.model.BankSoalItem
import com.example.model.CatatanPerkembanganTk
import com.example.model.DokumentasiKegiatanTk
import com.example.model.GuruTk
import com.example.model.HasilKuis
import com.example.model.KategoriPerkembanganTk
import com.example.model.KehadiranTk
import com.example.model.Kelas
import com.example.model.KelasTk
import com.example.model.MateriTugas
import com.example.model.Murid
import com.example.model.PengumumanTk
import com.example.model.PenugasanGuruMapel
import com.example.model.PeranPenggunaSekolah
import com.example.model.RoleTk
import com.example.model.SlideMateri
import com.example.model.Soal
import com.example.model.StatusBacaMateri
import com.example.model.StatusPenugasan
import com.example.model.TemaSlide
import com.example.model.TingkatKesulitan
import com.example.model.TipeSoal

object DummyData {

    val kelasUtama = Kelas(
        id = "kelas-4b",
        nama = "Kelas 4B",
        kodeKelas = "PLJ829",
        jumlahMurid = 5,
        waliKelas = "Ibu Sari Wulandari, S.Pd.",
    )

    val kelasSekolahList = listOf(
        kelasUtama,
        Kelas(
            id = "kelas-5a",
            nama = "Kelas 5A",
            kodeKelas = "PLJ5A314",
            jumlahMurid = 26,
            waliKelas = "Bapak Hendra Kusuma, S.Pd.",
        ),
    )

    val akunGuruMapelDefault = AkunGuruMapel(
        id = "guru-mapel-1",
        nama = "Pak Andi Wijaya, S.Pd.",
        email = "andi.wijaya@pelajaria.sch.id",
        nip = "198904122015031002",
    )

    val akunGuruMapel2 = AkunGuruMapel(
        id = "guru-mapel-2",
        nama = "Ibu Dewi Lestari, S.Pd.",
        email = "dewi.lestari@pelajaria.sch.id",
        nip = "199107192018032005",
    )

    val daftarGuruMapelAwal = listOf(
        akunGuruMapelDefault,
        akunGuruMapel2,
    )

    val penugasanGuruMapelAwal = listOf(
        PenugasanGuruMapel(
            id = "tugas-gm-1",
            guruId = "guru-mapel-1",
            kelasId = "kelas-4b",
            mapelDiampu = listOf("IPA"),
            status = StatusPenugasan.DISETUJUI,
            tanggalPengajuan = "Disetujui • Semester Genap",
        ),
        PenugasanGuruMapel(
            id = "tugas-gm-2",
            guruId = "guru-mapel-2",
            kelasId = "kelas-4b",
            mapelDiampu = listOf("Matematika"),
            status = StatusPenugasan.DISETUJUI,
            tanggalPengajuan = "Disetujui • Semester Genap",
        ),
    )

    val daftarMurid = listOf(
        Murid(
            id = "murid-1",
            nama = "Budi",
            namaLengkap = "Budi Santoso",
            kodeOrtu = "ORTU-4821",
            avatarColorIndex = 0,
            nis = "20240101",
            password = "budi123",
        ),
        Murid(
            id = "murid-2",
            nama = "Siti",
            namaLengkap = "Siti Aminah",
            kodeOrtu = "ORTU-3104",
            avatarColorIndex = 1,
            nis = "20240102",
            password = "siti123",
        ),
        Murid(
            id = "murid-3",
            nama = "Andi",
            namaLengkap = "Andi Pratama",
            kodeOrtu = "ORTU-5590",
            avatarColorIndex = 2,
            nis = "20240103",
            password = "andi123",
        ),
        Murid(
            id = "murid-4",
            nama = "Rina",
            namaLengkap = "Rina Kartika",
            kodeOrtu = "ORTU-7218",
            avatarColorIndex = 3,
            nis = "20240104",
            password = "rina123",
        ),
        Murid(
            id = "murid-5",
            nama = "Dika",
            namaLengkap = "Dika Permana",
            kodeOrtu = "ORTU-6042",
            avatarColorIndex = 4,
            nis = "20240105",
            password = "dika123",
        ),
    )

    val daftarMateriAwal = listOf(
        MateriTugas(
            id = "materi-ipa-1",
            kelasId = "kelas-4b",
            mapel = "IPA",
            judul = "Bagian Tumbuhan dan Fungsinya",
            pengantar = "Setiap bagian tumbuhan memiliki tugas penting supaya tumbuhan bisa tumbuh sehat, berdiri kokoh, dan menghasilkan buah serta biji baru.",
            ringkasanPoin = listOf(
                "Akar menyerap air dan zat hara dari dalam tanah sekaligus menguatkan berdirinya tumbuhan.",
                "Batang menyalurkan air dari akar ke daun dan menopang ranting, daun, serta bunga.",
                "Daun berfungsi sebagai tempat memasak makanan (fotosintesis) karena memiliki zat hijau daun atau klorofil.",
                "Bunga adalah alat perkembangbiakan tumbuhan yang nantinya bisa berkembang menjadi buah dan biji.",
                "Buah melindungi biji di dalamnya dan menjadi cadangan makanan bagi tumbuhan.",
            ),
            catatanGuru = "Baca setiap slide pelan-pelan ya! Coba perhatikan juga tanaman yang ada di halaman rumahmu sebelum mulai latihan.",
            tanggalTerbit = "Hari ini • 08:15",
            publishedAtMillis = 1732806000000L,
            pembuatId = "guru-mapel-1",
            namaPembuat = "Pak Andi Wijaya, S.Pd.",
            temaSlide = TemaSlide.NATURE,
            daftarSlide = listOf(
                SlideMateri(
                    id = "ipa-1-sl-1",
                    urutan = 1,
                    judulSlide = "Bagian Tumbuhan dan Fungsinya",
                    isiSlide = "Mengenal akar, batang, daun, bunga, dan buah beserta perannya bagi kehidupan tumbuhan.",
                    gambarResKey = "tumbuhan",
                    adalahSampul = true,
                ),
                SlideMateri(
                    id = "ipa-1-sl-2",
                    urutan = 2,
                    judulSlide = "Mengapa Tumbuhan Punya Bagian Berbeda?",
                    isiSlide = "Setiap bagian tumbuhan memiliki tugas penting supaya tumbuhan bisa tumbuh sehat, berdiri kokoh, dan menghasilkan buah serta biji baru.",
                ),
                SlideMateri(
                    id = "ipa-1-sl-3",
                    urutan = 3,
                    judulSlide = "Akar dan Batang",
                    isiSlide = "Akar menyerap air dan zat hara dari dalam tanah sekaligus menguatkan berdirinya tumbuhan.\n\nBatang menyalurkan air dari akar ke daun dan menopang ranting, daun, serta bunga.",
                    gambarResKey = "tumbuhan",
                ),
                SlideMateri(
                    id = "ipa-1-sl-4",
                    urutan = 4,
                    judulSlide = "Daun, Bunga, dan Buah",
                    isiSlide = "Daun memasak makanan (fotosintesis) dengan bantuan klorofil.\n\nBunga menjadi alat perkembangbiakan, sedangkan buah melindungi biji dan menjadi cadangan makanan.",
                ),
                SlideMateri(
                    id = "ipa-1-sl-5",
                    urutan = 5,
                    judulSlide = "Kesimpulan",
                    isiSlide = "Akar, batang, daun, bunga, dan buah bekerja sama menjaga tumbuhan tetap hidup dan berkembang biak.",
                ),
            ),
            daftarSoal = listOf(
                Soal(
                    id = "ipa-1-s1",
                    pertanyaan = "Bagian tumbuhan yang bertugas menyerap air dan mineral dari dalam tanah adalah...",
                    pilihan = listOf("Daun", "Akar", "Bunga", "Buah"),
                    kunciJawabanIndex = 1,
                    pembahasan = "Akar berada di dalam tanah dan berfungsi menyerap air serta zat hara agar tumbuhan bisa tumbuh subur.",
                ),
                Soal(
                    id = "ipa-1-s2",
                    pertanyaan = "Proses memasak makanan pada tumbuhan paling banyak terjadi di bagian...",
                    pilihan = listOf("Batang", "Akar", "Daun", "Biji"),
                    kunciJawabanIndex = 2,
                    pembahasan = "Daun mengandung klorofil (zat hijau daun) yang menangkap cahaya matahari untuk membuat makanan.",
                ),
                Soal(
                    id = "ipa-1-s3",
                    pertanyaan = "Bagian tumbuhan yang menjadi tempat berlangsungnya perkembangbiakan adalah...",
                    pilihan = listOf("Bunga", "Akar", "Batang", "Kulit kayu"),
                    kunciJawabanIndex = 0,
                    pembahasan = "Bunga memiliki benang sari dan putik untuk penyerbukan sehingga tumbuhan bisa menghasilkan biji baru.",
                ),
                Soal(
                    id = "ipa-1-s4",
                    pertanyaan = "Mengapa batang sangat penting bagi tumbuhan?",
                    pilihan = listOf(
                        "Karena menghasilkan oksigen di malam hari",
                        "Karena menyalurkan air dari akar ke daun dan menopang tumbuhan",
                        "Karena menjadi tempat tumbuhnya akar baru saja",
                        "Karena hanya berfungsi sebagai hiasan",
                    ),
                    kunciJawabanIndex = 1,
                    pembahasan = "Batang berperan sebagai jalur transportasi air dan makanan, sekaligus menopang daun dan bunga.",
                ),
                Soal(
                    id = "ipa-1-s5",
                    pertanyaan = "Bagian buah yang dapat ditanam kembali menjadi tumbuhan baru adalah...",
                    pilihan = listOf("Daging buah", "Kulit buah", "Biji", "Tangkai"),
                    kunciJawabanIndex = 2,
                    pembahasan = "Di dalam buah terdapat biji yang merupakan calon tumbuhan baru jika ditanam di tanah.",
                ),
            ),
        ),
        MateriTugas(
            id = "materi-ipa-bacaan-1",
            kelasId = "kelas-4b",
            mapel = "IPA",
            judul = "Perubahan Wujud Benda di Sekitar Kita",
            pengantar = "Benda di sekitar kita bisa berubah wujud dari padat, cair, hingga gas ketika terkena panas atau dingin.",
            ringkasanPoin = listOf(
                "Mencair adalah perubahan benda padat menjadi cair karena panas, misalnya es batu yang meleleh di ruang terbuka.",
                "Membeku adalah perubahan benda cair menjadi padat karena dingin, contohnya air yang dimasukkan ke freezer menjadi es.",
                "Menguap adalah perubahan benda cair menjadi gas, seperti air yang mendidih atau pakaian basah yang mengering di bawah matahari.",
                "Mengembun adalah perubahan gas menjadi cair, tampak pada titik-titik air di luar gelas berisi es.",
            ),
            catatanGuru = "Ini adalah materi bacaan untuk memperkaya pemahamanmu. Tidak ada kuis untuk topik ini—cukup baca dengan saksama ya!",
            tanggalTerbit = "Hari ini • 09:00",
            publishedAtMillis = 1732809600000L,
            pembuatId = "wali-kelas-4b",
            namaPembuat = "Ibu Sari Wulandari, S.Pd.",
            temaSlide = TemaSlide.NATURE,
            daftarSlide = listOf(
                SlideMateri(
                    id = "ipa-b-sl-1",
                    urutan = 1,
                    judulSlide = "Perubahan Wujud Benda di Sekitar Kita",
                    isiSlide = "Mengamati bagaimana benda padat, cair, dan gas dapat berubah wujud saat terkena panas atau dingin.",
                    adalahSampul = true,
                ),
                SlideMateri(
                    id = "ipa-b-sl-2",
                    urutan = 2,
                    judulSlide = "Mencair dan Membeku",
                    isiSlide = "Mencair adalah perubahan benda padat menjadi cair karena panas, misalnya es batu yang meleleh.\n\nMembeku adalah perubahan benda cair menjadi padat karena dingin, contohnya air menjadi es di freezer.",
                ),
                SlideMateri(
                    id = "ipa-b-sl-3",
                    urutan = 3,
                    judulSlide = "Menguap dan Mengembun",
                    isiSlide = "Menguap terjadi saat air berubah menjadi gas, seperti pakaian basah yang mengering di bawah matahari.\n\nMengembun adalah perubahan gas menjadi cair, tampak pada titik air di luar gelas dingin.",
                ),
                SlideMateri(
                    id = "ipa-b-sl-4",
                    urutan = 4,
                    judulSlide = "Kesimpulan",
                    isiSlide = "Suhu panas dan dingin di sekitar kita membuat benda dapat berubah wujud tanpa mengubah jenis zatnya.",
                ),
            ),
            daftarSoal = emptyList(),
        ),
        MateriTugas(
            id = "materi-mtk-1",
            kelasId = "kelas-4b",
            mapel = "Matematika",
            judul = "Pecahan Senilai dan Perbandingan",
            pengantar = "Pecahan membantu kita membagi benda secara adil, misalnya memotong kue atau pizza menjadi beberapa bagian yang sama besar.",
            ringkasanPoin = listOf(
                "Pada pecahan a/b, angka atas (a) disebut pembilang dan angka bawah (b) disebut penyebut.",
                "Pecahan senilai adalah dua pecahan yang nilainya sama besar walaupun angkanya berbeda, contohnya 1/2 = 2/4 = 3/6.",
                "Untuk mencari pecahan senilai, kalikan atau bagilah pembilang dan penyebut dengan angka yang sama (bukan nol).",
                "Jika penyebutnya sudah sama, pecahan dengan pembilang lebih besar berarti nilainya lebih besar.",
            ),
            catatanGuru = "Tips Ibu Dewi: bayangkan pecahan seperti potongan pizza agar lebih mudah membandingkan besarnya!",
            tanggalTerbit = "Kemarin • 10:00",
            publishedAtMillis = 1732723200000L,
            pembuatId = "guru-mapel-2",
            namaPembuat = "Ibu Dewi Lestari, S.Pd.",
            temaSlide = TemaSlide.MODERN,
            daftarSlide = listOf(
                SlideMateri(
                    id = "mtk-1-sl-1",
                    urutan = 1,
                    judulSlide = "Pecahan Senilai dan Perbandingan",
                    isiSlide = "Belajar mengenal pembilang, penyebut, serta cara membandingkan dua pecahan dengan mudah.",
                    adalahSampul = true,
                ),
                SlideMateri(
                    id = "mtk-1-sl-2",
                    urutan = 2,
                    judulSlide = "Mengenal Pembilang dan Penyebut",
                    isiSlide = "Pada pecahan a/b, angka atas (a) disebut pembilang dan angka bawah (b) disebut penyebut.\n\nPecahan membantu kita membagi benda secara adil menjadi beberapa bagian sama besar.",
                ),
                SlideMateri(
                    id = "mtk-1-sl-3",
                    urutan = 3,
                    judulSlide = "Apa Itu Pecahan Senilai?",
                    isiSlide = "Pecahan senilai adalah dua pecahan yang nilainya sama besar walaupun angkanya berbeda, contohnya 1/2 = 2/4 = 3/6.\n\nCaranya: kalikan atau bagi pembilang dan penyebut dengan angka yang sama.",
                ),
                SlideMateri(
                    id = "mtk-1-sl-4",
                    urutan = 4,
                    judulSlide = "Membandingkan Pecahan",
                    isiSlide = "Jika penyebutnya sudah sama, pecahan dengan pembilang lebih besar berarti nilainya lebih besar. Contoh: 5/7 lebih besar dari 2/7.",
                ),
            ),
            daftarSoal = listOf(
                Soal(
                    id = "mtk-1-s1",
                    pertanyaan = "Pecahan yang senilai dengan 1/2 adalah...",
                    pilihan = listOf("2/3", "2/4", "3/5", "1/4"),
                    kunciJawabanIndex = 1,
                    pembahasan = "Jika pembilang dan penyebut pada 1/2 dikalikan 2, hasilnya adalah (1×2)/(2×2) = 2/4.",
                ),
                Soal(
                    id = "mtk-1-s2",
                    pertanyaan = "Pada pecahan 3/8, angka 8 disebut sebagai...",
                    pilihan = listOf("Pembilang", "Penyebut", "Hasil bagi", "Faktor"),
                    kunciJawabanIndex = 1,
                    pembahasan = "Angka yang berada di bawah garis pecahan disebut penyebut, yang menunjukkan jumlah seluruh bagian.",
                ),
                Soal(
                    id = "mtk-1-s3",
                    pertanyaan = "Manakah pecahan yang nilainya paling besar?",
                    pilihan = listOf("2/7", "5/7", "3/7", "1/7"),
                    kunciJawabanIndex = 1,
                    pembahasan = "Karena semua penyebutnya sama (7), kita cukup melihat pembilang terbesar, yaitu 5 pada 5/7.",
                ),
                Soal(
                    id = "mtk-1-s4",
                    pertanyaan = "Bentuk paling sederhana dari pecahan 4/8 adalah...",
                    pilihan = listOf("1/2", "2/3", "1/4", "3/4"),
                    kunciJawabanIndex = 0,
                    pembahasan = "Bagi pembilang dan penyebut dengan 4: 4÷4 = 1 dan 8÷4 = 2, sehingga menjadi 1/2.",
                ),
            ),
        ),
        MateriTugas(
            id = "materi-bindo-1",
            kelasId = "kelas-4b",
            mapel = "Bahasa Indonesia",
            judul = "Menemukan Gagasan Pokok Paragraf",
            pengantar = "Setiap paragraf dalam cerita atau artikel memiliki satu ide utama. Menemukan gagasan pokok membuat kita cepat memahami isi bacaan.",
            ringkasanPoin = listOf(
                "Gagasan pokok adalah inti pembahasan utama yang dibicarakan dalam sebuah paragraf.",
                "Gagasan pendukung adalah kalimat tambahan yang menjelaskan atau memberi contoh dari gagasan pokok.",
                "Gagasan pokok biasanya terdapat di kalimat utama (sering berada di awal atau akhir paragraf).",
                "Cara mudah mencarinya: baca seluruh paragraf dengan saksama lalu tanyakan 'Paragraf ini sedang membahas apa?'",
            ),
            catatanGuru = "Cari dulu kalimat utamanya, maka gagasan pokoknya pasti langsung ketemu!",
            tanggalTerbit = "2 hari lalu • 09:30",
            publishedAtMillis = 1732636800000L,
            pembuatId = "wali-kelas-4b",
            namaPembuat = "Ibu Sari Wulandari, S.Pd.",
            temaSlide = TemaSlide.PLAYFUL,
            daftarSlide = listOf(
                SlideMateri(
                    id = "bindo-1-sl-1",
                    urutan = 1,
                    judulSlide = "Menemukan Gagasan Pokok Paragraf",
                    isiSlide = "Panduan seru menemukan ide utama dalam setiap cerita dan bacaan!",
                    gambarResKey = "belajar",
                    adalahSampul = true,
                ),
                SlideMateri(
                    id = "bindo-1-sl-2",
                    urutan = 2,
                    judulSlide = "Gagasan Pokok vs Pendukung",
                    isiSlide = "Gagasan pokok adalah inti pembahasan utama yang dibicarakan dalam sebuah paragraf.\n\nGagasan pendukung adalah kalimat tambahan yang menjelaskan atau memberi contoh.",
                ),
                SlideMateri(
                    id = "bindo-1-sl-3",
                    urutan = 3,
                    judulSlide = "Di Mana Letaknya?",
                    isiSlide = "Gagasan pokok biasanya ada pada kalimat utama, yang sering berada di awal atau di akhir paragraf.",
                ),
                SlideMateri(
                    id = "bindo-1-sl-4",
                    urutan = 4,
                    judulSlide = "Tips Cepat Membaca",
                    isiSlide = "Baca seluruh paragraf dengan saksama, lalu tanyakan pada dirimu: 'Paragraf ini sedang membahas apa?'",
                ),
            ),
            daftarSoal = listOf(
                Soal(
                    id = "bindo-1-s1",
                    pertanyaan = "Ide utama yang dibahas dalam sebuah paragraf disebut...",
                    pilihan = listOf("Kalimat tanya", "Gagasan pokok", "Kata baku", "Judul cerita"),
                    kunciJawabanIndex = 1,
                    pembahasan = "Gagasan pokok adalah inti atau ide utama yang menjadi dasar pengembangan sebuah paragraf.",
                ),
                Soal(
                    id = "bindo-1-s2",
                    pertanyaan = "Kalimat yang fungsinya menjelaskan gagasan pokok disebut...",
                    pilihan = listOf("Gagasan pendukung", "Paragraf baru", "Tanda baca", "Tokoh utama"),
                    kunciJawabanIndex = 0,
                    pembahasan = "Gagasan pendukung memberikan uraian, rincian, atau contoh agar gagasan pokok lebih jelas.",
                ),
                Soal(
                    id = "bindo-1-s3",
                    pertanyaan = "Di mana letak kalimat utama pada umumnya dalam sebuah paragraf?",
                    pilihan = listOf(
                        "Selalu di kata terakhir",
                        "Di awal atau di akhir paragraf",
                        "Hanya di tengah-tengah kata",
                        "Di luar paragraf",
                    ),
                    kunciJawabanIndex = 1,
                    pembahasan = "Kalimat utama paling sering ditemukan di awal paragraf (deduktif) atau di akhir paragraf (induktif).",
                ),
                Soal(
                    id = "bindo-1-s4",
                    pertanyaan = "Langkah pertama untuk menemukan gagasan pokok adalah...",
                    pilihan = listOf(
                        "Menghitung jumlah huruf",
                        "Membaca paragraf dengan cermat dari awal hingga akhir",
                        "Langsung menebak judulnya",
                        "Melewati kalimat pertama",
                    ),
                    kunciJawabanIndex = 1,
                    pembahasan = "Membaca seluruh paragraf dengan cermat membantu kita memahami topik inti yang sedang dibahas.",
                ),
            ),
        ),
        MateriTugas(
            id = "materi-ips-1",
            kelasId = "kelas-4b",
            mapel = "IPS",
            judul = "Keragaman Budaya Nusantara",
            pengantar = "Indonesia memiliki ribuan pulau dengan beragam suku bangsa, bahasa daerah, rumah adat, dan tarian tradisional yang indah.",
            ringkasanPoin = listOf(
                "Semboyan bangsa Indonesia adalah Bhinneka Tunggal Ika yang artinya berbeda-beda tetapi tetap satu jua.",
                "Contoh rumah adat di Indonesia antara lain Rumah Gadang (Sumatera Barat) dan Rumah Tongkonan (Sulawesi Selatan).",
                "Alat musik tradisional seperti Angklung berasal dari Jawa Barat dan Gamelan populer di Jawa serta Bali.",
                "Sikap saling menghormati antarbudaya membuat persatuan bangsa semakin kuat dan damai.",
            ),
            catatanGuru = "Bangga dengan budaya daerah kita dan selalu hormati budaya teman-teman dari daerah lain ya!",
            tanggalTerbit = "3 hari lalu • 11:10",
            publishedAtMillis = 1732550400000L,
            pembuatId = "wali-kelas-4b",
            namaPembuat = "Ibu Sari Wulandari, S.Pd.",
            temaSlide = TemaSlide.CLASSIC,
            daftarSlide = listOf(
                SlideMateri(
                    id = "ips-1-sl-1",
                    urutan = 1,
                    judulSlide = "Keragaman Budaya Nusantara",
                    isiSlide = "Mengenal semboyan Bhinneka Tunggal Ika, rumah adat, dan alat musik tradisional Indonesia.",
                    adalahSampul = true,
                ),
                SlideMateri(
                    id = "ips-1-sl-2",
                    urutan = 2,
                    judulSlide = "Bhinneka Tunggal Ika",
                    isiSlide = "Indonesia memiliki ribuan pulau dengan beragam suku bangsa, bahasa daerah, rumah adat, dan tarian tradisional.\n\nSemboyan bangsa kita adalah Bhinneka Tunggal Ika: berbeda-beda tetapi tetap satu jua.",
                ),
                SlideMateri(
                    id = "ips-1-sl-3",
                    urutan = 3,
                    judulSlide = "Rumah Adat & Alat Musik",
                    isiSlide = "Contoh rumah adat antara lain Rumah Gadang (Sumatera Barat) dan Rumah Tongkonan (Sulawesi Selatan).\n\nAlat musik tradisional seperti Angklung berasal dari Jawa Barat dan Gamelan populer di Jawa serta Bali.",
                ),
                SlideMateri(
                    id = "ips-1-sl-4",
                    urutan = 4,
                    judulSlide = "Sikap Saling Menghormati",
                    isiSlide = "Sikap saling menghormati dan bangga antarbudaya membuat persatuan bangsa semakin kuat dan damai.",
                ),
            ),
            daftarSoal = listOf(
                Soal(
                    id = "ips-1-s1",
                    pertanyaan = "Arti dari semboyan Bhinneka Tunggal Ika adalah...",
                    pilihan = listOf(
                        "Bersatu kita teguh",
                        "Berbeda-beda tetapi tetap satu jua",
                        "Satu nusa satu bahasa",
                        "Maju terus pantang mundur",
                    ),
                    kunciJawabanIndex = 1,
                    pembahasan = "Bhinneka Tunggal Ika berarti walaupun kita memiliki banyak perbedaan suku dan budaya, kita tetap satu bangsa Indonesia.",
                ),
                Soal(
                    id = "ips-1-s2",
                    pertanyaan = "Alat musik tradisional Angklung yang terbuat dari bambu berasal dari provinsi...",
                    pilihan = listOf("Jawa Barat", "Bali", "Papua", "Aceh"),
                    kunciJawabanIndex = 0,
                    pembahasan = "Angklung adalah alat musik bambu khas masyarakat Sunda di Jawa Barat yang dimainkan dengan cara digoyangkan.",
                ),
                Soal(
                    id = "ips-1-s3",
                    pertanyaan = "Rumah Gadang dengan atap berbentuk tanduk kerbau merupakan rumah adat dari...",
                    pilihan = listOf("Sumatera Barat", "Kalimantan Timur", "Jawa Tengah", "Maluku"),
                    kunciJawabanIndex = 0,
                    pembahasan = "Rumah Gadang adalah rumah adat suku Minangkabau yang berasal dari Provinsi Sumatera Barat.",
                ),
                Soal(
                    id = "ips-1-s4",
                    pertanyaan = "Sikap terbaik ketika melihat pertunjukan tarian adat dari daerah lain adalah...",
                    pilihan = listOf(
                        "Menghargai dan ikut bangga",
                        "Mengabaikannya saja",
                        "Mengejek gerakannya",
                        "Membandingkan secara negatif",
                    ),
                    kunciJawabanIndex = 0,
                    pembahasan = "Menghargai budaya daerah lain menjaga kerukunan dan memperkaya pengetahuan kita tentang Indonesia.",
                ),
            ),
        ),
        MateriTugas(
            id = "materi-ips-bacaan-1",
            kelasId = "kelas-4b",
            mapel = "IPS",
            judul = "Mengenal Pahlawan Nasional Indonesia",
            pengantar = "Para pahlawan berjuang dengan tulus demi kemerdekaan dan kemajuan bangsa Indonesia.",
            ringkasanPoin = listOf(
                "Ki Hajar Dewantara dikenal sebagai Bapak Pendidikan Nasional dan pendiri Taman Siswa.",
                "R.A. Kartini memperjuangkan hak pendidikan bagi kaum perempuan di Indonesia.",
                "Jenderal Soedirman memimpin perjuangan mempertahankan kemerdekaan dengan semangat pantang menyerah.",
            ),
            catatanGuru = "Materi pengayaan membaca. Kenali kisah inspiratif para pahlawan bangsa kita!",
            tanggalTerbit = "4 hari lalu • 10:15",
            publishedAtMillis = 1732464000000L,
            pembuatId = "wali-kelas-4b",
            namaPembuat = "Ibu Sari Wulandari, S.Pd.",
            temaSlide = TemaSlide.CLASSIC,
            daftarSlide = listOf(
                SlideMateri(
                    id = "ips-b-sl-1",
                    urutan = 1,
                    judulSlide = "Mengenal Pahlawan Nasional Indonesia",
                    isiSlide = "Meneladani perjuangan tokoh-tokoh besar bagi kemerdekaan dan pendidikan Indonesia.",
                    adalahSampul = true,
                ),
                SlideMateri(
                    id = "ips-b-sl-2",
                    urutan = 2,
                    judulSlide = "Ki Hajar Dewantara",
                    isiSlide = "Ki Hajar Dewantara dikenal sebagai Bapak Pendidikan Nasional dan pendiri perguruan Taman Siswa agar anak Indonesia dapat belajar.",
                ),
                SlideMateri(
                    id = "ips-b-sl-3",
                    urutan = 3,
                    judulSlide = "R.A. Kartini & Jenderal Soedirman",
                    isiSlide = "R.A. Kartini memperjuangkan hak pendidikan bagi kaum perempuan di Indonesia.\n\nJenderal Soedirman memimpin perjuangan mempertahankan kemerdekaan dengan semangat pantang menyerah.",
                ),
            ),
            daftarSoal = emptyList(),
        ),
        // Materi kelas 5A untuk simulasi Guru Mapel multi-kelas
        MateriTugas(
            id = "materi-5a-ipa-1",
            kelasId = "kelas-5a",
            mapel = "IPA",
            judul = "Sistem Pernapasan Manusia",
            pengantar = "Manusia bernapas untuk menghirup oksigen dan mengeluarkan karbon dioksida agar tubuh tetap berenergi.",
            ringkasanPoin = listOf(
                "Udara masuk melalui hidung, lalu disaring oleh rambut hidung dan dihangatkan.",
                "Tenggorokan (trakea) menjadi saluran udara menuju paru-paru.",
                "Di dalam paru-paru terdapat alveolus tempat pertukaran oksigen dan karbon dioksida.",
            ),
            catatanGuru = "Jaga kesehatan paru-paru dengan rutin berolahraga dan menghirup udara bersih.",
            tanggalTerbit = "Kemarin • 08:45",
            publishedAtMillis = 1732720000000L,
            pembuatId = "guru-mapel-1",
            namaPembuat = "Pak Andi Wijaya, S.Pd.",
            temaSlide = TemaSlide.NATURE,
            daftarSlide = listOf(
                SlideMateri(
                    id = "5a-ipa-sl-1",
                    urutan = 1,
                    judulSlide = "Sistem Pernapasan Manusia",
                    isiSlide = "Memahami perjalanan udara dari hidung hingga ke paru-paru.",
                    adalahSampul = true,
                ),
                SlideMateri(
                    id = "5a-ipa-sl-2",
                    urutan = 2,
                    judulSlide = "Hidung dan Tenggorokan",
                    isiSlide = "Udara masuk melalui hidung, disaring oleh rambut hidung, lalu mengalir melalui tenggorokan (trakea) menuju paru-paru.",
                ),
                SlideMateri(
                    id = "5a-ipa-sl-3",
                    urutan = 3,
                    judulSlide = "Alveolus di Paru-Paru",
                    isiSlide = "Di dalam paru-paru terdapat alveolus sebagai tempat pertukaran gas oksigen dan karbon dioksida.",
                ),
            ),
            daftarSoal = listOf(
                Soal(
                    id = "5a-ipa-s1",
                    pertanyaan = "Tempat pertukaran gas oksigen dan karbon dioksida di dalam paru-paru disebut...",
                    pilihan = listOf("Hidung", "Alveolus", "Kerongkongan", "Jantung"),
                    kunciJawabanIndex = 1,
                    pembahasan = "Alveolus adalah kantung udara kecil di paru-paru tempat pertukaran oksigen dengan karbon dioksida.",
                ),
                Soal(
                    id = "5a-ipa-s2",
                    pertanyaan = "Fungsi rambut halus di dalam rongga hidung adalah...",
                    pilihan = listOf(
                        "Menyaring debu dan kotoran yang masuk bersama udara",
                        "Menghasilkan suara saat berbicara",
                        "Mencerna makanan",
                        "Mengalirkan darah",
                    ),
                    kunciJawabanIndex = 0,
                    pembahasan = "Rambut hidung dan selaput lendir membantu menyaring kotoran agar udara yang masuk ke paru-paru lebih bersih.",
                ),
            ),
        ),
    )

    val hasilKuisAwal = listOf(
        HasilKuis(
            id = "hk-1",
            muridId = "murid-1",
            materiId = "materi-mtk-1",
            skor = 90,
            waktuSelesai = "Kemarin • 16:20",
        ),
        HasilKuis(
            id = "hk-2",
            muridId = "murid-1",
            materiId = "materi-ips-1",
            skor = 85,
            waktuSelesai = "2 hari lalu • 19:05",
        ),
        HasilKuis(
            id = "hk-3",
            muridId = "murid-2",
            materiId = "materi-ipa-1",
            skor = 95,
            waktuSelesai = "Hari ini • 09:40",
        ),
        HasilKuis(
            id = "hk-4",
            muridId = "murid-2",
            materiId = "materi-mtk-1",
            skor = 100,
            waktuSelesai = "Kemarin • 15:10",
        ),
        HasilKuis(
            id = "hk-5",
            muridId = "murid-2",
            materiId = "materi-bindo-1",
            skor = 90,
            waktuSelesai = "2 hari lalu • 14:30",
        ),
        HasilKuis(
            id = "hk-6",
            muridId = "murid-3",
            materiId = "materi-ipa-1",
            skor = 80,
            waktuSelesai = "Hari ini • 10:15",
        ),
        HasilKuis(
            id = "hk-7",
            muridId = "murid-3",
            materiId = "materi-ips-1",
            skor = 75,
            waktuSelesai = "2 hari lalu • 17:40",
        ),
        HasilKuis(
            id = "hk-8",
            muridId = "murid-4",
            materiId = "materi-ipa-1",
            skor = 90,
            waktuSelesai = "Hari ini • 11:00",
        ),
        HasilKuis(
            id = "hk-9",
            muridId = "murid-4",
            materiId = "materi-mtk-1",
            skor = 85,
            waktuSelesai = "Kemarin • 18:10",
        ),
        HasilKuis(
            id = "hk-10",
            muridId = "murid-4",
            materiId = "materi-ips-1",
            skor = 95,
            waktuSelesai = "2 hari lalu • 16:55",
        ),
        HasilKuis(
            id = "hk-11",
            muridId = "murid-5",
            materiId = "materi-bindo-1",
            skor = 80,
            waktuSelesai = "Kemarin • 20:00",
        ),
    )

    val statusBacaAwal = listOf(
        StatusBacaMateri(
            id = "sb-murid-1-materi-mtk-1",
            muridId = "murid-1",
            materiId = "materi-mtk-1",
            sudahDibaca = true,
            waktuDibaca = "Kemarin • 16:05",
        ),
        StatusBacaMateri(
            id = "sb-murid-1-materi-ips-1",
            muridId = "murid-1",
            materiId = "materi-ips-1",
            sudahDibaca = true,
            waktuDibaca = "2 hari lalu • 18:50",
        ),
        StatusBacaMateri(
            id = "sb-murid-2-materi-ipa-1",
            muridId = "murid-2",
            materiId = "materi-ipa-1",
            sudahDibaca = true,
            waktuDibaca = "Hari ini • 09:20",
        ),
        StatusBacaMateri(
            id = "sb-murid-2-materi-ipa-bacaan-1",
            muridId = "murid-2",
            materiId = "materi-ipa-bacaan-1",
            sudahDibaca = true,
            waktuDibaca = "Hari ini • 09:45",
        ),
        StatusBacaMateri(
            id = "sb-murid-2-materi-mtk-1",
            muridId = "murid-2",
            materiId = "materi-mtk-1",
            sudahDibaca = true,
            waktuDibaca = "Kemarin • 14:55",
        ),
        StatusBacaMateri(
            id = "sb-murid-2-materi-bindo-1",
            muridId = "murid-2",
            materiId = "materi-bindo-1",
            sudahDibaca = true,
            waktuDibaca = "2 hari lalu • 14:10",
        ),
        StatusBacaMateri(
            id = "sb-murid-3-materi-ipa-1",
            muridId = "murid-3",
            materiId = "materi-ipa-1",
            sudahDibaca = true,
            waktuDibaca = "Hari ini • 10:00",
        ),
        StatusBacaMateri(
            id = "sb-murid-3-materi-ips-1",
            muridId = "murid-3",
            materiId = "materi-ips-1",
            sudahDibaca = true,
            waktuDibaca = "2 hari lalu • 17:20",
        ),
        StatusBacaMateri(
            id = "sb-murid-4-materi-ipa-1",
            muridId = "murid-4",
            materiId = "materi-ipa-1",
            sudahDibaca = true,
            waktuDibaca = "Hari ini • 10:45",
        ),
        StatusBacaMateri(
            id = "sb-murid-4-materi-ipa-bacaan-1",
            muridId = "murid-4",
            materiId = "materi-ipa-bacaan-1",
            sudahDibaca = true,
            waktuDibaca = "Hari ini • 11:15",
        ),
        StatusBacaMateri(
            id = "sb-murid-4-materi-mtk-1",
            muridId = "murid-4",
            materiId = "materi-mtk-1",
            sudahDibaca = true,
            waktuDibaca = "Kemarin • 17:55",
        ),
        StatusBacaMateri(
            id = "sb-murid-4-materi-ips-1",
            muridId = "murid-4",
            materiId = "materi-ips-1",
            sudahDibaca = true,
            waktuDibaca = "2 hari lalu • 16:40",
        ),
        StatusBacaMateri(
            id = "sb-murid-5-materi-bindo-1",
            muridId = "murid-5",
            materiId = "materi-bindo-1",
            sudahDibaca = true,
            waktuDibaca = "Kemarin • 19:45",
        ),
    )

    // ==================== DUMMY DATA SISTEM TK ====================

    val daftarGuruTk = listOf(
        GuruTk(
            id = "gtk-ani",
            nama = "Bu Ani",
            email = "ani.matahari@tkpelajaria.sch.id",
            role = RoleTk.GURU_KELAS,
        ),
        GuruTk(
            id = "gtk-sinta",
            nama = "Bu Sinta",
            email = "sinta.pelangi@tkpelajaria.sch.id",
            role = RoleTk.GURU_KELAS,
        ),
        GuruTk(
            id = "gtk-rara",
            nama = "Bu Rara",
            email = "rara.pendamping@tkpelajaria.sch.id",
            role = RoleTk.GURU_PENDAMPING,
        ),
    )

    val daftarKelasTk = listOf(
        KelasTk(
            id = "tk-matahari",
            nama = "Kelas Matahari",
            kelompok = "TK A",
            guruKelasId = "gtk-ani",
            guruKelasNama = "Bu Ani",
            guruPendampingId = "gtk-rara",
            guruPendampingNama = "Bu Rara",
        ),
        KelasTk(
            id = "tk-pelangi",
            nama = "Kelas Pelangi",
            kelompok = "TK B",
            guruKelasId = "gtk-sinta",
            guruKelasNama = "Bu Sinta",
            guruPendampingId = "gtk-rara",
            guruPendampingNama = "Bu Rara",
        ),
        // Kelas ke-3 yang TIDAK ditugaskan ke Bu Rara untuk membuktikan pembatasan akses
        KelasTk(
            id = "tk-bintang",
            nama = "Kelas Bintang",
            kelompok = "TK B",
            guruKelasId = "gtk-dewi",
            guruKelasNama = "Bu Dewi",
            guruPendampingId = "gtk-bagus",
            guruPendampingNama = "Pak Bagus",
        ),
    )

    val daftarAnakTkAwal = listOf(
        AnakTk(
            id = "anak-tk-1",
            kelasTkId = "tk-matahari",
            namaPanggilan = "Arka",
            namaLengkap = "Arka Pratama",
            kodeOrtu = "TK-1024",
            kehadiranHariIni = KehadiranTk.HADIR,
            avatarColorIndex = 0,
        ),
        AnakTk(
            id = "anak-tk-2",
            kelasTkId = "tk-matahari",
            namaPanggilan = "Nadia",
            namaLengkap = "Nadia Putri",
            kodeOrtu = "TK-1025",
            kehadiranHariIni = KehadiranTk.HADIR,
            avatarColorIndex = 1,
        ),
        AnakTk(
            id = "anak-tk-3",
            kelasTkId = "tk-matahari",
            namaPanggilan = "Rafi",
            namaLengkap = "Rafi Akbar",
            kodeOrtu = "TK-1026",
            kehadiranHariIni = KehadiranTk.IZIN,
            avatarColorIndex = 2,
        ),
        AnakTk(
            id = "anak-tk-4",
            kelasTkId = "tk-matahari",
            namaPanggilan = "Kezia",
            namaLengkap = "Kezia Larasati",
            kodeOrtu = "TK-1027",
            kehadiranHariIni = KehadiranTk.HADIR,
            avatarColorIndex = 3,
        ),
        AnakTk(
            id = "anak-tk-5",
            kelasTkId = "tk-pelangi",
            namaPanggilan = "Bima",
            namaLengkap = "Bima Sakti",
            kodeOrtu = "TK-2041",
            kehadiranHariIni = KehadiranTk.HADIR,
            avatarColorIndex = 4,
        ),
        AnakTk(
            id = "anak-tk-6",
            kelasTkId = "tk-pelangi",
            namaPanggilan = "Luna",
            namaLengkap = "Luna Maharani",
            kodeOrtu = "TK-2042",
            kehadiranHariIni = KehadiranTk.HADIR,
            avatarColorIndex = 0,
        ),
        AnakTk(
            id = "anak-tk-7",
            kelasTkId = "tk-pelangi",
            namaPanggilan = "Zaki",
            namaLengkap = "Zaki Firdaus",
            kodeOrtu = "TK-2043",
            kehadiranHariIni = KehadiranTk.BELUM_HADIR,
            avatarColorIndex = 1,
        ),
    )

    val dokumentasiTkAwal = listOf(
        DokumentasiKegiatanTk(
            id = "dok-tk-1",
            kelasTkId = "tk-matahari",
            judul = "Melukis Alam & Membaca Cerita Hewan",
            deskripsi = "Anak-anak sangat antusias melukis pohon dengan cat air ramah anak lalu mendengarkan dongeng tentang binatang hutan bersama Bu Ani dan Bu Rara.",
            kategori = KategoriPerkembanganTk.LITERASI_STEAM,
            tanggalWaktu = "Hari ini • 09:30",
            namaPencatat = "Bu Ani",
            dibagikanKeOrtu = true,
            hasPhoto = true,
        ),
        DokumentasiKegiatanTk(
            id = "dok-tk-2",
            kelasTkId = "tk-matahari",
            judul = "Berdoa Pagi & Berbagi Bekal Buah",
            deskripsi = "Sebelum bermain, anak-anak berdoa bersama dengan tertib dan belajar saling menawarkan potongan buah kepada teman sebangku.",
            kategori = KategoriPerkembanganTk.NILAI_AGAMA,
            tanggalWaktu = "Kemarin • 08:15",
            namaPencatat = "Bu Rara",
            dibagikanKeOrtu = true,
            hasPhoto = false,
        ),
        DokumentasiKegiatanTk(
            id = "dok-tk-3",
            kelasTkId = "tk-pelangi",
            judul = "Menyusun Menara Balok Warna-Warni",
            deskripsi = "Anak-anak bekerja sama membangun menara balok setinggi mungkin sambil menghitung jumlah balok dari 1 sampai 10.",
            kategori = KategoriPerkembanganTk.LITERASI_STEAM,
            tanggalWaktu = "Hari ini • 10:00",
            namaPencatat = "Bu Sinta",
            dibagikanKeOrtu = true,
            hasPhoto = true,
        ),
    )

    val catatanPerkembanganTkAwal = listOf(
        CatatanPerkembanganTk(
            id = "cp-tk-1",
            anakId = "anak-tk-1",
            kelasTkId = "tk-matahari",
            kategori = KategoriPerkembanganTk.NILAI_AGAMA,
            catatan = "Arka sudah terbiasa mengucapkan salam saat tiba di kelas dan ikut berdoa dengan khusyuk bersama teman-teman.",
            tanggal = "Hari ini",
            namaPencatat = "Bu Ani",
        ),
        CatatanPerkembanganTk(
            id = "cp-tk-2",
            anakId = "anak-tk-1",
            kelasTkId = "tk-matahari",
            kategori = KategoriPerkembanganTk.JATI_DIRI,
            catatan = "Arka mampu merapikan sepatu di raknya sendiri dan berani bercerita tentang mainan kesukaannya di depan kelompok.",
            tanggal = "Kemarin",
            namaPencatat = "Bu Rara",
        ),
        CatatanPerkembanganTk(
            id = "cp-tk-3",
            anakId = "anak-tk-1",
            kelasTkId = "tk-matahari",
            kategori = KategoriPerkembanganTk.LITERASI_STEAM,
            catatan = "Arka senang mencampur warna biru dan kuning menjadi hijau saat melukis, serta sudah bisa menyebut huruf awal namanya.",
            tanggal = "2 hari lalu",
            namaPencatat = "Bu Ani",
        ),
        CatatanPerkembanganTk(
            id = "cp-tk-4",
            anakId = "anak-tk-2",
            kelasTkId = "tk-matahari",
            kategori = KategoriPerkembanganTk.JATI_DIRI,
            catatan = "Nadia sangat ramah dan mau membantu temannya yang kesulitan membuka kotak bekal.",
            tanggal = "Hari ini",
            namaPencatat = "Bu Rara",
        ),
        CatatanPerkembanganTk(
            id = "cp-tk-5",
            anakId = "anak-tk-5",
            kelasTkId = "tk-pelangi",
            kategori = KategoriPerkembanganTk.LITERASI_STEAM,
            catatan = "Bima berhasil menyusun 10 balok tanpa jatuh dan menceritakan bentuk menaranya dengan runtut.",
            tanggal = "Hari ini",
            namaPencatat = "Bu Sinta",
        ),
    )

    val pengumumanTkAwal = listOf(
        PengumumanTk(
            id = "info-tk-1",
            kelasTkId = "tk-matahari",
            judul = "Pekan Bawa Buah Segar Hari Jumat",
            isi = "Ayah & Bunda, hari Jumat besok anak-anak diajak membawa 1 potong buah favorit untuk kegiatan mengenal warna dan rasa bersama di kelas.",
            pengirim = "Bu Ani (Guru Kelas Matahari)",
            tanggal = "Hari ini • 07:45",
        ),
        PengumumanTk(
            id = "info-tk-2",
            kelasTkId = "tk-pelangi",
            judul = "Memakai Pakaian Olahraga Besok Pagi",
            isi = "Besok pagi Kelas Pelangi akan bermain senam ceria di halaman TK. Mohon anak memakai seragam olahraga dan membawa botol minum.",
            pengirim = "Bu Sinta (Guru Kelas Pelangi)",
            tanggal = "Kemarin • 13:00",
        ),
    )

    val bankSoalAwal = listOf(
        BankSoalItem(
            id = "bank-1",
            kelasTarget = "Kelas 4B",
            kelasId = "kelas-4b",
            mapel = "IPA",
            babAtauTopik = "Bagian Tumbuhan",
            tingkatKesulitan = TingkatKesulitan.MUDAH,
            tipeSoal = TipeSoal.PILIHAN_GANDA,
            pertanyaan = "Bagian tumbuhan yang berfungsi menyerap air dan zat hara dari dalam tanah adalah...",
            pilihan = listOf("Daun", "Akar", "Batang", "Bunga"),
            kunciJawabanIndex = 1,
            pembahasan = "Akar berada di dalam tanah dan bertugas menyerap air serta mineral.",
            pembuatId = "guru-mapel-1",
            namaPembuat = "Pak Andi Wijaya, S.Pd.",
            peranPembuat = PeranPenggunaSekolah.GURU_MAPEL,
        ),
        BankSoalItem(
            id = "bank-2",
            kelasTarget = "Kelas 4B",
            kelasId = "kelas-4b",
            mapel = "IPA",
            babAtauTopik = "Bagian Tumbuhan",
            tingkatKesulitan = TingkatKesulitan.SEDANG,
            tipeSoal = TipeSoal.BENAR_SALAH,
            pertanyaan = "Fotosintesis pada tumbuhan hijau terjadi di bagian akar.",
            pilihan = listOf("Benar", "Salah"),
            kunciJawabanIndex = 1,
            pembahasan = "Pernyataan salah karena fotosintesis terjadi di daun yang mengandung klorofil.",
            pembuatId = "wali-kelas-4b",
            namaPembuat = "Ibu Sari Wulandari, S.Pd.",
            peranPembuat = PeranPenggunaSekolah.WALI_KELAS,
        ),
        BankSoalItem(
            id = "bank-3",
            kelasTarget = "Kelas 4B",
            kelasId = "kelas-4b",
            mapel = "Matematika",
            babAtauTopik = "Pecahan Sederhana",
            tingkatKesulitan = TingkatKesulitan.SEDANG,
            tipeSoal = TipeSoal.PILIHAN_GANDA_KOMPLEKS,
            pertanyaan = "Manakah pecahan berikut yang bernilai senilai dengan 1/2? (Pilih semua yang benar)",
            pilihan = listOf("2/4", "3/6", "2/3", "4/8"),
            kunciJawabanIndices = setOf(0, 1, 3),
            pembahasan = "2/4, 3/6, dan 4/8 jika disederhanakan bernilai 1/2.",
            pembuatId = "guru-mapel-2",
            namaPembuat = "Ibu Dewi Lestari, S.Pd.",
            peranPembuat = PeranPenggunaSekolah.GURU_MAPEL,
        ),
        BankSoalItem(
            id = "bank-4",
            kelasTarget = "Kelas 4B",
            kelasId = "kelas-4b",
            mapel = "Matematika",
            babAtauTopik = "Operasi Hitung",
            tingkatKesulitan = TingkatKesulitan.MUDAH,
            tipeSoal = TipeSoal.ISIAN_SINGKAT,
            pertanyaan = "Hasil dari 125 + 75 adalah...",
            kunciJawabanTeks = "200",
            pembahasan = "125 ditambahkan 75 menghasilkan tepat 200.",
            pembuatId = "guru-mapel-2",
            namaPembuat = "Ibu Dewi Lestari, S.Pd.",
            peranPembuat = PeranPenggunaSekolah.GURU_MAPEL,
        ),
        BankSoalItem(
            id = "bank-5",
            kelasTarget = "Kelas 4B",
            kelasId = "kelas-4b",
            mapel = "Bahasa Indonesia",
            babAtauTopik = "Menulis Karangan",
            tingkatKesulitan = TingkatKesulitan.SULIT,
            tipeSoal = TipeSoal.URAIAN,
            pertanyaan = "Jelaskan dengan bahasamu sendiri mengapa kita harus menjaga kebersihan lingkungan sekolah!",
            kunciJawabanTeks = "Lingkungan bersih membuat belajar nyaman, terhindar dari penyakit, dan udara lebih segar.",
            pembahasan = "Esai dinilai berdasarkan kelogisan alasan, kerapian kalimat, dan kesesuaian isi.",
            pembuatId = "wali-kelas-4b",
            namaPembuat = "Ibu Sari Wulandari, S.Pd.",
            peranPembuat = PeranPenggunaSekolah.WALI_KELAS,
        ),
    )
}
