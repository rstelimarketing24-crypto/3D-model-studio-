package com.example.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BackgroundMode
import com.example.model.StudioUiState
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioSliderRow
import com.example.ui.components.StudioSwitchRow
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.StudioViewModel

private val TintSwatches = listOf(
  "#ffffff" to "Original",
  "#f472b6" to "Nisha Rose",
  "#38bdf8" to "Holo Cyan",
  "#b7f34a" to "Studio Lime",
  "#fbbf24" to "Gold",
)

private val HoloSwatches = listOf(
  "#38bdf8" to "Cyan",
  "#b7f34a" to "Lime",
  "#f472b6" to "Rose",
  "#fbbf24" to "Amber",
)

@Composable
fun MeshPbrTab(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    StudioCard(
      title = "Topology & Retopo Optimizer",
      subtitle = if (uiState.modelStats.isUnder15Mb) {
        "Ready: ${uiState.modelStats.estimatedSizeMb} MB (< 15 MB target)"
      } else {
        "Large mesh: ${uiState.modelStats.estimatedSizeMb} MB — simplify below 15 MB"
      },
      trailing = {
        Text(
          text = "${uiState.modelStats.vertices} verts",
          style = MaterialTheme.typography.labelMedium,
          color = if (uiState.modelStats.isUnder15Mb) SuccessGreen else WarningAmber,
        )
      },
    ) {
      StudioSliderRow(
        label = "Polygon Density",
        valueText = "${(uiState.meshQualitySlider * 100).toInt()}%",
        value = uiState.meshQualitySlider,
        valueRange = 0.30f..1.0f,
        onValueChange = { viewModel.applyDecimate(it) },
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = { viewModel.applyDecimate(0.48f) },
          modifier = Modifier.weight(1f).testTag("low_poly_optimize_btn"),
        ) {
          Icon(Icons.Filled.Compress, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Low-Poly <15MB", style = MaterialTheme.typography.labelMedium)
        }
        OutlinedButton(
          onClick = { viewModel.centerAndGroundModel() },
          modifier = Modifier.weight(1f).testTag("center_ground_btn"),
        ) {
          Icon(Icons.Filled.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Center Y=0", style = MaterialTheme.typography.labelMedium)
        }
      }
      StudioSwitchRow(
        label = "Faceted Low-Poly Shading",
        checked = uiState.flatShading,
        onCheckedChange = viewModel::setFlatShading,
      )
    }

    StudioCard(
      title = "PBR Material & Hologram Color",
      subtitle = "Tune surface roughness, metalness, tint & glow",
    ) {
      Text("Material Tint", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TintSwatches.forEach { (hex, name) ->
          val selected = uiState.tintHex.equals(hex, ignoreCase = true)
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(Color(android.graphics.Color.parseColor(hex)))
              .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray,
                shape = CircleShape,
              )
              .clickable { viewModel.updatePbr(tintHex = hex) }
              .testTag("tint_$name"),
          )
        }
      }

      StudioSliderRow(
        label = "Roughness",
        valueText = String.format("%.2f", uiState.roughness),
        value = uiState.roughness,
        valueRange = 0.05f..1.0f,
        onValueChange = { viewModel.updatePbr(roughness = it) },
      )
      StudioSliderRow(
        label = "Metalness",
        valueText = String.format("%.2f", uiState.metalness),
        value = uiState.metalness,
        valueRange = 0.0f..1.0f,
        onValueChange = { viewModel.updatePbr(metalness = it) },
      )
      StudioSliderRow(
        label = "Emissive Glow",
        valueText = String.format("%.2f", uiState.emissiveIntensity),
        value = uiState.emissiveIntensity,
        valueRange = 0.0f..1.5f,
        onValueChange = { viewModel.updatePbr(emissive = it) },
      )

      Text("Hologram Beam Color", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HoloSwatches.forEach { (hex, name) ->
          val selected = uiState.holoColorHex.equals(hex, ignoreCase = true)
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(Color(android.graphics.Color.parseColor(hex)))
              .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Color.White else Color.Transparent,
                shape = CircleShape,
              )
              .clickable { viewModel.updatePbr(holoHex = hex) }
              .testTag("holo_color_$name"),
          )
        }
      }
    }

    StudioCard(
      title = "Studio Backdrop & Lighting",
      subtitle = "Control scene background, key light & helpers",
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BackgroundMode.entries.forEach { bg ->
          FilterChip(
            selected = uiState.backgroundMode == bg,
            onClick = { viewModel.setBackgroundMode(bg) },
            label = { Text(bg.label) },
            modifier = Modifier.testTag("bg_chip_${bg.bridgeValue}"),
          )
        }
      }
      StudioSliderRow(
        label = "Key Light Intensity",
        valueText = String.format("%.1f", uiState.lightIntensity),
        value = uiState.lightIntensity,
        valueRange = 0.0f..6.0f,
        onValueChange = { viewModel.updateLighting(it, uiState.exposure, uiState.showShadows) },
      )
      StudioSliderRow(
        label = "Tone Exposure",
        valueText = String.format("%.2f", uiState.exposure),
        value = uiState.exposure,
        valueRange = 0.3f..2.5f,
        onValueChange = { viewModel.updateLighting(uiState.lightIntensity, it, uiState.showShadows) },
      )
      StudioSwitchRow(
        label = "Ground Shadows",
        checked = uiState.showShadows,
        onCheckedChange = { viewModel.updateLighting(uiState.lightIntensity, uiState.exposure, it) },
      )
      StudioSwitchRow(
        label = "Floor Grid",
        checked = uiState.showGrid,
        onCheckedChange = { viewModel.updateHelpers(it, uiState.showBoundingBox, uiState.showSkeleton) },
      )
      StudioSwitchRow(
        label = "Bounding Box",
        checked = uiState.showBoundingBox,
        onCheckedChange = { viewModel.updateHelpers(uiState.showGrid, it, uiState.showSkeleton) },
      )
    }
  }
}
