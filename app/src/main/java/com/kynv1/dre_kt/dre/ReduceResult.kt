package com.kynv1.dre_kt.dre

data class ReduceResult<S, A>(
    val state: S,
    val effects: List<Effect<A>> = emptyList()
)

fun interface Effect<A> {
    suspend fun execute(dispatch: (A) -> Unit)
}
