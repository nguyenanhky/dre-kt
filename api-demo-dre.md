# Plan: Demo App — Call API Theo Cau Truc DRE

## Overview

Build Android app demo goi API **JSONPlaceholder** theo dung kien truc DRE:
- **GET** `https://jsonplaceholder.typicode.com/posts`
- Hien thi trang thai: Loading → Success → Error
- Tap trung cau truc DRE, UI toi gian

**Project type:** MOBILE (Android + Jetpack Compose)

---

## Kien Truc DRE Cho Feature Posts

```
UI (Compose)
    │ dispatch(LoadPosts)
    ▼
DreStore
    │ reducer(state, LoadPosts)
    ▼
Reducer (pure)
    │ return ReduceResult(
    │   state = isLoading:true,
    │   effects = [fetchPostsEffect]
    │ )
    ▼
DreStore -> launch { fetchPostsEffect.execute() }
    │
    ▼
Effect (async - Retrofit)
    │ -> dispatch(PostsLoaded(posts))
    │ -> dispatch(PostsError(msg))
    ▼
Reducer lai -> state moi -> UI re-render
```

---

## Tech Stack

| Cong nghe | Version | Muc dich |
|-----------|---------|----------|
| Kotlin | 2.2.10 | Ngon ngu |
| Jetpack Compose | BOM 2026.02.01 | UI |
| Retrofit | 2.11.0 | HTTP client |
| Gson Converter | 2.11.0 | JSON parse |
| OkHttp Logging | 4.12.0 | Debug network |
| Coroutines | 1.8.1 | Async |
| ViewModel | 2.11.0 | Store lifecycle |
| DRE Core | (tu build - da co) | State management |

---

## Cau Truc File

```
app/src/main/java/com/kynv1/dre_kt/
├── dre/                    (da co)
│   ├── DreStore.kt
│   └── ReduceResult.kt
│
├── data/                   [NEW] Data layer
│   ├── model/
│   │   └── Post.kt
│   ├── api/
│   │   ├── ApiService.kt
│   │   └── ApiClient.kt
│   └── repository/
│       └── PostRepository.kt
│
├── posts/                  [NEW] DRE Feature
│   ├── PostAction.kt       D: Actions
│   ├── PostState.kt        R: State
│   ├── PostReducer.kt      R: Reducer (pure)
│   ├── PostViewModel.kt    Store + lifecycle
│   └── PostScreen.kt       UI (Compose)
│
└── MainActivity.kt         [MODIFY]
```

---

## Task Breakdown

### Phase 2: Setup

#### Task 2.1 — Them Retrofit + Coroutines vao gradle
- **INPUT:** libs.versions.toml + build.gradle.kts
- **OUTPUT:** Retrofit, Gson, OkHttp, Coroutines, ViewModel
- **VERIFY:** Build khong loi
- **Dependencies:** None

---

### Phase 3: Data Layer

#### Task 3.1 — Post data model
- **INPUT:** JSON response tu GET /posts
- **OUTPUT:** `data class Post(id, userId, title, body)`
- **VERIFY:** Fields khop voi API response

#### Task 3.2 — ApiService (Retrofit interface)
- **INPUT:** Base URL jsonplaceholder.typicode.com
- **OUTPUT:** `suspend fun getPosts(): List<Post>`
- **VERIFY:** Compile OK

#### Task 3.3 — ApiClient (Singleton)
- **INPUT:** ApiService
- **OUTPUT:** Retrofit instance + Gson + OkHttp logging
- **VERIFY:** Khoi tao khong loi

#### Task 3.4 — PostRepository
- **INPUT:** ApiClient
- **OUTPUT:** `suspend fun getPosts(): Result<List<Post>>`
- **VERIFY:** Wrap exception thanh Result.failure

---

### Phase 4: DRE Feature Layer

#### Task 4.1 — PostAction (sealed class)
```kotlin
sealed class PostAction {
    data object LoadPosts : PostAction()
    data class PostsLoaded(val posts: List<Post>) : PostAction()
    data class PostsError(val message: String) : PostAction()
    data object Retry : PostAction()
}
```

#### Task 4.2 — PostState (data class)
```kotlin
data class PostState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

#### Task 4.3 — PostReducer (pure function)
- KHONG co Retrofit/Log ben trong
- LoadPosts -> isLoading=true + [fetchEffect]
- PostsLoaded -> posts=[...], isLoading=false
- PostsError -> error=msg, isLoading=false
- Retry -> goi lai LoadPosts logic

#### Task 4.4 — PostViewModel
- DreStore dung viewModelScope
- Expose store.state va dispatch

#### Task 4.5 — PostScreen (Compose)
- isLoading=true -> CircularProgressIndicator
- posts.isNotEmpty() -> LazyColumn
- error!=null -> Text + Retry button

---

### Phase X: Verification

#### Checklist
- [ ] Build thanh cong
- [ ] Network call duoc goi (Logcat OkHttp)
- [ ] isLoading=true khi goi API
- [ ] Hien thi danh sach posts
- [ ] Hien thi loi khi mat mang
- [ ] Reducer KHONG co Retrofit ben trong
- [ ] Unit test Reducer pass

#### Commands
```bash
./gradlew assembleDebug
./gradlew :app:testDebugUnitTest
```
