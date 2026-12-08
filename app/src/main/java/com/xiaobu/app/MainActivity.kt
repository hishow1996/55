package com.xiaobu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xiaobu.app.ui.editor.EditorScreen
import com.xiaobu.app.ui.editor.HistoryScreen
import com.xiaobu.app.ui.editor.MindMapScreen
import com.xiaobu.app.ui.home.HomeScreen
import com.xiaobu.app.ui.home.MovePickerScreen
import com.xiaobu.app.ui.home.SearchScreen
import com.xiaobu.app.ui.home.SplashScreen
import com.xiaobu.app.ui.home.TemplateCenterScreen
import com.xiaobu.app.ui.home.TemplatePreviewScreen
import com.xiaobu.app.ui.home.TrashScreen
import com.xiaobu.app.ui.nav.NavActions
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
        // 界面重建时不会再走闪屏，直接换回纯白窗口背景。
        if (savedInstanceState != null) window.setBackgroundDrawableResource(android.R.color.white)
        App.repo = (application as XiaobuApp).repo
        // 启动意图：快捷方式 / 磁贴 / 小部件 / 待办提醒带入的动作，
        // 在 SplashScreen 的 onDone 回调里处理（见下方 pendingAction）。
        val launchAction = intent.getStringExtra("xiaobu_action")
        val launchOpenDocId = intent.getStringExtra("xiaobu_open_doc")
        setContent {
            val appearance by App.repo.prefs.appearance.collectAsState()
            var unlocked by remember { mutableStateOf(!App.repo.prefs.appLockEnabled.value) }
            // 待处理的启动动作：NavController 在 setContent 内创建，
            // 先存在 remember 的 MutableState 里，等闪屏结束后再处理。
            var pendingAction by remember { mutableStateOf(launchAction) }
            var pendingOpenDocId by remember { mutableStateOf(launchOpenDocId) }
            val scope = rememberCoroutineScope()
            XiaobuTheme(appearance = appearance) {
                if (!unlocked) {
                    LockScreen(onUnlocked = { unlocked = true })
                } else {
                    val navController = rememberNavController()
                    val nav = remember(navController) { NavActions(navController) }
                    NavHost(navController = navController, startDestination = Routes.SPLASH) {
                        composable(Routes.SPLASH) {
                            SplashScreen(onDone = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                }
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
                                                val doc = App.repo.createDoc("无标题")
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
                            })
                        }
                        composable(Routes.HOME) { HomeScreen(nav) }
                        composable(Routes.SEARCH) { SearchScreen(nav) }
                        composable(Routes.EDITOR) { backStack ->
                            val docId = backStack.arguments?.getString("docId") ?: ""
                            EditorScreen(nav, docId)
                        }
                        composable(Routes.MINDMAP) { backStack ->
                            val docId = backStack.arguments?.getString("docId") ?: ""
                            MindMapScreen(nav, docId)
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
                    }
                }
            }
        }
    }
}
