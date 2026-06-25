package com.kynv1.dre_kt.data.repository

import com.kynv1.dre_kt.data.api.ApiService
import com.kynv1.dre_kt.data.model.Post

/**
 * Repository — lớp trung gian giữa data source và DRE Effects.
 *
 * Trả về Result<T> thay vì throw exception:
 * → Effect có thể xử lý success/failure gọn gàng
 * → Không cần try/catch lồng nhau
 *
 * Lưu ý: Repository KHÔNG biết gì về DRE (Action, State, Store).
 * Nó chỉ là data provider thuần tuý.
 */
class PostRepository(private val apiService: ApiService) {

    suspend fun getPosts(): Result<List<Post>> = runCatching {
        apiService.getPosts()
    }
}
