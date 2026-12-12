package com.example.cloner

import android.app.Application
import android.content.Context

class App : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        CloneEngine.attach(base)   // must run before anything else
    }
    override fun onCreate() {
        super.onCreate()
        CloneEngine.create()
    }
}
