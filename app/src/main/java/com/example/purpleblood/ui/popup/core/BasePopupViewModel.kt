//BasePopupViewModel
package com.example.purpleblood.ui.popup.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

abstract class BasePopupViewModel<T : PopupItem> : ViewModel() {

    protected val _state = MutableStateFlow(PopupUiState<T>())
    val state: StateFlow<PopupUiState<T>> = _state.asStateFlow()

    private val _effects = Channel<PopupEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun dispatch(intent: PopupIntent) {
        when (intent) {
            is PopupIntent.Dismiss -> close()
            is PopupIntent.ToggleView -> _state.value = _state.value.copy(viewType = intent.type)
            is PopupIntent.SelectGroup -> onSelectGroup(intent.groupId)
            is PopupIntent.ToggleItem -> toggleItem(intent.itemId)
            is PopupIntent.ClickAdd -> onAdd()
        }
    }

    protected open fun onSelectGroup(groupId: String) {
        _state.value = _state.value.copy(selectedGroupId = groupId)
        filterItemsForGroup(groupId)
    }

    protected open fun filterItemsForGroup(groupId: String) {}

    protected open fun toggleItem(itemId: String) {
        val current = _state.value
        val newSel = current.selectedIds.toMutableSet().apply {
            if (contains(itemId)) remove(itemId) else add(itemId)
        }
        _state.value = current.copy(selectedIds = newSel)
    }

    protected open fun onAdd() {
        val count = _state.value.selectedCount
        viewModelScope.launch { _effects.send(PopupEffect.AddCompleted(count)) }
        close()
    }

    protected fun setOpen(open: Boolean) {
        _state.value = _state.value.copy(isOpen = open)
    }

    protected fun setTitle(title: String) {
        _state.value = _state.value.copy(title = title)
    }

    protected fun setItems(items: List<T>) {
        _state.value = _state.value.copy(items = items)
    }

    protected fun setGroups(groups: List<PopupGroup>) {
        _state.value = _state.value.copy(groups = groups)
    }

    protected fun close() {
        viewModelScope.launch { _effects.send(PopupEffect.Close) }
        _state.value = _state.value.copy(isOpen = false)
    }
}
