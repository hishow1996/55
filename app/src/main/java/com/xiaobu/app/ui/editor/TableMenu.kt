package com.xiaobu.app.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.R
import com.xiaobu.app.ui.theme.LocalPalette

/** 表格行 / 列菜单请求：点了第几行（isRow）或第几列。 */
data class TableMenuReq(val nodeId: String, val isRow: Boolean, val index: Int)

private val TableMenuPurple = Color(0xFF5856D5)

/**
 * 官方表格“操作”菜单（TableMenuHandler → MoreMenu 类型 12 行 / 13 列，list_bottom_menu_dialog）：
 * 浅灰底圆角 12dp 的底部弹层，左右内边距 16dp；标题“操作”16sp，右侧 29×32dp 灰圆叉；
 * 下面 18dp 处一排 3 张卡片（白底圆角 8dp、外边距 3dp、上下内边距 16dp、24dp 图标 + 10dp + 12sp 文字），
 * 按下 / 选中时变淡紫底 + 1dp 紫描边。行：在上面添加行 / 在下面添加行 / 删除当前行；
 * 列：在前面添加列 / 在后面添加列 / 删除当前列（删除项官方不带图标）。
 */
@Composable
fun TableOpSheet(
    isRow: Boolean,
    onDismiss: () -> Unit,
    onAddBefore: () -> Unit,
    onAddAfter: () -> Unit,
    onDelete: () -> Unit,
    onDeleteTable: () -> Unit
) {
    val palette = LocalPalette.current
    OfficialSheet(onDismiss, dragHandle = false) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "操作", fontSize = 16.sp,
                    color = if (palette.isDark) palette.text else Color(0xFF26282A),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painterResource(R.drawable.tbl_sheet_close), contentDescription = "关闭",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(width = 29.dp, height = 32.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        )
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                TableOpCard(
                    if (isRow) "在上面添加行" else "在前面添加列",
                    if (isRow) R.drawable.tbl_menu_up else R.drawable.tbl_menu_left,
                    onAddBefore
                )
                TableOpCard(
                    if (isRow) "在下面添加行" else "在后面添加列",
                    if (isRow) R.drawable.tbl_menu_down else R.drawable.tbl_menu_right,
                    onAddAfter
                )
                // 官方删除项没有图标；按要求补一个垃圾桶图标（复用官方工具栏的删除图标，着色成与其他图标同灰）。
                TableOpCard(if (isRow) "删除当前行" else "删除当前列", R.drawable.tb_delete, onDelete, Color(0xFF535353))
            }
            // 一次删掉整个表格（官方没有这一项，按需求补充）。
            val danger = Color(0xFFDC2D1E)
            val interaction = remember { MutableInteractionSource() }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(3.dp)
                    .background(if (palette.isDark) palette.capsuleBg else Color.White, RoundedCornerShape(8.dp))
                    .clickable(interactionSource = interaction, indication = null, onClick = onDeleteTable)
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.tb_delete), contentDescription = null,
                    tint = danger, modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("删除表格", fontSize = 14.sp, color = danger)
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.TableOpCard(
    label: String, icon: Int?, onClick: () -> Unit, lightTint: Color = Color.Unspecified
) {
    val palette = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier
            .weight(1f)
            .padding(3.dp)
            .background(
                if (pressed) Color(0x1A5856D5) else if (palette.isDark) palette.capsuleBg else Color.White,
                shape
            )
            .then(if (pressed) Modifier.border(BorderStroke(1.dp, TableMenuPurple), shape) else Modifier)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 官方 list_item_bottom_menu 的图标位永远占 24dp（删除项没有图标，只是图标位空着），
        // 所以三张卡等高、文字在同一水平线上。
        if (icon != null) {
            Icon(
                painterResource(icon), contentDescription = null,
                tint = if (palette.isDark) palette.icon else lightTint,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Spacer(Modifier.size(24.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            label, fontSize = 12.sp,
            color = if (palette.isDark) palette.text else Color(0xFF26282A)
        )
    }
}

/** 行 / 列增删（官方 addRow / addCol / deleteRow / deleteCol 命令，index 语义同官方：前插用 index，后插用 index+1）。 */
fun TableData.addRowAt(index: Int): TableData {
    val cols = rows.firstOrNull()?.size ?: 1
    val at = index.coerceIn(0, rows.size)
    return TableData(rows.toMutableList().also { it.add(at, List(cols) { "" }) })
}

fun TableData.addColAt(index: Int): TableData =
    TableData(rows.map { r -> r.toMutableList().also { it.add(index.coerceIn(0, r.size), "") } })

fun TableData.deleteRowAt(index: Int): TableData =
    if (rows.size <= 1 || index !in rows.indices) this
    else TableData(rows.filterIndexed { i, _ -> i != index })

fun TableData.deleteColAt(index: Int): TableData =
    if ((rows.firstOrNull()?.size ?: 0) <= 1) this
    else TableData(rows.map { r -> r.filterIndexed { i, _ -> i != index } })
