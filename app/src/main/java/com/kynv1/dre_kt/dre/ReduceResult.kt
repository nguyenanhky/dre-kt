package com.kynv1.dre_kt.dre

/**
 * DRE Core — ReduceResult
 *
 * Kết quả trả về từ Reducer sau khi xử lý một Action.
 *
 * Reducer KHÔNG tự xử lý side-effects — nó chỉ MÔ TẢ những gì cần xảy ra.
 * DreStore sẽ đọc ReduceResult và thực thi tương ứng.
 *
 * @param state State mới sau khi reduce
 * @param effects Danh sách side-effects cần thực thi (mặc định: rỗng)
 */
data class ReduceResult<S, A>(
    val state: S,
    val effects: List<Effect<A>> = emptyList()
)

/**
 * Effect đại diện cho một side-effect bất đồng bộ.
 *
 * Là một suspend function nhận `dispatch` và thực thi I/O.
 * Sau khi hoàn thành, nó dispatch một Action kết quả trở lại Store.
 *
 * Ví dụ: gọi API, đọc database, log analytics...
 */
fun interface Effect<A> {
    suspend fun execute(dispatch: (A) -> Unit)
}
