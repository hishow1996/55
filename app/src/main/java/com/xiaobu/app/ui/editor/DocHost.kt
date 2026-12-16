package com.xiaobu.app.ui.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.xiaobu.app.ui.nav.DocNavActions
import com.xiaobu.app.ui.nav.NavActions

/**
 * 文档页宿主：官方的大纲 / 导图是同一个页面里换视图（标题栏右侧图标切换，没有页面跳转、没有转场），
 * 这里同样只切换内部状态，不动导航栈。返回键 / 左上角返回都是直接退出文档。
 * 首页“新建思维导图”走 mindmap 路由，startMind=true 直接落在导图视图。
 */
@Composable
fun DocHost(nav: NavActions, docId: String, startMind: Boolean) {
    var mind by rememberSaveable(docId) { mutableStateOf(startMind) }
    val hostNav = remember(nav) {
        DocNavActions(nav, onMind = { mind = true }, onOutline = { mind = false })
    }
    if (mind) MindMapScreen(hostNav, docId) else EditorScreen(hostNav, docId)
}
