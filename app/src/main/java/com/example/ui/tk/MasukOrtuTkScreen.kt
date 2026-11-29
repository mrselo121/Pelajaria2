package com.example.ui.tk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.QrCode2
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CustomTopBar
import com.example.ui.components.PelajariaCard
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.CardBorder
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SecondaryTealSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SoftOffWhite

@Composable
fun MasukOrtuTkScreen(
    onBackClick: () -> Unit,
    onLihatPerkembangan: (kodeOrtu: String) -> Unit,
) {
    var kodeOrtu by remember { mutableStateOf("") }

    Scaffold(
        containerColor = SoftOffWhite,
        topBar = {
            CustomTopBar(
                title = "Portal Orang Tua TK",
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
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ortu_pantau),
                    contentDescription = "Ilustrasi orang tua melihat perkembangan anak TK",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Pantau Tumbuh Kembang Anak",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Lihat kegiatan bermain, foto aktivitas, kehadiran, dan catatan perkembangan buah hati Anda di TK.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SecondaryTealSoft,
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = SecondaryTeal,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Masukkan Kode Anak TK dari Guru Kelas (contoh: TK-1024 untuk Arka di TK A Matahari atau TK-2041 untuk Bima di TK B Pelangi).",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate700,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PelajariaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = kodeOrtu,
                            onValueChange = { kodeOrtu = it.uppercase().take(12) },
                            label = { Text("Kode Pantau Anak TK") },
                            placeholder = { Text("Contoh: TK-1024") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = null,
                                    tint = SecondaryTeal,
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_kode_ortu_tk"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SecondaryTeal,
                                unfocusedBorderColor = CardBorder,
                            ),
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { kodeOrtu = "TK-1024" },
                                shape = RoundedCornerShape(50.dp),
                                color = SoftOffWhite,
                                border = BorderStroke(1.dp, CardBorder),
                            ) {
                                Text(
                                    text = "Arka (TK-1024)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryTeal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            Surface(
                                onClick = { kodeOrtu = "TK-2041" },
                                shape = RoundedCornerShape(50.dp),
                                color = SoftOffWhite,
                                border = BorderStroke(1.dp, CardBorder),
                            ) {
                                Text(
                                    text = "Bima (TK-2041)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryTeal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }

                        PrimaryButton(
                            text = "Lihat Aktivitas & Perkembangan",
                            icon = Icons.Rounded.FamilyRestroom,
                            containerColor = SecondaryTeal,
                            testTag = "masuk_ortu_tk_button",
                            onClick = {
                                onLihatPerkembangan(kodeOrtu.ifBlank { "TK-1024" })
                            },
                        )
                    }
                }
            }
        }
    }
}
