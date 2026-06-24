package com.kynv1.dre_kt.counter

import android.util.Log
import com.kynv1.dre_kt.dre.Effect
import com.kynv1.dre_kt.dre.ReduceResult

/**
 * DRE — REDUCE layer
 *
 * Reducer là PURE FUNCTION: (State, Action) → ReduceResult
 *
 * Quy tắc bắt buộc:
 * ✅ Không có I/O (network, disk, log)
 * ✅ Không có random, thời gian
 * ✅ Cùng input → luôn cùng output
 * ✅ Không mutate state — tạo bản copy mới
 *
 * Tại sao quan trọng?
 * → Pure function = testable 100%, không cần mock
 * → Dễ debug: chỉ cần nhìn (state, action) là biết output
 */
fun counterReducer(
    state: CounterState,
    action: CounterAction
): ReduceResult<CounterState, CounterAction> {
    return when (action) {
        is CounterAction.Increment -> ReduceResult(
            state = state.copy(count = state.count + 1, lastAction = "Increment"),
            effects = listOf(logEffect("Incremented to ${state.count + 1}"))
        )

        is CounterAction.Decrement -> ReduceResult(
            state = state.copy(count = state.count - 1, lastAction = "Decrement"),
            effects = listOf(logEffect("Decremented to ${state.count - 1}"))
        )

        is CounterAction.Reset -> ReduceResult(
            state = state.copy(count = 0, lastAction = "Reset"),
            effects = listOf(logEffect("Reset to 0"))
        )

        is CounterAction.IncrementBy -> ReduceResult(
            state = state.copy(
                count = state.count + action.amount,
                lastAction = "IncrementBy(${action.amount})"
            ),
            effects = listOf(logEffect("IncrementBy ${action.amount} → ${state.count + action.amount}"))
        )
    }
}

/**
 * DRE — EFFECTS layer
 *
 * Effect là side-effect được MÔ TẢ bởi Reducer nhưng THỰC THI bởi Store.
 * Ở đây: log analytics (không được đặt trong Reducer!)
 */
private fun logEffect(message: String): Effect<CounterAction> = Effect { _ ->
    // Đây là nơi DÙNG được: I/O, network, analytics...
    Log.d("DRE-Counter", message)
}
