package com.checkin.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.checkin.app.model.GroupType

object AppLauncher {

    private const val ALIPAY_PACKAGE = "com.eg.android.AlipayGphone"
    private const val TAOBAO_PACKAGE = "com.taobao.taobao"

    fun launch(ctx: Context, group: GroupType, customUrl: String) {
        try {
            when (group) {
                GroupType.ALIPAY -> launchPackage(ctx, ALIPAY_PACKAGE)
                GroupType.TAOBAO -> launchPackage(ctx, TAOBAO_PACKAGE)
                GroupType.CUSTOM -> {
                    if (customUrl.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(customUrl))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        ctx.startActivity(intent)
                    }
                }
                GroupType.OTHER -> Unit
            }
        } catch (e: Exception) {
            Log.d("AppLauncher", "Launch skipped: ${e.message}")
        }
    }

    private fun launchPackage(ctx: Context, packageName: String) {
        val intent = ctx.packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
    }
}
