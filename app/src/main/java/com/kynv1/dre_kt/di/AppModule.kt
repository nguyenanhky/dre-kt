package com.kynv1.dre_kt.di

import com.kynv1.dre_kt.data.api.ApiClient
import com.kynv1.dre_kt.data.repository.PostRepository
import com.kynv1.dre_kt.feature.posts.PostViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin DI Module
 *
 * Định nghĩa cách tạo mọi dependency trong app.
 * Koin sẽ tự inject đúng chỗ khi cần.
 *
 * Thứ tự dependency:
 *   ApiService ← ApiClient (singleton)
 *       ↓
 *   PostRepository (singleton)
 *       ↓
 *   PostViewModel (mới mỗi lần, scoped to screen)
 */
val appModule = module {

    // Data layer — single instance dùng chung toàn app
    single { ApiClient.apiService }

    single { PostRepository(get()) }   // get() = inject ApiService

    // Feature: Posts — ViewModel mới cho mỗi screen
    viewModel { PostViewModel(get()) } // get() = inject PostRepository
}
