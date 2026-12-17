package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CrimsonFlame
import com.example.ui.theme.CrownGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LightCyan
import com.example.ui.theme.LightMagenta
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonRoyalBlue

@Composable
fun ThemeScreen(
  selectedTheme: AppThemeMode,
  onSelectTheme: (AppThemeMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Calculator Themes",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "Customize the neon glow & color palette for @tomff-9x CW Scientific.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(4.dp))

      AppThemeMode.entries.forEach { mode ->
        val isSelected = mode == selectedTheme
        val swatchColors = when (mode) {
          AppThemeMode.COSMIC_NEON -> listOf(ElectricCyan, NeonRoyalBlue, NeonMagenta)
          AppThemeMode.TOMFF_FIRE_ICE -> listOf(ElectricCyan, CrownGold, CrimsonFlame)
          AppThemeMode.EMERALD_CYBER -> listOf(EmeraldNeon, ElectricCyan, Color(0xFF0A1914))
          AppThemeMode.SOLAR_GOLD -> listOf(CrownGold, CrimsonFlame, Color(0xFF121626))
          AppThemeMode.LIGHT -> listOf(LightCyan, LightMagenta, Color(0xFFF2F6FC))
        }

        Surface(
          onClick = { onSelectTheme(mode) },
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            brush = if (isSelected) {
              Brush.horizontalGradient(swatchColors)
            } else {
              Brush.horizontalGradient(
                listOf(
                  MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                  MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                ),
              )
            },
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_option_${mode.name.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
              swatchColors.forEach { swatch ->
                Box(
                  modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(swatch)
                    .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                )
              }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = mode.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            if (isSelected) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
              )
            }
          }
        }
      }
    }
  }
}
