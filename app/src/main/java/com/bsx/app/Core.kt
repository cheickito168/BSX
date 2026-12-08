package com.bsx.app

import android.content.pm.PackageInfo
import android.os.Build
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

internal object Root {
    fun sh(cmd: String): String = try {
        val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
        p.inputStream.bufferedReader().readText().also { p.waitFor() }
    } catch (e: Exception) {
        "ERR ${e.message}"
    }

    fun ok(): Boolean = sh("id").contains("uid=0")
}

internal object Ver {
    fun code(pi: PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else pi.versionCode.toLong()
}

internal object Cfg {
    const val DIR = "/data/local/tmp/.bsx"
    const val PATH = "$DIR/cfg"

    private var raf: RandomAccessFile? = null
    private var buf: ByteBuffer? = null

    fun skinPath(ver: Long) = "$DIR/skins-$ver.txt"

    fun open(ver: Long) {
        Root.sh("mkdir -p $DIR && chmod 777 $DIR")
        listOf(PATH, skinPath(ver)).forEach {
            val f = File(it)
            if (!f.exists()) f.createNewFile()
        }
        Root.sh("chmod 666 $PATH ${skinPath(ver)}")

        val f = RandomAccessFile(PATH, "rw")
        raf = f
        buf = f.channel
            .map(FileChannel.MapMode.READ_WRITE, 0, 4096)
            .order(ByteOrder.LITTLE_ENDIAN)
        buf!!.putInt(0, 0x42535831)
        putStr(440, skinPath(ver))
    }

    private fun putStr(off: Int, s: String) {
        val b = buf ?: return
        b.position(off)
        b.put(s.toByteArray())
        b.put(0)
    }

    fun arm(id: Int) {
        buf?.putInt(8, id)
        buf?.putInt(48, id)
        buf?.putInt(4, 1)
    }
    fun cut() { buf?.putInt(4, 0) }
    fun net(on: Boolean) { buf?.putInt(12, if (on) 1 else 0) }
    fun autoArm(on: Boolean) { buf?.putInt(52, if (on) 1 else 0) }
    fun dump() { buf?.putInt(36, 2) }
    fun explore(step: Int) { buf?.putInt(40, step); buf?.putInt(36, 3) }
    fun stopExplore() { buf?.putInt(36, 0) }

    fun status(): String {
        val b = buf ?: return "-"
        val log = ByteArray(256)
        b.position(56)
        b.get(log)
        return "st=${b.getInt(20)} set=${b.getInt(24)} net=${b.getInt(28)} " +
            log.toString(Charsets.UTF_8).trimEnd('\u0000')
    }
    fun skinNow(): Int = buf?.getInt(8) ?: 0

    fun skins(ver: Long): List<Int> = try {
        File(skinPath(ver)).readLines()
            .mapNotNull { it.trim().toIntOrNull() }
            .distinct()
            .sorted()
    } catch (e: Exception) {
        emptyList()
    }
}package com.bsx.app

import android.content.Context

/**
 * Stockage local des préférences d'affichage de BSX.
 * Aucun accès aux données ou processus d'autres applications.
 */
internal class Core(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("bsx_preferences", Context.MODE_PRIVATE)

    var diagnosticsEnabled: Boolean
        get() = preferences.getBoolean(KEY_DIAGNOSTICS, true)
        set(value) {
            preferences.edit().putBoolean(KEY_DIAGNOSTICS, value).apply()
        }

    companion object {
        private const val KEY_DIAGNOSTICS = "diagnostics_enabled"
    }
}
