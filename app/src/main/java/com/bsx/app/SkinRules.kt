package com.bsx.app

object SkinRules {
    const val MAX_IMAGE_BYTES: Long = 20L * 1024L * 1024L

    fun normalizeName(raw: String): String? {
        val normalized = raw.trim().replace(Regex("\\s+"), " ").take(40)
        return normalized.takeIf { it.isNotBlank() }
    }

    fun isSupportedImageMimeType(mimeType: String?): Boolean {
        return when (mimeType?.lowercase()) {
            "image/jpeg", "image/png", "image/webp" -> true
            else -> false
        }
    }
}