package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Official Light-Only Palette matching the Directorate Mockup + Eagle Emblem

// Primary: Deep Pine Emerald (#193F42 from mockup)
val EmeraldPrimary = Color(0xFF193F42)
val EmeraldLight = Color(0xFF245559)
val EmeraldDark = Color(0xFF102B2D)
val EmeraldContainer = Color(0xFFE3EFEC)

// Secondary: Turquoise / Teal Icons (#2B6B66 / #0E9AA7)
val TurquoiseSecondary = Color(0xFF26736E)
val TurquoiseLight = Color(0xFF39928C)
val TurquoiseContainer = Color(0xFFE8F2EF)

// Accent & Borders: Wheat / Golden Eagle (#C8A65C)
val WheatAccent = Color(0xFFC8A65C)
val WheatLight = Color(0xFFFBF0D9)
val WheatBorder = Color(0xFFE2DDD1)
val WheatDark = Color(0xFF8A6017)

// High-Contrast Text: Forest (#132A1E)
val ForestText = Color(0xFF132A1E)
val ForestTextMuted = Color(0xFF4F615A)

// Light Ivory Backgrounds (#F2F2EA from mockup)
val IvoryBackground = Color(0xFFF2F2EA)
val IvorySurface = Color(0xFFFFFFFF)
val IvorySurfaceVariant = Color(0xFFEAEAE1)
val NavBarSurface = Color(0xFFFAFBF8)

// Alerts & Rejections: Burgundy (محصور بالتنبيهات والرفض)
val BurgundyAlert = Color(0xFF8B1E3F)
val BurgundyAlertBg = Color(0xFFFBE7ED)
val BurgundyAlertBorder = Color(0xFFD98FA4)

// Semantic Status Colors
val StatusApprovedBg = Color(0xFFD9F3E7)
val StatusApprovedText = Color(0xFF126B4A)

val StatusPendingBg = WheatLight
val StatusPendingText = WheatDark

val StatusDeptApprovedBg = TurquoiseContainer
val StatusDeptApprovedText = TurquoiseSecondary

val StatusRejectedBg = BurgundyAlertBg
val StatusRejectedText = BurgundyAlert

val StatusCancelledBg = Color(0xFFECECE4)
val StatusCancelledText = ForestTextMuted

val StatusOfflineBg = BurgundyAlertBg
val StatusOfflineText = BurgundyAlert
