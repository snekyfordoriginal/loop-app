package com.codeclub.loop

import android.app.Application

/** Spustí se jednou při startu aplikace – inicializuje ruční DI kontejner. */
class LoopApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
