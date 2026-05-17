@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.videoeditingapp.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.videoeditingapp.utils.UserManager
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onVideoSelected: (Uri) -> Unit, 
    onImageSelected: (Uri) -> Unit, 
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userManager = remember { UserManager(context) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Explore, null) },
                    label = { Text("Discover") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { /* Inbox placeholder */ },
                    icon = { Icon(Icons.Default.Chat, null) },
                    label = { Text("Inbox") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { /* Profile placeholder */ },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> MainEditTab(onVideoSelected, onImageSelected, onLogout)
                1 -> DiscoverTab()
            }
        }
    }
}

@Composable
fun MainEditTab(onVideoSelected: (Uri) -> Unit, onImageSelected: (Uri) -> Unit, onLogout: () -> Unit) {
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { onVideoSelected(it) } }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { onImageSelected(it) } }
    
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val userManager = remember { UserManager(context) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("VideoStudio Pro", fontWeight = FontWeight.Bold) },
            actions = {
                IconButton(onClick = { scope.launch { userManager.clearUser(); onLogout() } }) {
                    Icon(Icons.Default.Logout, null)
                }
            }
        )
        
        Column(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Create Your Masterpiece", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))
            
            LargeActionButton(icon = Icons.Default.Movie, title = "New Project", subtitle = "Edit videos with pro tools") {
                videoPicker.launch("video/*")
            }
            Spacer(modifier = Modifier.height(16.dp))
            LargeActionButton(icon = Icons.Default.Image, title = "Photo Editor", subtitle = "Filters, Stickers & Adjustments") {
                imagePicker.launch("image/*")
            }
        }
    }
}

@Composable
fun LargeActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(120.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun DiscoverTab() {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(10) { index ->
                Box(modifier = Modifier.fillParentMaxSize().background(Color.DarkGray)) {
                    TikTokVideoMock(index)
                }
            }
        }
        
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.Center) {
            Text("Following", color = Color.Gray, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(24.dp))
            Text("For You", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TikTokVideoMock(index: Int) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.7f)))))
        
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text("@creator_pro", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Amazing edit with #VideoStudioPro! 🔥 #tiktok #editing", color = Color.White, style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Original Sound - creator_pro", color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }
        
        Column(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            InteractionIcon(Icons.Default.Favorite, "12.5k")
            InteractionIcon(Icons.Default.Comment, "342")
            InteractionIcon(Icons.Default.Bookmark, "1.1k")
            InteractionIcon(Icons.Default.Share, "Share")
        }
    }
}

@Composable
fun InteractionIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
        IconButton(onClick = {}) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(32.dp)) }
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}
