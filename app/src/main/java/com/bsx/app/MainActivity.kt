package com.bsx.app

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        init {
            System.loadLibrary("bsx_core")
        }

        private const val BACKGROUND = 0xFF101014.toInt()
        private const val SURFACE = 0xFF1B1B22.toInt()
        private const val ORANGE = 0xFFFF6A00.toInt()
        private const val TEXT = 0xFFF5F5F7.toInt()
        private const val MUTED = 0xFFAAAAB4.toInt()
    }

    private lateinit var repository: SkinRepository
    private lateinit var listContainer: LinearLayout
    private lateinit var catalogContainer: LinearLayout
    private lateinit var loadoutPreferences: SharedPreferences

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) showImportNameDialog(uri)
    }

    private external fun getNativeVersion(): String
    private external fun nativeSetCosmetic(slot: Int, enabled: Boolean, assetId: String): Boolean
    private external fun nativeGetCosmeticState(slot: Int): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = SkinRepository(this)
        loadoutPreferences = getSharedPreferences("local_cosmetic_loadout", MODE_PRIVATE)
        renderScreen()
    }

    private fun renderScreen() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(BACKGROUND)
            isFillViewport = true
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(content)
        setContentView(scroll)

        content.addView(label("BSX", 30f, ORANGE, true))
        content.addView(label("LOCAL SKIN LIBRARY", 12f, MUTED, true))
        addSpace(content, 12)

        content.addView(label(
            "Importe tes images de skins, consulte-les et organise ta collection sur cet appareil.",
            15f,
            TEXT
        ))
        addSpace(content, 14)

        content.addView(actionButton("OUVRIR BLOOD STRIKE", 0xFF34343D.toInt()) {
            openBloodStrike()
        }, matchWidth())
        addSpace(content, 8)
        content.addView(label(
            "Lancement de l’application installée : BSX n’exécute pas le jeu dans une machine virtuelle.",
            12f,
            MUTED
        ))
        addSpace(content, 14)

        content.addView(actionButton("＋  IMPORTER UNE IMAGE", ORANGE) {
            imagePicker.launch("image/*")
        }, matchWidth())
        addSpace(content, 10)

        val nativeVersion = runCatching { getNativeVersion() }
            .getOrDefault("indisponible")
        content.addView(label("Core natif : " + nativeVersion, 12f, MUTED))
        content.addView(label("Stockage privé BSX • aucune modification de Blood Strike", 12f, MUTED))
        addSpace(content, 12)
        content.addView(
            LocalCosmeticPanel(
                this,
                loadoutPreferences,
                ::nativeSetCosmetic,
                ::nativeGetCosmeticState
            ),
            matchWidth()
        )
        addSpace(content, 22)

        val entries = repository.entries()
        content.addView(label("MA COLLECTION (" + entries.size + ")", 14f, ORANGE, true))
        addSpace(content, 10)

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(listContainer, matchWidth())
        renderEntries()

        addSpace(content, 24)
        content.addView(label("CATALOGUE COSMÉTIQUE", 14f, ORANGE, true))
        content.addView(label(
            "Références saisonnières et collaborations • état indiqué au 9 décembre 2026. Choisir un objet l’enregistre dans ton équipement BSX, uniquement sur cet appareil. Cela ne change pas l’apparence dans Blood Strike.",
            12f,
            MUTED
        ))
        addSpace(content, 10)
        catalogContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(catalogContainer, matchWidth())
        renderCatalog()
    }

    private fun renderCatalog() {
        catalogContainer.removeAllViews()
        val grouped = SkinCatalog.items.groupBy { it.category }
        val selectedByCategory = grouped.keys.mapNotNull { category ->
            loadoutPreferences.getString("equipped_$category", null)?.let { category to it }
        }.toMap()

        grouped.forEach { (category, items) ->
            catalogContainer.addView(label(category.uppercase(), 13f, ORANGE, true))
            items.forEach { item ->
                val selected = LoadoutRules.isSelected(selectedByCategory, item)
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    setBackgroundColor(SURFACE)
                }
                card.addView(label(
                    if (selected) item.name + " • ÉQUIPÉE DANS BSX" else item.name,
                    14f,
                    if (selected) ORANGE else TEXT,
                    true
                ))
                card.addView(label(
                    listOf(item.rarity, item.event, item.period).filter { it.isNotBlank() }.joinToString(" • "),
                    11f,
                    MUTED
                ))
                card.addView(label(item.status, 11f, if (item.status == "À venir") ORANGE else MUTED))
                card.addView(actionButton(
                    if (selected) "Équipée localement" else "Équiper dans BSX",
                    if (selected) 0xFF34343D.toInt() else ORANGE
                ) {
                    loadoutPreferences.edit()
                        .putString("equipped_${item.category}", item.name)
                        .apply()
                    renderCatalog()
                }, matchWidth())
                val params = matchWidth().apply { bottomMargin = dp(6) }
                catalogContainer.addView(card, params)
            }
            addSpace(catalogContainer, 8)
        }
    }

    private fun renderEntries() {
        listContainer.removeAllViews()
        val entries = repository.entries()

        if (entries.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(20), dp(16), dp(20))
                setBackgroundColor(SURFACE)
            }
            empty.addView(label("Aucune image pour le moment", 17f, TEXT, true))
            empty.addView(label(
                "Appuie sur Importer une image pour ajouter ta première référence visuelle.",
                13f,
                MUTED
            ))
            listContainer.addView(empty, matchWidth())
            return
        }

        entries.forEach { entry ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(14), dp(14), dp(14))
                setBackgroundColor(SURFACE)
            }

            val selected = repository.selectedId() == entry.id
            val heading = if (selected) entry.name + "  •  SÉLECTIONNÉE" else entry.name
            card.addView(label(heading, 16f, if (selected) ORANGE else TEXT, true))
            if (entry.favorite) {
                card.addView(label("FAVORI", 11f, ORANGE, true))
            }

            val preview = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(210)
                )
                scaleType = ImageView.ScaleType.FIT_CENTER
                setBackgroundColor(BACKGROUND)
                adjustViewBounds = true
                setImageBitmap(decodePreview(repository.imageFile(entry)))
                contentDescription = "Aperçu de " + entry.name
            }
            card.addView(preview)
            addSpace(card, 10)

            val controls = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            controls.addView(actionButton(
                if (selected) "Choisie" else "Choisir",
                if (selected) ORANGE else 0xFF34343D.toInt()
            ) {
                repository.select(entry.id)
                renderEntries()
            }, weightedButtonParams())

            controls.addView(actionButton(
                if (entry.favorite) "★" else "☆",
                0xFF34343D.toInt()
            ) {
                repository.setFavorite(entry.id, !entry.favorite)
                renderEntries()
            }, weightedButtonParams())

            controls.addView(actionButton("Supprimer", 0xFF34343D.toInt()) {
                confirmDelete(entry)
            }, weightedButtonParams())

            card.addView(controls)
            val cardParams = matchWidth().apply {
                bottomMargin = dp(12)
            }
            listContainer.addView(card, cardParams)
        }
    }

    private fun openBloodStrike() {
        val launcherIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
        val matches = packageManager.queryIntentActivities(launcherIntent, 0)
            .mapNotNull { resolveInfo ->
                val label = resolveInfo.loadLabel(packageManager)?.toString()
                if (GameAppMatcher.isBloodStrike(label)) {
                    label.orEmpty() to resolveInfo.activityInfo
                } else {
                    null
                }
            }
            .distinctBy { it.second.packageName }

        if (matches.isEmpty()) {
            Toast.makeText(
                this,
                "Blood Strike n’a pas été trouvé parmi les applications installées.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val launch = { index: Int ->
            val activity = matches[index].second
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(activity.packageName, activity.name)
            runCatching { startActivity(intent) }
                .onFailure {
                    Toast.makeText(this, "Impossible d’ouvrir Blood Strike.", Toast.LENGTH_LONG).show()
                }
        }

        if (matches.size == 1) {
            launch(0)
        } else {
            AlertDialog.Builder(this)
                .setTitle("Choisir l’installation")
                .setItems(matches.map { it.first }.toTypedArray()) { _, which -> launch(which) }
                .setNegativeButton("Annuler", null)
                .show()
        }
    }

    private fun showImportNameDialog(uri: Uri) {
        val nameInput = EditText(this).apply {
            hint = "Nom de la skin"
            setSingleLine(true)
            setText("Skin " + (repository.entries().size + 1))
            setSelection(text.length)
        }

        AlertDialog.Builder(this)
            .setTitle("Ajouter à BSX")
            .setMessage("L’image sera copiée dans le stockage privé de BSX.")
            .setView(nameInput)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Importer") { _, _ ->
                runCatching {
                    repository.importImage(uri, nameInput.text.toString())
                }.onSuccess {
                    Toast.makeText(this, "Image importée", Toast.LENGTH_SHORT).show()
                    renderEntries()
                }.onFailure { error ->
                    Toast.makeText(
                        this,
                        error.message ?: "Import impossible",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .show()
    }

    private fun confirmDelete(entry: SkinEntry) {
        AlertDialog.Builder(this)
            .setTitle("Supprimer l’image ?")
            .setMessage("Cette action supprimera " + entry.name + " de la collection BSX.")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                repository.delete(entry.id)
                renderEntries()
            }
            .show()
    }

    private fun decodePreview(file: java.io.File): Bitmap? {
        if (!file.isFile) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1200 ||
            bounds.outHeight / sampleSize > 1200
        ) {
            sampleSize *= 2
        }

        return BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        )
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun actionButton(
        title: String,
        color: Int,
        action: () -> Unit
    ): Button = Button(this).apply {
        text = title
        isAllCaps = false
        textSize = 12f
        setTextColor(TEXT)
        backgroundTintList = ColorStateList.valueOf(color)
        setOnClickListener { action() }
    }

    private fun addSpace(parent: LinearLayout, heightDp: Int) {
        parent.addView(TextView(this), LinearLayout.LayoutParams(1, dp(heightDp)))
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun weightedButtonParams() = LinearLayout.LayoutParams(
        0,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        1f
    ).apply {
        marginEnd = dp(4)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}