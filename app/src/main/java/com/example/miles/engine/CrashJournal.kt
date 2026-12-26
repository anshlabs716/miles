package com.example.miles.engine

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Writes any uncaught crash to files/crash.txt (plus the last 5 in crash-1..5.txt)
 * so a crash on a device without adb can still be reported and fixed.
 * Install via CrashJournal.install(this) in Application/Activity onCreate.
 */
object CrashJournal {
    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val dir = File(appContext.getExternalFilesDir(null), "crash")
                    .apply { mkdirs() }
                // rotate: crash-4.txt .. crash-1.txt
                for (i in 4 downTo 1) {
                    val from = File(dir, if (i == 1) "crash.txt" else "crash-$i.txt")
                    val to = File(dir, "crash-${i + 1}.txt")
                    if (from.exists()) from.renameTo(to)
                }
                File(dir, "crash.txt").writeText(
                    buildString {
                        appendLine("MILES crash — " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date()))
                        appendLine("thread: " + thread.name)
                        appendLine()
                        appendLine(throwable.stackTraceToString())
                        appendLine("cause chain:")
                        var c = throwable.cause
                        while (c != null) { appendLine(c.toString()); c = c.cause }
                    }
                )
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun latest(context: Context): String? =
        runCatching { File(context.getExternalFilesDir(null), "crash/crash.txt").takeIf { it.exists() }?.readText() }.getOrNull()
}
