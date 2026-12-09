package com.bsx.app

import android.content.Context
import android.content.pm.PackageManager
import java.io.File

internal data class Clone(
    val pkg: String,
    val label: String,
    val verCode: Long,
    val verName: String,
    val dir: File,
    val ready: Boolean
)

internal object Cloner {

    private fun base(ctx: Context) = File(ctx.filesDir, "clones")

    fun all(ctx: Context): List<Clone> {
        val pm = ctx.packageManager
        return pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .mapNotNull { ai ->
                runCatching {
                    val pi = pm.getPackageInfo(ai.packageName, 0)
                    val d = File(base(ctx), ai.packageName)
                    Clone(
                        ai.packageName,
                        pm.getApplicationLabel(ai).toString(),
                        Ver.code(pi),
                        pi.versionName ?: "0",
                        d,
                        File(d, "base.apk").exists()
                    )
                }.getOrNull()
            }
            .sortedWith(compareByDescending<Clone> { it.ready }.thenBy { it.label })
    }

    fun build(ctx: Context, c: Clone, log: (String) -> Unit): Boolean {
        val d = c.dir
        d.mkdirs()

        val apk = Root.sh("pm path ${c.pkg}").lineSequence()
            .firstOrNull { it.startsWith("package:") }
            ?.removePrefix("package:") ?: ""

        if (apk.isBlank()) {
            log("apk introuvable")
            return false
        }

        Root.sh("cp -f \"$apk\" \"${File(d, "base.apk").absolutePath}\"")
        val obb = "/sdcard/Android/obb/${c.pkg}"
        if (File(obb).exists()) {
            d.resolve("obb").mkdirs()
            Root.sh("cp -rf \"$obb/.\" \"${d.resolve("obb").absolutePath}/\" 2>/dev/null")
        }
        d.resolve("meta.txt").writeText("${c.pkg}\n${c.verCode}\n${c.verName}\n")

        val sum = Root.sh("sha256sum \"${File(d, "base.apk").absolutePath}\" 2>/dev/null").trim()
            .ifBlank { Root.sh("md5sum \"${File(d, "base.apk").absolutePath}\" 2>/dev/null").trim() }
            .ifBlank { Root.sh("stat -c %s \"${File(d, "base.apk").absolutePath}\"").trim() }

        d.resolve("sha256").writeText(sum)
        Root.sh("chmod -R 777 \"${d.absolutePath}\"")
        log(if (sum.isNotBlank()) "clone prêt" else "clone partiel")
        return sum.isNotBlank()
    }

    fun stale(ctx: Context, c: Clone): Boolean {
        val pi = runCatching { ctx.packageManager.getPackageInfo(c.pkg, 0) }.getOrNull() ?: return false
        val saved = c.dir.resolve("meta.txt")
        if (!saved.exists()) return false
        return saved.readLines().getOrNull(1) != Ver.code(pi).toString()
    }
}
