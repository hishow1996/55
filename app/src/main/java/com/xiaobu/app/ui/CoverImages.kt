package com.xiaobu.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

/**
 * 真实照片封面（打包进应用）。
 *
 * 二进制图片推不进仓库（推送工具只收 UTF-8 文本），所以图片以 base64 文本存在
 * res/raw/cover_<key>.txt，运行时解码成 Bitmap 并缓存。图片本身是 Unsplash /
 * Pexels 的免费实拍图，按官方分组：流体渐变 8 / 自然肌理 4 / 自然植被 4 /
 * 抽象色彩 4 / 地质地貌 4。
 */
object CoverImages {
    data class Section(val title: String, val keys: List<String>)

    val sections: List<Section> = listOf(
        Section(
            "流体渐变", listOf(
                "fluid_1", "fluid_2", "fluid_3", "fluid_4",
                "fluid_5", "fluid_6", "fluid_7", "fluid_8"
            )
        ),
        Section("自然肌理", listOf("texture_1", "texture_2", "texture_3", "texture_4")),
        Section("自然植被", listOf("plant_1", "plant_2", "plant_3", "plant_4")),
        Section("抽象色彩", listOf("abstract_1", "abstract_2", "abstract_3", "abstract_4")),
        Section("地质地貌", listOf("geo_1", "geo_2", "geo_3", "geo_4"))
    )

    /** 全部 key（校验用）。 */
    val allKeys: Set<String> = sections.flatMap { it.keys }.toSet()

    // 内存缓存：解码一次后复用，避免每次打开选择器都重新解 base64。
    private val cache = mutableMapOf<String, ImageBitmap?>()

    /** 按 key 取封面图；文件缺失或损坏返回 null。 */
    fun bitmap(context: Context, key: String): ImageBitmap? {
        cache[key]?.let { return it }
        val bmp: ImageBitmap? = try {
            val resId = context.resources.getIdentifier("cover_$key", "raw", context.packageName)
            if (resId == 0) null else {
                val text = context.resources.openRawResource(resId).bufferedReader().readText().trim()
                val bytes = Base64.decode(text, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        } catch (e: Exception) {
            null
        }
        cache[key] = bmp
        return bmp
    }

    /** Compose 里取封面图（带 remember，避免重复解码）。 */
    @Composable
    fun rememberBitmap(key: String): ImageBitmap? {
        val context = LocalContext.current
        return remember(key) { bitmap(context, key) }
    }
}
