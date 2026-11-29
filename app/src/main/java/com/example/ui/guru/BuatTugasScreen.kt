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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GeneratedQuestionItem
import com.example.data.KategoriMathTemplate
import com.example.data.MathTemplateGenerator
import com.example.model.BankSoalItem
import com.example.model.Kelas
import com.example.model.KondisiTampilKunci
import com.example.model.Soal
import com.example.model.StatusPublikasiMateri
import com.example.model.TingkatKesulitan
import com.example.model.TipeSoal
import com.example.ui.components.MapelBadge
import com.example.ui.components.PelajariaCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import kotlinx.coroutines.launch

data class SelectedTaskQuestion(
    val soalSnapshot: Soal,
    val sourceLabel: String,
    val isFromGenerator: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BuatTugasScreen(
    availableKelas: List<Kelas>,
    initialKelasId: String,
    availableMapel: List<String>,
    initialMapel: String,
    daftarBankSoal: List<BankSoalItem>,
    initialFromGenerator: List<GeneratedQuestionItem> = emptyList(),
    onBackClick: () -> Unit,
    onPublishTask: (
        kelasId: String,
        mapel: String,
        judul: String,
        catatanGuru: String,
        kondisiKunci: KondisiTampilKunci,
        daftarSoal: List<Soal>,
        bankSoalCount: Int,
        templateCount: Int,
    ) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var selectedKelasId by remember { mutableStateOf(initialKelasId.ifBlank { availableKelas.firstOrNull()?.id.orEmpty() }) }
    var selectedMapel by remember { mutableStateOf(initialMapel.ifBlank { availableMapel.firstOrNull() ?: "IPA" }) }
    var judulTugas by remember { mutableStateOf("Latihan $selectedMapel") }
    var catatanGuru by remember { mutableStateOf("Kerjakan soal latihan ini dengan teliti ya!") }
    var kondisiKunci by remember { mutableStateOf(KondisiTampilKunci.SETELAH_SELESAI) }

    val taskQuestions = remember {
        mutableStateListOf<SelectedTaskQuestion>().apply {
            if (initialFromGenerator.isNotEmpty()) {
                addAll(
                    initialFromGenerator.mapIndexed { idx, gen ->
                        SelectedTaskQuestion(
                            soalSnapshot = gen.toSoal("snap-gen-$idx-${System.currentTimeMillis()}"),
                            sourceLabel = "Generator Template",
                            isFromGenerator = true,
                        )
                    },
                )
            }
        }
    }

    var showBankSoalPicker by remember { mutableStateOf(false) }
    var showTemplateGeneratorDialog by remember { mutableStateOf(false) }

    val bankCount = taskQuestions.count { !it.isFromGenerator }
    val templateCount = taskQuestions.count { it.isFromGenerator }

    Scaffold(
        containerColor = SoftOffWhite,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Buat Tugas & Kuis Latihan",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("buat_tugas_back_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(CardWhite, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = Slate900,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SoftOffWhite,
                ),
            )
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
                        text = "Terbitkan Tugas (${taskQuestions.size} Soal)",
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .testTag("terbitkan_tugas_button"),
                        enabled = taskQuestions.isNotEmpty() && judulTugas.isNotBlank(),
                        onClick = {
                            if (taskQuestions.isEmpty()) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Pilih minimal satu soal untuk tugas ini.") }
                                return@PrimaryButton
                            }
                            val snapshots = taskQuestions.mapIndexed { idx, item ->
                                item.soalSnapshot.copy(id = "task-soal-${System.currentTimeMillis()}-$idx")
                            }
                            onPublishTask(
                                selectedKelasId,
                                selectedMapel,
                                judulTugas,
                                catatanGuru,
                                kondisiKunci,
                                snapshots,
                                bankCount,
                                templateCount,
                            )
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Info & Target Class
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Pengaturan Tugas",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )

                            // Kelas Sasaran
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Kelas Sasaran", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                var expanded by remember { mutableStateOf(false) }
                                val currentKelas = availableKelas.find { it.id == selectedKelasId } ?: availableKelas.firstOrNull()
                                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                    OutlinedTextField(
                                        value = currentKelas?.nama ?: "Pilih Kelas",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        availableKelas.forEach { k ->
                                            DropdownMenuItem(
                                                text = { Text("${k.nama} (${k.waliKelas})") },
                                                onClick = {
                                                    selectedKelasId = k.id
                                                    expanded = false
                                                },
                                            )
                                        }
                                    }
                                }
                            }

                            // Mata Pelajaran
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Mata Pelajaran", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                var expanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                    OutlinedTextField(
                                        value = selectedMapel,
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        availableMapel.forEach { m ->
                                            DropdownMenuItem(
                                                text = { Text(m) },
                                                onClick = {
                                                    selectedMapel = m
                                                    judulTugas = "Latihan $m"
                                                    expanded = false
                                                },
                                            )
                                        }
                                    }
                                }
                            }

                            // Judul Tugas
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Judul Tugas", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = judulTugas,
                                    onValueChange = { judulTugas = it },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_judul_tugas"),
                                    shape = RoundedCornerShape(10.dp),
                                )
                            }

                            // Catatan Guru
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Petunjuk / Catatan Guru", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = catatanGuru,
                                    onValueChange = { catatanGuru = it },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                            }
                        }
                    }
                }

                // Answer Key Policy Card
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Kebijakan Kunci Jawaban & Pembahasan",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Atur kapan pembahasan dan kunci jawaban dapat dilihat oleh murid setelah submit:",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )

                            KondisiTampilKunci.values().forEach { opsi ->
                                Surface(
                                    onClick = { kondisiKunci = opsi },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (kondisiKunci == opsi) RoyalBlueSoft else CardWhite,
                                    border = BorderStroke(1.dp, if (kondisiKunci == opsi) RoyalBlue else CardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = kondisiKunci == opsi,
                                            onClick = { kondisiKunci = opsi },
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = opsi.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Slate900,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            val desc = when (opsi) {
                                                KondisiTampilKunci.SETELAH_SELESAI -> "Murid langsung melihat nilai dan pembahasan sesaat setelah kuis diselesaikan."
                                                KondisiTampilKunci.SETELAH_DINILAI_GURU -> "Kunci baru terbuka setelah guru mengoreksi (wajib jika menyertakan soal Esai/Uraian)."
                                                KondisiTampilKunci.TIDAK_DITAMPILKAN -> "Kunci dan pembahasan tidak pernah ditunjukkan (untuk ujian / evaluasi rahasia)."
                                            }
                                            Text(
                                                text = desc,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Slate500,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Add Question Source Buttons
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Sumber Butir Soal",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Anda dapat menggabungkan soal dari Bank Soal Sekolah dan Generator Soal Template (contoh: 5 soal Bank + 5 soal Template = 10 soal).",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    onClick = { showBankSoalPicker = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("tambah_dari_bank_soal_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = RoyalBlueSoft,
                                    border = BorderStroke(1.dp, RoyalBlue),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(Icons.Rounded.LibraryBooks, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ambil Bank Soal", color = RoyalBlue, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Surface(
                                    onClick = { showTemplateGeneratorDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("tambah_dari_generator_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldGreenSoft,
                                    border = BorderStroke(1.dp, EmeraldGreen),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Buat via Template", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Question List Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Daftar Soal Tugas (${taskQuestions.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            if (taskQuestions.isNotEmpty()) {
                                Text(
                                    text = "$bankCount dari Bank Soal • $templateCount dari Generator Template",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500,
                                )
                            }
                        }
                    }
                }

                if (taskQuestions.isEmpty()) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = Slate500, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Belum ada soal pada tugas ini", fontWeight = FontWeight.Bold, color = Slate900)
                                Text("Pilih soal dari Bank Soal atau buat menggunakan Generator Template di atas.", color = Slate500, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                } else {
                    itemsIndexed(taskQuestions) { index, item ->
                        TaskQuestionItemCard(
                            index = index + 1,
                            item = item,
                            canMoveUp = index > 0,
                            canMoveDown = index < taskQuestions.lastIndex,
                            onMoveUp = {
                                val temp = taskQuestions[index - 1]
                                taskQuestions[index - 1] = taskQuestions[index]
                                taskQuestions[index] = temp
                            },
                            onMoveDown = {
                                val temp = taskQuestions[index + 1]
                                taskQuestions[index + 1] = taskQuestions[index]
                                taskQuestions[index] = temp
                            },
                            onDelete = {
                                taskQuestions.removeAt(index)
                            },
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog: Picker from Bank Soal
    if (showBankSoalPicker) {
        val eligibleBankSoal = remember(daftarBankSoal, selectedMapel) {
            daftarBankSoal.filter { it.mapel.equals(selectedMapel, ignoreCase = true) }
                .ifEmpty { daftarBankSoal }
        }
        val checkedMap = remember { mutableStateListOf<String>() }

        AlertDialog(
            onDismissRequest = { showBankSoalPicker = false },
            title = {
                Text("Pilih Soal dari Bank Soal", fontWeight = FontWeight.Bold)
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(eligibleBankSoal) { _, bankItem ->
                        val isChecked = bankItem.id in checkedMap
                        Surface(
                            onClick = {
                                if (isChecked) checkedMap.remove(bankItem.id) else checkedMap.add(bankItem.id)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isChecked) RoyalBlueSoft else CardWhite,
                            border = BorderStroke(1.dp, if (isChecked) RoyalBlue else CardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) checkedMap.add(bankItem.id) else checkedMap.remove(bankItem.id)
                                    },
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPillBadge(text = bankItem.tipeSoal.label, textColor = RoyalBlue, backgroundColor = RoyalBlueSoft)
                                        StatusPillBadge(text = bankItem.tingkatKesulitan.label, textColor = EmeraldGreen, backgroundColor = EmeraldGreenSoft)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bankItem.pertanyaan,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Slate900,
                                        maxLines = 2,
                                    )
                                    Text(
                                        text = "Topik: ${bankItem.babAtauTopik}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate500,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = "Tambahkan (${checkedMap.size})",
                    onClick = {
                        val toAdd = eligibleBankSoal.filter { it.id in checkedMap }.map { bankItem ->
                            SelectedTaskQuestion(
                                soalSnapshot = bankItem.toSoalSnapshot("snap-bank-${bankItem.id}-${System.currentTimeMillis()}"),
                                sourceLabel = "Bank Soal",
                                isFromGenerator = false,
                            )
                        }
                        taskQuestions.addAll(toAdd)
                        showBankSoalPicker = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showBankSoalPicker = false }) {
                    Text("Batal")
                }
            },
        )
    }

    // Modal Dialog: Mini Generator for Task
    if (showTemplateGeneratorDialog) {
        var genKategori by remember { mutableStateOf(KategoriMathTemplate.PENJUMLAHAN) }
        var genKesulitan by remember { mutableStateOf(TingkatKesulitan.SEDANG) }
        var genTipe by remember { mutableStateOf(TipeSoal.PILIHAN_GANDA) }
        var genJumlah by remember { mutableIntStateOf(5) }

        AlertDialog(
            onDismissRequest = { showTemplateGeneratorDialog = false },
            title = {
                Text("Generate Soal Matematika", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Kategori Operasi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = genKategori.label,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(10.dp),
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            KategoriMathTemplate.values().forEach { k ->
                                DropdownMenuItem(
                                    text = { Text(k.label) },
                                    onClick = {
                                        genKategori = k
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kesulitan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            var diffExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = diffExpanded, onExpandedChange = { diffExpanded = !diffExpanded }) {
                                OutlinedTextField(
                                    value = genKesulitan.label,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                ExposedDropdownMenu(expanded = diffExpanded, onDismissRequest = { diffExpanded = false }) {
                                    TingkatKesulitan.values().forEach { d ->
                                        DropdownMenuItem(
                                            text = { Text(d.label) },
                                            onClick = {
                                                genKesulitan = d
                                                diffExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Jumlah", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(3, 5, 10).forEach { cnt ->
                                    val sel = genJumlah == cnt
                                    Surface(
                                        onClick = { genJumlah = cnt },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) RoyalBlueSoft else CardWhite,
                                        border = BorderStroke(1.dp, if (sel) RoyalBlue else CardBorder),
                                    ) {
                                        Text(
                                            text = "$cnt",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (sel) RoyalBlue else Slate900,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = "Generate & Tambahkan",
                    onClick = {
                        val generated = MathTemplateGenerator.generate(
                            kategori = genKategori,
                            tingkatKesulitan = genKesulitan,
                            tipeSoal = genTipe,
                            jumlah = genJumlah,
                        )
                        val toAdd = generated.mapIndexed { idx, item ->
                            SelectedTaskQuestion(
                                soalSnapshot = item.toSoal("snap-gen-$idx-${System.currentTimeMillis()}"),
                                sourceLabel = "Generator Template",
                                isFromGenerator = true,
                            )
                        }
                        taskQuestions.addAll(toAdd)
                        showTemplateGeneratorDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showTemplateGeneratorDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun TaskQuestionItemCard(
    index: Int,
    item: SelectedTaskQuestion,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
) {
    val soal = item.soalSnapshot

    PelajariaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Soal $index",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalBlue,
                    fontWeight = FontWeight.Bold,
                )
                StatusPillBadge(
                    text = item.sourceLabel,
                    textColor = if (item.isFromGenerator) EmeraldGreen else RoyalBlue,
                    backgroundColor = if (item.isFromGenerator) EmeraldGreenSoft else RoyalBlueSoft,
                )
                StatusPillBadge(
                    text = soal.tipeSoal.label,
                    textColor = Slate700,
                    backgroundColor = CardBorder,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (canMoveUp) {
                    IconButton(onClick = onMoveUp, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Pindah Ke Atas", tint = Slate700)
                    }
                }
                if (canMoveDown) {
                    IconButton(onClick = onMoveDown, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Pindah Ke Bawah", tint = Slate700)
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus Dari Tugas", tint = ErrorRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = soal.pertanyaan,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = Slate900,
        )

        if (soal.pilihan.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            soal.pilihan.forEachIndexed { optIdx, optText ->
                val isCorrect = optIdx == soal.kunciJawabanIndex
                val optLabel = listOf("A", "B", "C", "D").getOrElse(optIdx) { "${optIdx + 1}" }
                Text(
                    text = "$optLabel. $optText",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) EmeraldGreen else Slate700,
                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                )
            }
        } else if (soal.kunciJawabanTeks.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Kunci/Panduan: ${soal.kunciJawabanTeks}",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldGreen,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
