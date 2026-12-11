package com.xiaobu.app.ui.editor

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.xiaobu.app.R
import org.json.JSONArray
import org.json.JSONObject

/**
 * 思维导图样式数据（复刻官方幕布 4.3.3 导图「结构 / 配色」面板）。
 * 结构表、配色表来自官方 smali（MindStructItem / MindColorScheme）与编辑器 JS 的主题 JSON。
 */

/** 九种结构：官方 group 名 tidyMap / tidyRight / tidyLeft / orgDown / tidyUp / 时间轴两种 / treeRight / treeLeft。 */
enum class MStruct { TIDY_MAP, TIDY_RIGHT, TIDY_LEFT, ORG_DOWN, TIDY_UP, TIMELINE_H, TIMELINE_V, TREE_RIGHT, TREE_LEFT }

/** 面板里的一个结构格：rect=矩形/胶囊，line=连线样式（1 折线 2 圆角折线 3 曲线）。vip=右上角紫色锁。 */
class MindStructItem(
    val struct: MStruct,
    val rect: Boolean,
    val line: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val iconActive: Int,
    val vip: Boolean
)

class MindStructSection(val title: String, val items: List<MindStructItem>)

/** 一套配色：card* 是配色卡本身的样子，其余是导图上的颜色。 */
data class MScheme(
    val name: String,
    val label: String,
    val group: String,
    val vip: Boolean,
    val cardText: Color,
    val cardBg: Color,
    val canvasBg: Color,
    val rootBg: Color,
    val rootFg: Color,
    val rootPh: Color,
    val rootBorderW: Int,
    val rootBorder: Color,
    val mainBg: Color,
    val mainFg: Color,
    val mainBorderW: Int,
    val mainBorder: Color,
    val subBg: Color,
    val subFg: Color,
    val line: Color,
    val rootSel: Color,
    val mainSel: Color,
    val collapseBg: Color,
    val collapseStroke: Color
)

val MindStructSections: List<MindStructSection> = listOf(
    MindStructSection("思维导图", listOf(
        MindStructItem(MStruct.TIDY_MAP, true, 1, R.drawable.mm_mindmap_rectangle_1, R.drawable.mm_mindmap_rectangle_1_active, false),
        MindStructItem(MStruct.TIDY_MAP, true, 2, R.drawable.mm_mindmap_rectangle_2, R.drawable.mm_mindmap_rectangle_2_active, true),
        MindStructItem(MStruct.TIDY_MAP, true, 3, R.drawable.mm_mindmap_rectangle_3, R.drawable.mm_mindmap_rectangle_3_active, true),
        MindStructItem(MStruct.TIDY_MAP, false, 1, R.drawable.mm_mindmap_capsule_1, R.drawable.mm_mindmap_capsule_1_active, false),
        MindStructItem(MStruct.TIDY_MAP, false, 2, R.drawable.mm_mindmap_capsule_2, R.drawable.mm_mindmap_capsule_2_active, true),
        MindStructItem(MStruct.TIDY_MAP, false, 3, R.drawable.mm_mindmap_capsule_3, R.drawable.mm_mindmap_capsule_3_active, true),
    )),
    MindStructSection("逻辑图", listOf(
        MindStructItem(MStruct.TIDY_RIGHT, true, 1, R.drawable.mm_logic_rectangle_1, R.drawable.mm_logic_rectangle_1_active, false),
        MindStructItem(MStruct.TIDY_RIGHT, true, 2, R.drawable.mm_logic_rectangle_2, R.drawable.mm_logic_rectangle_2_active, true),
        MindStructItem(MStruct.TIDY_RIGHT, true, 3, R.drawable.mm_logic_rectangle_3, R.drawable.mm_logic_rectangle_3_active, true),
        MindStructItem(MStruct.TIDY_RIGHT, false, 1, R.drawable.mm_logic_capsule_1, R.drawable.mm_logic_capsule_1_active, false),
        MindStructItem(MStruct.TIDY_RIGHT, false, 2, R.drawable.mm_logic_capsule_2, R.drawable.mm_logic_capsule_2_active, true),
        MindStructItem(MStruct.TIDY_RIGHT, false, 3, R.drawable.mm_logic_capsule_3, R.drawable.mm_logic_capsule_3_active, true),
        MindStructItem(MStruct.TIDY_LEFT, true, 1, R.drawable.mm_logic_rectangle_1_mirror, R.drawable.mm_logic_rectangle_1_mirror_active, false),
        MindStructItem(MStruct.TIDY_LEFT, true, 2, R.drawable.mm_logic_rectangle_2_mirror, R.drawable.mm_logic_rectangle_2_mirror_active, true),
        MindStructItem(MStruct.TIDY_LEFT, true, 3, R.drawable.mm_logic_rectangle_3_mirror, R.drawable.mm_logic_rectangle_3_mirror_active, true),
        MindStructItem(MStruct.TIDY_LEFT, false, 1, R.drawable.mm_logic_capsule_1_mirror, R.drawable.mm_logic_capsule_1_mirror_active, false),
        MindStructItem(MStruct.TIDY_LEFT, false, 2, R.drawable.mm_logic_capsule_2_mirror, R.drawable.mm_logic_capsule_2_mirror_active, true),
        MindStructItem(MStruct.TIDY_LEFT, false, 3, R.drawable.mm_logic_capsule_3_mirror, R.drawable.mm_logic_capsule_3_mirror_active, true),
    )),
    MindStructSection("组织结构图", listOf(
        MindStructItem(MStruct.ORG_DOWN, true, 1, R.drawable.mm_organization_rectangle_1, R.drawable.mm_organization_rectangle_1_active, false),
        MindStructItem(MStruct.ORG_DOWN, true, 2, R.drawable.mm_organization_rectangle_2, R.drawable.mm_organization_rectangle_2_active, true),
        MindStructItem(MStruct.ORG_DOWN, true, 3, R.drawable.mm_organization_rectangle_3, R.drawable.mm_organization_rectangle_3_active, true),
        MindStructItem(MStruct.ORG_DOWN, false, 1, R.drawable.mm_organization_capsule_1, R.drawable.mm_organization_capsule_1_active, false),
        MindStructItem(MStruct.ORG_DOWN, false, 2, R.drawable.mm_organization_capsule_2, R.drawable.mm_organization_capsule_2_active, true),
        MindStructItem(MStruct.ORG_DOWN, false, 3, R.drawable.mm_organization_capsule_3, R.drawable.mm_organization_capsule_3_active, true),
        MindStructItem(MStruct.TIDY_UP, true, 1, R.drawable.mm_organization_rectangle_1_mirror, R.drawable.mm_organization_rectangle_1_mirror_active, false),
        MindStructItem(MStruct.TIDY_UP, true, 2, R.drawable.mm_organization_rectangle_2_mirror, R.drawable.mm_organization_rectangle_2_mirror_active, true),
        MindStructItem(MStruct.TIDY_UP, true, 3, R.drawable.mm_organization_rectangle_3_mirror, R.drawable.mm_organization_rectangle_3_mirror_active, true),
        MindStructItem(MStruct.TIDY_UP, false, 1, R.drawable.mm_organization_capsule_1_mirror, R.drawable.mm_organization_capsule_1_mirror_active, false),
        MindStructItem(MStruct.TIDY_UP, false, 2, R.drawable.mm_organization_capsule_2_mirror, R.drawable.mm_organization_capsule_2_mirror_active, true),
        MindStructItem(MStruct.TIDY_UP, false, 3, R.drawable.mm_organization_capsule_3_mirror, R.drawable.mm_organization_capsule_3_mirror_active, true),
    )),
    MindStructSection("时间轴", listOf(
        MindStructItem(MStruct.TIMELINE_H, true, 1, R.drawable.mm_timeline_rectangle_1, R.drawable.mm_timeline_rectangle_1_active, false),
        MindStructItem(MStruct.TIMELINE_H, true, 2, R.drawable.mm_timeline_rectangle_2, R.drawable.mm_timeline_rectangle_2_active, true),
        MindStructItem(MStruct.TIMELINE_H, true, 3, R.drawable.mm_timeline_rectangle_3, R.drawable.mm_timeline_rectangle_3_active, true),
        MindStructItem(MStruct.TIMELINE_H, false, 1, R.drawable.mm_timeline_capsule_1, R.drawable.mm_timeline_capsule_1_active, false),
        MindStructItem(MStruct.TIMELINE_H, false, 2, R.drawable.mm_timeline_capsule_2, R.drawable.mm_timeline_capsule_2_active, true),
        MindStructItem(MStruct.TIMELINE_H, false, 3, R.drawable.mm_timeline_capsule_3, R.drawable.mm_timeline_capsule_3_active, true),
        MindStructItem(MStruct.TIMELINE_V, true, 1, R.drawable.mm_timeline_vertical_rectangle_1, R.drawable.mm_timeline_vertical_rectangle_1_active, false),
        MindStructItem(MStruct.TIMELINE_V, true, 2, R.drawable.mm_timeline_vertical_rectangle_2, R.drawable.mm_timeline_vertical_rectangle_2_active, true),
        MindStructItem(MStruct.TIMELINE_V, true, 3, R.drawable.mm_timeline_vertical_rectangle_3, R.drawable.mm_timeline_vertical_rectangle_3_active, true),
        MindStructItem(MStruct.TIMELINE_V, false, 1, R.drawable.mm_timeline_vertical_capsule_1, R.drawable.mm_timeline_vertical_capsule_1_active, false),
        MindStructItem(MStruct.TIMELINE_V, false, 2, R.drawable.mm_timeline_vertical_capsule_2, R.drawable.mm_timeline_vertical_capsule_2_active, true),
        MindStructItem(MStruct.TIMELINE_V, false, 3, R.drawable.mm_timeline_vertical_capsule_3, R.drawable.mm_timeline_vertical_capsule_3_active, true),
    )),
    MindStructSection("树形图", listOf(
        MindStructItem(MStruct.TREE_RIGHT, true, 1, R.drawable.mm_tree_rectangle_1, R.drawable.mm_tree_rectangle_1_active, false),
        MindStructItem(MStruct.TREE_RIGHT, true, 2, R.drawable.mm_tree_rectangle_2, R.drawable.mm_tree_rectangle_2_active, true),
        MindStructItem(MStruct.TREE_RIGHT, true, 3, R.drawable.mm_tree_rectangle_3, R.drawable.mm_tree_rectangle_3_active, true),
        MindStructItem(MStruct.TREE_RIGHT, false, 1, R.drawable.mm_tree_capsule_1, R.drawable.mm_tree_capsule_1_active, false),
        MindStructItem(MStruct.TREE_RIGHT, false, 2, R.drawable.mm_tree_capsule_2, R.drawable.mm_tree_capsule_2_active, true),
        MindStructItem(MStruct.TREE_RIGHT, false, 3, R.drawable.mm_tree_capsule_3, R.drawable.mm_tree_capsule_3_active, true),
        MindStructItem(MStruct.TREE_LEFT, true, 1, R.drawable.mm_tree_rectangle_1_mirror, R.drawable.mm_tree_rectangle_1_mirror_active, false),
        MindStructItem(MStruct.TREE_LEFT, true, 2, R.drawable.mm_tree_rectangle_2_mirror, R.drawable.mm_tree_rectangle_2_mirror_active, true),
        MindStructItem(MStruct.TREE_LEFT, true, 3, R.drawable.mm_tree_rectangle_3_mirror, R.drawable.mm_tree_rectangle_3_mirror_active, true),
        MindStructItem(MStruct.TREE_LEFT, false, 1, R.drawable.mm_tree_capsule_1_mirror, R.drawable.mm_tree_capsule_1_mirror_active, false),
        MindStructItem(MStruct.TREE_LEFT, false, 2, R.drawable.mm_tree_capsule_2_mirror, R.drawable.mm_tree_capsule_2_mirror_active, true),
        MindStructItem(MStruct.TREE_LEFT, false, 3, R.drawable.mm_tree_capsule_3_mirror, R.drawable.mm_tree_capsule_3_mirror_active, true),
    )),
)

val MindSchemes: List<MScheme> = listOf(
    MScheme("default", "默认", "简约", false,
        cardText = Color(0xFF3A3A3A), cardBg = Color(0xFFFFFFFF),
        canvasBg = Color(0xFFFFFFFF),
        rootBg = Color(0xFF0A0A0A), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x4CFFFFFF),
        rootBorderW = 2, rootBorder = Color(0x000A0A00),
        mainBg = Color(0x33B4B4B4), mainFg = Color(0xFF000000), mainBorderW = 2, mainBorder = Color(0x00B4B4B4),
        subBg = Color(0x000A0A0A), subFg = Color(0xFF0A0A0A),
        line = Color(0xFFB4B4B4), rootSel = Color(0xFFFFFFFF), mainSel = Color(0xFF000000),
        collapseBg = Color(0xFFB4B4B4), collapseStroke = Color(0xFFB4B4B4)),
    MScheme("纯境-C1", "纯境", "简约", false,
        cardText = Color(0xFF3A3A3A), cardBg = Color(0xFFFFFFFF),
        canvasBg = Color(0xFFFFFFFF),
        rootBg = Color(0x00FFFFFF), rootFg = Color(0xFF3A3A3A), rootPh = Color(0x663A3A3A),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x00FFFFFF), mainFg = Color(0xFF3A3A3A), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFF3A3A3A),
        line = Color(0xFF3A3A3A), rootSel = Color(0xFF3A3A3A), mainSel = Color(0xFF3A3A3A),
        collapseBg = Color(0xFFFFFFFF), collapseStroke = Color(0xFF3A3A3A)),
    MScheme("明线-C1", "明线", "简约", false,
        cardText = Color(0xFF3A3A3A), cardBg = Color(0xFFFFFFFF),
        canvasBg = Color(0xFFFFFFFF),
        rootBg = Color(0x00FFFFFF), rootFg = Color(0xFF3A3A3A), rootPh = Color(0x663A3A3A),
        rootBorderW = 2, rootBorder = Color(0xFF3A3A3A),
        mainBg = Color(0x00FFFFFF), mainFg = Color(0xFF3A3A3A), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFF3A3A3A),
        line = Color(0xFF3A3A3A), rootSel = Color(0xFF3A3A3A), mainSel = Color(0xFF3A3A3A),
        collapseBg = Color(0xFFFFFFFF), collapseStroke = Color(0xFF3A3A3A)),
    MScheme("素页-C1", "素页", "简约", false,
        cardText = Color(0xFF414141), cardBg = Color(0xFFFFFFFF),
        canvasBg = Color(0xFFF7F7F7),
        rootBg = Color(0xFF3A3A3A), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x66FFFFFF),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x00FFFFFF), mainFg = Color(0xFF3A3A3A), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFF3A3A3A),
        line = Color(0xFF3A3A3A), rootSel = Color(0xFF3A3A3A), mainSel = Color(0xFF3A3A3A),
        collapseBg = Color(0xFFF7F7F7), collapseStroke = Color(0xFF3A3A3A)),
    MScheme("墨稿-C1", "墨稿", "浅色", false,
        cardText = Color(0xFF414141), cardBg = Color(0xFFF7F7F7),
        canvasBg = Color(0xFFF7F7F7),
        rootBg = Color(0xFF414141), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x66FFFFFF),
        rootBorderW = 2, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x1F414141), mainFg = Color(0xFF414141), mainBorderW = 2, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFF414141),
        line = Color(0xFFAEAEAE), rootSel = Color(0xFFAEAEAE), mainSel = Color(0xFFAEAEAE),
        collapseBg = Color(0xFFF7F7F7), collapseStroke = Color(0xFF414141)),
    MScheme("雁皮-C1", "雁皮", "浅色", false,
        cardText = Color(0xFF715C42), cardBg = Color(0xFFFAFAF9),
        canvasBg = Color(0xFFFAFAF9),
        rootBg = Color(0xFF8C7C69), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x66FFFFFF),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x338C7C69), mainFg = Color(0xFF715C42), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFF715C42),
        line = Color(0xFFCEC8BF), rootSel = Color(0xFFCEC8BF), mainSel = Color(0xFFCEC8BF),
        collapseBg = Color(0xFFFAFAF9), collapseStroke = Color(0xFF8C7C69)),
    MScheme("薄雾-C1", "薄雾", "浅色", true,
        cardText = Color(0xFF546988), cardBg = Color(0xFFF3F5F9),
        canvasBg = Color(0xFFF3F5F9),
        rootBg = Color(0xFF677C9B), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x66FFFFFF),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x33677C9B), mainFg = Color(0xFF546988), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFF546988),
        line = Color(0xFFBBC5D3), rootSel = Color(0xFFBBC5D3), mainSel = Color(0xFFBBC5D3),
        collapseBg = Color(0xFFF3F5F9), collapseStroke = Color(0xFF677C9B)),
    MScheme("清风-C1", "清风", "浅色", true,
        cardText = Color(0xFF569152), cardBg = Color(0xFFFCFEFC),
        canvasBg = Color(0xFFF6FBF6),
        rootBg = Color(0xFF4AB446), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x66FFFFFF),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x334AB446), mainFg = Color(0xFF569152), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x144AB446), subFg = Color(0xFF569152),
        line = Color(0xFFA0D89E), rootSel = Color(0xFFA0D89E), mainSel = Color(0xFFA0D89E),
        collapseBg = Color(0xFFF6FBF6), collapseStroke = Color(0xFF4AB446)),
    MScheme("脉搏-C1", "脉搏", "浅色", true,
        cardText = Color(0xFFDB6D2E), cardBg = Color(0xFFFEFDFC),
        canvasBg = Color(0xFFFEFDFC),
        rootBg = Color(0xFFE9844A), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x66FFFFFF),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x33E9844A), mainFg = Color(0xFFDB6D2E), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x14E9844A), subFg = Color(0xFFDB6D2E),
        line = Color(0xFFF3C1A3), rootSel = Color(0xFFF3C1A3), mainSel = Color(0xFFF3C1A3),
        collapseBg = Color(0xFFFEFDFC), collapseStroke = Color(0xFFE9844A)),
    MScheme("远航-C1", "远航", "浅色", true,
        cardText = Color(0xFF1784DB), cardBg = Color(0xFFF4F9FC),
        canvasBg = Color(0xFFF4F9FC),
        rootBg = Color(0xFF2596F2), rootFg = Color(0xFFFFFFFF), rootPh = Color(0x66FFFFFF),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x332596F2), mainFg = Color(0xFF1784DB), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x142596F2), subFg = Color(0xFF1784DB),
        line = Color(0xFF8CC7F7), rootSel = Color(0xFF8CC7F7), mainSel = Color(0xFF8CC7F7),
        collapseBg = Color(0xFFF4F9FC), collapseStroke = Color(0xFF2596F2)),
    MScheme("焦点-C1", "焦点", "深色", false,
        cardText = Color(0xFFD1D1D1), cardBg = Color(0xFF171717),
        canvasBg = Color(0xFF171717),
        rootBg = Color(0xFFD1D1D1), rootFg = Color(0xFF171717), rootPh = Color(0x66171717),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x33D1D1D1), mainFg = Color(0xFFDDDDDD), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFFDDDDDD),
        line = Color(0xFF626262), rootSel = Color(0xFF626262), mainSel = Color(0xFF626262),
        collapseBg = Color(0xFF171717), collapseStroke = Color(0xFFD1D1D1)),
    MScheme("深潜-C1", "深潜", "深色", false,
        cardText = Color(0xFF97A3C4), cardBg = Color(0xFF0E111E),
        canvasBg = Color(0xFF0E111E),
        rootBg = Color(0xFF8495C4), rootFg = Color(0xFF0E111E), rootPh = Color(0x660E111E),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x338495C4), mainFg = Color(0xFFB7C3E3), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFFB7C3E3),
        line = Color(0xFF3D4661), rootSel = Color(0xFF3D4661), mainSel = Color(0xFF3D4661),
        collapseBg = Color(0xFF0E111E), collapseStroke = Color(0xFF8495C4)),
    MScheme("夜图-C1", "夜图", "深色", true,
        cardText = Color(0xFFB4A3C6), cardBg = Color(0xFF130C17),
        canvasBg = Color(0xFF130C17),
        rootBg = Color(0xFF9F83BE), rootFg = Color(0xFF130C17), rootPh = Color(0x66130C17),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x339F83BE), mainFg = Color(0xFFD9CBE8), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x00FFFFFF), subFg = Color(0xFFD9CBE8),
        line = Color(0xFF544264), rootSel = Color(0xFF544264), mainSel = Color(0xFF544264),
        collapseBg = Color(0xFF130C17), collapseStroke = Color(0xFF9F83BE)),
    MScheme("秘林-C1", "秘林", "深色", true,
        cardText = Color(0xFF97A182), cardBg = Color(0xFF121511),
        canvasBg = Color(0xFF121511),
        rootBg = Color(0xFF677720), rootFg = Color(0xFFCFDAB7), rootPh = Color(0x66CFDAB7),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x33677720), mainFg = Color(0xFFCFDAB7), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x12677720), subFg = Color(0xFFCFDAB7),
        line = Color(0xFF343C17), rootSel = Color(0xFF343C17), mainSel = Color(0xFF343C17),
        collapseBg = Color(0xFF121511), collapseStroke = Color(0xFF677720)),
    MScheme("火山-C1", "火山", "深色", true,
        cardText = Color(0xFFBE9D8E), cardBg = Color(0xFF18120F),
        canvasBg = Color(0xFF18120F),
        rootBg = Color(0xFF985130), rootFg = Color(0xFFDBBCAE), rootPh = Color(0x66DBBCAE),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x33985130), mainFg = Color(0xFFDBBCAE), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x12985130), subFg = Color(0xFFDBBCAE),
        line = Color(0xFF4B2B1C), rootSel = Color(0xFF4B2B1C), mainSel = Color(0xFF4B2B1C),
        collapseBg = Color(0xFF18120F), collapseStroke = Color(0xFF985130)),
    MScheme("梦湖-C1", "梦湖", "深色", true,
        cardText = Color(0xFF72A7A5), cardBg = Color(0xFF0D1719),
        canvasBg = Color(0xFF0D1719),
        rootBg = Color(0xFF297E7B), rootFg = Color(0xFFBCD3D2), rootPh = Color(0x66BCD3D2),
        rootBorderW = 0, rootBorder = Color(0x00FFFFFF),
        mainBg = Color(0x33297E7B), mainFg = Color(0xFFBCD3D2), mainBorderW = 0, mainBorder = Color(0x00FFFFFF),
        subBg = Color(0x12297E7B), subFg = Color(0xFFBCD3D2),
        line = Color(0xFF184040), rootSel = Color(0xFF184040), mainSel = Color(0xFF184040),
        collapseBg = Color(0xFF0D1719), collapseStroke = Color(0xFF297E7B)),
)

fun mindScheme(name: String): MScheme =
    MindSchemes.firstOrNull { it.name == name } ?: MindSchemes[0]

/**
 * 当前文档的导图样式。shape：0=默认（官方默认主题 color_white_1）1=矩形 2=胶囊；
 * line：1 折线 2 圆角折线 3 曲线；canvasBg：0=跟随配色，否则 ARGB 覆盖画布背景色。
 */
data class MindStyle(
    val struct: MStruct = MStruct.TIDY_MAP,
    val shape: Int = 0,
    val line: Int = 2,
    val scheme: String = "default",
    val canvasBg: Int = 0
) {
    fun encode(): String = "${struct.name}|$shape|$line|$scheme|$canvasBg"

    /** 面板里这一格是否为当前选中项。默认主题（shape=0）视为各结构第一列（矩形 1）。 */
    fun matches(item: MindStructItem): Boolean {
        if (item.struct != struct) return false
        return if (shape == 0) item.rect && item.line == 1
        else item.rect == (shape == 1) && item.line == line
    }

    fun with(item: MindStructItem): MindStyle =
        copy(struct = item.struct, shape = if (item.rect) 1 else 2, line = item.line)

    companion object {
        fun decode(s: String?): MindStyle? {
            if (s.isNullOrBlank()) return null
            val p = s.split("|")
            if (p.size < 5) return null
            return try {
                MindStyle(
                    struct = MStruct.valueOf(p[0]),
                    shape = p[1].toInt(),
                    line = p[2].toInt(),
                    scheme = p[3],
                    canvasBg = p[4].toInt()
                )
            } catch (e: Exception) {
                null
            }
        }

        private fun prefs(ctx: Context) =
            ctx.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)

        /** 文档自己的样式 → 没有就用「保存为默认样式」存的 → 再没有用内置默认。 */
        fun load(ctx: Context, docId: String): MindStyle =
            decode(prefs(ctx).getString("mind_style_$docId", null))
                ?: decode(prefs(ctx).getString("mind_style_default", null))
                ?: MindStyle()

        fun save(ctx: Context, docId: String, style: MindStyle) {
            prefs(ctx).edit().putString("mind_style_$docId", style.encode()).apply()
        }

        fun saveAsDefault(ctx: Context, style: MindStyle) {
            prefs(ctx).edit().putString("mind_style_default", style.encode()).apply()
        }

        /** 历史配色：最近用过的配色名，最新在前，最多 12 个。 */
        fun history(ctx: Context): List<String> =
            (prefs(ctx).getString("mind_scheme_history", "") ?: "")
                .split(",").filter { n -> n.isNotBlank() && MindSchemes.any { it.name == n } }

        fun pushHistory(ctx: Context, name: String) {
            val list = (listOf(name) + history(ctx).filter { it != name }).take(12)
            prefs(ctx).edit().putString("mind_scheme_history", list.joinToString(",")).apply()
        }
    }
}

/** 概要：挂在某个主题子树外侧的括号 + 文字。 */
data class MSummary(val id: String, val nodeId: String, val text: String)

/** 连接线：从主题 from 指向主题 to 的虚线箭头。 */
data class MLink(val id: String, val from: String, val to: String)

data class MindExtras(val summaries: List<MSummary> = emptyList(), val links: List<MLink> = emptyList()) {
    fun encode(): String {
        val o = JSONObject()
        o.put("s", JSONArray().also { a ->
            summaries.forEach { a.put(JSONObject().put("id", it.id).put("n", it.nodeId).put("t", it.text)) }
        })
        o.put("l", JSONArray().also { a ->
            links.forEach { a.put(JSONObject().put("id", it.id).put("f", it.from).put("t", it.to)) }
        })
        return o.toString()
    }

    companion object {
        fun decode(s: String?): MindExtras {
            if (s.isNullOrBlank()) return MindExtras()
            return try {
                val o = JSONObject(s)
                val sa = o.optJSONArray("s") ?: JSONArray()
                val la = o.optJSONArray("l") ?: JSONArray()
                MindExtras(
                    (0 until sa.length()).map { val j = sa.getJSONObject(it); MSummary(j.getString("id"), j.getString("n"), j.optString("t", "")) },
                    (0 until la.length()).map { val j = la.getJSONObject(it); MLink(j.getString("id"), j.getString("f"), j.getString("t")) }
                )
            } catch (e: Exception) {
                MindExtras()
            }
        }

        fun load(ctx: Context, docId: String): MindExtras =
            decode(ctx.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE).getString("mind_extra_$docId", null))

        fun save(ctx: Context, docId: String, e: MindExtras) {
            ctx.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
                .edit().putString("mind_extra_$docId", e.encode()).apply()
        }
    }
}

/** 编辑器与导图页共用的「锁」：锁上=阅读模式，打开=编辑模式。 */
object DocReadOnly {
    private val states = HashMap<String, MutableState<Boolean>>()
    fun state(docId: String): MutableState<Boolean> =
        states.getOrPut(docId) { mutableStateOf(false) }
}

/** 编辑器里最后点选 / 聚焦的主题：切到导图进入编辑模式时，导图自动选中它（官方图十二）。 */
object DocFocus {
    val last = HashMap<String, String>()
}
