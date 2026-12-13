package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AnimationCategory
import com.example.model.ModelCategory
import com.example.model.StudioCatalog
import com.example.model.StudioUiState
import com.example.ui.theme.StudioOutline
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelCatalogSheet(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
) {
  if (!uiState.showModelCatalogSheet) return

  val filteredModels = remember(uiState.modelCatalogCategory, uiState.modelSearchQuery) {
    val q = uiState.modelSearchQuery.trim()
    StudioCatalog.models.filter { entry ->
      (uiState.modelCatalogCategory == null || entry.category == uiState.modelCatalogCategory) &&
        (q.isEmpty() || entry.name.contains(q, ignoreCase = true) || entry.category.label.contains(q, ignoreCase = true))
    }
  }

  ModalBottomSheet(
    onDismissRequest = { viewModel.closeModelCatalog() },
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = MaterialTheme.colorScheme.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.88f)
        .padding(horizontal = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "3D Models Library (${filteredModels.size} / ${StudioCatalog.models.size})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Characters, Cartoon, Animals, Plants, Nature, Buildings, Vehicles, Sci-Fi & more",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = { viewModel.closeModelCatalog() }) {
          Icon(Icons.Filled.Close, contentDescription = "Close models library")
        }
      }

      OutlinedTextField(
        value = uiState.modelSearchQuery,
        onValueChange = viewModel::setModelSearchQuery,
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        placeholder = { Text("Search 1,000+ 3D models (tiger, temple, car, sakura…)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("model_catalog_search"),
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = uiState.modelCatalogCategory == null,
          onClick = { viewModel.setModelCatalogCategory(null) },
          label = { Text("All (${StudioCatalog.models.size})") },
        )
        ModelCategory.entries.forEach { cat ->
          FilterChip(
            selected = uiState.modelCatalogCategory == cat,
            onClick = { viewModel.setModelCatalogCategory(cat) },
            label = { Text("${cat.label} (100)") },
            modifier = Modifier.testTag("model_cat_${cat.bridgeKey}"),
          )
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        items(filteredModels, key = { it.id }) { entry ->
          val selected = uiState.selectedCatalogModelId == entry.id
          Card(
            onClick = { viewModel.loadCatalogModel(entry) },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else StudioOutline),
            modifier = Modifier.testTag("catalog_model_${entry.id}"),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (entry.isHumanoid) Icons.Filled.AccessibilityNew else Icons.Filled.ViewInAr,
                  contentDescription = null,
                  tint = if (entry.isHumanoid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = entry.category.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = entry.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimationCatalogSheet(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
) {
  if (!uiState.showAnimCatalogSheet) return

  val filteredAnims = remember(uiState.animCatalogCategory, uiState.animSearchQuery) {
    val q = uiState.animSearchQuery.trim()
    StudioCatalog.animations.filter { entry ->
      (uiState.animCatalogCategory == null || entry.category == uiState.animCatalogCategory) &&
        (q.isEmpty() || entry.name.contains(q, ignoreCase = true) || entry.category.label.contains(q, ignoreCase = true))
    }
  }

  ModalBottomSheet(
    onDismissRequest = { viewModel.closeAnimCatalog() },
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = MaterialTheme.colorScheme.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.88f)
        .padding(horizontal = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Animations Library (${filteredAnims.size} / ${StudioCatalog.animations.size})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Works on humanoid rigs, cartoon characters, animals, plants & objects",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = { viewModel.closeAnimCatalog() }) {
          Icon(Icons.Filled.Close, contentDescription = "Close animations library")
        }
      }

      OutlinedTextField(
        value = uiState.animSearchQuery,
        onValueChange = viewModel::setAnimSearchQuery,
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        placeholder = { Text("Search 1,000+ animations (dance, slash, flap, namaste…)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("anim_catalog_search"),
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = uiState.animCatalogCategory == null,
          onClick = { viewModel.setAnimCatalogCategory(null) },
          label = { Text("All (${StudioCatalog.animations.size})") },
        )
        AnimationCategory.entries.forEach { cat ->
          FilterChip(
            selected = uiState.animCatalogCategory == cat,
            onClick = { viewModel.setAnimCatalogCategory(cat) },
            label = { Text("${cat.label} (100)") },
            modifier = Modifier.testTag("anim_cat_${cat.familyKey}"),
          )
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        items(filteredAnims, key = { it.id }) { entry ->
          val selected = uiState.selectedCatalogAnimId == entry.id
          Card(
            onClick = { viewModel.playCatalogAnimation(entry) },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else StudioOutline),
            modifier = Modifier.testTag("catalog_anim_${entry.id}"),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.Animation,
                  contentDescription = null,
                  tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "${String.format("%.1f", entry.speed)}x · ${entry.category.label}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = entry.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
      Spacer(Modifier.height(4.dp))
    }
  }
}
