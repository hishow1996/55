package com.xiaobu.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.xiaobu.app.R
import kotlinx.coroutines.delay

/** 启动闪屏：白底 + 方案 A 大纲圆点图案（与启动图标同一图案），无文字。 */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    // 启动只等 300ms（之前固定 800ms，数据早就 ready 也干等，是打开应用慢的一半原因）；
    // 300ms 够闪屏露个脸、首页数据（本地库查询很快）也基本 ready，不会闪白。
    LaunchedEffect(Unit) {
        delay(300)
        onDone()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        // 前景矢量图案已缩小（启动图标边距要求），闪屏图放 120→160dp，
        // 让启动页图案保持约 59dp 宽、与之前 67dp 接近，不显小。
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(160.dp)
        )
    }
}
