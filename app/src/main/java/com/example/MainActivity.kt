package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.StudioTab
import com.example.model.StudioUiState
import com.example.ui.components.AnimationCatalogSheet
import com.example.ui.components.ModelCatalogSheet
import com.example.ui.components.StudioViewport
import com.example.ui.tabs.AnimateHologramTab
import com.example.ui.tabs.CreateTab
import com.example.ui.tabs.ExportGuideTab
import com.example.ui.tabs.MeshPbrTab
import com.example.ui.tabs.RigPoseTab
import com.example.ui.theme.JajaliStudioTheme
import com.example.ui.theme.StudioOutline
import com.example.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      JajaliStudioTheme {
        JajaliStudioScreen()
      }
    }
  }
}

@Composable
fun JajaliStudioScreen(
  viewModel: StudioViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.lastStatusMessage) {
    val msg = uiState.lastStatusMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  BackHandler(enabled = uiState.isViewportExpanded || uiState.activeTab != StudioTab.CREATE) {
    if (uiState.isViewportExpanded) {
      viewModel.toggleViewportExpanded()
    } else if (uiState.activeTab != StudioTab.CREATE) {
      viewModel.selectTab(StudioTab.CREATE)
    }
  }

  ModelCatalogSheet(uiState = uiState, viewModel = viewModel)
  AnimationCatalogSheet(uiState = uiState, viewModel = viewModel)

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    val isWideScreen = maxWidth >= 720.dp

    if (isWideScreen) {
      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .statusBarsPadding()
        ) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            Spacer(Modifier.height(12.dp))
            StudioTab.entries.forEach { tab ->
              val selected = uiState.activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
              )
            }
          }

          Column(
            modifier = Modifier
              .weight(1.1f)
              .fillMaxHeight()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StudioTopBar(uiState = uiState)
            StudioViewport(
              uiState = uiState,
              viewModel = viewModel,
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            )
          }

          if (!uiState.isViewportExpanded) {
            StudioInspectorPanel(
              uiState = uiState,
              viewModel = viewModel,
              modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .padding(top = 12.dp, end = 12.dp, bottom = 12.dp),
            )
          }
        }
      }
    } else {
      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
          if (!uiState.isViewportExpanded) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              StudioTab.entries.forEach { tab ->
                val selected = uiState.activeTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(tab) },
                  icon = {
                    Icon(
                      imageVector = tabIcon(tab, selected),
                      contentDescription = tab.label,
                      modifier = Modifier.size(22.dp),
                    )
                  },
                  label = {
                    Text(
                      text = tab.label,
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                  modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        val viewportHeight by animateDpAsState(
          targetValue = if (uiState.isViewportExpanded) maxHeight - 96.dp else 264.dp,
          animationSpec = spring(),
          label = "viewportHeight",
        )

        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .statusBarsPadding()
            .padding(horizontal = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Spacer(Modifier.height(2.dp))
          StudioTopBar(uiState = uiState)
          StudioViewport(
            uiState = uiState,
            viewModel = viewModel,
            modifier = Modifier
              .fillMaxWidth()
              .height(viewportHeight),
          )
          if (!uiState.isViewportExpanded) {
            StudioInspectorPanel(
              uiState = uiState,
              viewModel = viewModel,
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StudioTopBar(uiState: StudioUiState) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = "3D",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = "Model",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(10.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, StudioOutline),
    ) {
      Text(
        text = uiState.modelName,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      )
    }
  }
}

@Composable
private fun StudioInspectorPanel(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  Box(modifier = modifier) {
    AnimatedContent(
      targetState = uiState.activeTab,
      label = "studio_tab_content",
    ) { tab ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(scrollState)
          .padding(PaddingValues(bottom = 16.dp)),
      ) {
        when (tab) {
          StudioTab.CREATE -> CreateTab(uiState = uiState, viewModel = viewModel)
          StudioTab.MESH -> MeshPbrTab(uiState = uiState, viewModel = viewModel)
          StudioTab.RIG -> RigPoseTab(uiState = uiState, viewModel = viewModel)
          StudioTab.ANIMATE -> AnimateHologramTab(uiState = uiState, viewModel = viewModel)
          StudioTab.EXPORT -> ExportGuideTab(uiState = uiState, viewModel = viewModel)
        }
      }
    }
  }
}

private fun tabIcon(tab: StudioTab, selected: Boolean): ImageVector {
  return when (tab) {
    StudioTab.CREATE -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    StudioTab.MESH -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
    StudioTab.RIG -> if (selected) Icons.Filled.AccessibilityNew else Icons.Outlined.AccessibilityNew
    StudioTab.ANIMATE -> if (selected) Icons.Filled.GraphicEq else Icons.Outlined.GraphicEq
    StudioTab.EXPORT -> if (selected) Icons.Filled.IosShare else Icons.Outlined.IosShare
  }
}
