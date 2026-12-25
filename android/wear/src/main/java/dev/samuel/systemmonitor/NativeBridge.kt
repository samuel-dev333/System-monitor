package dev.samuel.systemmonitor

/** JNI access to the shared C/C++ hardware metrics ABI. */
internal object NativeBridge {
    init {
        System.loadLibrary("system_monitor_android")
    }

    external fun getNativeSystemInfo(): String
}
