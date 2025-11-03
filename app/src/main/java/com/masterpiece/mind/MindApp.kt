package com.masterpiece.mind

import android.app.ActivityManager
import android.app.Application
import com.masterpiece.mind.BuildConfig
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class MindApp : Application() {

    override fun onCreate() {
        super.onCreate()
        if (!isMainProcess()) return

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        Timber.tag("Init").i("Timber planted. App ready.")
    }

    private fun isMainProcess(): Boolean {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val pid = android.os.Process.myPid()
        val p = am.runningAppProcesses?.firstOrNull { it.pid == pid }
        return p?.processName == packageName
    }
}
