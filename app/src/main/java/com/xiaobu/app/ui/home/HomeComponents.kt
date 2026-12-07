package com.xiaobu.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.data.Doc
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

/** 文档封面色块：coverColor=0 时显示默认文档图标，否则显示纯色块。 */
@Composable
fun DocCover(doc: Doc, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    if (doc.coverColor != 0) {
        Box(
            modifier = modifier
                .size(40.dp, 48.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(doc.coverColor))
        )
    } else {
        Box(
            modifier = modifier
                .size(40.dp, 48.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight)
                .border(1.dp, palette.divider, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (doc.isFolder) Icons.Filled.Folder else Icons.Filled.Description,
                contentDescription = null,
                tint = if (doc.isFolder) Color(0xFFFFCC00) else palette.hint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * 文档行：封面色块 + 标题 + “编辑于 yyyy/MM/dd HH:mm” + 右侧 … 菜单。
 * 多选模式下右侧改为圆形勾选框。showEditPrefix=false 时副标题只显示日期（捷径“最近编辑”用）。
 */
@Composable
fun DocRow(
    doc: Doc,
    selected: Boolean = false,
    selecting: Boolean = false,
    showEditPrefix: Boolean = true,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    onSelectClick: () -> Unit = {}
) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickableForDoc(onClick, onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DocCover(doc)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (doc.title.isBlank()) "无标题" else doc.title,
                    fontSize = 16.sp,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (doc.isEncrypted) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "已加密",
                        tint = palette.hint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (showEditPrefix) "编辑于 ${formatEditTime(doc.updatedAt)}" else formatEditTime(doc.updatedAt),
                fontSize = 13.sp,
                color = palette.hint,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(8.dp))
        if (selecting) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) XiaobuColors.Primary else Color.Transparent)
                    .border(
                        1.5.dp,
                        if (selected) XiaobuColors.Primary else palette.hint,
                        CircleShape
                    )
                    .clickable { onSelectClick() },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "已选",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            IconButton(onClick = onMoreClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Outlined.MoreHoriz,
                    contentDescription = "更多操作",
                    tint = palette.hint
                )
            }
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
fun EmptyState(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Filled.Search) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.hint,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(16.dp))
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

/** 通用输入弹窗（单行输入框 + 确定/取消）。 */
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(placeholder, color = palette.hint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text.trim()) }) {
                Text(text = confirmText, color = XiaobuColors.Primary, fontSize = 15.sp)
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
        fontSize = 14.sp,
        color = palette.hint,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

/** 列表行之间的分隔线。 */
@Composable
fun RowDivider() {
    val palette = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 68.dp)
            .height(1.dp)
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
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "已选",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
