package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AnimationCategory
import com.example.model.AnimationClipType
import com.example.model.BackgroundMode
import com.example.model.RenderMode
import com.example.model.StudioCatalog
import com.example.model.StudioUiState
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioSliderRow
import com.example.viewmodel.StudioViewModel

private val NishaQuickLines = listOf(
  "नमस्ते! मैं निशा हूँ, आपकी 3D होलोग्राम असिस्टेंट।" to "Hindi Intro",
  "Hello! I am Nisha. Watch me walk, wave, and speak in 3D." to "English Intro",
  "मेरा 3D मॉडल Auto-Rig और Talking Jaw के साथ तैयार है।" to "Status Line",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimateHologramTab(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    StudioCard(
      title = "Talking Hologram Mode (निशा होलोग्राम)",
      subtitle = "Head, hand gestures & subtle jaw movement synced with speech",
      trailing = {
        if (uiState.isSpeaking) {
          Icon(
            Icons.Filled.GraphicEq,
            contentDescription = "Speaking",
            tint = MaterialTheme.colorScheme.secondary,
          )
        }
      },
    ) {
      OutlinedButton(
        onClick = {
          viewModel.setRenderMode(RenderMode.HOLOGRAM)
          viewModel.setBackgroundMode(BackgroundMode.HOLO)
          viewModel.playAnimation(AnimationClipType.TALK)
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
        modifier = Modifier.fillMaxWidth().testTag("activate_hologram_mode_btn"),
      ) {
        Icon(
          Icons.Filled.AutoFixHigh,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          "Activate Sci-Fi Hologram Stage",
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      OutlinedTextField(
        value = uiState.hologramSpeechText,
        onValueChange = viewModel::updateSpeechText,
        label = { Text("Hologram Dialogue (Hindi / English)") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("hologram_speech_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        NishaQuickLines.forEach { (line, label) ->
          AssistChip(
            onClick = { viewModel.updateSpeechText(line) },
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = { viewModel.speakHologram() },
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
          ),
          modifier = Modifier.weight(1f).testTag("speak_hologram_btn"),
        ) {
          Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(if (uiState.isSpeaking) "Speaking…" else "Speak & Move Jaw")
        }
        if (uiState.isSpeaking) {
          OutlinedButton(
            onClick = { viewModel.stopSpeaking() },
            modifier = Modifier.testTag("stop_speaking_btn"),
          ) {
            Icon(Icons.Filled.Stop, contentDescription = "Stop speech")
          }
        }
      }
    }

    StudioCard(
      title = "Animation Library",
      subtitle = "Preview humanoid locomotion, gestures & expressions",
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        AnimationClipType.entries.forEach { clip ->
          val selected = uiState.activeAnimation == clip
          FilterChip(
            selected = selected,
            onClick = { viewModel.playAnimation(clip) },
            label = { Text(clip.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag("anim_chip_${clip.name.lowercase()}"),
          )
        }
      }

      StudioSliderRow(
        label = "Playback Speed",
        valueText = String.format("%.1fx", uiState.animationSpeed),
        value = uiState.animationSpeed,
        valueRange = 0.2f..2.5f,
        onValueChange = viewModel::setAnimationSpeed,
      )
    }

    StudioCard(
      title = "1,000+ Animations Library",
      subtitle = "Active: ${uiState.selectedCatalogAnimName}",
      trailing = {
        Text(
          text = "${StudioCatalog.animations.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
        )
      },
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AnimationCategory.entries.forEach { cat ->
          FilterChip(
            selected = uiState.animCatalogCategory == cat,
            onClick = { viewModel.openAnimCatalog(cat) },
            label = { Text(cat.label) },
            modifier = Modifier.testTag("quick_anim_cat_${cat.familyKey}"),
          )
        }
      }
      Button(
        onClick = { viewModel.openAnimCatalog(null) },
        modifier = Modifier.fillMaxWidth().testTag("browse_1000_anims_btn"),
      ) {
        Icon(Icons.Filled.Animation, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Browse All ${StudioCatalog.animations.size} Animations")
      }
    }
  }
}
