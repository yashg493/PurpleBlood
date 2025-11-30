# Complete Popup System Explanation

## 📋 Table of Contents
1. [Overview](#overview)
2. [Core Components](#core-components)
3. [Attributes & Parameters](#attributes--parameters)
4. [Data Flow](#data-flow)
5. [Step-by-Step Execution](#step-by-step-execution)
6. [Usage Guide](#usage-guide)

---

## Overview

The popup system uses **MVI (Model-View-Intent)** architecture with Jetpack Compose. It separates concerns into:
- **Model**: Data classes (PopupItem, PopupGroup, PopupUiState)
- **View**: Composable UI (ReusablePopup)
- **Intent**: User actions (PopupIntent)
- **ViewModel**: State management (BasePopupViewModel, SimplePopupViewModel)

---

## Core Components

### 1. **PopupItem** (Interface)
```kotlin
interface PopupItem {
    val id: String      // Unique identifier
    val title: String   // Display text
}
```
**Purpose**: Contract that all popup items must implement.

**Example**:
```kotlin
data class LessonItem(
    override val id: String,
    override val title: String
) : PopupItem
```

---

### 2. **PopupGroup** (Data Class)
```kotlin
data class PopupGroup(
    val id: String,                    // Group identifier
    val title: String,                 // Group display name
    val items: List<PopupGroupItem>    // Filter options
)
```
**Purpose**: Groups on the left sidebar for filtering items.

**Example**:
```kotlin
PopupGroup(
    id = "group_subject",
    title = "Subjects",
    items = listOf(
        PopupGroupItem("all", "All"),
        PopupGroupItem("math", "Math")
    )
)
```

**Visual**:
```
┌────────────────┐
│   Subjects     │ ← title
│  ┌──────────┐  │
│  │   All    │  │ ← PopupGroupItem
│  └──────────┘  │
│  ┌──────────┐  │
│  │   Math   │  │
│  └──────────┘  │
└────────────────┘
```

---

### 3. **PopupGroupItem** (Data Class)
```kotlin
data class PopupGroupItem(
    val id: String,     // Filter ID (used in itemsProvider)
    val title: String   // Display text on chip
)
```
**Purpose**: Individual filter chips within a group.

---

### 4. **PopupUiState** (Data Class)
```kotlin
data class PopupUiState<T : PopupItem>(
    val isOpen: Boolean = false,              // Is popup visible?
    val title: String = "",                   // Popup header title
    val viewType: PopupViewType = LIST,       // LIST or GRID view
    val groups: List<PopupGroup> = emptyList, // Left sidebar groups
    val selectedGroupId: String? = null,      // Currently selected filter
    val items: List<T> = emptyList,           // Items to display
    val selectedIds: Set<String> = emptySet,  // Checked items
    val isLoading: Boolean = false,           // Loading state
    val error: String? = null                 // Error message
)
```
**Purpose**: Complete state of the popup at any moment.

**Computed Properties**:
- `selectedCount`: Number of checked items
- `isAddEnabled`: Add button enabled when count > 0

---

### 5. **PopupIntent** (Sealed Interface)
```kotlin
sealed interface PopupIntent {
    data object Dismiss                       // Close button clicked
    data class ToggleView(val type)          // List/Grid toggle
    data class SelectGroup(val groupId)      // Filter chip clicked
    data class ToggleItem(val itemId)        // Checkbox clicked
    data object ClickAdd                     // Add button clicked
}
```
**Purpose**: All possible user actions in the popup.

---

### 6. **PopupEffect** (Sealed Interface)
```kotlin
sealed interface PopupEffect {
    data object Close                        // Popup should close
    data class AddCompleted(val count)       // Items added successfully
}
```
**Purpose**: One-time events sent from ViewModel to UI.

---

### 7. **BasePopupViewModel** (Abstract ViewModel)
```kotlin
abstract class BasePopupViewModel<T : PopupItem> : ViewModel() {
    protected val _state = MutableStateFlow(PopupUiState<T>())
    val state: StateFlow<PopupUiState<T>> = _state.asStateFlow()
    
    private val _effects = Channel<PopupEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()
    
    fun dispatch(intent: PopupIntent) { /* handles all intents */ }
}
```
**Purpose**: Base class handling common popup logic (state management, intent handling).

**Key Methods**:
- `dispatch(intent)`: Receives user actions
- `setOpen(boolean)`: Show/hide popup
- `setTitle(string)`: Set header text
- `setItems(list)`: Update displayed items
- `setGroups(list)`: Set filter groups
- `toggleItem(id)`: Check/uncheck item
- `close()`: Close popup

---

### 8. **SimplePopupViewModel** (Internal ViewModel)
```kotlin
internal class SimplePopupViewModel<T : PopupItem>(
    private val popupTitle: String,
    private val popupGroups: List<PopupGroup>,
    private val itemsProvider: suspend (groupId: String?) -> List<T>
) : BasePopupViewModel<T>()
```
**Purpose**: Concrete implementation for simple popup use case.

**Key Methods**:
- `open()`: Opens popup and loads initial data
- `loadInitial()`: Calls itemsProvider(null) to load all items
- `filterItemsForGroup(groupId)`: Calls itemsProvider(groupId) when filter changes

---

### 9. **SimplePopupState** (State Holder)
```kotlin
class SimplePopupState<T : PopupItem>(
    private val viewModel: SimplePopupViewModel<T>,
    private val itemTitle: (T) -> String,
    private val onItemsAdded: (count: Int) -> Unit,
    private val onClose: () -> Unit
)
```
**Purpose**: Public API that wraps ViewModel for easy use.

**Methods**:
- `open()`: Opens the popup
- `close()`: Closes the popup
- `Render()`: Composable that displays the popup

---

### 10. **rememberSimplePopup()** (Composable Function)
```kotlin
@Composable
fun <T : PopupItem> rememberSimplePopup(
    title: String,                              // Popup header
    groups: List<PopupGroup> = emptyList(),    // Filter groups (optional)
    itemsProvider: suspend (String?) -> List<T>, // Function to get items
    itemTitle: (T) -> String = { it.title },   // How to display item
    onItemsAdded: (Int) -> Unit = {},          // Callback when added
    onClose: () -> Unit = {}                   // Callback when closed
): SimplePopupState<T>
```
**Purpose**: Creates and remembers the popup state.

---

## Attributes & Parameters

### `rememberSimplePopup()` Parameters

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `title` | String | ✅ Yes | - | Header text shown at top |
| `groups` | List<PopupGroup> | ❌ No | `emptyList()` | Filter groups for left sidebar |
| `itemsProvider` | `suspend (String?) -> List<T>` | ✅ Yes | - | Function that returns items based on filter |
| `itemTitle` | `(T) -> String` | ❌ No | `{ it.title }` | How to format item display text |
| `onItemsAdded` | `(Int) -> Unit` | ❌ No | `{}` | Called when user clicks Add |
| `onClose` | `() -> Unit` | ❌ No | `{}` | Called when popup closes |

### `itemsProvider` Parameter Explained

```kotlin
itemsProvider: suspend (groupId: String?) -> List<T>
```

**Input**: `groupId: String?`
- `null` = Initial load (show all)
- `"all"` = "All" filter selected
- `"math"` = "Math" filter selected
- etc.

**Output**: `List<T>` where T implements PopupItem
- The items to display based on the filter

**Example**:
```kotlin
itemsProvider = { groupId ->
    when (groupId) {
        null, "all" -> allLessons              // Show all
        "math" -> allLessons.filter { math }   // Filter math lessons
        "science" -> allLessons.filter { sci } // Filter science
        else -> allLessons
    }
}
```

---

## Data Flow

### 1. **Opening Popup**
```
Button Click
    ↓
lessonPopup.open()
    ↓
SimplePopupViewModel.open()
    ↓
setOpen(true) + loadInitial()
    ↓
itemsProvider(null) called
    ↓
setItems(result)
    ↓
State updated: isOpen=true, items=data
    ↓
Render() observes state change
    ↓
ReusablePopup displayed
```

### 2. **Selecting Filter**
```
User clicks "Math" chip
    ↓
PopupIntent.SelectGroup("math")
    ↓
BasePopupViewModel.dispatch()
    ↓
onSelectGroup("math")
    ↓
filterItemsForGroup("math")
    ↓
itemsProvider("math") called
    ↓
setItems(mathItems)
    ↓
State updated: selectedGroupId="math", items=filtered
    ↓
UI re-renders with filtered items
```

### 3. **Selecting Items**
```
User checks checkbox
    ↓
PopupIntent.ToggleItem(itemId)
    ↓
toggleItem(itemId)
    ↓
selectedIds updated (add/remove)
    ↓
State updated
    ↓
UI shows checkmark + count updates
```

### 4. **Adding Items**
```
User clicks "Add" button
    ↓
PopupIntent.ClickAdd
    ↓
onAdd()
    ↓
PopupEffect.AddCompleted(count) emitted
    ↓
Render() catches effect
    ↓
onItemsAdded(count) callback called
    ↓
close() called
    ↓
State: isOpen=false
    ↓
Popup disappears
```

---

## Step-by-Step Execution

### Step 1: Define Your Data Model
```kotlin
data class LessonItem(
    override val id: String,
    override val title: String
) : PopupItem
```

### Step 2: Create Items List
```kotlin
val allLessons = remember {
    List(30) { idx ->
        LessonItem("${idx+1}", "Lesson ${idx+1}")
    }
}
```

### Step 3: Define Groups (Optional)
```kotlin
val groups = remember {
    listOf(
        PopupGroup(
            id = "group_subject",
            title = "Subjects",
            items = listOf(
                PopupGroupItem("all", "All"),
                PopupGroupItem("math", "Math")
            )
        )
    )
}
```

### Step 4: Create Popup State
```kotlin
val lessonPopup = rememberSimplePopup(
    title = "Select Lessons",
    groups = groups,
    itemsProvider = { groupId ->
        when (groupId) {
            "math" -> allLessons.filter { it.id.toInt() % 2 == 0 }
            else -> allLessons
        }
    },
    onItemsAdded = { count ->
        showSnackbar("Added $count lessons")
    }
)
```

### Step 5: Add Button
```kotlin
Button(onClick = { lessonPopup.open() }) {
    Text("Open Popup")
}
```

### Step 6: Render Popup
```kotlin
lessonPopup.Render()
```

---

## Usage Guide

### Simple Popup (No Groups)
```kotlin
val popup = rememberSimplePopup<MyItem>(
    title = "Select Items",
    itemsProvider = { allItems },
    onItemsAdded = { count -> println("$count selected") }
)

Button(onClick = { popup.open() }) { Text("Open") }
popup.Render()
```

### Popup with Groups
```kotlin
val popup = rememberSimplePopup(
    title = "Select Items",
    groups = listOf(
        PopupGroup("filters", "Filters", listOf(
            PopupGroupItem("all", "All"),
            PopupGroupItem("new", "New")
        ))
    ),
    itemsProvider = { groupId ->
        when (groupId) {
            "new" -> items.filter { it.isNew }
            else -> items
        }
    },
    onItemsAdded = { count -> handleAdd(count) }
)
```

### Custom Item Title
```kotlin
data class Product(
    override val id: String,
    override val title: String,
    val price: Double
) : PopupItem

val popup = rememberSimplePopup(
    title = "Products",
    itemsProvider = { products },
    itemTitle = { "${it.title} - $${it.price}" },
    onItemsAdded = { count -> addToCart(count) }
)
```

---

## Summary

**Key Concepts**:
1. **PopupItem**: Your data must implement this interface
2. **PopupGroup**: Creates filter chips on left sidebar
3. **itemsProvider**: Function that returns filtered items
4. **SimplePopupState**: Object with `.open()` and `.Render()`
5. **Unidirectional Data Flow**: Intent → ViewModel → State → UI

**The Pattern**:
```kotlin
// 1. Setup
val popup = rememberSimplePopup(...)

// 2. Trigger
Button(onClick = { popup.open() })

// 3. Display
popup.Render()
```

That's it! The popup handles everything else automatically. 🎉
