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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BankSoalAccessPolicy
import com.example.data.PenggunaBankSoal
import com.example.model.BankSoalItem
import com.example.model.FilterBankSoal
import com.example.model.PeranPenggunaSekolah
import com.example.model.TingkatKesulitan
import com.example.model.TipeSoal
import com.example.ui.PelajariaUiState
import com.example.ui.components.MapelBadge
import com.example.ui.components.MapelThemeHelper
import com.example.ui.components.PelajariaCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

data class BankSoalScreenState(
    val currentUser: PenggunaBankSoal,
    val daftarSoal: List<BankSoalItem>,
    val filter: FilterBankSoal,
    val pendingMessage: String?,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BankSoalScreen(
    uiState: PelajariaUiState,
    isWaliKelas: Boolean,
    onBackClick: () -> Unit,
    onAddSoal: (BankSoalItem) -> Unit,
    onUpdateSoal: (BankSoalItem) -> Unit,
    onDeleteSoal: (String) -> Unit,
    onFilterChange: (FilterBankSoal) -> Unit,
    onMessageShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentUserId = if (isWaliKelas) "wali-kelas-4b" else uiState.akunGuruMapel.id
    val currentNama = if (isWaliKelas) uiState.kelas.waliKelas else uiState.akunGuruMapel.nama
    val currentPeran = if (isWaliKelas) PeranPenggunaSekolah.WALI_KELAS else PeranPenggunaSekolah.GURU_MAPEL
    val currentUser = remember(currentUserId, currentNama, currentPeran) {
        PenggunaBankSoal(currentUserId, currentNama, currentPeran)
    }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<BankSoalItem?>(null) }
    var searchQuery by remember { mutableStateOf(uiState.filterBankSoal.query) }

    LaunchedEffect(uiState.pendingTeacherMessage) {
        val msg = uiState.pendingTeacherMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onMessageShown()
        }
    }

    Scaffold(
        containerColor = SoftOffWhite,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Bank Soal Sekolah",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("bank_soal_back_button"),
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showFormDialog = true
                },
                modifier = Modifier.testTag("fab_tambah_bank_soal"),
                containerColor = RoyalBlue,
                contentColor = androidx.compose.ui.graphics.Color.White,
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Tambah Soal",
                )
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
                // Search & Filter Box
                item {
                    PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { query ->
                                    searchQuery = query
                                    onFilterChange(uiState.filterBankSoal.copy(query = query))
                                },
                                placeholder = { Text("Cari pertanyaan, topik, atau pembuat...") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Slate500)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bank_soal_search_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalBlue,
                                    unfocusedBorderColor = CardBorder,
                                ),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                // Mapel Filter Chips
                                val mapelList = listOf("Semua", "IPA", "Matematika", "Bahasa Indonesia", "IPS")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    mapelList.forEach { mapelOpt ->
                                        val selected = if (mapelOpt == "Semua") {
                                            uiState.filterBankSoal.mapel == null
                                        } else {
                                            uiState.filterBankSoal.mapel.equals(mapelOpt, ignoreCase = true)
                                        }
                                        Surface(
                                            onClick = {
                                                val newMapel = if (mapelOpt == "Semua") null else mapelOpt
                                                onFilterChange(uiState.filterBankSoal.copy(mapel = newMapel))
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) RoyalBlueSoft else CardWhite,
                                            border = BorderStroke(1.dp, if (selected) RoyalBlue else CardBorder),
                                        ) {
                                            Text(
                                                text = mapelOpt,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) RoyalBlue else Slate700,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Daftar Soal (${uiState.daftarBankSoal.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                if (uiState.daftarBankSoal.isEmpty()) {
                    item {
                        PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "Belum ada soal ditemukan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Gunakan tombol tambah (+) di sudut kanan bawah untuk membuat soal baru.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.daftarBankSoal, key = { it.id }) { item ->
                        BankSoalCard(
                            item = item,
                            currentUser = currentUser,
                            onEdit = {
                                editingItem = item
                                showFormDialog = true
                            },
                            onDelete = {
                                onDeleteSoal(item.id)
                            },
                        )
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        BankSoalFormDialog(
            initialItem = editingItem,
            currentUser = currentUser,
            onDismiss = { showFormDialog = false },
            onSave = { savedItem ->
                if (editingItem == null) {
                    onAddSoal(savedItem)
                } else {
                    onUpdateSoal(savedItem)
                }
                showFormDialog = false
            },
        )
    }
}

@Composable
private fun BankSoalCard(
    item: BankSoalItem,
    currentUser: PenggunaBankSoal,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val canModify = BankSoalAccessPolicy.canEditOrDelete(item, currentUser)
    val mapelStyle = MapelThemeHelper.getStyle(item.mapel)

    PelajariaCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bank_soal_item_${item.id}"),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MapelBadge(mapel = item.mapel)
                StatusPillBadge(
                    text = item.tipeSoal.label,
                    textColor = RoyalBlue,
                    backgroundColor = RoyalBlueSoft,
                )
                StatusPillBadge(
                    text = item.tingkatKesulitan.label,
                    textColor = mapelStyle.accentColor,
                    backgroundColor = mapelStyle.backgroundColor,
                )
            }

            if (canModify) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("edit_soal_${item.id}"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Soal", tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("delete_soal_${item.id}"),
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus Soal", tint = ErrorRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.pertanyaan,
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (item.pilihan.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                item.pilihan.forEachIndexed { idx, opsi ->
                    val isCorrect = if (item.tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS) {
                        idx in item.kunciJawabanIndices
                    } else {
                        idx == item.kunciJawabanIndex
                    }
                    val optionLabel = listOf("A", "B", "C", "D", "E").getOrElse(idx) { "${idx + 1}" }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "$optionLabel. $opsi",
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
        } else if (item.kunciJawabanTeks.isNotBlank()) {
            Text(
                text = "Kunci/Panduan: ${item.kunciJawabanTeks}",
                style = MaterialTheme.typography.bodyMedium,
                color = EmeraldGreen,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Topik: ${item.babAtauTopik}",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
            )
            Text(
                text = "Oleh: ${item.namaPembuat}",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BankSoalFormDialog(
    initialItem: BankSoalItem?,
    currentUser: PenggunaBankSoal,
    onDismiss: () -> Unit,
    onSave: (BankSoalItem) -> Unit,
) {
    var mapel by remember { mutableStateOf(initialItem?.mapel ?: "IPA") }
    var babTopik by remember { mutableStateOf(initialItem?.babAtauTopik ?: "Bagian Tumbuhan") }
    var tingkatKesulitan by remember { mutableStateOf(initialItem?.tingkatKesulitan ?: TingkatKesulitan.SEDANG) }
    var tipeSoal by remember { mutableStateOf(initialItem?.tipeSoal ?: TipeSoal.PILIHAN_GANDA) }
    var pertanyaan by remember { mutableStateOf(initialItem?.pertanyaan.orEmpty()) }
    var opsiList by remember {
        mutableStateOf(
            initialItem?.pilihan.takeIf { !it.isNullOrEmpty() } ?: listOf("Opsi A", "Opsi B", "Opsi C", "Opsi D"),
        )
    }
    var kunciIndex by remember { mutableIntStateOf(initialItem?.kunciJawabanIndex ?: 0) }
    var kunciIndices by remember {
        mutableStateOf(
            initialItem?.kunciJawabanIndices?.toMutableSet() ?: mutableSetOf(0),
        )
    }
    var kunciTeks by remember { mutableStateOf(initialItem?.kunciJawabanTeks.orEmpty()) }
    var pembahasan by remember { mutableStateOf(initialItem?.pembahasan.orEmpty()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val mapelOptions = listOf("IPA", "Matematika", "Bahasa Indonesia", "IPS", "PPKn")
    val tipeSoalOptions = TipeSoal.values().toList()
    val kesulitanOptions = TingkatKesulitan.values().toList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialItem == null) "Tambah Soal Baru" else "Edit Soal Bank",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                if (errorMessage != null) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = ErrorRedSoft,
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Mata Pelajaran", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                            OutlinedTextField(
                                value = mapel,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                shape = RoundedCornerShape(10.dp),
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                mapelOptions.forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(m) },
                                        onClick = {
                                            mapel = m
                                            expanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Bab / Topik", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = babTopik,
                            onValueChange = { babTopik = it },
                            placeholder = { Text("Contoh: Pecahan Sederhana") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Tipe Soal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            var expanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                OutlinedTextField(
                                    value = tipeSoal.label,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    tipeSoalOptions.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text(t.label) },
                                            onClick = {
                                                tipeSoal = t
                                                if (t == TipeSoal.BENAR_SALAH) {
                                                    opsiList = listOf("Benar", "Salah")
                                                }
                                                expanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Kesulitan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            var expanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                OutlinedTextField(
                                    value = tingkatKesulitan.label,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    kesulitanOptions.forEach { k ->
                                        DropdownMenuItem(
                                            text = { Text(k.label) },
                                            onClick = {
                                                tingkatKesulitan = k
                                                expanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pertanyaan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = pertanyaan,
                            onValueChange = { pertanyaan = it },
                            placeholder = { Text("Tuliskan bunyi pertanyaan soal...") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_pertanyaan_input"),
                            shape = RoundedCornerShape(10.dp),
                        )
                    }
                }

                if (tipeSoal == TipeSoal.PILIHAN_GANDA || tipeSoal == TipeSoal.PILIHAN_GANDA_KOMPLEKS) {
                    item {
                        Text("Pilihan Jawaban", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    items(opsiList.size) { idx ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (tipeSoal == TipeSoal.PILIHAN_GANDA) {
                                RadioButton(
                                    selected = kunciIndex == idx,
                                    onClick = { kunciIndex = idx },
                                )
                            } else {
                                Checkbox(
                                    checked = idx in kunciIndices,
                                    onCheckedChange = { checked ->
                                        if (checked) kunciIndices.add(idx) else kunciIndices.remove(idx)
                                    },
                                )
                            }
                            OutlinedTextField(
                                value = opsiList[idx],
                                onValueChange = { text ->
                                    val updated = opsiList.toMutableList()
                                    updated[idx] = text
                                    opsiList = updated
                                },
                                placeholder = { Text("Opsi ${idx + 1}") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("form_opsi_$idx"),
                                shape = RoundedCornerShape(10.dp),
                            )
                            if (opsiList.size > 2) {
                                IconButton(
                                    onClick = {
                                        val updated = opsiList.toMutableList()
                                        updated.removeAt(idx)
                                        opsiList = updated
                                    },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus Opsi", tint = ErrorRed)
                                }
                            }
                        }
                    }
                    item {
                        if (opsiList.size < 6) {
                            TextButton(onClick = { opsiList = opsiList + "Opsi Baru" }) {
                                Text("+ Tambah Opsi Pilihan")
                            }
                        }
                    }
                } else if (tipeSoal == TipeSoal.BENAR_SALAH) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Kunci Jawaban Benar / Salah", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = kunciIndex == 0, onClick = { kunciIndex = 0 })
                                    Text("Benar")
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = kunciIndex == 1, onClick = { kunciIndex = 1 })
                                    Text("Salah")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Kunci Jawaban / Panduan Penilaian", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = kunciTeks,
                                onValueChange = { kunciTeks = it },
                                placeholder = { Text("Tuliskan kunci jawaban singkat atau panduan koreksi...") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pembahasan (Opsional)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = pembahasan,
                            onValueChange = { pembahasan = it },
                            placeholder = { Text("Tuliskan pembahasan atau penjelasan jawaban...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Simpan Soal",
                testTag = "simpan_bank_soal_button",
                onClick = {
                    val newItem = BankSoalItem(
                        id = initialItem?.id ?: "",
                        kelasTarget = "Kelas 4B",
                        kelasId = "kelas-4b",
                        mapel = mapel,
                        babAtauTopik = babTopik,
                        tingkatKesulitan = tingkatKesulitan,
                        tipeSoal = tipeSoal,
                        pertanyaan = pertanyaan,
                        pilihan = opsiList,
                        kunciJawabanIndex = kunciIndex,
                        kunciJawabanIndices = kunciIndices,
                        kunciJawabanTeks = kunciTeks,
                        pembahasan = pembahasan,
                        pembuatId = currentUser.id,
                        namaPembuat = currentUser.nama,
                        peranPembuat = currentUser.peran,
                        dibuatPadaMillis = initialItem?.dibuatPadaMillis ?: System.currentTimeMillis(),
                    )
                    val error = com.example.data.BankSoalValidator.validate(newItem)
                    if (error != null) {
                        errorMessage = error
                    } else {
                        onSave(newItem)
                    }
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
