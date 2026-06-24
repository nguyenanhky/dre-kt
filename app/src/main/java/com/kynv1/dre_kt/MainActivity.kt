package com.kynv1.dre_kt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kynv1.dre_kt.counter.CounterAction
import com.kynv1.dre_kt.counter.CounterScreen
import com.kynv1.dre_kt.counter.CounterState
import com.kynv1.dre_kt.counter.counterReducer
import com.kynv1.dre_kt.dre.DreStore
import com.kynv1.dre_kt.ui.theme.DrektTheme

/**
 * Điểm khởi đầu của app.
 *
 * Ở đây chúng ta:
 * 1. Tạo DreStore với state khởi tạo và reducer
 * 2. Truyền store vào CounterScreen
 *
 * Lưu ý: Store nên được tạo trong ViewModel để survive configuration changes.
 * Ở đây tạo trực tiếp trong Activity để đơn giản hóa demo.
 */
class MainActivity : ComponentActivity() {

    // Store sống theo lifecycle của Activity
    private val counterStore = DreStore(
        initialState = CounterState(),
        reducer = ::counterReducer
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrektTheme {
                CounterScreen(store = counterStore)
            }
        }
    }
}