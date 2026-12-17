package com.example.loveandpositivity.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.loveandpositivity.widget.WidgetScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                MessageScheduler.rescheduleAll(context.applicationContext)
                WidgetScheduler.apply(context.applicationContext)
            } finally {
                pending.finish()
            }
        }
    }
}
