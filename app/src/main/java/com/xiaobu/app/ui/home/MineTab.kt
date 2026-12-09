package com.xiaobu.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import kotlinx.coroutines.launch
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.settings.SettingsTextDialog
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** “我的”页浅色实测色（对照官方截图）；深色沿用主题色。页面底色在 HomeScreen 里用。 */
internal val MinePageBg = Color(0xFFF7F7F7)

private class MineColors(
    val card: Color,
    val text: Color,
    val faint: Color,
    val gray: Color,
    val sub: Color,
    val chevron: Color,
    val line: Color,
    val statLine: Color,
    val dot: Color,
    val dotOn: Color
)

@Composable
private fun mineColors(): MineColors {
    val p = LocalPalette.current
    return if (p.isDark) {
        MineColors(
            card = p.capsuleBg, text = p.text, faint = p.hint, gray = p.hint, sub = p.hint,
            chevron = p.hint, line = p.divider, statLine = p.divider, dot = p.divider,
            dotOn = Color(0xFF6C6AB0)
        )
    } else {
        MineColors(
            card = Color.White, text = Color(0xFF1C1C1C), faint = Color(0xFFBEC0BF),
            gray = Color(0xFF838287), sub = Color(0xFF757479), chevron = Color(0xFFB2B2B2),
            line = Color(0xFFEBEDEC), statLine = Color(0xFFDEDEE0), dot = Color(0xFFF4F4F4),
            dotOn = Color(0xFFDDDDF7)
        )
    }
}

private object MineIcons {
    val Trophy = lineIcon(
        "Trophy",
        "M7 5 Q7 3.7 8.3 3.7 H15.7 Q17 3.7 17 5 V9.5 C17 12.3 14.8 14.3 12 14.3 C9.2 14.3 7 12.3 7 9.5 Z M7 5 H6 C4.6 5 3.6 6 3.6 7.2 C3.6 8.5 4.8 9.5 7 9.5 M17 5 H18 C19.4 5 20.4 6 20.4 7.2 C20.4 8.5 19.2 9.5 17 9.5 M10.4 14.4 V15.6 C10.4 17 8 18 7.7 20.3 M13.6 14.4 V15.6 C13.6 17 16 18 16.3 20.3 M5.3 20.4 H18.7"
    )
    val Star = lineIcon(
        "Star",
        "M11.2 4.5 Q12 3 12.8 4.5 L14.6 8.2 Q14.9 8.9 15.7 9 L19.8 9.5 Q21.4 9.8 20.3 11 L17.2 13.8 Q16.6 14.3 16.8 15 L17.6 19 Q17.9 20.8 16.3 19.9 L12.8 17.8 Q12 17.4 11.2 17.8 L7.7 19.9 Q6.1 20.8 6.4 19 L7.2 15 Q7.4 14.3 6.8 13.8 L3.7 11 Q2.6 9.8 4.2 9.5 L8.3 9 Q9.1 8.9 9.4 8.2 Z"
    )
    val Book = lineIcon(
        "Book",
        "M12 7 C11.4 5.4 10 4.5 8.4 4.5 H4.8 Q3.6 4.5 3.6 5.7 V15.8 Q3.6 17 4.8 17 H8.6 C10.2 17 11.5 17.8 12 19.8 C12.5 17.8 13.8 17 15.4 17 H19.2 Q20.4 17 20.4 15.8 V14.7 M12 7 C12.6 5.4 14 4.5 15.6 4.5 H19.2 Q20.4 4.5 20.4 5.7 V7.2 M12 7 V19.8 M15.3 11.7 L17.2 13.6 L20.6 10.2"
    )
    val Drive = lineIcon(
        "Drive",
        "M3.7 12.3 L6.7 6.2 Q7.1 5.3 8.1 5.3 H15.9 Q16.9 5.3 17.3 6.2 L20.3 12.3 M3.7 12.3 H20.3 V17 Q20.3 18.7 18.6 18.7 H5.4 Q3.7 18.7 3.7 17 Z M7.2 15.4 h0.02 M10.5 15.4 h0.02"
    )
    val Trash = lineIcon(
        "Trash",
        "M4.7 7 H19.3 M8.7 7 V5.4 Q8.7 3.7 10.4 3.7 H13.6 Q15.3 3.7 15.3 5.4 V7 M6.2 7 V18.7 Q6.2 20.4 7.9 20.4 H16.1 Q17.8 20.4 17.8 18.7 V7 M10.3 12.7 V17.5 M13.7 12.7 V17.5"
    )
    val Gear = lineIcon(
        "Gear",
        "M12 3.6 C13.2 3.6 13.9 4.4 14.2 5.4 C14.5 6.5 15.3 7 16.4 6.7 C17.8 6.2 18.9 6.5 19.4 7.5 C20 8.5 19.7 9.4 18.9 10.1 C17.7 11.2 17.7 13 18.9 14.1 C19.7 14.8 20 15.7 19.4 16.7 C18.9 17.7 17.8 18 16.4 17.5 C15.3 17.2 14.5 17.7 14.2 18.8 C13.9 19.8 13.2 20.6 12 20.6 C10.8 20.6 10.1 19.8 9.8 18.8 C9.5 17.7 8.7 17.2 7.6 17.5 C6.2 18 5.1 17.7 4.6 16.7 C4 15.7 4.3 14.8 5.1 14.1 C6.3 13 6.3 11.2 5.1 10.1 C4.3 9.4 4 8.5 4.6 7.5 C5.1 6.5 6.2 6.2 7.6 6.7 C8.7 7 9.5 6.5 9.8 5.4 C10.1 4.4 10.8 3.6 12 3.6 Z M9.4 12.1 a2.6 2.6 0 1 0 5.2 0 a2.6 2.6 0 1 0 -5.2 0"
    )
    val Help = lineIcon(
        "Help",
        "M3.5 12 a8.5 8.5 0 1 0 17.0 0 a8.5 8.5 0 1 0 -17.0 0 M9.6 9.6 C9.8 8.5 10.8 7.8 12 7.8 C13.5 7.8 14.7 8.9 14.7 10.3 C14.7 11.8 13.2 12.1 11.9 13 M12 16.2 h0.02"
    )
    val Log = lineIcon(
        "Log",
        "M6.3 4.5 H18.1 Q19.9 4.5 19.9 6.3 V17.8 Q19.9 19.6 18.1 19.6 H6.3 Q4.5 19.6 4.5 17.8 V6.3 Q4.5 4.5 6.3 4.5 Z M8.1 8.7 H16.5 M8.1 12.1 H16.5 M8.1 15.4 H16.5"
    )
    val Bell = lineIcon(
        "Bell",
        "M12 1.7 C8.6 1.7 6.4 4.4 6.4 7.8 C6.4 12 5.2 13.6 3.4 15.4 C2.4 16.4 2.9 17.4 4.2 17.4 H19.8 C21.1 17.4 21.6 16.4 20.6 15.4 C18.8 13.6 17.6 12 17.6 7.8 C17.6 4.4 15.4 1.7 12 1.7 Z M10 21 C10.4 21.9 11.1 22.4 12 22.4 C12.9 22.4 13.6 21.9 14 21"
    )
    val Chevron = lineIcon(
        "Chevron",
        "M10 8.3 L14 12 L10 15.7"
    )
}

private fun statusEmoji(status: String): String = when (status) {
    "元气满满" -> "☀️"
    "灵感爆棚" -> "💡"
    "专注工作" -> "🎯"
    "疲惫" -> "🌧️"
    "摸鱼" -> "🐟"
    else -> "🌤️"
}

/** “我的”页统计快照：进程内缓存，只用来给 [rememberFlowState] 当初始值（避免先闪 0）。 */
private object MineCache {
    var docCount: Int? = null
    var totalWords: Int? = null
}

/** “我的”页：通知 / 头像昵称 ID / 统计 / 今日状态卡片 / 入口列表。 */
@Composable
internal fun MineTab(nav: NavActions, onOpenShortcuts: () -> Unit) {
    val colors = mineColors()
    val repo = App.repo
    val context = LocalContext.current
    // 统计数字：以前初始值是 0，数据库查询返回前先画一帧“0”再跳到真实数字。
    // 现在未读到时留空，读到过一次后缓存起来，下次进入“我的”页直接显示上次的数字。
    val docCountState by rememberFlowState(Unit, MineCache.docCount, remember { repo.docs.docCount() }) { MineCache.docCount = it }
    val totalWordsState by rememberFlowState(Unit, MineCache.totalWords, remember { repo.docs.totalWords() }) { MineCache.totalWords = it }
    val installDate by repo.prefs.installDate.collectAsState()
    // 安装日期没记录过时，用系统里的首次安装时间补上（否则 ID 为空、使用天数一直是 1）。
    LaunchedEffect(installDate) {
        if (installDate.isBlank()) {
            val first = context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
            repo.prefs.setInstallDate(
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(first))
            )
        }
    }
    val daysUsed = remember(installDate) { daysSinceInstall(installDate) }
    val docCountText = docCountState?.toString() ?: ""
    val wordsText = totalWordsState?.let { if (it >= 10000) "${it / 10000}w" else it.toString() } ?: ""
    // 本地 ID：由安装日期派生，8 位数字（不照搬官方账号 ID）
    val localId = remember(installDate) {
        if (installDate.isBlank()) "——"
        else kotlin.math.abs(installDate.hashCode()).toString().padStart(8, '0').take(8)
    }

    var todayStatus by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        todayStatus = repo.getTodayStatus()?.status?.takeIf { it.isNotEmpty() }
    }
    val s0 by remember { repo.statusesOfMonth(monthPrefix(0)) }.collectAsState(initial = emptyList())
    val s1 by remember { repo.statusesOfMonth(monthPrefix(-1)) }.collectAsState(initial = emptyList())
    val s2 by remember { repo.statusesOfMonth(monthPrefix(-2)) }.collectAsState(initial = emptyList())
    val s3 by remember { repo.statusesOfMonth(monthPrefix(-3)) }.collectAsState(initial = emptyList())
    val checkedDates = remember(s0, s1, s2, s3) { (s0 + s1 + s2 + s3).map { it.date }.toSet() }
    val columns = remember { heatmapColumns() }

    var showNotice by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var showChangelog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        // 头部：居中头像昵称，右上角铃铛
        Box(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 头像：灰色细圈 + 白圈 + 紫底“布”字（本地无账号头像）
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFC4C4C6))
                        .padding(1.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(1.dp)
                        .clip(CircleShape)
                        .background(XiaobuColors.Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "布", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.height(9.dp))
                Text(
                    text = "小布用户", fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = 0.sp,
                    fontWeight = FontWeight.Medium, color = colors.text
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "ID：$localId", fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp,
                    color = colors.faint
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 13.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { showNotice = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MineIcons.Bell,
                    contentDescription = "通知",
                    tint = colors.text,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(Modifier.height(15.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 31.dp)
                .height(42.dp)
        ) {
            StatItem(daysUsed.toString(), "使用天数", Modifier.weight(1f))
            Box(Modifier.width(0.67.dp).fillMaxHeight().background(colors.statLine))
            StatItem(docCountText, "文档篇数", Modifier.weight(1f))
            Box(Modifier.width(0.67.dp).fillMaxHeight().background(colors.statLine))
            StatItem(wordsText, "编辑字数", Modifier.weight(1f))
        }
        Spacer(Modifier.height(17.dp))
        // 今日状态卡片：左侧状态，右侧打卡圆点；点击去打卡
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
                .height(109.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.card)
                .clickable { nav.openDayStatus() }
        ) {
            val status = todayStatus ?: "蓄势待发"
            Column(Modifier.padding(start = 18.dp, top = 25.dp)) {
                Text(
                    text = "今日状态", fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp,
                    color = colors.gray
                )
                Spacer(Modifier.height(11.dp))
                Row(
                    modifier = Modifier.heightIn(min = 30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = statusEmoji(status), fontSize = 22.sp, lineHeight = 30.sp)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = status, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = 0.sp,
                        fontWeight = FontWeight.Medium, color = colors.text, maxLines = 1
                    )
                }
            }
            StatusHeatmap(
                columns = columns,
                checked = checkedDates,
                off = colors.dot,
                on = colors.dotOn,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 19.dp, end = 20.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        MineCard {
            MineRow(MineIcons.Trophy, "幕布精选", { nav.openTemplates() })
            MineRow(MineIcons.Star, "我的精选收藏", onOpenShortcuts)
            // 玩转幕布：打开内置的《小布使用指南》文档（可编辑的正式文档，不是只读弹窗）
            MineRow(MineIcons.Book, "玩转幕布", {
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                    val doc = com.xiaobu.app.ui.settings.getOrCreateTutorialDoc(App.repo)
                    nav.openEditor(doc.id)
                }
            }, divider = false)
        }
        Spacer(Modifier.height(10.dp))
        MineCard {
            MineRow(MineIcons.Drive, "云空间", { nav.openBackup() }, sub = "本地存储 · 仅本机")
            MineRow(MineIcons.Trash, "回收站", { nav.openTrash() }, divider = false)
        }
        Spacer(Modifier.height(10.dp))
        MineCard {
            MineRow(MineIcons.Gear, "通用设置", { nav.openSettings() })
            MineRow(MineIcons.Help, "帮助与反馈", { showFeedback = true })
            MineRow(MineIcons.Log, "更新日志", { showChangelog = true }, divider = false)
        }
    }

    if (showNotice) {
        ConfirmDialog(
            title = "通知",
            message = "欢迎使用小布本地版。\n\n暂无新通知。",
            confirmText = "知道了",
            onConfirm = { showNotice = false },
            onDismiss = { showNotice = false }
        )
    }
    if (showFeedback) {
        com.xiaobu.app.ui.settings.FeedbackDialog { showFeedback = false }
    }
    if (showHelp) {
        SettingsTextDialog(
            title = "玩转幕布",
            text = "小布使用指南\n\n" +
                "· 点 + 新建大纲笔记、思维导图或文件夹\n" +
                "· 大纲里回车新建节点，点小圆点折叠 / 展开\n" +
                "· 点右上角图标可以在大纲和思维导图之间切换\n" +
                "· 节点可以设待办、日期提醒、表格、挖空、标签、链接\n" +
                "· 文档菜单里可以重命名、移动、复制、加密、分享\n" +
                "· 模板中心有内置模板，一键生成文档\n" +
                "· 全部数据只保存在本机，可在备份与恢复里导出备份文件",
            onDismiss = { showHelp = false }
        )
    }
    if (showChangelog) {
        SettingsTextDialog(
            title = "更新日志",
            text = "版本 1.0.0\n\n" +
                "· 大纲编辑：无限层级、折叠、拖拽、待办\n" +
                "· 思维导图：大纲一键转导图、缩放、折叠\n" +
                "· 导出：Markdown / PDF / 长图 / 导图图片\n" +
                "· 模板中心、回收站、今日状态打卡\n" +
                "· 应用锁与文档加密、自定义工具栏\n" +
                "· 全部数据仅保存在本机",
            onDismiss = { showChangelog = false }
        )
    }
}

/** 月份前缀 "yyyy-MM"，offset 为相对本月的偏移（0=本月，-1=上月）。 */
private fun monthPrefix(offset: Int): String {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.add(Calendar.MONTH, offset)
    return SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.time)
}

/** 安装日期（yyyy-MM-dd）至今的天数，至少 1 天；解析失败时返回 1。 */
private fun daysSinceInstall(installDate: String): Long {
    if (installDate.isBlank()) return 1
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val start = fmt.parse(installDate)?.time ?: return 1
        val days = (System.currentTimeMillis() - start) / (24L * 60 * 60 * 1000) + 1
        if (days < 1) 1 else days
    } catch (e: Exception) {
        1
    }
}

/**
 * 打卡圆点的排法（照官方）：每个月另起一列，行是周一到周日，最后一列是本周，
 * 取最近 12 列。null 表示这一格不画。
 */
private fun heatmapColumns(count: Int = 12): List<List<String?>> {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    val columns = ArrayList<List<String?>>()
    var back = 0
    while (columns.size < count) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, -back)
        val lead = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // 周一 = 0
        val length = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        // 本月只画到本周的周日
        val last = if (back == 0) minOf(length, ((lead + today - 1) / 7 + 1) * 7 - lead) else length
        val cells = ArrayList<String?>()
        repeat(lead) { cells.add(null) }
        for (day in 1..last) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            cells.add(fmt.format(cal.time))
        }
        while (cells.size % 7 != 0) cells.add(null)
        columns.addAll(0, cells.chunked(7))
        back++
    }
    return columns.takeLast(count)
}

/** 8dp 圆点，列距 12dp、行距 10.55dp。 */
@Composable
private fun StatusHeatmap(
    columns: List<List<String?>>,
    checked: Set<String>,
    off: Color,
    on: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.size(140.dp, 71.3.dp)) {
        val r = 4.dp.toPx()
        columns.forEachIndexed { x, week ->
            week.forEachIndexed { y, date ->
                if (date != null) {
                    drawCircle(
                        color = if (date in checked) on else off,
                        radius = r,
                        center = Offset(r + x * 12.dp.toPx(), r + y * 10.55.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = mineColors()
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value, fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = 0.sp,
            fontWeight = FontWeight.Medium, color = colors.text
        )
        Text(text = label, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp, color = colors.faint)
    }
}

/** 入口白卡：左右 15dp，12dp 圆角。 */
@Composable
private fun MineCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(mineColors().card),
        content = content
    )
}

/** 入口行：48dp 高；图标距卡左 16dp，文字与分隔线从 50dp / 52dp 起。 */
@Composable
private fun MineRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    sub: String? = null,
    divider: Boolean = true
) {
    val colors = mineColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.33.dp)
            .clickable { onClick() }
            .drawBehind {
                if (divider) {
                    val s = 0.67.dp.toPx()
                    val y = size.height - s / 2
                    drawLine(colors.line, Offset(52.dp.toPx(), y), Offset(size.width, y), s)
                }
            }
            .padding(start = 16.dp, end = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.text, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = label, fontSize = 16.sp, letterSpacing = 0.sp, color = colors.text,
            modifier = Modifier.weight(1f)
        )
        if (sub != null) {
            Text(text = sub, fontSize = 12.sp, letterSpacing = 0.sp, color = colors.sub)
            Spacer(Modifier.width(2.dp))
        }
        Icon(
            imageVector = MineIcons.Chevron,
            contentDescription = null,
            tint = colors.chevron,
            modifier = Modifier.size(24.dp)
        )
    }
}
