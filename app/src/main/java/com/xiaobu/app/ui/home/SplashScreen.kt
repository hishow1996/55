package com.xiaobu.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.xiaobu.app.ui.theme.LocalPalette
import kotlinx.coroutines.delay

/** 启动闪屏：白底 + 小布字标。 */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val palette = LocalPalette.current
    LaunchedEffect(Unit) {
        delay(800)
        onDone()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (palette.isDark) palette.bg else Color.White),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "小布",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = if (palette.isDark) palette.text else Color(0xFF1D1D1F)
        )
    }
}
