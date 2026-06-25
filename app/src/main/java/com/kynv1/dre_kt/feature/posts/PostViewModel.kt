package com.kynv1.dre_kt.feature.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kynv1.dre_kt.data.repository.PostRepository
import com.kynv1.dre_kt.dre.DreStore

/**
 * ViewModel nhận PostRepository qua constructor injection (Koin).
 *
 * Trước khi có Koin:
 *   val repository = PostRepository(ApiClient.apiService)  ← tự tạo, khó test
 *
 * Sau khi có Koin:
 *   class PostViewModel(val repository: PostRepository)    ← Koin inject
 *
 * Lợi ích:
 * ✅ Dễ test: truyền mock repository vào constructor
 * ✅ Không phụ thuộc singleton ApiClient trong ViewModel
 * ✅ Koin quản lý lifecycle của repository
 */
class PostViewModel(private val repository: PostRepository) : ViewModel() {

    val store = DreStore<PostState, PostAction>(
        initialState = PostState(),
        reducer = { state: PostState, action: PostAction ->
            postReducer(state, action, repository)
        },
        scope = viewModelScope
    )

    init {
        store.dispatch(PostAction.LoadPosts)
    }
}
