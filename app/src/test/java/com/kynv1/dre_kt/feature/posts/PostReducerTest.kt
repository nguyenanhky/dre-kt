package com.kynv1.dre_kt.feature.posts

import com.kynv1.dre_kt.data.model.Post
import com.kynv1.dre_kt.data.repository.PostRepository
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests cho PostReducer.
 *
 * Chứng minh lợi ích của Pure Function:
 * → Không cần mock network, không cần Android runtime
 * → Test chỉ kiểm tra (state, action) → ReduceResult
 * → Nhanh, deterministic, 100% reliable
 */
class PostReducerTest {

    // Repository chỉ cần cho Effect creation — không cần mock thật
    private val mockRepository = mockk<PostRepository>(relaxed = true)

    private val initialState = PostState()

    // --- LoadPosts ---

    @Test
    fun `LoadPosts sets isLoading to true`() {
        val result = postReducer(initialState, PostAction.LoadPosts, mockRepository)

        assertTrue(result.state.isLoading)
    }

    @Test
    fun `LoadPosts clears previous error`() {
        val errorState = PostState(error = "Old error")
        val result = postReducer(errorState, PostAction.LoadPosts, mockRepository)

        assertNull(result.state.error)
    }

    @Test
    fun `LoadPosts produces fetchEffect`() {
        val result = postReducer(initialState, PostAction.LoadPosts, mockRepository)

        assertTrue("Should have fetch effect", result.effects.isNotEmpty())
    }

    @Test
    fun `LoadPosts does not change posts list`() {
        val posts = listOf(Post(1, 1, "Title", "Body"))
        val stateWithPosts = PostState(posts = posts)

        val result = postReducer(stateWithPosts, PostAction.LoadPosts, mockRepository)

        // Posts giữ nguyên trong khi loading
        assertEquals(posts, result.state.posts)
    }

    // --- PostsLoaded ---

    @Test
    fun `PostsLoaded updates posts and clears loading`() {
        val loadingState = PostState(isLoading = true)
        val posts = listOf(
            Post(1, 1, "Title 1", "Body 1"),
            Post(2, 1, "Title 2", "Body 2")
        )

        val result = postReducer(loadingState, PostAction.PostsLoaded(posts), mockRepository)

        assertEquals(posts, result.state.posts)
        assertFalse(result.state.isLoading)
        assertNull(result.state.error)
    }

    @Test
    fun `PostsLoaded has no effects`() {
        val result = postReducer(
            initialState,
            PostAction.PostsLoaded(emptyList()),
            mockRepository
        )

        assertTrue(result.effects.isEmpty())
    }

    // --- PostsError ---

    @Test
    fun `PostsError sets error message and clears loading`() {
        val loadingState = PostState(isLoading = true)

        val result = postReducer(
            loadingState,
            PostAction.PostsError("Network error"),
            mockRepository
        )

        assertEquals("Network error", result.state.error)
        assertFalse(result.state.isLoading)
    }

    @Test
    fun `PostsError does not clear existing posts`() {
        val posts = listOf(Post(1, 1, "Title", "Body"))
        val state = PostState(posts = posts, isLoading = true)

        val result = postReducer(state, PostAction.PostsError("Error"), mockRepository)

        assertEquals(posts, result.state.posts)
    }

    // --- RetryRequested ---

    @Test
    fun `RetryRequested resets to loading and clears error`() {
        val errorState = PostState(error = "Previous error", isLoading = false)

        val result = postReducer(errorState, PostAction.RetryRequested, mockRepository)

        assertTrue(result.state.isLoading)
        assertNull(result.state.error)
    }

    @Test
    fun `RetryRequested produces fetchEffect`() {
        val result = postReducer(initialState, PostAction.RetryRequested, mockRepository)

        assertTrue(result.effects.isNotEmpty())
    }

    // --- Pure Function Properties ---

    @Test
    fun `reducer does not mutate original state`() {
        val original = PostState(posts = listOf(Post(1, 1, "T", "B")))
        val originalSize = original.posts.size

        postReducer(original, PostAction.LoadPosts, mockRepository)

        assertEquals(originalSize, original.posts.size)
    }

    @Test
    fun `same input always produces same output`() {
        val state = PostState()
        val action = PostAction.PostsLoaded(listOf(Post(1, 1, "T", "B")))

        val result1 = postReducer(state, action, mockRepository)
        val result2 = postReducer(state, action, mockRepository)

        assertEquals(result1.state, result2.state)
    }
}
