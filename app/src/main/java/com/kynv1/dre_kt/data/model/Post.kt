package com.kynv1.dre_kt.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data model mapping JSON response từ GET /posts
 * https://jsonplaceholder.typicode.com/posts
 *
 * Response mẫu:
 * {
 *   "userId": 1,
 *   "id": 1,
 *   "title": "sunt aut facere...",
 *   "body": "quia et suscipit..."
 * }
 */
data class Post(
    @SerializedName("id")
    val id: Int,
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("body")
    val body: String
)
