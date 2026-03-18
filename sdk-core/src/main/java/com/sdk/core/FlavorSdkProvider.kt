package com.sdk.core

internal class FlavorSdkProvider {

    fun provide(): ISdk {
        val issuedChannelClass = sdkClassNameByChannel(ChannelUtils.channel)
        if (issuedChannelClass != null) {
            try {
                return createSdk(issuedChannelClass)
            } catch (_: ClassNotFoundException) {
            }
        }
        return createSdk(BuildConfig.SDK_IMPL_CLASS)
    }

    private fun createSdk(className: String): ISdk {
        val sdkClass = Class.forName(className)
        val instance = sdkClass.getDeclaredConstructor().newInstance()
        return instance as ISdk
    }

    private fun sdkClassNameByChannel(channel: String): String? {
        return when (channel) {
            "oppo" -> "com.sdk.core.OppoChannelSdk"
            "vivo" -> "com.sdk.core.VivoChannelSdk"
            "huawei" -> "com.sdk.core.HuaweiChannelSdk"
            else -> null
        }
    }
}
