#include <jni.h>

JNIEXPORT jstring JNICALL
Java_com_bsx_app_NativeDiagnostics_buildInfo(JNIEnv *env, jobject thiz) {
    (void) thiz;
    return (*env)->NewStringUTF(env, "BSX native module loaded · JNI OK");
}
