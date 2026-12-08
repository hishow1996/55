package com.xiaobu.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * 更换封面预设（对照官方图二/图三 144852/152347/152353）。
 *
 * 纯色：8 格，颜色逐像素实测自官方图二（粉/橙/红橙/绿/蓝/紫/浅灰/深灰）。
 * 图片封面：官方是照片/流体图，本地无法下载原图，用运行期 Canvas 渐变近似
 * （不产生二进制文件，可正常推送）。分 5 组，每组 4 张，流体渐变 8 张。
 */
object CoverPresets {
    /** 纯色 8 格（ARGB）。 */
    val solidColors: List<Int> = listOf(
        0xFFFF9DC6.toInt(), // 粉
        0xFFFFCA7E.toInt(), // 橙黄
        0xFFDF674F.toInt(), // 红橙（图一文件夹用的就是这格）
        0xFF23CA9E.toInt(), // 绿
        0xFF87CDFF.toInt(), // 蓝
        0xFF9E88ED.toInt(), // 紫
        0xFFBEC0BF.toInt(), // 浅灰
        0xFF57585A.toInt() // 深灰
    )

    data class Preset(val id: Int, val colors: List<Color>, val radial: Boolean = false)

    data class Section(val title: String, val presets: List<Preset>)

    private fun p(id: Int, radial: Boolean = false, vararg argb: Long) =
        Preset(id, argb.map { Color(it) }, radial)

    /** 渐变预设，分组与官方一致；id 从 1 开始连续。 */
    val sections: List<Section> = listOf(
        Section(
            "流体渐变", listOf(
                p(1, false, 0xFFE91E63, 0xFF9C27B0, 0xFF673AB7),
                p(2, false, 0xFFFF9800, 0xFFE91E63, 0xFF9C27B0, 0xFF00BCD4),
                p(3, false, 0xFF1A237E, 0xFF673AB7, 0xFFE91E63),
                p(4, true, 0xFF0D47A1, 0xFF2196F3, 0xFF00E5FF),
                p(5, false, 0xFFFF5722, 0xFFFF9800, 0xFFFFC107),
                p(6, false, 0xFF00BCD4, 0xFF3F51B5, 0xFF9C27B0),
                p(7, false, 0xFFC2185B, 0xFFE91E63, 0xFFFF4081),
                p(8, false, 0xFF0D47A1, 0xFF1565C0, 0xFF1E88E5)
            )
        ),
        Section(
            "自然肌理", listOf(
                p(9, false, 0xFFFF5722, 0xFFBF360C, 0xFF000000),
                p(10, false, 0xFFFFFFFF, 0xFFE0E0E0, 0xFFFFFFFF),
                p(11, false, 0xFF212121, 0xFF616161, 0xFF000000),
                p(12, false, 0xFFD7CCC8, 0xFFA1887F, 0xFF8D6E63)
            )
        ),
        Section(
            "自然植被", listOf(
                p(13, false, 0xFF1B5E20, 0xFF2E7D32, 0xFF43A047),
                p(14, false, 0xFF00695C, 0xFF00897B, 0xFF26A69A),
                p(15, false, 0xFF33691E, 0xFF558B2F, 0xFF7CB342),
                p(16, false, 0xFF2E7D32, 0xFF66BB6A, 0xFFA5D6A7)
            )
        ),
        Section(
            "抽象色彩", listOf(
                p(17, false, 0xFFF44336, 0xFFFF9800, 0xFF4CAF50, 0xFF2196F3),
                p(18, false, 0xFFCDDC39, 0xFFFFEB3B, 0xFF4CAF50),
                p(19, false, 0xFFD32F2F, 0xFF1976D2, 0xFFFFFFFF),
                p(20, false, 0xFFFF6F00, 0xFFFFCA28, 0xFF0277BD)
            )
        ),
        Section(
            "地质地貌", listOf(
                p(21, false, 0xFFECEFF1, 0xFF90A4AE, 0xFF546E7A),
                p(22, false, 0xFF263238, 0xFF37474F, 0xFF546E7A),
                p(23, false, 0xFF5C6BC0, 0xFF3949AB, 0xFFFF8A65),
                p(24, false, 0xFFB0BEC5, 0xFF78909C, 0xFFECEFF1)
            )
        )
    )

    /** 按 id 取预设；找不到返回 null。 */
    fun byId(id: Int): Preset? = sections.flatMap { it.presets }.firstOrNull { it.id == id }

    /** 预设对应的画笔（对角线线性渐变，或径向渐变）。 */
    fun brush(preset: Preset, size: Size): Brush {
        return if (preset.radial) {
            Brush.radialGradient(
                colors = preset.colors,
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = maxOf(size.width, size.height) * 0.75f
            )
        } else {
            Brush.linearGradient(
                colors = preset.colors,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        }
    }
}
