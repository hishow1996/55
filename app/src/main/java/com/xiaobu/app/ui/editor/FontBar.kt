package com.xiaobu.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.xiaobu.app.R
import com.xiaobu.app.ui.theme.LocalPalette

/**
 * 字体样式栏（官方 editor_font_bar / 荧光笔、文字颜色、字号三个弹出条，尺寸与图标取自官方反解）：
 * 条高 44dp、底色浅 #F5F5F5 / 深 #26282A、顶部细线；内边距左 6 右 8dp；每项 38×28dp，图标 20dp（矢量）或 24dp（位图）；
 * 弹出条：白底、42dp 高、4dp 圆角、0.5dp #CCC 描边，左右内边距 6dp，每个选项 36dp 宽（24dp 图 + 左右各 6dp）。
 */

/** 官方 6 种文字颜色（最后一个 #333333 = 默认色，选它等于清除颜色）。 */
internal val FontBarColors: List<Pair<String, Int>> = listOf(
    "dc2" to 0xFFDC2D1E.toInt(),
    "ffa" to 0xFFFFAF38.toInt(),
    "75c" to 0xFF75C940.toInt(),
    "3da" to 0xFF3DA8F5.toInt(),
    "797" to 0xFF797EC9.toInt(),
    "333" to 0xFF333333.toInt()
)

private val HlNames = listOf("yellow", "red", "grey", "olive", "blue", "pink", "cyan")

private val FontBarOn = Color(0xFF4D4CC8)

// 位图资源表（直接引用 R.drawable，避免 getIdentifier 被资源压缩误删）：名字 -> (浅色, 深色)
private val PngRes: Map<String, Pair<Int, Int>> = mapOf(
    "tb_hlbar_yellow" to (R.drawable.tb_hlbar_yellow to R.drawable.tb_hlbar_yellow_n),
    "tb_hlbar_red" to (R.drawable.tb_hlbar_red to R.drawable.tb_hlbar_red_n),
    "tb_hlbar_grey" to (R.drawable.tb_hlbar_grey to R.drawable.tb_hlbar_grey_n),
    "tb_hlbar_olive" to (R.drawable.tb_hlbar_olive to R.drawable.tb_hlbar_olive_n),
    "tb_hlbar_blue" to (R.drawable.tb_hlbar_blue to R.drawable.tb_hlbar_blue_n),
    "tb_hlbar_pink" to (R.drawable.tb_hlbar_pink to R.drawable.tb_hlbar_pink_n),
    "tb_hlbar_cyan" to (R.drawable.tb_hlbar_cyan to R.drawable.tb_hlbar_cyan_n),
    "tb_fcbar_dc2" to (R.drawable.tb_fcbar_dc2 to R.drawable.tb_fcbar_dc2_n),
    "tb_fc_dc2" to (R.drawable.tb_fc_dc2 to R.drawable.tb_fc_dc2_n),
    "tb_fc_dc2_sel" to (R.drawable.tb_fc_dc2_sel to R.drawable.tb_fc_dc2_sel_n),
    "tb_fcbar_ffa" to (R.drawable.tb_fcbar_ffa to R.drawable.tb_fcbar_ffa_n),
    "tb_fc_ffa" to (R.drawable.tb_fc_ffa to R.drawable.tb_fc_ffa_n),
    "tb_fc_ffa_sel" to (R.drawable.tb_fc_ffa_sel to R.drawable.tb_fc_ffa_sel_n),
    "tb_fcbar_75c" to (R.drawable.tb_fcbar_75c to R.drawable.tb_fcbar_75c_n),
    "tb_fc_75c" to (R.drawable.tb_fc_75c to R.drawable.tb_fc_75c_n),
    "tb_fc_75c_sel" to (R.drawable.tb_fc_75c_sel to R.drawable.tb_fc_75c_sel_n),
    "tb_fcbar_3da" to (R.drawable.tb_fcbar_3da to R.drawable.tb_fcbar_3da_n),
    "tb_fc_3da" to (R.drawable.tb_fc_3da to R.drawable.tb_fc_3da_n),
    "tb_fc_3da_sel" to (R.drawable.tb_fc_3da_sel to R.drawable.tb_fc_3da_sel_n),
    "tb_fcbar_797" to (R.drawable.tb_fcbar_797 to R.drawable.tb_fcbar_797_n),
    "tb_fc_797" to (R.drawable.tb_fc_797 to R.drawable.tb_fc_797_n),
    "tb_fc_797_sel" to (R.drawable.tb_fc_797_sel to R.drawable.tb_fc_797_sel_n),
    "tb_fcbar_333" to (R.drawable.tb_fcbar_333 to R.drawable.tb_fcbar_333_n),
    "tb_fc_333" to (R.drawable.tb_fc_333 to R.drawable.tb_fc_333_n),
    "tb_fc_333_sel" to (R.drawable.tb_fc_333_sel to R.drawable.tb_fc_333_sel_n),
    "tb_hsize_off" to (R.drawable.tb_hsize_off to R.drawable.tb_hsize_off_n),
    "tb_hsize_on" to (R.drawable.tb_hsize_on to R.drawable.tb_hsize_on_n)
)

private fun pngRes(name: String, dark: Boolean): Int {
    val p = PngRes.getValue(name)
    return if (dark) p.second else p.first
}

/** 工具栏条内一个按钮：38×28dp，按下/激活时垫圆角块。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FontBarButton(
    active: Boolean,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = LocalPalette.current
    val press = if (palette.isDark) Color(0xFF47494B) else Color(0xFFCFCFD0)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(Modifier.width(38.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(width = 38.dp, height = 28.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(if (pressed || active) press else Color.Transparent)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onLongClick = onLongClick,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) { content() }
    }
}

/**
 * 字体样式栏本体。[hidden] 是自定义页二级菜单里被隐藏的项（b/i/u/strike/highlight/textcolor/heading）。
 * 返回时由调用方决定弹出条：见 [FontBarPopupRow]。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FontBarRow(
    order: List<String>,
    hidden: List<String>,
    bold: Boolean,
    italic: Boolean,
    underline: Boolean,
    strike: Boolean,
    highlight: Boolean,
    hlColor: Int,
    textColor: Int,
    sizeLevel: Int,
    onBold: () -> Unit,
    onItalic: () -> Unit,
    onUnderline: () -> Unit,
    onStrike: () -> Unit,
    onHighlight: () -> Unit,
    onHighlightLong: () -> Unit,
    onColor: () -> Unit,
    onColorLong: () -> Unit,
    onSize: () -> Unit,
    highlightOpen: Boolean,
    colorOpen: Boolean,
    sizeOpen: Boolean
) {
    val palette = LocalPalette.current
    val bg = if (palette.isDark) Color(0xFF26282A) else Color(0xFFF5F5F5)
    val line = if (palette.isDark) Color(0xFF3A3C3E) else Color(0xFFCFCFD0)
    val ink = if (palette.isDark) Color(0xFFF4F4F5) else Color(0xFF1D1D1F)
    Column(Modifier.fillMaxWidth().background(bg)) {
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(line))
        Row(
            Modifier
                .fillMaxWidth()
                .height(43.5.dp)
                .horizontalScroll(rememberScrollState())
                .padding(start = 6.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (key in order) {
                if (key in hidden) continue
                when (key) {
                    "b" -> FontBarButton(false, onClick = onBold) {
                        Icon(painterResource(R.drawable.tb_f_bold), "粗体", tint = if (bold) FontBarOn else ink, modifier = Modifier.size(20.dp))
                    }
                    "i" -> FontBarButton(false, onClick = onItalic) {
                        Icon(painterResource(R.drawable.tb_f_italic), "斜体", tint = if (italic) FontBarOn else ink, modifier = Modifier.size(20.dp))
                    }
                    "u" -> FontBarButton(false, onClick = onUnderline) {
                        Icon(painterResource(R.drawable.tb_f_underline), "下划线", tint = if (underline) FontBarOn else ink, modifier = Modifier.size(20.dp))
                    }
                    "strike" -> FontBarButton(false, onClick = onStrike) {
                        Icon(painterResource(R.drawable.tb_f_strike), "删除线", tint = if (strike) FontBarOn else ink, modifier = Modifier.size(20.dp))
                    }
                    "highlight" -> FontBarButton(highlight || highlightOpen, onLongClick = onHighlightLong, onClick = onHighlight) {
                        val name = "tb_hlbar_" + HlNames.getOrElse(hlColor) { "yellow" }
                        Icon(painterResource(pngRes(name, palette.isDark)), "荧光笔", tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                    }
                    "textcolor" -> FontBarButton(textColor != 0 || colorOpen, onLongClick = onColorLong, onClick = onColor) {
                        val colorKey = FontBarColors.firstOrNull { it.second == textColor }?.first?.takeIf { it != "333" } ?: "dc2"
                        Icon(painterResource(pngRes("tb_fcbar_$colorKey", palette.isDark)), "文字颜色", tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                    }
                    "heading" -> FontBarButton(sizeLevel > 0 || sizeOpen, onClick = onSize) {
                        Icon(painterResource(pngRes(if (sizeLevel > 0) "tb_hsize_on" else "tb_hsize_off", palette.isDark)), "标题", tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

/** 弹出条外壳：白底（深色用表面色）、42dp 高、4dp 圆角、0.5dp 描边，左右内边距 6dp。 */
@Composable
private fun FontBarPopupShell(startPadding: Int, content: @Composable RowScope.() -> Unit) {
    val palette = LocalPalette.current
    Box(Modifier.padding(start = startPadding.dp, top = 4.dp, bottom = 4.dp)) {
        Row(
            Modifier
                .height(42.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (palette.isDark) Color(0xFF2E3033) else Color.White)
                .border(0.5.dp, if (palette.isDark) Color(0xFF47494B) else Color(0xFFCCCCCC), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/** 每个选项 36dp 宽（24dp + 左右各 6dp）。 */
@Composable
private fun PopupCell(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .width(36.dp)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) { content() }
}

/** 荧光笔弹出条：7 色 + 无（官方 editor_highlisht_style_list，已去掉会员锁）。 */
@Composable
internal fun HighlightPopupRow(anchorIndex: Int, highlighted: Boolean, current: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPalette.current
    val border = if (palette.isDark) Color(0x1AFFFFFF) else Color(0x1A000000)
    FontBarPopupShell(startPadding = (6 + anchorIndex * 38).coerceAtLeast(6)) {
        HighlightStyles.forEachIndexed { idx, (argb, _) ->
            val selected = if (idx == HighlightStyles.size - 1) !highlighted else highlighted && current == idx
            PopupCell({ onSelect(idx) }) {
                if (argb == null) {
                    Icon(
                        painterResource(R.drawable.tb_hl_none), null, tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Box(
                        Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(argb))
                            .then(if (selected) Modifier.border(1.dp, border, RoundedCornerShape(6.dp)) else Modifier)
                    )
                }
            }
        }
    }
}

/** 文字颜色弹出条：6 色圆点（官方 editor_fontcolor_style_list），选中项换带环图。 */
@Composable
internal fun ColorPopupRow(anchorIndex: Int, current: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPalette.current
    FontBarPopupShell(startPadding = (6 + anchorIndex * 38).coerceAtLeast(6)) {
        FontBarColors.forEach { (key, argb) ->
            val selected = if (current == 0) key == "333" else current == argb
            PopupCell({ onSelect(if (key == "333") 0 else argb) }) {
                Icon(
                    painterResource(pngRes(if (selected) "tb_fc_${key}_sel" else "tb_fc_$key", palette.isDark)),
                    null, tint = Color.Unspecified, modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/** 字号弹出条：H1 / H2 / H3 / 正文（官方 editor_fontsize_style_list）。选中项用官方选中紫。 */
@Composable
internal fun SizePopupRow(anchorIndex: Int, current: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) Color(0xFFF4F4F5) else Color(0xFF1D1D1F)
    FontBarPopupShell(startPadding = (6 + anchorIndex * 38).coerceAtLeast(6)) {
        val items = listOf(1 to R.drawable.tb_h1, 2 to R.drawable.tb_h2, 3 to R.drawable.tb_h3, 0 to R.drawable.tb_hcontent)
        items.forEach { (lvl, res) ->
            PopupCell({ onSelect(lvl) }) {
                Icon(
                    painterResource(res), null,
                    tint = if (current == lvl) FontBarOn else ink, modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * 悬浮在所在布局正上方（左边对齐）的弹出层，不占布局空间、不抢键盘焦点，
 * 对应官方字体栏弹出的荧光笔 / 颜色 / 字号 PopupWindow。
 */
@Composable
internal fun FloatingAbove(content: @Composable () -> Unit) {
    val provider = remember {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset = IntOffset(anchorBounds.left, (anchorBounds.top - popupContentSize.height).coerceAtLeast(0))
        }
    }
    Popup(popupPositionProvider = provider, properties = PopupProperties(focusable = false)) { content() }
}
