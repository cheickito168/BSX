package com.bsx.app

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings

class Watcher : Service() {

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val pkg = i?.getStringExtra("pkg") ?: return START_NOT_STICKY
        val ver = i.getLongExtra("ver", 0L)

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel("w", "w", NotificationManager.IMPORTANCE_MIN)
            )
        }
        val n = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, "w") else Notification.Builder(this)
        n.setContentTitle("BSX").setSmallIcon(android.R.drawable.stat_sys_download)
        if (Build.VERSION.SDK_INT >= 34)
            startForeground(2, n.build(), ServiceInfoSpecialUse)
        else startForeground(2, n.build())

        val pm = getSystemService(POWER_SERVICE) as PowerManager
        val lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bsx:w")
        lock.acquire(10 * 60 * 1000L)

        Thread {
            try {
                Root.sh("mkdir -p ${Cfg.DIR}")
                val nd = applicationInfo.nativeLibraryDir
                Root.sh("cp -f $nd/libbsxinject.so ${Cfg.DIR}/bsxinject")
                Root.sh("cp -f $nd/libbskinj.so ${Cfg.DIR}/libbskinj.so")
                Root.sh("chmod 755 ${Cfg.DIR}/bsxinject")

                var pid = ""
                for (n2 in 0 until 150) {
                    pid = Root.sh("pidof $pkg").trim().split(" ").firstOrNull() ?: ""
                    if (pid.isNotBlank()) break
                    Thread.sleep(200)
                }
                if (pid.isBlank()) return@Thread

                Root.sh("${Cfg.DIR}/bsxinject $pid ${Cfg.DIR}/libbskinj.so")

                Cfg.open(ver)
                if (Cfg.skins(ver).isEmpty()) Cfg.dump()
                Cfg.net(true)
                Cfg.autoArm(true)
                if (Cfg.skinNow() == 0) Cfg.skins(ver).firstOrNull()?.let { Cfg.arm(it) }

                Thread.sleep(1400)
                if (Settings.canDrawOverlays(this)) {
                    val ov = Intent(this, OverlayService::class.java).putExtra("ver", ver)
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(ov) else startService(ov)
                }
            } catch (e: Exception) {
                Root.sh("log -t bsx \"watcher: ${e.message}\"")
            } finally {
                runCatching { lock.release() }
                stopSelf()
            }
        }.start()

        return START_NOT_STICKY
    }

    companion object {
        private const val ServiceInfoSpecialUse = 0x40000000
    }
}
