package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SafeRouteViewModel
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: SafeRouteViewModel) {
    val currentName by viewModel.userName.collectAsState()
    var nameInput by remember { mutableStateOf(currentName) }
    var emergencyContactName by remember { mutableStateOf("") }
    var emergencyContactPhone by remember { mutableStateOf("") }
    var emergencyRelation by remember { mutableStateOf("Family") }

    val contacts by viewModel.contacts.collectAsState()
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("login_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            // Subtitle header
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Security Config",
                tint = SafeGreen,
                modifier = Modifier.size(56.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Identity & Vigilance Profile",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )

            Text(
                text = "Setup your credentials and active safe-triggers below.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
            )

            // 1. Personal Identity Card (Glassmorphic)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(SlateSurface.copy(alpha = 0.7f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Icon",
                            tint = SafeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Primary User Name",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = { Text("Enter your name", color = TextSecondary) },
                        textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafeGreen,
                            unfocusedBorderColor = GlassBorder,
                            focusedLabelColor = SafeGreen,
                            cursorColor = SafeGreen
                        ),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Emergency SOS Contacts Setup Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(SlateSurface.copy(alpha = 0.7f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PhoneEnabled,
                                contentDescription = "Emergency contacts",
                                tint = WarningYellow,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Emergency Contacts",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "${contacts.size} Registered",
                            style = MaterialTheme.typography.labelSmall,
                            color = SafeGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Contacts List
                    contacts.forEach { contact ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = ObsidianBg.copy(alpha = 0.4f)),
                            border = BorderStroke(0.5.dp, GlassBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = contact.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                    Text(text = "${contact.phone} (${contact.relation})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                IconButton(
                                    onClick = { viewModel.removeContact(contact) },
                                    modifier = Modifier.testTag("remove_contact_${contact.name.hashCode()}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove contact",
                                        tint = Color.Red.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = GlassBorder)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Add Safe-Vigilance Contact",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = emergencyContactName,
                        onValueChange = { emergencyContactName = it },
                        placeholder = { Text("Contact Name", color = TextSecondary) },
                        textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafeGreen,
                            unfocusedBorderColor = GlassBorder,
                            focusedLabelColor = SafeGreen,
                            cursorColor = SafeGreen
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = emergencyContactPhone,
                        onValueChange = { emergencyContactPhone = it },
                        placeholder = { Text("Phone Number", color = TextSecondary) },
                        textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafeGreen,
                            unfocusedBorderColor = GlassBorder,
                            focusedLabelColor = SafeGreen,
                            cursorColor = SafeGreen
                        ),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Relation:", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Row {
                            listOf("Family", "Friend", "Authority").forEach { relation ->
                                FilterChip(
                                    selected = emergencyRelation == relation,
                                    onClick = { emergencyRelation = relation },
                                    label = { Text(relation) },
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            if (emergencyContactName.isNotBlank() && emergencyContactPhone.isNotBlank()) {
                                viewModel.addContact(emergencyContactName, emergencyContactPhone, emergencyRelation)
                                emergencyContactName = ""
                                emergencyContactPhone = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurface, contentColor = WarningYellow),
                        border = BorderStroke(1.dp, WarningYellow),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("add_contact_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Icon", tint = WarningYellow)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Link Guard Contact")
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Save and Enter Main App Action
            Button(
                onClick = {
                    if (nameInput.isNotBlank()) {
                        viewModel.updateUserName(nameInput)
                    }
                    viewModel.navigateTo("home")
                },
                colors = ButtonDefaults.buttonColors(containerColor = SafeGreen, contentColor = ObsidianBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_and_navigate_home")
            ) {
                Text(
                    text = "Unlock Safe Navigation Dashboard",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
