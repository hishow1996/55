package com.xiaobu.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xiaobu.app.R
import com.xiaobu.app.ui.theme.LocalPalette

private val MindDanger = Color(0xFFEF042A)

/**
 * 官方“更多操作”底部面板（editor_action_sheet，对照官方图四）：
 * #F7F7F7 底、顶部 12dp 圆角；标题 18sp 加粗 + 右侧 32dp 灰圆关闭钮；
 * 下面一张白色 12dp 圆角卡，每行 56dp：文字 16sp，右侧 20dp 图标；删除两项红色。
 * 显示哪些项由调用方按“能不能执行”决定（中心主题只剩复制，阅读模式只剩复制）。
 */
@Composable
internal fun MindMoreSheet(
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onDuplicate: () -> Unit,
    onDeleteSingle: () -> Unit,
    onDeleteTree: () -> Unit
) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text3
    val rowInk = if (palette.isDark) palette.text else OfficialColors.Text2
    val line = if (palette.isDark) palette.divider else OfficialColors.Divider2
    val iconTint = if (palette.isDark) palette.text else Color(0xFF1D1D1F)
    data class Item(val label: String, val icon: Int, val danger: Boolean, val act: () -> Unit)
    val items = buildList {
        add(Item("复制", R.drawable.mm_act_copy, false, onCopy))
        if (canEdit) {
            add(Item("剪切", R.drawable.mm_act_cut, false, onCut))
            add(Item("创建副本", R.drawable.mm_act_duplicate, false, onDuplicate))
            add(Item("仅删除当前主题", R.drawable.mm_act_delete, true, onDeleteSingle))
            add(Item("删除当前主题及下级主题", R.drawable.mm_act_delete, true, onDeleteTree))
        }
    }
    OfficialSheet(onDismiss, dragHandle = false) {
        Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "更多操作", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ink,
                    maxLines = 1, modifier = Modifier.weight(1f)
                )
                OfficialCloseButton(onDismiss)
            }
            Spacer(Modifier.height(18.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
            ) {
                items.forEachIndexed { i, item ->
                    if (i > 0) Box(Modifier.fillMaxWidth().height(0.5.dp).background(line))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable { item.act() }
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            item.label, fontSize = 16.sp,
                            color = if (item.danger) MindDanger else rowInk,
                            maxLines = 1, modifier = Modifier.weight(1f)
                        )
                        Icon(
                            painterResource(item.icon), contentDescription = null,
                            tint = if (item.danger) Color.Unspecified else iconTint
                        )
                    }
                }
            }
        }
    }
}

/**
 * 官方删除确认框（editor_minder_delete_confirm_dialog）：居中白卡 18dp 圆角，
 * 内边距 上 28 / 左右 20 / 下 18；标题 18sp 中粗居中；两个 48dp 圆角按钮（取消 灰底 / 确认删除 红底）。
 */
@Composable
internal fun MindDeleteConfirmDialog(tree: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text2
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.surface)
                .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp)
        ) {
            Text(
                if (tree) "删除当前主题及所包含的所有下级主题" else "仅删除当前主题，保留所有下级主题",
                fontSize = 18.sp, fontWeight = FontWeight.Medium, color = ink,
                textAlign = TextAlign.Center, lineHeight = 26.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .weight(1f).height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (palette.isDark) palette.capsuleBg else Color(0xFFF4F4F5))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) { Text("取消", fontSize = 16.sp, color = ink) }
                Box(
                    Modifier
                        .weight(1f).height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MindDanger)
                        .clickable(onClick = onConfirm),
                    contentAlignment = Alignment.Center
                ) { Text("确认删除", fontSize = 16.sp, color = Color.White) }
            }
        }
    }
}

/**
 * 导图编辑时键盘上方的工具栏（对照官方图三，几何同编辑器的 editor_tool_bar_fragment）：
 * 顶部 0.5dp 细线、条高 44dp、底 #F5F5F5 / 深 #26282A；左侧可横向滚动（左内边距 6、右 8，
 * 每项宽 41～48dp 自适应、放不下时最后一项露出约半个），右侧固定区：竖线 + [连接线][概要][后插同级][子主题]，
 * 每项 43.5dp（编辑器是升降级各占 87dp 的一半）；图标 20dp，按下时底下一块 38×28dp 圆角块（#CFCFD0 / 深 #47494B）。
 * 左侧的 Aa / 描述 / 图片 / 待办 / 表格 / 标签 / 链接 / 图标与大纲键盘栏同一套功能，点击回调 onKey(key)。
 */
@Composable
internal fun MindKeyboardBar(
    isRoot: Boolean,
    onKey: (String) -> Unit,
    onConnection: () -> Unit,
    onSummary: () -> Unit,
    onSiblingAfter: () -> Unit,
    onChild: () -> Unit
) {
    val palette = LocalPalette.current
    val tbBg = if (palette.isDark) Color(0xFF26282A) else Color(0xFFF5F5F5)
    val tbLine = if (palette.isDark) Color(0xFF3A3C3E) else Color(0xFFCFCFD0)
    val tbPress = if (palette.isDark) Color(0xFF47494B) else Color(0xFFCFCFD0)
    val tbInk = if (palette.isDark) Color(0xFFF4F4F5) else Color(0xFF1D1D1F)
    data class K(val key: String, val label: String, val res: Int)
    val left = listOf(
        K("font", "字体", R.drawable.tb_font), K("desc", "描述", R.drawable.tb_desc),
        K("image", "图片", R.drawable.tb_image), K("todo", "待办", R.drawable.tb_todo),
        K("table", "表格", R.drawable.tb_table), K("tag", "标签", R.drawable.tb_tag),
        K("link", "链接", R.drawable.tb_link), K("icon", "图标", R.drawable.tb_icon)
    )
    @Composable
    fun Item(res: Int, label: String, disabled: Boolean, width: androidx.compose.ui.unit.Dp?, modifier: Modifier, onClick: () -> Unit) {
        var pressed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
        val tap by androidx.compose.runtime.rememberUpdatedState(onClick)
        val base = if (width != null) modifier.width(width) else modifier
        Box(base.fillMaxHeight(), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(width = 38.dp, height = 28.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (pressed && !disabled) tbPress else Color.Transparent)
                    .androidx_pointer(disabled) { pressed = it }
                    .clickableNoRipple(!disabled) { tap() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(res), contentDescription = label,
                    tint = if (disabled) tbInk.copy(alpha = 0.3f) else tbInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(tbLine))
        Row(Modifier.fillMaxWidth().height(44.dp).background(tbBg), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                val padL = 6f
                val padR = 8f
                val minW = 41f
                val maxW = 48f
                val n = left.size
                val avail = maxWidth.value - padL - padR
                val itemW = when {
                    avail >= n * minW -> if (avail >= n * maxW) maxW else avail / n
                    else -> {
                        val x = avail + padR
                        val k = kotlin.math.floor(avail / minW).toInt() + 1
                        if (k == n) x / (kotlin.math.floor(x / minW) - 0.6f)
                        else x / (kotlin.math.floor(x / minW) + 0.4f)
                    }
                }
                Row(
                    Modifier
                        .fillMaxHeight()
                        .androidx_hscroll()
                        .padding(start = padL.dp, end = padR.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    left.forEach { k ->
                        Item(k.res, k.label, false, itemW.dp, Modifier) { onKey(k.key) }
                    }
                }
            }
            Row(Modifier.width(174.dp).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(0.5.dp).fillMaxHeight().background(tbLine))
                Item(R.drawable.mm_tb_connection, "连接线", false, null, Modifier.weight(1f), onConnection)
                Item(R.drawable.mm_tb_summary, "概要", isRoot, null, Modifier.weight(1f), onSummary)
                Item(R.drawable.mm_tb_after, "后插同级主题", isRoot, null, Modifier.weight(1f), onSiblingAfter)
                Item(R.drawable.mm_tb_child, "子主题", false, null, Modifier.weight(1f), onChild)
            }
        }
    }
}

/** 按下 / 抬起 / 取消时回调 pressed（try/finally 保证一定复位，同编辑器工具栏）。 */
private fun Modifier.androidx_pointer(disabled: Boolean, onPressed: (Boolean) -> Unit): Modifier =
    this.pointerInput(disabled) {
        detectTapGestures(onPress = {
            if (!disabled) {
                onPressed(true)
                try { tryAwaitRelease() } finally { onPressed(false) }
            }
        })
    }

private fun Modifier.clickableNoRipple(enabled: Boolean, onClick: () -> Unit): Modifier =
    this.clickable(
        enabled = enabled,
        interactionSource = null,
        indication = null,
        onClick = onClick
    )

@Composable
private fun Modifier.androidx_hscroll(): Modifier = this.horizontalScroll(rememberScrollState())
