# How The Simplified Popup Works

## 🔄 Flow Diagram

```
┌─────────────────────────────────────────────────────────┐
│  YOUR SCREEN (e.g., AddLessonDemoScreen)               │
│                                                         │
│  1. Define data & groups                               │
│  2. Call rememberSimplePopup(...)                      │
│  3. Button(onClick = { popup.open() })                 │
│  4. popup.Render()                                     │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│  SimplePopupHelper.kt                                   │
│                                                         │
│  • Creates SimplePopupViewModel internally             │
│  • Returns SimplePopupState with:                      │
│    - open() method                                     │
│    - close() method                                    │
│    - Render() composable                              │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│  SimplePopupViewModel (Internal - you don't see this)  │
│                                                         │
│  • Extends BasePopupViewModel                          │
│  • Manages state (isOpen, items, selectedIds)         │
│  • Calls itemsProvider when group changes              │
│  • Emits effects (close, addCompleted)                │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│  ReusablePopup.kt (The actual UI)                      │
│                                                         │
│  • Shows TopAppBar with title & close button          │
│  • Left sidebar: Filter groups                         │
│  • Right side: Items list/grid with checkboxes        │
│  • Bottom: Selection counter + Add button             │
└─────────────────────────────────────────────────────────┘
```

---

## 🎬 Step-by-Step Execution

### When You Call `rememberSimplePopup()`:

```kotlin
val popup = rememberSimplePopup(
    title = "Add Lessons",
    itemsProvider = { groupId -> fetchItems(groupId) },
    onItemsAdded = { count -> showSnackbar("Added $count") }
)
```

**What happens:**
1. ✅ Creates `SimplePopupViewModel` with your parameters
2. ✅ Wraps it in `SimplePopupState`
3. ✅ Returns the state to you
4. ✅ All state management is automatic

### When User Clicks Button:

```kotlin
Button(onClick = { popup.open() }) { Text("Open") }
```

**What happens:**
1. ✅ Calls `popup.open()`
2. ✅ ViewModel sets `isOpen = true`
3. ✅ ViewModel calls your `itemsProvider(null)` to load initial items
4. ✅ UI renders automatically

### When popup.Render() Runs:

```kotlin
popup.Render()
```

**What happens:**
1. ✅ Checks if `isOpen == true`
2. ✅ If yes, shows `ReusablePopup` with current state
3. ✅ If no, renders nothing
4. ✅ Listens for effects (close, addCompleted)

### When User Selects Items & Clicks "Add":

**What happens:**
1. ✅ User checks boxes → ViewModel updates `selectedIds`
2. ✅ User clicks Add → ViewModel emits `AddCompleted(count)` effect
3. ✅ `popup.Render()` catches the effect
4. ✅ Calls your `onItemsAdded(count)` callback
5. ✅ ViewModel closes popup

---

## 🧩 Component Breakdown

### Your Code (What You Write)
```kotlin
val popup = rememberSimplePopup(...)  // Setup
Button(onClick = { popup.open() })    // Trigger
popup.Render()                         // Display
```

### Internal Code (Automatic)
```kotlin
• SimplePopupViewModel                // State management
• BasePopupViewModel                  // Common popup logic
• ReusablePopup                       // The UI component
• PopupUiState                        // State data class
• PopupIntent/PopupEffect             // Actions & events
```

---

## 🎯 Data Flow

```
User Action → Intent → ViewModel → State Update → UI Re-render
     ↑                                                  ↓
     └──────────────── Effect ←────────────────────────┘
```

### Example: Clicking Add Button

1. **User clicks "Add"**
   ```
   onClick = { onIntent(PopupIntent.ClickAdd) }
   ```

2. **ViewModel receives intent**
   ```kotlin
   when (intent) {
       is PopupIntent.ClickAdd -> onAdd()
   }
   ```

3. **ViewModel emits effect**
   ```kotlin
   _effects.send(PopupEffect.AddCompleted(count))
   ```

4. **UI catches effect**
   ```kotlin
   LaunchedEffect(Unit) {
       viewModel.effects.collect { effect ->
           when (effect) {
               is PopupEffect.AddCompleted -> onItemsAdded(effect.count)
           }
       }
   }
   ```

5. **Your callback runs**
   ```kotlin
   onItemsAdded = { count ->
       showSnackbar("Added $count items")
   }
   ```

---

## 🔑 Key Concepts

### 1. Unidirectional Data Flow
- State flows down (ViewModel → UI)
- Events flow up (UI → ViewModel)
- Effects flow out (ViewModel → UI callbacks)

### 2. Separation of Concerns
- **You define**: Data, callbacks, what items to show
- **Helper manages**: State, effects, open/close logic
- **UI renders**: Based on current state

### 3. Compose Remember
- `rememberSimplePopup()` survives recomposition
- ViewModel persists across configuration changes
- State is preserved automatically

---

## 💡 Why This Is Simple

### Before (Old Way)
```
You → Create ViewModel class (50 lines)
   → Create Factory (10 lines)
   → Create Popup composable (30 lines)
   → Wire everything together (20 lines)
```

### After (New Way)
```
You → Call rememberSimplePopup() (10 lines)
   → Done!
```

The complexity is **hidden inside** `SimplePopupHelper.kt`, but you only write it once and reuse it everywhere!

---

## 🎓 Summary

**rememberSimplePopup()** is like ordering food:

❌ **Before**: You had to grow ingredients, cook, serve
✅ **Now**: You just order and eat

The cooking (ViewModel, state, effects) still happens, but you don't do it!
