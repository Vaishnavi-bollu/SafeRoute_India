package com.example.data

import androidx.compose.ui.graphics.Color

data class SafePlace(
    val id: String,
    val name: String,
    val category: String, // "Police Station", "24/7 Store", "Hospital", "Safe Haven Shop"
    val address: String,
    val distance: String,
    val safetyScore: Int,
    val phone: String,
    val isVerified: Boolean = true,
    val latOffset: Float, // Relative map coordinate offset
    val lngOffset: Float
)

data class DangerReport(
    val id: String,
    val title: String,
    val description: String,
    val timeAgo: String,
    val severity: String, // "High", "Medium", "Low"
    val location: String,
    val votes: Int,
    val latOffset: Float,
    val lngOffset: Float
)

data class RouteOption(
    val id: String,
    val name: String,
    val duration: String,
    val distance: String,
    val safetyScore: Int,
    val lightingScore: Int,
    val crowdScore: Int, // Low is safe, high might be too crowded or isolated depending on context
    val cctvCoverage: Int,
    val color: Color,
    val steps: List<RouteStep>,
    val description: String,
    val isRecommended: Boolean
)

data class RouteStep(
    val instruction: String,
    val safetyStatus: String, // "Highly Safe", "Moderate", "Isolated"
    val safetyColor: Color,
    val distance: String
)

data class EmergencyContact(
    val name: String,
    val phone: String,
    val relation: String
)
