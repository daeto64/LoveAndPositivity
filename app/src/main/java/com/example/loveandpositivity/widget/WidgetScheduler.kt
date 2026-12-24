package com.example.loveandpositivity.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.loveandpositivity.app
import java.util.concurrent.TimeUnit

/**
 * Rotation des messages via WorkManager (économe en batterie).
 * Limite Android : un travail périodique ne peut pas être plus fréquent que 15 minutes,
 * et le système peut le différer en mode économie d'énergie.
 */
object WidgetScheduler {
    private const val NAME = "lp_widget_rotation"

    /** replace = true : annule l'ancienne programmation et repart pour un intervalle complet. */
    fun apply(ctx: Context, replace: Boolean = false) {
        val wm = WorkManager.getInstance(ctx)
        val minutes = ctx.app.prefs.widgetIntervalMin
        val hasWidget = AppWidgetManager.getInstance(ctx)
            .getAppWidgetIds(ComponentName(ctx, MessageWidgetProvider::class.java)).isNotEmpty()
        if (minutes <= 0 || !hasWidget) {
            wm.cancelUniqueWork(NAME)
            return
        }
        val req = PeriodicWorkRequestBuilder<WidgetWorker>(minutes.toLong(), TimeUnit.MINUTES)
            .setInitialDelay(minutes.toLong(), TimeUnit.MINUTES)
            .build()
        val policy = if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE
        else ExistingPeriodicWorkPolicy.UPDATE
        wm.enqueueUniquePeriodicWork(NAME, policy, req)
    }

    fun cancel(ctx: Context) {
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

class WidgetWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        WidgetUpdater.refresh(applicationContext, advance = true)
        return Result.success()
    }
}
