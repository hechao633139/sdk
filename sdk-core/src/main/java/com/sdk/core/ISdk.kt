package com.sdk.core


import android.app.Activity
import android.content.Context

interface ISdk {

    fun getChannel(): String

    fun init(context: Context)

    fun login(activity: Activity)

    fun pay(activity: Activity, orderId: String)
}
