package com.sdk.core

object ChannelUtils {

    var channel: String = "default"
        set(value) {
            field = value.trim().lowercase()
        }

}
