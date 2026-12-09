package com.bsx.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var list: LinearLayout
    private lateinit var out: TextView

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        window.statusBarColor = Color.rgb(16, 16, 18)
        window.navigationBarColor = Color.rgb(16, 16, 18)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(Color.rgb(16, 16, 18))
        }
        setContentView(ScrollView(this).apply { addView(page) })

        page.addView(label("BSX", 34f, Color.WHITE, true))
        page.addView(label("CLONEUR", 12f, Color.rgb(255, 126, 38), true).also {
            it.setPadding(0, dp(4), 0, dp(20))
        })

        out = label("", 12f, Color.rgb(124, 252, 154), false)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        page.addView(row(
            action("ROOT") {
                Root.sh("mkdir -p ${Cfg.DIR}")
                out.text = if (Root.ok()) "root OK" else "root refusé"
            },
            action("OVERLAY") {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        ))
        page.addView(list)
        page.addView(out)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        list.removeAllViews()
        Cloner.all(this).take(40).forEach { c ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(dp(16), dp(14), dp(16), dp(14))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(28, 28, 34))
                    cornerRadius = dp(14).toFloat()
                }
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
            }

            card.addView(label("${c.label}\n${c.verName}", 14f, Color.WHITE, false).also {
                it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            })

            if (!c.ready) {
                card.addView(action("CLONER") {
                    out.text = "copie..."
                    Thread {
                        Cloner.build(this, c) { m -> runOnUiThread { out.text = m } }
                        runOnUiThread { refresh() }
                    }.start()
                })
            } else {
                card.addView(action(if (Cloner.stale(this, c)) "MAJ" else "ENTRER") {
                    if (Cloner.stale(this, c)) {
                        Thread { Cloner.build(this, c) { }; runOnUiThread { refresh() } }.start()
                    } else enter(c)
                })
                card.addView(action("·") { c.dir.deleteRecursively(); refresh() })
            }
            list.addView(card)
        }
    }

    private fun enter(c: Clone) {
        Cfg.open(c.verCode)
        val i = Intent(this, Watcher::class.java)
            .putExtra("pkg", c.pkg)
            .putExtra("ver", c.verCode)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)

        packageManager.getLaunchIntentForPackage(c.pkg)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(it)
        }
    }

    private fun action(t: String, f: () -> Unit) = Button(this).apply {
        text = t
        textSize = 11f
        setTextColor(Color.rgb(124, 252, 154))
        setBackgroundColor(Color.TRANSPARENT)
        setOnClickListener { f() }
    }

    private fun row(vararg v: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        v.forEach { addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
    }

    private fun label(t: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(color)
        gravity = Gravity.START
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
