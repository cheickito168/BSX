#include "include/CosmeticManager.hpp"

#include <jni.h>

#include <string>
#include <utility>

namespace {
bsx::CosmeticManager g_cosmeticManager;

bool readAssetId(JNIEnv* env, jstring value, std::string& output) {
    if (value == nullptr) {
        output.clear();
        return true;
    }

    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) {
        return false;
    }

    output.assign(chars);
    env->ReleaseStringUTFChars(value, chars);
    return bsx::CosmeticManager::isValidAssetId(output);
}
} // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_bsx_app_MainActivity_getNativeVersion(JNIEnv* env, jobject) {
    return env->NewStringUTF("BSX Core 1.2.0 (C++20)");
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_bsx_app_MainActivity_nativeSetCosmetic(
    JNIEnv* env,
    jobject,
    jint slot,
    jboolean enabled,
    jstring assetId
) {
    std::string id;
    if (!readAssetId(env, assetId, id)) {
        return JNI_FALSE;
    }

    const auto selectedSlot = static_cast<bsx::config::CosmeticSlot>(slot);
    return g_cosmeticManager.set(
        selectedSlot,
        enabled == JNI_TRUE,
        std::move(id)
    ) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_bsx_app_MainActivity_nativeGetCosmeticState(
    JNIEnv* env,
    jobject,
    jint slot
) {
    const auto selectedSlot = static_cast<bsx::config::CosmeticSlot>(slot);
    const auto selection = g_cosmeticManager.get(selectedSlot);

    // Asset IDs are restricted to a JSON-safe ASCII character set.
    const std::string json =
        std::string("{\"enabled\":") +
        (selection.enabled ? "true" : "false") +
        ",\"asset_id\":\"" + selection.assetId + "\"}";

    return env->NewStringUTF(json.c_str());
}
