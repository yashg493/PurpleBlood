package com.example.purpleblood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.purpleblood.ui.theme.PurpleBloodTheme
import com.example.purpleblood.ui.popup.core.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PurpleBloodTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val lessonPopup = rememberLessonPopupState(
        onResult = { count ->
            scope.launch {
                snackbarHostState.showSnackbar("Added $count lessons!")
            }
        }
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Welcome to PurpleBlood",
                style = MaterialTheme.typography.headlineMedium
            )

            Button(onClick = { lessonPopup.open() }) {
                Text("Open Lesson Popup")
            }
        }
    }

    lessonPopup.Render()
}

@Composable
fun rememberLessonPopupState(
    onResult: (count: Int) -> Unit
): PopupState<LessonItem> {
    val allLessons = remember {
        List(30) { idx ->
            LessonItem((idx + 1).toString(), "Lesson ${idx + 1}")
        }
    }

    val groups = remember {
        listOf(
            PopupGroup(
                id = "group_subject",
                title = "Subjects",
                items = listOf(
                    PopupGroupItem("all", "All"),
                    PopupGroupItem("math", "Math"),
                    PopupGroupItem("science", "Science"),
                    PopupGroupItem("english", "English")
                )
            ),
            PopupGroup(
                id = "group_Class",
                title = "Class",
                items = listOf(
                    PopupGroupItem("9", "9"),
                    PopupGroupItem("10", "10"),
                    PopupGroupItem("11", "11"),
                    PopupGroupItem("12", "12")
                )
            )
        )
    }

    return rememberPopup(
        title = "Select Lessons",
        groups = groups,
        itemsProvider = { groupId ->
            when (groupId) {
                null, "all" -> allLessons
                "math" -> allLessons.filter { it.id.toInt() % 3 == 0 }
                "science" -> allLessons.filter { it.id.toInt() % 3 == 1 }
                "english" -> allLessons.filter { it.id.toInt() % 3 == 2 }
                "9" -> allLessons.take(8)
                "10" -> allLessons.drop(8).take(8)
                "11" -> allLessons.drop(16).take(7)
                "12" -> allLessons.drop(23).take(7)
                else -> allLessons
            }
        },
        onItemsAdded = onResult
)
}

data class LessonItem(
    override val id: String,
    override val title: String
) : PopupItem
