package com.xiaobu.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.widgets.ReminderReceiver

/**
 * 待办提醒调度：AlarmManager 本地通知。
 * API 31+ 时先判断 canScheduleExactAlarms()，不可用则退回普通 set；
 * API 23+ 用 setExactAndAllowWhileIdle，低版本用 setExact。
 * 不申请、不假设任何权限，提醒时间已过则不调度。
 */
object ReminderUtil {
    private const val ACTION_PREFIX = "com.xiaobu.app.REMIND_"

    fun schedule(context: Context, node: Node) {
        val at = node.remindAt ?: return
        if (at <= System.currentTimeMillis()) return
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, node)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            am.setExact(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    fun cancel(context: Context, nodeId: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, nodeId, "")
        am.cancel(pi)
        pi.cancel()
    }

    private fun pendingIntent(context: Context, node: Node): PendingIntent =
        pendingIntent(context, node.id, node.text, node.docId)

    private fun pendingIntent(
        context: Context, nodeId: String, text: String, docId: String = ""
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_PREFIX + nodeId
            putExtra("text", text)
            putExtra("nodeId", nodeId)
            putExtra("docId", docId)
        }
        return PendingIntent.getBroadcast(
            context,
            nodeId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
