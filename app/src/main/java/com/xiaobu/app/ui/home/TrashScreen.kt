package com.xiaobu.app.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import kotlinx.coroutines.launch

/**
 * 回收站（对照官方 4.3.3）：页面底色 #F7F7F7、56dp 标题栏（返回 + 左对齐 16sp 粗体标题）、
 * 行样式与首页文档列表相同；点行或点 ··· 弹出底部面板“恢复 / 彻底删除”。
 * 提示：删除后可在 7 天内恢复。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = App.repo
    val allTrash by repo.trashDocs().collectAsState(initial = emptyList())
    // 文件夹被删时里面的内容也一起进了回收站；列表里只显示最外层，恢复 / 删除文件夹时内容跟着走。
    val trashDocs = remember(allTrash) {
        val ids = allTrash.map { it.id }.toSet()
        allTrash.filter { it.parentId == null || it.parentId !in ids }
    }
    var menuDoc by remember { mutableStateOf<Doc?>(null) }
    var deleteTarget by remember { mutableStateOf<Doc?>(null) }
    var showEmptyConfirm by remember { mutableStateOf(false) }
    val pageBg = if (palette.isDark) palette.bg else MinePageBg

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { nav.back() },
                contentAlignment = Alignment.Center
            ) {
                ArrowBackGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
            Text(
                text = "回收站",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            if (trashDocs.isNotEmpty()) {
                Text(
                    text = "清空",
                    fontSize = 15.sp,
                    color = palette.text,
                    modifier = Modifier
                        .clickable { showEmptyConfirm = true }
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }
        }

        if (trashDocs.isEmpty()) {
            EmptyState(text = "没有文档", icon = Icons.Outlined.Delete)
        } else {
            Text(
                text = "删除后可在7天内通过回收站进行恢复",
                fontSize = 12.sp,
                color = if (palette.isDark) palette.hint else Color(0xFFB2B3B4),
                modifier = Modifier.padding(start = 18.dp, top = 2.dp, bottom = 6.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(trashDocs, key = { it.id }) { doc ->
                    DocRow(
                        doc = doc,
                        showEditPrefix = false,
                        onClick = { menuDoc = doc },
                        onMoreClick = { menuDoc = doc }
                    )
                    RowDivider()
                }
            }
        }
    }

    menuDoc?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { menuDoc = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (palette.isDark) palette.bg else MenuSheetStyle.LightBg,
            shape = MenuSheetStyle.Shape,
            scrimColor = Color.Black.copy(alpha = if (palette.isDark) 0.5f else 0.15f),
            dragHandle = null
        ) {
            Column(modifier = Modifier.padding(bottom = 20.dp)) {
                MenuSheetHeader(title = doc.title.ifBlank { "无标题" }, onDismiss = { menuDoc = null })
                MenuActionRow {
                    MenuActionCard(
                        MenuIcons.Restore, "恢复",
                        {
                            menuDoc = null
                            scope.launch {
                                val toRoot = repo.restoreDoc(doc)
                                toast(if (toRoot) "已恢复到文档根目录" else "恢复成功")
                            }
                        },
                        Modifier.weight(1f)
                    )
                    MenuActionCard(
                        MenuIcons.Trash, "彻底删除",
                        { menuDoc = null; deleteTarget = doc },
                        Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showEmptyConfirm) {
        ConfirmDialog(
            title = "清空回收站",
            message = "清空回收站后文件将无法找回，是否清空？",
            confirmText = "清空",
            danger = true,
            onConfirm = {
                showEmptyConfirm = false
                scope.launch {
                    repo.emptyTrash()
                    toast("清空成功")
                }
            },
            onDismiss = { showEmptyConfirm = false }
        )
    }

    deleteTarget?.let { doc ->
        ConfirmDialog(
            title = if (doc.isFolder) "确定彻底删除此文件夹？" else "确定彻底删除此文档？",
            message = "点击确定会物理删除所有数据，无法恢复，务必谨慎操作",
            confirmText = "确定",
            danger = true,
            onConfirm = {
                deleteTarget = null
                scope.launch {
                    repo.deleteForever(doc)
                    toast("删除成功")
                }
            },
            onDismiss = { deleteTarget = null }
        )
    }
}
