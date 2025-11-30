package com.example.purpleblood.ui.popup.core

import androidx.compose.runtime.Immutable

interface PopupItem {
    val id: String
    val title: String
}

@Immutable
data class PopupGroup(
    val id: String,
    val title: String,
    val items: List<PopupGroupItem>
)

@Immutable
data class PopupGroupItem(
    val id: String,
    val title: String
)

enum class PopupViewType { LIST, GRID }

data class PopupUiState<T : PopupItem>(
    val isOpen: Boolean = false,
    val title: String = "",
    val viewType: PopupViewType = PopupViewType.LIST,
    val groups: List<PopupGroup> = emptyList(),
    val selectedGroupId: String? = null,
    val items: List<T> = emptyList(),
    val selectedIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val selectedCount: Int get() = selectedIds.size
    val isAddEnabled: Boolean get() = selectedCount > 0
}

sealed interface PopupIntent {
    data object Dismiss : PopupIntent
    data class ToggleView(val type: PopupViewType) : PopupIntent
    data class SelectGroup(val groupId: String) : PopupIntent
    data class ToggleItem(val itemId: String) : PopupIntent
    data object ClickAdd : PopupIntent
}

sealed interface PopupEffect {
    data object Close : PopupEffect
    data class AddCompleted(val count: Int) : PopupEffect
}
