package com.example.loveandpositivity.data

import java.util.Calendar

/** Logique pure (sans dépendance Android) : testable en JVM. */
object Validators {
    const val MAX_MESSAGE_LENGTH = 1000
    const val MIN_LEAD_MS = 30_000L

    fun normalizePhone(raw: String): String {
        val keep = raw.filter { it.isDigit() || it == '+' }
        return if (keep.startsWith("+")) "+" + keep.drop(1).filter { it.isDigit() } else keep.filter { it.isDigit() }
    }

    fun isValidPhone(raw: String): Boolean = normalizePhone(raw).count { it.isDigit() } in 6..15

    fun whatsappDigits(raw: String): String = normalizePhone(raw).filter { it.isDigit() }

    fun hasInternationalPrefix(raw: String): Boolean = normalizePhone(raw).startsWith("+")

    fun isValidMessage(text: String): Boolean = text.isNotBlank() && text.length <= MAX_MESSAGE_LENGTH

    fun isFuture(trigger: Long, now: Long = System.currentTimeMillis()): Boolean = trigger > now + MIN_LEAD_MS

    /** Prochaine heure pleine + 1 h, à titre de valeur par défaut. */
    fun defaultTrigger(now: Long): Long = Calendar.getInstance().apply {
        timeInMillis = now
        add(Calendar.HOUR_OF_DAY, 2)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

/** Sélection des messages du widget et du « message du jour ». */
object WidgetLogic {
    fun eligible(all: List<MessageEntity>, excluded: Set<String>): List<MessageEntity> =
        all.filter { it.inWidget && it.category !in excluded }

    fun pick(list: List<MessageEntity>, index: Int): MessageEntity? =
        if (list.isEmpty()) null else list[Math.floorMod(index, list.size)]

    /** Message suivant après lastId (ordre des identifiants). Sans avance, garde lastId s'il est encore autorisé. */
    fun next(list: List<MessageEntity>, lastId: Long, advance: Boolean): MessageEntity? {
        val sorted = list.sortedBy { it.id }
        if (!advance) sorted.firstOrNull { it.id == lastId }?.let { return it }
        return sorted.firstOrNull { it.id > lastId } ?: sorted.firstOrNull()
    }

    fun daily(all: List<MessageEntity>, epochDay: Long): MessageEntity? =
        if (all.isEmpty()) null else all[Math.floorMod(epochDay, all.size.toLong()).toInt()]
}
