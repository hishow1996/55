@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaobu.app.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import coil.compose.AsyncImage
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.AttachmentItem
import com.xiaobu.app.util.Attachments
import com.xiaobu.app.util.formatEditTime
import kotlinx.coroutines.delay

/**
 * 编辑器补全面板（对照官方 4.3.3 反解布局逐项复刻）：
 * 链接对话框 / 添加图标（表情）/ 列表标记 / 快捷键列表 / 文件 / 文件预览 / @文档 / 标签面板 /
 * 字号样式条 / 荧光笔颜色条。尺寸、字号、颜色取自官方 layout 与 drawable。
 */
internal object OfficialColors {
    val Text = Color(0xFF16181A)
    val Text2 = Color(0xFF1D1D1F)
    val Text3 = Color(0xFF26282A)
    val Body = Color(0xFF535353)
    val Ref = Color(0xFF37393A)
    val Hint = Color(0xFF75757D)
    val Hint2 = Color(0xFF797B7C)
    val Hint3 = Color(0xFF696A6B)
    val Divider = Color(0xFFE2E2E2)
    val Divider2 = Color(0xFFEBECEC)
    val Stroke = Color(0xFFCCCCCC)
    val SheetBg = Color(0xFFF7F7F7)
    val PopupBg = Color(0xFFEFF0F1)
    val ChipBg = Color(0xFFF5F5F5)
}

/** 官方 7 种荧光笔颜色（#99 透明度）+ 无；下标即 Node.hlColor 的取值。 */
val HighlightStyles: List<Pair<Int?, String>> = listOf(
    0x99FFFF26.toInt() to "黄", 0x99FF8C8C.toInt() to "红", 0x99B1B6BE.toInt() to "灰", 0x99C8FF8C.toInt() to "橄榄绿",
    0x998CE5FF.toInt() to "蓝", 0x99F3A6FF.toInt() to "粉", 0x9999FFC3.toInt() to "青", null to "无"
)

/** 节点荧光笔底色：hlColor 为 HighlightStyles 的下标（0=默认黄，7=无）。 */
fun highlightColorOf(c: Int): Color =
    HighlightStyles.getOrNull(c)?.first?.let { Color(it) } ?: Color.Transparent

/** 官方字号样式：0=正文 1=H1 2=H2 3=H3。 */
fun sizeOffsetSp(level: Int): Float = when (level) {
    1 -> 10f
    2 -> 6f
    3 -> 3f
    else -> 0f
}

/** 列表标记文字（数字 / 中文数字 / 罗马数字 / 英文字母）。 */
fun markerLabel(marker: String?, index: Int): String = when (marker) {
    "num" -> "${index + 1}."
    "cn" -> "${chineseNum(index + 1)}、"
    "roman" -> "${romanNum(index + 1)}."
    "letter" -> "${'a' + (index % 26)}."
    else -> ""
}

internal val MarkerStyles: List<Pair<String?, String>> = listOf(
    "num" to "数字", "cn" to "中文数字", "roman" to "罗马数字", "letter" to "英文字母"
)

private fun chineseNum(n: Int): String {
    val d = "零一二三四五六七八九"
    if (n < 10) return d[n].toString()
    if (n < 20) return "十" + (if (n % 10 == 0) "" else d[n % 10].toString())
    if (n < 100) return d[n / 10] + "十" + (if (n % 10 == 0) "" else d[n % 10].toString())
    return n.toString()
}

private fun romanNum(n: Int): String {
    val table = listOf(1000 to "M", 900 to "CM", 500 to "D", 400 to "CD", 100 to "C", 90 to "XC",
        50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")
    var x = n
    val sb = StringBuilder()
    for ((v, s) in table) while (x >= v) { sb.append(s); x -= v }
    return sb.toString()
}

/** 行内附件块文字缩写对应的底色。 */
internal fun attachmentTint(kind: String): Color = when (kind) {
    "PDF" -> Color(0xFFE5484D)
    "DOC" -> Color(0xFF2B6CD4)
    "XLS" -> Color(0xFF2E9E5B)
    "PPT" -> Color(0xFFE8742C)
    "ZIP" -> Color(0xFF8A6D3B)
    "MP3" -> Color(0xFF8E5BD9)
    "MP4" -> Color(0xFF3A7BD5)
    "IMG" -> Color(0xFF2E9E9E)
    else -> Color(0xFF6B6F76)
}

/** 右上角关闭：29dp 浅灰圆 + 灰色小 ✕（官方 widget_ic_sheet_close）。 */
@Composable
internal fun OfficialCloseButton(onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    val mark = if (palette.isDark) palette.hint else Color(0xFF9C9C9C)
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (palette.isDark) palette.capsuleBg else Color(0xFFEFEFEF))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(Modifier.size(9.dp)) {
            val s = 1.6.dp.toPx()
            val a = s / 2
            val b = size.width - s / 2
            drawLine(mark, Offset(a, a), Offset(b, b), s, StrokeCap.Round)
            drawLine(mark, Offset(b, a), Offset(a, b), s, StrokeCap.Round)
        }
    }
}

/** 底部弹层：官方 #F7F7F7 底、顶部 12dp 圆角。 */
@Composable
internal fun OfficialSheet(onDismiss: () -> Unit, dragHandle: Boolean = true, content: @Composable () -> Unit) {
    val palette = LocalPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (palette.isDark) palette.surface else OfficialColors.SheetBg,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        dragHandle = if (dragHandle) ({ androidx.compose.material3.BottomSheetDefaults.DragHandle() }) else null
    ) {
        content()
    }
}

// ---------- 链接对话框（editor_dialog_input_link）----------

@Composable
internal fun LinkInputDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    var text by remember { mutableStateOf(initial) }
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { fr.requestFocus() }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.padding(horizontal = 24.dp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.surface)
            ) {
                Text(
                    "添加链接", fontSize = 17.sp, color = ink, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (palette.isDark) palette.capsuleBg else Color.White)
                        .border(1.dp, if (palette.isDark) palette.divider else OfficialColors.Divider2, RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        textStyle = TextStyle(color = ink, fontSize = 16.sp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onConfirm(text.trim()) }),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(XiaobuColors.Primary),
                        modifier = Modifier.fillMaxWidth().focusRequester(fr),
                        decorationBox = { inner ->
                            if (text.isEmpty()) Text("请输入链接", color = OfficialColors.Hint, fontSize = 16.sp)
                            inner()
                        }
                    )
                }
                Box(Modifier.fillMaxWidth().height(0.5.dp).background(if (palette.isDark) palette.divider else OfficialColors.Divider))
                Row(Modifier.fillMaxWidth().height(50.dp)) {
                    Box(
                        Modifier.weight(1f).fillMaxSize().clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) { Text("取消", fontSize = 17.sp, color = ink) }
                    Box(Modifier.width(0.5.dp).fillMaxSize().background(if (palette.isDark) palette.divider else OfficialColors.Divider))
                    Box(
                        Modifier.weight(1f).fillMaxSize().clickable { onConfirm(text.trim()) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "确认", fontSize = 17.sp,
                            color = if (text.isNotBlank()) XiaobuColors.Primary else XiaobuColors.Primary.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

// ---------- 添加图标（editor_dialog_emoji）----------

private data class EmojiCategory(val name: String, val items: List<String>)

private val EmojiCategories: List<EmojiCategory> = listOf(
    EmojiCategory("常用", listOf("📌", "📝", "📖", "📚", "🧭", "🎯", "🚩", "💡", "⭐", "🔥", "✅", "❌", "❤️", "⏰", "🔑", "🎁")),
    EmojiCategory("笑脸与情感", listOf("😀", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "😉", "😊", "😍", "🤩", "😘", "😜", "🤪", "🤔", "🤗", "🥲", "😭", "😤", "😴", "🤯", "😎", "🥳", "😇", "🤓", "😅")),
    EmojiCategory("人物与手势", listOf("👍", "👎", "👏", "🙌", "🤝", "✌️", "👋", "🤙", "👊", "💪", "👀", "🧠", "🙋", "🧑‍💻", "🏃", "🧘")),
    EmojiCategory("动物与自然", listOf("🐶", "🐱", "🐼", "🦊", "🐯", "🦁", "🐵", "🐸", "🐦", "🐝", "🦋", "🐢", "🌸", "🌻", "🌹", "🌿", "🌲", "🌵", "🍀", "🌈", "🌙", "☀️", "☁️", "⚡", "💧", "❄️")),
    EmojiCategory("食物与饮品", listOf("🍎", "🍋", "🍓", "🍉", "🍇", "🥑", "🍞", "🧀", "🍔", "🍕", "🍜", "🍣", "🍩", "🍪", "🎂", "☕", "🍵", "🧋", "🍺", "💧")),
    EmojiCategory("活动", listOf("⚽", "🏀", "🏓", "🎯", "🎮", "🎲", "🎨", "🎬", "🎵", "🎸", "🎤", "🎧", "🏆", "🥇", "🎁", "🎉", "🎊")),
    EmojiCategory("旅行与地点", listOf("🚗", "✈️", "🚀", "🚲", "🚂", "⛵", "🚢", "🏠", "🏢", "🏫", "🏥", "🏦", "⛰️", "🌊", "🏕️", "🗼", "🗽", "🏜️", "🏝️")),
    EmojiCategory("物品与符号", listOf("💡", "⚙️", "🔧", "🧩", "📊", "📈", "🗓️", "⏰", "🧪", "🔬", "💻", "📱", "🖥️", "🖨️", "🔑", "🔒", "💰", "🛒", "📦", "📎", "✂️", "📌", "📍", "🏷️", "💯", "➕", "➖", "❗", "❓", "🔔", "💬", "🔄"))
)

private val EmojiKeywords: Map<String, String> = mapOf(
    "📌" to "图钉 标记 重点", "📝" to "笔记 记录 便签", "📖" to "书 阅读", "📚" to "书 学习 书籍", "🎯" to "目标 靶 心",
    "💡" to "想法 灯 创意 灵感", "⭐" to "星 收藏 星星", "🔥" to "火 热门", "✅" to "完成 对勾 打勾", "❌" to "错误 取消 叉",
    "❤️" to "爱 心 喜欢 红心", "⏰" to "时间 闹钟 提醒", "🔑" to "钥匙 密码", "🎁" to "礼物", "😀" to "笑 开心", "😭" to "哭 难过",
    "👍" to "赞 好 点赞", "👀" to "看 眼睛", "🧠" to "大脑 思考", "🚀" to "火箭 发布 上线", "🏠" to "家 房子", "💻" to "电脑",
    "📱" to "手机", "📅" to "日期 日历", "🗓️" to "日历 日期", "💰" to "钱 收入", "🛒" to "购物 买", "⚠️" to "警告 注意", "🔔" to "通知 提醒 铃"
)

/**
 * 官方“添加图标”（editor_dialog_emoji）：不是底部抽屉，而是贴底的普通对话框——
 * 高度 = (屏幕高 - 状态栏) × 0.56，没有拖动条；打开时整个界面压暗到 85%（等价 15% 黑），
 * 窗口动画是 AppCompat 对话框默认的 150ms 淡入 / 淡出；搜索框自动取得焦点（有光标，但不弹键盘）；
 * 表情为 8 列网格。
 */
@Composable
internal fun EmojiIconSheet(current: String?, onDismiss: () -> Unit, onPick: (String) -> Unit, onClear: () -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Body
    var query by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    val statusTop = remember {
        val id = ctx.resources.getIdentifier("status_bar_height", "dimen", "android")
        if (id > 0) ctx.resources.getDimension(id) / ctx.resources.displayMetrics.density else 29.7f
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val view = androidx.compose.ui.platform.LocalView.current
        val animApplied = remember { booleanArrayOf(false) }
        androidx.compose.runtime.SideEffect {
            val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                ?: return@SideEffect
            if (!animApplied[0]) {
                window.setWindowAnimations(com.xiaobu.app.R.style.EmojiDialogAnim)
                animApplied[0] = true
            }
            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
            window.setDimAmount(0f)
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            androidx.core.view.WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !palette.isDark
                isAppearanceLightNavigationBars = !palette.isDark
            }
        }
        val noRipple = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        androidx.compose.foundation.layout.BoxWithConstraints(
            Modifier
                .fillMaxSize()
                // 官方 x0.a(activity, 0.85f)：整个界面（含状态栏）压暗到 85%，立即生效。
                .background(Color.Black.copy(alpha = 0.15f))
                .clickable(interactionSource = noRipple, indication = null) { onDismiss() }
        ) {
            val sheetH = (maxHeight - statusTop.dp) * 0.56f
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(sheetH)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(if (palette.isDark) palette.surface else OfficialColors.SheetBg)
                    .clickable(interactionSource = noRipple, indication = null) { }
                    .padding(top = 18.dp)
                    .navigationBarsPadding()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "添加图标", fontSize = 16.sp, color = ink, maxLines = 1,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    OfficialCloseButton(onDismiss)
                }
                val focus = remember { FocusRequester() }
                val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
                LaunchedEffect(Unit) {
                    // 官方：搜索框有焦点（显示光标）但不弹键盘。
                    focus.requestFocus()
                    delay(60)
                    keyboard?.hide()
                }
                Row(
                    Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp).height(36.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (palette.isDark) palette.capsuleBg else Color(0xFFEFF0F1)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(Modifier.width(12.dp))
                        Icon(
                            androidx.compose.ui.res.painterResource(com.xiaobu.app.R.drawable.emoji_ic_search),
                            contentDescription = null,
                            tint = if (palette.isDark) palette.hint else Color(0xFF646A73),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = ink, fontSize = 14.sp),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(ink),
                            modifier = Modifier.weight(1f).focusRequester(focus),
                            decorationBox = { inner ->
                                if (query.isEmpty()) Text("搜索图标", color = OfficialColors.Hint, fontSize = 14.sp)
                                inner()
                            }
                        )
                        Spacer(Modifier.width(12.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Row(
                        Modifier
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .border(0.5.dp, if (palette.isDark) palette.divider else OfficialColors.Stroke, RoundedCornerShape(6.dp))
                            .clickable { onPick(EmojiCategories.flatMap { it.items }.random()) }
                            .padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            androidx.compose.ui.res.painterResource(com.xiaobu.app.R.drawable.emoji_ic_shuffle),
                            contentDescription = null,
                            tint = ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("随机", fontSize = 14.sp, color = ink)
                    }
                }
                val q = query.trim()
                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(8),
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp)
                ) {
                    for (cat in EmojiCategories) {
                        val shown = (if (q.isEmpty()) cat.items else cat.items.filter {
                            it.contains(q) || (EmojiKeywords[it]?.contains(q) == true)
                        }).distinct()
                        if (shown.isEmpty()) continue
                        item(
                            key = "c_${cat.name}",
                            span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }
                        ) {
                            Text(
                                cat.name, fontSize = 12.sp, color = OfficialColors.Hint,
                                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
                            )
                        }
                        // 官方：8 列网格，每格表情 20sp、上下各留 6dp。
                        items(shown.size, key = { "e_${cat.name}_$it" }) { i ->
                            val e = shown[i]
                            Box(
                                Modifier.fillMaxWidth().clickable { onPick(e) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(e, fontSize = 20.sp, color = ink, modifier = Modifier.padding(vertical = 6.dp))
                            }
                        }
                    }
                }
                if (!current.isNullOrBlank()) {
                    Box(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp)) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (palette.isDark) palette.capsuleBg else Color.White)
                                .clickable { onClear() },
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                androidx.compose.ui.res.painterResource(com.xiaobu.app.R.drawable.emoji_ic_delete),
                                contentDescription = "清除图标",
                                modifier = Modifier.size(width = 25.dp, height = 24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- 列表标记（editor_list_marker_popupwindow：80dp 宽、4dp 圆角）----------

@Composable
internal fun MarkerPopup(current: String?, onDismiss: () -> Unit, onSelect: (String?) -> Unit) {
    val palette = LocalPalette.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val offsetY = with(density) { (-96).dp.roundToPx() }
    val offsetX = with(density) { (-12).dp.roundToPx() }
    Popup(alignment = Alignment.BottomEnd, offset = IntOffset(offsetX, offsetY), onDismissRequest = onDismiss) {
        Column(
            Modifier
                .width(80.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (palette.isDark) palette.capsuleBg else OfficialColors.PopupBg)
                .padding(top = 7.dp, bottom = 7.dp)
        ) {
            MarkerStyles.forEachIndexed { idx, (key, label) ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clickable { onSelect(key) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label, fontSize = 14.sp, maxLines = 1,
                        color = if (key == current) XiaobuColors.Primary else palette.text
                    )
                }
                if (idx < MarkerStyles.size - 1) {
                    Box(
                        Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(24.dp)
                            .height(0.67.dp)
                            .background(if (palette.isDark) palette.divider else Color(0xFFD8D8D8))
                    )
                }
            }
        }
    }
}

// ---------- 快捷键列表（editor_shortcut_popup_window）----------

private data class ShortcutRow(val name: String, val keys: String)

private val ShortcutGroups: List<Pair<String, List<ShortcutRow>>> = listOf(
    "主题操作" to listOf(
        ShortcutRow("创建新主题", "Enter"),
        ShortcutRow("创建子主题", "Tab"),
        ShortcutRow("提升主题层级", "Shift + Tab"),
        ShortcutRow("删除主题", "Ctrl + Backspace")
    ),
    "编辑" to listOf(
        ShortcutRow("撤销", "Ctrl + Z"),
        ShortcutRow("重做", "Ctrl + Shift + Z"),
        ShortcutRow("加粗", "Ctrl + B"),
        ShortcutRow("斜体", "Ctrl + I"),
        ShortcutRow("查找与替换", "Ctrl + F"),
        ShortcutRow("全选", "Ctrl + A")
    ),
    "导图" to listOf(
        ShortcutRow("上下切换节点", "↑ / ↓"),
        ShortcutRow("左右切换节点", "← / →"),
        ShortcutRow("折叠 / 展开分支", "Space"),
        ShortcutRow("回到中心主题", "Esc")
    )
)

@Composable
internal fun ShortcutHelpPopup(onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    Popup(alignment = Alignment.Center, onDismissRequest = onDismiss) {
        Column(
            Modifier
                .width(280.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.surface)
                .padding(horizontal = 12.dp, vertical = 18.dp)
        ) {
            Text("快捷键列表", fontSize = 14.sp, color = if (palette.isDark) palette.text else OfficialColors.Text)
            Spacer(Modifier.height(10.dp))
            Column(Modifier.verticalScroll(rememberScrollState())) {
                for ((title, rows) in ShortcutGroups) {
                    Text(
                        title, fontSize = 13.sp, color = OfficialColors.Hint2,
                        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
                    )
                    for ((idx, r) in rows.withIndex()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .drawBehind {
                                    if (idx < rows.size - 1) {
                                        val s = 1.dp.toPx()
                                        drawLine(
                                            if (palette.isDark) palette.divider else OfficialColors.Divider2,
                                            Offset(0f, size.height - s), Offset(size.width, size.height - s), s
                                        )
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.name, fontSize = 12.sp, color = palette.text, modifier = Modifier.weight(1f))
                            Text(r.keys, fontSize = 12.sp, color = OfficialColors.Hint2)
                        }
                    }
                }
            }
        }
    }
}

// ---------- 文件（editor_dialog_upload_file）----------

@Composable
internal fun FileSheet(
    items: List<AttachmentItem>,
    onDismiss: () -> Unit,
    onPick: () -> Unit,
    onOpen: (AttachmentItem) -> Unit,
    onSave: (AttachmentItem) -> Unit,
    onDelete: (AttachmentItem) -> Unit
) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text3
    OfficialSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 38.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("文件", fontSize = 18.sp, color = ink, maxLines = 1, modifier = Modifier.weight(1f))
                OfficialCloseButton(onDismiss)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .drawBehind {
                        // 虚线描边：0.5dp、间隔 2dp
                        val s = 0.5.dp.toPx()
                        val r = 12.dp.toPx()
                        val path = androidx.compose.ui.graphics.Path().apply {
                            addRoundRect(
                                androidx.compose.ui.geometry.RoundRect(
                                    left = s, top = s, right = size.width - s, bottom = size.height - s,
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r)
                                )
                            )
                        }
                        drawPath(
                            path,
                            color = OfficialColors.Stroke,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx()))
                            )
                        )
                    }
                    .padding(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(48.dp))
                            .background(XiaobuColors.Primary)
                            .clickable { onPick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("选择文件", fontSize = 16.sp, color = Color.White)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("最大支持 50M", fontSize = 14.sp, color = OfficialColors.Hint)
                }
            }
            if (items.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                LazyColumn(
                    Modifier.fillMaxWidth().heightIn(max = 300.dp).padding(horizontal = 18.dp)
                ) {
                    items(items, key = { it.path }) { a ->
                        AttachmentListRow(a, ink, onOpen = { onOpen(a) }, onSave = { onSave(a) }, onDelete = { onDelete(a) })
                    }
                }
            }
        }
    }
}

/** 文件列表行（editor_item_upload_file）：名称 16sp + 规格 12sp，右侧下载 / 删除 32dp。 */
@Composable
internal fun AttachmentListRow(
    a: AttachmentItem,
    ink: Color,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalPalette.current
    val hint = if (palette.isDark) palette.hint else OfficialColors.Hint
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).clickable { onOpen() }) {
            Text(a.name, fontSize = 16.sp, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(12.dp))
            Text("${Attachments.kind(a.name)} · ${Attachments.humanSize(a.size)}", fontSize = 12.sp, color = hint, maxLines = 1)
        }
        Box(
            Modifier.size(32.dp).clip(CircleShape).clickable { onSave() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Download, contentDescription = "保存到手机", tint = palette.icon, modifier = Modifier.size(16.dp))
        }
        Box(
            Modifier.size(32.dp).clip(CircleShape).clickable { onDelete() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = palette.icon, modifier = Modifier.size(16.dp))
        }
    }
}

// ---------- 文件预览（editor_file_preview_*：头部 + 内容 + 底部操作）----------

@Composable
internal fun FilePreviewSheet(
    item: AttachmentItem,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    val hint = if (palette.isDark) palette.hint else OfficialColors.Hint
    val kind = Attachments.kind(item.name)
    val preview = remember(item.path) { Attachments.previewText(context, item) }
    val isImage = kind == "IMG"
    OfficialSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(item.name, fontSize = 16.sp, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text("${Attachments.humanSize(item.size)} · ${Attachments.ext(item.name).uppercase()}", fontSize = 12.sp, color = hint)
                }
                OfficialCloseButton(onDismiss)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
            ) {
                when {
                    isImage -> AsyncImage(
                        model = Attachments.file(context, item),
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    preview != null -> Text(
                        preview, fontSize = 14.sp, color = ink, lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp)
                    )
                    else -> Column(
                        Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)).background(attachmentTint(kind)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(kind, fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("此类型暂不支持在应用内预览", fontSize = 13.sp, color = hint)
                        Text("可保存到手机后用其他应用打开", fontSize = 13.sp, color = hint)
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PreviewAction("用其他应用打开", Icons.Outlined.Description, Modifier.weight(1f)) { onOpen() }
                PreviewAction("保存到手机", Icons.Outlined.Download, Modifier.weight(1f)) { onSave() }
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (palette.isDark) palette.capsuleBg else OfficialColors.ChipBg)
                        .clickable { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = XiaobuColors.Danger, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun PreviewAction(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Row(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (palette.isDark) palette.capsuleBg else OfficialColors.ChipBg)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = palette.icon, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 14.sp, color = palette.text)
    }
}

// ---------- @文档引用（editor_at_tag_panel_layout + editor_at_doc_item_layout）----------

@Composable
internal fun DocRefSheet(excludeDocId: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val palette = LocalPalette.current
    val repo = App.repo
    val ink = if (palette.isDark) palette.text else OfficialColors.Ref
    var query by remember { mutableStateOf("") }
    var docs by remember { mutableStateOf<List<Doc>>(emptyList()) }
    LaunchedEffect(query) {
        delay(120)
        docs = repo.docsForPicker(query).filter { it.id != excludeDocId }
    }
    OfficialSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (palette.isDark) palette.divider else Color(0xFFD1D1D6))
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 13.dp, top = 5.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (palette.isDark) palette.capsuleBg else OfficialColors.ChipBg),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.text, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("搜索文档标题", color = OfficialColors.Hint, fontSize = 14.sp)
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(8.dp))
            if (docs.isEmpty()) {
                Text(
                    "没有找到相关文档", fontSize = 12.sp, color = OfficialColors.Hint2,
                    modifier = Modifier.padding(34.dp)
                )
            }
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                items(docs, key = { it.id }) { d ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(d.id) }
                            .padding(start = 15.dp, end = 13.dp, top = 6.dp, bottom = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.Description, contentDescription = null,
                                tint = palette.icon, modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                d.title.ifBlank { "无标题" }, fontSize = 14.sp, color = ink,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 2.dp)) {
                            Spacer(Modifier.width(7.dp))
                            Icon(
                                Icons.Outlined.Description, contentDescription = null,
                                tint = if (palette.isDark) palette.hint else Color(0xFFB2B3B4),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "编辑于 ${formatEditTime(d.updatedAt)}", fontSize = 12.sp,
                                color = if (palette.isDark) palette.hint else Color(0xFFB2B3B4), maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- 标签面板（editor_at_tag_panel_layout + editor_hash_tag_item_layout）----------

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TagPickerSheet(current: String?, onDismiss: () -> Unit, onPick: (String?) -> Unit) {
    val palette = LocalPalette.current
    val repo = App.repo
    var query by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(Unit) { tags = repo.allTags() }
    OfficialSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (palette.isDark) palette.divider else Color(0xFFD1D1D6))
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 13.dp, top = 5.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (palette.isDark) palette.capsuleBg else OfficialColors.ChipBg),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.text, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("输入或搜索标签", color = OfficialColors.Hint, fontSize = 14.sp)
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            val q = query.trim().removePrefix("#")
            val shown = tags.filter { q.isEmpty() || it.contains(q, ignoreCase = true) }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            FlowRow(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
                for (t in shown) {
                    val selected = t == current
                    Box(
                        Modifier
                            .padding(3.dp)
                            .height(29.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                when {
                                    selected -> XiaobuColors.Primary
                                    palette.isDark -> palette.capsuleBg
                                    else -> OfficialColors.ChipBg
                                }
                            )
                            .clickable { onPick(t) }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "#$t", fontSize = 12.sp, maxLines = 1,
                            color = if (selected) Color.White else if (palette.isDark) palette.text else Color(0xFF47494B)
                        )
                    }
                }
                if (q.isNotEmpty() && tags.none { it.equals(q, ignoreCase = true) }) {
                    Box(
                        Modifier
                            .padding(3.dp)
                            .height(29.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .border(0.5.dp, XiaobuColors.Primary, RoundedCornerShape(15.dp))
                            .clickable { onPick(q) }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("新建 #$q", fontSize = 12.sp, color = XiaobuColors.Primary, maxLines = 1)
                    }
                }
                if (current != null) {
                    Box(
                        Modifier
                            .padding(3.dp)
                            .height(29.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(if (palette.isDark) palette.capsuleBg else OfficialColors.ChipBg)
                            .clickable { onPick(null) }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("清除标签", fontSize = 12.sp, color = XiaobuColors.Danger, maxLines = 1)
                    }
                }
            }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------- 字号 / 荧光笔样式条（42dp 高、白底、0.5dp 描边、4dp 圆角）----------

@Composable
private fun StyleBar(content: @Composable () -> Unit) {
    val palette = LocalPalette.current
    Row(
        Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.surface)
            .border(0.5.dp, if (palette.isDark) palette.divider else OfficialColors.Stroke, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) { content() }
}

@Composable
private fun StyleBarButton(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .padding(horizontal = 2.dp)
            .height(30.dp)
            .width(46.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) XiaobuColors.Primary.copy(alpha = 0.14f) else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { content() }
}

/** 字号：正文 / H1 / H2 / H3。 */
@Composable
internal fun SizeStyleBar(current: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPalette.current
    StyleBar {
        StyleBarButton(current == 0, { onSelect(0) }) { Text("正文", fontSize = 13.sp, color = palette.text) }
        StyleBarButton(current == 1, { onSelect(1) }) { Text("H1", fontSize = 18.sp, color = palette.text, fontWeight = FontWeight.Bold) }
        StyleBarButton(current == 2, { onSelect(2) }) { Text("H2", fontSize = 16.sp, color = palette.text, fontWeight = FontWeight.Bold) }
        StyleBarButton(current == 3, { onSelect(3) }) { Text("H3", fontSize = 14.sp, color = palette.text, fontWeight = FontWeight.Bold) }
    }
}

/** 荧光笔颜色：黄 / 红 / 灰 / 橄榄绿 / 蓝 / 粉 / 青 / 无。 */
@Composable
internal fun HighlightStyleBar(current: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPalette.current
    StyleBar {
        HighlightStyles.forEachIndexed { idx, (argb, _) ->
            val selected = current == idx
            Box(
                Modifier
                    .padding(horizontal = 2.dp)
                    .height(30.dp)
                    .width(30.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) XiaobuColors.Primary.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onSelect(idx) },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .then(
                            if (argb == null) Modifier.border(1.dp, palette.hint, RoundedCornerShape(6.dp))
                            else Modifier.background(Color(argb))
                        )
                )
            }
        }
    }
}
