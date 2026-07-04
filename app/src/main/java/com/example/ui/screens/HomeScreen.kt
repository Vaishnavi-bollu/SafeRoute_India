package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SafeRouteViewModel
import com.example.ui.theme.*

@Composable
fun HomeScreen(viewModel: SafeRouteViewModel) {
    val userName by viewModel.userName.collectAsState()
    val geminiAdvice by viewModel.geminiAdvice.collectAsState()
    val geminiScore by viewModel.geminiSafetyScore.collectAsState()
    val geminiStatus by viewModel.geminiStatus.collectAsState()
    val origin by viewModel.origin.collectAsState()
    val destination by viewModel.destination.collectAsState()

    var startInput by remember { mutableStateOf(origin) }
    var destInput by remember { mutableStateOf(destination) }

    val scrollState = rememberScrollState()

    // Breathing pulse for emergency SOS container
    val infiniteTransition = rememberInfiniteTransition(label = "sos_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("home_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // 1. Dashboard Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello, $userName",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SafeGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SafeRoute Guard Active",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = SafeGreen
                        )
                    }
                }

                // Header Profile Shield Accent
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateSurface)
                        .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                        .clickable { viewModel.navigateTo("login") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Shield Guard",
                        tint = SafeGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. High-Priority SOS Panic Card (Glowing Pulsing red)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(pulseScale)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                DangerRed.copy(alpha = 0.85f),
                                Color(0xFFB71C1C)
                            )
                        )
                    )
                    .clickable { viewModel.navigateTo("sos") }
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CRITICAL SOS PANIC",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Tap to transmit GPS & sound emergency alarm",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Emergency,
                            contentDescription = "Panic Trigger",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. AI Safety Advisor Widget (Integrates actual Gemini feedback)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(SlateSurface.copy(alpha = 0.75f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(NeonBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = "AI Brain",
                                    tint = NeonBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Gemini Route Advisor",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }

                        // Safety Score Bubble
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    if (geminiScore >= 80) SafeGreen.copy(alpha = 0.15f)
                                    else DangerRed.copy(alpha = 0.15f)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$geminiScore% Safe",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (geminiScore >= 80) SafeGreen else DangerRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Current Path: $origin to $destination",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = geminiAdvice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 20.sp
                    )

                    if (geminiStatus == "Loading") {
                        LinearProgressIndicator(
                            color = NeonBlue,
                            trackColor = GlassBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                                .height(2.dp)
                        )
                    } else if (geminiStatus == "Success") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = "Verified",
                                tint = SafeGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI Risk Analysis Synced",
                                style = MaterialTheme.typography.labelSmall,
                                color = SafeGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Secure Router Navigation Input Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(SlateSurface.copy(alpha = 0.5f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = "Routing",
                            tint = SafeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Set Navigation Route",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = startInput,
                        onValueChange = { startInput = it },
                        label = { Text("Origin", color = TextSecondary) },
                        textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafeGreen,
                            unfocusedBorderColor = GlassBorder,
                            focusedLabelColor = SafeGreen,
                            cursorColor = SafeGreen
                        ),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.MyLocation, "My Location", tint = SafeGreen) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = destInput,
                        onValueChange = { destInput = it },
                        label = { Text("Destination", color = TextSecondary) },
                        textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafeGreen,
                            unfocusedBorderColor = GlassBorder,
                            focusedLabelColor = SafeGreen,
                            cursorColor = SafeGreen
                        ),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Place, "Destination", tint = DangerRed) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (startInput.isNotBlank() && destInput.isNotBlank()) {
                                viewModel.updateRouteCoordinates(startInput, destInput)
                                viewModel.navigateTo("live_map")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("search_routes_button")
                    ) {
                        Text(
                            text = "Calculate Safe Routes",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 5. Popular Event / Danger Hotspot Shortcuts
            Text(
                text = "Rapid Danger Alerts Nearby",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Shortcut 1: Lighting issues
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SlateSurface.copy(alpha = 0.5f))
                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                        .clickable {
                            viewModel.updateRouteCoordinates("Sushant Lok Alley", "MG Road Metro")
                            viewModel.navigateTo("live_map")
                        }
                        .padding(14.dp)
                ) {
                    Column {
                        Icon(Icons.Default.Lightbulb, "Lighting issue", tint = WarningYellow, modifier = Modifier.size(24.dp))
                        Text(text = "Dark Alley bypass", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
                        Text(text = "Sushant Lok 2.1km", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }

                // Shortcut 2: Crowded Tech Festival
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SlateSurface.copy(alpha = 0.5f))
                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                        .clickable {
                            viewModel.updateRouteCoordinates("Gurugram Stadium", "Main Mall")
                            viewModel.navigateTo("live_map")
                        }
                        .padding(14.dp)
                ) {
                    Column {
                        Icon(Icons.Default.Groups, "Festival crowds", tint = SafeGreen, modifier = Modifier.size(24.dp))
                        Text(text = "Crowd Hotspots", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
                        Text(text = "Stadium Event 1.4km", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(60.dp)) // Padding for bottom navbar
        }

        // Shared Glass Bottom Navbar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            GlassBottomBar(currentScreen = "home", onNavigate = { viewModel.navigateTo(it) })
        }
    }
}

@Composable
fun GlassBottomBar(currentScreen: String, onNavigate: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(SlateSurface.copy(alpha = 0.85f))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarItem(
                icon = Icons.Default.Dashboard,
                label = "Home",
                isSelected = currentScreen == "home",
                onClick = { onNavigate("home") }
            )
            BottomBarItem(
                icon = Icons.Default.Map,
                label = "Safety Map",
                isSelected = currentScreen == "live_map",
                onClick = { onNavigate("live_map") }
            )
            BottomBarItem(
                icon = Icons.Default.EmergencyShare,
                label = "SOS Panic",
                isSelected = currentScreen == "sos",
                onClick = { onNavigate("sos") }
            )
            BottomBarItem(
                icon = Icons.Default.VerifiedUser,
                label = "Safe Havens",
                isSelected = currentScreen == "safe_places",
                onClick = { onNavigate("safe_places") }
            )
            BottomBarItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isSelected = currentScreen == "settings",
                onClick = { onNavigate("settings") }
            )
        }
    }
}

@Composable
fun RowScope.BottomBarItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable { onClick() }
            .testTag("nav_item_${label.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) SafeGreen else TextSecondary,
                modifier = Modifier.size(if (isSelected) 24.dp else 22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (isSelected) SafeGreen else TextSecondary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
