package com.sdk.core

import android.app.Activity
import android.content.Context
import android.util.Log

internal class OppoChannelSdk : ISdk {

    override fun getChannel(): String = "oppo"

    override fun init(context: Context) {
        Log.d("App=====", "OPPO SDK init")
    }

    override fun login(activity: Activity) {
        Log.d("App=====", "OPPO login")
    }

    override fun pay(activity: Activity, orderId: String) {
        Log.d("App=====", "OPPO pay: $orderId")
    }
}
