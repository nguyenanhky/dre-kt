# Sequence Diagram — Mô Hình DRE

---

## 1. Luồng Cơ Bản (Không có Effect)

```mermaid
sequenceDiagram
    actor User
    participant UI as UI (Compose)
    participant Store as DreStore
    participant Reducer as Reducer<br/>(pure function)

    User->>UI: Bấm nút "+1"
    UI->>Store: dispatch(Increment)
    
    activate Store
    Store->>Reducer: reducer(currentState, Increment)
    activate Reducer
    Reducer-->>Store: ReduceResult(state=count+1, effects=[])
    deactivate Reducer
    
    Store->>Store: _state.value = newState
    Store-->>UI: StateFlow emit (count = 1)
    deactivate Store
    
    UI-->>User: Re-render: hiển thị "1"
```

---

## 2. Luồng Async Với Effect (Gọi API)

```mermaid
sequenceDiagram
    actor User
    participant UI as UI (Compose)
    participant Store as DreStore
    participant Reducer as Reducer<br/>(pure function)
    participant Effect as Effect<br/>(coroutine)
    participant API as Remote API

    User->>UI: Bấm "Load Users"
    UI->>Store: dispatch(LoadUsers)

    activate Store
    Store->>Reducer: reducer(state, LoadUsers)
    activate Reducer
    Note over Reducer: Pure function!<br/>Không gọi API ở đây
    Reducer-->>Store: ReduceResult(<br/>  state=isLoading:true,<br/>  effects=[fetchEffect]<br/>)
    deactivate Reducer

    Store->>Store: _state.value = isLoading:true
    Store-->>UI: StateFlow emit (isLoading=true)
    UI-->>User: Hiển thị Loading Spinner

    Store->>Effect: launch { fetchEffect.execute(dispatch) }
    deactivate Store

    activate Effect
    Effect->>API: userRepository.getUsers()
    activate API
    API-->>Effect: List<User>
    deactivate API

    Effect->>Store: dispatch(UsersLoaded(users))
    deactivate Effect

    activate Store
    Store->>Reducer: reducer(state, UsersLoaded)
    activate Reducer
    Reducer-->>Store: ReduceResult(<br/>  state=users:list, isLoading:false<br/>)
    deactivate Reducer

    Store->>Store: _state.value = newState
    Store-->>UI: StateFlow emit (users=[...])
    deactivate Store

    UI-->>User: Hiển thị danh sách users
```

---

## 3. Luồng Xử Lý Lỗi (Error Handling)

```mermaid
sequenceDiagram
    actor User
    participant UI as UI (Compose)
    participant Store as DreStore
    participant Reducer as Reducer
    participant Effect as Effect<br/>(coroutine)
    participant API as Remote API

    User->>UI: Bấm "Load"
    UI->>Store: dispatch(LoadUsers)

    activate Store
    Store->>Reducer: reducer(state, LoadUsers)
    Reducer-->>Store: ReduceResult(<br/>  state=isLoading:true,<br/>  effects=[fetchEffect]<br/>)
    Store->>Store: _state.value = isLoading:true
    Store-->>UI: emit(isLoading=true)
    UI-->>User: Loading...

    Store->>Effect: launch fetchEffect
    deactivate Store

    activate Effect
    Effect->>API: getUsers()
    activate API
    API-->>Effect: ❌ Exception (Network Error)
    deactivate API

    Note over Effect: catch(e: Exception)
    Effect->>Store: dispatch(LoadFailed("Network Error"))
    deactivate Effect

    activate Store
    Store->>Reducer: reducer(state, LoadFailed)
    Reducer-->>Store: ReduceResult(<br/>  state=error:"Network Error",<br/>        isLoading:false<br/>)
    Store->>Store: _state.value = error state
    Store-->>UI: emit(error="Network Error")
    deactivate Store

    UI-->>User: ❌ Hiển thị Error message
```

---

## 4. Luồng Đầy Đủ — Nhiều Actions Liên Tiếp

```mermaid
sequenceDiagram
    actor User
    participant UI as UI (Compose)
    participant Store as DreStore
    participant Reducer as Reducer
    participant Effect as Effect

    Note over User,Effect: Initial state: count=0

    User->>UI: Bấm "+"
    UI->>Store: dispatch(Increment)
    Store->>Reducer: (count=0, Increment)
    Reducer-->>Store: (count=1, [logEffect])
    Store-->>UI: count=1
    Store->>Effect: log("Incremented to 1")
    UI-->>User: count=1 ✅

    User->>UI: Bấm "+5"
    UI->>Store: dispatch(IncrementBy(5))
    Store->>Reducer: (count=1, IncrementBy(5))
    Reducer-->>Store: (count=6, [logEffect])
    Store-->>UI: count=6
    UI-->>User: count=6 ✅

    User->>UI: Bấm "Reset"
    UI->>Store: dispatch(Reset)
    Store->>Reducer: (count=6, Reset)
    Reducer-->>Store: (count=0, [logEffect])
    Store-->>UI: count=0
    UI-->>User: count=0 ✅

    Note over User,Effect: Mọi state change đều có thể trace lại!
```

---

## 5. So Sánh: DRE vs MVVM (Sequence)

```mermaid
sequenceDiagram
    box DRE Model
    actor UserA as User
    participant UIA as UI
    participant StoreA as DreStore
    participant ReducerA as Reducer
    end

    box MVVM Model
    actor UserB as User
    participant UIB as UI
    participant VM as ViewModel
    participant RepoB as Repository
    end

    rect rgb(20, 40, 60)
        Note over UserA,ReducerA: ✅ DRE — Một chiều, predictable
        UserA->>UIA: tap()
        UIA->>StoreA: dispatch(Action)
        StoreA->>ReducerA: reduce(state, action)
        ReducerA-->>StoreA: ReduceResult (pure!)
        StoreA-->>UIA: State (Flow)
        UIA-->>UserA: render
    end

    rect rgb(40, 20, 60)
        Note over UserB,RepoB: ⚠️ MVVM — Có thể hai chiều
        UserB->>UIB: tap()
        UIB->>VM: onButtonClick()
        VM->>RepoB: fetchData()
        RepoB-->>VM: Result
        VM->>VM: _liveData.value = ... (mutation)
        VM-->>UIB: LiveData / StateFlow
        UIB-->>UserB: render
    end
```

---

## 6. Vòng Đời Của Một Action

```mermaid
sequenceDiagram
    participant A as Action
    participant S as DreStore
    participant R as Reducer
    participant SR as ReduceResult
    participant E as Effects Layer
    participant ST as State (StateFlow)

    Note over A: sealed class<br/>Increment / LoadData / etc.

    A->>S: dispatch(action)
    S->>R: reducer(currentState, action)
    
    Note over R: ⭐ PURE FUNCTION<br/>Không có I/O<br/>Không có coroutine

    R->>SR: return ReduceResult(newState, effects)
    SR->>S: trả về
    
    S->>ST: _state.value = newState
    Note over ST: StateFlow emit<br/>UI tự re-compose

    alt Có Effects
        S->>E: launch { effect.execute(dispatch) }
        Note over E: Chạy bất đồng bộ<br/>Network, DB, Log...
        E->>S: dispatch(ResultAction)
        Note over S: Vòng lặp tiếp tục...
    else Không có Effects
        Note over S: Done ✅
    end
```

---

> 💡 **Điểm mấu chốt từ các diagram:**
> 
> - **Reducer** luôn là hộp đen `(State, Action) → ReduceResult` — **không có mũi tên ra ngoài**
> - **Effects** là nơi DUY NHẤT có thể gọi API, database, log
> - **StateFlow** là cầu nối duy nhất giữa Store và UI
> - Mọi thay đổi state đều đi qua **một con đường duy nhất**: `dispatch → reduce → state`
