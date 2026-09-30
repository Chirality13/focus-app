package com.example.focusapp.ui.whitelist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.focusapp.data.AppInfo
import com.example.focusapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhitelistScreen(
    installedApps: List<AppInfo>,
    whitelistedApps: Set<String>,
    onToggleApp: (String) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.appName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(FocusBackground, Color(0xFF0A0A20)))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Surface(
                color = FocusSurface,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = FocusOnBackground
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Allowed Apps",
                                style = MaterialTheme.typography.titleLarge,
                                color = FocusOnBackground,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${whitelistedApps.size} app${if (whitelistedApps.size != 1) "s" else ""} allowed during session",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FocusOnSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Search field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search apps...", color = FocusOnSurface.copy(alpha = 0.5f)) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = FocusPrimary) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FocusPrimary,
                            unfocusedBorderColor = FocusSurfaceVariant,
                            focusedContainerColor = FocusSurfaceVariant,
                            unfocusedContainerColor = FocusSurfaceVariant,
                            cursorColor = FocusPrimary,
                            focusedTextColor = FocusOnBackground,
                            unfocusedTextColor = FocusOnBackground
                        ),
                        singleLine = true
                    )
                }
            }

            // Info banner
            if (whitelistedApps.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = FocusPrimary.copy(alpha = 0.1f)
                ) {
                    Text(
                        "ℹ️  All apps are blocked. Toggle any app below to allow it during your session.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = FocusPrimaryVariant
                    )
                }
            }

            // Apps list
            if (installedApps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⏳", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Loading apps...", color = FocusOnSurface)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        AppWhitelistRow(
                            app = app,
                            isWhitelisted = whitelistedApps.contains(app.packageName),
                            onToggle = { onToggleApp(app.packageName) }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AppWhitelistRow(
    app: AppInfo,
    isWhitelisted: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isWhitelisted) FocusPrimary.copy(alpha = 0.12f) else FocusSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(FocusSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.appName.firstOrNull()?.uppercase() ?: "?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FocusPrimary
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = FocusOnBackground,
                    fontWeight = if (isWhitelisted) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FocusOnSurface.copy(alpha = 0.6f),
                    maxLines = 1
                )
            }

            Switch(
                checked = isWhitelisted,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = FocusOnPrimary,
                    checkedTrackColor = FocusPrimary,
                    uncheckedThumbColor = FocusOnSurface,
                    uncheckedTrackColor = FocusSurfaceVariant
                )
            )
        }
    }
}
