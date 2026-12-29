package app.jellume.nativeapp

import android.app.Application

class JellumeNativeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
    }
}
