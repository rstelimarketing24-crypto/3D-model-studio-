package com.example.ui.tabs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CloudTaskState
import com.example.model.CreateSourceMode
import com.example.model.ModelCategory
import com.example.model.PoseOption
import com.example.model.QualityTarget
import com.example.model.ReferenceViewSlot
import com.example.model.StudioCatalog
import com.example.model.StudioUiState
import com.example.model.TripoStylePreset
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioSwitchRow
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.StudioViewModel

private const val NISHA_CLEAN_PHOTO_PROMPT =
  "Full-body studio portrait of Nisha, young Indian college woman, standing straight facing the camera in relaxed A-pose with arms slightly away from body, wearing a neat pink traditional kurti and dark trousers, long dark wavy hair behind shoulders, clear sharp facial features, soft even neutral studio lighting, solid plain light grey background, 8k photorealistic character sheet."

@Composable
fun CreateTab(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  var activeSlot by remember { mutableStateOf(ReferenceViewSlot.FRONT) }

  val singlePhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) viewModel.setReferenceImage(activeSlot, uri)
  }

  val multiPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(4)
  ) { uris ->
    if (uris.isNotEmpty()) viewModel.setMultipleReferenceImages(uris)
  }

  val glbFilePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) viewModel.importModelUri(uri)
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Hero Studio Banner + Instant Starter Loaders
    Card(
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, StudioOutline),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Box(modifier = Modifier.fillMaxWidth().height(124.dp)) {
        Image(
          painter = painterResource(id = R.drawable.img_hologram_banner_1797142757086),
          contentDescription = stringResource(id = R.string.cd_studio_banner),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                listOf(Color(0xE60A0E14), Color(0x880A0E14), Color(0x330A0E14))
              )
            )
        )
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "Tripo3D-Style Studio",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Multi-view / Text to 3D · Auto-Rig · Talking Hologram",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { viewModel.loadProceduralCharacter("Nisha_Hologram_Base") },
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier.testTag("load_nisha_base_btn"),
            ) {
              Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Nisha Base", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = { glbFilePicker.launch(arrayOf("*/*")) },
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
              modifier = Modifier.testTag("quick_import_glb_btn"),
            ) {
              Icon(
                Icons.Filled.FileOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                "Import GLB",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
              )
            }
          }
        }
      }
    }

    // 1,000+ Models Library Card
    StudioCard(
      title = "1,000+ 3D Models Library",
      subtitle = "Nature, Buildings, Plants, Characters, Cartoon, Animals, Vehicles & more",
      trailing = {
        Text(
          text = "${StudioCatalog.models.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      },
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ModelCategory.entries.forEach { cat ->
          FilterChip(
            selected = uiState.modelCatalogCategory == cat,
            onClick = { viewModel.openModelCatalog(cat) },
            label = { Text(cat.label) },
            modifier = Modifier.testTag("quick_model_cat_${cat.bridgeKey}"),
          )
        }
      }
      Button(
        onClick = { viewModel.openModelCatalog(null) },
        modifier = Modifier.fillMaxWidth().testTag("browse_1000_models_btn"),
      ) {
        Icon(Icons.Filled.ViewInAr, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Browse All ${StudioCatalog.models.size} 3D Models")
      }
    }

    // Mode Switcher
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      CreateSourceMode.entries.forEachIndexed { index, mode ->
        SegmentedButton(
          selected = uiState.createSourceMode == mode,
          onClick = { viewModel.setCreateSourceMode(mode) },
          shape = SegmentedButtonDefaults.itemShape(index = index, count = CreateSourceMode.entries.size),
          modifier = Modifier.testTag("create_mode_${mode.name.lowercase()}"),
        ) {
          Text(mode.label, style = MaterialTheme.typography.bodySmall)
        }
      }
    }

    when (uiState.createSourceMode) {
      CreateSourceMode.IMAGE_TO_3D -> {
        StudioCard(
          title = "Character Reference Views",
          subtitle = "Front, Side & Back full-body photos (multi-view)",
          trailing = {
            if (uiState.referenceImages.isNotEmpty()) {
              IconButton(
                onClick = { viewModel.clearReferenceImages() },
                modifier = Modifier.testTag("clear_refs_btn"),
              ) {
                Icon(Icons.Filled.Clear, contentDescription = "Clear reference photos")
              }
            }
          },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ReferenceViewSlot.entries.forEach { slot ->
              val uri = uiState.referenceImages[slot]
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(98.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                  .border(
                    width = 1.dp,
                    color = if (uri != null) MaterialTheme.colorScheme.primary else StudioOutline,
                    shape = RoundedCornerShape(12.dp),
                  )
                  .clickable {
                    activeSlot = slot
                    singlePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  }
                  .testTag("ref_slot_${slot.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                if (uri != null) {
                  AsyncImage(
                    model = uri,
                    contentDescription = "${slot.label} reference photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                } else {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(4.dp),
                  ) {
                    Icon(
                      Icons.Filled.AddPhotoAlternate,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp),
                    )
                    Text(
                      text = slot.label,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }

          OutlinedButton(
            onClick = {
              multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth().testTag("pick_multi_photos_btn"),
          ) {
            Text("Pick Multi-View Photos (Front + Side + Back)")
          }
        }
      }

      CreateSourceMode.TEXT_TO_3D -> {
        StudioCard(
          title = "Text to 3D Generator",
          subtitle = "Describe character outfit, pose & style",
        ) {
          OutlinedTextField(
            value = uiState.textPrompt,
            onValueChange = viewModel::updateTextPrompt,
            label = { Text("3D Character Prompt") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth().testTag("text_to_3d_prompt_input"),
          )
          OutlinedTextField(
            value = uiState.negativePrompt,
            onValueChange = viewModel::updateNegativePrompt,
            label = { Text("Negative Prompt") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("negative_prompt_input"),
          )
          Text("Style Preset", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TripoStylePreset.entries.forEach { preset ->
              FilterChip(
                selected = uiState.stylePreset == preset,
                onClick = { viewModel.setStylePreset(preset) },
                label = { Text(preset.label) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("style_chip_${preset.name.lowercase()}"),
              )
            }
          }
        }
      }

      CreateSourceMode.IMPORT_GLB -> {
        StudioCard(
          title = "Import Existing 3D Model",
          subtitle = "Open .glb, .gltf or .obj from Tripo / Meshy / Blender",
        ) {
          Button(
            onClick = { glbFilePicker.launch(arrayOf("*/*")) },
            modifier = Modifier.fillMaxWidth().testTag("import_glb_btn"),
          ) {
            Icon(Icons.Filled.FileOpen, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Choose .GLB / .GLTF / .OBJ File")
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { viewModel.openExternalUrl("https://studio.tripo3d.ai") },
              modifier = Modifier.weight(1f).testTag("open_tripo_web_btn"),
            ) {
              Text("Tripo3D Studio", style = MaterialTheme.typography.labelMedium)
              Spacer(Modifier.width(4.dp))
              Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
            }
            OutlinedButton(
              onClick = { viewModel.openExternalUrl("https://www.meshy.ai") },
              modifier = Modifier.weight(1f).testTag("open_meshy_web_btn"),
            ) {
              Text("Meshy AI", style = MaterialTheme.typography.labelMedium)
              Spacer(Modifier.width(4.dp))
              Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
            }
          }
        }
      }
    }

    // Tripo Generation Options & Generate CTA
    if (uiState.createSourceMode != CreateSourceMode.IMPORT_GLB) {
      StudioCard(
        title = "Generation & Rigging Pipeline",
        subtitle = if (uiState.isTripoKeyConfigured) "Tripo3D Cloud API Ready" else "Offline Studio Mode (Set TRIPO_API_KEY in Secrets for Cloud)",
      ) {
        Text("Character Pose", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PoseOption.entries.forEach { pose ->
            FilterChip(
              selected = uiState.poseOption == pose,
              onClick = { viewModel.setPoseOption(pose) },
              label = { Text(pose.label) },
              modifier = Modifier.testTag("pose_chip_${pose.name.lowercase()}"),
            )
          }
        }

        Text("Target Quality & File Size", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QualityTarget.entries.forEach { q ->
            FilterChip(
              selected = uiState.qualityTarget == q,
              onClick = { viewModel.setQualityTarget(q) },
              label = { Text(q.label) },
              modifier = Modifier.testTag("quality_chip_${q.name.lowercase()}"),
            )
          }
        }

        StudioSwitchRow(
          label = "PBR Textures & Materials",
          checked = uiState.pbrEnabled,
          onCheckedChange = viewModel::setPbrEnabled,
        )
        StudioSwitchRow(
          label = "Auto-Rig Humanoid Skeleton on Load",
          checked = uiState.autoRigOnLoad,
          onCheckedChange = viewModel::setAutoRigOnLoad,
        )

        when (val task = uiState.cloudTaskState) {
          is CloudTaskState.Running -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(task.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
              LinearProgressIndicator(
                progress = { task.progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          is CloudTaskState.Success -> {
            Text(task.message, style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
          }
          is CloudTaskState.Error -> {
            Surface(
              color = ErrorRed.copy(alpha = 0.12f),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
            ) {
              Text(
                text = task.message,
                style = MaterialTheme.typography.bodySmall,
                color = ErrorRed,
                modifier = Modifier.padding(10.dp),
              )
            }
          }
          CloudTaskState.Idle -> Unit
        }

        Button(
          onClick = { viewModel.generateWithTripoCloud() },
          enabled = uiState.cloudTaskState !is CloudTaskState.Running,
          modifier = Modifier.fillMaxWidth().testTag("generate_3d_btn"),
        ) {
          Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            if (uiState.isTripoKeyConfigured) "Generate 3D Model (Tripo Cloud)"
            else "Generate via Tripo Cloud (Requires Secret Key)"
          )
        }
      }
    }

    // Nisha Clean Photo Prompt Helper
    StudioCard(
      title = "Nisha Clean Front Photo Prompt",
      subtitle = "Use this AI image prompt before converting to 3D for crisp face & A-pose",
      trailing = {
        IconButton(
          onClick = { viewModel.copyTextToClipboard("Nisha Photo Prompt", NISHA_CLEAN_PHOTO_PROMPT) },
          modifier = Modifier.testTag("copy_nisha_prompt_btn"),
        ) {
          Icon(Icons.Filled.ContentCopy, contentDescription = "Copy prompt")
        }
      },
    ) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
      ) {
        Text(
          text = NISHA_CLEAN_PHOTO_PROMPT,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(10.dp),
        )
      }
    }
  }
}
