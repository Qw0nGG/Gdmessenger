package com.gdmessenger.alpha

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.gdmessenger.alpha.data.GifApi
import com.gdmessenger.alpha.data.GifItem
import com.gdmessenger.alpha.data.GifProvider
import com.gdmessenger.alpha.data.MessageEncryption
import kotlinx.coroutines.launch

@Composable
private fun rememberDirectGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components { add(GifDecoder.Factory()) }
            // KLIPY requires the app to load media URLs directly and not retain copies.
            .memoryCachePolicy(CachePolicy.DISABLED)
            .diskCachePolicy(CachePolicy.DISABLED)
            .build()
    }
}

@Composable
internal fun GifPickerDialog(
    giphyKey: String,
    klipyKey: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loader = rememberDirectGifImageLoader()
    var provider by remember { mutableStateOf(GifProvider.GIPHY) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<GifItem>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun loadResults() {
        scope.launch {
            loading = true
            error = null
            try {
                results = GifApi.search(provider, query.trim(), giphyKey, klipyKey)
                if (results.isEmpty()) error = tr("Ничего не найдено.", "No GIFs found.")
            } catch (e: Exception) {
                results = emptyList()
                error = e.message ?: tr("Не удалось загрузить GIF.", "Could not load GIFs.")
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(provider, giphyKey, klipyKey) { loadResults() }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxSize(0.94f),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("GIF-поиск", "GIF picker"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onDismiss) { Text(tr("Закрыть", "Close")) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { provider = GifProvider.GIPHY }, modifier = Modifier.weight(1f)) {
                        Text(if (provider == GifProvider.GIPHY) "✓ GIPHY" else "GIPHY")
                    }
                    OutlinedButton(onClick = { provider = GifProvider.KLIPY }, modifier = Modifier.weight(1f)) {
                        Text(if (provider == GifProvider.KLIPY) "✓ KLIPY" else "KLIPY")
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(if (provider == GifProvider.KLIPY) "Search KLIPY" else tr("Поиск GIF…", "Search GIFs…"))
                    },
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { loadResults() }, enabled = !loading) { Text(tr("Искать", "Search")) }
                }
                when (provider) {
                    GifProvider.GIPHY -> Text("Powered by GIPHY", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f), fontSize = 10.sp)
                    GifProvider.KLIPY -> Text("Powered by KLIPY", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f), fontSize = 10.sp)
                }
                if (loading) Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                else if (results.isNotEmpty()) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(results, key = { it.token }) { gif ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onPick(gif.token) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Column {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context).data(gif.previewUrl).crossfade(false).build(),
                                        imageLoader = loader,
                                        contentDescription = gif.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(116.dp),
                                    )
                                    Text(gif.title.ifBlank { gif.provider.name }, modifier = Modifier.padding(7.dp), maxLines = 1, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                } else {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(error ?: tr("Введи запрос или выбери провайдера.", "Enter a search or choose a provider."), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

private val gifTokenPattern = Regex("(?<![A-Za-z0-9])(?:gp_[A-Za-z0-9]+|kl_[A-Za-z0-9_-]+)(?![A-Za-z0-9])")

@Composable
internal fun GdMessageContent(value: String, giphyKey: String, klipyKey: String) {
    val matches = remember(value) { gifTokenPattern.findAll(value).toList() }
    if (matches.isEmpty()) {
        GdMessageText(value)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        var cursor = 0
        matches.forEach { match ->
            val preceding = value.substring(cursor, match.range.first).trim()
            if (preceding.isNotEmpty()) GdMessageText(preceding)
            GifMessagePreview(match.value, giphyKey, klipyKey)
            cursor = match.range.last + 1
        }
        val trailing = value.substring(cursor).trim()
        if (trailing.isNotEmpty()) GdMessageText(trailing)
    }
}

@Composable
private fun GifMessagePreview(token: String, giphyKey: String, klipyKey: String) {
    val context = LocalContext.current
    val loader = rememberDirectGifImageLoader()
    var mediaUrl by remember(token, giphyKey, klipyKey) { mutableStateOf<String?>(null) }
    var failed by remember(token, giphyKey, klipyKey) { mutableStateOf(false) }
    LaunchedEffect(token, giphyKey, klipyKey) {
        mediaUrl = runCatching { GifApi.resolve(token, giphyKey, klipyKey) }.getOrNull()
        failed = mediaUrl.isNullOrBlank()
    }
    if (mediaUrl != null) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(mediaUrl).crossfade(false).build(),
                imageLoader = loader,
                contentDescription = "GIF",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(10.dp)),
            )
            Text(if (token.startsWith("gp_")) "Powered by GIPHY" else "Powered by KLIPY", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f), fontSize = 9.sp)
        }
    } else if (failed) {
        Text(tr("GIF недоступен на этом устройстве.", "GIF is unavailable on this device."), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f), fontSize = 11.sp)
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Text("GIF…", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f), fontSize = 11.sp)
        }
    }
}

internal fun decodedMessageText(raw: String): String = MessageEncryption.decryptOrOriginal(raw)
