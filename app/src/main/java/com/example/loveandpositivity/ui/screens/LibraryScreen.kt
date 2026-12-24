@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.loveandpositivity.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.ui.unit.dp
import com.example.loveandpositivity.data.MessageEntity
import com.example.loveandpositivity.data.MsgCategory
import com.example.loveandpositivity.data.Validators
import com.example.loveandpositivity.ui.MainViewModel
import com.example.loveandpositivity.ui.components.ScreenTitle
import com.example.loveandpositivity.ui.components.copyText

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
                ScreenTitle("Bibliothèque (${list.size})")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCreateStatus) {
                        Icon(Icons.Default.Image, contentDescription = "Créer un statut image", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { if (list.isNotEmpty()) random = list.random() }) {
                        Icon(Icons.Default.Shuffle, contentDescription = "Message au hasard")
                    }
                }
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Rechercher un mot-clé") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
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
                items(list, key = { it.id }) { m ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(MsgCategory.from(m.category).let { "${it.emoji} ${it.label}" + if (m.custom) " · perso" else "" },
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(m.text, style = MaterialTheme.typography.bodyLarge)
                            FlowRow(verticalArrangement = Arrangement.Center) {
                                IconButton(onClick = { vm.toggleFavorite(m) }) {
                                    Icon(
                                        if (m.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favori", tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(onClick = { copyText(ctx, m.text) }) { Icon(Icons.Default.ContentCopy, "Copier") }
                                IconButton(onClick = { editing = m }) { Icon(Icons.Default.Edit, "Modifier") }
                                if (m.custom) {
                                    IconButton(onClick = { toDelete = m }) { Icon(Icons.Default.Delete, "Supprimer") }
                                }
                                FilterChip(selected = m.inWidget, onClick = { vm.toggleInWidget(m) }, label = { Text("Widget") })
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { creating = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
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
            title = { Text("Supprimer ce message ?") },
            text = { Text("Cette action est définitive.") },
            confirmButton = { TextButton(onClick = { vm.deleteMessage(m); toDelete = null }) { Text("Supprimer") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Annuler") } }
        )
    }
    random?.let { m ->
        AlertDialog(
            onDismissRequest = { random = null },
            title = { Text("Un message pour vous") },
            text = { Text(m.text) },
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
        title = { Text(if (initial == null) "Nouveau message" else "Modifier le message") },
        text = {
            Column {
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Texte") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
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
