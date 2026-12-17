package com.example.loveandpositivity.scheduling

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.loveandpositivity.MainActivity
import com.example.loveandpositivity.R

class ReminderReceiver: BroadcastReceiver() {
    override fun onReceive(context:Context,intent:Intent) {
        val channel="scheduled_message_reminders"
        val nm=context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(NotificationChannel(channel,"Messages programmés",NotificationManager.IMPORTANCE_HIGH))
        val phone=intent.getStringExtra("phone").orEmpty()
        val message=intent.getStringExtra("message").orEmpty()
        val name=intent.getStringExtra("name").orEmpty()
        val sms=Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(phone)}")).putExtra("sms_body",message).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pi=PendingIntent.getActivity(context,intent.getStringExtra("id").hashCode(),sms,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val home=PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification=NotificationCompat.Builder(context,channel).setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Message prévu pour $name").setContentText("Touchez pour ouvrir le SMS et confirmer l’envoi.")
            .setContentIntent(pi).addAction(0,"Ouvrir le SMS",pi).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_HIGH).build()
        nm.notify(intent.getStringExtra("id").hashCode(),notification)
    }
}
