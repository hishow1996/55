package com.xiaobu.app.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.settings.SettingsTopBar
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.formatEditTime
import kotlinx.coroutines.launch

/**
 * 回收站：删除后 7 天内可恢复；每行恢复 / 彻底删除（二次确认弹窗）。
 */
@Composable
fun TrashScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = App.repo
    val trashDocs by repo.trashDocs().collectAsState(initial = emptyList())
    var deleteTarget by remember { mutableStateOf<Doc?>(null) }
    var showEmptyConfirm by remember { mutableStateOf(false) }

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        Box(Modifier.fillMaxWidth()) {
            SettingsTopBar(title = "回收站", onBack = { nav.back() })
            if (trashDocs.isNotEmpty()) {
                TextButton(
                    onClick = { showEmptyConfirm = true },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                ) {
                    Text(text = "清空", fontSize = 15.sp, color = palette.text)
                }
            }
        }

        if (trashDocs.isEmpty()) {
            EmptyState(text = "回收站是空的", icon = Icons.Outlined.Delete)
        } else {
            Text(
                text = "删除后可在7天内通过回收站进行恢复",
                fontSize = 13.sp,
                color = palette.hint,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(trashDocs, key = { it.id }) { doc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DocCover(doc)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (doc.title.isBlank()) "无标题" else doc.title,
                                fontSize = 18.sp,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "删除于 ${formatEditTime(doc.trashedAt ?: doc.updatedAt)}",
                                fontSize = 13.sp,
                                color = palette.hint,
                                maxLines = 1
                            )
                        }
                        TextButton(onClick = {
                            scope.launch {
                                val toRoot = repo.restoreDoc(doc)
                                toast(if (toRoot) "已恢复到文档根目录" else "恢复成功")
                            }
                        }) {
                            Text(text = "恢复", fontSize = 14.sp, color = XiaobuColors.Primary)
                        }
                        TextButton(onClick = { deleteTarget = doc }) {
                            Text(text = "彻底删除", fontSize = 14.sp, color = XiaobuColors.Danger)
                        }
                    }
                    RowDivider()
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

    // 彻底删除二次确认
    deleteTarget?.let { doc ->
        ConfirmDialog(
            title = "彻底删除",
            message = "将彻底删除「${doc.title.ifBlank { "无标题" }}」，删除后不可恢复，确定吗？",
            confirmText = "彻底删除",
            danger = true,
            onConfirm = {
                deleteTarget = null
                scope.launch {
                    repo.deleteForever(doc)
                    toast("已彻底删除")
                }
            },
            onDismiss = { deleteTarget = null }
        )
    }
}
