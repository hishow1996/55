package com.xiaobu.app.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.xiaobu.app.App
import com.xiaobu.app.ui.theme.LocalPalette

/**
 * 官方「显示/功能设置」底部面板：#F7F7F7 底；标题 18sp + 右上 32dp 关闭圆；
 * 白色圆角卡片里 5 个“标签 | 当前值 ⌃⌄”行，点行在右侧弹出选项菜单；下方单独一张 Markdown 开关卡。
 * 所有选项即时生效（大纲 / 导图共用同一份偏好）。
 */
@Composable
internal fun DisplaySettingsSheet(onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    val prefs = App.repo.prefs
    val imageSize by prefs.imageSize.collectAsState()
    val fontSize by prefs.fontSize.collectAsState()
    val fontFamily by prefs.fontFamily.collectAsState()
    val lineSpacing by prefs.lineSpacing.collectAsState()
    val descStyle by prefs.descStyle.collectAsState()
    val markdown by prefs.markdownEnabled.collectAsState()
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    val lineColor = if (palette.isDark) palette.divider else OfficialColors.Divider2

    OfficialSheet(onDismiss, dragHandle = false) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 18.dp)
        ) {
            Row(Modifier.fillMaxWidth().height(32.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("显示/功能设置", fontSize = 18.sp, color = ink, maxLines = 1, modifier = Modifier.weight(1f))
                OfficialCloseButton(onDismiss)
            }
            Spacer(Modifier.height(18.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
            ) {
                // 图片显示：缩略图（120dp 方块）/ 大图（按原比例）
                SettingPickRow("图片显示", listOf("缩略图", "大图"), imageSize) { prefs.setImageSize(it) }
                Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(0.5.dp).background(lineColor))
                SettingPickRow("字体大小", listOf("默认", "中号", "大号"), fontSize) { prefs.setFontSize(it) }
                Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(0.5.dp).background(lineColor))
                SettingPickRow("字体样式", listOf("跟随系统", "衬线体", "等宽体", "手写体"), fontFamily) { prefs.setFontFamily(it) }
                Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(0.5.dp).background(lineColor))
                SettingPickRow("行间距", listOf("默认", "宽松"), lineSpacing) { prefs.setLineSpacing(it) }
                Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(0.5.dp).background(lineColor))
                SettingPickRow("描述显示样式", listOf("第一行", "全显示", "全隐藏"), descStyle) { prefs.setDescStyle(it) }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        prefs.setMarkdown(!markdown)
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Markdown", fontSize = 16.sp, color = ink, modifier = Modifier.weight(1f))
                OfficialToggle(markdown) { prefs.setMarkdown(it) }
            }
        }
    }
}

/** 一行设置：左标签，右当前值 + 上下双箭头；点击在行右侧弹出选项菜单（淡入 + 缩放，选中项紫色打勾）。 */
@Composable
private fun SettingPickRow(label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    var open by remember { mutableStateOf(false) }
    val rowHeightPx = with(LocalDensity.current) { 52.dp.roundToPx() }
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clickable { open = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 16.sp, color = ink, modifier = Modifier.weight(1f))
            // 值变化时淡入淡出（官方是下拉选择，值文本直接替换，这里加一个很短的过渡）
            Crossfade(selected, animationSpec = tween(150), label = "settingValue") { v ->
                Text(options.getOrElse(v) { options[0] }, fontSize = 16.sp, color = OfficialColors.Hint2)
            }
            Spacer(Modifier.width(8.dp))
            UpDownChevrons(if (palette.isDark) palette.hint else OfficialColors.Text3)
        }
        val state = remember { MutableTransitionState(false) }
        state.targetState = open
        if (state.currentState || state.targetState) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, rowHeightPx - 4),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true)
            ) {
                AnimatedVisibility(
                    visibleState = state,
                    enter = fadeIn(tween(150)) + scaleIn(
                        tween(180, easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)),
                        initialScale = 0.9f, transformOrigin = TransformOrigin(1f, 0f)
                    ),
                    exit = fadeOut(tween(120)) + scaleOut(
                        tween(120), targetScale = 0.9f, transformOrigin = TransformOrigin(1f, 0f)
                    )
                ) {
                    Column(
                        Modifier
                            .padding(end = 8.dp, bottom = 12.dp)
                            .shadow(10.dp, RoundedCornerShape(12.dp), ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surface)
                            .widthIn(min = 132.dp)
                    ) {
                        options.forEachIndexed { i, text ->
                            val on = i == selected
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clickable { onSelect(i); open = false }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text, fontSize = 16.sp,
                                    color = if (on) com.xiaobu.app.ui.theme.XiaobuColors.Primary else ink,
                                    modifier = Modifier.weight(1f)
                                )
                                if (on) {
                                    Spacer(Modifier.width(16.dp))
                                    Canvas(Modifier.size(14.dp)) {
                                        val sw = 1.8.dp.toPx()
                                        drawLine(
                                            com.xiaobu.app.ui.theme.XiaobuColors.Primary,
                                            Offset(size.width * 0.1f, size.height * 0.55f),
                                            Offset(size.width * 0.38f, size.height * 0.85f), sw, StrokeCap.Round
                                        )
                                        drawLine(
                                            com.xiaobu.app.ui.theme.XiaobuColors.Primary,
                                            Offset(size.width * 0.38f, size.height * 0.85f),
                                            Offset(size.width * 0.92f, size.height * 0.18f), sw, StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 值右侧的“⌃⌄”：两个细 chevron 上下叠放（10x18dp）。 */
@Composable
private fun UpDownChevrons(tint: Color) {
    Canvas(Modifier.size(width = 12.dp, height = 20.dp)) {
        val sw = 1.4.dp.toPx()
        val cx = size.width / 2f
        val w = 4.6.dp.toPx()
        val h = 3.2.dp.toPx()
        fun chevron(cy: Float, up: Boolean) {
            val dy = if (up) -h else h
            drawLine(tint, Offset(cx - w, cy - dy / 2f), Offset(cx, cy + dy / 2f), sw, StrokeCap.Round)
            drawLine(tint, Offset(cx, cy + dy / 2f), Offset(cx + w, cy - dy / 2f), sw, StrokeCap.Round)
        }
        // 上箭头 ⌃：尖朝上；下箭头 ⌄：尖朝下
        chevron(size.height * 0.28f, true)
        chevron(size.height * 0.72f, false)
    }
}

/**
 * 官方开关（BaseSwitchStyle）：圆角轨道，开 #5856D5 / 关 #B2B3B4，白色圆形滑块；
 * 切换时滑块平移 + 轨道变色（约 200ms）。
 */
@Composable
internal fun OfficialToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalPalette.current
    val offTrack = if (palette.isDark) Color(0xFF37393A) else Color(0xFFB2B3B4)
    val track = androidx.compose.animation.animateColorAsState(
        if (checked) Color(0xFF5856D5) else offTrack, tween(200), label = "toggleTrack"
    ).value
    val thumbX by animateDpAsState(if (checked) 19.dp else 1.dp, tween(200), label = "toggleThumb")
    Box(
        Modifier
            .size(width = 36.dp, height = 18.dp)
            .clip(CircleShape)
            .background(track)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                onCheckedChange(!checked)
            }
    ) {
        Box(
            Modifier
                .offset(x = thumbX, y = 1.dp)
                .size(16.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
