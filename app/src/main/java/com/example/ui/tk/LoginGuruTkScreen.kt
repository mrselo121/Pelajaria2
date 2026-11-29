package com.example.ui.tk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.GuruTk
import com.example.model.KelasTk
import com.example.model.RoleTk
import com.example.ui.components.CustomTopBar
import com.example.ui.components.PelajariaCard
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SecondaryTealSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

@Composable
fun LoginGuruTkScreen(
    roleTk: RoleTk,
    daftarGuruTk: List<GuruTk>,
    daftarKelasTk: List<KelasTk>,
    onBackClick: () -> Unit,
    onLoginSuccess: (guruId: String) -> Unit,
) {
    val guruSesuaiRole = remember(daftarGuruTk, roleTk) {
        daftarGuruTk.filter { it.role == roleTk }
    }
    var selectedGuruId by remember(guruSesuaiRole) {
        mutableStateOf(guruSesuaiRole.firstOrNull()?.id.orEmpty())
    }
    var password by remember { mutableStateOf("") }

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            CustomTopBar(
                title = if (roleTk == RoleTk.GURU_KELAS) "Masuk Guru Kelas TK" else "Masuk Guru Pendamping TK",
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = SecondaryTealSoft,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (roleTk == RoleTk.GURU_KELAS) {
                                Icons.Rounded.VolunteerActivism
                            } else {
                                Icons.Rounded.Diversity3
                            },
                            contentDescription = null,
                            tint = SecondaryTeal,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (roleTk == RoleTk.GURU_KELAS) {
                        "Pilih Akun Guru Kelas"
                    } else {
                        "Masuk Sebagai Guru Pendamping"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (roleTk == RoleTk.GURU_KELAS) {
                        "Pilih akun guru kelas TK Anda untuk mulai mencatat kegiatan & perkembangan anak."
                    } else {
                        "Guru pendamping dapat mengakses seluruh kelas TK yang menjadi penugasannya."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    guruSesuaiRole.forEach { guru ->
                        val isSelected = selectedGuruId == guru.id
                        val kelasNames = when (guru.role) {
                            RoleTk.GURU_KELAS -> daftarKelasTk.filter { it.guruKelasId == guru.id }
                            RoleTk.GURU_PENDAMPING -> daftarKelasTk.filter { it.guruPendampingId == guru.id }
                        }.joinToString(" & ") { "${it.kelompok} ${it.nama}" }

                        Surface(
                            onClick = { selectedGuruId = guru.id },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pilih_akun_tk_${guru.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) SecondaryTealSoft else CardWhite,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) SecondaryTeal else CardBorder,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = guru.nama,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Slate900,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = kelasNames,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryTeal,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = guru.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500,
                                    )
                                }

                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = SecondaryTeal,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Kata Sandi") },
                            placeholder = { Text("••••••••") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = SecondaryTeal,
                                )
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SecondaryTeal,
                                unfocusedBorderColor = CardBorder,
                            ),
                        )

                        PrimaryButton(
                            text = "Masuk Kelas TK",
                            icon = Icons.AutoMirrored.Rounded.Login,
                            containerColor = SecondaryTeal,
                            testTag = "login_guru_tk_button",
                            onClick = { onLoginSuccess(selectedGuruId) },
                        )
                    }
                }
            }
        }
    }
}
