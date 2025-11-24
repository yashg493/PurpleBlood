//AddLessonViewModel
package com.example.purpleblood.ui.popup.addlesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.purpleblood.ui.popup.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Item type for this popup
data class LessonItem(
    override val id: String,
    override val title: String
) : PopupItem

// Repository abstraction
interface LessonRepository {
    suspend fun fetchGroups(): List<PopupGroup>
    suspend fun fetchLessons(groupId: String?): List<LessonItem>
}

// Simple in-memory repository for demo
class FakeLessonRepository : LessonRepository {
    private val allLessons = List(30) { idx -> LessonItem((idx + 1).toString(), "Lesson ${(idx + 1)}: A very long lesson title that may wrap") }

    private val groups = listOf(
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
            id = "group_level",
            title = "Level",
            items = listOf(
                PopupGroupItem("easy", "Easy"),
                PopupGroupItem("medium", "Medium"),
                PopupGroupItem("hard", "Hard")
            )
        )
    )

    override suspend fun fetchGroups(): List<PopupGroup> {
        delay(150) // simulate
        return groups
    }

    override suspend fun fetchLessons(groupId: String?): List<LessonItem> {
        delay(150) // simulate
        return when (groupId) {
            null, "all" -> allLessons
            "math" -> allLessons.filter { it.id.toInt() % 3 == 0 }
            "science" -> allLessons.filter { it.id.toInt() % 3 == 1 }
            "english" -> allLessons.filter { it.id.toInt() % 3 == 2 }
            "easy" -> allLessons.take(10)
            "medium" -> allLessons.drop(10).take(10)
            "hard" -> allLessons.takeLast(10)
            else -> allLessons
        }
    }
}

class AddLessonViewModel(
    private val repo: LessonRepository
) : BasePopupViewModel<LessonItem>() {

    fun open() {
        if (!_state.value.isOpen) {
            setTitle("ADD lesson")
            setOpen(true)
            loadInitial()
        }
    }

    private fun loadInitial() {
        viewModelScope.launch {
            setGroups(repo.fetchGroups())
            setItems(repo.fetchLessons(groupId = null))
        }
    }

    override fun filterItemsForGroup(groupId: String) {
        viewModelScope.launch {
            setItems(repo.fetchLessons(groupId))
        }
    }

    companion object {
        fun provideFactory(repo: LessonRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AddLessonViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return AddLessonViewModel(repo) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
