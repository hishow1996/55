package com.xiaobu.app.ui.home

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
 * 选择移动位置页：文件夹列表（根目录 + 可进入子文件夹，带面包屑），
 * 底部“取消 / 放到当前位置”（主紫按钮），移动后返回。
 * 待移动的文档本身不出现在列表中，避免把文件夹移入自身。
 */
@Composable
fun MovePickerScreen(nav: NavActions, docIds: List<String>) {
    val palette = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = App.repo

    var folderStack by remember { mutableStateOf(listOf<Doc>()) }
    val currentParentId = folderStack.lastOrNull()?.id
    val allDocs by repo.docsIn(currentParentId).collectAsState(initial = emptyList())
    // 只显示文件夹，且排除待移动的文档自身
    val folders = allDocs.filter { it.isFolder && it.id !in docIds }

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    BackHandler(enabled = folderStack.isNotEmpty()) {
        folderStack = folderStack.dropLast(1)
    }

    var menuFolderId by remember { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<Doc?>(null) }
    var deleteTarget by remember { mutableStateOf<Doc?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        // 顶栏（对照 G4/083030）：无返回箭头。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "选择移动位置",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )
        }

        // 面包屑：根目录 > 文件夹…
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "根目录",
                fontSize = 13.sp,
                color = if (folderStack.isEmpty()) palette.text else XiaobuColors.Primary,
                modifier = Modifier.clickable { folderStack = emptyList() }
            )
            folderStack.forEachIndexed { index, folder ->
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = palette.hint,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = folder.title.ifBlank { "无标题" },
                    fontSize = 13.sp,
                    color = if (index == folderStack.lastIndex) palette.text else XiaobuColors.Primary,
                    modifier = Modifier.clickable { folderStack = folderStack.take(index + 1) }
                )
            }
        }

        // 文件夹列表
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            if (folders.isEmpty()) {
                item {
                    Text(
                        text = "这里没有子文件夹",
                        fontSize = 13.sp,
                        color = palette.hint,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
                    )
                }
            }
            items(folders, key = { it.id }) { folder ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { folderStack = folderStack + folder }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DocCover(folder)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (folder.title.isBlank()) "无标题" else folder.title,
                            fontSize = 15.sp,
                            color = palette.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "编辑于 ${formatEditTime(folder.updatedAt)}",
                            fontSize = 13.sp,
                            color = palette.hint,
                            maxLines = 1
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { menuFolderId = folder.id },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreHoriz,
                                contentDescription = "更多操作",
                                tint = palette.hint
                            )
                        }
                        DropdownMenu(
                            expanded = menuFolderId == folder.id,
                            onDismissRequest = { menuFolderId = null }
                        ) {
                            DropdownMenuItem(
                                text = { Text("重命名", color = palette.text) },
                                onClick = { menuFolderId = null; renameTarget = folder }
                            )
                            DropdownMenuItem(
                                text = { Text("删除", color = XiaobuColors.Danger) },
                                onClick = { menuFolderId = null; deleteTarget = folder }
                            )
                        }
                    }
                }
                RowDivider()
            }
        }

        // 底部：取消 / 放到当前位置
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { nav.back() },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.capsuleBg)
            ) {
                Text(text = "取消", fontSize = 15.sp, color = palette.text)
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = {
                    scope.launch {
                        docIds.forEach { id ->
                            repo.getDoc(id)?.let { repo.moveDoc(it, currentParentId) }
                        }
                        toast("已移动")
                        nav.back()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Text(text = "放到当前位置", fontSize = 15.sp, color = Color.White)
            }
        }
    }

    renameTarget?.let { folder ->
        InputDialog(
            title = "重命名",
            initialText = folder.title,
            placeholder = "文件夹名称",
            onConfirm = { name ->
                renameTarget = null
                if (name.isEmpty()) {
                    toast("名称不能为空")
                } else {
                    scope.launch {
                        repo.updateDoc(folder.copy(title = name))
                        toast("已重命名")
                    }
                }
            },
            onDismiss = { renameTarget = null }
        )
    }
    deleteTarget?.let { folder ->
        ConfirmDialog(
            title = "删除文件夹",
            message = "删除后将移入回收站，7 天内可恢复。确定删除「${folder.title.ifBlank { "无标题" }}」吗？",
            confirmText = "删除",
            danger = true,
            onConfirm = {
                deleteTarget = null
                scope.launch {
                    repo.trashDoc(folder)
                    toast("已移入回收站")
                }
            },
            onDismiss = { deleteTarget = null }
        )
    }
}
