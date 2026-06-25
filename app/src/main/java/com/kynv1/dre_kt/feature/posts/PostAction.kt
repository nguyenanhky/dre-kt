package com.kynv1.dre_kt.feature.posts

import com.kynv1.dre_kt.data.model.Post

/**
 * DRE — DISPATCH layer cho feature Posts
 *
 * Đặt tên theo sự kiện đã xảy ra (quá khứ), không phải lệnh:
 * ✅ LoadPosts (người dùng yêu cầu tải)
 * ✅ PostsLoaded (API trả về thành công)
 * ✅ PostsError (API thất bại)
 * ✅ RetryRequested (người dùng bấm Retry)
 */
sealed class PostAction {
    /** Người dùng yêu cầu tải danh sách bài viết */
    data object LoadPosts : PostAction()

    /** API trả về thành công — mang theo data */
    data class PostsLoaded(val posts: List<Post>) : PostAction()

    /** API thất bại — mang theo message lỗi */
    data class PostsError(val message: String) : PostAction()

    /** Người dùng bấm Retry sau khi có lỗi */
    data object RetryRequested : PostAction()
}
