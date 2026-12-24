
package com.example.loveandpositivity.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.loveandpositivity.data.MessageEntity
import com.example.loveandpositivity.data.MsgCategory
import com.example.loveandpositivity.data.WidgetLogic
import com.example.loveandpositivity.messaging.Intents
import com.example.loveandpositivity.navigation.go
import com.example.loveandpositivity.scheduling.MessageScheduler
import com.example.loveandpositivity.ui.MainViewModel
import com.example.loveandpositivity.ui.components.ScreenTitle
import com.example.loveandpositivity.ui.components.formatDateTime
import com.example.loveandpositivity.ui.components.hasPerm
import com.example.loveandpositivity.ui.components.rememberResumeTick
import java.time.LocalDate

private val ButtonOrange = Color(0xFFFB6A2C)
private val SectionPink = Color(0xFFFD3DB5)
private val SectionText = Color(0xFF4A1238)

@Composable
fun HomeScreen(vm: MainViewModel, nav: NavController) {
    val ctx = LocalContext.current
    val messages by vm.messages.collectAsState()
    val scheduled by vm.scheduled.collectAsState()
    val tick = rememberResumeTick()
    var shuffled by remember { mutableStateOf<MessageEntity?>(null) }
    val daily = shuffled ?: WidgetLogic.daily(messages, LocalDate.now().toEpochDay())

    val now = System.currentTimeMillis()
    val active = scheduled.filter { it.statusEnum().isActive }
    val next = active.filter { it.triggerAt > now }.minByOrNull { it.triggerAt }

    val smsOk = remember(tick) { ctx.hasPerm(Manifest.permission.SEND_SMS) }
    val notifOk = remember(tick) {
        Build.VERSION.SDK_INT < 33 ||
            ctx.hasPerm(Manifest.permission.POST_NOTIFICATIONS)
    }
    val exactOk = remember(tick) { MessageScheduler.canExact(ctx) }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenTitle("Love & Positivity")

        Box(
            Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                val cat = daily?.let { MsgCategory.from(it.category) }

                Text(
                    "Message du jour ${cat?.emoji ?: ""}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    daily?.text ?: "Aucun message disponible pour le moment.",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = {
                            if (messages.isNotEmpty()) shuffled = messages.random()
                        }
                    ) {
                        Icon(
                            Icons.Default.Shuffle,
                            contentDescription = "Autre message",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        Button(
            onClick = { nav.go("schedule") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Event, null)
            Spacer(Modifier.size(8.dp))
            Text("Programmer un message")
        }

        FilledTonalButton(
            onClick = { nav.go("library?fav=false") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = ButtonOrange,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.Search, null)
            Spacer(Modifier.size(8.dp))
            Text("Découvrir les messages")
        }

        FilledTonalButton(
            onClick = { nav.go("history") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = ButtonOrange,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.History, null)
            Spacer(Modifier.size(8.dp))
            Text("Mes messages programmés")
        }

        FilledTonalButton(
            onClick = { nav.go("library?fav=true") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = ButtonOrange,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.Favorite, null)
            Spacer(Modifier.size(8.dp))
            Text("Mes favoris")
        }

        OutlinedButton(
            onClick = { nav.go("settings") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Settings, null)
            Spacer(Modifier.size(8.dp))
            Text("Paramètres du widget")
        }

        // Section Messages programmés
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = SectionPink
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Messages programmés",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SectionText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${active.size} en attente",
                    color = SectionText
                )
                Text(
                    if (next != null)
                        "Prochain : ${formatDateTime(next.triggerAt)} → ${next.contactName}"
                    else
                        "Aucun envoi à venir",
                    color = SectionText
                )
            }
        }

        // Section Autorisations
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = SectionPink
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Autorisations",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SectionText
                )

                Spacer(Modifier.height(6.dp))

                PermRow("SMS (envoi automatique)", smsOk)
                PermRow("Notifications", notifOk)
                PermRow("Alarmes à l'heure exacte", exactOk)

                if (!smsOk || !notifOk || !exactOk) {
                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(onClick = {
                        val i = if (!exactOk && Build.VERSION.SDK_INT >= 31) {
                            Intent(
                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:${ctx.packageName}")
                            )
                        } else {
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${ctx.packageName}")
                            )
                        }
                        Intents.launch(ctx, i)
                    }) {
                        Text(
                            "Régler les autorisations",
                            color = SectionText
                        )
                    }
                }
            }
        }

        // Bouton Bibliothèque de livres
        FilledTonalButton(
            onClick = { nav.go("books") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = ButtonOrange,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Les meilleurs livres pour s’épanouir")
        }
    }
}

@Composable
private fun PermRow(label: String, ok: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Icon(
            if (ok) Icons.Default.Check else Icons.Default.Warning,
            contentDescription = null,
            tint = SectionText,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.size(8.dp))
        Text(
            label + if (ok) " : accordée" else " : à régler",
            color = SectionText
        )
    }
}
