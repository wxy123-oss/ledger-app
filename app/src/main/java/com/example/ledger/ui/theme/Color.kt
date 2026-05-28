package com.example.ledger.ui.theme

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

// ── 品牌色（暖调琥珀系） ──
@Stable val Primary = Color(0xFFC5793D)
@Stable val OnPrimary = Color(0xFFFFFFFF)
@Stable val PrimaryContainer = Color(0xFFFFE8D6)
@Stable val OnPrimaryContainer = Color(0xFF3E2000)

@Stable val Secondary = Color(0xFF6F7D5E)
@Stable val OnSecondary = Color(0xFFFFFFFF)
@Stable val SecondaryContainer = Color(0xFFEFF2E8)
@Stable val OnSecondaryContainer = Color(0xFF1B2611)

@Stable val Tertiary = Color(0xFFC4796B)
@Stable val OnTertiary = Color(0xFFFFFFFF)
@Stable val TertiaryContainer = Color(0xFFFFDAD3)
@Stable val OnTertiaryContainer = Color(0xFF410200)

@Stable val Error = Color(0xFFBA1A1A)
@Stable val OnError = Color(0xFFFFFFFF)
@Stable val ErrorContainer = Color(0xFFFFDAD6)
@Stable val OnErrorContainer = Color(0xFF410002)

// ── 表层色 ──
@Stable val Background = Color(0xFFFCF9F5)
@Stable val OnBackground = Color(0xFF1E1B18)
@Stable val Surface = Color(0xFFFFFFFF)
@Stable val OnSurface = Color(0xFF1E1B18)
@Stable val SurfaceVariant = Color(0xFFF2EFEB)
@Stable val OnSurfaceVariant = Color(0xFF494540)
@Stable val Outline = Color(0xFFC5BFB6)
@Stable val OutlineVariant = Color(0xFFE5E0D8)
@Stable val SurfaceTint = Color(0xFFC5793D)

// ── 深色主题 ──
@Stable val DarkBackground = Color(0xFF1B1815)
@Stable val DarkOnBackground = Color(0xFFE9E1D7)
@Stable val DarkSurface = Color(0xFF282521)
@Stable val DarkOnSurface = Color(0xFFE9E1D7)
@Stable val DarkSurfaceVariant = Color(0xFF4A4540)
@Stable val DarkOnSurfaceVariant = Color(0xFFCCC4BA)

// ── 预算环语义色 ──
@Stable val BudgetSafe = Color(0xFF5B8C5A)
@Stable val BudgetWarning = Color(0xFFD4A03C)
@Stable val BudgetDanger = Color(0xFFC6543E)

// ── 工具函数 ──
fun parseCategoryColor(hex: String?, fallback: Color = Primary): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) { fallback }
