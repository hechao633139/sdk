package com.sdk.core

import android.app.Activity
import android.content.Context
import android.util.Log

internal class VivoChannelSdk : ISdk {

    override fun getChannel(): String = "vivo"

    override fun init(context: Context) {
        Log.d("App=====", "Vivo SDK init")
    }

    override fun login(activity: Activity) {
        Log.d("App=====", "Vivo login")
    }

    override fun pay(activity: Activity, orderId: String) {
        Log.d("App=====", "Vivo pay: $orderId")
    }
}
