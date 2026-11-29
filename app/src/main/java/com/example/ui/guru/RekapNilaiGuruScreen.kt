package com.example.ui.guru

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.HasilKuis
import com.example.model.MateriTugas
import com.example.model.Murid
import com.example.model.Soal
import com.example.model.StatusBacaMateri
import com.example.model.StatusMembaca
import com.example.model.StatusPengerjaanSoal
import com.example.model.StatusPenilaian
import com.example.model.TipeSoal
import com.example.ui.PelajariaUiState
import com.example.ui.components.CustomTopBar
import com.example.ui.components.MapelBadge
import com.example.ui.components.PelajariaCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SecondaryTealSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WarmOrangeSoft
import kotlin.math.roundToInt

@Composable
fun RekapNilaiGuruScreen(
    materi: MateriTugas?,
    uiState: PelajariaUiState,
    onBackClick: () -> Unit,
    onBeriNilaiEsai: (hasilKuisId: String, essayScores: Map<String, Int>, catatanGuru: String) -> Unit = { _, _, _ -> },
) {
    val adaSoal = materi?.adaSoal ?: true
    val hasilMateri = uiState.daftarHasilKuis.filter { it.materiId == materi?.id }
    val statusBacaMateri = uiState.daftarStatusBaca.filter { it.materiId == materi?.id && it.sudahDibaca }
    val jumlahSelesai = hasilMateri.size
    val sudahBacaCount = statusBacaMateri.size
    val totalMurid = uiState.daftarMurid.size.coerceAtLeast(1)
    val rataRata = if (hasilMateri.isNotEmpty()) {
        hasilMateri.map { it.skor }.average().roundToInt()
    } else {
        0
    }

    var selectedForGrading by remember { mutableStateOf<Pair<Murid, HasilKuis>?>(null) }

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            CustomTopBar(
                title = if (adaSoal) "Rekap Nilai Murid" else "Status Membaca Murid",
                subtitle = materi?.judul ?: uiState.kelas.nama,
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (materi != null) {
                    item {
                        RekapStatistikCard(
                            materi = materi,
                            rataRata = rataRata,
                            sudahBacaCount = sudahBacaCount,
                            jumlahSelesai = jumlahSelesai,
                            totalMurid = totalMurid,
                        )
                    }
                }

                item {
                    Text(
                        text = "Daftar Murid (${uiState.daftarMurid.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(uiState.daftarMurid, key = { it.id }) { murid ->
                    val statusBacaRecord = statusBacaMateri.find { it.muridId == murid.id }
                    val statusMembaca = if (materi != null) {
                        uiState.getStatusMembaca(murid.id, materi.id)
                    } else {
                        StatusMembaca.BELUM_DIBACA
                    }
                    val statusSoal = if (materi != null) {
                        uiState.getStatusPengerjaanSoal(murid.id, materi.id)
                    } else {
                        StatusPengerjaanSoal.BELUM_DIKERJAKAN
                    }
                    val hasil = hasilMateri.find { it.muridId == murid.id }

                    MuridRekapRowCard(
                        murid = murid,
                        adaSoal = adaSoal,
                        statusMembaca = statusMembaca,
                        statusBacaRecord = statusBacaRecord,
                        statusSoal = statusSoal,
                        hasil = hasil,
                        daftarSoal = materi?.daftarSoal.orEmpty(),
                        onKoreksiEsaiClick = {
                            if (hasil != null) {
                                selectedForGrading = murid to hasil
                            }
                        },
                    )
                }
            }
        }
    }

    // Modal Dialog Koreksi Esai Manual oleh Guru
    selectedForGrading?.let { (murid, hasil) ->
        val essayQuestions = materi?.daftarSoal.orEmpty().filter { it.tipeSoal == TipeSoal.URAIAN }
        DialogKoreksiEsai(
            murid = murid,
            hasil = hasil,
            essayQuestions = essayQuestions,
            onDismiss = { selectedForGrading = null },
            onSaveGrading = { scores, catatan ->
                onBeriNilaiEsai(hasil.id, scores, catatan)
                selectedForGrading = null
            },
        )
    }
}

@Composable
private fun DialogKoreksiEsai(
    murid: Murid,
    hasil: HasilKuis,
    essayQuestions: List<Soal>,
    onDismiss: () -> Unit,
    onSaveGrading: (essayScores: Map<String, Int>, catatan: String) -> Unit,
) {
    val scoresMap = remember(hasil.id) {
        mutableStateMapOf<String, String>().apply {
            essayQuestions.forEach { q ->
                val prev = hasil.nilaiPerSoal[q.id]?.toString() ?: ""
                put(q.id, prev)
            }
        }
    }
    var catatanGuru by remember(hasil.id) { mutableStateOf(hasil.catatanKoreksiGuru) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Koreksi Esai: ${murid.namaLengkap}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                )
                Text(
                    text = "Periksa jawaban uraian dan berikan nilai (0-100)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (essayQuestions.isEmpty()) {
                    item {
                        Text(
                            text = "Tidak ada soal esai/uraian dalam tugas ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate500,
                        )
                    }
                } else {
                    items(essayQuestions, key = { it.id }) { soal ->
                        val ansTeks = hasil.jawabanTeksMurid[soal.id].orEmpty().ifBlank { "(Murid tidak mengisi jawaban)" }
                        val currentVal = scoresMap[soal.id].orEmpty()

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = SoftOffWhite,
                            border = BorderStroke(1.dp, CardBorder),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = soal.pertanyaan,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Jawaban Murid:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = ansTeks,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate900,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardWhite, RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                )
                                if (soal.kunciJawabanTeks.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Rubrik/Panduan: ${soal.kunciJawabanTeks}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryTeal,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = currentVal,
                                    onValueChange = { input ->
                                        if (input.isEmpty() || input.all { it.isDigit() }) {
                                            val num = input.toIntOrNull()
                                            if (num == null || num in 0..100) {
                                                scoresMap[soal.id] = input
                                            }
                                        }
                                    },
                                    label = { Text("Nilai Soal Ini (0-100)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_nilai_esai_${soal.id}"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalBlue,
                                        unfocusedBorderColor = CardBorder,
                                    ),
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = catatanGuru,
                            onValueChange = { catatanGuru = it },
                            label = { Text("Catatan / Masukan Guru (Opsional)") },
                            placeholder = { Text("Tuliskan evaluasi atau saran pengerjaan untuk murid...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_catatan_guru_esai"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalBlue,
                                unfocusedBorderColor = CardBorder,
                            ),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val resolvedScores = scoresMap.mapValues { (_, v) ->
                        v.toIntOrNull()?.coerceIn(0, 100) ?: 0
                    }
                    onSaveGrading(resolvedScores, catatanGuru)
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_simpan_nilai_esai"),
            ) {
                Text("Simpan Nilai", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Slate500)
            }
        },
    )
}

@Composable
private fun RekapStatistikCard(
    materi: MateriTugas,
    rataRata: Int,
    sudahBacaCount: Int,
    jumlahSelesai: Int,
    totalMurid: Int,
) {
    val bacaProgress = sudahBacaCount.toFloat() / totalMurid.toFloat()
    val soalProgress = jumlahSelesai.toFloat() / totalMurid.toFloat()

    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MapelBadge(mapel = materi.mapel)
            Text(
                text = materi.tanggalTerbit,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = materi.judul,
            style = MaterialTheme.typography.titleLarge,
            color = Slate900,
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (!materi.adaSoal) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = SecondaryTealSoft,
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = SecondaryTeal,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Jenis Konten",
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate500,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Materi Bacaan",
                            style = MaterialTheme.typography.titleMedium,
                            color = SecondaryTeal,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tanpa latihan soal",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldGreenSoft,
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Progres Membaca",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate500,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$sudahBacaCount/$totalMurid Murid",
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldGreen,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { bacaProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50.dp)),
                            color = EmeraldGreen,
                            trackColor = Color.White,
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = AccentAmberSoft,
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Rata-rata Kelas",
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate500,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (jumlahSelesai > 0) "$rataRata" else "-",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Slate900,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalBlueSoft,
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Progres Soal (${materi.daftarSoal.size} Soal)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate500,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$jumlahSelesai/$totalMurid Selesai",
                            style = MaterialTheme.typography.titleLarge,
                            color = RoyalBlue,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { soalProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50.dp)),
                            color = RoyalBlue,
                            trackColor = Color.White,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = EmeraldGreenSoft.copy(alpha = 0.7f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Status Membaca Materi",
                            style = MaterialTheme.typography.labelLarge,
                            color = Slate900,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = "$sudahBacaCount/$totalMurid Sudah Dibaca",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldGreen,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MuridRekapRowCard(
    murid: Murid,
    adaSoal: Boolean,
    statusMembaca: StatusMembaca,
    statusBacaRecord: StatusBacaMateri?,
    statusSoal: StatusPengerjaanSoal,
    hasil: HasilKuis?,
    daftarSoal: List<Soal>,
    onKoreksiEsaiClick: () -> Unit = {},
) {
    val avatarColor = AvatarColors[murid.avatarColorIndex % AvatarColors.size]
    val initials = murid.namaLengkap
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    val hasEssay = daftarSoal.any { it.tipeSoal == TipeSoal.URAIAN }
    val needsGrading = hasEssay && hasil != null && hasil.statusPenilaian == StatusPenilaian.MENUNGGU_KOREKSI_ESAI

    PelajariaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(avatarColor.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium,
                        color = avatarColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = murid.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate900,
                    )
                    val subtitleText = when {
                        !adaSoal && statusMembaca == StatusMembaca.SUDAH_DIBACA ->
                            "Dibaca • ${statusBacaRecord?.waktuDibaca ?: "Baru saja"}"
                        !adaSoal -> "Belum membuka materi"
                        hasil != null -> "Selesai kuis • ${hasil.waktuSelesai}"
                        statusMembaca == StatusMembaca.SUDAH_DIBACA ->
                            "Dibaca • ${statusBacaRecord?.waktuDibaca ?: "Baru saja"}"
                        else -> "Kode Ortu: ${murid.kodeOrtu}"
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                    )
                }
            }

            if (!adaSoal) {
                Spacer(modifier = Modifier.width(8.dp))
                if (statusMembaca == StatusMembaca.SUDAH_DIBACA) {
                    StatusPillBadge(
                        text = StatusMembaca.SUDAH_DIBACA.label,
                        textColor = EmeraldGreen,
                        backgroundColor = EmeraldGreenSoft,
                        icon = Icons.Rounded.CheckCircle,
                    )
                } else {
                    StatusPillBadge(
                        text = StatusMembaca.BELUM_DIBACA.label,
                        textColor = Slate500,
                        backgroundColor = Slate100,
                        icon = Icons.Rounded.Schedule,
                    )
                }
            }
        }

        if (adaSoal) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Status Membaca (terpisah dari status soal)
                if (statusMembaca == StatusMembaca.SUDAH_DIBACA) {
                    StatusPillBadge(
                        text = StatusMembaca.SUDAH_DIBACA.label,
                        textColor = EmeraldGreen,
                        backgroundColor = EmeraldGreenSoft,
                        icon = Icons.Rounded.MenuBook,
                    )
                } else {
                    StatusPillBadge(
                        text = StatusMembaca.BELUM_DIBACA.label,
                        textColor = Slate500,
                        backgroundColor = Slate100,
                        icon = Icons.Rounded.Schedule,
                    )
                }

                // Status Pengerjaan Soal
                when (statusSoal) {
                    StatusPengerjaanSoal.SELESAI -> {
                        val scoreText = if (needsGrading) {
                            "Nilai Sementara: ${hasil?.skor ?: 0}"
                        } else {
                            "Nilai: ${hasil?.skor ?: 0}"
                        }
                        StatusPillBadge(
                            text = scoreText,
                            textColor = if (needsGrading) WarmOrange else RoyalBlue,
                            backgroundColor = if (needsGrading) WarmOrangeSoft else RoyalBlueSoft,
                            icon = if (needsGrading) Icons.Rounded.HourglassEmpty else Icons.Rounded.CheckCircle,
                        )
                    }
                    StatusPengerjaanSoal.SEDANG_DIKERJAKAN -> {
                        StatusPillBadge(
                            text = StatusPengerjaanSoal.SEDANG_DIKERJAKAN.label,
                            textColor = WarmOrange,
                            backgroundColor = WarmOrangeSoft,
                            icon = Icons.Rounded.EditNote,
                        )
                    }
                    StatusPengerjaanSoal.BELUM_DIKERJAKAN -> {
                        StatusPillBadge(
                            text = StatusPengerjaanSoal.BELUM_DIKERJAKAN.label,
                            textColor = Slate500,
                            backgroundColor = Slate100,
                            icon = Icons.Rounded.Schedule,
                        )
                    }
                }

                // Tombol Koreksi Esai jika ada soal esai dan kuis sudah selesai
                if (hasEssay && statusSoal == StatusPengerjaanSoal.SELESAI && hasil != null) {
                    Surface(
                        onClick = onKoreksiEsaiClick,
                        shape = RoundedCornerShape(50.dp),
                        color = if (needsGrading) WarmOrangeSoft else Slate100,
                        border = BorderStroke(1.dp, if (needsGrading) WarmOrange else CardBorder),
                        modifier = Modifier.testTag("koreksi_esai_${murid.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (needsGrading) Icons.Rounded.RateReview else Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = if (needsGrading) WarmOrange else Slate700,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (needsGrading) "Koreksi Esai (Perlu Dinilai)" else "Lihat / Edit Koreksi Esai",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (needsGrading) WarmOrange else Slate700,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
