package com.checkin.app.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import com.checkin.app.model.CheckinTask
import com.checkin.app.model.LaunchStrategy

object AppLauncher {

    fun launch(ctx: Context, task: CheckinTask) {
        when (task.strategy) {
            LaunchStrategy.DEEPLINK_FIRST -> deeplinkFirst(ctx, task)
            LaunchStrategy.PACKAGE_FIRST -> packageFirst(ctx, task)
            LaunchStrategy.CLIPBOARD_FIRST -> clipboardFirst(ctx, task)
        }
    }

    /** deeplink 优先：链接 → H5 兜底 → 包名 */
    private fun deeplinkFirst(ctx: Context, task: CheckinTask) {
        if (openUrl(ctx, task.link)) return
        if (openUrl(ctx, task.backupUrl)) return
        if (openPackage(ctx, task.packageName)) return
        toast(ctx, "没有可打开的应用或链接")
    }

    /** 打开 App 优先：包名 → 链接 → H5 */
    private fun packageFirst(ctx: Context, task: CheckinTask) {
        if (openPackage(ctx, task.packageName)) return
        if (openUrl(ctx, task.link)) return
        if (openUrl(ctx, task.backupUrl)) return
        toast(ctx, "没有可打开的应用或链接")
    }

    /** 口令 + 打开 App：先复制备注/链接到剪贴板，再打开 App */
    private fun clipboardFirst(ctx: Context, task: CheckinTask) {
        val text = task.note.ifBlank { task.link }
        if (text.isNotBlank()) {
            val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText("签到口令", text))
            toast(ctx, "口令已复制")
        }
        if (openPackage(ctx, task.packageName)) return
        if (openUrl(ctx, task.link)) return
        if (openUrl(ctx, task.backupUrl)) return
    }

    private fun openUrl(ctx: Context, raw: String?): Boolean {
        if (raw.isNullOrBlank()) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(raw.trim()))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.d("AppLauncher", "openUrl failed: ${e.message}")
            false
        }
    }

    private fun openPackage(ctx: Context, pkg: String?): Boolean {
        if (pkg.isNullOrBlank()) return false
        return try {
            val intent = ctx.packageManager.getLaunchIntentForPackage(pkg.trim())
            if (intent == null) return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.d("AppLauncher", "openPackage failed: ${e.message}")
            false
        }
    }

    private fun toast(ctx: Context, msg: String) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
    }
}
