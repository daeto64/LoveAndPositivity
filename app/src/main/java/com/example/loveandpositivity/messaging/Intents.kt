package com.example.loveandpositivity.messaging

import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.loveandpositivity.data.Channel
import com.example.loveandpositivity.data.ScheduledEntity
import com.example.loveandpositivity.data.Validators

/**
 * Intents « officiels » : ils OUVRENT l'application SMS ou WhatsApp avec le texte prérempli.
 * Ouvrir l'application n'est jamais considéré comme un envoi : l'utilisateur doit appuyer sur Envoyer.
 */
object Intents {
    fun sms(phone: String, text: String): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(Validators.normalizePhone(phone), "+")))
            .putExtra("sms_body", text)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun whatsapp(phone: String, text: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${Validators.whatsappDigits(phone)}?text=${Uri.encode(text)}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun forEntity(e: ScheduledEntity): Intent =
        if (e.channelEnum() == Channel.WHATSAPP) whatsapp(e.phone, e.text) else sms(e.phone, e.text)

    fun pending(ctx: Context, e: ScheduledEntity): PendingIntent =
        PendingIntent.getActivity(
            ctx, (e.id + 1_000_000L).toInt(), forEntity(e),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    fun launch(ctx: Context, intent: Intent): Boolean = try {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(ctx, "Aucune application compatible n'est installée.", Toast.LENGTH_LONG).show()
        false
    }
}
