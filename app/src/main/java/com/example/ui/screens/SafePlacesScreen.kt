package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SafeRouteViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafePlacesScreen(viewModel: SafeRouteViewModel) {
    val safePlaces by viewModel.safePlaces.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Police Station", "24/7 Store", "Hospital")

    val filteredPlaces = safePlaces.filter { place ->
        (selectedCategory == "All" || place.category == selectedCategory) &&
        (place.name.contains(searchQuery, ignoreCase = true) || place.address.contains(searchQuery, ignoreCase = true))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("safe_places_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Title
            Text(
                text = "NEON SAFE SPOT DIRECTORY",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp),
                color = SafeGreen
            )

            Text(
                text = "Locate 24/7 community safety hubs, police kiosks, and verified late-night stores within walking range.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search safe spots, landmarks, streets...", color = TextSecondary) },
                textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SafeGreen,
                    unfocusedBorderColor = GlassBorder,
                    focusedLabelColor = SafeGreen,
                    cursorColor = SafeGreen
                ),
                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = SafeGreen) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Horizontal Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (isSelected) SafeGreen.copy(alpha = 0.2f) else SlateSurface.copy(alpha = 0.5f))
                            .border(1.dp, if (isSelected) SafeGreen else GlassBorder, RoundedCornerShape(100.dp))
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) SafeGreen else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Safe Places List
            if (filteredPlaces.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.HelpOutline, "No spots", tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Text(text = "No verified safe spots matched your filters.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredPlaces) { place ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("safe_place_${place.id}"),
                            colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, GlassBorder),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(SafeGreen.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when(place.category) {
                                                    "Police Station" -> Icons.Default.LocalPolice
                                                    "Hospital" -> Icons.Default.LocalHospital
                                                    else -> Icons.Default.Store
                                                },
                                                contentDescription = place.category,
                                                tint = SafeGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column {
                                            Text(
                                                text = place.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = place.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(SafeGreen.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${place.safetyScore}% Safe",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SafeGreen,
                                            fontSize = 9.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = place.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )

                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.DirectionsWalk, "Distance", tint = NeonBlue, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = place.distance, style = MaterialTheme.typography.labelSmall, color = NeonBlue)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Divider(color = GlassBorder)

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Action 1: Call Helpline
                                    Button(
                                        onClick = { /* simulated dialer action */ },
                                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurface, contentColor = TextPrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(0.5.dp, GlassBorder)
                                    ) {
                                        Icon(imageVector = Icons.Default.Call, contentDescription = "Dialer", tint = TextPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Call Spot", fontSize = 12.sp)
                                    }

                                    // Action 2: Navigate There (Sets Destination)
                                    Button(
                                        onClick = {
                                            viewModel.updateRouteCoordinates(viewModel.origin.value, place.name)
                                            viewModel.navigateTo("live_map")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen, contentColor = ObsidianBg),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Navigation, contentDescription = "Navigate", tint = ObsidianBg, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Lock & Go", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shared Glass Bottom Navbar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            GlassBottomBar(currentScreen = "safe_places", onNavigate = { viewModel.navigateTo(it) })
        }
    }
}
