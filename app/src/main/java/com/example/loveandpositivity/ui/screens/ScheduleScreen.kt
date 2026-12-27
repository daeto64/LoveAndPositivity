@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.loveandpositivity.ui.screens

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.loveandpositivity.data.Channel
import com.example.loveandpositivity.data.MsgCategory
import com.example.loveandpositivity.data.Validators
import com.example.loveandpositivity.navigation.go
import com.example.loveandpositivity.ui.MainViewModel
import com.example.loveandpositivity.ui.components.ScreenHeader
import com.example.loveandpositivity.ui.components.SectionCard
import com.example.loveandpositivity.ui.components.StepHeader
import com.example.loveandpositivity.ui.components.formatDateTime
import com.example.loveandpositivity.ui.components.hasPerm
import com.example.loveandpositivity.ui.components.toast
import java.util.Calendar

private const val SMS_LIMITS =
    "SMS : l'envoi est automatique uniquement si vous accordez l'autorisation « SMS » et si Android le permet. " +
        "Sinon, à l'heure choisie, vous recevrez une notification qui ouvre l'application SMS avec le message prérempli : " +
        "vous devrez appuyer sur Envoyer. Le statut « Envoyé » n'apparaît qu'après confirmation d'Android. " +
        "Votre opérateur peut facturer les SMS."

private const val WHATSAPP_LIMITS =
    "WhatsApp : aucune application ordinaire ne peut envoyer un message WhatsApp en silence. " +
        "À l'heure choisie, vous recevrez une notification ; en la touchant, WhatsApp s'ouvrira sur la conversation " +
        "avec le message prérempli et vous devrez appuyer sur Envoyer vous-même. " +
        "Le numéro doit contenir l'indicatif du pays (ex. +237…)."

private fun pickDateTime(ctx: Context, current: Long, onPicked: (Long) -> Unit) {
    val c = Calendar.getInstance().apply { timeInMillis = current }
    DatePickerDialog(ctx, { _, y, m, d ->
        TimePickerDialog(ctx, { _, h, min ->
            val r = Calendar.getInstance().apply {
                set(y, m, d, h, min, 0)
                set(Calendar.MILLISECOND, 0)
            }
            onPicked(r.timeInMillis)
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
    }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
}

/**
 * Programmation d'un message — parcours en 4 étapes refondu visuellement.
 * Toute la logique est inchangée : sélecteur de contacts système (sans
 * permission Contacts), validation, demande des autorisations SMS /
 * notifications au moment de confirmer, dialogue récapitulatif et
 * enregistrement via le ViewModel.
 */
@Composable
fun ScheduleScreen(vm: MainViewModel, nav: NavController, editId: Long?) {
    val ctx = LocalContext.current
    val messages by vm.messages.collectAsState()
    val scheduled by vm.scheduled.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var channel by rememberSaveable { mutableStateOf(Channel.SMS.name) }
    var category by rememberSaveable { mutableStateOf(MsgCategory.GOOD_DAY.name) }
    var text by rememberSaveable { mutableStateOf("") }
    var at by rememberSaveable { mutableStateOf(Validators.defaultTrigger(System.currentTimeMillis())) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var showErrors by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(editId, scheduled) {
        if (editId != null && !loaded) {
            scheduled.firstOrNull { it.id == editId }?.let {
                name = it.contactName; phone = it.phone; channel = it.channel; text = it.text; at = it.triggerAt
                loaded = true
            }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val uri = r.data?.data
        if (r.resultCode == Activity.RESULT_OK && uri != null) {
            // Le sélecteur système donne un accès temporaire à UNE ligne : aucune permission « contacts » n'est nécessaire.
            ctx.contentResolver.query(
                uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                null, null, null
            )?.use { c ->
                if (c.moveToFirst()) {
                    name = c.getString(0) ?: ""
                    phone = Validators.normalizePhone(c.getString(1) ?: "")
                }
            }
        }
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        pendingAction?.invoke()
        pendingAction = null
    }

    val errors = buildList {
        if (!Validators.isValidPhone(phone)) add("Choisissez un contact ou saisissez un numéro valide.")
        if (!Validators.isValidMessage(text)) add("Le message est vide ou dépasse ${Validators.MAX_MESSAGE_LENGTH} caractères.")
        if (!Validators.isFuture(at)) add("La date et l'heure doivent être dans le futur.")
    }
    val limits = if (channel == Channel.SMS.name) SMS_LIMITS else WHATSAPP_LIMITS

    fun doSave() {
        vm.saveSchedule(editId, name.ifBlank { phone }, phone, Channel.valueOf(channel), text.trim(), at) { exact ->
            toast(
                ctx,
                if (exact) "Message programmé pour le ${formatDateTime(at)}."
                else "Programmé, mais l'heure exacte n'est pas autorisée : l'envoi peut varier de quelques minutes (voir Réglages).",
                long = !exact
            )
            nav.go("history")
        }
    }

    fun proceed() {
        val need = buildList {
            if (channel == Channel.SMS.name && !ctx.hasPerm(Manifest.permission.SEND_SMS)) add(Manifest.permission.SEND_SMS)
            if (Build.VERSION.SDK_INT >= 33 && !ctx.hasPerm(Manifest.permission.POST_NOTIFICATIONS)) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (need.isEmpty()) {
            doSave()
        } else {
            pendingAction = { doSave() }
            permLauncher.launch(need.toTypedArray())
        }
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(
            title = if (editId != null) "Modifier la programmation" else "Programmer un message",
            subtitle = "Destinataire, canal, message, date : quatre étapes simples.",
            icon = Icons.Default.Schedule
        )

        SectionCard {
            StepHeader(1, "Destinataire")
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    try {
                        picker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                    } catch (e: ActivityNotFoundException) {
                        toast(ctx, "Aucune application Contacts disponible : saisissez le numéro à la main.", long = true)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.size(8.dp))
                Text("Choisir dans mes contacts")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it }, label = { Text("Nom") }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = phone, onValueChange = { phone = it }, label = { Text("Numéro de téléphone") }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth()
            )
        }

        SectionCard {
            StepHeader(2, "Canal d'envoi")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Channel.values().forEach { c ->
                    FilterChip(selected = channel == c.name, onClick = { channel = c.name }, label = { Text(c.label) }, leadingIcon = {
                        Icon(
                            if (c == Channel.SMS) Icons.Default.Email else Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    })
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(limits, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            if (channel == Channel.WHATSAPP.name && phone.isNotBlank() && !Validators.hasInternationalPrefix(phone)) {
                Spacer(Modifier.height(8.dp))
                Text("Astuce : ajoutez l'indicatif du pays (+237…) pour que WhatsApp trouve le contact.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        SectionCard {
            StepHeader(3, "Message")
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MsgCategory.values().toList()) { c ->
                    FilterChip(selected = category == c.name, onClick = { category = c.name }, label = { Text("${c.emoji} ${c.label}") })
                }
            }
            Spacer(Modifier.height(10.dp))
            val choices = messages.filter { it.category == category }
            if (choices.isEmpty()) {
                Text("Aucun message dans cette catégorie : écrivez le vôtre ci-dessous.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            choices.forEach { m ->
                val selected = text == m.text
                Card(
                    onClick = { text = m.text },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            m.text,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (selected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Message sélectionné",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = text, onValueChange = { text = it }, label = { Text("Texte du message (modifiable)") },
                minLines = 3, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                supportingText = { Text("${text.length}/${Validators.MAX_MESSAGE_LENGTH}") }
            )
        }

        SectionCard {
            StepHeader(4, "Date et heure")
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { pickDateTime(ctx, at) { at = it } },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.size(8.dp))
                Text(formatDateTime(at), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
        }

        if (showErrors && errors.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    errors.forEach { err ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(17.dp)
                            )
                            Text("• $err", color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Button(
            onClick = { if (errors.isEmpty()) showConfirm = true else showErrors = true },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.size(8.dp))
            Text("Vérifier et programmer", style = MaterialTheme.typography.titleSmall)
        }
        TextButton(onClick = { nav.go("home") }, modifier = Modifier.fillMaxWidth()) { Text("Annuler") }
        Spacer(Modifier.height(6.dp))
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Vérifiez avant de confirmer") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Destinataire : ${name.ifBlank { "—" }} (${Validators.normalizePhone(phone)})")
                    Text("Canal : ${Channel.valueOf(channel).label}")
                    Text("Quand : ${formatDateTime(at)}")
                    Text("Message : « ${text.trim()} »")
                    Text(limits, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Autorisations : SMS pour l'envoi automatique (si canal SMS) et notifications pour vous prévenir. " +
                            "Les contacts ne quittent jamais votre téléphone.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showConfirm = false; proceed() }) { Text("Confirmer") } },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Modifier") } }
        )
    }
}
