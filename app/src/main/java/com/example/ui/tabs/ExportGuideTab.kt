package com.example.ui.tabs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ExportFormat
import com.example.model.StudioUiState
import com.example.ui.components.StudioCard
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.StudioViewModel

private val WorkflowChecklist = listOf(
  "1. टूल चुनें: Tripo3D (tripo3d.ai) या Meshy (meshy.ai) पर इमेज-टू-3D चुनें।",
  "2. साफ़ फोटो डालें: निशा की सामने की पूरी लंबाई की फोटो (और Front/Side/Back multi-view)।",
  "3. पोज़ चुनें: A-Pose या T-Pose चुनें ताकि हाथ शरीर से दूर रहें और rigging आसान हो।",
  "4. Auto-Rig चालू करें: 17-bone Humanoid skeleton जोड़ें ताकि सिर, हाथ और पैर हिल सकें।",
  "5. < 15 MB Export: .glb फ़ॉर्मेट चुनें और Low/Medium quality से 15 MB से कम रखें।",
  "6. होलोग्राम में चलाएँ: Import करके Hologram + Talking Jaw से बोलने और चलने वाला रूप देखें।",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportGuideTab(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  val saveDocumentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/octet-stream")
  ) { uri ->
    if (uri != null) viewModel.saveExportedModelToUri(uri)
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    StudioCard(
      title = "Character Profile",
      subtitle = "Metadata embedded in exported file names & shares",
    ) {
      OutlinedTextField(
        value = uiState.characterName,
        onValueChange = viewModel::updateCharacterName,
        label = { Text("Character Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("character_name_input"),
      )
      OutlinedTextField(
        value = uiState.characterNotes,
        onValueChange = viewModel::updateCharacterNotes,
        label = { Text("Outfit & Appearance Notes") },
        minLines = 2,
        modifier = Modifier.fillMaxWidth().testTag("character_notes_input"),
      )
    }

    StudioCard(
      title = "Export 3D Model (.GLB / .GLTF / .OBJ / .STL)",
      subtitle = "Exports rigged skeleton & animations when .GLB / .GLTF is selected",
      trailing = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (uiState.modelStats.isUnder15Mb) Icons.Filled.CheckCircle else Icons.Filled.Warning,
            contentDescription = null,
            tint = if (uiState.modelStats.isUnder15Mb) SuccessGreen else WarningAmber,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "${uiState.modelStats.estimatedSizeMb} MB",
            style = MaterialTheme.typography.labelMedium,
            color = if (uiState.modelStats.isUnder15Mb) SuccessGreen else WarningAmber,
          )
        }
      },
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ExportFormat.entries.forEach { fmt ->
          FilterChip(
            selected = uiState.selectedExportFormat == fmt,
            onClick = { viewModel.setExportFormat(fmt) },
            label = { Text(fmt.label) },
            modifier = Modifier.testTag("export_fmt_${fmt.ext}"),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = { viewModel.shareExportedModel() },
          modifier = Modifier.weight(1f).testTag("share_model_btn"),
        ) {
          Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Share .${uiState.selectedExportFormat.ext.uppercase()}")
        }
        OutlinedButton(
          onClick = {
            val clean = uiState.characterName.ifBlank { "character" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            saveDocumentLauncher.launch("${clean}_rigged.${uiState.selectedExportFormat.ext}")
          },
          modifier = Modifier.weight(1f).testTag("save_model_btn"),
        ) {
          Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Save File")
        }
      }
    }

    StudioCard(
      title = "Nisha 3D & Hologram Guide (कदम-दर-कदम)",
      subtitle = "Complete workflow + ARKit blendshape notes",
    ) {
      WorkflowChecklist.forEachIndexed { idx, stepText ->
        val done = uiState.checklistCompleted.contains(idx)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.toggleChecklistStep(idx) }
            .padding(vertical = 4.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp).padding(top = 2.dp),
          )
          Text(
            text = stepText,
            style = MaterialTheme.typography.bodySmall,
            color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, StudioOutline),
      ) {
        Text(
          text = "नोट: छोटी शीट इमेज (90×260 px) से चेहरा धुँधला बन सकता है, इसलिए Create टैब से clean prompt लेकर बड़ी फ़ोटो बनाएँ। बोलते समय हल्की जबड़े व सिर-हाथ की हरकत built-in है; पूरे असली होंठ-सिंक (lip-sync) के लिए ARKit blendshapes वाले मॉडल (Ready Player Me / MetaHuman) का उपयोग करें।",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(10.dp),
        )
      }
    }
  }
}
