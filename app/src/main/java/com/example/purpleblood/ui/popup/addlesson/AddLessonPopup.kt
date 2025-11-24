//AddLessonPopup
package com.example.purpleblood.ui.popup.addlesson

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.purpleblood.ui.popup.core.PopupEffect
import com.example.purpleblood.ui.popup.core.ReusablePopup
import kotlinx.coroutines.launch

@Composable
fun AddLessonPopup(vm: AddLessonViewModel, onAdded: (count: Int) -> Unit, onClose: () -> Unit) {
    val state by vm.state.collectAsState()
    ReusablePopup(state = state, onIntent = vm::dispatch, itemTitle = { it.title })

    LaunchedEffect(Unit) {
        vm.effects.collect { eff ->
            when (eff) {
                is PopupEffect.Close -> onClose()
                is PopupEffect.AddCompleted -> onAdded(eff.count)
            }
        }
    }
}

@Composable
fun AddLessonDemoScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val repo = remember { FakeLessonRepository() }
    val vm: AddLessonViewModel = viewModel(factory = AddLessonViewModel.provideFactory(repo))

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Button(onClick = { vm.open() }, modifier = androidx.compose.ui.Modifier.padding(padding)) {
            Text("Open Add Lesson Popup")
        }
    }

    AddLessonPopup(
        vm = vm,
        onAdded = { count -> scope.launch { snackbarHostState.showSnackbar("Added $count lessons") } },
        onClose = { /* no-op, popup closes itself */ }
    )
}
