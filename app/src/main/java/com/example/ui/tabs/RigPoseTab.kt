package com.example.ui.tabs

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BoneTransform
import com.example.model.PoseOption
import com.example.model.StudioUiState
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioSliderRow
import com.example.ui.components.StudioSwitchRow
import com.example.viewmodel.StudioViewModel

@Composable
fun RigPoseTab(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  val currentBoneTransform = uiState.boneTransforms[uiState.selectedBone] ?: BoneTransform()

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    StudioCard(
      title = "17-Bone Humanoid Auto-Rig",
      subtitle = "Generates skeleton & skin weights for standing A/T-pose characters",
      trailing = {
        Text(
          text = "${uiState.riggedPose}-Pose",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      },
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PoseOption.entries.forEach { pose ->
          FilterChip(
            selected = uiState.poseOption == pose,
            onClick = { viewModel.setPoseOption(pose) },
            label = { Text(pose.label) },
            modifier = Modifier.testTag("rig_pose_${pose.name.lowercase()}"),
          )
        }
      }

      StudioSwitchRow(
        label = "Show Skeleton Overlay",
        checked = uiState.showSkeleton,
        onCheckedChange = { viewModel.updateHelpers(uiState.showGrid, uiState.showBoundingBox, it) },
      )

      Button(
        onClick = { viewModel.runAutoRig(uiState.poseOption) },
        modifier = Modifier.fillMaxWidth().testTag("run_autorig_btn"),
      ) {
        Icon(Icons.Filled.AccessibilityNew, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Run Auto-Rig (${uiState.poseOption.label})")
      }
    }

    StudioCard(
      title = "Manual Bone Pose Editor",
      subtitle = "Select a bone to rotate limbs, head, or torso",
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        uiState.boneNames.forEach { bone ->
          FilterChip(
            selected = uiState.selectedBone == bone,
            onClick = { viewModel.selectBone(bone) },
            label = { Text(bone, style = MaterialTheme.typography.labelMedium) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.secondary,
            ),
            modifier = Modifier.testTag("bone_chip_$bone"),
          )
        }
      }

      StudioSliderRow(
        label = "X (Forward / Back)",
        valueText = "${currentBoneTransform.xDeg.toInt()}°",
        value = currentBoneTransform.xDeg,
        valueRange = -180f..180f,
        onValueChange = { x ->
          viewModel.updateBoneRotation(x, currentBoneTransform.yDeg, currentBoneTransform.zDeg)
        },
      )
      StudioSliderRow(
        label = "Y (Twist / Turn)",
        valueText = "${currentBoneTransform.yDeg.toInt()}°",
        value = currentBoneTransform.yDeg,
        valueRange = -180f..180f,
        onValueChange = { y ->
          viewModel.updateBoneRotation(currentBoneTransform.xDeg, y, currentBoneTransform.zDeg)
        },
      )
      StudioSliderRow(
        label = "Z (Side Tilt)",
        valueText = "${currentBoneTransform.zDeg.toInt()}°",
        value = currentBoneTransform.zDeg,
        valueRange = -180f..180f,
        onValueChange = { z ->
          viewModel.updateBoneRotation(currentBoneTransform.xDeg, currentBoneTransform.yDeg, z)
        },
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { viewModel.resetSelectedBone() },
          modifier = Modifier.weight(1f).testTag("reset_bone_btn"),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Reset Bone")
        }
        OutlinedButton(
          onClick = { viewModel.resetAllPose() },
          modifier = Modifier.weight(1f).testTag("reset_all_pose_btn"),
        ) {
          Text("Reset Full Pose")
        }
      }
    }
  }
}
