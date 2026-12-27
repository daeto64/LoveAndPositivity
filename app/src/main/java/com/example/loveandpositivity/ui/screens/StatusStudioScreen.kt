package com.example.loveandpositivity.ui.screens

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.loveandpositivity.ui.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private data class StatusPalette(
    val name: String,
    val start: Color,
    val end: Color,
    val text: Color
)

private val statusPalettes = listOf(
    StatusPalette("Nuit", Color(0xFF182848), Color(0xFF4B6CB7), Color.White),
    StatusPalette("Amour", Color(0xFF8E2DE2), Color(0xFFFF6A88), Color.White),
    StatusPalette("Nature", Color(0xFF134E5E), Color(0xFF71B280), Color.White),
    StatusPalette("Soleil", Color(0xFFF7971E), Color(0xFFFFD200), Color(0xFF34220A)),
    StatusPalette("Élégance", Color(0xFF232526), Color(0xFF414345), Color.White),
    StatusPalette("Douceur", Color(0xFFFFDEE9), Color(0xFFB5FFFC), Color(0xFF342B3A))
)

private enum class StatusFormat(val label: String, val width: Int, val height: Int, val ratio: Float) {
    FEED("Publication", 1080, 1350, 4f / 5f),
    STORY("Story", 1080, 1920, 9f / 16f)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusStudioScreen(vm: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val messages by vm.messages.collectAsState()
    val scope = rememberCoroutineScope()
    var text by rememberSaveable { mutableStateOf("") }
    var signature by rememberSaveable { mutableStateOf("") }
    var selectedPalette by rememberSaveable { mutableStateOf(0) }
    var selectedFormat by rememberSaveable { mutableStateOf(StatusFormat.STORY.name) }
    var showMessages by remember { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingImage by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            isLoadingImage = true
            scope.launch {
                val decoded = runCatching {
                    withContext(Dispatchers.IO) { decodePreviewBitmap(context, uri) }
                }.getOrNull()
                selectedBitmap = decoded
                isLoadingImage = false
                if (decoded == null) {
                    Toast.makeText(context, "Impossible de lire cette image.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val palette = statusPalettes[selectedPalette.coerceIn(statusPalettes.indices)]
    val format = StatusFormat.valueOf(selectedFormat)

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = { Text("Studio de statuts", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Transforme un message en image et partage-le comme statut.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Ton message", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box {
                        FilterChip(selected = showMessages, onClick = { showMessages = true }, label = { Text("Choisir un message") })
                        DropdownMenu(expanded = showMessages, onDismissRequest = { showMessages = false }) {
                            messages.take(30).forEach { message ->
                                DropdownMenuItem(
                                    text = { Text(message.text, maxLines = 2) },
                                    onClick = { text = message.text; showMessages = false }
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { imagePicker.launch("image/*") },
                        enabled = !isLoadingImage,
                        modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Choisir une image dans le téléphone", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Écris ton message ici…") },
                minLines = 3,
                maxLines = 6
            )
            OutlinedTextField(
                value = signature,
                onValueChange = { value -> signature = value.take(20) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ta signature") },
                placeholder = { Text("Ton prénom ou ton pseudo") },
                supportingText = { Text("${signature.length}/20 caractères") },
                singleLine = true
            )

            Text("Format de l’image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                StatusFormat.values().forEachIndexed { index, item ->
                    SegmentedButton(
                        selected = format == item,
                        onClick = { selectedFormat = item.name },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = StatusFormat.values().size)
                    ) { Text(item.label) }
                }
            }

            if (selectedBitmap == null) {
                Text("Arrière-plan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(statusPalettes.indices.toList()) { index ->
                    val item = statusPalettes[index]
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier.size(54.dp).clip(CircleShape)
                                .background(Brush.linearGradient(listOf(item.start, item.end)))
                                .then(if (selectedPalette == index) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
                                .clickable { selectedPalette = index },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedPalette == index) Icon(Icons.Default.Check, contentDescription = "Sélectionné", tint = item.text)
                        }
                        Text(item.name, style = MaterialTheme.typography.labelSmall)
                    }
                }
                }
            }

            Text("Aperçu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().aspectRatio(format.ratio)
                        .background(Brush.linearGradient(listOf(palette.start, palette.end))),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedBitmap != null) {
                        Image(
                            bitmap = selectedBitmap!!.asImageBitmap(),
                            contentDescription = "Image choisie pour le statut",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.38f)))
                    }
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("✦", color = (if (selectedBitmap != null) Color.White else palette.text).copy(alpha = .8f), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text.ifBlank { "Ton message apparaîtra ici" },
                            color = if (selectedBitmap != null) Color.White else palette.text,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(18.dp))
                        Text("LOVE & POSITIVITY", color = (if (selectedBitmap != null) Color.White else palette.text).copy(alpha = .95f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(
                            signature.ifBlank { "Ta signature apparaîtra ici" },
                            color = (if (selectedBitmap != null) Color.White else palette.text).copy(alpha = .9f),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
            Text(
                if (isLoadingImage) "Chargement de l’image…" else if (selectedBitmap != null) "Photo personnelle sélectionnée · appuie sur l’icône pour la remplacer." else "L’image sera générée en ${format.width} × ${format.height} pixels.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    if (text.isBlank()) {
                        Toast.makeText(context, "Écris ou choisis d’abord un message.", Toast.LENGTH_SHORT).show()
                    } else if (signature.isBlank()) {
                        Toast.makeText(context, "Ajoute ta signature (20 caractères maximum).", Toast.LENGTH_SHORT).show()
                    } else {
                        isSharing = true
                        scope.launch {
                            try {
                                val imageFile = withContext(Dispatchers.IO) {
                                    val dir = File(context.cacheDir, "shared_status").apply { mkdirs() }
                                    File(dir, "love_status_${System.currentTimeMillis()}.png").also { file ->
                                        StatusImageRenderer.render(
                                            message = text.trim(),
                                            width = format.width,
                                            height = format.height,
                                            startColor = palette.start.toArgbCompat(),
                                            endColor = palette.end.toArgbCompat(),
                                            textColor = (if (selectedBitmap != null) Color.White else palette.text).toArgbCompat(),
                                            signature = signature.trim(),
                                            backgroundImage = selectedBitmap,
                                            output = file
                                        )
                                    }
                                }
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    clipData = ClipData.newUri(context.contentResolver, "Statut Love & Positivity", uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Partager mon statut"))
                            } catch (error: Exception) {
                                Toast.makeText(context, "Impossible de créer l’image : ${error.localizedMessage ?: "erreur inconnue"}", Toast.LENGTH_LONG).show()
                            } finally {
                                isSharing = false
                            }
                        }
                    }
                },
                enabled = !isSharing && !isLoadingImage && text.isNotBlank() && signature.isNotBlank(),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                if (isSharing) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Générer et partager l’image")
                }
            }
            Text(
                "Facebook, WhatsApp et les autres applications compatibles apparaîtront dans le menu de partage si elles sont installées. Tu gardes la validation finale avant publication.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
        }
    }
}

private fun Color.toArgbCompat(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt()
)


private fun decodePreviewBitmap(context: android.content.Context, uri: Uri): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > 1800 || bounds.outHeight / sample > 2400) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}
