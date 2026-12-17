package com.example.loveandpositivity.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.loveandpositivity.data.ScheduledMessage

object Scheduler {
    fun schedule(context:Context,item:ScheduledMessage) {
        val intent=Intent(context,ReminderReceiver::class.java).apply {
            putExtra("id",item.id); putExtra("name",item.name); putExtra("phone",item.phone); putExtra("message",item.message)
        }
        val pi=PendingIntent.getBroadcast(context,item.id.hashCode(),intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if(Build.VERSION.SDK_INT>=23) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,item.time,pi)
        else alarm.set(AlarmManager.RTC_WAKEUP,item.time,pi)
    }
    fun cancel(context:Context,id:String) {
        val pi=PendingIntent.getBroadcast(context,id.hashCode(),Intent(context,ReminderReceiver::class.java),PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if(pi!=null) (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi)
    }
}
