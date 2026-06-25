package com.kynv1.dre_kt.data.api

import com.kynv1.dre_kt.data.model.Post
import retrofit2.http.GET

/**
 * Retrofit interface định nghĩa các API endpoint.
 *
 * Retrofit tự generate implementation từ annotations.
 * suspend function → tương thích với Coroutines (dùng trong Effect).
 */
interface ApiService {

    @GET("posts")
    suspend fun getPosts(): List<Post>
}
