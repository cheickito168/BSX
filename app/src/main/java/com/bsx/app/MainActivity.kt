package com.bsx.app

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.app.Activity

class MainActivity : Activity() {
    companion object {
        init { System.loadLibrary("bsx_core") }
    }

    external fun getVersion(): String

    private lateinit var engine: SkinEngine
    private lateinit var preview: SkinPreviewView
    private lateinit var status: TextView
    private lateinit var list: LinearLayout
    private var category = SkinCategory.WEAPON
    private val orange = Color.rgb(255, 112, 40)
    private val panel = Color.rgb(22, 29, 42)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        engine = SkinEngine(this)
        buildScreen()
        showCategory(category)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            setBackgroundColor(Color.rgb(10, 14, 22))
        }
        root.addView(TextView(this).apply {
            text = "BSX  /  SKIN LAB"
            setTextColor(Color.WHITE)
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "LOCAL 3D PREVIEW  •  ${getVersion()}"
            setTextColor(Color.LTGRAY)
            textSize = 11f
            setPadding(0, dp(4), 0, dp(12))
        })

        root.addView(makeButton("OUVRIR BSX AI") {
            startActivity(android.content.Intent(this, AssistantActivity::class.java))
        }, LinearLayout.LayoutParams(-1, dp(44)).apply {
            bottomMargin = dp(10)
        })

        preview = SkinPreviewView(this)
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(245)).apply {
            bottomMargin = dp(12)
        })

        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tabs.addView(makeButton("WEAPONS") { showCategory(SkinCategory.WEAPON) },
            LinearLayout.LayoutParams(0, dp(46), 1f).apply { rightMargin = dp(6) })
        tabs.addView(makeButton("CHARACTERS") { showCategory(SkinCategory.CHARACTER) },
            LinearLayout.LayoutParams(0, dp(46), 1f).apply { leftMargin = dp(6) })
        root.addView(tabs)

        status = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(0, dp(12), 0, dp(8))
        }
        root.addView(status)

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(makeButton("RETIRER L'ÉQUIPEMENT") {
            engine.clear(category)
            showCategory(category)
        }, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(8) })

        setContentView(root)
    }

    private fun showCategory(value: SkinCategory) {
        category = value
        val equipped = engine.equipped(category)
        preview.show(equipped ?: SkinCatalog.byCategory(category).firstOrNull())
        status.text = when (category) {
            SkinCategory.WEAPON -> "ARMES  •  ${equipped?.name ?: "Aucune équipée"}"
            SkinCategory.CHARACTER -> "PERSONNAGES  •  ${equipped?.name ?: "Aucun équipé"}"
        }
        list.removeAllViews()
        SkinCatalog.byCategory(category).forEach { skin ->
            val selected = skin.id == equipped?.id
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = rounded(if (selected) Color.rgb(66, 42, 32) else panel, 14)
            }
            val swatch = View(this).apply {
                background = rounded(Color.parseColor(skin.accentColor), 50)
            }
            row.addView(swatch, LinearLayout.LayoutParams(dp(34), dp(34)))
            val labels = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(8), 0)
            }
            labels.addView(TextView(this).apply {
                text = skin.name
                setTextColor(Color.WHITE)
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
            })
            labels.addView(TextView(this).apply {
                text = "${skin.finish}  •  ${skin.category.name}"
                setTextColor(Color.LTGRAY)
                textSize = 11f
            })
            row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(TextView(this).apply {
                text = if (selected) "ÉQUIPÉ" else "ÉQUIPER"
                setTextColor(if (selected) orange else Color.WHITE)
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
            })
            row.setOnClickListener {
                engine.equip(skin)
                preview.show(skin)
                showCategory(category)
            }
            list.addView(row, LinearLayout.LayoutParams(-1, dp(64)).apply {
                bottomMargin = dp(8)
            })
        }
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 12f
        setTextColor(Color.WHITE)
        background = rounded(orange, 12)
        setOnClickListener { action() }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
