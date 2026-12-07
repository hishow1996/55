package com.xiaobu.app.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.nav.NavActions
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

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        // 顶栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { nav.back() }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "返回", tint = palette.text)
            }
            Text(
                text = "回收站",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )
        }

        if (trashDocs.isEmpty()) {
            EmptyState(text = "回收站是空的", icon = Icons.Filled.Delete)
        } else {
            Text(
                text = "删除后 7 天内可恢复，彻底删除后不可恢复",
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
                                fontSize = 16.sp,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "删除于 ${formatEditTime(doc.trashedAt ?: doc.updatedAt)}",
                                fontSize = 13.sp,
                                color = palette.hint,
                                maxLines = 1
                            )
                        }
                        TextButton(onClick = {
                            scope.launch {
                                repo.restoreDoc(doc)
                                toast("已恢复")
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
