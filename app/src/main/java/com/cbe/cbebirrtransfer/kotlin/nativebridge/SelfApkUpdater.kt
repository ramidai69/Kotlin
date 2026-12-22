package com.cbe.cbebirrtransfer.kotlin.nativebridge

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.cbe.cbebirrtransfer.kotlin.data.ApkUpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

object SelfApkUpdater {
    const val ACTION_INSTALL = "com.cbe.cbebirrtransfer.kt.SELF_INSTALL_RESULT"
    private val busy = AtomicBoolean(false)
    private val pool = Executors.newSingleThreadExecutor()

    private val _state = MutableStateFlow(ApkUpdateState())
    val state: StateFlow<ApkUpdateState> = _state.asStateFlow()

    fun emit(status: String, progress: Int, downloaded: Long = 0L, total: Long = 0L, message: String = "") {
        _state.value = ApkUpdateState(
            status = status,
            progress = progress.coerceIn(0, 100),
            downloadedBytes = downloaded.coerceAtLeast(0L),
            totalBytes = total.coerceAtLeast(0L),
            message = message,
        )
    }

    fun canRequestPackageInstalls(ctx: Context): Boolean =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) true
        else try {
            ctx.packageManager.canRequestPackageInstalls()
        } catch (_: Throwable) {
            false
        }

    fun openInstallPermissionSettings(ctx: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${ctx.packageName}"),
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            ctx.startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    fun startUpdate(ctx: Context, apkUrl: String): Boolean {
        val cleanUrl = apkUrl.trim()
        if (cleanUrl.isEmpty()) return false
        if (!canRequestPackageInstalls(ctx)) {
            emit("needs_permission", 0, message = "Allow 'Install unknown apps' first")
            openInstallPermissionSettings(ctx)
            return false
        }
        if (!busy.compareAndSet(false, true)) return true

        val appCtx = ctx.applicationContext
        emit("downloading", 0, message = "Connecting...")

        pool.execute {
            var session: PackageInstaller.Session? = null
            var committed = false
            var conn: HttpURLConnection? = null
            try {
                conn = openFollowingRedirects(cleanUrl, 5)
                val code = conn.responseCode
                if (code !in 200..299) throw IllegalStateException("HTTP $code")
                val total = conn.contentLengthLong

                val installer = appCtx.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
                if (total > 0L) params.setSize(total)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }

                session = installer.openSession(installer.createSession(params))
                var downloaded = 0L
                var lastPct = -1

                conn.inputStream.use { input ->
                    session.openWrite("package.apk", 0L, if (total > 0L) total else -1L).use { output ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            val n = input.read(buf)
                            if (n == -1) break
                            output.write(buf, 0, n)
                            downloaded += n
                            val pct = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceAtMost(99) else 0
                            if (pct != lastPct) {
                                lastPct = pct
                                emit("downloading", pct, downloaded, total, "Downloading update...")
                            }
                        }
                        session.fsync(output)
                    }
                }

                emit("installing", 100, downloaded, total, "Preparing installer...")
                val cbIntent = Intent(appCtx, SelfApkInstallReceiver::class.java).apply { action = ACTION_INSTALL }
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }
                val pi = PendingIntent.getBroadcast(appCtx, 9201, cbIntent, flags)
                session.commit(pi.intentSender)
                committed = true
            } catch (t: Throwable) {
                if (!committed) try { session?.abandon() } catch (_: Throwable) {}
                emit("error", 0, message = t.message?.trim().orEmpty().ifBlank { "Update failed" })
            } finally {
                try { conn?.disconnect() } catch (_: Throwable) {}
                busy.set(false)
            }
        }
        return true
    }

    private fun openFollowingRedirects(rawUrl: String, maxRedirects: Int): HttpURLConnection {
        var current = rawUrl
        repeat(maxRedirects + 1) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                requestMethod = "GET"
                setRequestProperty("Cache-Control", "no-store")
            }
            val code = conn.responseCode
            if (code in setOf(301, 302, 303, 307, 308)) {
                val loc = conn.getHeaderField("Location").orEmpty().trim()
                conn.disconnect()
                if (loc.isEmpty()) throw IllegalStateException("Empty redirect location")
                current = URL(URL(current), loc).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects")
    }
}
