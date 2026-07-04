package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SafeRouteViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SafeRouteViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Threshold variables
    var minLightingThreshold by remember { mutableStateOf(70f) }
    var preferCctvCoverage by remember { mutableStateOf(true) }
    var avoidIsolatedAlleys by remember { mutableStateOf(true) }
    var selectModelType by remember { mutableStateOf("Gemini 1.5 Flash") }
    var debugModeActive by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("settings_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Title
            Text(
                text = "SYSTEM SETTINGS & CONTROLS",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp),
                color = SafeGreen
            )

            Text(
                text = "Tailor cognitive route evaluation algorithms, secure key bindings, and trigger testing drills.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )

            // 1. Safe Routing Preference Sliders
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, GlassBorder),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, "Algorithm settings", tint = SafeGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Safety Engine Sensitivity", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Lighting threshold slider
                    Text(text = "Minimum Lighting Score: ${minLightingThreshold.toInt()}%", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text(text = "Alleys with lighting index below this value will be marked unlit.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Slider(
                        value = minLightingThreshold,
                        onValueChange = { minLightingThreshold = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = SafeGreen,
                            activeTrackColor = SafeGreen,
                            inactiveTrackColor = GlassBorder
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Prefer CCTV switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "CCTV Verified Streets Only", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text(text = "Reroute through corridors monitored by live cameras.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = preferCctvCoverage,
                            onCheckedChange = { preferCctvCoverage = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SafeGreen,
                                checkedTrackColor = SafeGreen.copy(alpha = 0.5f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Avoid isolated shortcuts switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Forbid Remote Shortcuts", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text(text = "Never recommend unvetted alleyways to shave off walk time.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = avoidIsolatedAlleys,
                            onCheckedChange = { avoidIsolatedAlleys = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SafeGreen,
                                checkedTrackColor = SafeGreen.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Gemini Model Choice Settings
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, GlassBorder),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, "AI Model settings", tint = NeonBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Gemini LLM Bindings", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Model Blueprint:", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Gemini 1.5 Flash", "Gemini 2.5 Flash").forEach { model ->
                            val isSelected = selectModelType == model
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) NeonBlue.copy(alpha = 0.2f) else ObsidianBg.copy(alpha = 0.5f))
                                    .border(1.dp, if (isSelected) NeonBlue else GlassBorder, RoundedCornerShape(10.dp))
                                    .clickable { selectModelType = model }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = model, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) NeonBlue else TextSecondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = "API Key Injected from Google AI Studio Secrets Panel (.env environment variables binding: GEMINI_API_KEY). Ensure key is configured in Secrets panel for real-time risk assessment.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Security Test Drill (High interactive simulator)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, GlassBorder),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CellTower, "Vigilance drills", tint = WarningYellow, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Interactive Threat Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Simulate mock real-time broadcasts to test the applet's push and telemetry alerts.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            Toast.makeText(context, "THREAT DRILL: Sudden crowd congestion detected at Cyber Hub Main Boulevard!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurface, contentColor = WarningYellow),
                        border = BorderStroke(1.dp, WarningYellow),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("test_drill_button")
                    ) {
                        Icon(imageVector = Icons.Default.Campaign, contentDescription = "Siren Broadcast", tint = WarningYellow)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Launch Mock Threat Drill")
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp)) // Padding for bottom navbar
        }

        // Shared Glass Bottom Navbar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            GlassBottomBar(currentScreen = "settings", onNavigate = { viewModel.navigateTo(it) })
        }
    }
}
