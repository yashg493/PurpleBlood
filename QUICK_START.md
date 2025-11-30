# Quick Start - Simplified Popup

## ✅ What Was Done

### Deleted
- ❌ `AddLessonViewModel.kt` - No longer needed!
- ❌ `FakeLessonRepository` class - Moved inline

### Simplified
- ✅ `AddLessonPopup.kt` - Now 50 lines (was 90+ across 3 files)

### Added
- ✅ `SimplePopupHelper.kt` - Reusable helper for any popup

---

## 🚀 Running the App

1. Open project in Android Studio
2. Run the app (Shift + F10)
3. Click "Open Add Lesson Popup (Simplified)"
4. Popup opens with:
   - Left sidebar: Subject & Level filters
   - Right side: 30 lessons with checkboxes
   - List/Grid view toggle
   - Add button (shows snackbar with count)

---

## 📝 To Add Popup to ANY Button

```kotlin
// Step 1: Define your data model
data class MyItem(
    override val id: String,
    override val title: String
) : PopupItem

// Step 2: Use in your screen
@Composable
fun MyScreen() {
    val popup = rememberSimplePopup<MyItem>(
        title = "Select Items",
        itemsProvider = { groupId -> 
            listOf(MyItem("1", "Item 1"))
        },
        onItemsAdded = { count -> 
            println("Selected $count items")
        }
    )
    
    Button(onClick = { popup.open() }) {
        Text("Open Popup")
    }
    
    popup.Render()
}
```

**That's it!** No ViewModel, no repository, no effects handling.

---

## 📂 File Structure

```
ui/popup/
├── core/
│   ├── BasePopupViewModel.kt      (keep - used internally)
│   ├── Contracts.kt                (keep - defines interfaces)
│   ├── ReusablePopup.kt            (keep - the actual UI)
│   └── SimplePopupHelper.kt        (NEW - your easy API)
├── addlesson/
│   └── AddLessonPopup.kt           (SIMPLIFIED - working example)
└── examples/
    └── SimplifiedPopupExample.kt   (MORE EXAMPLES)
```

---

## 🎯 Key Benefits

| Before | After |
|--------|-------|
| 3 files | 1 file |
| ~90 lines | ~50 lines |
| Write ViewModel | Use `rememberSimplePopup()` |
| Handle effects | Automatic |
| Factory pattern | Direct call |

---

## 🔍 What Happens Behind the Scenes?

When you call `rememberSimplePopup()`:
1. Creates a ViewModel internally (you don't see it)
2. Handles state (isOpen, selected items, etc.)
3. Manages effects (close, add completed)
4. Returns a `SimplePopupState` with `open()` and `Render()` methods

You just use it like a simple component!

---

## 💡 Tips

- **Groups are optional** - Pass empty list or omit parameter
- **itemsProvider** gets `groupId` parameter - use it for filtering
- **onItemsAdded** receives count of selected items
- **onClose** callback is optional (popup auto-closes)
- Call `popup.close()` programmatically if needed

---

## 🎨 Popup Features

✓ Filter groups (left sidebar)  
✓ List view / Grid view toggle  
✓ Multi-select with checkboxes  
✓ Selection counter  
✓ Disabled Add button when empty  
✓ Close button  
✓ Smooth open/close  

All included with zero boilerplate!
