package com.kynv1.dre_kt.counter

/**
 * DRE — DISPATCH layer
 *
 * Action mô tả *điều gì xảy ra* trong hệ thống.
 * Sealed class đảm bảo toàn bộ actions được biết tại compile-time.
 * Không chứa logic — chỉ là data carrier.
 */
sealed class CounterAction {
    /** Tăng counter lên 1 */
    data object Increment : CounterAction()

    /** Giảm counter xuống 1 */
    data object Decrement : CounterAction()

    /** Reset về 0 */
    data object Reset : CounterAction()

    /** Tăng theo một số tùy ý */
    data class IncrementBy(val amount: Int) : CounterAction()
}
