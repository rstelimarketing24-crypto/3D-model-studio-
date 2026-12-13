package com.example.ui.components

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.SyncDisabled
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.CameraPreset
import com.example.model.RenderMode
import com.example.model.StudioUiState
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.StudioViewModel

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun StudioViewport(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .background(MaterialTheme.colorScheme.background)
      .border(1.dp, StudioOutline, RoundedCornerShape(18.dp))
  ) {
    AndroidView(
      factory = { context ->
        WebView(context).apply {
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.allowFileAccess = true
          settings.cacheMode = WebSettings.LOAD_DEFAULT
          setBackgroundColor(android.graphics.Color.parseColor("#0A0E14"))
          webViewClient = WebViewClient()
          addJavascriptInterface(viewModel.StudioJsBridge(), "AndroidBridge")
          setOnTouchListener { v, event ->
            when (event.actionMasked) {
              MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                v.parent?.requestDisallowInterceptTouchEvent(true)
              }
              MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                v.parent?.requestDisallowInterceptTouchEvent(false)
              }
            }
            false
          }
          viewModel.attachWebView(this)
          loadUrl("file:///android_asset/studio_viewer.html")
        }
      },
      modifier = Modifier
        .fillMaxSize()
        .testTag("three_d_viewport"),
    )

    // Top HUD: Model Stats & Action Icons
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .padding(8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = Color(0xCC0A0E14),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioOutline),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (uiState.engineReady) SuccessGreen else WarningAmber)
          )
          Text(
            text = "${uiState.modelStats.triangles} tris · ${uiState.modelStats.estimatedSizeMb} MB",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (uiState.modelStats.bones > 0) {
            Text(
              text = "${uiState.modelStats.bones}B",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        HudIconButton(
          onClick = { viewModel.toggleAutoRotate() },
          icon = if (uiState.autoRotate) Icons.Filled.Sync else Icons.Outlined.SyncDisabled,
          contentDescription = "Toggle Auto Rotate",
          active = uiState.autoRotate,
          tag = "viewport_autorotate_btn",
        )
        HudIconButton(
          onClick = { viewModel.captureScreenshot() },
          icon = Icons.Filled.CameraAlt,
          contentDescription = "Capture Viewport Screenshot",
          active = false,
          tag = "viewport_screenshot_btn",
        )
        HudIconButton(
          onClick = { viewModel.toggleViewportExpanded() },
          icon = if (uiState.isViewportExpanded) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
          contentDescription = "Toggle Fullscreen 3D Stage",
          active = uiState.isViewportExpanded,
          tag = "viewport_expand_btn",
        )
      }
    }

    // Bottom HUD: Render Modes + Camera Angles
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomCenter)
        .padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        RenderMode.entries.forEach { mode ->
          val selected = uiState.renderMode == mode
          HudPill(
            label = mode.label,
            selected = selected,
            accent = if (mode == RenderMode.HOLOGRAM) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
            onClick = { viewModel.setRenderMode(mode) },
            tag = "render_mode_${mode.bridgeValue}",
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        CameraPreset.entries.forEach { preset ->
          HudPill(
            label = preset.label,
            selected = false,
            accent = MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = { viewModel.setCameraPreset(preset) },
            tag = "camera_preset_${preset.bridgeValue}",
          )
        }
      }
    }
  }
}

@Composable
private fun HudIconButton(
  onClick: () -> Unit,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  active: Boolean,
  tag: String,
) {
  Surface(
    color = Color(0xCC0A0E14),
    shape = CircleShape,
    border = androidx.compose.foundation.BorderStroke(
      1.dp,
      if (active) MaterialTheme.colorScheme.primary else StudioOutline
    ),
  ) {
    IconButton(
      onClick = onClick,
      modifier = Modifier
        .size(40.dp)
        .testTag(tag),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun HudPill(
  label: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    color = if (selected) accent.copy(alpha = 0.22f) else Color(0xCC0A0E14),
    shape = RoundedCornerShape(10.dp),
    border = androidx.compose.foundation.BorderStroke(
      1.dp,
      if (selected) accent else StudioOutline
    ),
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .testTag(tag),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}
