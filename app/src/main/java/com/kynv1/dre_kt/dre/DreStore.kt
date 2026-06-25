package com.kynv1.dre_kt.dre

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DreStore<S, A>(
    initialState: S,
    private val reducer: (S, A) -> ReduceResult<S, A>,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    fun dispatch(action: A) {
        val result = reducer(_state.value, action)
        _state.value = result.state
        result.effects.forEach { effect ->
            scope.launch {
                effect.execute { dispatch(it) }
            }
        }
    }
}
