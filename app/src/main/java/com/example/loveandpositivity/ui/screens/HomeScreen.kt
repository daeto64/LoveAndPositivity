@file:OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)

package com.example.loveandpositivity.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.loveandpositivity.ui.components.SectionHeader
import com.example.loveandpositivity.ui.components.formatDateTime
import com.example.loveandpositivity.ui.components.hasPerm
import com.example.loveandpositivity.ui.components.rememberResumeTick
import com.example.loveandpositivity.ui.components.statusColor
import com.example.loveandpositivity.data.SendStatus
import java.time.LocalDate

/**
 * Écran d'accueil refondu.
 *
 * Logique inchangée (message du jour, bouton « autre message »,
 * compteurs, vérification SMS / notifications / alarmes exactes et
 * ouverture des réglages système). Seule la présentation change :
 * les anciens boutons orange et cartes rose vif codés en dur —
 * illisibles en thème sombre — sont remplacés par les couleurs du
 * thème violet / rose harmonisé, valables en clair comme en sombre.
 */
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
        // En-tête de marque
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "Love & Positivity",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Des messages qui font du bien, au bon moment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Message du jour — dégradé violet → rose du thème, lisible en clair et en sombre
        Box(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                val cat = daily?.let { MsgCategory.from(it.category) }

                Text(
                    "Message du jour ${cat?.emoji ?: ""}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(Modifier.height(10.dp))

                AnimatedContent(
                    targetState = daily,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 3 }) togetherWith
                            (fadeOut() + slideOutVertically { -it / 3 })
                    },
                    label = "messageDuJour"
                ) { current ->
                    Text(
                        current?.text ?: "Aucun message disponible pour le moment.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                                CircleShape
                            )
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
        }

        // Action principale
        Button(
            onClick = { nav.go("schedule") },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Event, null)
            Spacer(Modifier.size(8.dp))
            Text("Programmer un message", style = MaterialTheme.typography.titleSmall)
        }

        // Accès rapides en grille 2 colonnes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeActionCard(
                icon = Icons.Default.Search,
                title = "Découvrir les messages",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                onClick = { nav.go("library?fav=false") },
                modifier = Modifier.weight(1f)
            )
            HomeActionCard(
                icon = Icons.Default.Favorite,
                title = "Mes favoris",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                onClick = { nav.go("library?fav=true") },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeActionCard(
                icon = Icons.Default.History,
                title = "Mes messages programmés",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onClick = { nav.go("history") },
                modifier = Modifier.weight(1f)
            )
            HomeActionCard(
                icon = Icons.Default.Settings,
                title = "Paramètres du widget",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                onClick = { nav.go("settings") },
                modifier = Modifier.weight(1f)
            )
        }

        // Livres
        FilledTonalButton(
            onClick = { nav.go("books") },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Les meilleurs livres pour s’épanouir")
        }

        // Messages programmés — résumé
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                SectionHeader(Icons.Default.Event, "Messages programmés")
                Spacer(Modifier.height(10.dp))
                Text(
                    "${active.size} en attente",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (next != null)
                        "Prochain : ${formatDateTime(next.triggerAt)} → ${next.contactName}"
                    else
                        "Aucun envoi à venir",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Autorisations
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                SectionHeader(Icons.Default.Lock, "Autorisations")
                Spacer(Modifier.height(10.dp))

                PermRow("SMS (envoi automatique)", smsOk)
                PermRow("Notifications", notifOk)
                PermRow("Alarmes à l'heure exacte", exactOk)

                if (!smsOk || !notifOk || !exactOk) {
                    Spacer(Modifier.height(12.dp))

                    FilledTonalButton(onClick = {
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
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Régler les autorisations")
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun HomeActionCard(
    icon: ImageVector,
    title: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(104.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(containerColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PermRow(label: String, ok: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (ok) Icons.Default.Check else Icons.Default.Warning,
                contentDescription = null,
                tint = if (ok) statusColor(SendStatus.SENT) else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.size(10.dp))
        Text(
            label + if (ok) " : accordée" else " : à régler",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
