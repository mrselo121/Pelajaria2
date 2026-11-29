package com.example.ui.murid

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.HasilKuis
import com.example.model.KondisiTampilKunci
import com.example.model.MateriTugas
import com.example.model.Soal
import com.example.model.StatusPenilaian
import com.example.model.TipeSoal
import com.example.ui.components.PelajariaCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WarmOrangeSoft

@Composable
fun KuisMuridScreen(
    materi: MateriTugas?,
    namaMurid: String,
    initialJawabanSementara: Map<String, Int> = emptyMap(),
    onProgresBerubah: (Map<String, Int>) -> Unit = {},
    onCloseClick: () -> Unit,
    onSelesaiKuis: (jawabanMurid: Map<String, Int>, daftarSoal: List<Soal>) -> Int = { _, _ -> 0 },
    onSelesaiKuisLengkap: (
        jawabanPilihan: Map<String, Int>,
        jawabanKompleks: Map<String, Set<Int>>,
        jawabanTeks: Map<String, String>,
        daftarSoal: List<Soal>,
    ) -> HasilKuis = { p, _, _, s ->
        val score = onSelesaiKuis(p, s)
        HasilKuis(
            id = "hk-${System.currentTimeMillis()}",
            muridId = "murid-local",
            materiId = materi?.id.orEmpty(),
            skor = score,
            jawabanMurid = p,
        )
    },
    onKembaliKeBeranda: () -> Unit,
) {
    val daftarSoal = materi?.daftarSoal.orEmpty()
    if (materi == null || daftarSoal.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Belum ada soal untuk materi ini.")
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val jawabanMap = remember(materi.id) {
        mutableStateMapOf<String, Int>().apply {
            putAll(initialJawabanSementara)
        }
    }
    val jawabanKompleksMap = remember(materi.id) {
        mutableStateMapOf<String, Set<Int>>()
    }
    val jawabanTeksMap = remember(materi.id) {
        mutableStateMapOf<String, String>()
    }

    var isFinished by remember { mutableStateOf(false) }
    var hasilAkhir by remember { mutableStateOf<HasilKuis?>(null) }

    val optionLetters = remember { listOf("A", "B", "C", "D", "E", "F") }

    if (isFinished && hasilAkhir != null) {
        KuisHasilView(
            materi = materi,
            namaMurid = namaMurid,
            hasilKuis = hasilAkhir!!,
            daftarSoal = daftarSoal,
            jawabanMap = jawabanMap.toMap(),
            jawabanKompleksMap = jawabanKompleksMap.toMap(),
            jawabanTeksMap = jawabanTeksMap.toMap(),
            optionLetters = optionLetters,
            onKembaliKeBeranda = onKembaliKeBeranda,
        )
        return
    }

    val soalSaatIni = daftarSoal[currentIndex]
    val canProceed = when (soalSaatIni.tipeSoal) {
        TipeSoal.PILIHAN_GANDA, TipeSoal.BENAR_SALAH -> jawabanMap[soalSaatIni.id] != null
        TipeSoal.PILIHAN_GANDA_KOMPLEKS -> (jawabanKompleksMap[soalSaatIni.id]?.size ?: 0) > 0
        TipeSoal.ISIAN_SINGKAT, TipeSoal.URAIAN -> jawabanTeksMap[soalSaatIni.id]?.isNotBlank() == true
    }

    val isLastQuestion = currentIndex == daftarSoal.lastIndex
    val progress = (currentIndex + 1).toFloat() / daftarSoal.size.toFloat()

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftOffWhite)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconButton(
                        onClick = onCloseClick,
                        modifier = Modifier.testTag("kuis_close_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(CardWhite, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup Kuis",
                                tint = Slate900,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Soal ${currentIndex + 1} dari ${daftarSoal.size}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            StatusPillBadge(
                                text = soalSaatIni.tipeSoal.label,
                                textColor = RoyalBlue,
                                backgroundColor = RoyalBlueSoft,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50.dp)),
                            color = RoyalBlue,
                            trackColor = Slate200,
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = CardWhite,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PrimaryButton(
                        text = if (isLastQuestion) "Selesai & Kumpulkan" else "Lanjut",
                        icon = if (isLastQuestion) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                        enabled = canProceed,
                        modifier = Modifier.widthIn(max = 600.dp),
                        testTag = "kuis_lanjut_button",
                        onClick = {
                            if (isLastQuestion) {
                                val hasil = onSelesaiKuisLengkap(
                                    jawabanMap.toMap(),
                                    jawabanKompleksMap.toMap(),
                                    jawabanTeksMap.toMap(),
                                    daftarSoal,
                                )
                                hasilAkhir = hasil
                                isFinished = true
                            } else {
                                currentIndex += 1
                            }
                        },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Pertanyaan Card
                item {
                    PelajariaCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(22.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Pertanyaan ${currentIndex + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalBlue,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = soalSaatIni.tipeSoal.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate500,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = soalSaatIni.pertanyaan,
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Render Input Sesuai Tipe Soal
                when (soalSaatIni.tipeSoal) {
                    TipeSoal.PILIHAN_GANDA, TipeSoal.BENAR_SALAH -> {
                        val selectedOption = jawabanMap[soalSaatIni.id]
                        val options = if (soalSaatIni.tipeSoal == TipeSoal.BENAR_SALAH && soalSaatIni.pilihan.isEmpty()) {
                            listOf("Benar", "Salah")
                        } else {
                            soalSaatIni.pilihan
                        }

                        itemsIndexed(options) { idx, opsiText ->
                            val isSelected = selectedOption == idx
                            Surface(
                                onClick = {
                                    jawabanMap[soalSaatIni.id] = idx
                                    onProgresBerubah(jawabanMap.toMap())
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kuis_opsi_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) RoyalBlueSoft else CardWhite,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) RoyalBlue else CardBorder,
                                ),
                                shadowElevation = if (isSelected) 3.dp else 1.dp,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = if (isSelected) RoyalBlue else SoftOffWhite,
                                        border = if (!isSelected) BorderStroke(1.dp, CardBorder) else null,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) Color.White else Slate900,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = opsiText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Slate900,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    TipeSoal.PILIHAN_GANDA_KOMPLEKS -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalBlueSoft.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "💡 Petunjuk: Pilihan Ganda Kompleks. Pilih semua jawaban yang benar (bisa lebih dari satu).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        val selectedSet = jawabanKompleksMap[soalSaatIni.id] ?: emptySet()
                        itemsIndexed(soalSaatIni.pilihan) { idx, opsiText ->
                            val isChecked = selectedSet.contains(idx)
                            Surface(
                                onClick = {
                                    val newSet = if (isChecked) {
                                        selectedSet - idx
                                    } else {
                                        selectedSet + idx
                                    }
                                    jawabanKompleksMap[soalSaatIni.id] = newSet
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kuis_opsi_kompleks_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isChecked) RoyalBlueSoft else CardWhite,
                                border = BorderStroke(
                                    width = if (isChecked) 2.dp else 1.dp,
                                    color = if (isChecked) RoyalBlue else CardBorder,
                                ),
                                shadowElevation = if (isChecked) 3.dp else 1.dp,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            val newSet = if (checked) {
                                                selectedSet + idx
                                            } else {
                                                selectedSet - idx
                                            }
                                            jawabanKompleksMap[soalSaatIni.id] = newSet
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = RoyalBlue,
                                            uncheckedColor = Slate500,
                                        ),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "${optionLetters.getOrElse(idx) { "${idx + 1}" }}. $opsiText",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Slate900,
                                        fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    TipeSoal.ISIAN_SINGKAT -> {
                        item {
                            val currentText = jawabanTeksMap[soalSaatIni.id].orEmpty()
                            PelajariaCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(18.dp),
                            ) {
                                Text(
                                    text = "Jawaban Isian Singkat",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Slate700,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Ketik jawaban berupa angka atau kata singkat dengan teliti.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = currentText,
                                    onValueChange = { text ->
                                        jawabanTeksMap[soalSaatIni.id] = text
                                    },
                                    placeholder = { Text("Contoh: 45 atau Fotosintesis") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("kuis_input_isian_${soalSaatIni.id}"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalBlue,
                                        unfocusedBorderColor = CardBorder,
                                    ),
                                )
                            }
                        }
                    }

                    TipeSoal.URAIAN -> {
                        item {
                            val currentText = jawabanTeksMap[soalSaatIni.id].orEmpty()
                            PelajariaCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(18.dp),
                            ) {
                                Text(
                                    text = "Jawaban Uraian / Esai",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Slate700,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tuliskan langkah pengerjaan atau penjelasan lengkap kamu di bawah ini.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = currentText,
                                    onValueChange = { text ->
                                        jawabanTeksMap[soalSaatIni.id] = text
                                    },
                                    placeholder = { Text("Tuliskan jawaban uraian kamu di sini secara terperinci...") },
                                    minLines = 4,
                                    maxLines = 8,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("kuis_input_uraian_${soalSaatIni.id}"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalBlue,
                                        unfocusedBorderColor = CardBorder,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KuisHasilView(
    materi: MateriTugas,
    namaMurid: String,
    hasilKuis: HasilKuis,
    daftarSoal: List<Soal>,
    jawabanMap: Map<String, Int>,
    jawabanKompleksMap: Map<String, Set<Int>>,
    jawabanTeksMap: Map<String, String>,
    optionLetters: List<String>,
    onKembaliKeBeranda: () -> Unit,
) {
    val kondisiKunci = materi.kondisiTampilKunci
    val canDisplayKey = when (kondisiKunci) {
        KondisiTampilKunci.TIDAK_DITAMPILKAN -> false
        KondisiTampilKunci.SETELAH_DINILAI_GURU -> hasilKuis.statusPenilaian == StatusPenilaian.SELESAI_DINILAI
        KondisiTampilKunci.SETELAH_SELESAI -> true
    }

    Scaffold(
        containerColor = SoftOffWhite,
        bottomBar = {
            Surface(
                color = CardWhite,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PrimaryButton(
                        text = "Kembali ke Beranda",
                        icon = Icons.Rounded.Home,
                        modifier = Modifier.widthIn(max = 600.dp),
                        testTag = "kuis_selesai_beranda_button",
                        onClick = onKembaliKeBeranda,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header Skor Card
                item {
                    PelajariaCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(24.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                modifier = Modifier.size(72.dp),
                                shape = CircleShape,
                                color = AccentAmberSoft,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "Piala Pencapaian",
                                        tint = AccentAmber,
                                        modifier = Modifier.size(40.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Hebat sekali, $namaMurid!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Slate900,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Tugas \"${materi.judul}\" telah dikumpulkan",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate500,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Score Circle
                            Surface(
                                modifier = Modifier.size(112.dp),
                                shape = CircleShape,
                                color = RoyalBlueSoft,
                                border = BorderStroke(4.dp, RoyalBlue),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = "${hasilKuis.skor}",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = if (hasilKuis.statusPenilaian == StatusPenilaian.MENUNGGU_KOREKSI_ESAI) "Nilai Sementara" else "Nilai Akhir",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate500,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Status Penilaian Pill
                            if (hasilKuis.statusPenilaian == StatusPenilaian.MENUNGGU_KOREKSI_ESAI) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = WarmOrangeSoft,
                                    border = BorderStroke(1.dp, WarmOrange.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.HourglassEmpty,
                                            contentDescription = null,
                                            tint = WarmOrange,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Text(
                                            text = "Ada soal esai/uraian yang masih menunggu penilaian guru.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate900,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            } else {
                                StatusPillBadge(
                                    text = "Selesai Dinilai",
                                    textColor = EmeraldGreen,
                                    backgroundColor = EmeraldGreenSoft,
                                    icon = Icons.Rounded.CheckCircle,
                                )
                            }
                        }
                    }
                }

                // Kebijakan Kunci Info Banner
                if (!canDisplayKey) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = Slate500,
                                    modifier = Modifier.size(24.dp),
                                )
                                Column {
                                    Text(
                                        text = "Kunci Jawaban & Pembahasan",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Slate900,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (kondisiKunci == KondisiTampilKunci.TIDAK_DITAMPILKAN) {
                                            "Kunci jawaban disembunyikan sesuai kebijakan guru untuk tugas ini."
                                        } else {
                                            "Kunci jawaban akan ditampilkan setelah guru selesai memeriksa seluruh penilaian kelas."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Ulasan Pengerjaan Soal",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                itemsIndexed(daftarSoal, key = { _, soal -> soal.id }) { index, soal ->
                    PelajariaCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Soal ${index + 1}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            StatusPillBadge(
                                text = soal.tipeSoal.label,
                                textColor = RoyalBlue,
                                backgroundColor = RoyalBlueSoft,
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = soal.pertanyaan,
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        when (soal.tipeSoal) {
                            TipeSoal.PILIHAN_GANDA, TipeSoal.BENAR_SALAH -> {
                                val pilihanIdx = jawabanMap[soal.id]
                                val options = if (soal.tipeSoal == TipeSoal.BENAR_SALAH && soal.pilihan.isEmpty()) {
                                    listOf("Benar", "Salah")
                                } else {
                                    soal.pilihan
                                }
                                val jawabanKamuText = if (pilihanIdx != null) {
                                    "${optionLetters.getOrElse(pilihanIdx) { "-" }}. ${options.getOrElse(pilihanIdx) { "" }}"
                                } else {
                                    "-"
                                }
                                Text(
                                    text = "Jawabanmu: $jawabanKamuText",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.SemiBold,
                                )

                                if (canDisplayKey) {
                                    val isCorrect = pilihanIdx == soal.kunciJawabanIndex
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val kunciText = "${optionLetters.getOrElse(soal.kunciJawabanIndex) { "-" }}. ${options.getOrElse(soal.kunciJawabanIndex) { "" }}"
                                    Text(
                                        text = "Kunci Jawaban: $kunciText ${if (isCorrect) "✓ (Benar)" else "✗ (Salah)"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isCorrect) EmeraldGreen else ErrorRed,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            TipeSoal.PILIHAN_GANDA_KOMPLEKS -> {
                                val userChoices = jawabanKompleksMap[soal.id] ?: emptySet()
                                val userText = if (userChoices.isEmpty()) "-" else {
                                    userChoices.sorted().joinToString(", ") { idx ->
                                        "${optionLetters.getOrElse(idx) { "$idx" }}. ${soal.pilihan.getOrElse(idx) { "" }}"
                                    }
                                }
                                Text(
                                    text = "Jawabanmu: $userText",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.SemiBold,
                                )

                                if (canDisplayKey) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val correctText = soal.kunciJawabanIndices.sorted().joinToString(", ") { idx ->
                                        "${optionLetters.getOrElse(idx) { "$idx" }}. ${soal.pilihan.getOrElse(idx) { "" }}"
                                    }
                                    val isMatch = userChoices.isNotEmpty() && userChoices == soal.kunciJawabanIndices
                                    Text(
                                        text = "Kunci Jawaban: $correctText ${if (isMatch) "✓ (Tepat Sekali)" else "✗ (Kurang/Tidak Tepat)"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMatch) EmeraldGreen else ErrorRed,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            TipeSoal.ISIAN_SINGKAT -> {
                                val userAns = jawabanTeksMap[soal.id].orEmpty().ifBlank { "-" }
                                Text(
                                    text = "Jawabanmu: $userAns",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.SemiBold,
                                )

                                if (canDisplayKey) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val isMatch = userAns.trim().equals(soal.kunciJawabanTeks.trim(), ignoreCase = true)
                                    Text(
                                        text = "Kunci Jawaban: ${soal.kunciJawabanTeks} ${if (isMatch) "✓ (Benar)" else ""}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMatch) EmeraldGreen else RoyalBlue,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            TipeSoal.URAIAN -> {
                                val userAns = jawabanTeksMap[soal.id].orEmpty().ifBlank { "-" }
                                Text(
                                    text = "Jawabanmu: $userAns",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate900,
                                )

                                val score = hasilKuis.nilaiPerSoal[soal.id]
                                if (score != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Nilai Esai dari Guru: $score / 100",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EmeraldGreen,
                                        fontWeight = FontWeight.Bold,
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Status: Menunggu Penilaian Guru",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmOrange,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }

                                if (canDisplayKey && soal.kunciJawabanTeks.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Panduan/Rubrik Jawaban: ${soal.kunciJawabanTeks}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate700,
                                    )
                                }
                            }
                        }

                        // Pembahasan Box
                        if (canDisplayKey && soal.pembahasan.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SoftOffWhite,
                                border = BorderStroke(1.dp, CardBorder),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Pembahasan:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = soal.pembahasan,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate700,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
