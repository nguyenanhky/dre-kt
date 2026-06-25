package com.kynv1.dre_kt.feature.posts

import com.kynv1.dre_kt.data.model.Post

/**
 * DRE — State cho feature Posts
 *
 * Ba trường hợp UI (dùng when để render):
 * 1. isLoading=true                → hiển thị loading spinner
 * 2. posts.isNotEmpty()            → hiển thị danh sách
 * 3. error!=null                   → hiển thị lỗi + Retry
 *
 * Không bao giờ cùng lúc isLoading=true VÀ có lỗi
 * → Reducer đảm bảo điều này (xem PostReducer)
 */
data class PostState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /** Computed property tiện dùng trong UI */
    val hasError: Boolean get() = error != null
    val isEmpty: Boolean get() = posts.isEmpty() && !isLoading && !hasError
}
