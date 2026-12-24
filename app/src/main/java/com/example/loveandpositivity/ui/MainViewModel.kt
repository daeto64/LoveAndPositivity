package com.example.loveandpositivity.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.loveandpositivity.app
import com.example.loveandpositivity.data.Channel
import com.example.loveandpositivity.data.MessageEntity
import com.example.loveandpositivity.data.ScheduledEntity
import com.example.loveandpositivity.data.SendStatus
import com.example.loveandpositivity.data.Validators
import com.example.loveandpositivity.scheduling.MessageScheduler
import com.example.loveandpositivity.widget.WidgetScheduler
import com.example.loveandpositivity.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val a = application.app
    private val msgDao = a.db.messages()
    private val schDao = a.db.scheduled()

    val messages: StateFlow<List<MessageEntity>> =
        msgDao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val scheduled: StateFlow<List<ScheduledEntity>> =
        schDao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val interval = MutableStateFlow(a.prefs.widgetIntervalMin)
    val excluded = MutableStateFlow(a.prefs.widgetExcluded)

    // ---- Bibliothèque ----
    fun toggleFavorite(m: MessageEntity) = viewModelScope.launch { msgDao.update(m.copy(favorite = !m.favorite)) }
    fun toggleInWidget(m: MessageEntity) = viewModelScope.launch {
        msgDao.update(m.copy(inWidget = !m.inWidget))
        WidgetUpdater.refresh(a, false)
    }
    fun saveMessage(m: MessageEntity) = viewModelScope.launch {
        if (m.id == 0L) msgDao.insert(m) else msgDao.update(m)
        WidgetUpdater.refresh(a, false)
    }
    fun deleteMessage(m: MessageEntity) = viewModelScope.launch {
        msgDao.delete(m)
        WidgetUpdater.refresh(a, false)
    }

    // ---- Programmation ----
    fun saveSchedule(
        editId: Long?, name: String, phone: String, channel: Channel,
        text: String, at: Long, onDone: (Boolean) -> Unit
    ) = viewModelScope.launch {
        val entity = ScheduledEntity(
            id = editId ?: 0L, contactName = name, phone = Validators.normalizePhone(phone),
            channel = channel.name, text = text, triggerAt = at,
            status = SendStatus.SCHEDULED.name, updatedAt = System.currentTimeMillis()
        )
        val newId = schDao.upsert(entity)
        onDone(MessageScheduler.schedule(a, editId ?: newId, at))
    }

    fun cancel(e: ScheduledEntity) = viewModelScope.launch {
        MessageScheduler.cancel(a, e.id)
        schDao.upsert(e.copy(status = SendStatus.CANCELLED.name, detail = "Annulé par l'utilisateur.", updatedAt = System.currentTimeMillis()))
    }

    fun retry(e: ScheduledEntity) = viewModelScope.launch {
        val at = System.currentTimeMillis() + 5_000
        schDao.upsert(e.copy(status = SendStatus.SCHEDULED.name, triggerAt = at, detail = "", updatedAt = System.currentTimeMillis()))
        MessageScheduler.schedule(a, e.id, at)
    }

    fun markConfirmed(e: ScheduledEntity) = viewModelScope.launch {
        schDao.upsert(e.copy(status = SendStatus.USER_CONFIRMED.name, detail = "Vous avez confirmé avoir envoyé ce message.", updatedAt = System.currentTimeMillis()))
    }

    fun deleteScheduled(e: ScheduledEntity) = viewModelScope.launch {
        MessageScheduler.cancel(a, e.id)
        schDao.delete(e)
    }

    // ---- Widget ----
    fun setInterval(min: Int) {
        a.prefs.widgetIntervalMin = min
        interval.value = min
        WidgetScheduler.apply(a, replace = true)
        viewModelScope.launch { WidgetUpdater.refresh(a, false) }
    }

    fun toggleCategory(cat: String) {
        val s = excluded.value.toMutableSet()
        if (!s.add(cat)) s.remove(cat)
        a.prefs.widgetExcluded = s
        excluded.value = s
        viewModelScope.launch { WidgetUpdater.refresh(a, false) }
    }

    // ---- Données ----
    fun eraseAll(done: () -> Unit) = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            schDao.active().forEach { MessageScheduler.cancel(a, it.id) }
            a.db.clearAllTables()
            a.prefs.clear()
            a.seedIfEmpty()
        }
        interval.value = a.prefs.widgetIntervalMin
        excluded.value = a.prefs.widgetExcluded
        WidgetScheduler.apply(a)
        WidgetUpdater.refresh(a, false)
        done()
    }
}
