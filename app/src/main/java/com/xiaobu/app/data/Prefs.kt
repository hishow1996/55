package com.xiaobu.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 本地设置（SharedPreferences + StateFlow，便于 Compose 订阅）。
 * 外观：0=跟随系统 1=浅色 2=深色。字体大小：0=默认(16) 1=中号(18) 2=大号(20)。行间距：0=默认 1=宽松。
 * 图片显示：0=缩略图 1=大图。描述显示：0=仅第一行 1=全显示 2=全隐藏。字体样式：0=跟随系统 1=衬线 2=等宽 3=手写。
 * 进入主题方式：0=点圆点 1=点文字。
 */
class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)

    init {
        // 官方显示设置的取值与旧版不同（字号 默认/中号/大号，行距 默认/宽松），一次性迁移旧值。
        if (!sp.contains("display_v2")) {
            val e = sp.edit()
            e.putInt("font_size", if (sp.getInt("font_size", 1) == 2) 1 else 0)
            e.putInt("line_spacing", if (sp.getInt("line_spacing", 1) == 2) 1 else 0)
            e.putBoolean("display_v2", true)
            e.apply()
        }
    }

    private fun boolFlow(key: String, def: Boolean): MutableStateFlow<Boolean> =
        MutableStateFlow(sp.getBoolean(key, def))

    private fun intFlow(key: String, def: Int): MutableStateFlow<Int> =
        MutableStateFlow(sp.getInt(key, def))

    private fun stringFlow(key: String, def: String): MutableStateFlow<String> =
        MutableStateFlow(sp.getString(key, def) ?: def)

    private fun setBool(key: String, flow: MutableStateFlow<Boolean>, v: Boolean) {
        sp.edit().putBoolean(key, v).apply(); flow.value = v
    }

    private fun setInt(key: String, flow: MutableStateFlow<Int>, v: Int) {
        sp.edit().putInt(key, v).apply(); flow.value = v
    }

    private fun setString(key: String, flow: MutableStateFlow<String>, v: String) {
        sp.edit().putString(key, v).apply(); flow.value = v
    }

    val appearance = intFlow("appearance", 0)
    val fontSize = intFlow("font_size", 0)
    val lineSpacing = intFlow("line_spacing", 0) // 0=默认 1=宽松
    val fontFamily = intFlow("font_family", 0)
    val markdownEnabled = boolFlow("markdown", true)
    val imageSize = intFlow("image_size", 1)
    val descStyle = intFlow("desc_style", 0)
    val vibrate = boolFlow("vibrate", true)
    val todoSound = boolFlow("todo_sound", true)
    val pushEnabled = boolFlow("push", true)
    val rememberPosition = boolFlow("remember_position", true)
    val enterTopicMode = intFlow("enter_topic", 0)
    val todayStatus = boolFlow("today_status", true)
    val hideWatermark = boolFlow("hide_watermark", true) // 本地已解锁
    val proUnlocked = boolFlow("pro_unlocked", true) // 无支付，本地直接解锁
    val appLockEnabled = boolFlow("app_lock", false)
    val appLockPasswordHash = stringFlow("app_lock_pwd", "")
    val installDate = stringFlow("install_date", "")
    val lastDocId = stringFlow("last_doc_id", "")
    val firstLaunch = boolFlow("first_launch", true)
    val toolbarOrder = stringFlow("toolbar_order", "") // 逗号分隔的一级菜单 key 顺序，空=默认
    val toolbarHidden = stringFlow("toolbar_hidden", "") // 隐藏的一级菜单 key

    fun setAppearance(v: Int) = setInt("appearance", appearance, v)
    fun setFontSize(v: Int) = setInt("font_size", fontSize, v)
    fun setFontFamily(v: Int) = setInt("font_family", fontFamily, v)
    fun setLineSpacing(v: Int) = setInt("line_spacing", lineSpacing, v)
    fun setMarkdown(v: Boolean) = setBool("markdown", markdownEnabled, v)
    fun setImageSize(v: Int) = setInt("image_size", imageSize, v)
    fun setDescStyle(v: Int) = setInt("desc_style", descStyle, v)
    fun setVibrate(v: Boolean) = setBool("vibrate", vibrate, v)
    fun setTodoSound(v: Boolean) = setBool("todo_sound", todoSound, v)
    fun setPush(v: Boolean) = setBool("push", pushEnabled, v)
    fun setRememberPosition(v: Boolean) = setBool("remember_position", rememberPosition, v)
    fun setEnterTopic(v: Int) = setInt("enter_topic", enterTopicMode, v)
    fun setTodayStatus(v: Boolean) = setBool("today_status", todayStatus, v)
    fun setHideWatermark(v: Boolean) = setBool("hide_watermark", hideWatermark, v)
    fun setAppLock(v: Boolean) = setBool("app_lock", appLockEnabled, v)
    fun setAppLockPwd(hash: String) = setString("app_lock_pwd", appLockPasswordHash, hash)
    fun setInstallDate(v: String) = setString("install_date", installDate, v)
    fun setLastDocId(v: String) = setString("last_doc_id", lastDocId, v)
    fun setFirstLaunch(v: Boolean) = setBool("first_launch", firstLaunch, v)
    fun setToolbarOrder(v: String) = setString("toolbar_order", toolbarOrder, v)
    fun setToolbarHidden(v: String) = setString("toolbar_hidden", toolbarHidden, v)

    val _unused: StateFlow<Int> = MutableStateFlow(0).asStateFlow()
}
