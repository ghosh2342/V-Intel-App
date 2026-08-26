package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush

// Light Theme Colors
val BlueDeep = Color(0xFF2563EB)   // Royal Blue
val PurpleSoft = Color(0xFF8B5CF6) // Soft violet/purple
val LightGreyBg = Color(0xFFF8FAFC) // Sleek slate white
val PureWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF0F172A)   // Modern deep slate text
val TextGrey = Color(0xFF64748B)   // Sleek slate grey
val BorderLight = Color(0xFFE2E8F0) // Clean slate border
val SuccessGreen = Color(0xFF10B981)
val WarningOrange = Color(0xFFF59E0B)

// Brand Gradient
val PrimaryGradient = Brush.linearGradient(
    colors = listOf(BlueDeep, PurpleSoft)
)

// Dark Theme Colors
val DarkBg = Color(0xFF0B0F19)     // Rich deep midnight color
val DarkCard = Color(0xFF151F32)   // Rich dark blue-slate card
val DarkText = Color(0xFFF1F5F9)
val DarkBorder = Color(0xFF1E293B)
