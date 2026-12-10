package com.xiaobu.app.ui.editor

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.xiaobu.app.R
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.theme.LocalPalette

private val Purple = Color(0xFF5856D5)
const val MIND_VIP_HINT = "你当前账号为免费版，暂无法使用此结构，请在开通高级版后再使用"
const val MIND_VIP_SCHEME_HINT = "你当前账号为免费版，暂无法使用此配色，请在开通高级版后再使用"

/** 画布背景色可选项：0=跟随配色。 */
private val CanvasBgChoices = listOf(
    0 to "跟随配色",
    0xFFFFFFFF.toInt() to "白",
    0xFFF2F2F7.toInt() to "浅灰",
    0xFFFFF8E7.toInt() to "米黄",
    0xFFEAF3FF.toInt() to "浅蓝",
    0xFFEAF7EA.toInt() to "浅绿",
    0xFFFFF0F3.toInt() to "浅粉",
    0xFF2C2C2E.toInt() to "深灰",
    0xFF000000.toInt() to "黑"
)

/**
 * 官方「思维导图样式」面板：底部约 62% 高、不压暗画布。
 * 顶部「结构 / 配色」分段切换，右上 ⋯ 菜单有「保存为默认样式」「历史配色」。
 */
@Composable
fun MindStylePanel(
    modifier: Modifier,
    style: MindStyle,
    onStyle: (MindStyle) -> Unit
) {
    val palette = LocalPalette.current
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val panelBg = if (palette.isDark) Color(0xFF1C1C1E) else Color(0xFFF7F7F7)
    val cardBg = if (palette.isDark) Color(0xFF2C2C2E) else Color.White
    val cardBorder = if (palette.isDark) Color(0xFF3A3A3C) else Color(0xFFF0EFEE)
    var tab by remember { mutableStateOf(0) }           // 0 结构 1 配色
    var menu by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(false) }
    var pickBg by remember { mutableStateOf(false) }
    var historyList by remember { mutableStateOf(MindStyle.history(ctx)) }

    fun toast(s: String) = Toast.makeText(ctx, s, Toast.LENGTH_SHORT).show()

    fun applyScheme(sc: MScheme) {
        if (sc.vip) { toast(MIND_VIP_SCHEME_HINT); return }
        MindStyle.pushHistory(ctx, sc.name)
        historyList = MindStyle.history(ctx)
        onStyle(style.copy(scheme = sc.name))
    }

    Column(
        modifier
            .fillMaxWidth()
            .fillMaxHeight(0.62f)
            .background(panelBg, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
    ) {
        // ---- 顶部：分段切换 / 历史配色标题 + ⋯ ----
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 6.dp)
                .height(36.dp)
        ) {
            if (history) {
                IconButton(onClick = { history = false }, modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) {
                    ArrowBackGlyph(tint = palette.icon, glyphSize = 24.dp)
                }
                Text("历史配色", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
            } else {
                Row(
                    Modifier
                        .align(Alignment.Center)
                        .width(200.dp)
                        .height(31.dp)
                        .background(if (palette.isDark) Color(0xFF2C2C2E) else Color(0xFFF0EFEE), RoundedCornerShape(9.dp))
                        .padding(2.dp)
                ) {
                    listOf("结构", "配色").forEachIndexed { i, label ->
                        val sel = tab == i
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (sel) Modifier
                                        .background(cardBg, RoundedCornerShape(7.dp))
                                        .border(0.5.dp, Color(0x0B000000), RoundedCornerShape(7.dp))
                                    else Modifier
                                )
                                .clickable { tab = i; pickBg = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label, fontSize = 14.sp, color = palette.text,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)) {
                    IconButton(onClick = { menu = true }) {
                        Icon(Icons.Outlined.MoreHoriz, contentDescription = "更多", tint = palette.icon)
                    }
                    if (menu) {
                        Popup(
                            alignment = Alignment.TopEnd,
                            offset = IntOffset(0, with(density) { 40.dp.roundToPx() }),
                            onDismissRequest = { menu = false }
                        ) {
                            Column(
                                Modifier
                                    .width(170.dp)
                                    .shadow(8.dp, RoundedCornerShape(12.dp))
                                    .background(cardBg, RoundedCornerShape(12.dp))
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            menu = false
                                            MindStyle.saveAsDefault(ctx, style)
                                            toast("已保存为默认样式")
                                        }
                                        .padding(horizontal = 16.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(painterResource(R.drawable.mm_style_save), null, tint = Color.Unspecified, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text("保存为默认样式", color = palette.text, fontSize = 15.sp)
                                }
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            menu = false
                                            historyList = MindStyle.history(ctx)
                                            history = true
                                        }
                                        .padding(horizontal = 16.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(painterResource(R.drawable.mm_style_history), null, tint = Color.Unspecified, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text("历史配色", color = palette.text, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- 内容 ----
        val scroll = rememberScrollState()
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 18.dp)
        ) {
            if (history) {
                if (historyList.isEmpty()) {
                    Text("还没有历史配色", color = palette.hint, fontSize = 14.sp, modifier = Modifier.padding(top = 40.dp).fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                } else {
                    Spacer(Modifier.height(6.dp))
                    SchemeGrid(historyList.map { mindScheme(it) }, style.scheme, ::applyScheme)
                }
            } else if (tab == 0) {
                MindStructSections.forEach { section ->
                    Text(
                        section.title, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp)
                    )
                    section.items.chunked(3).forEachIndexed { ri, row ->
                        if (ri > 0) Spacer(Modifier.height(12.7.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.7.dp)) {
                            row.forEach { item ->
                                StructCell(
                                    item = item,
                                    selected = style.matches(item),
                                    cardBg = cardBg,
                                    cardBorder = cardBorder,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (item.vip) toast(MIND_VIP_HINT) else onStyle(style.with(item))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            } else {
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(cardBg, RoundedCornerShape(9.dp))
                        .clickable { pickBg = !pickBg }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("画布背景色", color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    val cur = if (style.canvasBg != 0) Color(style.canvasBg) else mindScheme(style.scheme).canvasBg
                    Box(
                        Modifier
                            .size(36.dp, 24.dp)
                            .background(cur, RoundedCornerShape(6.dp))
                            .border(0.5.dp, Color(0xFFDEDEE1), RoundedCornerShape(6.dp))
                    )
                }
                if (pickBg) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .background(cardBg, RoundedCornerShape(9.dp))
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CanvasBgChoices.forEach { (argb, _) ->
                            val sel = style.canvasBg == argb
                            Box(
                                Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (argb == 0) Color.Transparent else Color(argb))
                                    .border(if (sel) 2.dp else 0.5.dp, if (sel) Purple else Color(0xFFDEDEE1), CircleShape)
                                    .clickable { onStyle(style.copy(canvasBg = argb)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (argb == 0) Text("自", fontSize = 11.sp, color = palette.hint)
                            }
                        }
                    }
                }
                listOf("简约", "浅色", "深色").forEach { g ->
                    Text(
                        g, color = palette.hint, fontSize = 14.sp,
                        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp).heightIn(min = 18.dp)
                    )
                    SchemeGrid(MindSchemes.filter { it.group == g && it.name != "default" }, style.scheme, ::applyScheme)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SchemeGrid(list: List<MScheme>, selectedName: String, onPick: (MScheme) -> Unit) {
    list.chunked(3).forEachIndexed { ri, row ->
        if (ri > 0) Spacer(Modifier.height(12.7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.7.dp)) {
            row.forEach { sc ->
                SchemeCard(sc, sc.name == selectedName, Modifier.weight(1f)) { onPick(sc) }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun StructCell(
    item: MindStructItem,
    selected: Boolean,
    cardBg: Color,
    cardBorder: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier
            .aspectRatio(1.6f)
            .clip(shape)
            .background(cardBg)
            .border(if (selected) 1.dp else 0.5.dp, if (selected) Purple else cardBorder, shape)
            .clickable(onClick = onClick)
    ) {
        if (selected) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .background(Color(0xFFE5E5FF), RoundedCornerShape(7.dp))
            )
        }
        Image(
            painter = painterResource(if (selected) item.iconActive else item.icon),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 8.dp)
        )
        if (item.vip) {
            Icon(
                painterResource(R.drawable.mm_vip_lock), null, tint = Color.Unspecified,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(16.dp)
            )
        }
    }
}

@Composable
private fun SchemeCard(sc: MScheme, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier
            .aspectRatio(1.6f)
            .clip(shape)
            .background(sc.cardBg)
            .border(if (selected) 1.dp else 0.5.dp, if (selected) Purple else Color(0xFFDEDEE1), shape)
            .clickable(onClick = onClick)
    ) {
        Text(
            sc.label, color = sc.cardText, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp)
        )
        Canvas(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 12.dp)
                .size(60.dp, 15.dp)
        ) {
            val d = density
            val ink = sc.cardText
            val bigW = 23.7f * d
            val bigH = 14.7f * d
            val midW = 14.8f * d
            val midH = 10.6f * d
            val lineW = 11.8f * d
            val lineH = 1.6f * d
            val cy = size.height / 2f
            fun bar(x: Float, w: Float, a: Float) =
                drawRoundRect(ink.copy(alpha = a), Offset(x, cy - lineH / 2f), Size(w, lineH), CornerRadius(lineH / 2f))
            when (sc.label) {
                "纯境" -> {
                    bar(0f, bigW, 1f); bar(28f * d, midW, 0.3f); bar(47f * d, lineW, 0.3f)
                }
                "明线" -> {
                    val sw = 1.2f * d
                    drawRoundRect(
                        ink, Offset(sw / 2f, cy - bigH / 2f + sw / 2f), Size(bigW - sw, bigH - sw),
                        CornerRadius(3f * d), style = Stroke(width = sw)
                    )
                    bar(28f * d, midW, 0.3f); bar(47f * d, lineW, 0.3f)
                }
                "素页" -> {
                    drawRoundRect(ink, Offset(0f, cy - bigH / 2f), Size(bigW, bigH), CornerRadius(3f * d))
                    bar(28f * d, midW, 0.3f); bar(47f * d, lineW, 0.3f)
                }
                else -> {
                    val big = if (sc.rootBg.alpha > 0.5f) sc.rootBg else ink
                    drawRoundRect(big, Offset(0f, cy - bigH / 2f), Size(bigW, bigH), CornerRadius(3f * d))
                    drawRoundRect(ink.copy(alpha = 0.3f), Offset(28f * d, cy - midH / 2f), Size(midW, midH), CornerRadius(3f * d))
                    bar(47f * d, lineW, 0.3f)
                }
            }
        }
        if (sc.vip) {
            Icon(
                painterResource(R.drawable.mm_vip_lock), null, tint = Color.Unspecified,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(16.dp)
            )
        }
    }
}
