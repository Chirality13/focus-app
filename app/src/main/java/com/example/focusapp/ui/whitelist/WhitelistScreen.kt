package com.example.focusapp.ui.whitelist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusapp.data.AppInfo
import com.example.focusapp.theme.*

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

    SpatialBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            // Spatial Glass Header + Search Pill
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SpatialGlassModule(
                        modifier = Modifier.size(42.dp),
                        cornerRadius = 50.dp
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = GlassOnBackground
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        AuroraTitle(
                            title = "Allowed Apps",
                            fontSize = 24.sp,
                            glowWidth = 170.dp
                        )
                        Text(
                            "${whitelistedApps.size} app${if (whitelistedApps.size != 1) "s" else ""} allowed during session",
                            fontSize = 13.sp,
                            color = GlassOnBackground.copy(alpha = 0.65f)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Spatial Glass Search Pill
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search apps...", color = GlassOnBackground.copy(alpha = 0.45f)) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassOnBackground.copy(alpha = 0.7f)) },
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan.copy(alpha = 0.55f),
                        unfocusedBorderColor = Color(0x2EFFFFFF),
                        focusedContainerColor = Color(0x16FFFFFF),
                        unfocusedContainerColor = Color(0x12FFFFFF),
                        cursorColor = GlassPrimary,
                        focusedTextColor = GlassOnBackground,
                        unfocusedTextColor = GlassOnBackground
                    ),
                    singleLine = true
                )
            }

            // Spatial Glass Info Banner
            if (whitelistedApps.isEmpty()) {
                SpatialGlassModule(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    cornerRadius = 16.dp
                ) {
                    Text(
                        "All apps are blocked. Toggle any app below to allow it during your session.",
                        modifier = Modifier.padding(14.dp),
                        fontSize = 13.sp,
                        color = GlassOnBackground.copy(alpha = 0.75f)
                    )
                }
            }

            // Apps list
            if (installedApps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading apps...", color = GlassOnBackground.copy(alpha = 0.6f), fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
    SpatialGlassModule(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        tintColor = if (isWhitelisted) AuroraCyan else null,
        borderHighlight = if (isWhitelisted) AuroraCyan else null
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x18FFFFFF))
                    .border(1.dp, Color(0x2AFFFFFF), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.appName.firstOrNull()?.uppercase() ?: "?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isWhitelisted) AuroraCyan else GlassOnBackground
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    fontSize = 15.sp,
                    color = GlassOnBackground,
                    fontWeight = if (isWhitelisted) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(
                    text = app.packageName,
                    fontSize = 12.sp,
                    color = GlassOnBackground.copy(alpha = 0.55f),
                    maxLines = 1
                )
            }

            Switch(
                checked = isWhitelisted,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = GlassOnPrimary,
                    checkedTrackColor = GlassPrimary,
                    uncheckedThumbColor = GlassOnSurface,
                    uncheckedTrackColor = Color(0x24FFFFFF)
                )
            )
        }
    }
}
