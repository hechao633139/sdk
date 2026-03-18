package com.sun.sdk2

import android.app.Application
import android.util.Log
import com.sdk.core.ChannelUtils
import com.sdk.core.DependencyReflectionVerifier
import com.sdk.core.SdkManager

class App : Application() {

    override fun onCreate() {
        super.onCreate()


        val channel = BuildConfig.CHANNEL
        ChannelUtils.channel = channel
        Log.e("App=====", "channel= $channel")

        SdkManager.init(this)
        val reflectionResult = DependencyReflectionVerifier.verify(channel)
        Log.e("App=====", "dependency-check: ${reflectionResult.summary()}")
    }

}
