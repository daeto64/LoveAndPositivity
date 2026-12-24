package com.example.loveandpositivity.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.loveandpositivity.data.BookInfo
import com.example.loveandpositivity.data.officialBooks
import java.io.File

@Composable
fun BooksScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedBook by remember { mutableStateOf<BookInfo?>(null) }

    fun openBook(book: BookInfo) {
        runCatching {
            val assetPath = "books/${book.pdfFileName}"
            val destinationDir = File(context.cacheDir, "shared_books").apply { mkdirs() }
            val destination = File(destinationDir, book.pdfFileName)
            context.assets.open(assetPath).use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destination
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        }.onFailure { error ->
            val message = if (error is ActivityNotFoundException) {
                "Aucune application de lecture PDF n'est installée."
            } else {
                "Ce livre n'est pas encore disponible. Vérifie le fichier PDF dans le code source."
            }
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
            }
            Text(
                "Les meilleurs livres pour s’épanouir",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Text("Découvre notre sélection de livres et choisis ceux qui t'intéressent.")

        if (officialBooks.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("La sélection arrive bientôt", fontWeight = FontWeight.SemiBold)
                    Text("De nouveaux livres seront proposés prochainement.")
                }
            }
        } else {
            Text("${officialBooks.size} livre(s) disponible(s)", style = MaterialTheme.typography.titleSmall)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(officialBooks, key = { it.id }) { book ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                    Text(book.title, fontWeight = FontWeight.Bold)
                                    if (book.author.isNotBlank()) {
                                        Text("Par ${book.author}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Text(book.description, style = MaterialTheme.typography.bodyMedium)
                            OutlinedButton(
                                onClick = { selectedBook = book },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Découvrir ce livre")
                            }
                        }
                    }
                }
            }
        }
    }

    selectedBook?.let { book ->
        AlertDialog(
            onDismissRequest = { selectedBook = null },
            title = { Text(book.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (book.author.isNotBlank()) Text("Auteur : ${book.author}")
                    Text(book.description)
                    Text("Format : PDF")
                }
            },
            confirmButton = {
                FilledTonalButton(onClick = {
                    selectedBook = null
                    openBook(book)
                }) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null)
                    Text("Lire le livre", modifier = Modifier.padding(start = 6.dp))
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBook = null }) { Text("Fermer") }
            }
        )
    }
}
