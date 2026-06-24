# Nghiên cứu Mô Hình DRE-KT

## Overview

**DRE-KT** là một thư viện quản lý state nhẹ, có quan điểm rõ ràng cho Kotlin & Android.
- **D**ispatch → **R**educe → **E**ffects
- Maven: `io.github.vudovn:dre-kt` (v0.1.3)
- Project type: **MOBILE (Android + Jetpack Compose)**

Mục tiêu: Hiểu sâu kiến trúc DRE, so sánh với MVI/Redux, và thực hành triển khai trên Android.

---

## Kiến Trúc Tổng Quan

```
Action ──→ Reducer (pure) ──→ ReduceResult
               │                    │
               │         ┌──────────┼──────────┐
               │         ▼          ▼           ▼
               │       State     Effects     AsyncOp
               │      (Flow)   (handlers)    (I/O)
               │         │          │           │
               └─────────┴──────────┴───────────┘
                              (result action)
```

### 3 Thành Phần Cốt Lõi

| Thành phần | Vai trò | Đặc điểm |
|------------|---------|-----------|
| **Dispatch** | Gửi `Action` vào hệ thống | Entry point duy nhất thay đổi state |
| **Reduce** | Pure function: `(State, Action) → ReduceResult` | Không có side-effect, testable 100% |
| **Effects** | Xử lý I/O, side-effects, async | Tách biệt hoàn toàn khỏi business logic |

---

## So Sánh với Các Mô Hình Khác

| Tiêu chí | DRE-KT | MVI (Android) | Redux (JS) | MVVM |
|----------|--------|---------------|------------|------|
| **Luồng dữ liệu** | Một chiều | Một chiều | Một chiều | Hai chiều |
| **Pure reducer** | ✅ | ✅ | ✅ | ❌ |
| **Side effects** | Effects layer | SideEffect | Middleware | ViewModel |
| **Độ phức tạp** | Thấp | Trung bình | Cao | Thấp |
| **Testability** | Rất cao | Cao | Cao | Trung bình |
| **Kotlin native** | ✅ | ✅ | ❌ | ✅ |

---

## Tech Stack Dự Án

| Công nghệ | Version | Mục đích |
|-----------|---------|----------|
| Kotlin | Latest | Ngôn ngữ chính |
| Jetpack Compose | BOM latest | UI Framework |
| Android SDK | compileSdk 36, minSdk 24 | Platform |
| dre-kt | v0.1.3 | State Management |
| Coroutines/Flow | Via Compose | Async & Reactive |

---

## Cấu Trúc File Hiện Tại

```
dre-kt/
├── app/
│   └── src/main/java/com/kynv1/dre_kt/
│       ├── MainActivity.kt          ← Entry point (boilerplate)
│       └── ui/theme/
│           ├── Color.kt
│           ├── Theme.kt
│           └── Type.kt
└── .agents/                         ← AG Kit (workflow tools)
```

---

## Lộ Trình Học (Task Breakdown)

### Phase 1: ANALYSIS — Lý thuyết DRE
**Agent:** `mobile-developer` | **Skill:** `architecture`

#### Task 1.1 — Hiểu Action Layer
- **INPUT:** Định nghĩa `Action` là sealed class/interface
- **OUTPUT:** Nắm được cách đặt tên, phân loại action
- **VERIFY:** Viết được ≥ 5 action cho 1 use-case cụ thể
- **Ước tính:** 10 phút

#### Task 1.2 — Hiểu Reducer (Pure Function)
- **INPUT:** `(State, Action) → ReduceResult`
- **OUTPUT:** Hiểu tại sao reducer PHẢI là pure function
- **VERIFY:** Viết được reducer không có side-effect
- **Ước tính:** 15 phút

#### Task 1.3 — Hiểu ReduceResult
- **INPUT:** Kết quả từ Reducer
- **OUTPUT:** Phân biệt `State`, `Effects`, `AsyncOp`
- **VERIFY:** Giải thích được khi nào dùng mỗi loại
- **Ước tính:** 10 phút

#### Task 1.4 — Hiểu Effects & AsyncOp
- **INPUT:** Side-effects từ ReduceResult
- **OUTPUT:** Biết cách xử lý I/O, network, database
- **VERIFY:** Mô tả luồng async từ Action đến kết quả
- **Ước tính:** 20 phút

---

### Phase 2: PLANNING — Thêm dre-kt vào project
**Agent:** `mobile-developer` | **Skill:** `plan-writing`

#### Task 2.1 — Thêm dependency dre-kt
- **INPUT:** `build.gradle.kts` hiện tại
- **OUTPUT:** `implementation("io.github.vudovn:dre-kt:0.1.3")`
- **VERIFY:** Build thành công, không conflict
- **Dependencies:** None

#### Task 2.2 — Tạo cấu trúc package DRE
- **INPUT:** Package `com.kynv1.dre_kt`
- **OUTPUT:** Các package: `action/`, `state/`, `reducer/`, `effects/`
- **VERIFY:** Structure rõ ràng, follow convention
- **Dependencies:** Task 2.1

---

### Phase 3: SOLUTIONING — Thiết kế Demo App
**Agent:** `mobile-developer` | **Skill:** `architecture`

#### Task 3.1 — Chọn Use Case thực hành

| Use Case | Actions | State | Effects |
|----------|---------|-------|---------|
| Counter | Increment, Decrement, Reset | count: Int | Log to console |
| Todo List | Add, Remove, Toggle, Load | todos: List, isLoading | Fetch from API |

#### Task 3.2 — Thiết kế State
```kotlin
// Counter example
data class CounterState(
    val count: Int = 0,
    val isLoading: Boolean = false
)

// Todo example
data class TodoState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

#### Task 3.3 — Thiết kế Actions
```kotlin
sealed class CounterAction {
    object Increment : CounterAction()
    object Decrement : CounterAction()
    object Reset : CounterAction()
}
```

---

### Phase 4: IMPLEMENTATION — Coding
**Agent:** `mobile-developer` | **Skill:** `clean-code`

#### Task 4.1 — Implement Reducer
- Pure function, không có coroutine, không có I/O
- Return `ReduceResult` với State mới + optional Effects

#### Task 4.2 — Implement Effects Handler
- Xử lý async operations
- Dispatch result action khi hoàn thành

#### Task 4.3 — Kết nối với Compose UI
- Observe State từ Flow
- Call dispatch từ UI events

#### Task 4.4 — Viết Unit Tests cho Reducer
- Test mọi action → state transition
- Verify pure function behavior

---

### Phase X: VERIFICATION — Kiểm tra

#### Checklist
- [ ] Dependency dre-kt được thêm thành công
- [ ] App build không lỗi
- [ ] Reducer là pure function (không có side-effect)
- [ ] Effects xử lý đúng async operations
- [ ] Unit tests cho Reducer pass
- [ ] UI phản ứng đúng với State changes
- [ ] Code clean, self-documenting

#### Commands
```bash
# Build check
./gradlew assembleDebug

# Unit tests
./gradlew test

# Lint
./gradlew lint
```

---

## Open Questions

> [!IMPORTANT]
> **Bạn muốn thực hành với Use Case nào?**
> 1. **Counter App** — Đơn giản, tập trung vào hiểu core concepts
> 2. **Todo List** — Có async/network, sát thực tế hơn
> 3. **Custom Use Case** — Bạn tự chọn domain

> [!NOTE]
> Project hiện tại chỉ có Compose boilerplate. Cần thêm dependency `dre-kt` vào `build.gradle.kts` trước khi code.

---

## Sau Khi Hoàn Thành Plan

```
✅ Plan tạo: dre-model-study.md

Next steps:
- Review plan và trả lời Open Questions ở trên
- Chạy /enhance để bắt đầu implementation
- Hoặc /brainstorm để đào sâu hơn về kiến trúc
```
