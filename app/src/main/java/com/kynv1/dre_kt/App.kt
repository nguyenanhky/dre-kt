package com.kynv1.dre_kt

import android.app.Application
import com.kynv1.dre_kt.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Application class — entry point khởi động Koin.
 *
 * startKoin phải được gọi trước khi bất kỳ Activity nào chạy,
 * vì vậy đặt trong Application.onCreate() là đúng nhất.
 */
class App : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(appModule)
        }
    }
}
