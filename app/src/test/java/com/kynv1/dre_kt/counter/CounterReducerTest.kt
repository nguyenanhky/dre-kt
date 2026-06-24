package com.kynv1.dre_kt.counter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Tests cho CounterReducer
 *
 * ✅ Đây là lý do Reducer PHẢI pure:
 *    - Không cần mock, không cần Android runtime
 *    - Test chỉ là: input → output (deterministic)
 *    - Nhanh, đáng tin cậy, dễ maintain
 */
class CounterReducerTest {

    private val initialState = CounterState()

    // --- Increment ---

    @Test
    fun `increment increases count by 1`() {
        val result = counterReducer(initialState, CounterAction.Increment)

        assertEquals(1, result.state.count)
    }

    @Test
    fun `increment updates lastAction`() {
        val result = counterReducer(initialState, CounterAction.Increment)

        assertEquals("Increment", result.state.lastAction)
    }

    @Test
    fun `increment produces effects`() {
        val result = counterReducer(initialState, CounterAction.Increment)

        assertTrue("Increment should have log effect", result.effects.isNotEmpty())
    }

    // --- Decrement ---

    @Test
    fun `decrement decreases count by 1`() {
        val state = CounterState(count = 5)
        val result = counterReducer(state, CounterAction.Decrement)

        assertEquals(4, result.state.count)
    }

    @Test
    fun `decrement can go negative`() {
        val result = counterReducer(initialState, CounterAction.Decrement)

        assertEquals(-1, result.state.count)
    }

    // --- Reset ---

    @Test
    fun `reset sets count to 0`() {
        val state = CounterState(count = 99)
        val result = counterReducer(state, CounterAction.Reset)

        assertEquals(0, result.state.count)
    }

    @Test
    fun `reset updates lastAction`() {
        val result = counterReducer(CounterState(count = 10), CounterAction.Reset)

        assertEquals("Reset", result.state.lastAction)
    }

    // --- IncrementBy ---

    @Test
    fun `incrementBy increases count by given amount`() {
        val result = counterReducer(initialState, CounterAction.IncrementBy(5))

        assertEquals(5, result.state.count)
    }

    @Test
    fun `incrementBy with negative amount decreases count`() {
        val state = CounterState(count = 10)
        val result = counterReducer(state, CounterAction.IncrementBy(-3))

        assertEquals(7, result.state.count)
    }

    // --- Pure Function Property ---

    @Test
    fun `reducer does not mutate original state`() {
        val original = CounterState(count = 42)
        counterReducer(original, CounterAction.Increment)

        // State gốc KHÔNG được thay đổi
        assertEquals(42, original.count)
    }

    @Test
    fun `same input always produces same output - deterministic`() {
        val state = CounterState(count = 10)
        val action = CounterAction.IncrementBy(3)

        val result1 = counterReducer(state, action)
        val result2 = counterReducer(state, action)

        // Reducer là pure: cùng input → luôn cùng output
        assertEquals(result1.state, result2.state)
    }
}
