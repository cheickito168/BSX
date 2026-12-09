package com.bsx.app

object SkinRules {
    const val MAX_IMAGE_BYTES: Long = 20L * 1024L * 1024L

    fun normalizeName(raw: String): String? {
        val normalized = raw.trim().replace(Regex("\\s+"), " ").take(40)
        return normalized.takeIf { it.isNotBlank() }
    }

    fun isSafeImageFileName(id: String, fileName: String): Boolean {
        val validId = runCatching { java.util.UUID.fromString(id).toString() == id }.getOrDefault(false)
        return validId && fileName == "$id.img"
    }

    fun isSupportedImageMimeType(mimeType: String?): Boolean {
        return when (mimeType?.lowercase()) {
            "image/jpeg", "image/png", "image/webp" -> true
            else -> false
        }
    }
}