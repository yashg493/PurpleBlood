# Simplified Popup - Explained Simply

## What Changed?

**BEFORE:** You needed 3 files and ~90 lines of code
- ❌ AddLessonViewModel.kt (~50 lines)
- ❌ Repository class (~30 lines)  
- ❌ Complex popup composable with effects (~40 lines)

**NOW:** Just 1 file and ~50 lines of code
- ✅ AddLessonPopup.kt (Everything in one place!)

---

## How It Works (Step by Step)

### 1. Define Your Data
```kotlin
// Your items must implement PopupItem (just needs id and title)
data class LessonItem(
    override val id: String,
    override val title: String
) : PopupItem
```

### 2. Create Groups (Optional)
```kotlin
val groups = listOf(
    PopupGroup(
        id = "group_subject",
        title = "Subjects",
        items = listOf(
            PopupGroupItem("all", "All"),
            PopupGroupItem("math", "Math")
        )
    )
)
```

### 3. Use `rememberSimplePopup()`
```kotlin
val lessonPopup = rememberSimplePopup(
    title = "Add Lessons",
    groups = groups,
    itemsProvider = { groupId -> 
        // Return items based on selected group
        when (groupId) {
            "math" -> getMathLessons()
            else -> getAllLessons()
        }
    },
    onItemsAdded = { count -> 
        // Called when user clicks "Add"
        showSnackbar("Added $count lessons")
    }
)
```

### 4. Add Button & Render
```kotlin
Button(onClick = { lessonPopup.open() }) {
    Text("Open Popup")
}

lessonPopup.Render()  // This shows the popup when open
```

---

## Complete Example (What's in AddLessonPopup.kt)

```kotlin
@Composable
fun AddLessonDemoScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 1. Define your groups
    val groups = remember {
        listOf(
            PopupGroup("group_subject", "Subjects", listOf(
                PopupGroupItem("all", "All"),
                PopupGroupItem("math", "Math")
            ))
        )
    }

    // 2. Create your items list
    val allLessons = remember {
        List(30) { LessonItem("$it", "Lesson $it") }
    }

    // 3. Create popup state
    val lessonPopup = rememberSimplePopup(
        title = "Add Lessons",
        groups = groups,
        itemsProvider = { groupId ->
            when (groupId) {
                "math" -> allLessons.filter { /* math filter */ }
                else -> allLessons
            }
        },
        onItemsAdded = { count ->
            scope.launch { 
                snackbarHostState.showSnackbar("Added $count") 
            }
        }
    )

    // 4. UI
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Button(onClick = { lessonPopup.open() }) {
            Text("Open Add Lesson Popup")
        }
    }

    // 5. Render the popup
    lessonPopup.Render()
}
```

---

## Key Points

### ✅ What You Get
- Full popup with groups, filtering, list/grid view
- Selection tracking (checkboxes)
- "Add" button that returns selected items
- Close functionality

### 🎯 What You Control
- **title**: Popup header text
- **groups**: Left-side filter chips (optional)
- **itemsProvider**: Function that returns items based on selected group
- **onItemsAdded**: Callback when user confirms selection

### 💡 Behind The Scenes
- `rememberSimplePopup()` creates a ViewModel internally
- Handles all state management automatically
- Manages effects (close, add completed) for you
- No need to write any ViewModel code yourself!

---

## How to Add Popup to ANY Button

1. Call `rememberSimplePopup()` with your data
2. Attach `popupState.open()` to button's onClick
3. Add `popupState.Render()` to your composable

That's it! 🎉

---

## Popup Features Included

✓ **Left sidebar with filter groups**  
✓ **List view / Grid view toggle**  
✓ **Multi-selection with checkboxes**  
✓ **Selection counter**  
✓ **Add button (disabled when nothing selected)**  
✓ **Close button**  

All this without writing a single ViewModel!
