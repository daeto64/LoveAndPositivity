package com.example.loveandpositivity.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MessageWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        run(context) {
            WidgetUpdater.refresh(context, advance = false)
            WidgetScheduler.apply(context)
        }
    }

    override fun onEnabled(context: Context) {
        run(context) { WidgetScheduler.apply(context) }
    }

    override fun onDisabled(context: Context) {
        WidgetScheduler.cancel(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == WidgetUpdater.ACTION_NEXT) {
            run(context) { WidgetUpdater.refresh(context, advance = true) }
        } else {
            super.onReceive(context, intent)
        }
    }

    private fun run(context: Context, block: suspend () -> Unit) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                block()
            } finally {
                pending.finish()
            }
        }
    }
}
