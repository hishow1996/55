package com.xiaobu.app.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.sha256

// 通用设置页（对照官方截图 G26）：分组列表 + 开关 + 选择弹窗 + 子页面。
// 子页面说明：自定义编辑工具栏没有独立路由，在本页用状态切换子屏；
// 应用锁设置是本页内的子屏；备份/条款/隐私/关于走 Nav 路由。
@Composable
fun SettingsScreen(nav: NavActions) {
    var page by remember { mutableStateOf(0) } // 0=列表 1=自定义工具栏 2=应用锁 3=文档密码 4=消息通知 5=外观 6=实验室 7=帮助中心 8=导入 10=今日速记模板
    when (page) {
        1 -> ToolbarCustomizeScreen(nav = nav, onBack = { page = 0 })
        2 -> LockSettingsContent(onBack = { page = 0 })
        3 -> DocPasswordScreen(onBack = { page = 0 })
        4 -> NotificationsScreen(onBack = { page = 0 })
        5 -> AppearanceScreen(onBack = { page = 0 })
        6 -> LabScreen(onBack = { page = 0 })
        7 -> HelpCenterScreen(nav = nav, onBack = { page = 0 })
        8 -> ImportScreen(nav = nav, onBack = { page = 0 })
        10 -> DailyNoteSettingScreen(nav = nav, onBack = { page = 0 })
        else -> SettingsListContent(
            nav = nav,
            onOpenToolbar = { page = 1 },
            onOpenLock = { page = 2 },
            onOpen = { page = it }
        )
    }
}

@Composable
private fun SettingsListContent(
    nav: NavActions,
    onOpenToolbar: () -> Unit,
    onOpenLock: () -> Unit,
    onOpen: (Int) -> Unit = {}
) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val prefs = App.repo.prefs
    val todayStatus by prefs.todayStatus.collectAsState()
    val vibrate by prefs.vibrate.collectAsState()
    val todoSound by prefs.todoSound.collectAsState()
    val pushEnabled by prefs.pushEnabled.collectAsState()
    val rememberPosition by prefs.rememberPosition.collectAsState()
    val appearance by prefs.appearance.collectAsState()
    val enterTopic by prefs.enterTopicMode.collectAsState()
    val imageSize by prefs.imageSize.collectAsState()
    val installDate by prefs.installDate.collectAsState()
    // 本地 ID：由安装日期派生（与“我的”页一致，不照搬官方账号 ID）
    val localId = remember(installDate) {
        if (installDate.isBlank()) "——"
        else kotlin.math.abs(installDate.hashCode()).toString().padStart(8, '0').take(8)
    }
    var appearanceDialog by remember { mutableStateOf(false) }
    var enterTopicDialog by remember { mutableStateOf(false) }
    var personalInfoDialog by remember { mutableStateOf(false) }
    var sdkDialog by remember { mutableStateOf(false) }
    var deleteAccountDialog by remember { mutableStateOf(false) }
    var exitDialog by remember { mutableStateOf(false) }
    var versionTaps by remember { mutableStateOf(0) }
    var lastVersionTap by remember { mutableStateOf(0L) }
    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "通用设置", onBack = { nav.back() })
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Spacer(modifier = Modifier.height(12.dp))
            // 个人信息卡（对照 G26/114112：头像昵称 ID + 手机号/微信）
            SettingsSectionLabel("个人信息")
            SettingsCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(XiaobuColors.Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "布", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "小布用户", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "ID: $localId", fontSize = 13.sp, color = palette.hint)
                    }
                }
                SettingsCardDivider()
                SettingsNavRow(
                    title = "手机号", value = "未设置",
                    onClick = { toast("本地版无需绑定手机号") }
                )
                SettingsNavRow(
                    title = "微信", value = "未设置", divider = false,
                    onClick = { toast("本地版无需绑定微信") }
                )
            }
            // 账号安全卡（对照 G26）
            SettingsSectionLabel("账号安全")
            SettingsCard {
                SettingsNavRow(title = "应用锁", onClick = onOpenLock)
                SettingsNavRow(
                    title = "修改登录密码",
                    onClick = { toast("本地版无需登录账号") }
                )
                SettingsNavRow(
                    title = "修改文档密码",
                    onClick = { onOpen(3) }
                )
                SettingsNavRow(
                    title = "登录设备管理", divider = false,
                    onClick = { toast("本地版仅本机使用") }
                )
            }
            // 功能设置卡（对照 G26：高清原图 / 今日速记 / 自定义编辑工具栏）
            SettingsSectionLabel("功能设置")
            SettingsCard {
                // 高清原图：本地映射为图片显示 大图/小图（与编辑器显示设置共用 imageSize 偏好）
                SettingsSwitchRow("高清原图", imageSize == 1) { prefs.setImageSize(if (it) 1 else 0) }
                // 今日速记：可选默认模板（官方 editor_dialog_daily_note_template），新建当天的速记时自动套用。
                SettingsNavRow(
                    title = "今日速记",
                    value = dailyNoteTemplateName().ifBlank { "未设置模板" },
                    onClick = { onOpen(10) }
                )
                SettingsNavRow(title = "自定义编辑工具栏", onClick = onOpenToolbar)
                SettingsNavRow(title = "帮助中心", divider = false, onClick = { onOpen(7) })
            }
            // 通用设置卡
            SettingsSectionLabel("通用设置")
            SettingsCard {
                SettingsSwitchRow("今日状态", todayStatus) { prefs.setTodayStatus(it) }
                SettingsSwitchRow("点击震动", vibrate) { prefs.setVibrate(it) }
                SettingsSwitchRow("待办提醒音效和动画", todoSound) { prefs.setTodoSound(it) }
                SettingsSwitchRow("消息推送", pushEnabled) { prefs.setPush(it) }
                SettingsNavRow(title = "消息通知", value = "待办提醒", onClick = { onOpen(4) })
                SettingsSwitchRow("记住上次浏览位置", rememberPosition) { prefs.setRememberPosition(it) }
                SettingsNavRow(
                    title = "外观选择",
                    value = when (appearance) {
                        1 -> "浅色模式"
                        2 -> "深色模式"
                        else -> "跟随系统"
                    },
                    onClick = { appearanceDialog = true }
                )
                SettingsNavRow(
                    title = "进入主题方式",
                    value = if (enterTopic == 1) "点击文字进入主题" else "点击小圆点进入主题",
                    divider = false,
                    onClick = { enterTopicDialog = true }
                )
            }
            SettingsSectionLabel("权限设置")
            SettingsCard {
                SettingsNavRow(title = "服务条款", onClick = { nav.openTerms() })
                SettingsNavRow(title = "隐私政策", onClick = { nav.openPrivacy() })
                SettingsNavRow(title = "个人信息收集清单", onClick = { personalInfoDialog = true })
                SettingsNavRow(title = "第三方 SDK 信息共享清单", onClick = { sdkDialog = true })
                SettingsNavRow(
                    title = "申请使用权限",
                    onClick = { toast("本地版仅需存储权限，无需额外申请") }
                )
                SettingsNavRow(
                    title = "系统权限管理", divider = false,
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                )
            }
            // 其它卡（对照 G26）
            SettingsSectionLabel("其它")
            SettingsCard {
                SettingsNavRow(title = "备份与恢复", onClick = { nav.openBackup() })
                SettingsNavRow(title = "永久删除账号", onClick = { deleteAccountDialog = true })
                SettingsNavRow(
                    title = "检查版本", value = "1.0.0", divider = false,
                    onClick = {
                        // 官方的“实验室”是开发用入口，不放在列表里：连点 5 次版本行进入。
                        val now = System.currentTimeMillis()
                        versionTaps = if (now - lastVersionTap < 1500) versionTaps + 1 else 1
                        lastVersionTap = now
                        if (versionTaps >= 5) {
                            versionTaps = 0
                            onOpen(6)
                        } else {
                            toast("已是最新版本")
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            // 退出登录（对照 G26：红字居中白卡）
            SettingsCard {
                Text(
                    text = "退出登录",
                    fontSize = 15.sp,
                    color = XiaobuColors.Danger,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { exitDialog = true }
                        .padding(vertical = 12.dp)
                )
            }
            Text(
                text = "小布 1.0.0",
                fontSize = 13.sp,
                color = palette.hint,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (deleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { deleteAccountDialog = false },
            title = { Text("永久删除账号", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
            text = {
                Text(
                    text = "小布是本地应用，没有云端账号。\n\n如需清除本机全部文档与设置，请在手机系统设置 → 应用管理 → 小布 → 存储中清除应用数据，此操作不可恢复。",
                    fontSize = 15.sp, color = palette.textSecond
                )
            },
            confirmButton = {
                TextButton(onClick = { deleteAccountDialog = false }) { Text("知道了", color = XiaobuColors.Primary, fontSize = 15.sp) }
            }
        )
    }
    if (exitDialog) {
        AlertDialog(
            onDismissRequest = { exitDialog = false },
            title = { Text("退出登录", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
            text = {
                Text(
                    text = "小布是本地应用，无需登录账号，当前没有可退出的登录状态。",
                    fontSize = 15.sp, color = palette.textSecond
                )
            },
            confirmButton = {
                TextButton(onClick = { exitDialog = false }) { Text("知道了", color = XiaobuColors.Primary, fontSize = 15.sp) }
            }
        )
    }

    if (appearanceDialog) {
        SettingsChoiceDialog(
            title = "外观选择",
            options = listOf("跟随系统", "浅色模式", "深色模式"),
            selected = appearance,
            onDismiss = { appearanceDialog = false },
            onSelect = { prefs.setAppearance(it); appearanceDialog = false }
        )
    }
    if (enterTopicDialog) {
        SettingsChoiceDialog(
            title = "进入主题方式",
            options = listOf("点击小圆点进入主题", "点击文字进入主题"),
            selected = enterTopic,
            onDismiss = { enterTopicDialog = false },
            onSelect = { prefs.setEnterTopic(it); enterTopicDialog = false }
        )
    }
    if (personalInfoDialog) {
        SettingsTextDialog(
            title = "个人信息收集清单",
            text = "小布是一款本地大纲笔记应用，不设账号、不联网、不收集个人信息。\n\n" +
                "本应用收集的个人信息：无。\n\n" +
                "应用内数据（文档、节点、打卡记录、设置项）仅保存在本机存储中，不会上传到任何服务器，也不会与任何第三方共享。\n\n" +
                "如需删除全部本地数据，可在手机系统设置中清除小布的应用数据，或在小布内删除相应文档。",
            onDismiss = { personalInfoDialog = false }
        )
    }
    if (sdkDialog) {
        SettingsTextDialog(
            title = "第三方 SDK 信息共享清单",
            text = "本应用无第三方 SDK、无联网。\n\n" +
                "小布不接入任何第三方软件开发工具包（SDK），不与任何第三方共享信息，不进行网络数据传输，不上传、不收集、不共享任何个人信息与文档内容。\n\n" +
                "应用内全部功能均在本地运行，数据仅保存在本机。",
            onDismiss = { sdkDialog = false }
        )
    }
}

// ---------- 应用锁设置子屏：设密码 / 改密码 / 指纹开关 ----------
@Composable
private fun LockSettingsContent(onBack: () -> Unit) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val prefs = App.repo.prefs
    val lockEnabled by prefs.appLockEnabled.collectAsState()
    val lockHash by prefs.appLockPasswordHash.collectAsState()
    val fingerprintAvailable = remember { isBiometricAvailable(context) }
    var fingerprintOn by remember {
        mutableStateOf(
            context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
                .getBoolean("app_lock_fingerprint", false)
        )
    }
    var pwdDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "应用锁", onBack = onBack)
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            SettingsSwitchRow("应用锁", lockEnabled) { prefs.setAppLock(it) }
            if (lockEnabled) {
                SettingsNavRow(
                    title = if (lockHash.isEmpty()) "设置密码" else "修改密码",
                    value = if (lockHash.isEmpty()) "未设置" else "已设置",
                    onClick = { pwdDialog = true }
                )
                SettingsSwitchRow(
                    title = "指纹解锁",
                    checked = fingerprintOn && fingerprintAvailable,
                    onCheckedChange = {
                        if (!fingerprintAvailable) return@SettingsSwitchRow
                        fingerprintOn = it
                        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
                            .edit().putBoolean("app_lock_fingerprint", it).apply()
                    }
                )
                Text(
                    text = if (fingerprintAvailable) "开启后，启动应用时可使用指纹解锁；指纹验证失败时仍可用密码解锁。"
                    else "当前设备不支持指纹解锁，或未录入指纹，只能使用密码解锁。",
                    fontSize = 13.sp,
                    color = palette.hint,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Text(
                    text = "启用应用锁后，每次启动小布都需要验证密码或指纹。忘记密码只能清除应用数据，请妥善保管。",
                    fontSize = 13.sp,
                    color = palette.hint,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            } else {
                Text(
                    text = "开启应用锁后，每次启动小布都需要验证密码或指纹，保护你的本地笔记。",
                    fontSize = 13.sp,
                    color = palette.hint,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (pwdDialog) {
        AppLockPasswordDialog(
            isChange = lockHash.isNotEmpty(),
            onDismiss = { pwdDialog = false },
            onSaved = { pwdDialog = false }
        )
    }
}

@Composable
private fun AppLockPasswordDialog(isChange: Boolean, onDismiss: () -> Unit, onSaved: () -> Unit) {
    val palette = LocalPalette.current
    val prefs = App.repo.prefs
    var pwd by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isChange) "修改密码" else "设置密码", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            Column {
                OutlinedTextField(
                    value = pwd,
                    onValueChange = { pwd = it },
                    label = { Text("新密码（至少 4 位）") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("再次输入新密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = error, color = XiaobuColors.Danger, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    pwd.length < 4 -> error = "密码至少 4 位"
                    pwd != confirm -> error = "两次输入的密码不一致"
                    else -> {
                        prefs.setAppLockPwd(sha256(pwd))
                        onSaved()
                    }
                }
            }) { Text("保存", color = XiaobuColors.Primary, fontSize = 15.sp) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = palette.hint, fontSize = 15.sp) }
        }
    )
}

// ---------- 设置页共用的小组件（同包其他设置页复用） ----------

// 设置页共用顶栏（对照 G26/G27：← + 居中标题）。
@Composable
fun SettingsTopBar(title: String, onBack: () -> Unit) {
    val palette = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surface)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = palette.text
        )
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            ArrowBackGlyph(tint = palette.icon, glyphSize = 20.dp)
        }
    }
}

/** 白色圆角卡容器（对照 G26：各分组包进白卡，行间细分隔线）。 */
@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface),
        content = content
    )
}

/** 卡内行间分隔线（左起 16dp，与行文字对齐）。 */
@Composable
fun SettingsCardDivider() {
    val palette = LocalPalette.current
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(start = 16.dp)
            .background(palette.divider)
    )
}

@Composable
fun SettingsSectionLabel(text: String) {
    val palette = LocalPalette.current
    Text(
        text = text,
        fontSize = 13.sp,
        color = palette.hint,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.bg)
            .padding(start = 16.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
fun SettingsNavRow(title: String, value: String? = null, divider: Boolean = true, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 15.sp, color = palette.text, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(text = value, fontSize = 13.sp, color = palette.hint)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = palette.hint)
    }
    if (divider) SettingsCardDivider()
}

@Composable
fun SettingsSwitchRow(title: String, checked: Boolean, divider: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 15.sp, color = palette.text, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = XiaobuColors.Primary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFE5E5E5)
            )
        )
    }
    if (divider) SettingsCardDivider()
}

@Composable
fun SettingsInfoRow(title: String, value: String, divider: Boolean = true) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 15.sp, color = palette.text, modifier = Modifier.weight(1f))
        Text(text = value, fontSize = 13.sp, color = palette.hint)
    }
    if (divider) SettingsCardDivider()
}

@Composable
fun SettingsChoiceDialog(
    title: String,
    options: List<String>,
    selected: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    val palette = LocalPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            Column {
                options.forEachIndexed { index, option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(index) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = index == selected, onClick = { onSelect(index) })
                        Text(text = option, fontSize = 15.sp, color = palette.text)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = palette.hint, fontSize = 15.sp) }
        }
    )
}

@Composable
fun SettingsTextDialog(title: String, text: String, onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            Text(
                text = text,
                fontSize = 15.sp,
                color = palette.textSecond,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("知道了", color = XiaobuColors.Primary, fontSize = 15.sp) }
        }
    )
}
