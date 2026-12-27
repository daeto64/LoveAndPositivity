@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.loveandpositivity.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.loveandpositivity.data.Channel
import com.example.loveandpositivity.data.ScheduledEntity
import com.example.loveandpositivity.data.SendStatus
import com.example.loveandpositivity.messaging.Intents
import com.example.loveandpositivity.navigation.go
import com.example.loveandpositivity.ui.MainViewModel
import com.example.loveandpositivity.ui.components.EmptyState
import com.example.loveandpositivity.ui.components.ScreenHeader
import com.example.loveandpositivity.ui.components.StatusChip
import com.example.loveandpositivity.ui.components.formatDateTime
import androidx.compose.foundation.shape.RoundedCornerShape

private enum class HFilter(val label: String, val match: (SendStatus) -> Boolean) {
    ALL("Tous", { true }),
    PLANNED("Programmés", { it == SendStatus.SCHEDULED || it == SendStatus.SENDING }),
    PENDING("En attente", { it == SendStatus.WAITING_PERMISSION }),
    TODO("Action requise", { it == SendStatus.NEEDS_USER }),
    SENT("Envoyés", { it == SendStatus.SENT || it == SendStatus.USER_CONFIRMED }),
    FAILED("Échecs", { it == SendStatus.FAILED }),
    CANCELLED("Annulés", { it == SendStatus.CANCELLED })
}

/**
 * Historique et suivi — refonte visuelle sans changement de logique :
 * filtres par statut, actions par statut (modifier, autoriser et
 * réessayer, réessayer, ouvrir SMS / WhatsApp, confirmer, reprogrammer,
 * annuler, supprimer) conservées à l'identique.
 * Le titre « Historique et suivi » est conservé (test de navigation).
 */
@Composable
fun HistoryScreen(vm: MainViewModel, nav: NavController) {
    val ctx = LocalContext.current
    val all by vm.scheduled.collectAsState()
    var filter by rememberSaveable { mutableStateOf(HFilter.ALL.name) }
    var toDelete by remember { mutableStateOf<ScheduledEntity?>(null) }
    var retryTarget by remember { mutableStateOf<ScheduledEntity?>(null) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        retryTarget?.let { vm.retry(it) }
        retryTarget = null
    }

    val f = HFilter.valueOf(filter)
    val list = all.filter { f.match(it.statusEnum()) }

    Column(Modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        ScreenHeader(
            title = "Historique et suivi",
            subtitle = "${all.size} envoi(s) au total",
            icon = Icons.Default.History
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 12.dp)) {
            items(HFilter.values().toList()) { h ->
                FilterChip(selected = filter == h.name, onClick = { filter = h.name }, label = { Text(h.label) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (list.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.History,
                        title = "Rien à afficher ici pour le moment.",
                        message = if (all.isEmpty())
                            "Programme ton premier message depuis l'écran « Programmer », il apparaîtra ici avec son suivi."
                        else
                            "Aucun envoi ne correspond à ce filtre. Essaie « Tous » pour tout revoir."
                    )
                }
            }
            items(list, key = { it.id }) { e ->
                val st = e.statusEnum()
                val isWhatsApp = e.channelEnum() == Channel.WHATSAPP
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (isWhatsApp) Icons.Default.Send else Icons.Default.Email,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(e.contactName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            StatusChip(st)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${e.channelEnum().label} · ${formatDateTime(e.triggerAt)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(e.text, maxLines = 3, style = MaterialTheme.typography.bodyMedium)
                        if (e.detail.isNotBlank() && !e.detail.startsWith("parts:")) {
                            Spacer(Modifier.height(6.dp))
                            Text(e.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (st.canEdit) TextButton(onClick = { nav.go("schedule?edit=${e.id}") }) { Text("Modifier") }
                            if (st == SendStatus.WAITING_PERMISSION) {
                                TextButton(onClick = { retryTarget = e; permLauncher.launch(Manifest.permission.SEND_SMS) }) { Text("Autoriser et réessayer") }
                            } else if (st == SendStatus.FAILED) {
                                TextButton(onClick = { vm.retry(e) }) { Text("Réessayer") }
                            }
                            if (st == SendStatus.NEEDS_USER || st == SendStatus.WAITING_PERMISSION) {
                                TextButton(onClick = { Intents.launch(ctx, Intents.forEntity(e)) }) {
                                    Text(if (isWhatsApp) "Ouvrir WhatsApp" else "Ouvrir SMS")
                                }
                            }
                            if (st == SendStatus.NEEDS_USER) {
                                TextButton(onClick = { vm.markConfirmed(e) }) { Text("J'ai envoyé ce message") }
                            }
                            if (st.canReschedule) TextButton(onClick = { nav.go("schedule?edit=${e.id}") }) { Text("Reprogrammer") }
                            if (st.canCancel) TextButton(onClick = { vm.cancel(e) }) { Text("Annuler l'envoi") }
                            if (st != SendStatus.SENDING) TextButton(onClick = { toDelete = e }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { e ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Supprimer cette entrée ?") },
            text = { Text("La programmation sera annulée et retirée de l'historique. Cette action est définitive.") },
            confirmButton = { TextButton(onClick = { vm.deleteScheduled(e); toDelete = null }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Garder") } }
        )
    }
}
