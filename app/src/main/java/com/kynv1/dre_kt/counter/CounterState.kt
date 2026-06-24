package com.kynv1.dre_kt.counter

/**
 * DRE — State
 *
 * State là snapshot hiện tại của UI.
 * Immutable (data class) — mọi thay đổi tạo ra bản copy mới.
 * Không có logic — chỉ là data holder.
 */

data class CounterState(
    val count: Int = 0,
    val isLoading: Boolean = false,
    val lastAction: String = "none"
)
