//Contracts
package com.example.purpleblood.ui.popup.core

import androidx.compose.runtime.Immutable

// Domain contract every popup item must implement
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

// Full UI state for the popup (unidirectional data flow)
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

// Intents emitted from UI to ViewModel
sealed interface PopupIntent {
    data object Dismiss : PopupIntent
    data class ToggleView(val type: PopupViewType) : PopupIntent
    data class SelectGroup(val groupId: String) : PopupIntent
    data class ToggleItem(val itemId: String) : PopupIntent
    data object ClickAdd : PopupIntent
}

// One-off effects emitted by ViewModel back to UI
sealed interface PopupEffect {
    data object Close : PopupEffect
    data class AddCompleted(val count: Int) : PopupEffect
}
