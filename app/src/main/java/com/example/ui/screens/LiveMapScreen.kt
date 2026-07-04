package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DangerReport
import com.example.data.SafePlace
import com.example.ui.SafeRouteViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveMapScreen(viewModel: SafeRouteViewModel) {
    val origin by viewModel.origin.collectAsState()
    val destination by viewModel.destination.collectAsState()
    val routeOptions by viewModel.routeOptions.collectAsState()
    val selectedRoute by viewModel.selectedRoute.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val safePlaces by viewModel.safePlaces.collectAsState()

    // Map filters
    val showHeatmap by viewModel.showHeatmap.collectAsState()
    val showLighting by viewModel.showLighting.collectAsState()
    val showCctv by viewModel.showCctv.collectAsState()
    val showSafeSpots by viewModel.showSafeSpots.collectAsState()

    // Dialog State
    var showReportDialog by remember { mutableStateOf(false) }
    var reportTitle by remember { mutableStateOf("") }
    var reportDesc by remember { mutableStateOf("") }
    var reportSeverity by remember { mutableStateOf("Medium") }
    var reportLocation by remember { mutableStateOf("") }

    // Interactive Zoom Levels
    var targetZoomLevel by remember { mutableStateOf(1.0f) }
    val zoomLevel by animateFloatAsState(
        targetValue = targetZoomLevel,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "zoom"
    )

    // Animated Map offsets for centering and dragging
    var targetDragOffset by remember { mutableStateOf(Offset(0f, 0f)) }
    val mapDragOffset by animateOffsetAsState(
        targetValue = targetDragOffset,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "drag"
    )

    // Simulated GPS Trip Progress
    var userRouteProgress by remember { mutableStateOf(0.15f) }
    var isSimulatingGps by remember { mutableStateOf(false) }

    // Run simulated GPS progression in background when active
    LaunchedEffect(isSimulatingGps) {
        if (isSimulatingGps) {
            while (isSimulatingGps) {
                delay(150)
                userRouteProgress = (userRouteProgress + 0.006f)
                if (userRouteProgress > 1.0f) {
                    userRouteProgress = 0.0f
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("live_map_screen_root")
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        
        // Dynamically compute layout centers based on Drag offsets and spring-driven zoom
        val xCenter = widthPx / 2f + mapDragOffset.x
        val yCenter = heightPx / 2f + mapDragOffset.y

        // Compute route points
        val boulevardPoints = remember {
            listOf(
                Offset(-300f, -200f),
                Offset(-100f, -150f),
                Offset(200f, 100f),
                Offset(350f, 320f)
            )
        }

        val alleyPoints = remember {
            listOf(
                Offset(-300f, -200f),
                Offset(-250f, 50f),
                Offset(50f, 120f),
                Offset(350f, 320f)
            )
        }

        val currentPoints = if (selectedRoute?.id == "safe_route") boulevardPoints else alleyPoints
        
        // Helper interpolator to find exact position on the customized road map segments
        fun getPointOnRoute(points: List<Offset>, progress: Float): Offset {
            if (points.isEmpty()) return Offset(0f, 0f)
            if (progress <= 0f) return points.first()
            if (progress >= 1f) return points.last()
            
            val segmentCount = points.size - 1
            val scaledProgress = progress * segmentCount
            val segmentIndex = scaledProgress.toInt().coerceIn(0, segmentCount - 1)
            val segmentProgress = scaledProgress - segmentIndex
            
            val start = points[segmentIndex]
            val end = points[segmentIndex + 1]
            
            return Offset(
                start.x + (end.x - start.x) * segmentProgress,
                start.y + (end.y - start.y) * segmentProgress
            )
        }

        val userOffsetFromCenter = getPointOnRoute(currentPoints, userRouteProgress)
        val userX = xCenter + (userOffsetFromCenter.x * zoomLevel)
        val userY = yCenter + (userOffsetFromCenter.y * zoomLevel)

        // Compute compass heading direction angle of simulated user live GPS
        val compassAngle = remember(userOffsetFromCenter, currentPoints, userRouteProgress) {
            val segmentCount = currentPoints.size - 1
            val scaledProgress = userRouteProgress * segmentCount
            val segmentIndex = scaledProgress.toInt().coerceIn(0, segmentCount - 1)
            val start = currentPoints[segmentIndex]
            val end = currentPoints[segmentIndex + 1]
            val dx = end.x - start.x
            val dy = end.y - start.y
            Math.toDegrees(Math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
        }

        // 1. DYNAMIC MARKER CLUSTERING ALGORITHM
        // Group items only if zoom is less than 1.1f (zoomed out look)
        val dangerClusters = remember(reports, zoomLevel) {
            val clusters = mutableListOf<MutableList<DangerReport>>()
            if (zoomLevel < 1.1f) {
                for (report in reports) {
                    var added = false
                    for (cluster in clusters) {
                        val representative = cluster.first()
                        val dist = Math.hypot(
                            (report.latOffset - representative.latOffset).toDouble(),
                            (report.lngOffset - representative.lngOffset).toDouble()
                        )
                        if (dist < 0.25) { // Cluster boundary
                            cluster.add(report)
                            added = true
                            break
                        }
                    }
                    if (!added) {
                        clusters.add(mutableListOf(report))
                    }
                }
            }
            clusters
        }

        val safeClusters = remember(safePlaces, zoomLevel, showSafeSpots) {
            val clusters = mutableListOf<MutableList<SafePlace>>()
            if (showSafeSpots && zoomLevel < 1.1f) {
                for (place in safePlaces) {
                    var added = false
                    for (cluster in clusters) {
                        val representative = cluster.first()
                        val dist = Math.hypot(
                            (place.latOffset - representative.latOffset).toDouble(),
                            (place.lngOffset - representative.lngOffset).toDouble()
                        )
                        if (dist < 0.25) { // Cluster boundary
                            cluster.add(place)
                            added = true
                            break
                        }
                    }
                    if (!added) {
                        clusters.add(mutableListOf(place))
                    }
                }
            }
            clusters
        }

        // 2. The Custom Interactive Canvas Map
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        targetDragOffset += dragAmount
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background dark blueprint style
                drawRect(color = ObsidianBg)

                // Render vector coordinates grid lines (Street block layout)
                val gridStrokeWidth = 0.5.dp.toPx()
                val gridSize = 100f * zoomLevel
                val startGridX = mapDragOffset.x % gridSize
                val startGridY = mapDragOffset.y % gridSize

                var curX = startGridX
                while (curX < size.width) {
                    drawLine(
                        color = GlassBorder.copy(alpha = 0.15f),
                        start = Offset(curX, 0f),
                        end = Offset(curX, size.height),
                        strokeWidth = gridStrokeWidth
                    )
                    curX += gridSize
                }

                var curY = startGridY
                while (curY < size.height) {
                    drawLine(
                        color = GlassBorder.copy(alpha = 0.15f),
                        start = Offset(0f, curY),
                        end = Offset(size.width, curY),
                        strokeWidth = gridStrokeWidth
                    )
                    curY += gridSize
                }

                // Cyber city green parks
                val parkRadius = 110f * zoomLevel
                drawCircle(
                    color = Color(0xFF0F3222), // Forest / Park Dark Green
                    radius = parkRadius,
                    center = Offset(xCenter + (180f * zoomLevel), yCenter + (-140f * zoomLevel))
                )

                // Sector lakes / reservoirs
                val lakeRadius = 100f * zoomLevel
                drawCircle(
                    color = Color(0xFF0A2234), // Dark Water Blue
                    radius = lakeRadius,
                    center = Offset(xCenter + (-220f * zoomLevel), yCenter + (180f * zoomLevel))
                )

                // Major highways & connectors (mg road boulevard)
                val roadStroke = Stroke(width = 8.dp.toPx() * zoomLevel)
                val narrowRoadStroke = Stroke(width = 4.dp.toPx() * zoomLevel)

                val boulevardPath = Path().apply {
                    moveTo(xCenter + (-300f * zoomLevel), yCenter + (-200f * zoomLevel))
                    lineTo(xCenter + (-100f * zoomLevel), yCenter + (-150f * zoomLevel))
                    lineTo(xCenter + (200f * zoomLevel), yCenter + (100f * zoomLevel))
                    lineTo(xCenter + (350f * zoomLevel), yCenter + (320f * zoomLevel))
                }
                drawPath(boulevardPath, Color(0xFF1E2638), style = roadStroke)

                val alleyPath = Path().apply {
                    moveTo(xCenter + (-300f * zoomLevel), yCenter + (-200f * zoomLevel))
                    lineTo(xCenter + (-250f * zoomLevel), yCenter + (50f * zoomLevel))
                    lineTo(xCenter + (50f * zoomLevel), yCenter + (120f * zoomLevel))
                    lineTo(xCenter + (350f * zoomLevel), yCenter + (320f * zoomLevel))
                }
                drawPath(alleyPath, Color(0xFF151921), style = narrowRoadStroke)

                // Connectors
                drawLine(
                    Color(0xFF1F2432),
                    Offset(xCenter + (-100f * zoomLevel), yCenter + (-150f * zoomLevel)),
                    Offset(xCenter + (-250f * zoomLevel), yCenter + (50f * zoomLevel)),
                    strokeWidth = 3.dp.toPx() * zoomLevel
                )
                drawLine(
                    Color(0xFF1F2432),
                    Offset(xCenter + (200f * zoomLevel), yCenter + (100f * zoomLevel)),
                    Offset(xCenter + (50f * zoomLevel), yCenter + (120f * zoomLevel)),
                    strokeWidth = 3.dp.toPx() * zoomLevel
                )

                // --- STREETLIGHT LIGHTING GLOWS FILTER ---
                if (showLighting) {
                    drawCircle(SafeGreen.copy(alpha = 0.12f), radius = 220f * zoomLevel, center = Offset(xCenter + (-100f * zoomLevel), yCenter + (-150f * zoomLevel)))
                    drawCircle(SafeGreen.copy(alpha = 0.12f), radius = 250f * zoomLevel, center = Offset(xCenter + (200f * zoomLevel), yCenter + (100f * zoomLevel)))
                    drawCircle(DangerRed.copy(alpha = 0.08f), radius = 160f * zoomLevel, center = Offset(xCenter + (-150f * zoomLevel), yCenter + (80f * zoomLevel)))
                }

                // --- CROWD DENSITY HEATMAP FILTER ---
                if (showHeatmap) {
                    drawCircle(WarningYellow.copy(alpha = 0.15f), radius = 180f * zoomLevel, center = Offset(xCenter + (50f * zoomLevel), yCenter + (120f * zoomLevel)))
                    drawCircle(DangerRed.copy(alpha = 0.15f), radius = 130f * zoomLevel, center = Offset(xCenter + (-200f * zoomLevel), yCenter + (30f * zoomLevel)))
                }

                // --- DRAW ROUTE PATHS ---
                routeOptions.forEach { route ->
                    val isCurrent = route.id == selectedRoute?.id
                    val routePath = if (route.id == "safe_route") boulevardPath else alleyPath
                    val routeAlpha = if (isCurrent) 0.95f else 0.3f
                    val strokeStyle = if (route.id == "safe_route") {
                        Stroke(width = 7.dp.toPx() * zoomLevel)
                    } else {
                        Stroke(width = 5.dp.toPx() * zoomLevel, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f * zoomLevel, 15f * zoomLevel), 0f))
                    }

                    // Route glowing outer border
                    drawPath(routePath, route.color.copy(alpha = routeAlpha * 0.3f), style = Stroke(width = 16.dp.toPx() * zoomLevel))
                    // Route solid core line
                    drawPath(routePath, route.color.copy(alpha = routeAlpha), style = strokeStyle)
                }

                // --- PIN NODES (START / METRO END) ---
                // Start Node (Cyber Hub)
                drawCircle(Color.White, radius = 9.dp.toPx() * zoomLevel, center = Offset(xCenter + (-300f * zoomLevel), yCenter + (-200f * zoomLevel)))
                drawCircle(SafeGreen, radius = 5.dp.toPx() * zoomLevel, center = Offset(xCenter + (-300f * zoomLevel), yCenter + (-200f * zoomLevel)))

                // End Node (Sector 56 Metro)
                drawCircle(Color.White, radius = 9.dp.toPx() * zoomLevel, center = Offset(xCenter + (350f * zoomLevel), yCenter + (320f * zoomLevel)))
                drawCircle(DangerRed, radius = 5.dp.toPx() * zoomLevel, center = Offset(xCenter + (350f * zoomLevel), yCenter + (320f * zoomLevel)))

                // CCTV Camera visual cones
                if (showCctv) {
                    drawCircle(NeonBlue.copy(alpha = 0.07f), radius = 100f * zoomLevel, center = Offset(xCenter + (-100f * zoomLevel), yCenter + (-150f * zoomLevel)))
                    drawCircle(NeonBlue.copy(alpha = 0.07f), radius = 100f * zoomLevel, center = Offset(xCenter + (200f * zoomLevel), yCenter + (100f * zoomLevel)))
                }
            }

            // CCTV Overlay Icons
            if (showCctv) {
                MapCctvIcon(xCenter + (-100f * zoomLevel), yCenter + (-150f * zoomLevel))
                MapCctvIcon(xCenter + (200f * zoomLevel), yCenter + (100f * zoomLevel))
            }

            // --- DRAW PINS / CLUSTERS BASED ON ZOOM LEVEL ---
            if (zoomLevel >= 1.1f) {
                // Zoomed-in mode: Show raw individual pins
                reports.forEach { report ->
                    MapDangerReportMarker(
                        x = xCenter + (report.latOffset * 600f * zoomLevel),
                        y = yCenter + (report.lngOffset * 600f * zoomLevel),
                        report = report,
                        onVote = { viewModel.voteReport(report.id) }
                    )
                }

                if (showSafeSpots) {
                    safePlaces.forEach { place ->
                        MapSafeHavenMarker(
                            x = xCenter + (place.latOffset * 600f * zoomLevel),
                            y = yCenter + (place.lngOffset * 600f * zoomLevel),
                            place = place
                        )
                    }
                }
            } else {
                // Zoomed-out mode: Render clustered elements
                dangerClusters.forEach { cluster ->
                    if (cluster.size == 1) {
                        val report = cluster.first()
                        MapDangerReportMarker(
                            x = xCenter + (report.latOffset * 600f * zoomLevel),
                            y = yCenter + (report.lngOffset * 600f * zoomLevel),
                            report = report,
                            onVote = { viewModel.voteReport(report.id) }
                        )
                    } else {
                        // Calculate cluster coordinates
                        val avgLat = cluster.map { it.latOffset }.average().toFloat()
                        val avgLng = cluster.map { it.lngOffset }.average().toFloat()
                        MapClusterMarker(
                            x = xCenter + (avgLat * 600f * zoomLevel),
                            y = yCenter + (avgLng * 600f * zoomLevel),
                            count = cluster.size,
                            isDanger = true,
                            onClick = {
                                // Zoom in and center on cluster
                                targetZoomLevel = 1.6f
                                targetDragOffset = Offset(-avgLat * 600f * 1.6f, -avgLng * 600f * 1.6f)
                            }
                        )
                    }
                }

                safeClusters.forEach { cluster ->
                    if (cluster.size == 1) {
                        val place = cluster.first()
                        MapSafeHavenMarker(
                            x = xCenter + (place.latOffset * 600f * zoomLevel),
                            y = yCenter + (place.lngOffset * 600f * zoomLevel),
                            place = place
                        )
                    } else {
                        val avgLat = cluster.map { it.latOffset }.average().toFloat()
                        val avgLng = cluster.map { it.lngOffset }.average().toFloat()
                        MapClusterMarker(
                            x = xCenter + (avgLat * 600f * zoomLevel),
                            y = yCenter + (avgLng * 600f * zoomLevel),
                            count = cluster.size,
                            isDanger = false,
                            onClick = {
                                targetZoomLevel = 1.6f
                                targetDragOffset = Offset(-avgLat * 600f * 1.6f, -avgLng * 600f * 1.6f)
                            }
                        )
                    }
                }
            }

            // Cyber City Park & Sector Lake label annotations
            MapTextLabel("Cyber Hub Park", xCenter + (180f * zoomLevel), yCenter + (-140f * zoomLevel), Color(0xFF52BE80))
            MapTextLabel("Sector canal", xCenter + (-220f * zoomLevel), yCenter + (180f * zoomLevel), Color(0xFF5DADE2))

            // Start/End Nodes Text labels
            TextMarkerLabel("START", xCenter + (-300f * zoomLevel), yCenter + (-235f * zoomLevel), SafeGreen)
            TextMarkerLabel("DESTINATION", xCenter + (350f * zoomLevel), yCenter + (355f * zoomLevel), DangerRed)

            // --- PULSING CYAN USER LIVE LOCATION PIN ---
            MapUserLiveLocation(x = userX, y = userY, compassAngle = compassAngle)
        }

        // 3. Floating Filter Overlay Panel (Top Layer)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 54.dp, start = 16.dp, end = 16.dp)
        ) {
            // Search coordinates header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SlateSurface.copy(alpha = 0.85f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Shield Active",
                        tint = SafeGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Routing: $origin",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = "To: $destination",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Floating Layer Select Filters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MapFilterChip(
                    label = "Heatmap",
                    isSelected = showHeatmap,
                    onClick = { viewModel.toggleHeatmap() },
                    icon = Icons.Default.Waves,
                    color = WarningYellow
                )
                MapFilterChip(
                    label = "Lighting",
                    isSelected = showLighting,
                    onClick = { viewModel.toggleLighting() },
                    icon = Icons.Default.Lightbulb,
                    color = SafeGreen
                )
                MapFilterChip(
                    label = "CCTVs",
                    isSelected = showCctv,
                    onClick = { viewModel.toggleCctv() },
                    icon = Icons.Default.Videocam,
                    color = NeonBlue
                )
                MapFilterChip(
                    label = "Safe Spots",
                    isSelected = showSafeSpots,
                    onClick = { viewModel.toggleSafeSpots() },
                    icon = Icons.Default.LocalHospital,
                    color = SafeGreen
                )
            }
        }

        // 4. Floating Map Utilities: ZOOM & GPS SIMULATION CONTROLS (Right Side)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Report danger Button
            FloatingActionButton(
                onClick = { showReportDialog = true },
                containerColor = DangerRed,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("report_danger_fab")
            ) {
                Icon(imageVector = Icons.Default.Report, contentDescription = "Report danger")
            }

            // Recenter Map Button
            FloatingActionButton(
                onClick = {
                    targetDragOffset = Offset(0f, 0f)
                    targetZoomLevel = 1.0f
                },
                containerColor = SlateSurface,
                contentColor = TextPrimary,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(imageVector = Icons.Default.CenterFocusStrong, contentDescription = "Recenter")
            }

            // ZOOM IN (+) Button
            FloatingActionButton(
                onClick = {
                    targetZoomLevel = (targetZoomLevel + 0.3f).coerceAtMost(3.0f)
                },
                containerColor = SlateSurface,
                contentColor = TextPrimary,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Zoom In")
            }

            // ZOOM OUT (-) Button
            FloatingActionButton(
                onClick = {
                    targetZoomLevel = (targetZoomLevel - 0.3f).coerceAtLeast(0.5f)
                },
                containerColor = SlateSurface,
                contentColor = TextPrimary,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(imageVector = Icons.Default.Remove, contentDescription = "Zoom Out")
            }

            // LIVE TRIP GPS SIMULATOR (Play/Pause)
            FloatingActionButton(
                onClick = { isSimulatingGps = !isSimulatingGps },
                containerColor = if (isSimulatingGps) SafeGreen else SlateSurface,
                contentColor = if (isSimulatingGps) ObsidianBg else TextPrimary,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = if (isSimulatingGps) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Simulate GPS Movement"
                )
            }
        }

        // 5. GPS Simulation scrubber slider (Left vertical / bottom overlay when simulating)
        if (isSimulatingGps) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateSurface.copy(alpha = 0.85f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Simulating GPS",
                        tint = NeonBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GPS Simulation Active: ${(userRouteProgress * 100).toInt()}% Done",
                        fontSize = 10.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 6. Bottom Sheets: Route Comparison Selector
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(SlateSurface.copy(alpha = 0.9f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "COMPARE ROUTE OPTIONS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = SafeGreen,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    routeOptions.forEach { route ->
                        val isSelected = route.id == selectedRoute?.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) route.color.copy(alpha = 0.15f)
                                    else ObsidianBg.copy(alpha = 0.5f)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.5.dp,
                                    color = if (isSelected) route.color else GlassBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { viewModel.selectRoute(route.id) }
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = route.duration,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(route.color.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${route.safetyScore}% Safe",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = route.color,
                                            fontSize = 9.sp
                                        )
                                    }
                                }

                                Text(
                                    text = route.name,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Text(
                                    text = route.distance,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Selected Route safety description
                selectedRoute?.let { route ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianBg.copy(alpha = 0.6f)),
                        border = BorderStroke(0.5.dp, GlassBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (route.isRecommended) Icons.Default.ThumbUp else Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = route.color,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (route.isRecommended) "SafeRoute Recommendation" else "Risk Advisory Warning",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = route.color
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = route.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                lineHeight = 16.sp
                            )

                            // Metric bar row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                RouteMetricRow("Lighting", "${route.lightingScore}%", route.color)
                                RouteMetricRow("CCTV Cam", "${route.cctvCoverage}%", route.color)
                                RouteMetricRow("Crowds", "${route.crowdScore}%", route.color)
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
            GlassBottomBar(currentScreen = "live_map", onNavigate = { viewModel.navigateTo(it) })
        }

        // 7. "Submit Danger Report" Dialog
        if (showReportDialog) {
            AlertDialog(
                onDismissRequest = { showReportDialog = false },
                title = { Text("Submit Live Danger Alert") },
                text = {
                    Column {
                        Text("Contribute to crowdsourced safety score data in real time.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = reportTitle,
                            onValueChange = { reportTitle = it },
                            label = { Text("Issue Title (e.g. Broken streetlight)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = reportLocation,
                            onValueChange = { reportLocation = it },
                            label = { Text("Exact Location / landmark") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = reportDesc,
                            onValueChange = { reportDesc = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Severity:", style = MaterialTheme.typography.bodyMedium)
                        Row {
                            listOf("High", "Medium", "Low").forEach { severity ->
                                FilterChip(
                                    selected = reportSeverity == severity,
                                    onClick = { reportSeverity = severity },
                                    label = { Text(severity) },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (reportTitle.isNotBlank()) {
                                viewModel.submitDangerReport(reportTitle, reportDesc, reportSeverity, reportLocation)
                                showReportDialog = false
                                reportTitle = ""
                                reportDesc = ""
                                reportLocation = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen)
                    ) {
                        Text("Broadcast Live", color = ObsidianBg)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showReportDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}

@Composable
fun RouteMetricRow(label: String, valStr: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "$label: ", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(text = valStr, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
    }
}

@Composable
fun MapFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(
                if (isSelected) color.copy(alpha = 0.25f)
                else SlateSurface.copy(alpha = 0.85f)
            )
            .border(
                1.dp,
                if (isSelected) color else GlassBorder,
                RoundedCornerShape(100.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) color else TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) TextPrimary else TextSecondary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun MapCctvIcon(x: Float, y: Float) {
    Box(
        modifier = Modifier
            .offset(x = (x - 14f).dp, y = (y - 14f).dp)
            .size(28.dp)
            .clip(CircleShape)
            .background(SlateSurface)
            .border(1.dp, NeonBlue, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Videocam,
            contentDescription = "CCTV Monitoring",
            tint = NeonBlue,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun MapDangerReportMarker(x: Float, y: Float, report: DangerReport, onVote: () -> Unit) {
    Box(
        modifier = Modifier
            .offset(x = (x - 24f).dp, y = (y - 24f).dp)
            .size(48.dp)
            .clickable { onVote() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(DangerRed)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = report.title,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianBg.copy(alpha = 0.8f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${report.votes} votes",
                    fontSize = 7.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MapSafeHavenMarker(x: Float, y: Float, place: SafePlace) {
    Box(
        modifier = Modifier
            .offset(x = (x - 24f).dp, y = (y - 24f).dp)
            .size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(SafeGreen)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when(place.category) {
                        "Police Station" -> Icons.Default.LocalPolice
                        "Hospital" -> Icons.Default.LocalHospital
                        else -> Icons.Default.Store
                    },
                    contentDescription = place.name,
                    tint = ObsidianBg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianBg.copy(alpha = 0.8f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = place.name.split(":").lastOrNull()?.trim() ?: place.name,
                    fontSize = 7.sp,
                    color = SafeGreen,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TextMarkerLabel(label: String, x: Float, y: Float, color: Color) {
    Box(
        modifier = Modifier
            .offset(x = (x - 50f).dp, y = (y - 12f).dp)
            .width(100.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(ObsidianBg.copy(alpha = 0.9f))
            .border(0.5.dp, GlassBorder, RoundedCornerShape(6.dp))
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun MapTextLabel(label: String, x: Float, y: Float, color: Color) {
    Box(
        modifier = Modifier
            .offset(x = (x - 60f).dp, y = (y - 10f).dp)
            .width(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            color = color.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun MapClusterMarker(
    x: Float,
    y: Float,
    count: Int,
    isDanger: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = (x - 22f).dp, y = (y - 22f).dp)
            .size(44.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Continuous pulsing glow indicator ring
        val infiniteTransition = rememberInfiniteTransition(label = "cluster_pulse")
        val glowScale by infiniteTransition.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )

        val tintColor = if (isDanger) DangerRed else SafeGreen
        val glowColor = tintColor.copy(alpha = 0.15f)

        Box(
            modifier = Modifier
                .size(36.dp)
                .scale(glowScale)
                .background(glowColor, CircleShape)
        )

        // Core central Cluster badge
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(tintColor)
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$count",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDanger) Color.White else ObsidianBg,
                lineHeight = 11.sp
            )
        }
    }
}

@Composable
fun MapUserLiveLocation(x: Float, y: Float, compassAngle: Float) {
    Box(
        modifier = Modifier
            .offset(x = (x - 24f).dp, y = (y - 24f).dp)
            .size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        // Pulse accuracy aura
        val infiniteTransition = rememberInfiniteTransition(label = "user_gps_pulse")
        val auraScale by infiniteTransition.animateFloat(
            initialValue = 0.8f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aura"
        )
        val auraAlpha by infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aura_alpha"
        )

        Box(
            modifier = Modifier
                .size(24.dp)
                .scale(auraScale)
                .background(NeonBlue.copy(alpha = auraAlpha), CircleShape)
        )

        // Compass orientation beam
        Box(
            modifier = Modifier
                .size(40.dp)
                .scale(1.2f)
                .rotate(compassAngle),
            contentAlignment = Alignment.TopCenter
        ) {
            // Semi-transparent direction wedge pointing ahead
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(size.width / 2f, size.height / 2f)
                    lineTo(size.width / 2f - 12f, 0f)
                    lineTo(size.width / 2f + 12f, 0f)
                    close()
                }
                drawPath(path, NeonBlue.copy(alpha = 0.25f))
            }
        }

        // Core location dot
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(NeonBlue, CircleShape)
            )
        }
    }
}
