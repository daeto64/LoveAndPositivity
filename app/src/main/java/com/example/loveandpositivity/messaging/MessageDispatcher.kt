package com.example.loveandpositivity.messaging

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import com.example.loveandpositivity.app
import com.example.loveandpositivity.data.Channel
import com.example.loveandpositivity.data.ScheduledEntity
import com.example.loveandpositivity.data.SendStatus
import com.example.loveandpositivity.notifications.Notifier

/**
 * Exécute une programmation arrivée à échéance.
 *  - SMS : envoi direct uniquement si SEND_SMS est accordée ; l'état « Envoyé » n'est posé que par SmsResultReceiver.
 *  - WhatsApp : jamais d'envoi silencieux ; notification qui ouvre la conversation préremplie.
 */
object MessageDispatcher {

    suspend fun fire(ctx: Context, id: Long) {
        val dao = ctx.app.db.scheduled()
        val e = dao.get(id) ?: return
        val st = e.statusEnum()
        if (st != SendStatus.SCHEDULED && st != SendStatus.WAITING_PERMISSION) return
        when (e.channelEnum()) {
            Channel.SMS -> sendSms(ctx, e)
            Channel.WHATSAPP -> markNeedsUser(
                ctx, e, SendStatus.NEEDS_USER,
                "WhatsApp exige votre validation : ouvrez la conversation puis appuyez sur Envoyer."
            )
        }
    }

    private suspend fun markNeedsUser(ctx: Context, e: ScheduledEntity, status: SendStatus, detail: String) {
        val updated = e.copy(status = status.name, detail = detail, updatedAt = System.currentTimeMillis())
        ctx.app.db.scheduled().upsert(updated)
        Notifier.notify(ctx, e.id, "Message à envoyer à ${e.contactName}", detail, Intents.pending(ctx, updated))
    }

    private suspend fun sendSms(ctx: Context, e: ScheduledEntity) {
        val dao = ctx.app.db.scheduled()
        val hasTelephony = ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
        val granted = ctx.checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        if (!hasTelephony) {
            markNeedsUser(ctx, e, SendStatus.NEEDS_USER, "Cet appareil n'a pas de module SMS : envoi manuel proposé.")
            return
        }
        if (!granted) {
            markNeedsUser(
                ctx, e, SendStatus.WAITING_PERMISSION,
                "Autorisation SMS absente : envoi automatique impossible. Touchez pour ouvrir l'application SMS, ou accordez l'autorisation puis réessayez."
            )
            return
        }
        try {
            val sms: SmsManager = if (Build.VERSION.SDK_INT >= 31) {
                ctx.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION") SmsManager.getDefault()
            }
            val parts = sms.divideMessage(e.text)
            val total = parts.size
            dao.upsert(e.copy(status = SendStatus.SENDING.name, detail = "parts:0/$total", updatedAt = System.currentTimeMillis()))
            val sentIntents = ArrayList<PendingIntent>()
            for (i in 0 until total) {
                sentIntents.add(
                    PendingIntent.getBroadcast(
                        ctx, (e.id * 100 + i).toInt(),
                        Intent(ctx, SmsResultReceiver::class.java).putExtra("id", e.id).putExtra("total", total),
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                )
            }
            if (total == 1) {
                sms.sendTextMessage(e.phone, null, e.text, sentIntents[0], null)
            } else {
                sms.sendMultipartTextMessage(e.phone, null, parts, sentIntents, null)
            }
        } catch (t: Throwable) {
            val failed = e.copy(
                status = SendStatus.FAILED.name,
                detail = "Échec avant envoi : ${t.javaClass.simpleName}",
                updatedAt = System.currentTimeMillis()
            )
            dao.upsert(failed)
            Notifier.notify(ctx, e.id, "Échec d'envoi à ${e.contactName}", failed.detail, Intents.pending(ctx, failed))
        }
    }
}
