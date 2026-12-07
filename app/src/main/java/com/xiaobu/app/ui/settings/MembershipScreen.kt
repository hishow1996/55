package com.xiaobu.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

// 会员页：完整复刻界面与权益展示，不接任何支付。
// 本地版：prefs.proUnlocked 恒为 true，全部权益本地已解锁；
// 点“立即开通”只切换为“已开通 · 本地解锁”状态，不产生任何扣费。
private data class Tier(val name: String, val price: String, val period: String)

private val Tiers = listOf(
    Tier("高级版", "¥15", "/月"),
    Tier("超级会员", "¥25", "/月"),
    Tier("终身会员", "¥298", "一次性")
)

private val Benefits = listOf(
    "无限文档" to true,
    "全文检索" to true,
    "高清原图" to true,
    "去水印" to true,
    "50G 云空间" to true,
    "全部导出格式" to true,
    "智能创建" to false // 本地版暂不支持
)

@Composable
fun MembershipScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val proUnlocked by App.repo.prefs.proUnlocked.collectAsState()
    var selected by remember { mutableStateOf(0) }
    var activated by remember { mutableStateOf(false) }
    val tier = Tiers[selected]
    // proUnlocked 恒为 true：本地版全部权益已解锁，默认即“已开通 · 本地解锁”。
    // 点按按钮后同样切换为已开通状态，不产生任何支付。
    val isUnlocked = proUnlocked || activated

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "开通会员", onBack = { nav.back() })
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // 金色会员头卡
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(XiaobuColors.GoldBg)
                    .border(1.dp, XiaobuColors.GoldBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = XiaobuColors.Gold,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "小布高级版",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = XiaobuColors.Gold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "全部权益本地已解锁，无需支付",
                    fontSize = 13.sp,
                    color = XiaobuColors.Gold
                )
            }
            // 三档切换
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.capsuleBg)
                    .padding(4.dp)
            ) {
                Tiers.forEachIndexed { index, item ->
                    val isSelected = index == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) XiaobuColors.Primary else Color.Transparent)
                            .clickable { selected = index }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.name,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else palette.text
                        )
                    }
                }
            }

            // 价格展示
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = tier.price,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = XiaobuColors.Primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = tier.period, fontSize = 15.sp, color = palette.hint)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = tier.name, fontSize = 15.sp, color = palette.text)
            }

            Spacer(modifier = Modifier.height(12.dp))
            SettingsSectionLabel("会员权益")
            Benefits.forEach { (name, available) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (available) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = XiaobuColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = palette.divider,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = name,
                        fontSize = 15.sp,
                        color = if (available) palette.text else palette.hint,
                        modifier = Modifier.weight(1f)
                    )
                    if (!available) {
                        Text(
                            text = "本地版暂不支持",
                            fontSize = 13.sp,
                            color = palette.hint,
                            modifier = Modifier
                                .border(1.dp, palette.divider, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .padding(start = 16.dp)
                        .background(palette.divider)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { activated = true },
                enabled = !isUnlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = XiaobuColors.Primary,
                    disabledContainerColor = XiaobuColors.Primary.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(44.dp)
            ) {
                Text(
                    text = if (isUnlocked) "已开通 · 本地解锁" else "立即开通",
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
            Text(
                text = "本地版已解锁全部会员权益，无需支付；价格仅作展示。" +
                    if (proUnlocked) "当前状态：本地已解锁。" else "",
                fontSize = 13.sp,
                color = palette.hint,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
