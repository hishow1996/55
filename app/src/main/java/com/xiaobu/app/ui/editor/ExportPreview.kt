package com.xiaobu.app.ui.editor

import androidx.compose.foundation.background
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
class ExportPreviewState(val title: String, val files: List<File>?)

/**
 * 官方「导出图片」预览页（editor_export_fragment_layout）：
 * 顶栏 ← + 标题；中间逐张显示生成的图片（生成中转圈）；底栏「分享」「保存到相册」。
 */
@Composable
internal fun ExportPreviewDialog(
    state: ExportPreviewState,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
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
            }
            Box(Modifier.weight(1f).fillMaxWidth().background(if (palette.isDark) palette.bg else Color(0xFFF2F2F2))) {
                if (files == null) {
                    CircularProgressIndicator(
                        color = XiaobuColors.Primary, strokeWidth = 2.dp,
                        modifier = Modifier.align(Alignment.Center).size(32.dp)
                    )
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
