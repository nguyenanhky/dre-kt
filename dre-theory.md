# Lý Thuyết Mô Hình DRE (Dispatch → Reduce → Effects)

> **DRE** = **D**ispatch → **R**educe → **E**ffects  
> Một mô hình quản lý state một chiều, nhẹ, và có quan điểm rõ ràng cho Kotlin & Android.

---

## 1. Tại Sao Cần Quản Lý State?

Trước khi hiểu DRE, cần hiểu vấn đề nó giải quyết.

### Vấn đề của State không được quản lý

```
❌ State phân tán khắp nơi:
   Activity → Fragment → ViewModel → Repository → ...
   Không ai biết state đang ở đâu, ai đang thay đổi nó.
```

**Hậu quả:**
- Bug khó tái hiện ("nó bị vậy rồi tự hết")
- UI không đồng bộ với data
- Khó test
- Khó debug khi có lỗi

### Giải pháp: Luồng dữ liệu một chiều (Unidirectional Data Flow)

```
✅ Một nguồn sự thật duy nhất (Single Source of Truth)
✅ State chỉ thay đổi theo một con đường duy nhất
✅ Mọi thay đổi đều có thể trace lại được
```

---

## 2. Kiến Trúc Tổng Quan

```
┌─────────────────────────────────────────────────────────┐
│                        UI Layer                         │
│                   (Jetpack Compose)                     │
└──────────┬────────────────────────▲────────────────────┘
           │                        │
     dispatch(Action)          State (Flow)
           │                        │
           ▼                        │
┌──────────────────────────────────────────────────────┐
│                      DreStore                        │
│                                                      │
│   Action ──→ Reducer (pure) ──→ ReduceResult         │
│                                      │               │
│                          ┌───────────┼───────────┐   │
│                          ▼           ▼           ▼   │
│                        State      Effects     AsyncOp │
│                       (mới)     (handlers)    (I/O)  │
│                          │           │           │   │
│                          └───────────┴───────────┘   │
│                                  │                   │
│                         (result action)              │
└──────────────────────────────────────────────────────┘
```

**Luồng hoạt động:**
1. User tương tác → UI `dispatch(Action)`
2. Store nhận Action → gọi `Reducer`
3. Reducer tính `ReduceResult` (State mới + Effects)
4. Store cập nhật State → UI tự re-render
5. Store thực thi Effects (async I/O, network...)
6. Effects có thể dispatch thêm Action kết quả

---

## 3. Ba Layer Của DRE

### 3.1 — D: Dispatch (Action)

**Action** là sealed class/interface mô tả **điều gì đã xảy ra** trong hệ thống.

```kotlin
// Action là DATA CARRIER — không có logic
sealed class CounterAction {
    data object Increment : CounterAction()
    data object Decrement : CounterAction()
    data object Reset : CounterAction()
    data class IncrementBy(val amount: Int) : CounterAction()
}
```

#### Quy tắc của Action:
| Quy tắc | Đúng ✅ | Sai ❌ |
|---------|---------|--------|
| Đặt tên | Danh từ/Sự kiện đã xảy ra: `UserLoggedIn`, `ButtonClicked` | Lệnh: `LoginUser`, `ClickButton` |
| Chứa gì | Chỉ data cần thiết | Logic, function, side-effect |
| Kiểu | `sealed class` hoặc `sealed interface` | `enum`, open class |
| Immutable | `data object`, `data class` | `var` fields |

#### Tại sao dùng sealed class?
```kotlin
// Compiler đảm bảo xử lý TẤT CẢ actions
when (action) {
    is CounterAction.Increment -> ...
    is CounterAction.Decrement -> ...
    is CounterAction.Reset -> ...
    is CounterAction.IncrementBy -> ...
    // Thiếu case → WARNING/ERROR tại compile time
}
```

---

### 3.2 — R: Reduce (Reducer + State)

**Reducer** là **pure function** nhận `(State, Action)` và trả về `ReduceResult`.

```kotlin
// Reducer = pure function
fun counterReducer(
    state: CounterState,     // State hiện tại
    action: CounterAction    // Action vừa dispatch
): ReduceResult<CounterState, CounterAction> {
    return when (action) {
        is CounterAction.Increment -> ReduceResult(
            state = state.copy(count = state.count + 1)
        )
        is CounterAction.Reset -> ReduceResult(
            state = state.copy(count = 0)
        )
        // ...
    }
}
```

#### State — Snapshot bất biến

```kotlin
// State là data class — IMMUTABLE
data class CounterState(
    val count: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)
```

**Tại sao immutable?**
```kotlin
// ❌ SAI: Mutate state trực tiếp
fun reducer(state: CounterState, action: CounterAction): CounterState {
    state.count++ // KHÔNG được! Thay đổi object gốc
    return state
}

// ✅ ĐÚNG: Tạo bản copy mới
fun reducer(state: CounterState, action: CounterAction): CounterState {
    return state.copy(count = state.count + 1) // Object mới
}
```

---

### ⭐ Quy Tắc Vàng: Reducer PHẢI là Pure Function

> **Pure Function** = Cùng input → Luôn cùng output, không có side-effect.

```
Pure function có nghĩa là:
✅ Không có I/O (network, database, file, log)
✅ Không có random (UUID, timestamp)
✅ Không có global state
✅ Không có coroutine, thread
✅ Cùng (State, Action) → Luôn cùng ReduceResult
```

**Tại sao bắt buộc phải pure?**

| Lý do | Giải thích |
|-------|-----------|
| **Testability** | Test = gọi function với input → kiểm tra output. Không cần mock! |
| **Predictability** | Nhìn `(state, action)` là biết ngay output |
| **Debuggability** | Bug trong state? Tìm đúng reducer xử lý action đó |
| **Time-travel debug** | Replay lại sequence of actions → recreate bug |
| **Undo/Redo** | Lưu history of states, đơn giản vì state là immutable |

```kotlin
// ✅ Pure — test dễ dàng, không cần mock gì cả
@Test
fun `increment increases count by 1`() {
    val result = counterReducer(CounterState(count = 5), CounterAction.Increment)
    assertEquals(6, result.state.count)
}

// ❌ Impure — không thể test mà không mock
fun badReducer(state: CounterState, action: CounterAction): CounterState {
    Log.d("TAG", "Action: $action") // KHÔNG ĐƯỢC trong Reducer!
    return state.copy(count = state.count + 1)
}
```

---

### 3.3 — E: Effects (Side Effects)

**Effect** là mô tả của một side-effect cần được thực thi **bên ngoài Reducer**.

```kotlin
// Effect = suspend function nhận dispatch
fun interface Effect<A> {
    suspend fun execute(dispatch: (A) -> Unit)
}
```

#### Cách Reducer mô tả Effect (không thực thi):

```kotlin
fun counterReducer(state: CounterState, action: CounterAction)
    : ReduceResult<CounterState, CounterAction> {
    
    return when (action) {
        is CounterAction.Increment -> ReduceResult(
            state = state.copy(count = state.count + 1),
            
            // Reducer CHỈ MÔ TẢ effect — không tự thực thi
            effects = listOf(
                Effect { dispatch ->
                    // Store sẽ gọi code này bất đồng bộ
                    analyticsService.log("counter_incremented") // I/O ổn ở đây
                    // Có thể dispatch thêm action nếu cần
                }
            )
        )
    }
}
```

#### Các loại Effect phổ biến:

```kotlin
// 1. Log / Analytics
Effect { _ -> Log.d("DRE", "Action occurred") }

// 2. Network call → dispatch kết quả
Effect { dispatch ->
    try {
        val data = api.fetchData()               // I/O
        dispatch(AppAction.DataLoaded(data))     // Dispatch action kết quả
    } catch (e: Exception) {
        dispatch(AppAction.LoadFailed(e.message))
    }
}

// 3. Navigation
Effect { _ -> navigator.navigateTo(Screen.Home) }

// 4. Lưu vào database
Effect { _ -> database.save(entity) }

// 5. Show Toast / Snackbar
Effect { _ -> toastManager.show("Saved!") }
```

---

## 4. ReduceResult — Kết Nối Reducer và Effects

```kotlin
data class ReduceResult<S, A>(
    val state: S,                    // State mới (bắt buộc)
    val effects: List<Effect<A>> = emptyList()  // Effects cần chạy (tùy chọn)
)
```

### Ba trường hợp sử dụng:

```kotlin
// 1. Chỉ cập nhật state — không có effect
ReduceResult(state = state.copy(count = state.count + 1))

// 2. Cập nhật state + có effect
ReduceResult(
    state = state.copy(isLoading = true),
    effects = listOf(fetchDataEffect)
)

// 3. Không thay đổi state — chỉ có effect (hiếm)
ReduceResult(
    state = state,  // giữ nguyên
    effects = listOf(logEffect)
)
```

---

## 5. DreStore — Trái Tim Của Hệ Thống

```kotlin
class DreStore<S, A>(
    initialState: S,
    private val reducer: (S, A) -> ReduceResult<S, A>,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    fun dispatch(action: A) {
        // 1. Gọi Reducer đồng bộ
        val result = reducer(_state.value, action)
        
        // 2. Cập nhật state ngay lập tức
        _state.value = result.state
        
        // 3. Thực thi effects bất đồng bộ
        result.effects.forEach { effect ->
            scope.launch {
                effect.execute { resultAction -> dispatch(resultAction) }
            }
        }
    }
}
```

### Tại sao dùng StateFlow?

```kotlin
// StateFlow:
// ✅ Hot stream — luôn có giá trị hiện tại
// ✅ Tự động deduplicate (không emit nếu value không đổi)
// ✅ Thread-safe
// ✅ Tích hợp tốt với Jetpack Compose

// Trong Compose:
val state by store.state.collectAsState()
// → Re-compose tự động khi state thay đổi
```

---

## 6. Kết Nối Với UI (Jetpack Compose)

```kotlin
@Composable
fun CounterScreen(store: DreStore<CounterState, CounterAction>) {
    // UI chỉ làm 2 việc:
    
    // 1. OBSERVE state
    val state by store.state.collectAsState()
    
    // 2. DISPATCH actions khi user tương tác
    Column {
        Text(text = "Count: ${state.count}")
        
        Button(onClick = { store.dispatch(CounterAction.Increment) }) {
            Text("+")
        }
        
        Button(onClick = { store.dispatch(CounterAction.Decrement) }) {
            Text("-")
        }
    }
}
```

**UI không được:**
- Chứa business logic
- Tự thay đổi state
- Gọi API trực tiếp

---

## 7. So Sánh Với Các Mô Hình Khác

### DRE vs MVVM

| Tiêu chí | DRE | MVVM |
|----------|-----|------|
| Luồng data | Một chiều (unidirectional) | Hai chiều (bidirectional) |
| State mutation | Chỉ qua Reducer | ViewModel có thể mutate trực tiếp |
| Testability | Rất cao (pure Reducer) | Cao (nhưng cần mock LiveData) |
| Side effects | Tách biệt rõ ràng (Effects layer) | Thường nằm trong ViewModel |
| Độ phức tạp | Trung bình | Thấp |
| Phù hợp | Feature phức tạp, nhiều state | Feature đơn giản |

```
MVVM:
View ↔ ViewModel ↔ Repository

DRE:
View → dispatch(Action) → Reducer → State → View (một chiều)
```

### DRE vs MVI

| Tiêu chí | DRE | MVI |
|----------|-----|-----|
| Tư tưởng | Giống nhau (unidirectional) | Giống nhau |
| Side effects | `Effect` trong `ReduceResult` | `SideEffect` channel riêng |
| API | Đơn giản hơn | Phức tạp hơn (Orbit, etc.) |
| Learning curve | Thấp | Trung bình |

### DRE vs Redux (JavaScript)

| Tiêu chí | DRE | Redux |
|----------|-----|-------|
| Nguồn cảm hứng | Lấy ý tưởng từ Redux | Nguồn gốc |
| Ngôn ngữ | Kotlin (idiomatic) | JavaScript |
| Side effects | Built-in Effects layer | Middleware (Thunk, Saga) |
| Boilerplate | Ít hơn | Nhiều hơn |
| Type safety | ✅ Sealed class | ⚠️ Yếu hơn |

---

## 8. Luồng Async (Ví Dụ Thực Tế)

**Use case: Load danh sách users từ API**

```kotlin
// State
data class UserState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

// Actions
sealed class UserAction {
    data object LoadUsers : UserAction()
    data class UsersLoaded(val users: List<User>) : UserAction()
    data class LoadFailed(val message: String) : UserAction()
}

// Reducer (pure — không có network call!)
fun userReducer(state: UserState, action: UserAction): ReduceResult<UserState, UserAction> {
    return when (action) {
        
        is UserAction.LoadUsers -> ReduceResult(
            state = state.copy(isLoading = true, error = null),
            effects = listOf(
                // Mô tả effect — Store sẽ thực thi
                Effect { dispatch ->
                    try {
                        val users = userRepository.getUsers()  // Network I/O ở đây
                        dispatch(UserAction.UsersLoaded(users))
                    } catch (e: Exception) {
                        dispatch(UserAction.LoadFailed(e.message ?: "Unknown error"))
                    }
                }
            )
        )
        
        is UserAction.UsersLoaded -> ReduceResult(
            state = state.copy(isLoading = false, users = action.users)
        )
        
        is UserAction.LoadFailed -> ReduceResult(
            state = state.copy(isLoading = false, error = action.message)
        )
    }
}
```

**Luồng hoạt động:**
```
User bấm "Load"
   ↓
dispatch(UserAction.LoadUsers)
   ↓
Reducer: state.copy(isLoading = true) + [fetchEffect]
   ↓
Store: cập nhật state → UI hiện loading spinner
   ↓
Store: chạy fetchEffect (async)
   ↓
fetchEffect: gọi API → thành công
   ↓
dispatch(UserAction.UsersLoaded(users))
   ↓
Reducer: state.copy(isLoading = false, users = users)
   ↓
UI: hiện danh sách users
```

---

## 9. Các Quy Tắc Bắt Buộc

### ✅ Reducer Rules (Phải tuân thủ)

```
1. PURE FUNCTION
   → Không có Log, Toast, network, database trong Reducer
   → Không có coroutine, thread trong Reducer
   → Không có random, timestamp trong Reducer

2. IMMUTABLE STATE
   → Luôn dùng .copy() — không mutate object gốc

3. EXHAUSTIVE
   → Xử lý TẤT CẢ action cases (dùng when + sealed class)

4. DETERMINISTIC
   → Cùng (state, action) → Luôn cùng output
```

### ✅ Action Rules

```
1. DESCRIBE, DON'T PRESCRIBE
   → Đặt tên theo sự kiện đã xảy ra, không phải lệnh
   → ✅ UserLoggedIn  ❌ LoginUser
   → ✅ ButtonClicked ❌ ClickButton

2. DATA ONLY
   → Không có logic trong Action
   → Chỉ chứa data cần thiết cho Reducer

3. IMMUTABLE
   → Dùng data class/data object
```

### ✅ Effect Rules

```
1. TÁCH BIỆT
   → Mọi I/O phải nằm trong Effect, không phải Reducer

2. DISPATCH KẾT QUẢ
   → Effect nên dispatch Action khi hoàn thành (loading, success, error)

3. HANDLE ERRORS
   → Luôn bắt exception trong Effect và dispatch error action
```

---

## 10. Khi Nào Nên Dùng DRE?

### Phù hợp khi:
- ✅ Feature có nhiều state phức tạp (loading, error, data, pagination...)
- ✅ Cần trace lại lịch sử thay đổi state
- ✅ Nhiều async operations cùng lúc
- ✅ Team lớn, cần convention rõ ràng
- ✅ Muốn unit test business logic dễ dàng

### Không cần thiết khi:
- ❌ Screen đơn giản, ít state (chỉ cần `remember`)
- ❌ State chỉ local, không share
- ❌ Team nhỏ, prototype nhanh

---

## 11. Tóm Tắt Nhanh

```
┌─────────────────────────────────────────────────────┐
│                    DRE MODEL                        │
├──────────────┬──────────────────────────────────────┤
│ DISPATCH (D) │ Action = sealed class mô tả sự kiện  │
├──────────────┼──────────────────────────────────────┤
│ REDUCE (R)   │ Pure function: (State, Action)        │
│              │ → ReduceResult (State mới + Effects)  │
├──────────────┼──────────────────────────────────────┤
│ EFFECTS (E)  │ Tách biệt I/O ra khỏi business logic │
│              │ Async, có thể dispatch thêm Action    │
├──────────────┼──────────────────────────────────────┤
│ STORE        │ Quản lý State (StateFlow)             │
│              │ Nhận Action, gọi Reducer, chạy Effect │
├──────────────┼──────────────────────────────────────┤
│ UI           │ Chỉ: observe State + dispatch Action  │
│              │ Không có business logic               │
└──────────────┴──────────────────────────────────────┘
```

### Checklist nhanh khi code DRE:

- [ ] Action là sealed class với tên theo sự kiện?
- [ ] State là data class, immutable?
- [ ] Reducer không có Log/I/O/coroutine?
- [ ] Reducer dùng `.copy()` thay vì mutate?
- [ ] Mọi I/O nằm trong Effect?
- [ ] Effect dispatch action kết quả?
- [ ] UI chỉ observe + dispatch?
- [ ] Unit test Reducer đã viết chưa?

---

> 💡 **Nhớ:** DRE không phải magic — nó chỉ là một **convention** giúp code predictable, testable, và dễ debug.  
> Nguyên tắc cốt lõi: **"State chỉ thay đổi theo một con đường duy nhất."**
