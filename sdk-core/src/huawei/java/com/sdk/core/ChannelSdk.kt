package com.sdk.core

import android.app.Activity
import android.content.Context
import android.util.Log

internal class HuaweiChannelSdk : ISdk {

    override fun getChannel(): String = "huawei"

    override fun init(context: Context) {
        Log.d("App=====", "Huawei SDK init")
    }

    override fun login(activity: Activity) {
        Log.d("App=====", "Huawei login")
    }

    override fun pay(activity: Activity, orderId: String) {
        Log.d("App=====", "Huawei pay: $orderId")
    }
}
