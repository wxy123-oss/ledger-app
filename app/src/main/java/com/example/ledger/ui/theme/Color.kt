package com.example.ledger.ui.theme

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

// ── 品牌色（暖调琥珀系） ──
@Stable val Primary = Color(0xFFC5793D.toInt())
@Stable val OnPrimary = Color(0xFFFFFFFF.toInt())
@Stable val PrimaryContainer = Color(0xFFFFE8D6.toInt())
@Stable val OnPrimaryContainer = Color(0xFF3E2000.toInt())

@Stable val Secondary = Color(0xFF6F7D5E.toInt())
@Stable val OnSecondary = Color(0xFFFFFFFF.toInt())
@Stable val SecondaryContainer = Color(0xFFEFF2E8.toInt())
@Stable val OnSecondaryContainer = Color(0xFF1B2611.toInt())

@Stable val Tertiary = Color(0xFFC4796B.toInt())
@Stable val OnTertiary = Color(0xFFFFFFFF.toInt())
@Stable val TertiaryContainer = Color(0xFFFFDAD3.toInt())
@Stable val OnTertiaryContainer = Color(0xFF410200.toInt())

@Stable val Error = Color(0xFFBA1A1A.toInt())
@Stable val OnError = Color(0xFFFFFFFF.toInt())
@Stable val ErrorContainer = Color(0xFFFFDAD6.toInt())
@Stable val OnErrorContainer = Color(0xFF410002.toInt())

// ── 表层色 ──
@Stable val Background = Color(0xFFFCF9F5.toInt())
@Stable val OnBackground = Color(0xFF1E1B18.toInt())
@Stable val Surface = Color(0xFFFFFFFF.toInt())
@Stable val OnSurface = Color(0xFF1E1B18.toInt())
@Stable val SurfaceVariant = Color(0xFFF2EFEB.toInt())
@Stable val OnSurfaceVariant = Color(0xFF494540.toInt())
@Stable val Outline = Color(0xFFC5BFB6.toInt())
@Stable val OutlineVariant = Color(0xFFE5E0D8.toInt())
@Stable val SurfaceTint = Color(0xFFC5793D.toInt())

// ── 深色主题 ──
@Stable val DarkBackground = Color(0xFF1B1815.toInt())
@Stable val DarkOnBackground = Color(0xFFE9E1D7.toInt())
@Stable val DarkSurface = Color(0xFF282521.toInt())
@Stable val DarkOnSurface = Color(0xFFE9E1D7.toInt())
@Stable val DarkSurfaceVariant = Color(0xFF4A4540.toInt())
@Stable val DarkOnSurfaceVariant = Color(0xFFCCC4BA.toInt())

// ── 预算环语义色 ──
@Stable val BudgetSafe = Color(0xFF5B8C5A.toInt())
@Stable val BudgetWarning = Color(0xFFD4A03C.toInt())
@Stable val BudgetDanger = Color(0xFFC6543E.toInt())

// ── 工具函数 ──
fun parseCategoryColor(hex: String?, fallback: Color = Primary): Color {
    val h = hex ?: return fallback
    return try {
        Color(android.graphics.Color.parseColor(h))
    } catch (_: Exception) { fallback }
}
