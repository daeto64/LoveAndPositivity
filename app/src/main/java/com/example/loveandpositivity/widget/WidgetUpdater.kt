package com.example.loveandpositivity.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.loveandpositivity.MainActivity
import com.example.loveandpositivity.R
import com.example.loveandpositivity.app
import com.example.loveandpositivity.data.MsgCategory
import com.example.loveandpositivity.data.WidgetLogic

object WidgetUpdater {
    const val ACTION_NEXT = "com.example.loveandpositivity.WIDGET_NEXT"

    suspend fun refresh(ctx: Context, advance: Boolean) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val ids = mgr.getAppWidgetIds(ComponentName(ctx, MessageWidgetProvider::class.java))
        if (ids.isEmpty()) return

        val app = ctx.app
        val eligible = WidgetLogic.eligible(app.db.messages().all(), app.prefs.widgetExcluded)
        var idx = app.prefs.widgetIndex
        if (advance) idx += 1
        val msg = WidgetLogic.pick(eligible, idx)
        app.prefs.widgetIndex = if (eligible.isEmpty()) 0 else Math.floorMod(idx, eligible.size)

        val views = RemoteViews(ctx.packageName, R.layout.widget_message)
        val cat = msg?.let { MsgCategory.from(it.category) }
        views.setTextViewText(R.id.widget_category, cat?.let { "${it.emoji} ${it.label}" } ?: "")
        views.setTextViewText(R.id.widget_text, msg?.text ?: "Ajoutez ou réactivez des messages dans l'application ❤️")

        val next = PendingIntent.getBroadcast(
            ctx, 0,
            Intent(ctx, MessageWidgetProvider::class.java).setAction(ACTION_NEXT),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        views.setOnClickPendingIntent(R.id.widget_root, next)
        mgr.updateAppWidget(ids, views)
    }

    fun openAppIntent(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 1, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )
}
