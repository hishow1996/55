package com.xiaobu.app.ui.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.R
import com.xiaobu.app.ui.theme.LocalPalette

/**
 * 官方加载转圈（widget_loading_progressbar / facade_progressbar）：
 * 36dp 的圆环，环宽 3dp；sweep 渐变从 3 点钟方向顺时针：白 → 50% 灰（#80666666）→ 一直灰到一圈；
 * 绕中心匀速旋转，一轮 360°→980°（转 620°），ProgressBar 默认时长 3500ms，循环时直接回到起点。
 */
@Composable
fun OfficialSpinner(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "officialSpinner")
    val p by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3500, easing = LinearEasing), RepeatMode.Restart),
        label = "spinnerProgress"
    )
    val gray = remember { Color(0x80666666) }
    Canvas(modifier.size(36.dp)) {
        val th = 3.dp.toPx()
        val c = Offset(size.width / 2f, size.height / 2f)
        val brush = Brush.sweepGradient(0f to Color.White, 0.5f to gray, 1f to gray, center = c)
        rotate(620f * p, c) {
            drawArc(
                brush = brush,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(th / 2f, th / 2f),
                size = Size(size.width - th, size.height - th),
                style = Stroke(th)
            )
        }
    }
}

/**
 * 官方打开文档时的加载页（editor_document_loading）：整页底色，转圈居中（在状态栏以下的区域里居中）。
 * 加载失败（[failed]）时换成官方的失败布局：114dp 占位图 + 提示 + “返回”（紫色 15sp，点它退出）。
 * 加载中不响应点击，系统返回键照常退出。
 */
@Composable
fun DocLoadingPage(
    failed: Boolean,
    onBack: () -> Unit,
    failTip: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    Box(
        modifier
            .fillMaxSize()
            .background(palette.surface)
            .statusBarsPadding()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        if (!failed) {
            OfficialSpinner()
        } else {
            // 官方占位图带 -60dp 的上边距，整体比正中偏上 30dp。
            Column(Modifier.offset(y = (-30).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.widget_ic_loading_error_placeholder),
                    contentDescription = null,
                    modifier = Modifier.size(114.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(failTip, color = Color(0xFF646A73), fontSize = 15.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(34.dp))
                Box(
                    Modifier
                        .width(200.dp)
                        .height(30.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("返回", color = Color(0xFF5856D5), fontSize = 15.sp)
                }
            }
        }
    }
}
