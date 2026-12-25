package com.telephotos.app.ui.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.telephotos.app.data.local.AppDatabase
import com.telephotos.app.data.local.MediaEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    onMediaClick: (Long) -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val viewModel: GalleryViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return GalleryViewModel(db) as T
        }
    })
    
    val mediaItems by viewModel.mediaItems.collectAsState()
    val dateFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    
    val groupedItems = remember(mediaItems) {
        mediaItems.groupBy { dateFormat.format(Date(it.timestamp)) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TelePhotos") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        if (mediaItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text("No photos yet. Upload from Settings!", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                groupedItems.forEach { (month, items) ->
                    item(span = { GridItemSpan(3) }) {
                        Text(
                            text = month,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    items(items) { media ->
                        GalleryThumbnail(media = media, onClick = { onMediaClick(media.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun GridItemSpan(maxCurrentLineSpan: Int): androidx.compose.foundation.lazy.grid.GridItemSpan {
    return androidx.compose.foundation.lazy.grid.GridItemSpan(maxCurrentLineSpan)
}

@Composable
private fun GalleryThumbnail(media: MediaEntity, onClick: () -> Unit) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(media.localUri ?: media.thumbFileId)
            .crossfade(true)
            .build(),
        contentDescription = media.fileName,
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        contentScale = ContentScale.Crop
    )
}
