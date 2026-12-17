package com.example.loveandpositivity.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.loveandpositivity.messaging.MessageDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Déclenché par AlarmManager à l'heure programmée. */
class SendReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1L)
        if (id < 0) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                MessageDispatcher.fire(context.applicationContext, id)
            } finally {
                pending.finish()
            }
        }
    }
}
