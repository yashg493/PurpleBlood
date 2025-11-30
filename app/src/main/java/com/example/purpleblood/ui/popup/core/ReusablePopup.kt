package com.example.purpleblood.ui.popup.core


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun <T : PopupItem> ReusablePopup(
    state: PopupUiState<T>,
    onIntent: (PopupIntent) -> Unit,
    itemTitle: (T) -> String = { it.title }
) {
    if (!state.isOpen) return

   Box( modifier = Modifier
       .fillMaxWidth()
       .fillMaxHeight()
   ) {
            Column(Modifier.fillMaxWidth().fillMaxHeight(0.9f).background(color = Color.White)) {
                TopAppBar(
                    title = { Text(state.title) },
                    actions = {
                        IconButton(
                            onClick = { onIntent(PopupIntent.ToggleView(PopupViewType.LIST)) },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = if (state.viewType == PopupViewType.LIST)
                                    MaterialTheme.colorScheme.primary else LocalContentColor.current
                            )
                        ) { Icon(Icons.Filled.List, contentDescription = "List view") }

                        IconButton(
                            onClick = { onIntent(PopupIntent.ToggleView(PopupViewType.GRID)) },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = if (state.viewType == PopupViewType.GRID)
                                    MaterialTheme.colorScheme.primary else LocalContentColor.current
                            )
                        ) { Icon(Icons.Filled.GridView, contentDescription = "Grid view") }

                        IconButton(onClick = { onIntent(PopupIntent.Dismiss) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close")
                        }
                    }
                )

                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LeftGroupsPane(
                        groups = state.groups,
                        selectedGroupId = state.selectedGroupId,
                        onSelectGroup = { onIntent(PopupIntent.SelectGroup(it)) },
                        modifier = Modifier.weight(0.28f)
                    )

                    RightItemsPane(
                        state = state,
                        onToggle = { onIntent(PopupIntent.ToggleItem(it)) },
                        onAdd = { onIntent(PopupIntent.ClickAdd) },
                        itemTitle = itemTitle,
                        modifier = Modifier.weight(0.72f)
                    )
                }
            }
        }
    }

@Composable
private fun LeftGroupsPane(
    groups: List<PopupGroup>,
    selectedGroupId: String?,
    onSelectGroup: (String) -> Unit,
    modifier: Modifier = Modifier
) {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(groups) { group ->
                Column {
                    Text(group.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    group.items.forEach { item ->
                        val selected = selectedGroupId == item.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGroup(item.id) },
                            label = { Text(item.title) },
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
            }
        }
}

@Composable
private fun <T : PopupItem> RightItemsPane(
    state: PopupUiState<T>,
    onToggle: (String) -> Unit,
    onAdd: () -> Unit,
    itemTitle: (T) -> String,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxHeight()) {
        Card(Modifier.weight(1f)) {
            if (state.viewType == PopupViewType.LIST) {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.items, key = { it.id }) { item ->
                        ListRowItem(
                            title = itemTitle(item),
                            checked = item.id in state.selectedIds,
                            onCheckedChange = { onToggle(item.id) }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.items.size) { index ->
                        val item = state.items[index]
                        GridTileItem(
                            title = itemTitle(item),
                            checked = item.id in state.selectedIds,
                            onCheckedChange = { onToggle(item.id) }
                        )
                    }
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Selected ${state.selectedCount} items",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onAdd, enabled = state.isAddEnabled) {
                Text("Add")
            }
        }
    }
}

@Composable
private fun ListRowItem(
    title: String,
    checked: Boolean,
    onCheckedChange: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        trailingContent = {
            Checkbox(checked = checked, onCheckedChange = { onCheckedChange() })
        },
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    )
}

@Composable
private fun GridTileItem(
    title: String,
    checked: Boolean,
    onCheckedChange: () -> Unit
) {
    Card {
        Column(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(8.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Checkbox(checked = checked, onCheckedChange = { onCheckedChange() })
            }
            Spacer(Modifier.weight(1f))
            Text(
                title,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
