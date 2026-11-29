package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.BahasaAccent
import com.example.ui.theme.BahasaBackground
import com.example.ui.theme.IpaAccent
import com.example.ui.theme.IpaBackground
import com.example.ui.theme.IpsAccent
import com.example.ui.theme.IpsBackground
import com.example.ui.theme.MatematikaAccent
import com.example.ui.theme.MatematikaBackground

data class MapelVisualStyle(
    val label: String,
    val accentColor: Color,
    val backgroundColor: Color,
    val icon: ImageVector,
)

object MapelThemeHelper {
    fun getStyle(mapel: String): MapelVisualStyle {
        val normalized = mapel.trim().lowercase()
        return when {
            normalized.contains("ipa") || normalized.contains("sains") -> MapelVisualStyle(
                label = mapel.ifBlank { "IPA" },
                accentColor = IpaAccent,
                backgroundColor = IpaBackground,
                icon = Icons.Rounded.Science,
            )
            normalized.contains("matematika") || normalized.contains("mtk") -> MapelVisualStyle(
                label = mapel.ifBlank { "Matematika" },
                accentColor = MatematikaAccent,
                backgroundColor = MatematikaBackground,
                icon = Icons.Rounded.Calculate,
            )
            normalized.contains("bahasa") || normalized.contains("indo") -> MapelVisualStyle(
                label = mapel.ifBlank { "Bahasa Indonesia" },
                accentColor = BahasaAccent,
                backgroundColor = BahasaBackground,
                icon = Icons.Rounded.MenuBook,
            )
            else -> MapelVisualStyle(
                label = mapel.ifBlank { "IPS" },
                accentColor = IpsAccent,
                backgroundColor = IpsBackground,
                icon = Icons.Rounded.Public,
            )
        }
    }

    val filterOptions = listOf("Semua", "IPA", "Matematika", "Bahasa Indonesia", "IPS")
}
