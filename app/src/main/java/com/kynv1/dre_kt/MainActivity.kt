package com.kynv1.dre_kt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kynv1.dre_kt.feature.posts.PostScreen
import com.kynv1.dre_kt.ui.theme.DrektTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrektTheme {
                PostScreen()
            }
        }
    }
}