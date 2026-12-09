package com.xiaobu.app.ui.nav

import androidx.navigation.NavController

/** 路由集中定义。 */
object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val EDITOR = "editor/{docId}"
    const val MINDMAP = "mindmap/{docId}"
    const val MOVE = "move/{docIds}"
    const val TRASH = "trash"
    const val TEMPLATES = "templates"
    const val TEMPLATE_PREVIEW = "template_preview/{templateId}"
    const val HISTORY = "history/{docId}"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val TERMS = "terms"
    const val PRIVACY = "privacy"
    const val BACKUP = "backup"
    const val DAY_STATUS = "day_status"
    const val IMPORT = "import"

    fun editor(docId: String) = "editor/$docId"
    fun mindmap(docId: String) = "mindmap/$docId"
    fun move(docIds: List<String>) = "move/${docIds.joinToString(",")}"
    fun templatePreview(templateId: String) = "template_preview/$templateId"
    fun history(docId: String) = "history/$docId"
}

/** 各屏共用的导航动作。 */
class NavActions(private val nav: NavController) {
    fun back() = nav.popBackStack()
    fun home() = nav.navigate(Routes.HOME) {
        popUpTo(Routes.HOME) { inclusive = true }
    }
    fun openEditor(docId: String) = nav.navigate(Routes.editor(docId))
    fun openMindMap(docId: String) = nav.navigate(Routes.mindmap(docId))
    /** 从导图页回编辑器（对照官方右二切换）：弹掉导图页再进编辑器。
     * 若栈里已有该文档的编辑器（从编辑器切过来），launchSingleTop 复用它；
     * 若从首页直接进导图，栈里没有编辑器，则新建一个。来回切不叠栈。 */
    fun backToEditor(docId: String) = nav.navigate(Routes.editor(docId)) {
        popUpTo(Routes.mindmap(docId)) { inclusive = true }
        launchSingleTop = true
    }
    fun openSearch() = nav.navigate(Routes.SEARCH)
    fun openMove(docIds: List<String>) = nav.navigate(Routes.move(docIds))
    fun openTrash() = nav.navigate(Routes.TRASH)
    fun openTemplates() = nav.navigate(Routes.TEMPLATES)
    fun openTemplatePreview(templateId: String) = nav.navigate(Routes.templatePreview(templateId))
    fun openHistory(docId: String) = nav.navigate(Routes.history(docId))
    fun openSettings() = nav.navigate(Routes.SETTINGS)
    fun openAbout() = nav.navigate(Routes.ABOUT)
    fun openTerms() = nav.navigate(Routes.TERMS)
    fun openPrivacy() = nav.navigate(Routes.PRIVACY)
    fun openBackup() = nav.navigate(Routes.BACKUP)
    fun openDayStatus() = nav.navigate(Routes.DAY_STATUS)
    fun openImport() = nav.navigate(Routes.IMPORT)
}
