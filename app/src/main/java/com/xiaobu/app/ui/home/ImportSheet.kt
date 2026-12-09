package com.xiaobu.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.R
import com.xiaobu.app.ui.theme.LocalPalette

/** 导入面板里的四种文件类型；ext 是允许的扩展名。 */
internal enum class ImportKind(val label: String, val exts: Set<String>) {
    XMIND("导入 Xmind", setOf("xmind")),
    FREEMIND("导入 Freemind", setOf("mm")),
    OPML("导入 OPML", setOf("opml", "xml")),
    MARKDOWN("导入 Markdown", setOf("md", "markdown", "txt"))
}

/**
 * 导入面板（对照官方 4.3.3 实机截图）：标题“导入文件”16sp + 副标题“现已支持导入以下文件类型”12sp #777，
 * 右侧 29dp 关闭钮；下方白色圆角列表，4 行各 55dp，文字在左、20dp 文件类型图标在右。
 */
@Composable
internal fun ImportSheetContent(onDismiss: () -> Unit, onPick: (ImportKind) -> Unit) {
    val palette = LocalPalette.current
    val closeMark = if (palette.isDark) palette.hint else MenuSheetStyle.LightCloseMark
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "导入文件",
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.sp,
                    color = if (palette.isDark) palette.text else MenuSheetStyle.LightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "现已支持导入以下文件类型",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.sp,
                    color = if (palette.isDark) palette.hint else Color(0xFF777777)
                )
            }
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
        MenuListGroup {
            val kinds = ImportKind.values()
            kinds.forEachIndexed { i, kind ->
                val res = when (kind) {
                    ImportKind.XMIND -> if (palette.isDark) R.drawable.import_icon_xmind_night else R.drawable.import_icon_xmind
                    ImportKind.FREEMIND -> if (palette.isDark) R.drawable.import_icon_freemind_night else R.drawable.import_icon_freemind
                    ImportKind.OPML -> if (palette.isDark) R.drawable.import_icon_opml_night else R.drawable.import_icon_opml
                    ImportKind.MARKDOWN -> if (palette.isDark) R.drawable.import_icon_markdown_night else R.drawable.import_icon_markdown
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 55.dp)
                        .clickable { onPick(kind) }
                        .drawBehind {
                            if (i < kinds.size - 1) {
                                val s = 0.67.dp.toPx()
                                val line = if (palette.isDark) palette.divider else MenuSheetStyle.LightDivider
                                drawLine(line, Offset(0f, size.height - s / 2), Offset(size.width, size.height - s / 2), s)
                            }
                        }
                        .padding(start = 18.dp, end = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = kind.label,
                        fontSize = 16.sp,
                        letterSpacing = 0.sp,
                        color = if (palette.isDark) palette.text else MenuSheetStyle.LightText,
                        modifier = Modifier.weight(1f)
                    )
                    Image(painter = painterResource(res), contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
