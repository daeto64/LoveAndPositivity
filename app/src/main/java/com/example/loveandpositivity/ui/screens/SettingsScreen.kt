@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.loveandpositivity.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loveandpositivity.data.MsgCategory
import com.example.loveandpositivity.messaging.Intents
import com.example.loveandpositivity.ui.MainViewModel
import com.example.loveandpositivity.ui.components.ScreenHeader
import com.example.loveandpositivity.ui.components.SectionCard
import com.example.loveandpositivity.ui.components.SectionHeader
import com.example.loveandpositivity.ui.components.toast
import com.example.loveandpositivity.widget.WidgetUpdater

private val intervals = listOf(15 to "Toutes les 15 minutes", 30 to "Toutes les 30 minutes", 60 to "Toutes les heures", 180 to "Toutes les 3 heures", 360 to "Toutes les 6 heures", 720 to "Toutes les 12 heures", 0 to "Manuel (toucher le widget)")

/**
 * Réglages — refonte visuelle sans changement de logique : widget
 * (ajout, fréquence, catégories affichées), fiabilité des envois
 * (batterie, alarmes exactes, autorisations) et effacement des
 * données restent strictement identiques.
 * Les intitulés « Réglages » et « Données et confidentialité » sont
 * conservés (test de navigation automatisé).
 */
@Composable
fun SettingsScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    val interval by vm.interval.collectAsState()
    val excluded by vm.excluded.collectAsState()
    var selected by remember(interval) { mutableStateOf(interval) }
    var confirmErase by remember { mutableStateOf(false) }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(
            title = "Réglages",
            subtitle = "Widget, fiabilité des envois et confidentialité.",
            icon = Icons.Default.Settings
        )

        SectionCard {
            SectionHeader(Icons.Default.Widgets, "Paramètres du widget")
            Spacer(Modifier.height(8.dp))
            Text(
                "Pour l'ajouter : appui long sur l'écran d'accueil → Widgets → Love & Positivity. " +
                    "Touchez le widget pour passer au message suivant.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    val accepted = runCatching { WidgetUpdater.requestPin(ctx) }.getOrDefault(false)
                    if (!accepted) toast(ctx, "Votre écran d'accueil n'accepte pas l'ajout automatique du widget. Essayez un autre lanceur.")
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.size(8.dp))
                Text("Ajouter le widget à l'écran d'accueil")
            }
            Spacer(Modifier.height(16.dp))
            Text("Fréquence de changement", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            intervals.forEach { (min, label) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    RadioButton(selected = selected == min, onClick = { selected = min })
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { vm.setInterval(selected); toast(ctx, "Réglage du widget appliqué.") },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Enregistrer et appliquer") }
            Spacer(Modifier.height(8.dp))
            Text(
                "Android limite les mises à jour périodiques à 15 minutes minimum et peut les retarder en économie d'énergie.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard {
            SectionHeader(Icons.Default.Category, "Catégories affichées")
            Spacer(Modifier.height(6.dp))
            MsgCategory.values().forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 1.dp)) {
                    Checkbox(checked = c.name !in excluded, onCheckedChange = { vm.toggleCategory(c.name) })
                    Text("${c.emoji} ${c.label}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Vos messages personnels (Messages → +) apparaissent dans le widget ; décochez « Widget » sur un message pour l'en retirer.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard {
            SectionHeader(Icons.Default.Warning, "Fiabilité des envois programmés")
            Spacer(Modifier.height(8.dp))
            Text(
                "Certains fabricants (Xiaomi, Huawei, Oppo, Samsung…) coupent les applications en arrière-plan. " +
                    "Si un message ne part pas à l'heure, désactivez l'optimisation de batterie pour Love & Positivity.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { Intents.launch(ctx, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Réglages de batterie") }
            if (Build.VERSION.SDK_INT >= 31) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { Intents.launch(ctx, Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Autoriser les alarmes exactes")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { Intents.launch(ctx, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Autorisations de l'application") }
        }

        SectionCard {
            SectionHeader(Icons.Default.Lock, "Données et confidentialité")
            Spacer(Modifier.height(8.dp))
            Text(
                "Tout reste sur votre téléphone : messages, programmations, réglages. Aucun compte, aucune publicité, aucun suivi. " +
                    "Les contacts ne sont lus que pour la fiche que vous choisissez, via le sélecteur système, et ne sont jamais envoyés ailleurs.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { confirmErase = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Effacer toutes mes données") }
        }
        Spacer(Modifier.height(6.dp))
    }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Tout effacer ?") },
            text = { Text("Vos messages personnels, favoris, programmations et réglages seront supprimés. La bibliothèque d'origine sera restaurée. Cette action est irréversible.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmErase = false
                    vm.eraseAll { toast(ctx, "Données effacées.") }
                }) { Text("Effacer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmErase = false }) { Text("Annuler") } }
        )
    }
}
