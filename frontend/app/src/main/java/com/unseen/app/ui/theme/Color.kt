package com.unseen.app.ui.theme

import androidx.compose.ui.graphics.Color

// The colour tokens from the UNSEEN specification, section 5.
// Nothing outside Theme.kt should read these directly - screens use MaterialTheme.colorScheme.

// Light theme
val LightPrimary = Color(0xFF1C5349)          // Forest Green
val LightOnPrimary = Color(0xFFFFFFFF)
val LightBackground = Color(0xFFF7F6F1)       // Warm Cream
val LightSurface = Color(0xFFFFFFFF)          // White
val LightTextPrimary = Color(0xFF1C2C27)      // Deep Green-Black
val LightTextSecondary = Color(0xFF5E6F67)    // Muted Sage
val LightBorder = Color(0xFFDCE4DC)           // Pale Sage
val LightAccent = Color(0xFFC28E49)           // Warm Gold
val LightError = Color(0xFFB3443C)            // Terracotta
val LightOnError = Color(0xFFFFFFFF)

// Dark theme
val DarkPrimary = Color(0xFF91D4BA)           // Soft Mint
val DarkOnPrimary = Color(0xFF101915)
val DarkBackground = Color(0xFF101915)        // Dark Forest
val DarkSurface = Color(0xFF1C2923)           // Deep Sage
val DarkTextPrimary = Color(0xFFECF3EE)       // Off White
val DarkTextSecondary = Color(0xFFACBEB2)     // Light Sage
val DarkBorder = Color(0xFF38473F)            // Muted Forest
val DarkAccent = Color(0xFFE6B778)            // Light Gold
val DarkError = Color(0xFFF29B93)             // Soft Coral
val DarkOnError = Color(0xFF101915)
