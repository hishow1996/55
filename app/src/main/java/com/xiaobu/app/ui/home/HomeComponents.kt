package com.xiaobu.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.CheckGlyph
import com.xiaobu.app.ui.CoverImages
import com.xiaobu.app.ui.CoverPresets
import com.xiaobu.app.ui.DocListGlyph
import com.xiaobu.app.ui.FolderSolidGlyph
import com.xiaobu.app.ui.folderBodyPath
import com.xiaobu.app.ui.folderTabPath
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.formatEditTime

/** 预设封面纯色（0 表示默认文档图标，不作为色块）。 */
val CoverColors: List<Int> = listOf(
    0xFF5856D5.toInt(),
    0xFFF54944.toInt(),
    0xFFFF9500.toInt(),
    0xFFFFCC00.toInt(),
    0xFF4EB434.toInt(),
    0xFF3686FF.toInt(),
    0xFFAF52DE.toInt(),
    0xFFFF2D55.toInt(),
    0xFF8E8E93.toInt(),
    0xFF000000.toInt()
)

/** 文档封面色块：coverColor=0 时显示默认文档图标，否则显示纯色块。
 * 对照官方图二 191124（逐像素复核 2026-12-07）：文件夹描边框 26×24dp、字形撑满框；
 * 文档为白底圆角框 20×26dp 内 4 行圆点+横线。图标在 DocRow 里垂直居中于标题+日期块。 */
@Composable
fun DocCover(doc: Doc, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    // 封面优先级：真实照片 > 渐变（兼容保留）> 纯色 > 默认。
    // 文件夹有封面时显示文件夹形状本身着封面（对照官方图一 152340：
    // “2026行测一花生十三”换红橙封面后，列表里是红橙实心文件夹，不是矩形色块）。
    // 文档有封面时才显示矩形封面块。
    if (doc.isFolder) {
        Box(
            modifier = modifier.size(26.dp, 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val preset = if (doc.coverPreset != 0) CoverPresets.byId(doc.coverPreset) else null
            when {
                doc.coverImage != null -> {
                    val bmp = CoverImages.rememberBitmap(doc.coverImage!!)
                    if (bmp != null) {
                        FolderImageGlyph(bmp)
                    } else {
                        FolderSolidGlyph()
                    }
                }
                preset != null -> FolderSolidGlyph(gradientPreset = preset)
                doc.coverColor != 0 -> {
                    // 纯色封面：身子用封面色，标签用同色加深。
                    val c = Color(doc.coverColor)
                    val tab = Color(
                        (c.red * 0.65f).coerceIn(0f, 1f),
                        (c.green * 0.65f).coerceIn(0f, 1f),
                        (c.blue * 0.65f).coerceIn(0f, 1f),
                        1f
                    )
                    FolderSolidGlyph(bodyColor = c, tabColor = tab)
                }
                palette.isDark -> FolderSolidGlyph(bodyColor = Color(0xFF8E8E93), tabColor = Color(0xFF6E6E72))
                else -> FolderSolidGlyph()
            }
        }
    } else if (doc.coverImage != null) {
        // 文档照片封面：矩形图块。
        val bmp = CoverImages.rememberBitmap(doc.coverImage!!)
        if (bmp != null) {
            androidx.compose.foundation.Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = modifier
                    .size(32.dp, 38.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        } else {
            Box(
                modifier = modifier
                    .size(32.dp, 38.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.capsuleBg)
            )
        }
    } else if (doc.coverPreset != 0) {
        // 文档渐变封面：矩形渐变块（兼容保留）。
        val preset = CoverPresets.byId(doc.coverPreset)
        Box(
            modifier = modifier
                .size(32.dp, 38.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            if (preset != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        brush = CoverPresets.brush(preset, size),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                }
            }
        }
    } else if (doc.coverColor != 0) {
        Box(
            modifier = modifier
                .size(32.dp, 38.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(doc.coverColor))
        )
    } else {
        Box(
            modifier = modifier.size(26.dp, 24.dp),
            contentAlignment = Alignment.Center
        ) {
            DocListGlyph(dark = palette.isDark)
        }
    }
}

/** 文件夹形状的照片封面：把图裁进文件夹轮廓（与 FolderSolidGlyph 同一轮廓）。 */
@Composable
private fun FolderImageGlyph(bmp: androidx.compose.ui.graphics.ImageBitmap, modifier: Modifier = Modifier) {
    Canvas(modifier.size(26.dp, 24.dp)) {
        // 文件夹轮廓与 FolderSolidGlyph 同形。
        val body = folderBodyPath().apply { addPath(folderTabPath()) }
        clipPath(body) {
            drawImage(
                image = bmp,
                dstSize = IntSize(size.width.toInt(), size.height.toInt())
            )
        }
        drawPath(folderTabPath(), Color.Black.copy(alpha = 0.3f))
    }
}

/**
 * 文档行：封面色块 + 标题 + “编辑于 yyyy/MM/dd HH:mm” + 右侧 … 菜单。
 * 多选模式下右侧改为圆形勾选框。showEditPrefix=false 时副标题只显示日期（捷径“最近编辑”用）。
 */
@Composable
fun DocRow(
    doc: Doc,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    selected: Boolean = false,
    selecting: Boolean = false,
    showEditPrefix: Boolean = true,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    onSelectClick: () -> Unit = {}
) {
    val palette = LocalPalette.current
    // 尺寸对照官方图二 180333：行高 67dp，标题中心距行顶 24dp，日期 49dp，··· 25dp。
    val dateColor = if (palette.isDark) palette.hint else Color(0xFFB2B2B2)
    val dotsColor = if (palette.isDark) palette.hint else Color(0xFF7A7A7A)
    // 官方多选选中行：整行淡紫底 #EAEAF6，行的上下边各一条 1dp 紫线 #5C5AB6（通栏）。
    val selBg = if (palette.isDark) XiaobuColors.Primary.copy(alpha = 0.2f) else Color(0xFFEAEAF6)
    val selLine = if (palette.isDark) XiaobuColors.Primary else Color(0xFF5C5AB6)
    Row(
        modifier = modifier
            .fillMaxWidth()
            // 官方长按 / 拖动悬停高亮：整行变成白色圆角悬浮卡（左右各缩 2dp，带投影）。
            .then(
                if (highlighted) Modifier
                    .zIndex(1f)
                    .padding(horizontal = 2.dp)
                    .shadow(6.dp, RoundedCornerShape(14.dp))
                    .background(if (palette.isDark) palette.surface else Color.White, RoundedCornerShape(14.dp))
                else Modifier
            )
            .then(
                if (selecting && selected) {
                    Modifier
                        .background(selBg)
                        .drawBehind {
                            val line = 1.dp.toPx()
                            drawRect(selLine, Offset(0f, 0f), Size(size.width, line))
                            drawRect(selLine, Offset(0f, size.height - line), Size(size.width, line))
                        }
                } else Modifier
            )
            .combinedClickableForDoc(onClick, onLongClick)
            .heightIn(min = 67.dp)
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 图标垂直居中于整行；右侧 ··· 偏上对齐标题行。
        DocCover(doc, Modifier.align(Alignment.CenterVertically))
        Spacer(Modifier.width(19.dp))
        Column(modifier = Modifier.weight(1f).padding(top = 13.dp, bottom = 9.dp)) {
            Row(Modifier.heightIn(min = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (doc.title.isBlank()) "无标题" else doc.title,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (doc.isEncrypted) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "已加密",
                        tint = palette.hint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Box(Modifier.heightIn(min = 18.dp), contentAlignment = Alignment.CenterStart) {
                Text(
                    text = if (showEditPrefix) "编辑于 ${formatEditTime(doc.updatedAt)}" else formatEditTime(doc.updatedAt),
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.sp,
                    color = dateColor,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        if (selecting) {
            // 官方多选圆圈：整行垂直居中（旧版跟 ··· 一样偏上），直径 17.3dp，圆心离屏右缘 29dp。
            Box(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(end = 1.dp)
                    .size(40.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectClick() },
                contentAlignment = Alignment.Center
            ) {
                SelectCircle(selected)
            }
        }
        Column(
            modifier = Modifier.padding(top = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (selecting) {
                // 圆圈已画在上面（整行垂直居中），这里不再占位。
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = "更多操作" }
                        .clickable { onMoreClick() },
                    contentAlignment = Alignment.Center
                ) {
                    DotsGlyph(color = dotsColor, radius = 1.35.dp, spacing = 5.7.dp)
                }
                if (doc.isShortcut) {
                    // 官方实测（同机截图）：闪电 8.7x11.3dp、线宽 0.8dp、颜色深灰（比标题行的浅灰深），
                    // 顶离行顶 43.7dp（紧跟 ··· 按钮下方 -1.5dp），中心在 ··· 中心右侧 3.8dp。
                    FlashOutlineGlyph(
                        tint = if (palette.isDark) palette.hint else Color(0xFF6E6E6E),
                        size = 11.33.dp,
                        strokeWidth = 0.8.dp,
                        modifier = Modifier.offset(x = 3.83.dp, y = (-1.5).dp)
                    )
                }
            }
        }
    }
}

/** 悬浮胶囊的柔影（很淡很宽）：12 层逐层外扩，每层 1/255。 */
fun Modifier.softCapsuleShadow(enabled: Boolean, corner: Dp): Modifier = drawBehind {
    if (!enabled) return@drawBehind
    for (i in 1..12) {
        val grow = i * 1.33f.dp.toPx()
        drawRoundRect(
            color = Color.Black.copy(alpha = 1f / 255f),
            topLeft = Offset(-grow, 2.dp.toPx() - grow),
            size = Size(size.width + 2 * grow, size.height + 2 * grow),
            cornerRadius = CornerRadius(corner.toPx() + grow)
        )
    }
}

/** 横向三点（顶栏与文件行共用，圆点大小和间距按官方实测传入）。 */
@Composable
fun DotsGlyph(color: Color, radius: Dp, spacing: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(24.dp)) {
        for (i in -1..1) {
            drawCircle(color, radius.toPx(), Offset(size.width / 2 + i * spacing.toPx(), size.height / 2))
        }
    }
}

/** combinedClickable 的小包装：避免在 DocRow 内重复写 Experimental 注解。 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun Modifier.combinedClickableForDoc(
    onClick: () -> Unit,
    onLongClick: () -> Unit
): Modifier = this.then(
    Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
)

/** 空状态：图标 + 提示文字。 */
@Composable
fun EmptyState(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Outlined.Search) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.hint,
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(text = text, fontSize = 15.sp, color = palette.hint)
    }
}

/** 通用二次确认弹窗。 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "确定",
    dismissText: String = "取消",
    danger: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = { Text(text = message, fontSize = 15.sp, color = palette.textSecond) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    color = if (danger) XiaobuColors.Danger else XiaobuColors.Primary,
                    fontSize = 15.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissText, color = palette.hint, fontSize = 15.sp)
            }
        },
        containerColor = palette.surface
    )
}

/** 通用输入弹窗（对照 G19/090332 新建模板）：
 * 居中标题 + 下划线输入框 + 下方取消（黑）| 确认（紫）左右各半、中间竖分隔线。 */
@Composable
fun InputDialog(
    title: String,
    initialText: String = "",
    placeholder: String = "",
    confirmText: String = "确定",
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPalette.current
    var text by remember { mutableStateOf(initialText) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surface)
                .padding(top = 20.dp)
        ) {
            Text(
                title, color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(color = palette.text, fontSize = 16.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                decorationBox = { inner ->
                    Column {
                        Box {
                            if (text.isEmpty()) Text(placeholder, color = palette.hint, fontSize = 16.sp)
                            inner()
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.divider))
                    }
                }
            )
            Spacer(Modifier.height(20.dp))
            Divider(color = palette.divider)
            Row(Modifier.fillMaxWidth().height(52.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("取消", color = palette.text, fontSize = 16.sp)
                }
                Box(Modifier.width(1.dp).fillMaxHeight().background(palette.divider))
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onConfirm(text.trim()) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(confirmText, color = XiaobuColors.Primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/** 密码输入弹窗（文档加密验证 / 设置密码共用，isNew=true 时显示两次输入确认）。 */
@Composable
fun PasswordDialog(
    title: String,
    isNew: Boolean = false,
    errorText: String? = null,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPalette.current
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    val shownError = errorText ?: localError
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            Column {
                OutlinedTextField(
                    value = pw,
                    onValueChange = { pw = it },
                    placeholder = { Text("请输入密码", color = palette.hint) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isNew) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pw2,
                        onValueChange = { pw2 = it },
                        placeholder = { Text("请再次输入密码", color = palette.hint) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!shownError.isNullOrEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = shownError, fontSize = 13.sp, color = XiaobuColors.Danger)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (pw.isEmpty()) {
                    localError = "密码不能为空"
                    return@TextButton
                }
                if (isNew && pw != pw2) {
                    localError = "两次输入的密码不一致"
                    return@TextButton
                }
                onConfirm(pw)
            }) {
                Text(text = "确定", color = XiaobuColors.Primary, fontSize = 15.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消", color = palette.hint, fontSize = 15.sp)
            }
        },
        containerColor = palette.surface
    )
}

/** 分组小标题（如“快速访问”“最近编辑”）。 */
@Composable
fun SectionHeader(text: String) {
    val palette = LocalPalette.current
    Text(
        text = text,
        fontSize = 13.sp,
        color = palette.hint,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

/**
 * 多选圆圈（官方同机截图量得）：外径 17.3dp。
 * 未选：1.2dp 浅灰环 #B1B3B2；选中：1.2dp 紫环 + 约 1.3dp 白缝 + 直径 11.7dp 紫色实心圆。
 */
@Composable
private fun SelectCircle(selected: Boolean) {
    val palette = LocalPalette.current
    val idle = if (palette.isDark) palette.hint else Color(0xFFB1B3B2)
    Canvas(Modifier.size(17.3.dp)) {
        val stroke = 1.2.dp.toPx()
        val ringR = size.minDimension / 2 - stroke / 2
        if (selected) {
            drawCircle(XiaobuColors.Primary, radius = ringR, style = Stroke(stroke))
            drawCircle(XiaobuColors.Primary, radius = 5.85.dp.toPx())
        } else {
            drawCircle(idle, radius = ringR, style = Stroke(stroke))
        }
    }
}

/** 列表行之间的分隔线。 */
@Composable
fun RowDivider() {
    val palette = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 65.dp, end = 18.dp)
            .height(0.7.dp)
            .background(palette.divider)
    )
}

/** 预设封面纯色选择行（多选底部“更换封面”用）。 */
@Composable
fun CoverColorPicker(
    currentColor: Int,
    onPick: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // “默认”选项
        CoverSwatch(
            color = null,
            selected = currentColor == 0,
            onClick = { onPick(0) }
        )
        CoverColors.forEach { c ->
            CoverSwatch(color = c, selected = currentColor == c, onClick = { onPick(c) })
        }
    }
}

@Composable
private fun CoverSwatch(color: Int?, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                if (color == null) {
                    if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight
                } else {
                    Color(color)
                }
            )
            .border(
                2.dp,
                if (selected) XiaobuColors.Primary else palette.divider,
                CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (color == null) {
            Text(text = "默认", fontSize = 9.sp, color = palette.hint)
        } else if (selected) {
            CheckGlyph(tint = Color.White, glyphSize = 16.dp)
        }
    }
}
