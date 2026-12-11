package com.xiaobu.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.xiaobu.app.R
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import java.io.File

/** 图片导出预览的状态：files=null 表示还在生成。 */
class ExportPreviewState(val title: String, val files: List<File>?, val mode: String)

/**
 * 官方「导出图片」预览页（editor_export_fragment_layout）：
 * 顶栏 ← + 标题；中间逐张显示生成的图片（生成中转圈）；底栏「分享」「保存到相册」。
 */
@Composable
internal fun ExportPreviewDialog(
    state: ExportPreviewState,
    onSwitch: (String) -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    val palette = LocalPalette.current
    val files = state.files
    val bg = if (palette.isDark) palette.bg else Color.White
    val barBg = if (palette.isDark) palette.surface else Color(0xFFEBECEC)
    val ink = if (palette.isDark) palette.text else Color(0xFF16181A)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(bg)) {
            Box(Modifier.fillMaxWidth().height(48.dp).background(if (palette.isDark) palette.surface else Color.White)) {
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)) {
                    ArrowBackGlyph(tint = palette.icon, glyphSize = 24.dp)
                }
                Text(
                    state.title, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    color = if (palette.isDark) palette.textSecond else Color(0xFF696A6B),
                    modifier = Modifier.align(Alignment.Center)
                )
                if (state.mode != "mindimage") {
                    Box(Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) {
                        IconButton(onClick = { menu = true }) {
                            Icon(Icons.Outlined.MoreHoriz, contentDescription = "切换导出样式", tint = palette.icon)
                        }
                        if (menu) {
                            Popup(
                                alignment = Alignment.TopEnd,
                                offset = IntOffset(0, with(LocalDensity.current) { 44.dp.roundToPx() }),
                                onDismissRequest = { menu = false }
                            ) {
                                Column(
                                    Modifier
                                        .width(224.dp)
                                        .shadow(8.dp, RoundedCornerShape(12.dp))
                                        .background(palette.surface, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text("切换导出样式", fontSize = 12.sp, color = Color(0xFF797B7C))
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(
                                            Triple("longimage", "长图", R.drawable.ex_long_image),
                                            Triple("multiimage", "多图", R.drawable.ex_multi)
                                        ).forEach { (key, label, icon) ->
                                            val sel = state.mode == key
                                            Row(
                                                Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (sel) Color(0x1A5856D5) else Color.Transparent)
                                                    .clickable {
                                                        menu = false
                                                        if (!sel) onSwitch(key)
                                                    },
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    painterResource(icon), null,
                                                    tint = if (sel) XiaobuColors.Primary else if (palette.isDark) palette.text else Color.Unspecified,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(label, fontSize = 16.sp, color = if (sel) XiaobuColors.Primary else ink)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().background(if (palette.isDark) palette.bg else Color(0xFFF2F2F2))) {
                if (files == null) {
                    CircularProgressIndicator(
                        color = XiaobuColors.Primary, strokeWidth = 2.dp,
                        modifier = Modifier.align(Alignment.Center).size(32.dp)
                    )
                } else if (state.mode == "multiimage") {
                    // 多图：缩略图网格 + 序号（editor_item_export_segmented）
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(files) { i, f ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AsyncImage(
                                    model = f,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .border(0.5.dp, Color(0xFFE2E2E2), RoundedCornerShape(8.dp))
                                        .padding(1.dp)
                                )
                                Text(
                                    (i + 1).toString(), fontSize = 12.sp, color = Color(0xFF75757D),
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(files) { f ->
                            AsyncImage(
                                model = f,
                                contentDescription = null,
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth().background(Color.White)
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().background(barBg).padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                PreviewAction(R.drawable.ex_share, "分享", ink, files != null, onShare)
                Spacer(Modifier.width(54.dp))
                PreviewAction(R.drawable.ex_save, "保存到相册", ink, files != null, onSave)
            }
        }
    }
}

@Composable
private fun PreviewAction(icon: Int, label: String, ink: Color, enabled: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(82.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(icon), contentDescription = label,
            tint = ink.copy(alpha = if (enabled) 1f else 0.3f),
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, color = ink.copy(alpha = if (enabled) 1f else 0.3f))
    }
}
