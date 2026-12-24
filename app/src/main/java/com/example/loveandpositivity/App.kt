package com.example.loveandpositivity

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.loveandpositivity.data.AppDb
import com.example.loveandpositivity.data.MessageLibrary
import com.example.loveandpositivity.data.Prefs
import com.example.loveandpositivity.notifications.Notifier
import com.example.loveandpositivity.widget.WidgetScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App : Application() {
    lateinit var db: AppDb
        private set
    lateinit var prefs: Prefs
        private set

    override fun onCreate() {
        super.onCreate()
        db = Room.databaseBuilder(this, AppDb::class.java, "love_positivity.db").build()
        prefs = Prefs(this)
        Notifier.createChannel(this)
        CoroutineScope(Dispatchers.IO).launch {
            seedIfEmpty()
            WidgetScheduler.apply(this@App)
        }
    }

    /** Insère la bibliothèque intégrée au premier lancement (ou après effacement des données). */
    suspend fun seedIfEmpty() {
        if (db.messages().count() == 0) db.messages().insertAll(MessageLibrary.seed())
    }
}

val Context.app: App get() = applicationContext as App
