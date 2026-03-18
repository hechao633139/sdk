package com.sdk.core

data class DependencyReflectionResult(
    val channel: String,
    val hasRxJava: Boolean,
    val hasMmkv: Boolean
) {
    fun summary(): String {
        return "channel=$channel, hasRxJava=$hasRxJava, hasMmkv=$hasMmkv"
    }
}

object DependencyReflectionVerifier {

    fun verify(channel: String = ChannelUtils.channel): DependencyReflectionResult {
        val normalized = channel.lowercase()
        val hasRxJava = classExists("io.reactivex.rxjava3.core.Observable")
//        val hasMmkv = classExists("com.tencent.mmkv.BuildConfig") // BuildConfig 可能被 R8 移除或改名
        val hasMmkv = classExists("com.tencent.mmkv.MMKV")
        return DependencyReflectionResult(
            channel = normalized,
            hasRxJava = hasRxJava,
            hasMmkv = hasMmkv
        )
    }

    private fun classExists(className: String): Boolean {
        return try {
            Class.forName(className)
            true
        } catch (_: ClassNotFoundException) {
            false
        } catch (_: Throwable) {
            false
        }
    }
}
