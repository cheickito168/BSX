package com.bsx.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private lateinit var field: EditText
    private lateinit var list: LinearLayout
    private lateinit var out: TextView
    private var ver = 0L

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel("bsx", "bsx", NotificationManager.IMPORTANCE_MIN)
            )
        }
        val n = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, "bsx") else Notification.Builder(this)
        n.setContentTitle("BSX").setSmallIcon(android.R.drawable.ic_menu_manage)
        if (Build.VERSION.SDK_INT >= 34)
            startForeground(1, n.build(), 0x40000000)
        else startForeground(1, n.build())

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F00B0B10"))
                cornerRadius = dp(14).toFloat()
            }
        }

        field = EditText(this).apply {
            hint = "id"
            inputType = InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.WHITE)
            textSize = 13f
        }
        out = TextView(this).apply {
            setTextColor(Color.parseColor("#FF7E26"))
            textSize = 10f
        }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        root.addView(field)
        root.addView(row(
            btn("POSER") { field.text.toString().toIntOrNull()?.let { Cfg.arm(it); out.text = "posé $it" } },
            btn("RETIRER") { Cfg.cut(); out.text = "retiré" }
        ))
        root.addView(row(
            btn("RÉSEAU +") { Cfg.net(true) },
            btn("RÉSEAU -") { Cfg.net(false) },
            btn("SCAN +") { Cfg.explore(1) },
            btn("STOP") { Cfg.stopExplore() }
        ))
        root.addView(row(
            btn("EXTRAIRE") { Cfg.dump(); out.text = "extraction" },
            btn("LISTE") { reload() },
            btn("ÉTAT") { out.text = Cfg.status() },
            btn("QUIT") { stopSelf() }
        ))
        root.addView(ScrollView(this).apply {
            maxHeight = dp(560)
            addView(list)
        })
        root.addView(out)

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(140)
        }

        wm.addView(root, lp)
        reload()
    }

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        i?.getLongExtra("ver", 0L)?.let { if (it > 0) { ver = it; reload() } }
        return START_NOT_STICKY
    }

    private fun reload() {
        list.removeAllViews()
        val ids = Cfg.skins(ver)
        out.text = "${ids.size} ids"
        ids.take(400).forEach { id ->
            list.addView(btn("$id") { field.setText("$id"); Cfg.arm(id) })
        }
    }

    private fun btn(t: String, f: () -> Unit) = Button(this).apply {
        text = t
        textSize = 10f
        setTextColor(Color.parseColor("#7CFC9A"))
        setBackgroundColor(Color.TRANSPARENT)
        setOnClickListener { f() }
    }

    private fun row(vararg v: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        v.forEach { addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        super.onDestroy()
        runCatching { wm.removeView(root) }
    }
}
