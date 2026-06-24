package com.kynv1.dre_kt.dre

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * DRE Core — DreStore
 *
 * Store là trung tâm của mô hình DRE. Nó:
 * 1. Giữ State hiện tại (dưới dạng StateFlow để UI observe)
 * 2. Nhận Actions từ UI qua `dispatch()`
 * 3. Gọi Reducer để tính State mới + Effects
 * 4. Thực thi Effects bất đồng bộ
 *
 * Luồng hoạt động:
 *   UI → dispatch(Action) → Reducer → ReduceResult
 *                                          │
 *                              ┌───────────┼───────────┐
 *                              ▼           ▼           ▼
 *                           State(new)  Effects    (more Actions)
 *
 * @param initialState State khởi tạo
 * @param reducer Pure function: (State, Action) → ReduceResult
 * @param scope CoroutineScope để chạy Effects (default: SupervisorJob + IO)
 */
class DreStore<S, A>(
    initialState: S,
    private val reducer: (S, A) -> ReduceResult<S, A>,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val _state = MutableStateFlow(initialState)

    /** StateFlow để UI collect — emit mỗi khi State thay đổi */
    val state: StateFlow<S> = _state.asStateFlow()

    /**
     * DISPATCH — Entry point duy nhất để thay đổi State.
     *
     * Gọi Reducer đồng bộ để đảm bảo state updates nhất quán.
     * Sau đó launch Effects bất đồng bộ trên coroutine scope.
     */
    fun dispatch(action: A) {
        val current = _state.value
        val result = reducer(current, action)

        // Cập nhật state ngay lập tức (đồng bộ)
        _state.value = result.state

        // Thực thi effects bất đồng bộ
        result.effects.forEach { effect ->
            scope.launch {
                effect.execute { resultAction -> dispatch(resultAction) }
            }
        }
    }
}
