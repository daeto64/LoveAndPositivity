@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.loveandpositivity.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loveandpositivity.data.MessageEntity
import com.example.loveandpositivity.data.MsgCategory
import com.example.loveandpositivity.data.Validators
import com.example.loveandpositivity.ui.MainViewModel
import com.example.loveandpositivity.ui.components.EmptyState
import com.example.loveandpositivity.ui.components.ScreenHeader
import com.example.loveandpositivity.ui.components.copyText

/**
 * Bibliothèque des messages — refonte visuelle sans changement de logique :
 * recherche, filtres par catégorie / favoris, favori, copie, édition,
 * suppression des messages personnels, activation dans le widget,
 * message au hasard et accès au Studio de statuts sont conservés.
 */
@Composable
fun LibraryScreen(vm: MainViewModel, favStart: Boolean, onCreateStatus: () -> Unit) {
    val ctx = LocalContext.current
    val all by vm.messages.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf<String?>(null) }
    var onlyFav by rememberSaveable(favStart) { mutableStateOf(favStart) }
    var editing by remember { mutableStateOf<MessageEntity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<MessageEntity?>(null) }
    var random by remember { mutableStateOf<MessageEntity?>(null) }

    val list = remember(all, query, cat, onlyFav) {
        all.filter {
            (cat == null || it.category == cat) &&
                (!onlyFav || it.favorite) &&
                (query.isBlank() || it.text.contains(query.trim(), ignoreCase = true))
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Box(Modifier.weight(1f)) {
                    ScreenHeader(
                        title = "Bibliothèque (${list.size})",
                        subtitle = "Copie, favori, widget ou statut image.",
                        icon = Icons.Default.Email
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCreateStatus,
                        modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = "Créer un statut image", tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Spacer(Modifier.size(8.dp))
                    IconButton(
                        onClick = { if (list.isNotEmpty()) random = list.random() },
                        modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = "Message au hasard", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Rechercher un mot-clé") }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Effacer la recherche")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 10.dp)) {
                item {
                    FilterChip(selected = onlyFav, onClick = { onlyFav = !onlyFav }, label = { Text("★ Favoris") })
                }
                item {
                    FilterChip(selected = cat == null, onClick = { cat = null }, label = { Text("Toutes") })
                }
                items(MsgCategory.values().toList()) { c ->
                    FilterChip(selected = cat == c.name, onClick = { cat = if (cat == c.name) null else c.name }, label = { Text("${c.emoji} ${c.label}") })
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 90.dp)) {
                if (list.isEmpty()) {
                    item {
                        val (emptyTitle, emptyMessage) = when {
                            all.isEmpty() -> "Aucun message pour le moment" to "Les messages apparaîtront ici dès qu'ils seront disponibles."
                            onlyFav -> "Aucun favori pour le moment" to "Touche le cœur d'un message pour le retrouver ici."
                            query.isNotBlank() -> "Aucun résultat" to "Aucun message ne contient « ${query.trim()} ». Essaie un autre mot-clé."
                            else -> "Aucun message ici" to "Choisis une autre catégorie ou écris ton propre message avec le bouton +."
                        }
                        EmptyState(
                            icon = Icons.Default.Search,
                            title = emptyTitle,
                            message = emptyMessage
                        )
                    }
                }
                items(list, key = { it.id }) { m ->
                    val favTint by animateColorAsState(
                        targetValue = if (m.favorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "favoriteTint"
                    )
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        MsgCategory.from(m.category).let { "${it.emoji} ${it.label}" + if (m.custom) " · perso" else "" },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(m.text, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(onClick = { vm.toggleFavorite(m) }) {
                                    Icon(
                                        if (m.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favori", tint = favTint
                                    )
                                }
                                IconButton(onClick = { copyText(ctx, m.text) }) {
                                    Icon(Icons.Default.ContentCopy, "Copier", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { editing = m }) {
                                    Icon(Icons.Default.Edit, "Modifier", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (m.custom) {
                                    IconButton(onClick = { toDelete = m }) {
                                        Icon(Icons.Default.Delete, "Supprimer", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                FilterChip(selected = m.inWidget, onClick = { vm.toggleInWidget(m) }, label = { Text("Widget") })
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { creating = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            shape = RoundedCornerShape(18.dp)
        ) { Icon(Icons.Default.Add, "Nouveau message") }
    }

    if (creating || editing != null) {
        MessageEditorDialog(
            initial = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { vm.saveMessage(it); creating = false; editing = null }
        )
    }
    toDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Supprimer ce message ?") },
            text = { Text("Cette action est définitive.") },
            confirmButton = { TextButton(onClick = { vm.deleteMessage(m); toDelete = null }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Annuler") } }
        )
    }
    random?.let { m ->
        AlertDialog(
            onDismissRequest = { random = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Un message pour vous") },
            text = { Text(m.text, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton(onClick = { copyText(ctx, m.text); random = null }) { Text("Copier") } },
            dismissButton = { TextButton(onClick = { random = null }) { Text("Fermer") } }
        )
    }
}

@Composable
private fun MessageEditorDialog(initial: MessageEntity?, onDismiss: () -> Unit, onSave: (MessageEntity) -> Unit) {
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var cat by remember { mutableStateOf(initial?.category ?: MsgCategory.CUSTOM.name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (initial == null) "Nouveau message" else "Modifier le message") },
        text = {
            Column {
                OutlinedTextField(
                    value = text, onValueChange = { text = it }, label = { Text("Texte") }, minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MsgCategory.values().toList()) { c ->
                        FilterChip(selected = cat == c.name, onClick = { cat = c.name }, label = { Text(c.label) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = Validators.isValidMessage(text),
                onClick = {
                    onSave(
                        initial?.copy(text = text.trim(), category = cat)
                            ?: MessageEntity(text = text.trim(), category = cat, custom = true)
                    )
                }
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
