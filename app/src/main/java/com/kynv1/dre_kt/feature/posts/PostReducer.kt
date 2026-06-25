package com.kynv1.dre_kt.feature.posts

import com.kynv1.dre_kt.data.repository.PostRepository
import com.kynv1.dre_kt.dre.Effect
import com.kynv1.dre_kt.dre.ReduceResult

fun postReducer(
    state: PostState,
    action: PostAction,
    repository: PostRepository
): ReduceResult<PostState, PostAction> = when (action) {
    is PostAction.LoadPosts -> ReduceResult(
        state = state.copy(isLoading = true, error = null),
        effects = listOf(fetchPostsEffect(repository))
    )
    is PostAction.PostsLoaded -> ReduceResult(
        state = state.copy(posts = action.posts, isLoading = false, error = null)
    )
    is PostAction.PostsError -> ReduceResult(
        state = state.copy(isLoading = false, error = action.message)
    )
    is PostAction.RetryRequested -> ReduceResult(
        state = state.copy(isLoading = true, error = null),
        effects = listOf(fetchPostsEffect(repository))
    )
}

private fun fetchPostsEffect(repository: PostRepository): Effect<PostAction> =
    Effect { dispatch ->
        repository.getPosts().fold(
            onSuccess = { dispatch(PostAction.PostsLoaded(it)) },
            onFailure = { dispatch(PostAction.PostsError(it.message ?: "Unknown error")) }
        )
    }
