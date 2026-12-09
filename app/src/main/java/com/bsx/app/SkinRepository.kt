package com.bsx.app

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

data class SkinEntry(
    val id: String,
    val name: String,
    val fileName: String,
    val createdAtMillis: Long,
    val favorite: Boolean
)

class SkinRepository(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("bsx_skin_library", Context.MODE_PRIVATE)
    private val imageDirectory = File(appContext.filesDir, "skin-library")

    fun entries(): List<SkinEntry> {
        val raw = preferences.getString(KEY_ENTRIES, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val entry = SkinEntry(
                        id = item.optString("id"),
                        name = item.optString("name"),
                        fileName = item.optString("fileName"),
                        createdAtMillis = item.optLong("createdAtMillis"),
                        favorite = item.optBoolean("favorite")
                    )
                    if (entry.id.isNotBlank() &&
                        entry.name.isNotBlank() &&
                        entry.fileName.isNotBlank() &&
                        imageFile(entry).isFile
                    ) {
                        add(entry)
                    }
                }
            }.sortedWith(
                compareByDescending<SkinEntry> { it.favorite }
                    .thenByDescending { it.createdAtMillis }
            )
        }.getOrDefault(emptyList())
    }

    fun selectedId(): String? = preferences.getString(KEY_SELECTED_ID, null)

    fun imageFile(entry: SkinEntry): File = File(imageDirectory, entry.fileName)

    @Throws(IOException::class, IllegalArgumentException::class)
    fun importImage(uri: Uri, requestedName: String): SkinEntry {
        val name = SkinRules.normalizeName(requestedName)
            ?: throw IllegalArgumentException("Saisis un nom entre 1 et 40 caractères.")

        val mimeType = appContext.contentResolver.getType(uri)
        if (!SkinRules.isSupportedImageMimeType(mimeType)) {
            throw IllegalArgumentException("Formats acceptés : JPEG, PNG et WebP.")
        }

        if (!imageDirectory.exists() && !imageDirectory.mkdirs()) {
            throw IOException("Impossible de créer le dossier de skins.")
        }

        val id = UUID.randomUUID().toString()
        val temporaryFile = File(imageDirectory, id + ".tmp")
        val finalFile = File(imageDirectory, id + ".img")

        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw IOException("Impossible d’ouvrir l’image sélectionnée.")

            input.use { source ->
                FileOutputStream(temporaryFile).use { destination ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var totalBytes = 0L
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        totalBytes += count
                        if (totalBytes > SkinRules.MAX_IMAGE_BYTES) {
                            throw IOException("L’image dépasse la limite de 20 Mo.")
                        }
                        destination.write(buffer, 0, count)
                    }
                    destination.flush()
                    if (totalBytes == 0L) {
                        throw IOException("Le fichier sélectionné est vide.")
                    }
                }
            }

            if (!temporaryFile.renameTo(finalFile)) {
                throw IOException("Impossible d’enregistrer l’image.")
            }

            val entry = SkinEntry(
                id = id,
                name = name,
                fileName = finalFile.name,
                createdAtMillis = System.currentTimeMillis(),
                favorite = false
            )
            val updated = entries() + entry
            if (!persist(updated)) {
                throw IOException("Impossible d’enregistrer la collection.")
            }
            return entry
        } catch (error: Exception) {
            temporaryFile.delete()
            finalFile.delete()
            throw error
        }
    }

    fun select(id: String): Boolean {
        if (entries().none { it.id == id }) return false
        return preferences.edit().putString(KEY_SELECTED_ID, id).commit()
    }

    fun setFavorite(id: String, favorite: Boolean): Boolean {
        val updated = entries().map { entry ->
            if (entry.id == id) entry.copy(favorite = favorite) else entry
        }
        if (updated.none { it.id == id }) return false
        return persist(updated)
    }

    fun delete(id: String): Boolean {
        val current = entries()
        val entry = current.firstOrNull { it.id == id } ?: return false
        if (!persist(current.filterNot { it.id == id })) return false
        if (selectedId() == id) {
            preferences.edit().remove(KEY_SELECTED_ID).commit()
        }
        imageFile(entry).delete()
        return true
    }

    private fun persist(entries: List<SkinEntry>): Boolean {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("name", entry.name)
                    .put("fileName", entry.fileName)
                    .put("createdAtMillis", entry.createdAtMillis)
                    .put("favorite", entry.favorite)
            )
        }
        return preferences.edit().putString(KEY_ENTRIES, array.toString()).commit()
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
        const val KEY_SELECTED_ID = "selected_id"
    }
}