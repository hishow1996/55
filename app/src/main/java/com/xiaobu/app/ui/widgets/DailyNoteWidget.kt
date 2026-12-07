package com.xiaobu.app.ui.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.xiaobu.app.App
import com.xiaobu.app.MainActivity
import com.xiaobu.app.R
import com.xiaobu.app.data.Repo
import com.xiaobu.app.util.getOrCreateTodayNote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** 今日速记小部件：点按直接打开今日速记文档。 */
class DailyNoteWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 在 IO 线程拿到今日速记文档 id，再生成带 extra 的 PendingIntent。
                val repo = runCatching { App.repo }.getOrNull()
                    ?: Repo(context.applicationContext)
                val docId = runCatching { getOrCreateTodayNote(repo).id }.getOrNull()
                for (id in appWidgetIds) {
                    val intent = Intent(context, MainActivity::class.java).apply {
                        if (docId != null) putExtra("xiaobu_open_doc", docId)
                    }
                    val pi = PendingIntent.getActivity(
                        context, docId?.hashCode() ?: 0, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val views = RemoteViews(context.packageName, R.layout.widget_daily_note)
                    views.setOnClickPendingIntent(R.id.widget_root, pi)
                    appWidgetManager.updateAppWidget(id, views)
                }
            } catch (e: Exception) {
                // 取今日速记失败时回落为只打开应用，不让小部件无响应。
                for (id in appWidgetIds) {
                    val intent = Intent(context, MainActivity::class.java)
                    val pi = PendingIntent.getActivity(
                        context, 0, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val views = RemoteViews(context.packageName, R.layout.widget_daily_note)
                    views.setOnClickPendingIntent(R.id.widget_root, pi)
                    appWidgetManager.updateAppWidget(id, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
