#include <jni.h>
#include <string>
#include <android/log.h>

#define LOG_TAG "BSX_CORE"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

extern "C" JNIEXPORT void JNICALL
Java_com_bsx_app_MainActivity_toggleAutoAim(JNIEnv *env, jobject thiz) {
    LOGI("Auto Aim Toggled");
    // Ta logique de cheat ici
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_bsx_app_MainActivity_getVersion(JNIEnv *env, jobject thiz) {
    return env->NewStringUTF("v1.0.0");
}
