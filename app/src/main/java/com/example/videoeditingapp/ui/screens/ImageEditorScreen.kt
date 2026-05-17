package com.example.videoeditingapp.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageEditorScreen(imageUri: Uri, onBack: () -> Unit) {
    var showFilters by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("Original") }
    
    var brightness by remember { mutableStateOf(1f) }
    var showAdjustments by remember { mutableStateOf(false) }
    
    var showStickers by remember { mutableStateOf(false) }
    var selectedSticker by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Image Editor") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(onClick = { /* Save Logic */ }) {
                        Text("Save")
                    }
                }
            )
        },
        bottomBar = {
            Column {
                if (showFilters) {
                    ImageFilterSelectionRow(onFilterSelected = {
                        selectedFilter = it
                        showFilters = false
                    })
                }
                if (showAdjustments) {
                    AdjustmentSlider(
                        label = "Brightness",
                        value = brightness,
                        onValueChange = { brightness = it }
                    )
                }
                if (showStickers) {
                    StickerSelectionRow(onStickerSelected = {
                        selectedSticker = it
                        showStickers = false
                    })
                }
                ImageEditorBottomBar(
                    onToggleFilters = { 
                        showFilters = !showFilters
                        showAdjustments = false
                        showStickers = false
                    },
                    onToggleAdjust = {
                        showAdjustments = !showAdjustments
                        showFilters = false
                        showStickers = false
                    },
                    onToggleStickers = {
                        showStickers = !showStickers
                        showFilters = false
                        showAdjustments = false
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.DarkGray)) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                
                // Simulated Overlay UI
                Column(modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
                    if (selectedFilter != "Original") {
                        Badge(containerColor = Color.Black.copy(0.6f)) {
                            Text("Filter: $selectedFilter", color = Color.White)
                        }
                    }
                    if (brightness != 1f) {
                        Badge(containerColor = Color.Black.copy(0.6f)) {
                            Text("Brightness: ${"%.1f".format(brightness)}", color = Color.White)
                        }
                    }
                }

                if (selectedSticker != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clickable { selectedSticker = null } // Click to remove
                    ) {
                        Text(
                            text = selectedSticker!!,
                            style = MaterialTheme.typography.displayLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdjustmentSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = 0.5f..1.5f
            )
        }
    }
}

@Composable
fun StickerSelectionRow(onStickerSelected: (String) -> Unit) {
    val stickers = listOf("❤️", "🔥", "😂", "✨", "😎", "👑", "🎬", "🎵")
    Surface(
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        LazyRow(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(stickers) { sticker ->
                Text(
                    text = sticker,
                    modifier = Modifier
                        .clickable { onStickerSelected(sticker) }
                        .padding(8.dp),
                    style = MaterialTheme.typography.displaySmall
                )
            }
        }
    }
}

@Composable
fun ImageFilterSelectionRow(onFilterSelected: (String) -> Unit) {
    val filters = listOf("Original", "B&W", "Warm", "Cool", "Lomo", "Sketch")
    Surface(
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        LazyRow(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filters) { filter ->
                Card(
                    onClick = { onFilterSelected(filter) },
                    modifier = Modifier.size(70.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(filter, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ImageEditorBottomBar(onToggleFilters: () -> Unit, onToggleAdjust: () -> Unit, onToggleStickers: () -> Unit) {
    BottomAppBar {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ImageEditorAction(Icons.Default.Crop, "Crop", {})
            ImageEditorAction(Icons.Default.Filter, "Filters", onToggleFilters)
            ImageEditorAction(Icons.Default.AutoFixHigh, "Adjust", onToggleAdjust)
            ImageEditorAction(Icons.Default.TextFields, "Text", {})
            ImageEditorAction(Icons.Default.AddPhotoAlternate, "Stickers", onToggleStickers)
        }
    }
}

@Composable
fun ImageEditorAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.height(56.dp).width(64.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
