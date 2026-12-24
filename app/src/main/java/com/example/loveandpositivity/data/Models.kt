package com.example.loveandpositivity.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MsgCategory(val label: String, val emoji: String) {
    LOVE("Amour romantique", "❤️"),
    ROMANTIQUE("romance", "❤️"),
    RECONCILIATION_ENGAGEMENT("reconciliation et engagement","🕊️"),
    FOR_HIM("Pour mon partenaire", "💙"),
    FOR_HER("Pour ma partenaire", "🌹"),
    FRIENDSHIP("Amitié", "🤝"),
    MOTIVATION("Motivation", "💪"),
    CAREER("Réussite professionnelle", "🚀"),
    COURAGE("Courage", "🌟"),
    GOOD_DAY("Bonne journée", "☀️"),
    GOOD_NIGHT("Bonne nuit", "🌙"),
    BIRTHDAY("Anniversaire", "🎂"),
    GRATITUDE("Gratitude", "🙏"),
    PEACE("Paix et bonheur", "🕊️"),
    CUSTOM("Personnalisé", "✍️"),
    NOEL("fete de noel","🍗");

    companion object {
        fun from(name: String): MsgCategory = values().firstOrNull { it.name == name } ?: CUSTOM
    }
}

enum class Channel(val label: String) {
    SMS("SMS"),
    WHATSAPP("WhatsApp")
}

enum class SendStatus(val label: String) {
    SCHEDULED("Programmé"),
    SENDING("Envoi en cours"),
    WAITING_PERMISSION("En attente d'autorisation"),
    NEEDS_USER("Action requise de votre part"),
    SENT("Envoyé (confirmé par Android)"),
    USER_CONFIRMED("Envoyé (confirmé par vous)"),
    FAILED("Échec"),
    CANCELLED("Annulé");

    val canEdit: Boolean get() = this == SCHEDULED || this == WAITING_PERMISSION
    val canCancel: Boolean get() = this == SCHEDULED || this == WAITING_PERMISSION || this == NEEDS_USER
    val canRetry: Boolean get() = this == FAILED || this == WAITING_PERMISSION
    val canReschedule: Boolean get() = this == FAILED || this == CANCELLED || this == NEEDS_USER
    val isActive: Boolean get() = this == SCHEDULED || this == WAITING_PERMISSION
}

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val category: String,
    val favorite: Boolean = false,
    val custom: Boolean = false,
    val inWidget: Boolean = true
)

@Entity(tableName = "scheduled")
data class ScheduledEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactName: String,
    val phone: String,
    val channel: String,
    val text: String,
    val triggerAt: Long,
    val status: String,
    val updatedAt: Long,
    val detail: String = ""
) {
    fun statusEnum(): SendStatus = runCatching { SendStatus.valueOf(status) }.getOrDefault(SendStatus.FAILED)
    fun channelEnum(): Channel = runCatching { Channel.valueOf(channel) }.getOrDefault(Channel.SMS)
}
