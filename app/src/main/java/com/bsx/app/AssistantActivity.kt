package com.bsx.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class AssistantActivity : Activity() {
    private val orange = Color.rgb(255, 112, 40)
    private val backgroundColor = Color.rgb(10, 14, 22)
    private val panelColor = Color.rgb(22, 29, 42)
    private lateinit var output: TextView
    private lateinit var prompt: EditText
    private lateinit var modeLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(16))
            setBackgroundColor(backgroundColor)
        }

        root.addView(TextView(this).apply {
            text = "BSX  /  AI STUDIO"
            setTextColor(Color.WHITE)
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "ASSISTANT LOCAL  •  VERSION MVP"
            setTextColor(Color.LTGRAY)
            textSize = 11f
            setPadding(0, dp(4), 0, dp(14))
        })

        root.addView(TextView(this).apply {
            text = "MODULES"
            setTextColor(orange)
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
        })

        val modules = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listOf(AssistantMode.CODE, AssistantMode.GAME_ANALYSIS, AssistantMode.ASSET_STUDIO).forEach { mode ->
            modules.addView(TextView(this).apply {
                text = "${mode.title}  —  ${mode.description}"
                setTextColor(Color.WHITE)
                textSize = 13f
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = rounded(panelColor, 12)
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
        }
        root.addView(modules)

        modeLabel = TextView(this).apply {
            text = "ASSISTANT PRÊT"
            setTextColor(orange)
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(14), 0, dp(7))
        }
        root.addView(modeLabel)

        val conversation = ScrollView(this).apply {
            background = rounded(panelColor, 14)
            isFillViewport = true
        }
        output = TextView(this).apply {
            text = "BSX AI\nLe moteur actuel fonctionne hors ligne. Décris une tâche de développement, d'analyse ou de création 3D."
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        conversation.addView(output)
        root.addView(conversation, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(4)
            bottomMargin = dp(12)
        })

        prompt = EditText(this).apply {
            hint = "Ex. : aide-moi à déboguer mon code Kotlin"
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            gravity = Gravity.TOP
            minLines = 2
            maxLines = 4
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(panelColor, 12)
        }
        root.addView(prompt, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(8)
        })

        root.addView(Button(this).apply {
            text = "ANALYSER LA DEMANDE"
            textSize = 12f
            setTextColor(Color.WHITE)
            background = rounded(orange, 12)
            setOnClickListener { submitPrompt() }
        }, LinearLayout.LayoutParams(-1, dp(48)))

        root.addView(TextView(this).apply {
            text = "Moteur de routage local • aucune donnée envoyée"
            setTextColor(Color.GRAY)
            textSize = 10f
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, 0)
        })
        setContentView(root)
    }

    private fun submitPrompt() {
        val request = prompt.text?.toString().orEmpty()
        val result = BsxAssistantCore.respond(request)
        modeLabel.text = if (result.blocked) "DEMANDE NON PRISE EN CHARGE" else result.mode.title.uppercase()
        output.text = "TOI\n$request\n\nBSX AI\n${result.message}"
        prompt.text?.clear()
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
