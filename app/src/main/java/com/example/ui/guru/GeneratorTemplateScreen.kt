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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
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
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GeneratorTemplateScreen(
    onBackClick: () -> Unit,
    onSaveToBankSoal: (List<GeneratedQuestionItem>) -> Unit,
    onUseForAssignment: (List<GeneratedQuestionItem>) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var selectedKategori by remember { mutableStateOf(KategoriMathTemplate.PENJUMLAHAN) }
    var selectedKesulitan by remember { mutableStateOf(TingkatKesulitan.SEDANG) }
    var selectedTipeSoal by remember { mutableStateOf(TipeSoal.PILIHAN_GANDA) }
    var jumlahSoal by remember { mutableIntStateOf(5) }

    val generatedList = remember { mutableStateListOf<GeneratedQuestionItem>() }
    val selectedIndices = remember { mutableStateListOf<Int>() }

    fun runGenerate() {
        val list = MathTemplateGenerator.generate(
            kategori = selectedKategori,
            tingkatKesulitan = selectedKesulitan,
            tipeSoal = selectedTipeSoal,
            jumlah = jumlahSoal,
        )
        generatedList.clear()
        generatedList.addAll(list)
        selectedIndices.clear()
        selectedIndices.addAll(list.indices)
    }

    Scaffold(
        containerColor = SoftOffWhite,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Generator Soal Template",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("generator_back_button"),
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
            if (generatedList.isNotEmpty()) {
                Surface(
                    color = CardWhite,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${selectedIndices.size} dari ${generatedList.size} soal dipilih",
                                style = MaterialTheme.typography.labelLarge,
                                color = Slate700,
                                fontWeight = FontWeight.Bold,
                            )
                            TextButton(
                                onClick = {
                                    if (selectedIndices.size == generatedList.size) {
                                        selectedIndices.clear()
                                    } else {
                                        selectedIndices.clear()
                                        selectedIndices.addAll(generatedList.indices)
                                    }
                                },
                            ) {
                                Text(
                                    text = if (selectedIndices.size == generatedList.size) "Batalkan Pilihan" else "Pilih Semua",
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                onClick = {
                                    val selectedItems = selectedIndices.map { generatedList[it] }
                                    if (selectedItems.isEmpty()) {
                                        coroutineScope.launch { snackbarHostState.showSnackbar("Pilih minimal satu soal.") }
                                    } else {
                                        onSaveToBankSoal(selectedItems)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("simpan_ke_bank_soal_button"),
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalBlueSoft,
                                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.5f)),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Simpan ke Bank", color = RoyalBlue, fontWeight = FontWeight.Bold)
                                }
                            }

                            PrimaryButton(
                                text = "Gunakan Tugas",
                                icon = Icons.Rounded.Assignment,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gunakan_untuk_tugas_button"),
                                enabled = selectedIndices.isNotEmpty(),
                                onClick = {
                                    val selectedItems = selectedIndices.map { generatedList[it] }
                                    onUseForAssignment(selectedItems)
                                },
                            )
                        }
                    }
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
                // Config Generator Card
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = RoyalBlue)
                                    Text(
                                        text = "Generator Matematika SD",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Slate900,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                MapelBadge(mapel = "Matematika")
                            }

                            Text(
                                text = "Pilih kategori dan parameter rumus matematika. Soal akan dibuat secara terstruktur dan terverifikasi tanpa AI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )

                            // Dropdown Kategori Template
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Kategori Operasi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                var expanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                    OutlinedTextField(
                                        value = selectedKategori.label,
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        KategoriMathTemplate.values().forEach { kat ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(kat.label, fontWeight = FontWeight.Bold)
                                                        Text(kat.deskripsi, style = MaterialTheme.typography.bodySmall, color = Slate500)
                                                    }
                                                },
                                                onClick = {
                                                    selectedKategori = kat
                                                    expanded = false
                                                },
                                            )
                                        }
                                    }
                                }
                            }

                            // Kesulitan & Tipe Soal
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Kesulitan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    var expanded by remember { mutableStateOf(false) }
                                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                        OutlinedTextField(
                                            value = selectedKesulitan.label,
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(),
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                            TingkatKesulitan.values().forEach { d ->
                                                DropdownMenuItem(
                                                    text = { Text(d.label) },
                                                    onClick = {
                                                        selectedKesulitan = d
                                                        expanded = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Bentuk Soal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    var expanded by remember { mutableStateOf(false) }
                                    val tipeOptions = listOf(TipeSoal.PILIHAN_GANDA, TipeSoal.BENAR_SALAH, TipeSoal.ISIAN_SINGKAT)
                                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                        OutlinedTextField(
                                            value = selectedTipeSoal.label,
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(),
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                            tipeOptions.forEach { t ->
                                                DropdownMenuItem(
                                                    text = { Text(t.label) },
                                                    onClick = {
                                                        selectedTipeSoal = t
                                                        expanded = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Jumlah Soal Chips
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Jumlah Soal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(3, 5, 10, 15, 20).forEach { count ->
                                        val selected = jumlahSoal == count
                                        Surface(
                                            onClick = { jumlahSoal = count },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) RoyalBlueSoft else CardWhite,
                                            border = BorderStroke(1.dp, if (selected) RoyalBlue else CardBorder),
                                        ) {
                                            Text(
                                                text = "$count Soal",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) RoyalBlue else Slate700,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            PrimaryButton(
                                text = if (generatedList.isEmpty()) "Generate Soal Sekarang" else "Generate Ulang Semua",
                                icon = Icons.Rounded.AutoFixHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("generate_soal_button"),
                                onClick = { runGenerate() },
                            )
                        }
                    }
                }

                if (generatedList.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Hasil Generate (${generatedList.size} Soal)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold,
                            )
                            IconButton(
                                onClick = { runGenerate() },
                                modifier = Modifier.testTag("regenerate_all_icon_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Regenerate Semua", tint = RoyalBlue)
                            }
                        }
                    }

                    itemsIndexed(generatedList) { index, item ->
                        val isSelected = index in selectedIndices
                        GeneratedSoalCard(
                            index = index + 1,
                            item = item,
                            isSelected = isSelected,
                            onToggleSelect = {
                                if (isSelected) selectedIndices.remove(index) else selectedIndices.add(index)
                            },
                            onRegenerate = {
                                val fresh = MathTemplateGenerator.regenerateItem(item)
                                generatedList[index] = fresh
                            },
                            onDelete = {
                                generatedList.removeAt(index)
                                selectedIndices.remove(index)
                                val updated = selectedIndices.map { if (it > index) it - 1 else it }
                                selectedIndices.clear()
                                selectedIndices.addAll(updated)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GeneratedSoalCard(
    index: Int,
    item: GeneratedQuestionItem,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onRegenerate: () -> Unit,
    onDelete: () -> Unit,
) {
    PelajariaCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("generated_soal_card_$index"),
        contentPadding = PaddingValues(16.dp),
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
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "No. $index",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalBlue,
                    fontWeight = FontWeight.Bold,
                )
                StatusPillBadge(
                    text = item.template.label,
                    textColor = RoyalBlue,
                    backgroundColor = RoyalBlueSoft,
                )
                StatusPillBadge(
                    text = item.tingkatKesulitan.label,
                    textColor = EmeraldGreen,
                    backgroundColor = EmeraldGreenSoft,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onRegenerate,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("regenerate_item_$index"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Regenerate Soal Ini", tint = RoyalBlue, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_item_$index"),
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus Soal", tint = ErrorRed, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.pertanyaan,
            style = MaterialTheme.typography.bodyLarge,
            color = Slate900,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (item.pilihan.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                item.pilihan.forEachIndexed { optIdx, optText ->
                    val isCorrect = optIdx == item.kunciJawabanIndex
                    val optLabel = listOf("A", "B", "C", "D").getOrElse(optIdx) { "${optIdx + 1}" }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "$optLabel. $optText",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCorrect) EmeraldGreen else Slate700,
                            fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        if (isCorrect) {
                            StatusPillBadge(
                                text = "Kunci",
                                textColor = EmeraldGreen,
                                backgroundColor = EmeraldGreenSoft,
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Kunci Jawaban: ${item.kunciJawabanTeks}",
                style = MaterialTheme.typography.bodyMedium,
                color = EmeraldGreen,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = Slate200.copy(alpha = 0.45f),
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Pembahasan:",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalBlue,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.pembahasan,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700,
                )
            }
        }
    }
}
