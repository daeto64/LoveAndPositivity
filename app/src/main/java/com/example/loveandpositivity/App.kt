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

    /**
     * Synchronise les messages intégrés lorsqu'une nouvelle version de la
     * bibliothèque est publiée. Les lignes existantes ne sont jamais remplacées :
     * favoris, visibilité widget et messages personnalisés restent intacts.
     *
     * Si l'application s'arrête pendant l'import, le contrôle des textes existants
     * évite les doublons lors de la prochaine tentative.
     */
    suspend fun seedIfEmpty() {
        val libraryVersion = MessageLibrary.VERSION
        if (prefs.messageLibraryVersion >= libraryVersion) return

        val dao = db.messages()
        val existingTexts = dao.all().mapTo(mutableSetOf()) { it.text }
        val missingMessages = MessageLibrary.seed().filter { it.text !in existingTexts }

        if (missingMessages.isNotEmpty()) {
            dao.insertAll(missingMessages)
        }

        // Enregistrer la version seulement après l'import réussi.
        prefs.messageLibraryVersion = libraryVersion
    }
}

val Context.app: App get() = applicationContext as App
