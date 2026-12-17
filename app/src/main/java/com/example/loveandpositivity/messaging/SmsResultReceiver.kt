package com.example.loveandpositivity.messaging

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.loveandpositivity.app
import com.example.loveandpositivity.data.SendStatus
import com.example.loveandpositivity.notifications.Notifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Reçoit le résultat réel renvoyé par Android pour chaque segment SMS. */
class SmsResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1L)
        val total = intent.getIntExtra("total", 1)
        val ok = resultCode == Activity.RESULT_OK
        val code = resultCode
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SendTracker.onPartResult(context.applicationContext, id, total, ok, code)
            } finally {
                pending.finish()
            }
        }
    }
}

object SendTracker {
    private val lock = Mutex()

    suspend fun onPartResult(ctx: Context, id: Long, total: Int, ok: Boolean, code: Int) = lock.withLock {
        val dao = ctx.app.db.scheduled()
        val e = dao.get(id) ?: return@withLock
        if (e.statusEnum() != SendStatus.SENDING) return@withLock
        val now = System.currentTimeMillis()
        if (!ok) {
            val failed = e.copy(status = SendStatus.FAILED.name, detail = "Échec d'envoi SMS (code Android $code).", updatedAt = now)
            dao.upsert(failed)
            Notifier.notify(ctx, id, "Échec d'envoi à ${e.contactName}", failed.detail, Intents.pending(ctx, failed))
            return@withLock
        }
        val done = (e.detail.removePrefix("parts:").substringBefore('/').toIntOrNull() ?: 0) + 1
        if (done >= total) {
            dao.upsert(
                e.copy(
                    status = SendStatus.SENT.name,
                    detail = "Android a confirmé la transmission du SMS au réseau (cela ne prouve pas la réception par le destinataire).",
                    updatedAt = now
                )
            )
            Notifier.notify(ctx, id, "Message envoyé à ${e.contactName}", "Envoi confirmé par Android.", null)
        } else {
            dao.upsert(e.copy(detail = "parts:$done/$total", updatedAt = now))
        }
    }
}
