package com.xiaobu.app.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.R
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

// 关于页。
@Composable
fun AboutScreen(nav: NavActions) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "关于", onBack = { nav.back() })
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.mipmap.ic_launcher),
                contentDescription = "小布应用图标",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "小布", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.text)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "版本 1.0.0", fontSize = 14.sp, color = palette.hint)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "小布是一款本地大纲笔记与思维导图工具。\n\n" +
                    "用树形结构记录想法：大纲与思维导图一键切换，支持待办、提醒、表格、挖空、标签、链接、图片与历史版本。\n\n" +
                    "全部数据只保存在本机，不设账号、不联网、不上传，打开即用。",
                fontSize = 15.sp,
                color = palette.textSecond
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "本地版 · 数据仅存本机", fontSize = 13.sp, color = palette.hint)
        }
    }
}

// 服务条款全文：本地应用，数据仅存本机，无账号，无联网。
@Composable
fun TermsScreen(nav: NavActions) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "服务条款", onBack = { nav.back() })
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(text = "小布服务条款", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.text)
            Spacer(modifier = Modifier.height(12.dp))
            TermsBody(palette.textSecond)
        }
    }
}

@Composable
private fun TermsBody(color: androidx.compose.ui.graphics.Color) {
    val text = "一、服务说明\n" +
        "小布（以下简称“本应用”）是一款本地大纲笔记与思维导图工具，提供大纲编辑、思维导图、模板、备份与恢复、今日状态打卡等功能。本应用为本地应用，不设账号体系，无需注册登录即可使用全部本地功能。\n\n" +
        "二、数据存储\n" +
        "本应用产生的所有数据，包括文档、节点、图片、打卡记录与设置项，仅保存在您本机设备的存储空间中。本应用无联网功能，不会将任何数据上传到服务器，也不会与任何第三方共享数据。\n\n" +
        "三、会员与付费\n" +
        "本应用不设支付系统，不收取任何费用。应用内展示的会员档位与价格仅为界面复刻内容，全部会员权益在本地直接解锁，无需开通、无需付费。\n\n" +
        "四、用户责任\n" +
        "您应对自己在本应用中记录、导入与备份的内容负责，不得利用本应用记录、传播违反法律法规或侵犯他人合法权益的内容。因您自行删除、清除应用数据或卸载应用导致的数据丢失，由您自行承担。\n\n" +
        "五、备份与恢复\n" +
        "本应用提供本地备份功能：您可以把文档导出为备份文件自行保存，也可以从备份文件恢复数据。备份文件由您自行保管，本应用不保存、不托管任何备份文件。\n\n" +
        "六、条款变更\n" +
        "本条款可能随版本更新而调整，调整后的条款随新版本一并提供。继续使用本应用即表示您接受调整后的条款。\n\n" +
        "七、联系方式\n" +
        "本应用为本地工具，不提供在线客服；如有问题，请通过应用商店的反馈渠道联系我们。"
    Text(text = text, fontSize = 15.sp, color = color)
}

// 隐私政策全文：不收集个人信息，不上传数据，权限仅用于本地功能。
@Composable
fun PrivacyScreen(nav: NavActions) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "隐私政策", onBack = { nav.back() })
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(text = "小布隐私政策", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.text)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "一、我们收集的信息\n" +
                    "不收集个人信息。本应用不设账号，不要求提供手机号、邮箱、姓名等任何个人信息，不收集设备标识、位置信息与通讯录。\n\n" +
                    "二、数据存储与传输\n" +
                    "不上传数据。本应用无联网功能，您记录的文档、图片、打卡与设置仅保存在本机，不会上传到任何服务器，也不会与任何第三方共享。\n\n" +
                    "三、第三方 SDK\n" +
                    "本应用无第三方 SDK，不接入任何第三方软件开发工具包，不存在通过第三方 SDK 收集或共享信息的行为。\n\n" +
                    "四、权限使用\n" +
                    "本应用申请的权限仅用于本地功能：\n" +
                    "· 存储 / 文件访问：仅用于读取您选择的图片、导入与导出备份文件；\n" +
                    "· 通知：仅用于您设置的待办提醒；\n" +
                    "· 震动：仅用于您开启的点击震动；\n" +
                    "· 生物识别：仅在您开启指纹解锁后，用于本地验证指纹，指纹信息由系统保管，本应用不读取、不保存指纹数据；\n" +
                    "· 精确闹钟：仅用于您设置的待办提醒。\n" +
                    "拒绝任一权限只会影响对应本地功能，不影响其他功能使用。\n\n" +
                    "五、儿童隐私\n" +
                    "本应用不面向儿童收集信息，也不收集任何用户的信息。\n\n" +
                    "六、数据删除\n" +
                    "您的数据全部在您本机。删除文档、清除应用数据或卸载应用，即可删除对应的本地数据。\n\n" +
                    "七、政策更新\n" +
                    "本政策可能随版本更新而调整，调整后的政策随新版本一并提供。",
                fontSize = 15.sp,
                color = palette.textSecond
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "小布 · 本地应用",
                fontSize = 13.sp,
                color = XiaobuColors.Primary
            )
        }
    }
}
