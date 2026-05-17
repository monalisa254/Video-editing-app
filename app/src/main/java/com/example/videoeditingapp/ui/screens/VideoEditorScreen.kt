@file:OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)
package com.example.videoeditingapp.ui.screens

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.RgbAdjustment
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.videoeditingapp.utils.SubtitleItem
import com.example.videoeditingapp.utils.VideoExportManager
import com.example.videoeditingapp.utils.VoiceoverManager
import java.io.File

@Composable
fun VideoEditorScreen(videoUri: Uri, onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("Original") }
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedSpeed by remember { mutableStateOf(1.0f) }
    
    // Multi-clip & Subtitles State
    val videoClips = remember { mutableStateListOf(videoUri) }
    val subtitles = remember { mutableStateListOf<SubtitleItem>() }
    var useTransitions by remember { mutableStateOf(false) }

    val clipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { videoClips.add(it) } }

    // Recording State
    var isRecording by remember { mutableStateOf(false) }
    var voiceoverFile by remember { mutableStateOf<File?>(null) }
    val voiceoverManager = remember { VoiceoverManager(context) }
    
    // UI Tool State
    var activeTool by remember { mutableStateOf("None") }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            voiceoverManager.startRecording()
            isRecording = true
        } else {
            Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    val exportManager = remember { VideoExportManager(context) }
    
    if (isExporting) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = { },
            title = { Text("Exporting Video") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Processing clips, effects, and audio...")
                }
            }
        )
    }
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = ExoPlayer.REPEAT_MODE_ALL
            prepare()
        }
    }

    LaunchedEffect(selectedFilter, videoClips.size, selectedSpeed) {
        val effects = mutableListOf<Effect>()
        when (selectedFilter) {
            "Mono" -> effects.add(RgbAdjustment.Builder().setRedScale(0.3f).setGreenScale(0.59f).setBlueScale(0.11f).build())
            "Vivid" -> effects.add(Contrast(0.2f))
            "Warm" -> effects.add(RgbAdjustment.Builder().setRedScale(1.1f).setBlueScale(0.9f).build())
            "Cool" -> effects.add(RgbAdjustment.Builder().setRedScale(0.9f).setBlueScale(1.1f).build())
            "Vintage" -> effects.add(HslAdjustment.Builder().adjustSaturation(-0.5f).build())
        }
        
        exoPlayer.setMediaItems(videoClips.map { MediaItem.fromUri(it) })
        exoPlayer.setVideoEffects(effects)
        exoPlayer.setPlaybackSpeed(selectedSpeed)
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    if (showSubtitleDialog) {
        SubtitleAddDialog(
            onDismiss = { showSubtitleDialog = false },
            onAdd = { text, start, end ->
                subtitles.add(SubtitleItem(text, start, end))
                showSubtitleDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pro Video Suite") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
                },
                actions = {
                    Button(onClick = { 
                        isExporting = true
                        exportManager.exportVideo(
                            videoUri = videoClips[0], 
                            filterName = selectedFilter,
                            audioUri = selectedAudioUri,
                            voiceoverUri = voiceoverFile?.let { Uri.fromFile(it) },
                            speed = selectedSpeed,
                            additionalClips = videoClips.drop(1),
                            subtitles = subtitles.toList(),
                            useTransitions = useTransitions,
                            onFinished = { isExporting = false }
                        )
                    }) { Text("Export") }
                }
            )
        },
        bottomBar = {
            Column {
                ToolMenu(
                    activeTool = activeTool,
                    onFilterSelected = { selectedFilter = it },
                    onSpeedSelected = { selectedSpeed = it },
                    onVoiceoverToggle = {
                        if (isRecording) {
                            voiceoverFile = voiceoverManager.stopRecording()
                            isRecording = false
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    isRecording = isRecording,
                    onAddClip = { clipPicker.launch("video/*") },
                    videoClips = videoClips,
                    onAddSubtitle = { showSubtitleDialog = true },
                    subtitles = subtitles,
                    onToggleTransitions = { useTransitions = !useTransitions },
                    useTransitions = useTransitions
                )
                
                VideoEditorBottomBar(onToolSelect = { activeTool = if (activeTool == it) "None" else it })
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
                AndroidView(
                    factory = { PlayerView(it).apply { player = exoPlayer } },
                    modifier = Modifier.fillMaxSize()
                )
                
                // Show Current Subtitle Overlay
                val currentPos = exoPlayer.currentPosition
                val activeSub = subtitles.find { currentPos >= it.startTimeMs && currentPos <= it.endTimeMs }
                if (activeSub != null) {
                    Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp).background(Color.Black.copy(0.6f)).padding(8.dp)) {
                        Text(activeSub.text, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }
                }

                if (isRecording) {
                    Box(modifier = Modifier.align(Alignment.TopCenter).padding(16.dp).background(Color.Red, MaterialTheme.shapes.small).padding(8.dp)) {
                        Text("REC", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            
            TimelineView(videoClips)
        }
    }
}

@Composable
fun SubtitleAddDialog(onDismiss: () -> Unit, onAdd: (String, Long, Long) -> Unit) {
    var text by remember { mutableStateOf("") }
    var start by remember { mutableStateOf("0") }
    var end by remember { mutableStateOf("5000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Subtitle") },
        text = {
            Column {
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Caption Text") })
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start (ms)") }, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End (ms)") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = { onAdd(text, start.toLongOrNull() ?: 0, end.toLongOrNull() ?: 5000) }) { Text("Add") }
        }
    )
}

@Composable
fun ToolMenu(
    activeTool: String,
    onFilterSelected: (String) -> Unit,
    onSpeedSelected: (Float) -> Unit,
    onVoiceoverToggle: () -> Unit,
    isRecording: Boolean,
    onAddClip: () -> Unit,
    videoClips: List<Uri>,
    onAddSubtitle: () -> Unit,
    subtitles: List<SubtitleItem>,
    onToggleTransitions: () -> Unit,
    useTransitions: Boolean
) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        when (activeTool) {
            "Styles" -> FilterSelectionRow(onFilterSelected)
            "Speed" -> SpeedSelectorRow(onSpeedSelected)
            "Voice" -> VoiceoverControl(isRecording, onVoiceoverToggle)
            "Clips" -> MultiClipControl(onAddClip, videoClips)
            "Subs" -> SubtitleControl(onAddSubtitle, subtitles)
            "Trans" -> TransitionControl(useTransitions, onToggleTransitions)
        }
    }
}

@Composable
fun SubtitleControl(onAdd: () -> Unit, subs: List<SubtitleItem>) {
    Column(modifier = Modifier.padding(16.dp).heightIn(max = 200.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Captions", style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = onAdd) { Icon(Icons.Default.Add, null); Text("Add New") }
        }
        LazyColumn {
            items(subs) { sub ->
                Text("• ${sub.text} (${sub.startTimeMs}ms - ${sub.endTimeMs}ms)", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun TransitionControl(enabled: Boolean, onToggle: () -> Unit) {
    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Animated Cross-Fade Transitions", style = MaterialTheme.typography.bodyMedium)
        Switch(checked = enabled, onCheckedChange = { onToggle() })
    }
}

@Composable
fun MultiClipControl(onAdd: () -> Unit, clips: List<Uri>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Clips: ${clips.size}", style = MaterialTheme.typography.titleSmall)
            Button(onClick = onAdd) { Text("Add Clip") }
        }
    }
}

@Composable
fun VoiceoverControl(isRecording: Boolean, onToggle: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (isRecording) "Recording..." else "Voiceover", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(8.dp))
        IconButton(onClick = onToggle, modifier = Modifier.size(64.dp).background(if (isRecording) Color.Red else Color.Gray, MaterialTheme.shapes.extraLarge)) {
            Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, null, tint = Color.White)
        }
    }
}

@Composable
fun VideoEditorBottomBar(onToolSelect: (String) -> Unit) {
    BottomAppBar {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            EditorAction(Icons.Default.MovieFilter, "Clips") { onToolSelect("Clips") }
            EditorAction(Icons.Default.Transform, "Trans") { onToolSelect("Trans") }
            EditorAction(Icons.Default.ClosedCaption, "Subs") { onToolSelect("Subs") }
            EditorAction(Icons.Default.Filter, "Styles") { onToolSelect("Styles") }
            EditorAction(Icons.Default.Mic, "Voice") { onToolSelect("Voice") }
            EditorAction(Icons.Default.Speed, "Speed") { onToolSelect("Speed") }
        }
    }
}

@Composable
fun SpeedSelectorRow(onSpeedSelected: (Float) -> Unit) {
    val speeds = listOf(0.5f, 1.0f, 1.5f, 2.0f)
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        speeds.forEach { speed ->
            OutlinedButton(onClick = { onSpeedSelected(speed) }) { Text("${speed}x") }
        }
    }
}

@Composable
fun FilterSelectionRow(onFilterSelected: (String) -> Unit) {
    val filters = listOf("Original", "Vivid", "Mono", "Warm", "Cool")
    LazyRow(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
        items(filters) { filter ->
            Card(onClick = { onFilterSelected(filter) }, modifier = Modifier.padding(4.dp).size(60.dp)) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(filter, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun TimelineView(clips: List<Uri>) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().height(80.dp)) {
        LazyRow(contentPadding = PaddingValues(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            items(clips) { clip ->
                Box(modifier = Modifier.size(60.dp).background(Color.Gray, MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Movie, null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun EditorAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }.padding(4.dp)) {
        Icon(icon, label)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
