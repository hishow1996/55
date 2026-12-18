package com.xiaobu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xiaobu.app.ui.editor.EditorScreen
import com.xiaobu.app.ui.editor.HistoryScreen
import com.xiaobu.app.ui.editor.DocHost
import com.xiaobu.app.ui.editor.MindMapScreen
import com.xiaobu.app.ui.home.HomeScreen
import com.xiaobu.app.ui.home.MovePickerScreen
import com.xiaobu.app.ui.home.SearchScreen
import com.xiaobu.app.ui.home.TemplateCenterScreen
import com.xiaobu.app.ui.home.TemplatePreviewScreen
import com.xiaobu.app.ui.home.TrashScreen
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.nav.DocNavActions
import com.xiaobu.app.ui.nav.Routes
import com.xiaobu.app.ui.settings.AboutScreen
import com.xiaobu.app.ui.settings.BackupScreen
import com.xiaobu.app.ui.settings.DayStatusScreen
import com.xiaobu.app.ui.settings.LockScreen
import com.xiaobu.app.ui.settings.PrivacyScreen
import com.xiaobu.app.ui.settings.SettingsScreen
import com.xiaobu.app.ui.settings.TermsScreen
import com.xiaobu.app.ui.theme.XiaobuTheme
import com.xiaobu.app.util.getOrCreateTodayNote
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        App.repo = (application as XiaobuApp).repo
        // 启动意图：快捷方式 / 磁贴 / 小部件 / 待办提醒带入的动作，
        // 进入导航后处理（见下方 pendingAction）。界面重建时不重复执行。
        val launchAction = intent.getStringExtra("xiaobu_action").takeIf { savedInstanceState == null }
        val launchOpenDocId = intent.getStringExtra("xiaobu_open_doc").takeIf { savedInstanceState == null }
        setContent {
            val appearance by App.repo.prefs.appearance.collectAsState()
            var unlocked by remember { mutableStateOf(!App.repo.prefs.appLockEnabled.value) }
            // 待处理的启动动作：NavController 在 setContent 内创建，
            // 先存在 remember 的 MutableState 里，等导航就绪后再处理。
            var pendingAction by remember { mutableStateOf(launchAction) }
            var pendingOpenDocId by remember { mutableStateOf(launchOpenDocId) }
            val scope = rememberCoroutineScope()
            // 启动图案由系统启动窗口显示；首帧画出后把窗口背景换回纯白。
            LaunchedEffect(Unit) {
                withFrameNanos { }
                window.setBackgroundDrawableResource(android.R.color.white)
            }
            XiaobuTheme(appearance = appearance) {
                com.xiaobu.app.util.CrashReportDialog()
                if (!unlocked) {
                    LockScreen(onUnlocked = { unlocked = true })
                } else {
                    val navController = rememberNavController()
                    val nav = remember(navController) { NavActions(navController) }
                    // 官方打开 / 退出文档没有转场动画：白色加载页立即盖上来，首页不会被淡出成半透明再透出转圈。
                    // 文档页（大纲 / 导图）相关的进出一律无动画，其它页面保持默认淡入淡出。
                    fun isDoc(route: String?) = route == Routes.EDITOR || route == Routes.MINDMAP
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        enterTransition = {
                            if (isDoc(targetState.destination.route)) EnterTransition.None
                            else fadeIn(tween(700))
                        },
                        exitTransition = {
                            if (isDoc(targetState.destination.route) || isDoc(initialState.destination.route)) ExitTransition.None
                            else fadeOut(tween(700))
                        },
                        popEnterTransition = {
                            if (isDoc(initialState.destination.route)) EnterTransition.None
                            else fadeIn(tween(700))
                        },
                        popExitTransition = {
                            if (isDoc(initialState.destination.route)) ExitTransition.None
                            else fadeOut(tween(700))
                        }
                    ) {
                        composable(Routes.HOME) { HomeScreen(nav) }
                        composable(Routes.SEARCH) { SearchScreen(nav) }
                        composable(Routes.EDITOR) { backStack ->
                            val docId = backStack.arguments?.getString("docId") ?: ""
                            DocHost(nav, docId, startMind = false)
                        }
                        composable(Routes.MINDMAP) { backStack ->
                            val docId = backStack.arguments?.getString("docId") ?: ""
                            DocHost(nav, docId, startMind = true)
                        }
                        composable(Routes.MOVE) { backStack ->
                            val ids = backStack.arguments?.getString("docIds")
                                ?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
                            MovePickerScreen(nav, ids)
                        }
                        composable(Routes.TRASH) { TrashScreen(nav) }
                        composable(Routes.TEMPLATES) { TemplateCenterScreen(nav) }
                        composable(Routes.TEMPLATE_PREVIEW) { backStack ->
                            val id = backStack.arguments?.getString("templateId") ?: ""
                            TemplatePreviewScreen(nav, id)
                        }
                        composable(Routes.HISTORY) { backStack ->
                            val docId = backStack.arguments?.getString("docId") ?: ""
                            HistoryScreen(nav, docId)
                        }
                        composable(Routes.SETTINGS) { SettingsScreen(nav) }
                        composable(Routes.ABOUT) { AboutScreen(nav) }
                        composable(Routes.TERMS) { TermsScreen(nav) }
                        composable(Routes.PRIVACY) { PrivacyScreen(nav) }
                        composable(Routes.BACKUP) { BackupScreen(nav) }
                        composable(Routes.DAY_STATUS) { DayStatusScreen(nav) }
                        composable(Routes.IMPORT) {
                            com.xiaobu.app.ui.settings.ImportScreen(nav = nav, onBack = { nav.back() })
                        }
                    }
                    // 快捷方式 / 磁贴 / 小部件 / 提醒带入的动作（须在 NavHost 之后）。
                    LaunchedEffect(Unit) {
                        val action = pendingAction
                        val openDocId = pendingOpenDocId
                        pendingAction = null
                        pendingOpenDocId = null
                        if (action != null || openDocId != null) {
                            scope.launch {
                                when {
                                    openDocId != null -> {
                                        if (App.repo.getDoc(openDocId) != null) {
                                            nav.openEditor(openDocId)
                                        }
                                    }
                                    action == "create" -> {
                                        val doc = App.repo.createDoc("")
                                        nav.openEditor(doc.id)
                                    }
                                    action == "search" -> nav.openSearch()
                                    action == "daily_note" -> {
                                        val doc = getOrCreateTodayNote(App.repo)
                                        nav.openEditor(doc.id)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
