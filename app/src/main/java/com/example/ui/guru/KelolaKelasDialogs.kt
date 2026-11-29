package com.example.ui.guru

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AkunGuruMapel
import com.example.model.Murid
import com.example.model.PenugasanGuruMapel
import com.example.ui.components.MapelBadge
import com.example.ui.components.MapelThemeHelper
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900

@Composable
fun MuridFormDialog(
    initialMurid: Murid?,
    onDismiss: () -> Unit,
    onSave: (
        namaLengkap: String,
        namaPanggilan: String,
        nis: String,
        password: String,
        kodeOrtu: String,
    ) -> Boolean,
) {
    val isEdit = initialMurid != null
    var namaLengkap by remember { mutableStateOf(initialMurid?.namaLengkap.orEmpty()) }
    var namaPanggilan by remember { mutableStateOf(initialMurid?.nama.orEmpty()) }
    var nis by remember { mutableStateOf(initialMurid?.nis.orEmpty()) }
    var password by remember { mutableStateOf(initialMurid?.password.orEmpty()) }
    var kodeOrtu by remember { mutableStateOf(initialMurid?.kodeOrtu.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (isEdit) "Edit Data Murid" else "Tambah Murid Baru",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = namaLengkap,
                    onValueChange = {
                        namaLengkap = it
                        errorMsg = null
                    },
                    label = { Text("Nama Lengkap") },
                    placeholder = { Text("Contoh: Budi Santoso") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_nama_lengkap_murid"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                OutlinedTextField(
                    value = namaPanggilan,
                    onValueChange = { namaPanggilan = it },
                    label = { Text("Nama Panggilan") },
                    placeholder = { Text("Otomatis dari nama depan jika kosong") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_nama_panggilan_murid"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                OutlinedTextField(
                    value = nis,
                    onValueChange = {
                        nis = it.filter { ch -> ch.isDigit() }.take(12)
                        errorMsg = null
                    },
                    label = { Text("NIS (Nomor Induk Siswa)") },
                    placeholder = { Text("Contoh: 20240106") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_nis_murid"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi Akun") },
                    placeholder = { Text("Contoh: budi123") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_password_murid"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                OutlinedTextField(
                    value = kodeOrtu,
                    onValueChange = { kodeOrtu = it.uppercase().take(12) },
                    label = { Text("Kode Orang Tua") },
                    placeholder = { Text("Contoh: ORTU-4821 (otomatis jika kosong)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_kode_ortu_murid"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (namaLengkap.isBlank() || nis.isBlank()) {
                        errorMsg = "Nama lengkap dan NIS wajib diisi."
                    } else {
                        val saved = onSave(namaLengkap, namaPanggilan, nis, password, kodeOrtu)
                        if (saved) {
                            onDismiss()
                        } else {
                            errorMsg = "NIS sudah terdaftar. Gunakan NIS lain."
                        }
                    }
                },
                modifier = Modifier.testTag("dialog_simpan_murid_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
            ) {
                Text(if (isEdit) "Simpan" else "Tambah")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Slate700)
            }
        },
    )
}

@Composable
fun MuridDetailDialog(
    murid: Murid,
    jumlahMateriDibaca: Int,
    jumlahKuisSelesai: Int,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Detail Murid",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailFieldRow(label = "Nama Lengkap", value = murid.namaLengkap)
                DetailFieldRow(label = "Nama Panggilan", value = murid.nama)
                DetailFieldRow(label = "NIS", value = murid.nis.ifBlank { "-" })
                DetailFieldRow(label = "Kode Orang Tua", value = murid.kodeOrtu.ifBlank { "-" })
                DetailFieldRow(label = "Kata Sandi", value = murid.password.ifBlank { "-" })
                HorizontalDivider(color = CardBorder)
                DetailFieldRow(label = "Materi Dibaca", value = "$jumlahMateriDibaca Materi")
                DetailFieldRow(label = "Latihan Selesai", value = "$jumlahKuisSelesai Latihan")
            }
        },
        confirmButton = {
            Button(
                onClick = onEditClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
            ) {
                Text("Edit Data")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Slate700)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuruMapelFormDialog(
    initialGuru: AkunGuruMapel?,
    initialPenugasan: PenugasanGuruMapel?,
    onDismiss: () -> Unit,
    onSave: (
        nama: String,
        email: String,
        nip: String,
        mapelTerpilih: List<String>,
    ) -> Boolean,
) {
    val isEdit = initialPenugasan != null
    var nama by remember { mutableStateOf(initialGuru?.nama.orEmpty()) }
    var email by remember { mutableStateOf(initialGuru?.email.orEmpty()) }
    var nip by remember { mutableStateOf(initialGuru?.nip.orEmpty()) }
    val selectedMapel = remember {
        mutableStateListOf<String>().apply {
            addAll(initialPenugasan?.mapelDiampu.orEmpty())
        }
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val availableMapel = remember {
        listOf("IPA", "Matematika", "Bahasa Indonesia", "IPS")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (isEdit) "Edit Guru Mata Pelajaran" else "Tambah Guru Mata Pelajaran",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        errorMsg = null
                    },
                    label = { Text("Nama Guru") },
                    placeholder = { Text("Contoh: Pak Andi Wijaya, S.Pd.") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_nama_guru_mapel"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Sekolah") },
                    placeholder = { Text("Contoh: andi@pelajaria.sch.id") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_email_guru_mapel"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                OutlinedTextField(
                    value = nip,
                    onValueChange = { nip = it.filter { ch -> ch.isDigit() }.take(18) },
                    label = { Text("NIP") },
                    placeholder = { Text("Opsional") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_input_nip_guru_mapel"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Mata Pelajaran Diampu",
                    style = MaterialTheme.typography.labelLarge,
                    color = Slate900,
                    fontWeight = FontWeight.SemiBold,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    availableMapel.forEach { mapel ->
                        val isSelected = selectedMapel.contains(mapel)
                        val style = MapelThemeHelper.getStyle(mapel)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedMapel.remove(mapel) else selectedMapel.add(mapel)
                                errorMsg = null
                            },
                            modifier = Modifier.testTag("dialog_mapel_chip_$mapel"),
                            label = {
                                Text(
                                    text = mapel,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = style.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardWhite,
                                selectedContainerColor = style.backgroundColor,
                                selectedLabelColor = style.accentColor,
                                selectedLeadingIconColor = style.accentColor,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = CardBorder,
                                selectedBorderColor = style.accentColor,
                            ),
                        )
                    }
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        nama.isBlank() -> errorMsg = "Nama guru wajib diisi."
                        selectedMapel.isEmpty() -> errorMsg = "Pilih minimal satu mata pelajaran."
                        else -> {
                            onSave(nama, email, nip, selectedMapel.toList())
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.testTag("dialog_simpan_guru_mapel_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
            ) {
                Text(if (isEdit) "Simpan" else "Tambah")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Slate700)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuruMapelDetailDialog(
    guru: AkunGuruMapel,
    penugasan: PenugasanGuruMapel,
    jumlahMateriTerbit: Int,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Detail Guru Mapel",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailFieldRow(label = "Nama Guru", value = guru.nama)
                DetailFieldRow(label = "Email", value = guru.email.ifBlank { "-" })
                DetailFieldRow(label = "NIP", value = guru.nip.ifBlank { "-" })
                DetailFieldRow(label = "Status", value = penugasan.status.label)
                DetailFieldRow(label = "Materi Diterbitkan", value = "$jumlahMateriTerbit Materi")
                HorizontalDivider(color = CardBorder)
                Text(
                    text = "Mata Pelajaran Diampu",
                    style = MaterialTheme.typography.labelMedium,
                    color = Slate500,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    penugasan.mapelDiampu.forEach { mapel ->
                        MapelBadge(mapel = mapel)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onEditClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
            ) {
                Text("Edit Data")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Slate700)
            }
        },
    )
}

@Composable
fun KonfirmasiHapusDialog(
    judul: String,
    pesan: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate700,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("dialog_konfirmasi_hapus_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed,
                    contentColor = Color.White,
                ),
            ) {
                Text("Hapus", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Slate700)
            }
        },
    )
}

@Composable
private fun DetailFieldRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
            modifier = Modifier.weight(0.42f),
        )
        Surface(
            modifier = Modifier.weight(0.58f),
            shape = RoundedCornerShape(8.dp),
            color = RoyalBlueSoft.copy(alpha = 0.45f),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = Slate900,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}
