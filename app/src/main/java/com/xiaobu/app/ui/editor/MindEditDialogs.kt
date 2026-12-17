package com.xiaobu.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

/** 导图主题「描述」输入框（同链接对话框的官方样式，多行）。 */
@Composable
internal fun MindDescDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    var text by remember { mutableStateOf(initial) }
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { fr.requestFocus() }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.padding(horizontal = 24.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(palette.surface)) {
                Text(
                    "描述", fontSize = 17.sp, color = ink, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .heightIn(min = 96.dp, max = 220.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (palette.isDark) palette.capsuleBg else Color.White)
                        .border(1.dp, if (palette.isDark) palette.divider else OfficialColors.Divider2, RoundedCornerShape(6.dp))
                        .padding(12.dp)
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        textStyle = TextStyle(color = ink, fontSize = 16.sp),
                        cursorBrush = SolidColor(XiaobuColors.Primary),
                        modifier = Modifier.fillMaxWidth().focusRequester(fr),
                        decorationBox = { inner ->
                            if (text.isEmpty()) Text("添加描述", color = OfficialColors.Hint, fontSize = 16.sp)
                            inner()
                        }
                    )
                }
                val dv = if (palette.isDark) palette.divider else OfficialColors.Divider
                Box(Modifier.fillMaxWidth().height(0.5.dp).background(dv))
                Row(Modifier.fillMaxWidth().height(50.dp)) {
                    Box(Modifier.weight(1f).fillMaxSize().clickable { onDismiss() }, contentAlignment = Alignment.Center) {
                        Text("取消", fontSize = 17.sp, color = ink)
                    }
                    Box(Modifier.width(0.5.dp).fillMaxSize().background(dv))
                    Box(Modifier.weight(1f).fillMaxSize().clickable { onConfirm(text.trim()) }, contentAlignment = Alignment.Center) {
                        Text("确定", fontSize = 17.sp, color = XiaobuColors.Primary)
                    }
                }
            }
        }
    }
}

/** 导图主题「表格」编辑：可直接改每个单元格，加减行列，删除整个表格。 */
@Composable
internal fun MindTableDialog(
    initial: TableData,
    onDismiss: () -> Unit,
    onSave: (TableData) -> Unit,
    onDeleteTable: () -> Unit
) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    var rows by remember { mutableStateOf(initial.rows.map { it.toList() }) }
    val cols = rows.maxOfOrNull { it.size } ?: 1
    fun set(r: Int, c: Int, v: String) {
        rows = rows.mapIndexed { ri, row ->
            if (ri != r) row else List(cols) { ci -> if (ci == c) v else row.getOrElse(ci) { "" } }
        }
    }
    val dv = if (palette.isDark) palette.divider else OfficialColors.Divider
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.padding(horizontal = 20.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(palette.surface)) {
                Text(
                    "表格", fontSize = 17.sp, color = ink, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp)
                )
                Column(
                    Modifier
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    rows.forEachIndexed { ri, row ->
                        Row {
                            for (ci in 0 until cols) {
                                Box(
                                    Modifier
                                        .width(88.dp)
                                        .heightIn(min = 38.dp)
                                        .border(0.5.dp, dv)
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    BasicTextField(
                                        value = row.getOrElse(ci) { "" },
                                        onValueChange = { set(ri, ci, it) },
                                        textStyle = TextStyle(color = ink, fontSize = 14.sp),
                                        cursorBrush = SolidColor(XiaobuColors.Primary),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    @Composable
                    fun Chip(label: String, enabled: Boolean = true, danger: Boolean = false, onClick: () -> Unit) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (palette.isDark) palette.capsuleBg else Color(0xFFF4F4F5))
                                .clickable(enabled = enabled, onClick = onClick)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                label, fontSize = 13.sp,
                                color = when {
                                    !enabled -> ink.copy(alpha = 0.3f)
                                    danger -> Color(0xFFEF042A)
                                    else -> ink
                                }
                            )
                        }
                    }
                    Chip("+行") { rows = rows + listOf(List(cols) { "" }) }
                    Chip("+列") { rows = rows.map { it + "" } }
                    Chip("-行", rows.size > 1) { rows = rows.dropLast(1) }
                    Chip("-列", cols > 1) { rows = rows.map { it.take(cols - 1) } }
                    Chip("删表", danger = true) { onDeleteTable() }
                }
                Box(Modifier.fillMaxWidth().height(0.5.dp).background(dv))
                Row(Modifier.fillMaxWidth().height(50.dp)) {
                    Box(Modifier.weight(1f).fillMaxSize().clickable { onDismiss() }, contentAlignment = Alignment.Center) {
                        Text("取消", fontSize = 17.sp, color = ink)
                    }
                    Box(Modifier.width(0.5.dp).fillMaxSize().background(dv))
                    Box(
                        Modifier.weight(1f).fillMaxSize().clickable {
                            onSave(TableData(rows.map { r -> List(cols) { c -> r.getOrElse(c) { "" } } }))
                        },
                        contentAlignment = Alignment.Center
                    ) { Text("保存", fontSize = 17.sp, color = XiaobuColors.Primary) }
                }
            }
        }
    }
}
