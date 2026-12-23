package dev.samuel.systemmonitor

/** JNI access to the shared C++ platform metadata implementation. */
internal object NativeBridge {
    init {
        System.loadLibrary("system_monitor_android")
    }

    external fun getNativeSystemInfo(): String
}
