package co.thefab.rive

import android.app.Application
import app.rive.runtime.kotlin.core.Rive

class RiveTestApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Rive.init(this)
    }
}
