package com.sdk.core

import android.app.Activity
import android.content.Context

object SdkManager {

    private val sdk: ISdk by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        FlavorSdkProvider().provide()
    }

    fun init(context: Context) {
        sdk.init(context)
    }

    fun login(activity: Activity) {
        sdk.login(activity)
    }

    fun pay(activity: Activity, orderId: String) {
        sdk.pay(activity, orderId)
    }
}
