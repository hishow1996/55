package com.xiaobu.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.DayStatus
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

// 今日状态打卡页：今日状态选择 + 备注 + 热力图（近 4 个月，按周排列）。
private val StatusPresets = listOf(
    "蓄势待发", "元气满满", "灵感爆棚", "专注工作", "疲惫", "摸鱼"
)

@Composable
fun DayStatusScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val repo = App.repo
    val scope = rememberCoroutineScope()
    var today by remember { mutableStateOf<DayStatus?>(null) }
    var selected by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }
    var savedMsg by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val t = repo.getTodayStatus()
        today = t
        selected = t?.status?.takeIf { it.isNotEmpty() }
        note = t?.note ?: ""
    }

    // 近 4 个月（含本月）的打卡记录，按月查后合并
    val month0 = monthPrefix(0)
    val month1 = monthPrefix(-1)
    val month2 = monthPrefix(-2)
    val month3 = monthPrefix(-3)
    val s0 by repo.statusesOfMonth(month0).collectAsState(initial = emptyList())
    val s1 by repo.statusesOfMonth(month1).collectAsState(initial = emptyList())
    val s2 by repo.statusesOfMonth(month2).collectAsState(initial = emptyList())
    val s3 by repo.statusesOfMonth(month3).collectAsState(initial = emptyList())
    val statusMap = remember(s0, s1, s2, s3) {
        (s0 + s1 + s2 + s3).associate { it.date to it.status }
    }
    val todayKey = remember { repo.todayKey() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "今日状态", onBack = { nav.back() })
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "今天感觉怎么样？",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()).format(Date()),
                fontSize = 13.sp,
                color = palette.hint
            )
            Spacer(modifier = Modifier.height(16.dp))
            StatusPresets.chunked(2).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { preset ->
                        val isSelected = selected == preset
                        OutlinedButton(
                            onClick = { selected = preset },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) XiaobuColors.Primary else Color.Transparent,
                                contentColor = if (isSelected) Color.White else palette.text
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp, bottom = 8.dp)
                                .height(44.dp)
                        ) {
                            Text(
                                text = preset,
                                fontSize = 14.sp,
                                color = if (isSelected) Color.White else palette.text
                            )
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("备注（可选）") },
                placeholder = { Text("写下今天的状态…") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val status = selected
                    if (status.isNullOrEmpty()) {
                        savedMsg = "请先选择一个今日状态"
                        return@Button
                    }
                    scope.launch {
                        repo.setTodayStatus(status, note)
                        today = DayStatus(repo.todayKey(), status, note)
                        savedMsg = "已保存今日状态：$status"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text("保存", fontSize = 15.sp, color = Color.White)
            }
            if (savedMsg.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = savedMsg, fontSize = 13.sp, color = palette.hint)
            }
            if (today != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "今日已打卡：${today?.status}" +
                        (today?.note?.takeIf { it.isNotEmpty() }?.let { " · $it" } ?: ""),
                    fontSize = 13.sp,
                    color = palette.textSecond
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "打卡热力图",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = month3 + " ~ " + month0,
                fontSize = 13.sp,
                color = palette.hint
            )
            Spacer(modifier = Modifier.height(12.dp))
            HeatmapGrid(statusMap = statusMap, todayKey = todayKey)
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(XiaobuColors.Primary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "已打卡", fontSize = 13.sp, color = palette.hint)
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(palette.capsuleBg)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "未打卡", fontSize = 13.sp, color = palette.hint)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/** 月份前缀 "yyyy-MM"，offset 为相对本月的偏移（0=本月，-1=上月）。 */
private fun monthPrefix(offset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, offset)
    return SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.time)
}

/** 近 4 个月按周排列的日历格子：每列是一周（周日到周六），有打卡的日期按主紫着色。 */
@Composable
private fun HeatmapGrid(statusMap: Map<String, String>, todayKey: String) {
    val palette = LocalPalette.current
    val weeks = remember(statusMap) { buildWeeks() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        weeks.forEach { week ->
            Column(modifier = Modifier.padding(end = 3.dp)) {
                week.forEach { dateKey ->
                    val hasStatus = dateKey != null && statusMap.containsKey(dateKey)
                    val isToday = dateKey == todayKey
                    Box(
                        modifier = Modifier
                            .padding(bottom = 3.dp)
                            .size(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    hasStatus -> XiaobuColors.Primary
                                    dateKey == null -> Color.Transparent
                                    else -> palette.capsuleBg
                                }
                            )
                            .then(
                                if (isToday) Modifier.border(
                                    1.dp,
                                    XiaobuColors.Primary,
                                    RoundedCornerShape(4.dp)
                                ) else Modifier
                            )
                    )
                }
            }
        }
    }
}

/** 生成近 4 个月的周列表：从 3 个月前那月 1 日所在的周日开始，到今天结束。 */
private fun buildWeeks(): List<List<String?>> {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val start = Calendar.getInstance()
    start.add(Calendar.MONTH, -3)
    start.set(Calendar.DAY_OF_MONTH, 1)
    // 回退到本周日
    while (start.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
        start.add(Calendar.DAY_OF_MONTH, -1)
    }
    val end = Calendar.getInstance()
    val firstOfRange = Calendar.getInstance()
    firstOfRange.add(Calendar.MONTH, -3)
    firstOfRange.set(Calendar.DAY_OF_MONTH, 1)
    val weeks = mutableListOf<List<String?>>()
    var week = mutableListOf<String?>()
    val cursor = start.clone() as Calendar
    while (!cursor.after(end)) {
        val key = fmt.format(cursor.time)
        // 3 个月前那月 1 日之前的格子留空
        week.add(if (cursor.before(firstOfRange)) null else key)
        if (week.size == 7) {
            weeks.add(week)
            week = mutableListOf()
        }
        cursor.add(Calendar.DAY_OF_MONTH, 1)
    }
    if (week.isNotEmpty()) {
        while (week.size < 7) week.add(null)
        weeks.add(week)
    }
    return weeks
}
