package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SafeRouteViewModel
import com.example.ui.theme.*

@Composable
fun SosScreen(viewModel: SafeRouteViewModel) {
    val sosActive by viewModel.sosActive.collectAsState()
    val sosCountdown by viewModel.sosCountdown.collectAsState()
    val sosAlertSent by viewModel.sosAlertSent.collectAsState()
    val sirenSimulated by viewModel.sirenSimulated.collectAsState()
    val contacts by viewModel.contacts.collectAsState()

    // Flashing background color when SOS goes off
    val infiniteTransition = rememberInfiniteTransition(label = "sos_bg")
    val flashProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flash_progress"
    )
    val alertBgColor = if (sosAlertSent) {
        lerp(ObsidianBg, Color(0xFF3E0A0A), flashProgress)
    } else {
        ObsidianBg
    }

    val sosButtonScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sos_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(alertBgColor)
            .testTag("sos_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Screen title
            Text(
                text = "EMERGENCY PANIC CENTER",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp),
                color = DangerRed
            )

            Text(
                text = "Instantly trigger high decibel alarms and sync real-time GPS locations to registered safety guardians.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            // Dynamic State Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SlateSurface.copy(alpha = 0.5f))
                    .border(1.dp, if (sosAlertSent) DangerRed else GlassBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (sosActive) DangerRed else SafeGreen)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (sosAlertSent) "ALERT DISPATCHED" else if (sosActive) "TRANSMITTING IN $sosCountdown SECONDS" else "COGNITIVE STANDBY",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sosAlertSent || sosActive) DangerRed else SafeGreen
                        )
                        Text(
                            text = if (sosAlertSent) "SMS transmitted with GPS Coordinates" else "Siren standby mode active.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // BIG RED PULSING SOS TRIGGER BUTTON
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(240.dp)
            ) {
                // Background radar glow rings
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .scale(if (sosActive) sosButtonScale else 1.0f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    DangerRed.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DangerRed,
                                    Color(0xFF880E4F)
                                )
                            )
                        )
                        .clickable {
                            if (sosActive) {
                                viewModel.cancelSos()
                            } else {
                                viewModel.startSosCountdown()
                            }
                        }
                        .testTag("panic_sos_action_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (sosActive) Icons.Default.Close else Icons.Default.Emergency,
                            contentDescription = "Trigger SOS",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (sosActive) "CANCEL" else "PANIC\nSOS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Interactive simulation toggles
            if (sosAlertSent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.toggleSiren() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sirenSimulated) DangerRed else SlateSurface,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = if (sirenSimulated) Icons.Default.VolumeUp else Icons.Default.VolumeMute, contentDescription = "Siren")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (sirenSimulated) "Mute Alarm" else "Siren Sound")
                    }

                    Button(
                        onClick = { viewModel.cancelSos() },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Done, contentDescription = "Safe")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "I Am Safe")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Simulated dispatch log
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(0.5.dp, DangerRed)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "Live Dispatch Logs:", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = DangerRed)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "✓ Broadcaster synced with cell tower.", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        Text(text = "✓ GPS Coordinates: Lat 28.4735, Lng 77.0821", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        Text(text = "✓ SOS alert sent to ${contacts.size} emergency contacts via virtual gateways.", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }
            } else {
                // If not triggered yet, show target contacts to notify
                Text(
                    text = "Guardians to Notify:",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    contacts.forEach { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SlateSurface.copy(alpha = 0.5f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = contact.name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text(text = contact.phone, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(WarningYellow.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "Active SMS Trigger", style = MaterialTheme.typography.labelSmall, color = WarningYellow, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom navbar
        }

        // Shared Glass Bottom Navbar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            GlassBottomBar(currentScreen = "sos", onNavigate = { viewModel.navigateTo(it) })
        }
    }
}
