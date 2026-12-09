package com.xiaobu.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

/**
 * 文档 / 文件夹 “…” 底部面板的公共部件，尺寸与颜色按官方截图逐像素量取。
 * 浅色用实测色，深色沿用主题色。
 */
internal object MenuSheetStyle {
    val LightBg = Color(0xFFF7F7F7)
    val LightText = Color(0xFF262827)
    val LightIcon = Color(0xFF1C1C1C)
    val LightCoverIcon = Color(0xFF474948)
    val LightCloseBg = Color(0xFFEFEFEF)
    val LightCloseMark = Color(0xFF9C9C9C)
    val LightDivider = Color(0xFFF0EFED)
    val Shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
}

/** 24dp 视口、1.4dp 描边的线性图标（路径照官方截图描的）。颜色由 Icon 的 tint 决定。 */
internal fun lineIcon(name: String, path: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = addPathNodes(path),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.4f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()

internal object MenuIcons {
    val Restore = lineIcon(
        "Restore",
        "M4.2 12 a7.8 7.8 0 1 0 2.4 -5.6 M4.1 3.9 V7.8 H8 M12 8 V12.3 L14.8 14.2"
    )
    val Rename = lineIcon(
        "Rename",
        "M18 2.1 C19 1.4 20.4 1.6 21.2 2.5 C22.3 3.6 22.4 5.1 21.5 6 L8.3 19.4 Q7.7 20 6.8 20.3 L2.4 21.6 Q1.5 21.8 1.8 20.9 L3 16.9 Q3.2 16.2 3.8 15.6 L17 2.9 Q17.5 2.4 18 2.1 Z M15.5 5.5 L18.8 8.7 M13.1 21 H21"
    )
    val Move = lineIcon(
        "Move",
        "M20 7 H4.2 M7.9 3.1 L4.1 7 L7.9 10.9 M4.2 17 H19.8 M16.1 13.2 L19.9 17 L16.1 20.8"
    )
    val Copy = lineIcon(
        "Copy",
        "M16.1 4.2 V3.9 C16.1 2.8 15.3 2 14.2 2 H3.9 C2.8 2 2 2.8 2 3.9 V14.1 C2 15.2 2.8 16 3.9 16 H4.3 M10.1 8 H19.9 Q22 8 22 10.1 V19.9 Q22 22 19.9 22 H10.1 Q8 22 8 19.9 V10.1 Q8 8 10.1 8 Z"
    )
    val Share = lineIcon(
        "Share",
        "M3 10.6 V19.2 C3 20.4 3.9 21.2 5 21.2 H19 C20.1 21.2 21 20.4 21 19.2 V10.6 M12 15.4 V2.2 M6.7 7.4 L12 2.1 L17.3 7.4"
    )
    val Flash = lineIcon(
        "Flash",
        "M9.3 3.1 H16.4 Q18 3.1 17.5 4.6 L15.9 9.2 L18.2 10.6 Q19.2 11.4 18.4 12.4 L11.4 20.2 Q9.5 22 9.2 20 L9.9 14.4 L6.2 12.2 Q5.2 11.5 5.6 10.3 L7.9 4.1 Q8.3 3.1 9.3 3.1 Z"
    )
    val Lock = lineIcon(
        "Lock",
        "M7.7 10.4 V7.9 C7.7 5.5 9.6 3.6 12 3.6 C14.4 3.6 16.3 5.5 16.3 7.9 V10.4 M6.2 10.4 H17.9 Q19.7 10.4 19.7 12.200000000000001 V18.599999999999998 Q19.7 20.4 17.9 20.4 H6.2 Q4.4 20.4 4.4 18.599999999999998 V12.200000000000001 Q4.4 10.4 6.2 10.4 Z M11.4 15.3 a0.6 0.6 0 1 0 1.2 0 a0.6 0.6 0 1 0 -1.2 0"
    )
    val MultiSelect = lineIcon(
        "MultiSelect",
        "M3.4 12 a8.6 8.6 0 1 0 17.2 0 a8.6 8.6 0 1 0 -17.2 0 M8.1 11.9 L10.7 14.5 L15.8 9.4"
    )
    val AddToHome = lineIcon(
        "AddToHome",
        "M6.2 4.2 H17.9 Q19.7 4.2 19.7 6.0 V13.6 Q19.7 15.4 17.9 15.4 H6.2 Q4.4 15.4 4.4 13.6 V6.0 Q4.4 4.2 6.2 4.2 Z M9.5 9.5 H14.5 M12 7 V12 M3.9 19.1 H20.1"
    )
    val Trash = lineIcon(
        "Trash",
        "M4.7 7 H19.3 M8.6 7 V5.2 Q8.6 3.6 10.2 3.6 H13.8 Q15.4 3.6 15.4 5.2 V7 M6.1 7 V18.6 Q6.1 20.4 7.9 20.4 H16.1 Q17.9 20.4 17.9 18.6 V7 M10 10.7 V16.1 M14 10.7 V16.1"
    )
    val Cover = lineIcon(
        "Cover",
        "M7 2.4 H8 Q8.6 2.4 9.1 3 C9.9 4.3 10.8 4.9 12 4.9 C13.2 4.9 14.1 4.3 14.9 3 Q15.4 2.4 16 2.4 H17 Q17.6 2.4 18 3 L22.4 9 Q22.9 9.9 22 10.4 L18.6 12.1 V19.8 Q18.6 21.3 17.1 21.3 H6.9 Q5.4 21.3 5.4 19.8 V12.1 L2 10.4 Q1.1 9.9 1.6 9 L6 3 Q6.4 2.4 7 2.4 Z M10.4 11 H13.6 M10.4 15.7 H13.6"
    )
    val FlashOff = lineIcon(
        "FlashOff",
        "M9.3 3.1 H16.4 Q18 3.1 17.5 4.6 L15.9 9.2 L18.2 10.6 Q19.2 11.4 18.4 12.4 L11.4 20.2 Q9.5 22 9.2 20 L9.9 14.4 L6.2 12.2 Q5.2 11.5 5.6 10.3 L7.9 4.1 Q8.3 3.1 9.3 3.1 Z M4.2 3.2 L19.8 20.8"
    )
}

/** 标题行：整行 68dp，标题 16sp 常规字重，右侧 29dp 浅灰圆 + 灰色小 ✕。 */
@Composable
internal fun MenuSheetHeader(title: String, onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    val closeMark = if (palette.isDark) palette.hint else MenuSheetStyle.LightCloseMark
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            letterSpacing = 0.sp,
            color = if (palette.isDark) palette.text else MenuSheetStyle.LightText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Box(
            modifier = Modifier
                .size(29.dp)
                .clip(CircleShape)
                .background(if (palette.isDark) palette.capsuleBg else MenuSheetStyle.LightCloseBg)
                .clickable(onClickLabel = "关闭") { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(9.dp)) {
                val s = 1.8.dp.toPx()
                val a = s / 2
                val b = size.width - s / 2
                drawLine(closeMark, Offset(a, a), Offset(b, b), s, StrokeCap.Round)
                drawLine(closeMark, Offset(b, a), Offset(a, b), s, StrokeCap.Round)
            }
        }
    }
}

/** 顶部操作卡：82dp 高、8dp 圆角、无阴影；图标中心距卡顶 28dp，文字中心约 59dp。 */
@Composable
internal fun MenuActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    lightTint: Color = MenuSheetStyle.LightIcon
) {
    val palette = LocalPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surface)
            .clickable { onClick() }
            .padding(horizontal = 2.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (palette.isDark) palette.icon else lightTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.sp,
            color = if (palette.isDark) palette.text else MenuSheetStyle.LightText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** 一排操作卡：左右 16dp，卡间距 12dp。 */
@Composable
internal fun MenuActionRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

/** 下方白色列表容器：距操作卡 18dp，左右 16dp，8dp 圆角。 */
@Composable
internal fun MenuListGroup(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surface),
        content = content
    )
}

/** 列表行：55dp 高，文字在左、图标在右；分隔线通栏。删除行只有图标是红色，文字仍是黑色。 */
@Composable
internal fun MenuGroupRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    danger: Boolean = false,
    divider: Boolean = true
) {
    val palette = LocalPalette.current
    val line = if (palette.isDark) palette.divider else MenuSheetStyle.LightDivider
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 55.dp)
            .clickable { onClick() }
            .drawBehind {
                if (divider) {
                    val s = 0.67.dp.toPx()
                    drawLine(line, Offset(0f, size.height - s / 2), Offset(size.width, size.height - s / 2), s)
                }
            }
            .padding(start = 18.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            letterSpacing = 0.sp,
            color = if (palette.isDark) palette.text else MenuSheetStyle.LightText,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = when {
                danger -> XiaobuColors.Danger
                palette.isDark -> palette.icon
                else -> MenuSheetStyle.LightIcon
            },
            modifier = Modifier.size(24.dp)
        )
    }
}
