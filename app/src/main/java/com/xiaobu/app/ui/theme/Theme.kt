package com.xiaobu.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 设计规范（按幕布 4.3.3 实测值）：主紫 #5856D5，标题黑 #1D1D1F，正文 #16181A。 */
object XiaobuColors {
    val Primary = Color(0xFF5856D5)
    val PrimaryLight = Color(0xFF7D7DFF)
    val TitleBlack = Color(0xFF1D1D1F)
    val TextMain = Color(0xFF16181A)
    val TextSecond = Color(0xFF26282A)
    val TextHint = Color(0xFF8E8E93)
    val TextFaint = Color(0xFF9B9B9B)
    val Divider = Color(0xFFEBECEC)
    val DividerLight = Color(0xFFF0EFEE)
    val Bg = Color(0xFFFFFFFF)
    val BgGrey = Color(0xFFF5F5F5)
    val BgLight = Color(0xFFF7F7F7)
    val CapsuleBg = Color(0xFFEFF0F1)
    val Danger = Color(0xFFEF042A)
    val Danger2 = Color(0xFFF54944)
    val LinkBlue = Color(0xFF3686FF)
    val Gold = Color(0xFF776000)
    val GoldLight = Color(0xFFDAA45A)
    val GoldBg = Color(0xFFFFF6DB)
    val GoldBorder = Color(0xFFF0D9A0)
    val Green = Color(0xFF4EB434)
    // 深色
    val DarkBg = Color(0xFF121212)
    val DarkSurface = Color(0xFF1E1E1E)
    val DarkText = Color(0xFFEDEDEF)
    val DarkHint = Color(0xFF9B9B9B)
    val DarkDivider = Color(0xFF2E2E2E)
}

val LightScheme = lightColorScheme(
    primary = XiaobuColors.Primary,
    onPrimary = Color.White,
    background = XiaobuColors.Bg,
    onBackground = XiaobuColors.TextMain,
    surface = XiaobuColors.Bg,
    onSurface = XiaobuColors.TextMain,
    surfaceVariant = XiaobuColors.BgGrey,
    onSurfaceVariant = XiaobuColors.TextHint,
    outline = XiaobuColors.Divider,
    error = XiaobuColors.Danger
)

val DarkScheme = darkColorScheme(
    primary = XiaobuColors.PrimaryLight,
    onPrimary = Color.White,
    background = XiaobuColors.DarkBg,
    onBackground = XiaobuColors.DarkText,
    surface = XiaobuColors.DarkSurface,
    onSurface = XiaobuColors.DarkText,
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = XiaobuColors.DarkHint,
    outline = XiaobuColors.DarkDivider,
    error = XiaobuColors.Danger2
)

object XiaobuType {
    val DocTitle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = XiaobuColors.TitleBlack)
    val NodeText = TextStyle(fontSize = 16.sp, color = XiaobuColors.TextMain)
    val NodeTextSmall = TextStyle(fontSize = 14.sp, color = XiaobuColors.TextMain)
    val NodeTextLarge = TextStyle(fontSize = 18.sp, color = XiaobuColors.TextMain)
    val Hint = TextStyle(fontSize = 13.sp, color = XiaobuColors.TextHint)
    val ListTitle = TextStyle(fontSize = 16.sp, color = XiaobuColors.TextMain)
    val ListSub = TextStyle(fontSize = 13.sp, color = XiaobuColors.TextHint)
}

data class XiaobuPalette(
    val bg: Color,
    val surface: Color,
    val text: Color,
    val textSecond: Color,
    val hint: Color,
    val divider: Color,
    val capsuleBg: Color,
    /** 功能图标柔和色：浅色 #3D3D3F，深色白 75%（图标精致度打磨）。 */
    val icon: Color,
    val isDark: Boolean
)

val LocalPalette = staticCompositionLocalOf {
    XiaobuPalette(
        bg = XiaobuColors.Bg, surface = XiaobuColors.Bg, text = XiaobuColors.TextMain,
        textSecond = XiaobuColors.TextSecond, hint = XiaobuColors.TextHint,
        divider = XiaobuColors.Divider, capsuleBg = XiaobuColors.CapsuleBg,
        icon = Color(0xFF3D3D3F), isDark = false
    )
}

/**
 * appearance: 0=跟随系统 1=浅色 2=深色。
 */
@Composable
fun XiaobuTheme(appearance: Int = 0, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (appearance) {
        1 -> false
        2 -> true
        else -> systemDark
    }
    val palette = if (dark) {
        XiaobuPalette(
            bg = XiaobuColors.DarkBg, surface = XiaobuColors.DarkSurface,
            text = XiaobuColors.DarkText, textSecond = Color(0xFFBFBFC1),
            hint = XiaobuColors.DarkHint, divider = XiaobuColors.DarkDivider,
            capsuleBg = Color(0xFF2A2A2A), icon = Color.White.copy(alpha = 0.75f), isDark = true
        )
    } else {
        XiaobuPalette(
            bg = XiaobuColors.Bg, surface = XiaobuColors.Bg,
            text = XiaobuColors.TextMain, textSecond = XiaobuColors.TextSecond,
            hint = XiaobuColors.TextHint, divider = XiaobuColors.Divider,
            capsuleBg = XiaobuColors.CapsuleBg, icon = Color(0xFF3D3D3F), isDark = false
        )
    }
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            content = content
        )
    }
}
