package com.xiaobu.app.ui.home

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
                text = "选择移动位置",
                fontSize = 18.sp,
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
                fontSize = 14.sp,
                color = if (folderStack.isEmpty()) palette.text else XiaobuColors.Primary,
                modifier = Modifier.clickable { folderStack = emptyList() }
            )
            folderStack.forEachIndexed { index, folder ->
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = palette.hint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = folder.title.ifBlank { "无标题" },
                    fontSize = 14.sp,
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
                        fontSize = 14.sp,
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
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DocCover(folder)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (folder.title.isBlank()) "无标题" else folder.title,
                            fontSize = 16.sp,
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
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "进入",
                        tint = palette.hint
                    )
                }
                RowDivider()
            }
        }

        // 底部：取消 / 放到当前位置
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { nav.back() },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.capsuleBg)
            ) {
                Text(text = "取消", fontSize = 16.sp, color = palette.text)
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
                    .height(48.dp)
            ) {
                Text(text = "放到当前位置", fontSize = 16.sp, color = Color.White)
            }
        }
    }
}
