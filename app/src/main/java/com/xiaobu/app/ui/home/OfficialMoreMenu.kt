package com.xiaobu.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

/**
 * 官方“⋯”菜单浮动白卡（导图页用；大纲编辑页的同款卡片在 EditorScreen 里）。
 * 数值全部量自官方同机截图（屏宽 1080px、密度 3.0）：
 *  - 卡片宽 224dp、圆角 8dp、纯白底；离屏幕右缘 8dp，顶边在状态栏下方 45.3dp（压在顶栏上）；
 *  - 顶行 74dp：三列（图标中心离卡顶 28.2dp，12sp 文字中心 50.2dp）；
 *  - 分组分隔线 0.67dp、左右缩 14dp，上下各留 8dp；每行 40dp，图标 22dp，文字 15sp；
 *  - 统计区 11sp / 行距 16.2dp，上 13.2dp、下 9.2dp。整卡高约 516dp。
 */
@Composable
internal fun OfficialMoreMenuPopup(
    undoEnabled: Boolean,
    redoEnabled: Boolean,
    statsLines: List<String>,
    onDismiss: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHistory: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onUpload: () -> Unit,
    onToc: () -> Unit,
    onSettings: () -> Unit,
    onDesktop: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalPalette.current
    val density = LocalDensity.current
    val top = WindowInsets.statusBars.getTop(density) + with(density) { 45.33.dp.roundToPx() }
    val right = with(density) { 8.dp.roundToPx() }
    val provider = remember(top, right) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset = IntOffset(windowSize.width - popupContentSize.width - right, top)
        }
    }
    val shape = RoundedCornerShape(8.dp)
    Popup(popupPositionProvider = provider, onDismissRequest = onDismiss) {
        Column(
            Modifier
                .width(224.dp)
                .shadow(16.dp, shape, ambientColor = Color(0x40000000), spotColor = Color(0x40000000))
                .background(palette.surface, shape)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .padding(horizontal = 8.dp)
            ) {
                OfficialMenuTopAction(OfficialMenuIcons.Undo, "撤销", undoEnabled, onUndo)
                OfficialMenuTopAction(OfficialMenuIcons.Redo, "回退", redoEnabled, onRedo)
                OfficialMenuTopAction(MenuIcons.Restore, "历史版本", true, onHistory)
            }
            OfficialMenuDivider()
            Spacer(Modifier.height(8.dp))
            OfficialMenuRow(MenuIcons.Share, "分享与协作", onClick = onShare)
            OfficialMenuRow(OfficialMenuIcons.Export, "导出", onClick = onExport)
            OfficialMenuRow(OfficialMenuIcons.UploadCloud, "上传文件", onClick = onUpload)
            Spacer(Modifier.height(8.dp))
            OfficialMenuDivider()
            Spacer(Modifier.height(8.dp))
            OfficialMenuRow(OfficialMenuIcons.Toc, "目录", onClick = onToc)
            OfficialMenuRow(OfficialMenuIcons.Settings, "显示/功能设置", trailingChevron = true, onClick = onSettings)
            OfficialMenuRow(MenuIcons.AddToHome, "添加到桌面", onClick = onDesktop)
            Spacer(Modifier.height(8.dp))
            OfficialMenuDivider()
            Spacer(Modifier.height(8.dp))
            OfficialMenuRow(MenuIcons.Trash, "删除", danger = true, onClick = onDelete)
            Spacer(Modifier.height(8.dp))
            OfficialMenuDivider()
            val statColor = if (palette.isDark) palette.hint else Color(0xFF777979)
            Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 13.2.dp, bottom = 9.2.dp)) {
                statsLines.forEach {
                    Text(it, color = statColor, fontSize = 11.sp, lineHeight = 16.2.sp)
                }
            }
        }
    }
}

/** ⋯ 菜单专用线性图标（24 视口、1.4 描边，轮廓对照官方截图描的）。分享 / 历史 / 桌面 / 删除复用 [MenuIcons]。 */
internal object OfficialMenuIcons {
    val Undo = lineIcon("Undo", "M9 14 L4.5 9.5 L9 5 M4.5 9.5 H14 Q19.5 9.5 19.5 14.8 Q19.5 20 14 20 H10")
    val Redo = lineIcon("Redo", "M15 14 L19.5 9.5 L15 5 M19.5 9.5 H10 Q4.5 9.5 4.5 14.8 Q4.5 20 10 20 H14")
    val Export = lineIcon(
        "Export",
        "M3 14 V19 Q3 21 5 21 H19 Q21 21 21 19 V14 M12 3.5 V15 M7.3 10.3 L12 15 L16.7 10.3"
    )
    val UploadCloud = lineIcon(
        "UploadCloud",
        "M7 17.2 C4.6 17.2 3 15.5 3 13.4 C3 11.5 4.3 10 6 9.6 C6.4 6.9 8.7 4.8 11.4 4.8 C13.7 4.8 15.6 6.2 16.4 8.1 C19 8.1 21 10.1 21 12.7 C21 15.2 19.1 17.2 16.7 17.2 M12 21 V12.5 M8.8 15.4 L12 12.2 L15.2 15.4"
    )
    val Toc = lineIcon(
        "Toc",
        "M5.5 3 H18.5 Q21 3 21 5.5 V18.5 Q21 21 18.5 21 H5.5 Q3 21 3 18.5 V5.5 Q3 3 5.5 3 Z M7.5 8.5 H16.5 M7.5 12 H16.5 M7.5 15.5 H16.5"
    )
    val Settings = lineIcon(
        "Settings",
        "M3 6.5 H21 M14 4.2 V8.8 M3 12 H21 M8 9.7 V14.3 M3 17.5 H21 M15 15.2 V19.8"
    )
    val Chevron = lineIcon("Chevron", "M9.5 6 L15.5 12 L9.5 18")
}

/** 分隔线：0.67dp，左右各缩 14dp。 */
@Composable
private fun OfficialMenuDivider() {
    val palette = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(0.67.dp)
            .background(palette.divider)
    )
}

/** 顶行一列：24dp 图标 + 12sp 文字；不可用时都是浅灰 #B5B5B5。 */
@Composable
private fun RowScope.OfficialMenuTopAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    val disabled = if (palette.isDark) palette.hint else Color(0xFFB5B5B5)
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(enabled = enabled) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.2.dp))
        Icon(
            icon, contentDescription = label,
            tint = if (enabled) palette.icon else disabled,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(1.1.dp))
        Text(
            label, fontSize = 12.sp, lineHeight = 16.sp,
            color = if (enabled) palette.text else disabled
        )
    }
}

/** 菜单行：行高 40dp、图标 22dp、文字 15sp、可选右侧 ›；danger 时图标与文字为红色。 */
@Composable
private fun OfficialMenuRow(
    icon: ImageVector,
    label: String,
    danger: Boolean = false,
    trailingChevron: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    val iconColor = if (danger) XiaobuColors.Danger else palette.icon
    val textColor = if (danger) XiaobuColors.Danger else palette.text
    Row(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clickable { onClick() }
            .padding(start = 12.8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(7.4.dp))
        Text(label, fontSize = 15.sp, color = textColor, modifier = Modifier.weight(1f))
        if (trailingChevron) {
            Icon(
                OfficialMenuIcons.Chevron, contentDescription = null,
                tint = palette.hint, modifier = Modifier.size(24.dp)
            )
        }
    }
}
