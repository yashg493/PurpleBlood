package com.example.purpleblood.ui.popup.core

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun <T : PopupItem> rememberPopup(
    title: String,
    groups: List<PopupGroup> = emptyList(),
    itemsProvider: suspend (groupId: String?) -> List<T>,
    itemTitle: (T) -> String = { it.title },
    onItemsAdded: (count: Int) -> Unit = {},
    onClose: () -> Unit = {}
): PopupState<T> {
    val coroutineScope = rememberCoroutineScope()
    
    val viewModel: PopupViewModel<T> = viewModel(
        factory = remember(title, groups, itemsProvider) {
            PopupViewModel.provideFactory(title, groups, itemsProvider)
        }
    )
    
    return remember(viewModel) {
        PopupState(
            viewModel = viewModel,
            itemTitle = itemTitle,
            onItemsAdded = onItemsAdded,
            onClose = onClose,
            coroutineScope = coroutineScope
        )
    }
}

class PopupState<T : PopupItem> internal constructor(
    private val viewModel: PopupViewModel<T>,
    private val itemTitle: (T) -> String,
    private val onItemsAdded: (count: Int) -> Unit,
    private val onClose: () -> Unit,
    private val coroutineScope: kotlinx.coroutines.CoroutineScope
) {
    fun open() {
        viewModel.open()
    }
    
    fun close() {
        viewModel.close()
    }
    
    @Composable
    fun Render() {
        val state by viewModel.state.collectAsState()
        
        ReusablePopup(
            state = state,
            onIntent = viewModel::dispatch,
            itemTitle = itemTitle
        )
        
        LaunchedEffect(Unit) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is PopupEffect.Close -> onClose()
                    is PopupEffect.AddCompleted -> {
                        onItemsAdded(effect.count)
                        onClose()
                    }
                }
            }
        }
    }
}

internal class PopupViewModel<T : PopupItem>(
    private val popupTitle: String,
    private val popupGroups: List<PopupGroup>,
    private val itemsProvider: suspend (groupId: String?) -> List<T>
) : BasePopupViewModel<T>() {
    
    fun open() {
        if (!_state.value.isOpen) {
            setTitle(popupTitle)
            setOpen(true)
            loadInitial()
        }
    }
    
    private fun loadInitial() {
        viewModelScope.launch {
            setGroups(popupGroups)
            setItems(itemsProvider(null))
        }
    }
    
    override fun filterItemsForGroup(groupId: String) {
        viewModelScope.launch {
            setItems(itemsProvider(groupId))
        }
    }
    
    companion object {
        fun <T : PopupItem> provideFactory(
            title: String,
            groups: List<PopupGroup>,
            itemsProvider: suspend (groupId: String?) -> List<T>
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
                @Suppress("UNCHECKED_CAST")
                return PopupViewModel(title, groups, itemsProvider) as VM
            }
        }
    }
}
