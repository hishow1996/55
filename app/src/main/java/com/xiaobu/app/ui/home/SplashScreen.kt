package com.xiaobu.app.ui.home

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * 启动闪屏：本身不画东西，透出启动窗口背景（drawable/splash_window，白底 + 大纲圆点图案）。
 * 图案只由一处绘制，从点开应用到进首页位置不会跳动。
 */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val window = (LocalContext.current as? Activity)?.window
    // 过渡动画结束、闪屏移出界面后，把窗口背景换回纯白，避免键盘弹出等时刻露出图案。
    DisposableEffect(Unit) {
        onDispose { window?.setBackgroundDrawableResource(android.R.color.white) }
    }
    LaunchedEffect(Unit) {
        delay(300)
        onDone()
    }
    Box(modifier = Modifier.fillMaxSize())
}
