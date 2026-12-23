#include <jni.h>
#include "system_info.h"

#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_dev_samuel_systemmonitor_NativeBridge_getNativeSystemInfo(JNIEnv* environment, jobject) {
    const auto info = system_monitor::get_system_info();
    const std::string result = info.operating_system + " · " + info.architecture + " · kernel " + info.kernel_release;
    return environment->NewStringUTF(result.c_str());
}
