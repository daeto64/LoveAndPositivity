package com.example.loveandpositivity.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.loveandpositivity.app
import com.example.loveandpositivity.data.SendStatus
import com.example.loveandpositivity.messaging.Intents
import com.example.loveandpositivity.notifications.Notifier

object MessageScheduler {
    private const val ACTION_SEND = "com.example.loveandpositivity.SEND"

    private fun pi(ctx: Context, id: Long): PendingIntent = PendingIntent.getBroadcast(
        ctx, id.toInt(),
        Intent(ctx, SendReceiver::class.java).setAction(ACTION_SEND).putExtra("id", id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun canExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    /** Programme l'alarme. Retourne true si l'heure exacte est garantie, false si repli en alarme approximative. */
    fun schedule(ctx: Context, id: Long, at: Long): Boolean {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val p = pi(ctx, id)
        return try {
            if (canExact(ctx)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
                true
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
                false
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
            false
        }
    }

    fun cancel(ctx: Context, id: Long) {
        ctx.getSystemService(AlarmManager::class.java).cancel(pi(ctx, id))
    }

    /** Après redémarrage : reprogramme le futur ; ce qui est dépassé passe en « action requise » (jamais d'envoi tardif automatique). */
    suspend fun rescheduleAll(ctx: Context) {
        val dao = ctx.app.db.scheduled()
        val now = System.currentTimeMillis()
        for (e in dao.active()) {
            if (e.triggerAt > now) {
                schedule(ctx, e.id, e.triggerAt)
            } else {
                val late = e.copy(
                    status = SendStatus.NEEDS_USER.name,
                    detail = "L'heure prévue est passée pendant que le téléphone était éteint : rien n'a été envoyé automatiquement.",
                    updatedAt = now
                )
                dao.upsert(late)
                Notifier.notify(ctx, e.id, "Message manqué pour ${e.contactName}", late.detail, Intents.pending(ctx, late))
            }
        }
    }
}
