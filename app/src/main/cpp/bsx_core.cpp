#include <jni.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_bsx_app_MainActivity_getNativeVersion(JNIEnv* env, jobject) {
    return env->NewStringUTF("BSX Core 1.1.0");
}