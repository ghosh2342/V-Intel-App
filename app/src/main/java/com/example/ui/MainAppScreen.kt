package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UploadFile
import com.example.data.VehicleRecord
import com.example.data.ScoredVehicleRecord
import com.example.data.SearchType
import com.example.data.FileParsingHelper
import com.example.ui.theme.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AtmosphericBackground(content: @Composable () -> Unit) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    
    // Core animation parameters for smooth wobbly glass liquids
    val infiniteTransition = rememberInfiniteTransition(label = "LiquidGlassFluid")
    
    val pulse1 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    )
    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    )
    
    val offset1X by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 150f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetX1"
    )
    val offset1Y by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(13000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY1"
    )
    
    val offset2X by infiniteTransition.animateFloat(
        initialValue = 100f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetX2"
    )
    val offset2Y by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 150f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY2"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isDark) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF020112), // Deep outer space dark blue-black
                            Color(0xFF04031B), // Midnight glass navy
                            Color(0xFF090729)  // Deep cosmic indigo
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE5EAFC), // Clean pastel arctic blue
                            Color(0xFFEFE4FF), // Gentle spring orchid purple
                            Color(0xFFDCE2FA)  // Soft slate cloud white
                        )
                    )
                }
            )
    ) {
        // High fidelity liquid glass canvas
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (isDark) {
                // 1. Massive deep cobalt glass blob (top-left)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1E40AF).copy(alpha = 0.35f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(
                            w * 0.1f + offset1X,
                            h * 0.2f + offset1Y
                        ),
                        radius = w * 0.85f * pulse1
                    )
                )

                // 2. High-vibrancy glowing neon purple blob (bottom-right)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF6B21A8).copy(alpha = 0.32f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(
                            w * 0.85f + offset2X,
                            h * 0.75f + offset2Y
                        ),
                        radius = w * 0.8f * pulse2
                    )
                )

                // 3. Cyber cyan glass refraction bubble (lower left rising up)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF06B6D4).copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(
                            w * 0.25f + offset2X * 0.5f,
                            h * 0.85f + offset1Y * 0.5f
                        ),
                        radius = w * 0.55f * pulse1
                    )
                )

                // 4. Overlapping semi-translucent liquid glass wave divider
                val path = Path().apply {
                    val waveCenterY = h * 0.45f + kotlin.math.sin(wavePhase) * 40f
                    moveTo(0f, h * 0.5f + kotlin.math.cos(wavePhase) * 30f)
                    cubicTo(
                        w * 0.35f, waveCenterY - 100f,
                        w * 0.65f, waveCenterY + 100f,
                        w, h * 0.4f + kotlin.math.sin(wavePhase * 1.5f) * 40f
                    )
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1D4ED8).copy(alpha = 0.15f),
                            Color(0xFF4338CA).copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )

                // 5. Highlight satin glass sheen sweeping line
                val sheenPath = Path().apply {
                    val waveCenterY = h * 0.45f + kotlin.math.sin(wavePhase) * 40f
                    moveTo(0f, h * 0.5f + kotlin.math.cos(wavePhase) * 30f)
                    cubicTo(
                        w * 0.35f, waveCenterY - 100f,
                        w * 0.65f, waveCenterY + 100f,
                        w, h * 0.4f + kotlin.math.sin(wavePhase * 1.5f) * 40f
                    )
                }
                drawPath(
                    path = sheenPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.1f),
                            Color(0xFF38BDF8).copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    ),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                )

            } else {
                // Light mode liquid glass layout (gentle and elegant)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFC7D2FE).copy(alpha = 0.45f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(
                            w * 0.15f + offset1X * 0.8f,
                            h * 0.25f + offset1Y * 0.8f
                        ),
                        radius = w * 0.7f * pulse1
                    )
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF3E8FF).copy(alpha = 0.5f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(
                            w * 0.8f + offset2X * 0.8f,
                            h * 0.7f + offset2Y * 0.8f
                        ),
                        radius = w * 0.75f * pulse2
                    )
                )

                // Smooth organic light-theme liquid wave
                val path = Path().apply {
                    val waveCenterY = h * 0.5f + kotlin.math.sin(wavePhase) * 30f
                    moveTo(0f, h * 0.55f)
                    cubicTo(
                        w * 0.3f, waveCenterY - 50f,
                        w * 0.7f, waveCenterY + 50f,
                        w, h * 0.45f
                    )
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF818CF8).copy(alpha = 0.12f),
                            Color(0xFFC084FC).copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
            }
        }
        content()
    }
}

@Composable
fun Modifier.glassmorphic(
    cornerValue: Float = 24f,
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme()
): Modifier {
    val shape = RoundedCornerShape(cornerValue.dp)
    return this
        .clip(shape)
        .background(
            if (darkTheme) {
                Color(0xCD111827) // Strong midnight dark glass fill for readable contrast
            } else {
                Color(0xD9FFFFFF) // Frosted white light glass fill
            }
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = if (darkTheme) {
                    listOf(
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.05f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.35f)
                    )
                }
            ),
            shape = shape
        )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: SearchViewModel) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val expandedRecord by viewModel.expandedRecord.collectAsStateWithLifecycle()
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()

    val pendingUnmarkRecord by viewModel.pendingUnmarkRecord.collectAsStateWithLifecycle()

    if (pendingUnmarkRecord != null) {
        UnmarkConfirmationDialog(
            record = pendingUnmarkRecord!!,
            onConfirm = {
                viewModel.confirmUnmark { msg ->
                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = {
                viewModel.cancelUnmark()
            }
        )
    }

    androidx.activity.compose.BackHandler(enabled = expandedRecord != null) {
        viewModel.showDetails(null)
    }

    val totalMarkedCount by viewModel.totalMarked.collectAsState()

    val pagerState = rememberPagerState(
        initialPage = currentTab.ordinal,
        pageCount = { 4 }
    )

    // Sync currentTab from ViewModel (clicks) to Pager only when not swiping
    LaunchedEffect(currentTab) {
        val targetPage = currentTab.ordinal
        if (!pagerState.isScrollInProgress && pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(
                page = targetPage,
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = 250f
                )
            )
        }
    }

    // Sync Pager page (swipes/scrolls) to ViewModel without cyclic feedback loops
    LaunchedEffect(pagerState) {
        androidx.compose.runtime.snapshotFlow { pagerState.settledPage }.collect { page ->
            val targetTab = AppTab.values().getOrNull(page)
            if (targetTab != null && targetTab != viewModel.currentTab.value) {
                viewModel.selectTab(targetTab)
            }
        }
    }

    AtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    StickyHeader(
                        title = when (currentTab) {
                            AppTab.SEARCH -> "Vehicle Search"
                            AppTab.MARKED_RECORDS -> "Marked Records"
                            AppTab.DASHBOARD -> "Intel Dashboard"
                            AppTab.UPLOAD -> "Batch Importer"
                        },
                        onWipeAll = {
                            viewModel.wipeAllData()
                        }
                    )
                },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        userScrollEnabled = true
                    ) { page ->
                        // Liquid Glass Page Transition
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                        val absOffset = Math.abs(pageOffset).coerceIn(0f, 1f)

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    // Elegant depth scaling
                                    val scale = 1f - (absOffset * 0.06f)
                                    this.scaleX = scale
                                    this.scaleY = scale

                                    // Smooth alpha transition explicitly qualifying GraphicsLayerScope property
                                    this.alpha = 1f - absOffset

                                    // Fluid slide translation with extra parallax feel
                                    this.translationX = pageOffset * this.size.width * 0.2f
                                }
                        ) {
                            when (page) {
                                0 -> SearchTab(viewModel)
                                1 -> MarkedRecordsTab(viewModel)
                                2 -> DashboardTab(viewModel)
                                3 -> UploadTabContent(viewModel)
                            }
                        }
                    }
                }
            }

            // Floating Frosted Glass Bottom Navigation Bar overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
            ) {
                BottomNavigationBar(
                    currentTab = currentTab,
                    totalMarkedCount = totalMarkedCount,
                    indicatorFractionProvider = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
                    onSelectTab = { viewModel.selectTab(it) }
                )
            }

            // Animated slide-up full vehicle detail sheet
            AnimatedVisibility(
                visible = expandedRecord != null,
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(300)) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(280)) + fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { viewModel.showDetails(null) }
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .glassmorphic(28f, isDark)
                            .clickable(enabled = false, onClick = {}) // block taps
                    ) {
                        expandedRecord?.let { record ->
                            SlideUpDetailContent(
                                record = record,
                                onClose = { viewModel.showDetails(null) },
                                onToggleMark = { viewModel.toggleMarkRecord(it) },
                                onExportExcel = { asCsv -> viewModel.exportUpdatedFile(context, record.fileId, asCsv) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StickyHeader(title: String, onWipeAll: () -> Unit) {
    var showWipeConfirmation by remember { mutableStateOf(false) }
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphic(16f, isDark)
                .background(
                    if (isDark) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0F172A).copy(alpha = 0.85f),
                                Color(0xFF1E1B4B).copy(alpha = 0.85f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.95f),
                                Color(0xFFF1F5F9).copy(alpha = 0.95f)
                            )
                        )
                    }
                )
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (isDark) listOf(Color(0xFF2563EB), Color(0xFF7C3AED)) else listOf(BlueDeep, Color(0xFF6366F1))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "App Logo",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .testTag("app_header_title")
                    .padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "V-INTEL",
                    color = if (isDark) Color.White else TextDark,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = when (title) {
                        "Vehicle Search" -> "DATABASE SEARCH"
                        "Intel Dashboard" -> "SYSTEM ANALYTICS"
                        "Batch Importer" -> "BATCH DISPATCH"
                        else -> title.uppercase()
                    },
                    color = if (isDark) Color.White.copy(alpha = 0.6f) else TextGrey,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.3f) else Color(0xFFFEE2E2)
                    )
                    .clickable { showWipeConfirmation = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Wipe Database",
                    tint = if (isDark) Color(0xFFF87171) else Color(0xFFEF4444),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showWipeConfirmation) {
        AlertDialog(
            onDismissRequest = { showWipeConfirmation = false },
            title = { Text("Reset Database") },
            text = { Text("Are you absolutely sure you want to wipe all files, records, and statistics? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onWipeAll()
                        showWipeConfirmation = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BlueDeep)
                ) {
                    Text("Wipe All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirmation = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
fun BottomNavigationBar(
    currentTab: AppTab,
    totalMarkedCount: Int,
    indicatorFractionProvider: () -> Float,
    onSelectTab: (AppTab) -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(28.dp),
                    clip = false,
                    ambientColor = if (isDark) Color(0xFF4F46E5).copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.1f),
                    spotColor = if (isDark) Color(0xFF6B21A8).copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.2f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0x3D020112),
                                    Color(0x8C11132C)
                                )
                            } else {
                                listOf(
                                    Color(0xB2FFFFFF),
                                    Color(0xD9F3F4F6)
                                )
                            }
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.White.copy(alpha = 0.05f),
                                    Color(0xFF818CF8).copy(alpha = 0.25f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.9f),
                                Color.White.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.7f)
                            )
                        }
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            // High fidelity 3D glass sheen overlay
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val rW = size.width
                val rH = size.height

                val crescentPath = Path().apply {
                    moveTo(0f, rH * 0.45f)
                    cubicTo(rW * 0.25f, rH * 0.1f, rW * 0.75f, rH * 0.1f, rW, rH * 0.45f)
                    lineTo(rW, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(
                    path = crescentPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.16f else 0.45f),
                            Color.White.copy(alpha = 0.01f),
                            Color.Transparent
                        )
                    )
                )

                drawPath(
                    path = Path().apply {
                        moveTo(rW * 0.05f, 1f)
                        lineTo(rW * 0.95f, 1f)
                    },
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.6f),
                            Color.Transparent
                        )
                    ),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val totalWidth = maxWidth
                val pillWidth = totalWidth / 4
                
                val density = androidx.compose.ui.platform.LocalDensity.current
                val totalWidthPx = with(density) { totalWidth.toPx() }
                val dotWidthPx = with(density) { 12.dp.toPx() }

                // Sliding background pill
                Box(
                    modifier = Modifier
                        .offset {
                            androidx.compose.ui.unit.IntOffset(
                                x = (pillWidth * indicatorFractionProvider()).roundToPx(),
                                y = 0
                            )
                        }
                        .width(pillWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = if (isDark) {
                                    listOf(
                                        Color(0xFF2563EB).copy(alpha = 0.22f),
                                        Color(0xFF7C3AED).copy(alpha = 0.22f)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFDBEAFE).copy(alpha = 0.65f),
                                        Color(0xFFF3E8FF).copy(alpha = 0.65f)
                                    )
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.35f),
                                    Color.White.copy(alpha = 0.05f)
                                )
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                        val pw = size.width
                        val ph = size.height
                        val reflectionPath = Path().apply {
                            moveTo(pw * 0.15f, ph * 0.35f)
                            quadraticTo(pw * 0.5f, ph * 0.15f, pw * 0.85f, ph * 0.35f)
                            quadraticTo(pw * 0.5f, ph * 0.25f, pw * 0.15f, ph * 0.35f)
                        }
                        drawPath(
                            path = reflectionPath,
                            color = Color.White.copy(alpha = 0.3f)
                        )
                    }
                }

                // Liquid sliding active droplet at the bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset {
                            val xOffset = (totalWidthPx / 4f) * indicatorFractionProvider() + (totalWidthPx / 8f) - (dotWidthPx / 2f)
                            androidx.compose.ui.unit.IntOffset(x = xOffset.toInt(), y = (-6.dp).roundToPx())
                        }
                        .size(12.dp, 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (isDark) Color(0xFF67E8F9) else BlueDeep
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activeColor = if (isDark) Color(0xFF67E8F9) else BlueDeep
                    val inactiveColor = if (isDark) Color.White.copy(alpha = 0.45f) else TextGrey

                    val searchColor by animateColorAsState(
                        targetValue = if (currentTab == AppTab.SEARCH) activeColor else inactiveColor,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
                        label = "searchTabColor"
                    )
                    val markedColor by animateColorAsState(
                        targetValue = if (currentTab == AppTab.MARKED_RECORDS) Color(0xFF10B981) else inactiveColor,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
                        label = "markedTabColor"
                    )
                    val dbColor by animateColorAsState(
                        targetValue = if (currentTab == AppTab.DASHBOARD) activeColor else inactiveColor,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
                        label = "dbTabColor"
                    )
                    val uploadColor by animateColorAsState(
                        targetValue = if (currentTab == AppTab.UPLOAD) activeColor else inactiveColor,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
                        label = "uploadTabColor"
                    )

                    val searchScale by animateFloatAsState(
                        targetValue = if (currentTab == AppTab.SEARCH) 1.08f else 1.0f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 180f),
                        label = "searchScale"
                    )
                    val markedScale by animateFloatAsState(
                        targetValue = if (currentTab == AppTab.MARKED_RECORDS) 1.08f else 1.0f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 180f),
                        label = "markedScale"
                    )
                    val dbScale by animateFloatAsState(
                        targetValue = if (currentTab == AppTab.DASHBOARD) 1.08f else 1.0f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 180f),
                        label = "dbScale"
                    )
                    val uploadScale by animateFloatAsState(
                        targetValue = if (currentTab == AppTab.UPLOAD) 1.08f else 1.0f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 180f),
                        label = "uploadScale"
                    )

                    // Tab 1: Search
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelectTab(AppTab.SEARCH) }
                            .testTag("nav_search_tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(searchScale)
                        ) {
                            Icon(
                                imageVector = if (currentTab == AppTab.SEARCH) Icons.Filled.Search else Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = searchColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = searchColor,
                                fontWeight = if (currentTab == AppTab.SEARCH) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    // Tab 2: Marked Records
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelectTab(AppTab.MARKED_RECORDS) }
                            .testTag("nav_marked_tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(markedScale)
                        ) {
                            BadgedBox(
                                badge = {
                                    if (totalMarkedCount > 0) {
                                        Badge(
                                            containerColor = Color(0xFF10B981),
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = if (totalMarkedCount > 99) "99+" else "$totalMarkedCount",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentTab == AppTab.MARKED_RECORDS) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Marked",
                                    tint = markedColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Marked",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = markedColor,
                                fontWeight = if (currentTab == AppTab.MARKED_RECORDS) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    // Tab 3: Dashboard
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelectTab(AppTab.DASHBOARD) }
                            .testTag("nav_dashboard_tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(dbScale)
                        ) {
                            Icon(
                                imageVector = if (currentTab == AppTab.DASHBOARD) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Dashboard",
                                tint = dbColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Dashboard",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = dbColor,
                                fontWeight = if (currentTab == AppTab.DASHBOARD) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    // Tab 4: Upload
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelectTab(AppTab.UPLOAD) }
                            .testTag("nav_upload_tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(uploadScale)
                        ) {
                            Icon(
                                imageVector = if (currentTab == AppTab.UPLOAD) Icons.Filled.Add else Icons.Outlined.Add,
                                contentDescription = "Upload",
                                tint = uploadColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Upload",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = uploadColor,
                                fontWeight = if (currentTab == AppTab.UPLOAD) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
}

// ---------------- RESEARCH TAB ----------------
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SearchTab(viewModel: SearchViewModel) {
    val context = LocalContext.current
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val results by viewModel.sortedFilteredResults.collectAsStateWithLifecycle()
    val selectedMonthFilter by viewModel.selectedMonthFilter.collectAsStateWithLifecycle()
    val files by viewModel.allUploadedFiles.collectAsStateWithLifecycle()
    val activeSearchType by viewModel.activeSearchType.collectAsStateWithLifecycle()
    val hasEngineData by viewModel.hasEngineColumnData.collectAsStateWithLifecycle()
    val hasChassisData by viewModel.hasChassisColumnData.collectAsStateWithLifecycle()
    val hasRegData by viewModel.hasRegColumnData.collectAsStateWithLifecycle()
    val markedFilter by viewModel.markedFilter.collectAsStateWithLifecycle()
    val totalMarkedCount by viewModel.totalMarked.collectAsStateWithLifecycle()

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val activeAccent = if (isDark) Color(0xFFA78BFA) else BlueDeep
    val inactiveText = if (isDark) Color.White.copy(alpha = 0.5f) else TextGrey
    val normalText = if (isDark) Color.White else TextDark

    // Retrieve sort/filter states from View Model
    val sortCol by viewModel.sortColumn.collectAsStateWithLifecycle()
    val sortAsc by viewModel.sortAscending.collectAsStateWithLifecycle()
    val filterCol by viewModel.filterColumn.collectAsStateWithLifecycle()
    val filterVal by viewModel.filterValue.collectAsStateWithLifecycle()
    val availableCols by viewModel.availableColumns.collectAsStateWithLifecycle()

    var showFilterSortDialog by remember { mutableStateOf(false) }
    var filterSetupCol by remember { mutableStateOf<String?>(null) }
    var filterSetupVal by remember { mutableStateOf("") }
    var showFilterInputConfig by remember { mutableStateOf(false) }
    var isSearchExpanded by remember { mutableStateOf(true) }

    // Collect available months
    val availableMonths = remember(files) {
        listOf("All") + files.map { it.monthMonth }.distinct().sortedDescending()
    }

    // Config dialog to filter a specific column by value
    if (showFilterInputConfig && filterSetupCol != null) {
        AlertDialog(
            onDismissRequest = { showFilterInputConfig = false },
            title = {
                Text(
                    "Filter by $filterSetupCol",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        "Only show records where '$filterSetupCol' contains your input:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = normalText.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = filterSetupVal,
                        onValueChange = { filterSetupVal = it },
                        placeholder = { Text("Enter filter value...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = normalText,
                            unfocusedTextColor = normalText
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setFilter(filterSetupCol, filterSetupVal.trim())
                        showFilterInputConfig = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = activeAccent)
                ) {
                    Text("Apply Filter", color = if (isDark) Color(0xFF1E1B4B) else Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFilterInputConfig = false }) {
                    Text("Cancel", color = activeAccent)
                }
            }
        )
    }

    // Full Filter & Sort dialog
    if (showFilterSortDialog) {
        var tempSortCol by remember { mutableStateOf<String?>(sortCol) }
        var tempSortAsc by remember { mutableStateOf(sortAsc) }
        var tempFilterCol by remember { mutableStateOf<String?>(filterCol) }
        var tempFilterVal by remember { mutableStateOf(filterVal ?: "") }

        AlertDialog(
            onDismissRequest = { showFilterSortDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FilterList, contentDescription = null, tint = activeAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search Filter & Sort")
                    }
                    IconButton(onClick = { showFilterSortDialog = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Sorting Option", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = activeAccent)
                    
                    Column {
                        Text("Sort By Column:", style = MaterialTheme.typography.bodySmall, color = normalText.copy(alpha = 0.65f))
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .shadow(elevation = if (tempSortCol == null) 2.dp else 0.dp, shape = RoundedCornerShape(16.dp))
                                        .background(if (tempSortCol == null) activeAccent else (if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)), shape = RoundedCornerShape(16.dp))
                                        .border(1.dp, if (tempSortCol == null) activeAccent else (if (isDark) Color.White.copy(alpha = 0.1f) else BorderLight), RoundedCornerShape(16.dp))
                                        .clickable { tempSortCol = null }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Relevance Score", style = MaterialTheme.typography.bodySmall, color = if (tempSortCol == null) (if (isDark) Color(0xFF1E1B4B) else Color.White) else normalText)
                                }
                            }
                            items(availableCols) { col ->
                                val isChosen = tempSortCol == col
                                Box(
                                    modifier = Modifier
                                        .shadow(elevation = if (isChosen) 2.dp else 0.dp, shape = RoundedCornerShape(16.dp))
                                        .background(if (isChosen) activeAccent else (if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)), shape = RoundedCornerShape(16.dp))
                                        .border(1.dp, if (isChosen) activeAccent else (if (isDark) Color.White.copy(alpha = 0.1f) else BorderLight), RoundedCornerShape(16.dp))
                                        .clickable { tempSortCol = col }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(col, style = MaterialTheme.typography.bodySmall, color = if (isChosen) (if (isDark) Color(0xFF1E1B4B) else Color.White) else normalText)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Order Direction:", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .background(if (tempSortAsc) activeAccent else (if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)), shape = RoundedCornerShape(16.dp))
                                    .clickable { tempSortAsc = true }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Ascending", style = MaterialTheme.typography.bodySmall, color = if (tempSortAsc) (if (isDark) Color(0xFF1E1B4B) else Color.White) else normalText)
                            }
                            Box(
                                modifier = Modifier
                                    .background(if (!tempSortAsc) activeAccent else (if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)), shape = RoundedCornerShape(16.dp))
                                    .clickable { tempSortAsc = false }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Descending", style = MaterialTheme.typography.bodySmall, color = if (!tempSortAsc) (if (isDark) Color(0xFF1E1B4B) else Color.White) else normalText)
                            }
                        }
                    }

                    HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.15f) else BorderLight)

                    Text("Filtering Option", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = activeAccent)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Filter On Column:", style = MaterialTheme.typography.bodySmall, color = normalText.copy(alpha = 0.65f))
                        
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .shadow(elevation = if (tempFilterCol == null) 2.dp else 0.dp, shape = RoundedCornerShape(16.dp))
                                        .background(if (tempFilterCol == null) activeAccent else (if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)), shape = RoundedCornerShape(16.dp))
                                        .border(1.dp, if (tempFilterCol == null) activeAccent else (if (isDark) Color.White.copy(alpha = 0.1f) else BorderLight), RoundedCornerShape(16.dp))
                                        .clickable { tempFilterCol = null }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("None", style = MaterialTheme.typography.bodySmall, color = if (tempFilterCol == null) (if (isDark) Color(0xFF1E1B4B) else Color.White) else normalText)
                                }
                            }
                            items(availableCols) { col ->
                                val isChosen = tempFilterCol == col
                                Box(
                                    modifier = Modifier
                                        .shadow(elevation = if (isChosen) 2.dp else 0.dp, shape = RoundedCornerShape(16.dp))
                                        .background(if (isChosen) activeAccent else (if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)), shape = RoundedCornerShape(16.dp))
                                        .border(1.dp, if (isChosen) activeAccent else (if (isDark) Color.White.copy(alpha = 0.1f) else BorderLight), RoundedCornerShape(16.dp))
                                        .clickable { tempFilterCol = col }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(col, style = MaterialTheme.typography.bodySmall, color = if (isChosen) (if (isDark) Color(0xFF1E1B4B) else Color.White) else normalText)
                                }
                            }
                        }

                        if (tempFilterCol != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = tempFilterVal,
                                onValueChange = { tempFilterVal = it },
                                placeholder = { Text("Filter keyword...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = normalText,
                                    unfocusedTextColor = normalText
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            viewModel.clearSortAndFilter()
                            showFilterSortDialog = false
                        }
                    ) {
                        Text("Reset All", color = WarningOrange)
                    }
                    Button(
                        onClick = {
                            viewModel.setSortColumn(tempSortCol, tempSortAsc)
                            viewModel.setFilter(tempFilterCol, tempFilterVal.trim().ifEmpty { null })
                            showFilterSortDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccent)
                    ) {
                        Text("Apply Options", color = if (isDark) Color(0xFF1E1B4B) else Color.White)
                    }
                }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Month filter row selection - Premium Pill Chips
        if (availableMonths.size > 1) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(availableMonths) { m ->
                    val isSelected = selectedMonthFilter == m
                    
                    val pillBg = if (isSelected) {
                        if (isDark) activeAccent else BlueDeep
                    } else {
                        if (isDark) Color(0xFF1E293B).copy(alpha = 0.8f) else Color.White
                    }

                    val pillBorder = if (isSelected) {
                        if (isDark) activeAccent else BlueDeep
                    } else {
                        if (isDark) Color.White.copy(alpha = 0.15f) else BorderLight
                    }

                    val contentColor = if (isSelected) {
                        if (isDark) Color(0xFF1E1B4B) else Color.White
                    } else {
                        if (isDark) Color.White.copy(alpha = 0.8f) else TextGrey
                    }

                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = if (isSelected) 4.dp else 1.dp,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .background(pillBg, shape = RoundedCornerShape(24.dp))
                            .border(1.dp, pillBorder, RoundedCornerShape(24.dp))
                            .clickable { viewModel.selectMonthFilter(m) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (m == "All") Icons.Default.Apps else Icons.Default.DateRange,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = m,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = contentColor
                            )
                        }
                    }
                }
            }
        }

        // Independent Search Type Selector (Vehicle Number / Engine Number / Chassis Number)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SearchTypeChip(
                label = "Vehicle No",
                icon = Icons.Default.DirectionsCar,
                isSelected = activeSearchType == SearchType.VEHICLE_NUMBER,
                onClick = { viewModel.selectSearchType(SearchType.VEHICLE_NUMBER) },
                modifier = Modifier.weight(1f),
                isDark = isDark,
                activeAccent = activeAccent
            )
            SearchTypeChip(
                label = "Engine No",
                icon = Icons.Default.Settings,
                isSelected = activeSearchType == SearchType.ENGINE_NUMBER,
                onClick = { viewModel.selectSearchType(SearchType.ENGINE_NUMBER) },
                modifier = Modifier.weight(1f),
                isDark = isDark,
                activeAccent = activeAccent
            )
            SearchTypeChip(
                label = "Chassis No",
                icon = Icons.Default.Pin,
                isSelected = activeSearchType == SearchType.CHASSIS_NUMBER,
                onClick = { viewModel.selectSearchType(SearchType.CHASSIS_NUMBER) },
                modifier = Modifier.weight(1f),
                isDark = isDark,
                activeAccent = activeAccent
            )
        }

        // Record Marking Status Filter Chips (All / Marked / Unmarked)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STATUS:",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = inactiveText
            )

            MarkedFilter.values().forEach { filterOption ->
                val isSelected = markedFilter == filterOption
                val label = when (filterOption) {
                    MarkedFilter.ALL -> "All"
                    MarkedFilter.MARKED -> if (totalMarkedCount > 0) "Marked ($totalMarkedCount)" else "Marked"
                    MarkedFilter.UNMARKED -> "Unmarked"
                }
                val chipBg = if (isSelected) {
                    if (filterOption == MarkedFilter.MARKED) Color(0xFF059669) else activeAccent
                } else {
                    if (isDark) Color(0xFF1E293B).copy(alpha = 0.8f) else Color(0xFFF1F5F9)
                }
                val chipContentColor = if (isSelected) {
                    Color.White
                } else {
                    if (isDark) Color.White.copy(alpha = 0.75f) else TextDark
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipBg)
                        .border(
                            1.dp,
                            if (isSelected) chipBg else (if (isDark) Color.White.copy(alpha = 0.1f) else BorderLight),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.setMarkedFilter(filterOption) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (filterOption == MarkedFilter.MARKED) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = chipContentColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = chipContentColor
                        )
                    }
                }
            }
        }

        // Column Availability Indicator / Warning Banner
        val isColumnMissing = when (activeSearchType) {
            SearchType.VEHICLE_NUMBER -> !hasRegData
            SearchType.ENGINE_NUMBER -> !hasEngineData
            SearchType.CHASSIS_NUMBER -> !hasChassisData
        }
        val missingColumnTypeLabel = when (activeSearchType) {
            SearchType.VEHICLE_NUMBER -> "Vehicle Registration Number"
            SearchType.ENGINE_NUMBER -> "Engine Number"
            SearchType.CHASSIS_NUMBER -> "Chassis Number"
        }

        if (isColumnMissing && files.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF78350F).copy(alpha = 0.4f) else Color(0xFFFEF3C7)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Warning",
                        tint = WarningOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "The current data does not contain $missingColumnTypeLabel information.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                        color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                    )
                }
            }
        }

        // Search Bar Layout with Reset and Sort/Filter Buttons
        val searchPlaceholder = when (activeSearchType) {
            SearchType.VEHICLE_NUMBER -> "Search Vehicle / Reg No..."
            SearchType.ENGINE_NUMBER -> "Search Engine Number..."
            SearchType.CHASSIS_NUMBER -> "Search Chassis Number..."
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("search_input_box")
                    .then(
                        if (isDark) {
                            Modifier.glassmorphic(16f, true)
                        } else {
                            Modifier
                                .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
                                .background(Color.White, shape = RoundedCornerShape(16.dp))
                                .border(width = 1.dp, color = BorderLight, shape = RoundedCornerShape(16.dp))
                        }
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = { 
                        Text(
                            searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = if (isDark) Color.White.copy(alpha = 0.45f) else TextGrey.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        ) 
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search, 
                            contentDescription = "Search icon",
                            tint = if (query.isNotEmpty()) activeAccent else (if (isDark) Color.White.copy(alpha = 0.5f) else TextGrey),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { 
                                    viewModel.onSearchQueryChanged("")
                                }
                            ) {
                                Icon(
                                    Icons.Default.Close, 
                                    contentDescription = "Clear",
                                    tint = if (isDark) Color.White.copy(alpha = 0.6f) else TextDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = if (isDark) Color.White else TextDark,
                        unfocusedTextColor = if (isDark) Color.White else TextDark,
                    ),
                    singleLine = true
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Clear / Reset Button (Preserves loaded data)
            IconButton(
                onClick = {
                    viewModel.clearSearch()
                    android.widget.Toast.makeText(context, "Search reset", android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(52.dp)
                    .then(
                        if (isDark) {
                            Modifier.glassmorphic(16f, true)
                        } else {
                            Modifier
                                .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
                                .background(Color.White, shape = RoundedCornerShape(16.dp))
                                .border(width = 1.dp, color = BorderLight, shape = RoundedCornerShape(16.dp))
                        }
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = "Reset and Clear Search",
                    tint = if (query.isNotEmpty()) WarningOrange else (if (isDark) Color.White.copy(alpha = 0.8f) else TextDark)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
            
            IconButton(
                onClick = {
                    viewModel.loadDatabaseColumns()
                    viewModel.checkColumnAvailability()
                    viewModel.onSearchQueryChanged(query)
                    android.widget.Toast.makeText(context, "Database refreshed successfully!", android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(52.dp)
                    .then(
                        if (isDark) {
                            Modifier.glassmorphic(16f, true)
                        } else {
                            Modifier
                                .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
                                .background(Color.White, shape = RoundedCornerShape(16.dp))
                                .border(width = 1.dp, color = BorderLight, shape = RoundedCornerShape(16.dp))
                        }
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Database",
                    tint = if (isDark) Color.White else TextDark
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            IconButton(
                onClick = { showFilterSortDialog = true },
                modifier = Modifier
                    .size(52.dp)
                    .then(
                        if (isDark) {
                            Modifier.glassmorphic(16f, true)
                        } else {
                            Modifier
                                .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
                                .background(Color.White, shape = RoundedCornerShape(16.dp))
                                .border(width = 1.dp, color = BorderLight, shape = RoundedCornerShape(16.dp))
                        }
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter and Sort Results",
                    tint = if (sortCol != null || filterCol != null) WarningOrange else (if (isDark) Color.White else TextDark)
                )
            }
        }

        // Search Progress Indicators & Blank States
        Box(modifier = Modifier.fillMaxSize()) {
            if (isSearching) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = activeAccent)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Searching $missingColumnTypeLabel Database...", color = if (isDark) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (query.trim().isEmpty()) {
                // Blank / Landing State
                val promptGuide = when (activeSearchType) {
                    SearchType.VEHICLE_NUMBER -> "Enter part of a registration number from any uploaded CSV/XLSX file.\n\nExample query matches:\n'8744' ➔ TR-01-AU-8744, AS01MA8744, WB12AZ8744"
                    SearchType.ENGINE_NUMBER -> "Enter part of an engine number from any uploaded file.\n\nExample query matches:\n'7489' ➔ GB748922, ENG-7489, 417489"
                    SearchType.CHASSIS_NUMBER -> "Enter part of a chassis number from any uploaded file.\n\nExample query matches:\n'8812' ➔ MA3E8812, CHS-88120, 998812"
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = when (activeSearchType) {
                            SearchType.VEHICLE_NUMBER -> Icons.Default.DirectionsCar
                            SearchType.ENGINE_NUMBER -> Icons.Default.Settings
                            SearchType.CHASSIS_NUMBER -> Icons.Default.Pin
                        },
                        contentDescription = "Search Ready",
                        modifier = Modifier.size(68.dp),
                        tint = (if (isDark) Color(0xFFA78BFA) else PurpleSoft).copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "$missingColumnTypeLabel Search Active",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = normalText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = promptGuide,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) Color.White.copy(alpha = 0.65f) else MaterialTheme.typography.bodyMedium.color.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            } else if (results.isEmpty()) {
                val noResultSpecificMsg = when (activeSearchType) {
                    SearchType.VEHICLE_NUMBER -> "No vehicle found matching Registration Number: \"$query\""
                    SearchType.ENGINE_NUMBER -> "No vehicle found matching Engine Number: \"$query\""
                    SearchType.CHASSIS_NUMBER -> "No vehicle found matching Chassis Number: \"$query\""
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "No Results",
                        modifier = Modifier.size(64.dp),
                        tint = WarningOrange
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Results Found",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = normalText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = noResultSpecificMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Display Results List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(results, key = { it.record.id }) { item ->
                        SearchVehicleCard(
                            scoredRecord = item,
                            query = query,
                            onExpand = { viewModel.showDetails(item.record) },
                            onToggleMark = {
                                if (!item.record.isMarked) {
                                    viewModel.toggleMarkRecord(item.record)
                                    android.widget.Toast.makeText(context, "Record marked (saved to MARKED column)", android.widget.Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.toggleMarkRecord(item.record)
                                }
                            },
                            onExportFile = {
                                viewModel.exportUpdatedFile(context, item.record.fileId)
                            },
                            onCopy = { value ->
                                copyToClipboard(context, "MatchedValue", value)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchTypeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean,
    activeAccent: Color
) {
    val bgBrush = if (isSelected) {
        if (isDark) {
            Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)))
        } else {
            Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF4F46E5)))
        }
    } else {
        if (isDark) {
            Brush.linearGradient(listOf(Color(0xFF1E293B).copy(alpha = 0.8f), Color(0xFF0F172A).copy(alpha = 0.8f)))
        } else {
            Brush.linearGradient(listOf(Color.White, Color(0xFFF8FAFC)))
        }
    }

    val contentColor = if (isSelected) {
        Color.White
    } else {
        if (isDark) Color.White.copy(alpha = 0.75f) else TextDark
    }

    val borderColor = if (isSelected) {
        activeAccent
    } else {
        if (isDark) Color.White.copy(alpha = 0.12f) else BorderLight
    }

    Box(
        modifier = modifier
            .height(44.dp)
            .shadow(elevation = if (isSelected) 4.dp else 1.dp, shape = RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SearchVehicleCard(
    scoredRecord: ScoredVehicleRecord,
    query: String,
    onExpand: () -> Unit,
    onToggleMark: (VehicleRecord) -> Unit = {},
    onExportFile: (Int) -> Unit = {},
    onCopy: (String) -> Unit
) {
    val record = scoredRecord.record
    val score = scoredRecord.score
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val activeAccent = if (isDark) Color(0xFFA78BFA) else BlueDeep
    val bodyText = if (isDark) Color.White else TextDark
    val subText = if (isDark) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant

    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.98f
            isHovered -> 1.03f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "vehicleCardScale"
    )

    val searchTypeLabel = when (scoredRecord.searchType) {
        SearchType.VEHICLE_NUMBER -> "VEHICLE REGISTRATION SEARCH"
        SearchType.ENGINE_NUMBER -> "ENGINE NUMBER SEARCH"
        SearchType.CHASSIS_NUMBER -> "CHASSIS NUMBER SEARCH"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .scale(scale)
            .glassmorphic(16f, isDark)
            .then(
                if (record.isMarked) {
                    Modifier.border(1.5.dp, Color(0xFF10B981), RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = { onExpand() }
            )
            .testTag("vehicle_card_${record.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(
                        when {
                            record.isMarked -> Color(0xFF10B981)
                            score >= 95f -> activeAccent
                            else -> Color.Transparent
                        }
                    )
            )
            Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                // Header with Search Type Badge, Match Type Indicator, and Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Search Type & Match Type badges (stable and fixed positions)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = activeAccent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = searchTypeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = activeAccent,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }

                        // Dedicated Match Type Indicator
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                score >= 95f -> activeAccent.copy(alpha = 0.15f)
                                score >= 65f -> WarningOrange.copy(alpha = 0.12f)
                                else -> (if (isDark) Color.White else MaterialTheme.colorScheme.onSurface).copy(alpha = 0.08f)
                            }
                        ) {
                            Text(
                                text = when {
                                    score >= 95f -> "EXACT MATCH"
                                    score >= 80f -> "PREFIX MATCH"
                                    score >= 65f -> "SUFFIX MATCH"
                                    score >= 50f -> "CONTAINS"
                                    else -> "FUZZY"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = when {
                                    score >= 95f -> activeAccent
                                    score >= 65f -> WarningOrange
                                    else -> subText
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Action buttons (Mark/Unmark Button Pill, Export, Copy)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (record.isMarked) Color(0xFF10B981).copy(alpha = 0.18f) else (if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)),
                            border = BorderStroke(
                                1.dp,
                                if (record.isMarked) Color(0xFF10B981).copy(alpha = 0.4f) else (if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.12f))
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleMark(record) }
                                .testTag("toggle_mark_button_${record.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (record.isMarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = if (record.isMarked) "Unmark Record" else "Mark Record",
                                    tint = if (record.isMarked) Color(0xFF10B981) else (if (isDark) Color.White.copy(alpha = 0.8f) else TextDark),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (record.isMarked) "Marked" else "Unmarked",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (record.isMarked) Color(0xFF10B981) else (if (isDark) Color.White.copy(alpha = 0.8f) else TextDark)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onExportFile(record.fileId) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = "Download Updated File",
                                tint = if (isDark) Color.White.copy(alpha = 0.7f) else TextDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = { onCopy(scoredRecord.matchedValue) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Copy Matched Value",
                                tint = if (isDark) Color(0xFFA78BFA) else PurpleSoft,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Matched Field & Value
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "MATCHED FIELD: ${scoredRecord.matchedField.uppercase(Locale.ROOT)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = subText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    HighlightedSearchResultText(
                        text = if (scoredRecord.matchedValue.isEmpty()) "N/A" else scoredRecord.matchedValue,
                        query = query,
                        textColor = activeAccent
                    )
                }

                // Contextual Secondary Fields
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (record.agreementNo.isNotEmpty()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AGREEMENT NO",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = subText
                            )
                            Text(
                                text = record.agreementNo,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isDark) Color(0xFF67E8F9) else Color(0xFF0369A1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (scoredRecord.searchType != SearchType.VEHICLE_NUMBER && record.registrationNoOriginal.isNotEmpty()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REG NO",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = subText
                            )
                            Text(
                                text = record.registrationNoOriginal,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = bodyText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (scoredRecord.searchType != SearchType.ENGINE_NUMBER && record.engineNoOriginal.isNotEmpty()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ENGINE NO",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = subText
                            )
                            Text(
                                text = record.engineNoOriginal,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = bodyText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (scoredRecord.searchType != SearchType.CHASSIS_NUMBER && record.chassisNoOriginal.isNotEmpty()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CHASSIS NO",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = subText
                            )
                            Text(
                                text = record.chassisNoOriginal,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = bodyText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (record.ownerName.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Owner",
                            tint = subText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = record.ownerName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = bodyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subtle divider and tap guidance footer
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(
                    color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f),
                    thickness = 1.dp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        tint = activeAccent.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "TAP TO EXPAND DETAILS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = activeAccent.copy(alpha = 0.75f),
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HighlightedSearchResultText(
    text: String,
    query: String,
    textColor: Color = Color.Unspecified
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val activeAccent = if (isDark) Color(0xFFA78BFA) else BlueDeep
    val bodyColor = if (isDark) Color.White else TextDark

    if (query.isEmpty() || text.isEmpty() || text == "N/A") {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
            fontWeight = FontWeight.Bold,
            color = if (textColor != Color.Unspecified) textColor else bodyColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        return
    }

    val normText = FileParsingHelper.normalizeSearchField(text)
    val normQuery = FileParsingHelper.normalizeSearchField(query)

    if (normText.isEmpty() || normQuery.isEmpty()) {
        val litIdx = text.lowercase(Locale.ROOT).indexOf(query.lowercase(Locale.ROOT))
        if (litIdx == -1) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = if (textColor != Color.Unspecified) textColor else bodyColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            val annotated = buildAnnotatedString {
                append(text.substring(0, litIdx))
                withStyle(style = SpanStyle(color = activeAccent, fontWeight = FontWeight.ExtraBold)) {
                    append(text.substring(litIdx, litIdx + query.length))
                }
                append(text.substring(litIdx + query.length))
            }
            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = bodyColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    val matchIndex = normText.indexOf(normQuery)

    if (matchIndex == -1) {
        val litIdx = text.lowercase(Locale.ROOT).indexOf(query.lowercase(Locale.ROOT))
        if (litIdx == -1) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = if (textColor != Color.Unspecified) textColor else bodyColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            val annotated = buildAnnotatedString {
                append(text.substring(0, litIdx))
                withStyle(style = SpanStyle(color = activeAccent, fontWeight = FontWeight.ExtraBold)) {
                    append(text.substring(litIdx, litIdx + query.length))
                }
                append(text.substring(litIdx + query.length))
            }
            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = bodyColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        val normQueryLen = normQuery.length
        val lengthRatio = text.length.toFloat() / normText.length.toFloat()
        val approxStart = (matchIndex * lengthRatio).toInt().coerceIn(0, text.length)
        val approxEnd = ((matchIndex + normQueryLen) * lengthRatio).toInt().coerceIn(approxStart, text.length)

        val annotated = buildAnnotatedString {
            append(text.substring(0, approxStart))
            withStyle(style = SpanStyle(color = activeAccent, fontWeight = FontWeight.ExtraBold)) {
                append(text.substring(approxStart, approxEnd))
            }
            append(text.substring(approxEnd))
        }
        Text(
            text = annotated,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
            fontWeight = FontWeight.Bold,
            color = bodyColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}


// ---------------- DASHBOARD TAB ----------------
@Composable
fun DashboardTab(viewModel: SearchViewModel) {
    val totalFiles by viewModel.totalFiles.collectAsStateWithLifecycle()
    val totalRecords by viewModel.totalRecords.collectAsStateWithLifecycle()
    val recentFiles by viewModel.allUploadedFiles.collectAsStateWithLifecycle()
    val totalQueries by viewModel.totalSearchQueriesCount.collectAsStateWithLifecycle()
    val analyticsMap by viewModel.searchAnalyticsMap.collectAsStateWithLifecycle()
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val activeAccent = if (isDark) Color(0xFFA78BFA) else BlueDeep
    val bodyText = if (isDark) Color.White else TextDark
    val subText = if (isDark) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
    
    var fileToDelete by remember { mutableStateOf<UploadFile?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Statistics Dashboard Indicators
        item {
            Text(
                text = "System Summary Hub",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = bodyText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardStatCard(
                    title = "Uploaded Batches",
                    value = totalFiles.toString(),
                    icon = Icons.Default.Info,
                    colorAccent = activeAccent,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Total Database Count",
                    value = String.format("%,d", totalRecords),
                    icon = Icons.Default.FormatListBulleted,
                    colorAccent = SuccessGreen,
                    modifier = Modifier.weight(1.5f)
                )
            }
        }

        // Active Months Batches
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Uploaded File Schedules",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = bodyText
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = activeAccent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "MoM Database",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (recentFiles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassmorphic(16f, isDark),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "No schedules loaded yet. Swipe to \"Upload\" tab to load CSV/XLSX spreadsheets simultaneously.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = subText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            items(recentFiles, key = { it.id }) { file ->
                FileReceiptRow(
                    file = file,
                    onDeleteRequested = {
                        fileToDelete = file
                    }
                )
            }
        }

        // Search Analytics Dashboard Widget Segment
        item {
            Text(
                text = "Intelligence & Analytics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = bodyText
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphic(16f, isDark),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Searches Run This Session",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = bodyText
                        )
                        Text(
                            text = totalQueries.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = activeAccent
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = if (isDark) Color.White.copy(alpha = 0.1f) else BorderLight
                    )

                    Text(
                        text = "Trending Lookup Registrations",
                        style = MaterialTheme.typography.labelMedium,
                        color = subText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (analyticsMap.isEmpty()) {
                        Text(
                            text = "No trends logged. Make 3+ digit search lookups to populate real-time analytics.",
                            style = MaterialTheme.typography.bodySmall,
                            color = subText
                        )
                    } else {
                        val sortedTrends = analyticList(analyticsMap)
                        sortedTrends.take(5).forEach { trend ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Trending",
                                        tint = PurpleSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = trend.query,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PurpleSoft,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "${trend.count} Hits",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (fileToDelete != null) {
        AlertDialog(
            onDismissRequest = { fileToDelete = null },
            title = { Text("Delete Upload Batch") },
            text = { Text("Delete file ${fileToDelete?.fileName}? This removes its associated records permanently.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        fileToDelete?.let { viewModel.deleteFileFromDb(it.id, it.fileName, it.monthMonth) }
                        fileToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BlueDeep)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

data class TrendItem(val query: String, val count: Int)

fun analyticList(analytics: Map<String, Int>): List<TrendItem> {
    return analytics.map { TrendItem(it.key, it.value) }.sortedByDescending { it.count }
}

@Composable
fun DashboardStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colorAccent: Color,
    modifier: Modifier = Modifier
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    Card(
        modifier = modifier
            .glassmorphic(16f, isDark),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = if (isDark) Color.White.copy(alpha = 0.6f) else TextGrey,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFFA78BFA) else colorAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) Color.White else BlueDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FileReceiptRow(
    file: UploadFile,
    onDeleteRequested: () -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val dateString = remember(file.uploadTime) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        sdf.format(Date(file.uploadTime))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .glassmorphic(16f, isDark),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(0.8f)) {
                Text(
                    text = file.fileName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = file.monthMonth,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color(0xFFA78BFA) else BlueDeep,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${file.recordCount} rows",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Imported: $dateString",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
            IconButton(
                onClick = onDeleteRequested,
                modifier = Modifier.weight(0.2f)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = if (isDark) Color(0xFFF87171) else PurpleSoft
                )
            }
        }
    }
}


// ---------------- UPLOAD TAB CONTENT ----------------
@Composable
fun UploadTabContent(viewModel: SearchViewModel) {
    val context = LocalContext.current
    val activeTasks by viewModel.activeUploads.collectAsStateWithLifecycle()
    val uploadMonth by viewModel.uploadMonthSelected.collectAsStateWithLifecycle()
    val uploadedFiles by viewModel.allUploadedFiles.collectAsStateWithLifecycle()
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val activeAccent = if (isDark) Color(0xFFA78BFA) else BlueDeep
    val bodyText = if (isDark) Color.White else TextDark
    val subText = if (isDark) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant

    var showMonthDropdown by remember { mutableStateOf(false) }
    var batchPriority by remember { mutableStateOf("HIGH (P0)") }

    // Dynamic list of months
    val monthSchedules = remember {
        val list = mutableListOf<String>()
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.US)
        for (i in -2..4) {
            val c = Calendar.getInstance()
            c.add(Calendar.MONTH, i)
            list.add(sdf.format(c.time))
        }
        list
    }



    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.uploadFiles(context, uris)
        }
    }

    // Pulsing animations for dropzone
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section: TARGET SCHEDULE
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "TARGET SCHEDULE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = activeAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Dispatch Date Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showMonthDropdown = true }
                            .glassmorphic(16f, isDark),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "DISPATCH DATE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = activeAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = uploadMonth.uppercase(Locale.US),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = bodyText
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Calendar",
                                tint = subText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Attach drop-down menu alignment
                        DropdownMenu(
                            expanded = showMonthDropdown,
                            onDismissRequest = { showMonthDropdown = false }
                        ) {
                            monthSchedules.forEach { month ->
                                DropdownMenuItem(
                                    text = { Text(month) },
                                    onClick = {
                                        viewModel.selectUploadMonth(month)
                                        showMonthDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Batch Priority Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                batchPriority = when (batchPriority) {
                                    "HIGH (P0)" -> "MEDIUM (P1)"
                                    "MEDIUM (P1)" -> "LOW (P2)"
                                    else -> "HIGH (P0)"
                                }
                            }
                            .glassmorphic(16f, isDark),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "BATCH PRIORITY",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = activeAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = batchPriority,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = bodyText
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.PriorityHigh,
                                contentDescription = "Priority",
                                tint = subText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section: DATA UPLOAD
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "DATA UPLOAD",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = activeAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clickable { launcher.launch("*/*") }
                        .testTag("file_upload_zone"),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = if (isDark) {
                                        listOf(
                                            Color(0x2E111827),
                                            Color(0x591F2937)
                                        )
                                    } else {
                                        listOf(
                                            Color(0xB2FFFFFF),
                                            Color(0x73E2E8F0)
                                        )
                                    }
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = if (isDark) {
                                        listOf(
                                            Color.White.copy(alpha = 0.25f),
                                            Color.White.copy(alpha = 0.03f)
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.8f),
                                            Color.White.copy(alpha = 0.2f)
                                        )
                                    }
                                ),
                                shape = RoundedCornerShape(32.dp)
                            )
                            .padding(24.dp)
                    ) {
                        // Technical labels in top-left
                        Column(
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Text(
                                text = "SOURCE BTN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = if (isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "V.02",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                ),
                                color = if (isDark) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.35f)
                            )
                        }

                        // The center row containing the circular upload button and wide upload pill button
                        Row(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth(0.95f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Glass Button
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = if (isDark) {
                                                listOf(
                                                    Color.White.copy(alpha = 0.12f),
                                                    Color.White.copy(alpha = 0.04f)
                                                )
                                            } else {
                                                listOf(
                                                    Color.White.copy(alpha = 0.8f),
                                                    Color.White.copy(alpha = 0.35f)
                                                )
                                            }
                                        )
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = if (isDark) 0.6f else 0.95f),
                                                Color.White.copy(alpha = if (isDark) 0.15f else 0.35f)
                                            )
                                        ),
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // Outer highlight ring to emulate skeuomorphic glass edge
                                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = Color.White.copy(alpha = if (isDark) 0.18f else 0.4f),
                                        radius = size.minDimension / 2f - 3f,
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                                    )
                                }
                                
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = "Upload Arrow",
                                    tint = if (isDark) Color.White else BlueDeep,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // Wide Pill Button
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = if (isDark) {
                                                listOf(
                                                    Color.White.copy(alpha = 0.10f),
                                                    Color.White.copy(alpha = 0.03f)
                                                )
                                            } else {
                                                listOf(
                                                    Color.White.copy(alpha = 0.75f),
                                                    Color.White.copy(alpha = 0.3f)
                                                )
                                            }
                                        )
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = if (isDark) 0.55f else 0.9f),
                                                Color.White.copy(alpha = if (isDark) 0.12f else 0.3f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(32.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // Gloss sweep sheen lines
                                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                    val pw = size.width
                                    val ph = size.height
                                    
                                    // Top rim highlight
                                    val crescentPath = Path().apply {
                                        moveTo(16f, ph * 0.4f)
                                        cubicTo(pw * 0.25f, ph * 0.12f, pw * 0.75f, ph * 0.12f, pw - 16f, ph * 0.4f)
                                        lineTo(pw - 16f, ph * 0.05f)
                                        lineTo(16f, ph * 0.05f)
                                        close()
                                    }
                                    drawPath(
                                        path = crescentPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = if (isDark) 0.12f else 0.35f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Upload Manifests",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = if (isDark) Color.White.copy(alpha = 0.9f) else BlueDeep
                                    )
                                }
                            }
                        }
                        
                        // Small helper text at bottom-right of the drop zone
                        Text(
                            text = "CSV • JSON • XLSX (MAX 50MB)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            color = if (isDark) Color.White.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.4f),
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }
                }
            }
        }

        // Section: ACTIVE PROCESSING
        item {
            val totalSuccessCount = 142 + activeTasks.count { it.status == "Completed" }
            val totalFailedCount = 3 + activeTasks.count { it.status == "Failed" }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE PROCESSING",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = activeAccent
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Success Pill
                    Row(
                        modifier = Modifier
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(0xFF22C55E).copy(alpha = 0.12f))
                            .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.25f), androidx.compose.foundation.shape.CircleShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xFF22C55E))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$totalSuccessCount SUCCESS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            ),
                            color = Color(0xFF4ADE80)
                        )
                    }

                    // Failed Pill
                    Row(
                        modifier = Modifier
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.25f), androidx.compose.foundation.shape.CircleShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$totalFailedCount FAILED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            ),
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }
            }
        }

        // Active files rendering. We show real activeTasks.
        if (activeTasks.isNotEmpty()) {
            items(activeTasks, key = { it.id }) { task ->
                TaskProgressCard(task = task, onDismiss = { viewModel.dismissTask(task.id) })
            }
        }

        // Section: PROCESSED BATCHES
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROCESSED BATCHES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = activeAccent
                )
                TextButton(
                    onClick = {
                        viewModel.wipeAllData()
                    }
                ) {
                    Text(
                        text = "CLEAR ALL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = activeAccent
                    )
                }
            }
        }

        // Combined History rendering: real uploaded database files
        if (uploadedFiles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .glassmorphic(16f, isDark),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No processed batches in registry",
                            style = MaterialTheme.typography.bodyMedium,
                            color = subText
                        )
                    }
                }
            }
        } else {
            // Render real DB batches first
            items(uploadedFiles, key = { "real_" + it.id }) { file ->
                val dateString = remember(file.uploadTime) {
                    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US)
                    sdf.format(Date(file.uploadTime))
                }
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassmorphic(16f, isDark),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left side success checkmark
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xFF22C55E).copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = Color(0xFF22C55E),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Middle column info
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "BATCH_#${file.id}_${file.fileName.uppercase(Locale.ROOT)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = bodyText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(Color(0xFF22C55E).copy(alpha = 0.12f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "SUCCESS",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = Color(0xFF4ADE80)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Completed ${timeAgo(file.uploadTime)} • ${file.recordCount} Records • ${file.markedCount} Marked",
                                style = MaterialTheme.typography.labelSmall,
                                color = subText
                            )
                        }

                        // Right side Delete and Download
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                viewModel.exportUpdatedFile(context, file.id)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = "Download batch with marks",
                                    tint = activeAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteFileFromDb(file.id, file.fileName, file.monthMonth) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete from DB",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskProgressCard(task: UploadTask, onDismiss: () -> Unit) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val activeAccent = if (isDark) Color(0xFFA78BFA) else BlueDeep
    val bodyText = if (isDark) Color.White else TextDark
    val subText = if (isDark) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .glassmorphic(16f, isDark),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(0.8f)
                ) {
                    Icon(
                        imageVector = when (task.status) {
                            "Completed" -> Icons.Default.CheckCircle
                            "Failed" -> Icons.Default.Warning
                            else -> Icons.Default.Refresh
                        },
                        contentDescription = "Status",
                        tint = when (task.status) {
                            "Completed" -> SuccessGreen
                            "Failed" -> activeAccent
                            else -> if (isDark) Color(0xFFA78BFA) else PurpleSoft
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = task.fileName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = bodyText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (task.status == "Completed" || task.status == "Failed") {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close, 
                            contentDescription = "Close", 
                            tint = subText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (task.status == "Processing" || task.status == "Queued") {
                LinearProgressIndicator(
                    progress = { task.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = activeAccent,
                    trackColor = activeAccent.copy(alpha = 0.15f),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (task.status == "Processing") "Extracting registry fields..." else "Queue pending...",
                        style = MaterialTheme.typography.bodySmall,
                        color = subText
                    )
                    Text(
                        text = "${(task.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = activeAccent
                    )
                }
            } else if (task.status == "Failed") {
                Text(
                    text = task.errorMessage ?: "Parsing failure",
                    style = MaterialTheme.typography.bodySmall,
                    color = activeAccent,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Text(
                    text = "Parsed successfully!",
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Custom simple dashed-border modifier drawer
fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Float = 4f,
    dashLength: Float = 15f,
    gapLength: Float = 10f,
    cornerRadius: Float = 48f
): Modifier = this.drawBehind {
    val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
        width = strokeWidth,
        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
            floatArrayOf(dashLength, gapLength), 0f
        )
    )
    drawRoundRect(
        color = color,
        style = stroke,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius)
    )
}



fun timeAgo(millis: Long): String {
    val diff = System.currentTimeMillis() - millis
    if (diff < 0) return "just now"
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    return when {
        seconds < 60 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        else -> "${days}d ago"
    }
}


// ---------------- SLIDE-UP DETAIL SHEET ----------------
@Composable
fun SlideUpDetailContent(
    record: VehicleRecord,
    onClose: () -> Unit,
    onToggleMark: (VehicleRecord) -> Unit = {},
    onExportExcel: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val activeAccent = if (isDark) Color(0xFFA78BFA) else BlueDeep
    val bodyText = if (isDark) Color.White else TextDark
    val subText = if (isDark) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
    val cardBg = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.05f)

    val dynamicFields = remember(record.extraFieldsJson) {
        try {
            val moshi = Moshi.Builder().build()
            val type = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
            val adapter = moshi.adapter<Map<String, String>>(type)
            adapter.fromJson(record.extraFieldsJson) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    // Extract dynamic mobile/phone number if present for custom representation
    val mobileField = remember(dynamicFields) {
        dynamicFields.entries.firstOrNull { 
            val k = it.key.lowercase(Locale.ROOT)
            k.contains("mobile") || k.contains("phone") || k.contains("contact") || k.contains("tel") || k.contains("phn")
        }
    }
    
    val remainingFields = remember(dynamicFields, mobileField) {
        if (mobileField != null) {
            dynamicFields.filterKeys { it != mobileField.key }
        } else {
            dynamicFields
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Handle anchor pull-down graphic
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(48.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (isDark) Color.White.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.15f))
                .clickable { onClose() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Full Detail Header Title Block
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Vehicle Intelligence Record",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = bodyText
                )
                Text(
                    text = "Full extracted metadata fields & permanent status",
                    style = MaterialTheme.typography.bodySmall,
                    color = subText
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close sheet", tint = bodyText)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Permanent Record Marking & Export Actions Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (record.isMarked) {
                            if (isDark) Color(0xFF064E3B).copy(alpha = 0.7f) else Color(0xFFD1FAE5)
                        } else {
                            if (isDark) Color(0xFF1E293B).copy(alpha = 0.7f) else Color(0xFFF1F5F9)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (record.isMarked) Color(0xFF10B981) else (if (isDark) Color.White.copy(alpha = 0.1f) else BorderLight)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (record.isMarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    tint = if (record.isMarked) Color(0xFF10B981) else subText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (record.isMarked) "RECORD IS MARKED (MARKED)" else "RECORD NOT MARKED",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (record.isMarked) (if (isDark) Color(0xFF34D399) else Color(0xFF065F46)) else bodyText
                                )
                            }

                            Button(
                                onClick = { onToggleMark(record) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (record.isMarked) Color(0xFFEF4444) else Color(0xFF10B981),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (record.isMarked) "Unmark" else "Mark Record",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (record.isMarked) {
                                "This record has a MARKED tag written to the file schema. Export the file to share or re-upload anytime."
                            } else {
                                "Click Mark Record to permanently tag this record with a dedicated MARKED column in the Excel/CSV dataset."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = subText
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onExportExcel(false) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export .xlsx", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }

                            OutlinedButton(
                                onClick = { onExportExcel(true) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export .csv", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }

            if (record.agreementNo.isNotEmpty()) {
                item {
                    DetailDisplayCard(
                        label = record.agreementColName.ifEmpty { "AGREEMENT NUMBER" }.uppercase(Locale.ROOT),
                        value = record.agreementNo,
                        icon = Icons.Default.ReceiptLong,
                        onCopy = { copyToClipboard(context, "AgreementNo", record.agreementNo) }
                    )
                }
            }
            item {
                DetailDisplayCard(
                    label = record.registrationColName.ifEmpty { "REGISTRATION NUMBER" }.uppercase(Locale.ROOT),
                    value = if (record.registrationNoOriginal.isEmpty()) "Unavailable" else record.registrationNoOriginal,
                    icon = Icons.Default.DirectionsCar,
                    onCopy = { copyToClipboard(context, "RegistrationNo", record.registrationNoOriginal) }
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailDisplayCard(
                        label = record.engineColName.ifEmpty { "ENGINE NUMBER" }.uppercase(Locale.ROOT),
                        value = if (record.engineNoOriginal.isNotEmpty()) record.engineNoOriginal else (if (record.engineNo.isNotEmpty()) record.engineNo else "Unavailable"),
                        icon = Icons.Default.Settings,
                        onCopy = { copyToClipboard(context, "EngineNo", record.engineNoOriginal.ifEmpty { record.engineNo }) },
                        modifier = Modifier.weight(1f)
                    )
                    DetailDisplayCard(
                        label = record.chassisColName.ifEmpty { "CHASSIS NUMBER" }.uppercase(Locale.ROOT),
                        value = if (record.chassisNoOriginal.isNotEmpty()) record.chassisNoOriginal else (if (record.chassisNo.isNotEmpty()) record.chassisNo else "Unavailable"),
                        icon = Icons.Default.Pin,
                        onCopy = { copyToClipboard(context, "ChassisNo", record.chassisNoOriginal.ifEmpty { record.chassisNo }) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailDisplayCard(
                        label = "OWNER FULL NAME",
                        value = if (record.ownerName.isEmpty()) "Unavailable" else record.ownerName,
                        icon = Icons.Default.Person,
                        onCopy = { copyToClipboard(context, "OwnerName", record.ownerName) },
                        modifier = Modifier.weight(1f)
                    )
                    DetailDisplayCard(
                        label = "VEHICLE MODEL",
                        value = if (record.vehicleModel.isEmpty()) "Unavailable" else record.vehicleModel,
                        icon = Icons.Default.DirectionsCar,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Mobile number representation if present in sheet
            if (mobileField != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DetailDisplayCard(
                            label = mobileField.key.uppercase(Locale.ROOT),
                            value = mobileField.value,
                            icon = Icons.Default.Phone,
                            onCopy = { copyToClipboard(context, mobileField.key, mobileField.value) },
                            modifier = Modifier.weight(1f)
                        )

                        if (mobileField.value.isNotEmpty() && mobileField.value != "Unavailable") {
                            Button(
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + mobileField.value.trim())).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    try {
                                        context.startActivity(dialIntent)
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(
                                            context,
                                            "No application to place calls",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = activeAccent,
                                    contentColor = if (isDark) Color(0xFF1E1B4B) else Color.White
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(82.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Call phone number",
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Call",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailDisplayCard(
                        label = "REGISTERED ADDRESS",
                        value = if (record.address.isEmpty()) "Unavailable" else record.address,
                        icon = Icons.Default.LocationOn,
                        modifier = Modifier.weight(1f)
                    )

                    if (record.address.isNotEmpty() && record.address != "Unavailable") {
                        Button(
                            onClick = {
                                val mapUri = Uri.parse("geo:0,0?q=" + Uri.encode(record.address))
                                val mapIntent = Intent(Intent.ACTION_VIEW, mapUri).apply {
                                    setPackage("com.google.android.apps.maps")
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                try {
                                    context.startActivity(mapIntent)
                                } catch (e: Exception) {
                                    try {
                                        val fallbackIntent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(record.address))
                                        ).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(fallbackIntent)
                                    } catch (ex: Exception) {
                                        android.widget.Toast.makeText(
                                            context,
                                            "No application can handle navigation or map viewing",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = activeAccent,
                                contentColor = if (isDark) Color(0xFF1E1B4B) else Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .height(82.dp) // Perfectly matches touch targets
                                .padding(top = 0.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Navigation,
                                    contentDescription = "Navigate",
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Navigate",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Render Dynamic Extracted Columns
            if (remainingFields.isNotEmpty()) {
                item {
                    Text(
                        text = "Dynamic Header Fields",
                        style = MaterialTheme.typography.labelMedium,
                        color = bodyText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                }

                items(remainingFields.entries.toList()) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(0.8f)) {
                                Text(
                                    text = entry.key.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subText,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = entry.value,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = bodyText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = { copyToClipboard(context, entry.key, entry.value) },
                                modifier = Modifier
                                    .size(24.dp)
                                    .weight(0.2f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Copy text",
                                    tint = subText,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailDisplayCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onCopy: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bodyText = if (isDark) Color.White else TextDark
    val subText = if (isDark) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
    val cardBg = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.05f)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = bodyText, modifier = Modifier.size(18.dp))
                if (onCopy != null && value != "Unavailable") {
                    IconButton(onClick = onCopy, modifier = Modifier.size(20.dp)) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Copy", tint = subText, modifier = Modifier.size(12.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = subText, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                fontWeight = FontWeight.Bold,
                color = bodyText,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    if (text.isEmpty() || text == "Unavailable") return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    android.widget.Toast.makeText(context, "$label Copied!", android.widget.Toast.LENGTH_SHORT).show()
}

@Composable
fun MarkedRecordsTab(viewModel: SearchViewModel) {
    val context = LocalContext.current
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val markedRecords by viewModel.filteredMarkedRecords.collectAsState()
    val searchQuery by viewModel.markedSearchQuery.collectAsState()

    val totalRecords by viewModel.totalRecords.collectAsState()
    val totalMarked by viewModel.totalMarked.collectAsState()
    val unmarkedCount by viewModel.unmarkedRecordsCount.collectAsState()
    val markedPercentage by viewModel.markedPercentage.collectAsState()

    val surfaceBg = if (isDark) Color(0xFF0F172A).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.85f)
    val textPrimary = if (isDark) Color.White else TextDark
    val textSecondary = if (isDark) Color.White.copy(alpha = 0.65f) else TextGrey
    val accentGreen = Color(0xFF10B981)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Summary Card with MARKED RECORDS header & Dynamic Stats
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(24.dp), ambientColor = Color(0xFF10B981).copy(alpha = 0.2f)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceBg),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF10B981).copy(alpha = 0.3f) else Color(0xFF10B981).copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF10B981), Color(0xFF059669))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "MARKED RECORDS",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = textPrimary
                                )
                                Text(
                                    text = "Single Source of Truth",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Total Marked Dynamic Label
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "Total Marked: $totalMarked",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = accentGreen,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Marking Dashboard Summary 4-card Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MarkingStatMiniCard(
                            label = "Total Records",
                            value = "%,d".format(totalRecords),
                            icon = Icons.Default.DirectionsCar,
                            accent = BlueDeep,
                            modifier = Modifier.weight(1f)
                        )
                        MarkingStatMiniCard(
                            label = "Marked",
                            value = "%,d".format(totalMarked),
                            icon = Icons.Default.Bookmark,
                            accent = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MarkingStatMiniCard(
                            label = "Unmarked",
                            value = "%,d".format(unmarkedCount),
                            icon = Icons.Default.BookmarkBorder,
                            accent = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                            modifier = Modifier.weight(1f)
                        )
                        MarkingStatMiniCard(
                            label = "Marked Ratio",
                            value = markedPercentage,
                            icon = Icons.Default.Analytics,
                            accent = Color(0xFF8B5CF6),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Search Marked Records Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setMarkedSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_marked_input"),
                placeholder = {
                    Text(
                        "Search Marked Records (Reg, Engine, Chassis, Name...)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Marked",
                        tint = accentGreen
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setMarkedSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = textSecondary
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentGreen,
                    unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.12f),
                    focusedContainerColor = surfaceBg,
                    unfocusedContainerColor = surfaceBg
                ),
                singleLine = true
            )
        }

        // 3. Export Buttons (XLSX & CSV)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.exportMarkedRecords(context, asCsv = false) },
                    enabled = totalMarked > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("export_marked_xlsx_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981),
                        disabledContainerColor = Color(0xFF10B981).copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Export Excel (.xlsx)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.exportMarkedRecords(context, asCsv = true) },
                    enabled = totalMarked > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("export_marked_csv_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (totalMarked > 0) Color(0xFF10B981) else Color.Gray.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = null,
                        tint = if (totalMarked > 0) accentGreen else textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Export CSV (.csv)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (totalMarked > 0) (if (isDark) Color.White else TextDark) else textSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        // 4. Marked Records List Title & Count
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MARKED RECORD LIST",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                    color = textPrimary
                )
                Text(
                    text = "Showing ${markedRecords.size} of $totalMarked",
                    style = MaterialTheme.typography.labelSmall,
                    color = textSecondary
                )
            }
        }

        // 5. Marked Records Items or Empty State
        if (markedRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(accentGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = accentGreen,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No Matching Marked Records" else "No Marked Records Yet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) 
                                "Try searching for a different registration number, engine, chassis, or customer name." 
                            else 
                                "Search for vehicle records in the Search tab and tap the Mark icon to add records here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(markedRecords.size, key = { markedRecords[it].id }) { index ->
                val record = markedRecords[index]
                MarkedRecordItemCard(
                    serialNumber = index + 1,
                    record = record,
                    onClick = { viewModel.showDetails(record) },
                    onToggleMark = { viewModel.toggleMarkRecord(record) }
                )
            }
        }
    }
}

@Composable
fun MarkingStatMiniCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bg = if (isDark) Color(0xFF1E293B).copy(alpha = 0.7f) else Color(0xFFF1F5F9).copy(alpha = 0.9f)
    val textPrimary = if (isDark) Color.White else TextDark
    val textSecondary = if (isDark) Color.White.copy(alpha = 0.6f) else TextGrey

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = textSecondary,
                    maxLines = 1
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
                    color = textPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MarkedRecordItemCard(
    serialNumber: Int,
    record: VehicleRecord,
    onClick: () -> Unit,
    onToggleMark: () -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val surfaceBg = if (isDark) Color(0xFF1E293B).copy(alpha = 0.7f) else Color.White.copy(alpha = 0.95f)
    val textPrimary = if (isDark) Color.White else TextDark
    val textSecondary = if (isDark) Color.White.copy(alpha = 0.6f) else TextGrey
    val accentGreen = Color(0xFF10B981)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("marked_record_item_${record.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceBg),
        border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.06f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Serial Badge, Customer Name, Marked Badge & Unmark action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BlueDeep.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "#$serialNumber",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                            color = BlueDeep,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = if (record.ownerName.isNotEmpty()) record.ownerName else "Customer / Owner",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentGreen.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, accentGreen.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "✓ MARKED",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                            color = accentGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleMark,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = "Unmark Record",
                            tint = accentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vehicle Registration & Agreement Number Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (record.registrationNoOriginal.isNotEmpty()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VEHICLE / REG NO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = textSecondary
                        )
                        Text(
                            text = record.registrationNoOriginal,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isDark) Color(0xFF67E8F9) else Color(0xFF0369A1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (record.agreementNo.isNotEmpty()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AGREEMENT NO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = textSecondary
                        )
                        Text(
                            text = record.agreementNo,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Engine No & Chassis No Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (record.engineNoOriginal.isNotEmpty()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ENGINE NO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = textSecondary
                        )
                        Text(
                            text = record.engineNoOriginal,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (record.chassisNoOriginal.isNotEmpty()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CHASSIS NO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = textSecondary
                        )
                        Text(
                            text = record.chassisNoOriginal,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Extra metadata tags row (Model / Branch / DPD / Address)
            val extraFields = remember(record.extraFieldsJson) {
                if (record.extraFieldsJson.isEmpty() || record.extraFieldsJson == "{}") {
                    emptyMap<String, String>()
                } else {
                    try {
                        val obj = org.json.JSONObject(record.extraFieldsJson)
                        val map = mutableMapOf<String, String>()
                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            val v = obj.optString(key, "").trim()
                            if (v.isNotEmpty()) {
                                map[key] = v
                            }
                        }
                        map
                    } catch (e: Exception) {
                        emptyMap()
                    }
                }
            }

            val model = record.vehicleModel.ifEmpty { extraFields["MODEL"] ?: "" }
            val branch = (extraFields["BRANCH"] ?: extraFields["ZONE"]) ?: ""
            val dpd = (extraFields["DPD"] ?: extraFields["BUCKET"]) ?: ""
            val status = (extraFields["STATUS"] ?: extraFields["FINAL STATUS"]) ?: ""

            if (model.isNotEmpty() || branch.isNotEmpty() || dpd.isNotEmpty() || status.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (model.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.06f)
                            ) {
                                Text(
                                    text = "Model: $model",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = textSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (branch.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.06f)
                            ) {
                                Text(
                                    text = "Branch: $branch",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = textSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (dpd.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = WarningOrange.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "DPD: $dpd",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = WarningOrange,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (status.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BlueDeep.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Status: $status",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = BlueDeep,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Universal Unmark Confirmation Modal Dialog
 * Used everywhere across the app (Search Results, Marked Records, SlideUp Detail sheet, etc.)
 */
@Composable
fun UnmarkConfirmationDialog(
    record: VehicleRecord,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val dialogBg = if (isDark) Color(0xFF1E293B) else Color.White
    val textPrimary = if (isDark) Color.White else TextDark
    val textSecondary = if (isDark) Color.White.copy(alpha = 0.75f) else TextGrey

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("unmark_confirmation_dialog"),
        shape = RoundedCornerShape(24.dp),
        containerColor = dialogBg,
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(
                        if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.35f) else Color(0xFFFEE2E2)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkBorder,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = "Are you sure you want to unmark this record?",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = textPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Record Identifier Pill
                val identifier = record.registrationNoOriginal.ifEmpty {
                    record.agreementNo.ifEmpty {
                        record.chassisNoOriginal.ifEmpty {
                            record.ownerName.ifEmpty { "Record #${record.id}" }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = identifier,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isDark) Color(0xFF60A5FA) else BlueDeep
                        )
                        if (record.ownerName.isNotEmpty() && record.ownerName != identifier) {
                            Text(
                                text = " • ${record.ownerName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "This record will be removed from your marked records list. You can mark it again later if needed.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = textSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEF4444),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_unmark_button")
            ) {
                Text(
                    text = "Yes, Unmark",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.15f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = textPrimary
                ),
                modifier = Modifier.testTag("cancel_unmark_button")
            ) {
                Text("Cancel")
            }
        }
    )
}

