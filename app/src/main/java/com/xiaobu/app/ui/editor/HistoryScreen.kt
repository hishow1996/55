package com.xiaobu.app.ui.editor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.DocVersion
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ExportUtil
import com.xiaobu.app.util.Json
import com.xiaobu.app.util.formatDate
import kotlinx.coroutines.launch

/**
 * 历史版本：列表（时间 + 标题），点按预览弹窗（快照转 Markdown 文本），
 * 恢复按钮调 repo.restoreVersion 后返回编辑器。
 * 版本在离开编辑器时由 EditorScreen 调 repo.saveVersion 写入（最多保留 20 个）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(nav: NavActions, docId: String) {
    val repo = App.repo
    val palette = LocalPalette.current
    val scope = rememberCoroutineScope()
    val versions by repo.versions.versionsOf(docId).collectAsState(initial = emptyList())
    var preview by remember { mutableStateOf<DocVersion?>(null) }
    var restoring by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("历史版本", color = palette.text, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { nav.back() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = palette.text)
                    }
                }
            )
        },
        containerColor = palette.bg
    ) { padding ->
        if (versions.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
            ) {
                Text("暂无历史版本", color = palette.hint, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "离开编辑器时会自动保存一个版本，之后可在这里查看和恢复。",
                    color = palette.hint, fontSize = 14.sp
                )
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(versions.size, key = { versions[it].id }) { idx ->
                    val v = versions[idx]
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { preview = v }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.History, contentDescription = null,
                            tint = XiaobuColors.Primary
                        )
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(
                                v.title.ifBlank { "无标题" },
                                color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Medium
                            )
                            Text(
                                formatDate(v.createdAt),
                                color = palette.hint, fontSize = 13.sp
                            )
                        }
                        TextButton(onClick = {
                            restoring = true
                            scope.launch {
                                repo.restoreVersion(v)
                                restoring = false
                                nav.back()
                            }
                        }) {
                            Text("恢复", color = XiaobuColors.Primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // 预览弹窗：快照 JSON -> 节点 -> Markdown 文本展示。
    preview?.let { v ->
        val nodes = remember(v.id) { Json.nodesFromJson(v.snapshotJson, v.docId) }
        val markdown = remember(v.id) {
            ExportUtil.buildMarkdown(
                com.xiaobu.app.data.Doc(id = v.docId, title = v.title),
                nodes
            )
        }
        AlertDialog(
            onDismissRequest = { preview = null },
            title = {
                Text(
                    "${v.title.ifBlank { "无标题" }} · ${formatDate(v.createdAt)}",
                    color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    markdown,
                    color = palette.textSecond, fontSize = 14.sp,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            repo.restoreVersion(v)
                            preview = null
                            nav.back()
                        }
                    },
                    enabled = !restoring
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null)
                    Text("恢复此版本")
                }
            },
            dismissButton = {
                TextButton(onClick = { preview = null }) { Text("关闭", color = palette.hint) }
            },
            containerColor = palette.surface
        )
    }
}
