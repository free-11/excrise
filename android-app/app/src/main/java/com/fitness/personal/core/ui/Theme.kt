package com.fitness.personal.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── 亮色常量（用于 colorScheme 定义，不可变） ──
private val LtInk = Color(0xFF172018)
private val LtLeaf = Color(0xFF3F6B4B)
private val LtCanvas = Color(0xFFF4F5F0)
private val LtSoftGreen = Color(0xFFE2ECE2)

// ── 暗色常量 ──
private val DkInk = Color(0xFFE8ECE4)
private val DkLeaf = Color(0xFF5A9470)
private val DkCanvas = Color(0xFF0F1410)
private val DkSoftGreen = Color(0xFF1C3020)

// ── 主题自适应存取器（在 @Composable 上下文中使用） ──
@Composable
internal fun appInk() = if (isSystemInDarkTheme()) DkInk else LtInk
@Composable
internal fun appLeaf() = if (isSystemInDarkTheme()) DkLeaf else LtLeaf
@Composable
internal fun appCanvas() = if (isSystemInDarkTheme()) DkCanvas else LtCanvas
@Composable
internal fun appSoftGreen() = if (isSystemInDarkTheme()) DkSoftGreen else LtSoftGreen

/** 等宽数字（tabular figures）：数据展示对齐更专业 */
internal val Numbers = TextStyle(fontFeatureSettings = "tnum")

private val MyLifeColors = lightColorScheme(
    primary = LtLeaf,
    onPrimary = Color.White,
    primaryContainer = LtSoftGreen,
    onPrimaryContainer = LtInk,
    secondary = Color(0xFF687468),
    onSecondary = Color.White,
    background = LtCanvas,
    onBackground = LtInk,
    surface = Color(0xFFFCFCF8),
    onSurface = LtInk,
    surfaceVariant = Color(0xFFE8ECE5),
    onSurfaceVariant = Color(0xFF596258),
    outline = Color(0xFFD3D9D1),
    outlineVariant = Color(0xFFE2E6E0),
    error = Color(0xFFB3473D),
    errorContainer = Color(0xFFF9E4DF)
)

private val MyLifeTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
)

private val MyLifeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

private val DarkColors = darkColorScheme(
    primary = DkLeaf,
    onPrimary = Color.White,
    primaryContainer = DkSoftGreen,
    onPrimaryContainer = DkInk,
    secondary = Color(0xFF8A968A),
    onSecondary = Color(0xFF172018),
    background = DkCanvas,
    onBackground = DkInk,
    surface = Color(0xFF171E18),
    onSurface = DkInk,
    surfaceVariant = Color(0xFF222A25),
    onSurfaceVariant = Color(0xFFB8C0B8),
    outline = Color(0xFF4A544A),
    outlineVariant = Color(0xFF2A342A),
    error = Color(0xFFFF8A7A),
    errorContainer = Color(0xFF5C2417)
)

@Composable
internal fun MyLifeTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else MyLifeColors,
        typography = MyLifeTypography,
        shapes = MyLifeShapes,
        content = content
    )
}
