@file:OptIn(ExperimentalFoundationApi::class)

package com.xiaobu.app.ui.editor

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.xiaobu.app.util.copyImageToPrivate
import com.xiaobu.app.util.privateImageFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/*
 * 上传图片流程（对照官方 17:24 截图，屏宽 1080px、密度 3.0）：
 *   键盘上方工具栏“图片” → 相册选择页（相机胶卷 ⌄ / 取消）→ 点缩略图或“预览”进预览页（i/N、右上角绿勾、
 *   编辑 / 已完成）→ “编辑”进入标注页（画笔 / 文字 / 马赛克 / 裁剪，沿用 ImageAnnotationEditor）→ 已完成。
 * 颜色：栏 #393A3E、网格底黑、绿勾 #00C25C、橙色强调 #FA632C、不可用灰 #9B9CA0。
 * 文案与行为取自官方 APK 内置的 PictureSelector（res/values-zh-rCN：ps_*）：
 *   最多选 9 张（PictureSelector 默认），超出提示“你最多只能选择9张照片”；相册名“相机胶卷”，列表项“名称 (数量)”；
 *   空相册“这里空空如也…”；图片标签“动图 / 长图 / webp”；预览 i/N、可双指缩放、图片损坏提示“图片已损坏”；
 *   相册权限被拒：“提示 / 读取内存卡权限被拒绝 / 去设置 / 我知道了”。
 * 一个节点只挂一张图：选多张时，第一张挂在当前节点，其余按选择顺序依次新建同级节点各挂一张。
 */

private val BarBg = Color(0xFF393A3E)
private val PickGreen = Color(0xFF00C25C)
private val PickOrange = Color(0xFFFA632C)
private val PickGray = Color(0xFF9B9CA0)

/** 最多选 9 张（PictureSelector 默认 maxSelectNum）。 */
private const val MaxSelect = 9

private data class GalleryImage(
    val id: Long,
    val uri: Uri,
    val bucketId: Long,
    val bucketName: String,
    val mime: String,
    val width: Int,
    val height: Int
) {
    val isGif get() = mime.equals("image/gif", ignoreCase = true)
    val isWebp get() = mime.equals("image/webp", ignoreCase = true)
    /** 长图：长宽比 ≥ 3（PictureSelector 的“长图”标签）。 */
    val isLong get() = width > 0 && height > 0 && (height >= width * 3 || width >= height * 3)
}

private data class GalleryAlbum(val bucketId: Long?, val name: String, val images: List<GalleryImage>)

private enum class PickerPage { GRID, PREVIEW, EDIT }

/**
 * 相册选择 → 预览 → 编辑 的完整流程。
 * - [onDone]：按选择顺序返回图片在私有目录里的相对路径（可直接写进 node.imagePath）。
 * - 用户拒绝相册权限：弹官方的“提示 / 读取内存卡权限被拒绝”对话框（去设置 / 我知道了）。
 */
@Composable
fun ImagePickerFlow(
    onDismiss: () -> Unit,
    onDone: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val perm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
    else Manifest.permission.READ_EXTERNAL_STORAGE
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED)
    }
    var showDenied by remember { mutableStateOf(false) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) granted = true else showDenied = true
    }
    LaunchedEffect(Unit) { if (!granted) permLauncher.launch(perm) }

    var images by remember { mutableStateOf<List<GalleryImage>?>(null) }
    LaunchedEffect(granted) { if (granted) images = queryGalleryImages(context) }

    var page by remember { mutableStateOf(PickerPage.GRID) }
    var albumIndex by remember { mutableStateOf(0) }
    var showAlbums by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<List<GalleryImage>>(emptyList()) }
    var previewList by remember { mutableStateOf<List<GalleryImage>>(emptyList()) }
    var previewIndex by remember { mutableStateOf(0) }
    var edited by remember { mutableStateOf<Map<Long, String>>(emptyMap()) } // 图片 id → 标注后的私有路径
    var editFile by remember { mutableStateOf<File?>(null) }
    var editTarget by remember { mutableStateOf<GalleryImage?>(null) }
    var finishing by remember { mutableStateOf(false) }

    val albums = remember(images) {
        val all = images ?: emptyList()
        val byBucket = all.groupBy { it.bucketId }.map { (id, list) ->
            GalleryAlbum(id, list.first().bucketName, list)
        }.sortedByDescending { it.images.size }
        listOf(GalleryAlbum(null, "相机胶卷", all)) + byBucket
    }
    val album = albums.getOrElse(albumIndex) { albums.first() }

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    fun toggle(img: GalleryImage) {
        selected = when {
            selected.any { it.id == img.id } -> selected.filter { it.id != img.id }
            selected.size >= MaxSelect -> { toast("你最多只能选择${MaxSelect}张照片"); selected }
            else -> selected + img
        }
    }

    fun finish() {
        if (selected.isEmpty() || finishing) return
        finishing = true
        val picks = selected
        scope.launch {
            val paths = ArrayList<String>()
            for (img in picks) {
                val path = edited[img.id] ?: withContext(Dispatchers.IO) { copyImageToPrivate(context, img.uri) }
                if (path != null) paths.add(path)
            }
            finishing = false
            if (paths.isNotEmpty()) onDone(paths) else toast("图片保存失败")
        }
    }

    // 拍摄：写进系统相册（Android 10+ 无需额外权限），拍完自动选中并刷新列表。
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val u = cameraUri
        cameraUri = null
        if (u == null) return@rememberLauncherForActivityResult
        if (!ok) {
            runCatching { context.contentResolver.delete(u, null, null) }
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.update(
                        u, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null
                    )
                }
            }
            val fresh = queryGalleryImages(context)
            images = fresh
            fresh.firstOrNull { it.uri == u }?.let { selected = listOf(it) }
        }
    }
    fun takePhoto() {
        if (Build.VERSION.SDK_INT < 29) {
            toast("当前系统版本暂不支持在这里拍摄")
            return
        }
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/小布")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val u = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (u == null) {
            toast("无法打开相机")
            return
        }
        cameraUri = u
        camera.launch(u)
    }

    if (!granted) {
        if (showDenied) {
            // 官方（PictureSelector）：ps_prompt / ps_jurisdiction / ps_go_setting / ps_know
            androidx.compose.material3.AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("提示") },
                text = { Text("读取内存卡权限被拒绝") },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        runCatching {
                            context.startActivity(
                                android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                    .setData(Uri.fromParts("package", context.packageName, null))
                            )
                        }
                        onDismiss()
                    }) { Text("去设置") }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = onDismiss) { Text("我知道了") }
                }
            )
        }
        return
    }

    // 官方 MagicalView 预览放大：记录相册里每张缩略图的位置，预览从它放大展开、返回时缩回。
    val thumbRects = remember { HashMap<Long, Rect>() }
    var previewBackSignal by remember { mutableStateOf(0) }

    FullScreenImageDialog(
        onDismiss = {
            when {
                showAlbums -> showAlbums = false
                page == PickerPage.EDIT -> page = PickerPage.PREVIEW
                page == PickerPage.PREVIEW -> previewBackSignal++
                else -> onDismiss()
            }
        }
    ) { topPad ->
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            // 相册网格始终在底层，预览放大时从它上面展开。
            run {
                PickerGrid(
                    thumbRects = thumbRects,
                    topPad = topPad,
                    album = album,
                    albums = albums,
                    albumIndex = albumIndex,
                    showAlbums = showAlbums,
                    selected = selected,
                    onBack = onDismiss,
                    onToggleAlbums = { showAlbums = !showAlbums },
                    onPickAlbum = { albumIndex = it; showAlbums = false },
                    onCamera = { takePhoto() },
                    onToggle = { toggle(it) },
                    onOpenPreview = { index ->
                        previewList = album.images
                        previewIndex = index
                        page = PickerPage.PREVIEW
                    },
                    onPreviewSelected = {
                        if (selected.isNotEmpty()) {
                            previewList = selected
                            previewIndex = 0
                            page = PickerPage.PREVIEW
                        }
                    },
                    onDone = { finish() }
                )
            }
            if (page == PickerPage.PREVIEW || page == PickerPage.EDIT) {
                PickerPreview(
                    thumbRects = thumbRects,
                    backSignal = previewBackSignal,
                    topPad = topPad,
                    list = previewList,
                    startIndex = previewIndex,
                    selected = selected,
                    edited = edited,
                    onBack = { page = PickerPage.GRID },
                    onToggle = { toggle(it) },
                    onEdit = { img ->
                        scope.launch {
                            val path = edited[img.id]
                                ?: withContext(Dispatchers.IO) { copyImageToPrivate(context, img.uri) }
                            if (path == null) {
                                toast("图片读取失败")
                            } else {
                                editTarget = img
                                editFile = privateImageFile(context, path)
                                page = PickerPage.EDIT
                            }
                        }
                    },
                    onDone = { finish() }
                )
            }
            if (page == PickerPage.EDIT) {
                val file = editFile
                val target = editTarget
                if (file != null && target != null) {
                    // 编辑页盖在预览之上（预览保持原状，返回时不重播放大动画）。
                    Box(
                        Modifier.fillMaxSize().pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    ) {
                        ImageAnnotationEditor(
                            topInset = topPad,
                            sourceFile = file,
                            onCancel = { page = PickerPage.PREVIEW },
                            onDone = { newFile ->
                                edited = edited + (target.id to "images/${newFile.name}")
                                if (selected.none { it.id == target.id } && selected.size < MaxSelect) {
                                    selected = selected + target
                                }
                                page = PickerPage.PREVIEW
                            }
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 相册网格页
// ---------------------------------------------------------------------------------------------

/** 官方相册下拉：ps_anim_album_show 的 OvershootInterpolator(tension=1.0)。 */
private val AlbumOvershoot = androidx.compose.animation.core.Easing { t ->
    val x = t - 1f
    x * x * (2f * x + 1f) + 1f
}

/** 官方相册收起：accelerate_interpolator（t²）。 */
private val AlbumAccelerate = androidx.compose.animation.core.Easing { t -> t * t }

/**
 * 官方 ps_anim_modal_in（数字 / 勾选“弹出”）：透明度 0.2→1（90ms），缩放 0.7→1.05（135ms）→0.95（105ms）→1.0（60ms），线性。
 * trigger 变化时播放（首次组合不播）；active = false 时不播。
 */
@Composable
private fun rememberModalPop(trigger: Int, active: Boolean = true): Modifier {
    val scale = remember { androidx.compose.animation.core.Animatable(1f) }
    val alpha = remember { androidx.compose.animation.core.Animatable(1f) }
    val first = remember { booleanArrayOf(true) }
    LaunchedEffect(trigger) {
        if (first[0]) {
            first[0] = false
            return@LaunchedEffect
        }
        if (!active) return@LaunchedEffect
        kotlinx.coroutines.coroutineScope {
            launch {
                alpha.snapTo(0.2f)
                alpha.animateTo(1f, androidx.compose.animation.core.tween(90, easing = androidx.compose.animation.core.LinearEasing))
            }
            launch {
                scale.snapTo(0.7f)
                scale.animateTo(1.05f, androidx.compose.animation.core.tween(135, easing = androidx.compose.animation.core.LinearEasing))
                scale.animateTo(0.95f, androidx.compose.animation.core.tween(105, easing = androidx.compose.animation.core.LinearEasing))
                scale.animateTo(1f, androidx.compose.animation.core.tween(60, easing = androidx.compose.animation.core.LinearEasing))
            }
        }
    }
    return Modifier.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        this.alpha = alpha.value
    }
}

@Composable
private fun PickerGrid(
    thumbRects: HashMap<Long, Rect>,
    topPad: Dp,
    album: GalleryAlbum,
    albums: List<GalleryAlbum>,
    albumIndex: Int,
    showAlbums: Boolean,
    selected: List<GalleryImage>,
    onBack: () -> Unit,
    onToggleAlbums: () -> Unit,
    onPickAlbum: (Int) -> Unit,
    onCamera: () -> Unit,
    onToggle: (GalleryImage) -> Unit,
    onOpenPreview: (Int) -> Unit,
    onPreviewSelected: () -> Unit,
    onDone: () -> Unit
) {
    // 官方相册下拉：展开 350ms 过冲、收起 300ms 加速，都从顶部沿竖向缩放；箭头 250ms 线性转 180°。
    val albumScale = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(showAlbums) {
        if (showAlbums) {
            albumScale.snapTo(0f)
            albumScale.animateTo(1f, androidx.compose.animation.core.tween(350, easing = AlbumOvershoot))
        } else {
            albumScale.animateTo(0f, androidx.compose.animation.core.tween(300, easing = AlbumAccelerate))
        }
    }
    val arrowRotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (showAlbums) 180f else 0f,
        animationSpec = androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.LinearEasing),
        label = "albumArrow"
    )
    Column(Modifier.fillMaxSize()) {
        // 顶栏：← 相机胶卷 ⌄ 取消（栏高 48.7dp，状态栏同色）。
        Box(
            Modifier
                .fillMaxWidth()
                .background(BarBg)
                .padding(top = topPad)
                .height(48.7.dp)
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
                    .size(40.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onBack() },
                contentAlignment = Alignment.Center
            ) { WhiteBackArrow() }
            Row(
                Modifier
                    .align(Alignment.Center)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        onToggleAlbums()
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    album.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.65).sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 180.dp)
                )
                Spacer(Modifier.width(7.dp))
                Canvas(Modifier.size(9.dp, 6.dp).graphicsLayer { rotationZ = arrowRotation }) {
                    val p = Path().apply {
                        moveTo(0.8.dp.toPx(), 0.8.dp.toPx()); lineTo(size.width / 2f, size.height - 0.8.dp.toPx())
                        lineTo(size.width - 0.8.dp.toPx(), 0.8.dp.toPx())
                    }
                    drawPath(p, Color.White, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            Text(
                "取消", color = Color.White, fontSize = 14.sp, letterSpacing = (-0.65).sp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onBack() }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        Spacer(Modifier.height(1.dp).background(Color.Black))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            androidx.compose.runtime.key(albumIndex) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize().background(Color.Black),
                horizontalArrangement = Arrangement.spacedBy(0.67.dp),
                verticalArrangement = Arrangement.spacedBy(0.67.dp)
            ) {
                item(key = "camera") { CameraTile(onCamera) }
                itemsIndexed(album.images, key = { _, im -> im.id }) { index, im ->
                    val isSel = selected.any { it.id == im.id }
                    // 官方 AnimUtils.selectZoom：选中时缩略图 1→1.05→1，250ms 线性。
                    val zoom = remember { androidx.compose.animation.core.Animatable(1f) }
                    val wasSel = remember { booleanArrayOf(isSel) }
                    LaunchedEffect(isSel) {
                        if (isSel && !wasSel[0]) {
                            zoom.snapTo(1f)
                            zoom.animateTo(1.05f, androidx.compose.animation.core.tween(125, easing = androidx.compose.animation.core.LinearEasing))
                            zoom.animateTo(1f, androidx.compose.animation.core.tween(125, easing = androidx.compose.animation.core.LinearEasing))
                        }
                        wasSel[0] = isSel
                    }
                    DisposableEffect(im.id) { onDispose { thumbRects.remove(im.id) } }
                    Box(
                        Modifier
                            .aspectRatio(1f)
                            .background(Color(0xFF2A2A2C))
                            .onGloballyPositioned { thumbRects[im.id] = it.boundsInRoot() }
                            .clickable { onOpenPreview(index) }
                    ) {
                        AsyncImage(
                            model = im.uri, contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().graphicsLayer {
                                scaleX = zoom.value
                                scaleY = zoom.value
                            }
                        )
                        if (isSel) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
                        // 右上角选择圈：圆心距右 / 上各 18dp，点击区 48dp。
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(48.dp)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                    onToggle(im)
                                }
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                drawPickCircle(isSel, Offset(size.width - 18.dp.toPx(), 18.dp.toPx()), 9.7.dp.toPx())
                            }
                        }
                        // 图片标签（PictureSelector：动图 / 长图 / webp），左下角。
                        val tag = when {
                            im.isGif -> "动图"
                            im.isWebp -> "webp"
                            im.isLong -> "长图"
                            else -> null
                        }
                        if (tag != null) {
                            Text(
                                tag, color = Color.White, fontSize = 10.sp,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(4.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
            }
            if (album.images.isEmpty()) {
                Text(
                    "这里空空如也…", color = PickGray, fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            if (showAlbums || albumScale.value > 0.001f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleY = albumScale.value
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                        }
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            onToggleAlbums()
                        }
                ) {
                    LazyColumn(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 480.dp)
                            .background(Color(0xFF2B2B2D))
                    ) {
                        items(albums.size) { i ->
                            val a = albums[i]
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .clickable { onPickAlbum(i) }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(52.dp).background(Color(0xFF444446))) {
                                    a.images.firstOrNull()?.let {
                                        AsyncImage(
                                            model = it.uri, contentDescription = null,
                                            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Text("${a.name} (${a.images.size})", color = Color.White, fontSize = 15.sp, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                if (i == albumIndex) {
                                    Spacer(Modifier.width(12.dp))
                                    Canvas(Modifier.size(14.dp)) {
                                        val p = Path().apply {
                                            moveTo(1.5.dp.toPx(), 7.5.dp.toPx())
                                            lineTo(5.5.dp.toPx(), 11.5.dp.toPx())
                                            lineTo(12.5.dp.toPx(), 3.5.dp.toPx())
                                        }
                                        drawPath(p, PickGreen, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        // 底栏：预览(n) / 请选择·已完成（左右各 15.3dp，高 46.3dp）。
        BottomBar(
            left = if (selected.isEmpty()) "预览" else "预览(${selected.size})",
            leftEnabled = selected.isNotEmpty(),
            leftColor = if (selected.isEmpty()) PickGray else PickOrange,
            count = selected.size,
            onLeft = onPreviewSelected,
            onRight = onDone
        )
    }
}

@Composable
private fun CameraTile(onClick: () -> Unit) {
    Column(
        Modifier
            .aspectRatio(1f)
            .background(Color(0xFF999999))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.PhotoCamera, contentDescription = "拍摄",
            tint = Color(0xFFD0D0D0), modifier = Modifier.size(38.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text("拍摄", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.65).sp)
    }
}

// ---------------------------------------------------------------------------------------------
// 预览页
// ---------------------------------------------------------------------------------------------

@Composable
private fun PickerPreview(
    thumbRects: HashMap<Long, Rect>,
    backSignal: Int,
    topPad: Dp,
    list: List<GalleryImage>,
    startIndex: Int,
    selected: List<GalleryImage>,
    edited: Map<Long, String>,
    onBack: () -> Unit,
    onToggle: (GalleryImage) -> Unit,
    onEdit: (GalleryImage) -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    if (list.isEmpty()) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val pager = rememberPagerState(initialPage = startIndex.coerceIn(0, list.size - 1)) { list.size }
    val current = list[pager.currentPage.coerceIn(0, list.size - 1)]
    var zoomed by remember { mutableStateOf(false) }
    // 官方：勾选当前图时右上角的勾“弹出”（ps_anim_modal_in）。
    val currentSelected = selected.any { it.id == current.id }
    val checkPop = rememberModalPop(trigger = selected.size, active = currentSelected)

    // 官方 MagicalView：250ms，AccelerateDecelerate；内容从缩略图位置放大到全屏，背景与上下栏同步淡入。
    // 返回时若缩略图仍在屏幕内就缩回去，否则整体淡出。
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    val zoomEasing = remember { androidx.compose.animation.core.CubicBezierEasing(0.42f, 0f, 0.58f, 1f) }
    var area by remember { mutableStateOf<Rect?>(null) }
    var fromRect by remember { mutableStateOf<Rect?>(thumbRects[list[startIndex.coerceIn(0, list.size - 1)].id]) }
    var fromImage by remember { mutableStateOf(list[startIndex.coerceIn(0, list.size - 1)]) }
    var closing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(area != null) {
        if (area != null && progress.value == 0f && !closing) {
            progress.animateTo(1f, androidx.compose.animation.core.tween(250, easing = zoomEasing))
        }
    }
    fun closePreview() {
        if (closing) return
        closing = true
        val a = area
        val r = thumbRects[current.id]
        // 缩略图不在屏幕内（被滚出去了）就不缩回去，改为淡出。
        fromRect = if (a != null && r != null && r.bottom > a.top && r.top < a.bottom) r else null
        fromImage = current
        scope.launch {
            progress.animateTo(0f, androidx.compose.animation.core.tween(250, easing = zoomEasing))
            onBack()
        }
    }
    val initialSignal = remember { backSignal }
    LaunchedEffect(backSignal) { if (backSignal != initialSignal) closePreview() }

    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            // 预览盖在相册网格之上，吃掉所有触摸，避免点穿到下面的缩略图。
            awaitPointerEventScope {
                while (true) awaitPointerEvent().changes.forEach { it.consume() }
            }
        }
    ) {
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = progress.value }.background(Color.Black))
    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = progress.value }
                .background(BarBg)
                .padding(top = topPad)
                .height(48.7.dp)
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
                    .size(40.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { closePreview() },
                contentAlignment = Alignment.Center
            ) { WhiteBackArrow() }
            Text(
                "${pager.currentPage + 1}/${list.size}", color = Color.White, fontSize = 18.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Center)
            )
            // 右上角绿勾：选中 / 取消选中当前图。
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .size(44.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        onToggle(current)
                    }
            ) {
                Canvas(Modifier.fillMaxSize().then(checkPop)) {
                    drawPickCircle(
                        selected.any { it.id == current.id },
                        Offset(size.width / 2f, size.height / 2f), 10.3.dp.toPx()
                    )
                }
            }
        }
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .onGloballyPositioned { area = it.boundsInRoot() }
        ) {
            HorizontalPager(
                state = pager,
                userScrollEnabled = !zoomed && !closing,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    val a = area
                    val from = fromRect
                    val t = progress.value
                    if (a == null) {
                        alpha = 0f
                    } else if (from == null || a.width <= 0f || a.height <= 0f) {
                        alpha = t
                    } else {
                        // 缩略图是 centerCrop 的：先算出大图在预览区里 Fit 后的尺寸，
                        // 起点缩放 = 让它刚好盖住缩略图；可见范围从缩略图框线性扩到整个预览区。
                        val iw = fromImage.width.toFloat()
                        val ih = fromImage.height.toFloat()
                        val fit = if (iw > 0f && ih > 0f) minOf(a.width / iw, a.height / ih) else 1f
                        val fw = if (iw > 0f && ih > 0f) iw * fit else a.width
                        val fh = if (iw > 0f && ih > 0f) ih * fit else a.height
                        val s0 = maxOf(from.width / fw, from.height / fh)
                        val s = s0 + (1f - s0) * t
                        val cx = from.center.x + (a.center.x - from.center.x) * t
                        val cy = from.center.y + (a.center.y - from.center.y) * t
                        val rw = from.width + (a.width - from.width) * t
                        val rh = from.height + (a.height - from.height) * t
                        scaleX = s
                        scaleY = s
                        translationX = cx - a.center.x
                        translationY = cy - a.center.y
                        clip = true
                        shape = CenterRectShape(rw / s, rh / s)
                    }
                }
            ) { p ->
                val img = list[p]
                val model: Any = edited[img.id]?.let { privateImageFile(context, it) } ?: img.uri
                ZoomableImage(model = model, onZoomChanged = { zoomed = it })
            }
        }
        Box(Modifier.graphicsLayer { alpha = progress.value }) {
            BottomBar(
                left = "编辑",
                leftEnabled = !current.isGif, // 动图不能标注
                leftColor = if (current.isGif) PickGray else Color.White,
                count = selected.size,
                onLeft = { onEdit(current) },
                onRight = onDone
            )
        }
    }
    }
}

/** 以中心为基准、给定宽高的矩形裁剪（预览放大动画里“可见范围”从缩略图框扩到整屏）。 */
private class CenterRectShape(private val w: Float, private val h: Float) : Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        return Outline.Rectangle(Rect(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f))
    }
}

// ---------------------------------------------------------------------------------------------
// 公共部件
// ---------------------------------------------------------------------------------------------

/** 预览大图：双指缩放（1~5 倍）、放大后可拖动、双击在 1 倍与 2.5 倍间切换；加载失败显示“图片已损坏”。 */
@Composable
private fun ZoomableImage(model: Any, onZoomChanged: (Boolean) -> Unit) {
    var scale by remember(model) { mutableStateOf(1f) }
    var offset by remember(model) { mutableStateOf(Offset.Zero) }
    var box by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var failed by remember(model) { mutableStateOf(false) }
    fun clampOffset(o: Offset, s: Float): Offset {
        val maxX = box.width * (s - 1f) / 2f
        val maxY = box.height * (s - 1f) / 2f
        return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
    }
    Box(
        Modifier
            .fillMaxSize()
            .androidx_onSize { box = it }
            .pointerInput(model) {
                detectTapGestures(onDoubleTap = {
                    scale = if (scale > 1.01f) 1f else 2.5f
                    offset = Offset.Zero
                    onZoomChanged(scale > 1.01f)
                })
            }
            .pointerInput(model) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val multi = event.changes.size > 1
                        if (multi || scale > 1.01f) {
                            val z = event.calculateZoom()
                            val pan = event.calculatePan()
                            scale = (scale * z).coerceIn(1f, 5f)
                            offset = if (scale > 1.01f) clampOffset(offset + pan, scale) else Offset.Zero
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                            onZoomChanged(scale > 1.01f)
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (failed) {
            Text("图片已损坏", color = PickGray, fontSize = 14.sp)
        } else {
            AsyncImage(
                model = model, contentDescription = null,
                contentScale = ContentScale.Fit,
                onError = { failed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            )
        }
    }
}

private fun Modifier.androidx_onSize(onSize: (androidx.compose.ui.unit.IntSize) -> Unit): Modifier =
    this.onSizeChanged(onSize)

@Composable
private fun BottomBar(
    left: String,
    leftEnabled: Boolean,
    leftColor: Color,
    count: Int,
    onLeft: () -> Unit,
    onRight: () -> Unit
) {
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 官方 CompleteSelectView：数字变化时圆形数字“弹出”（ps_anim_modal_in）。
    val numberPop = rememberModalPop(trigger = count, active = count > 0)
    Row(
        Modifier
            .fillMaxWidth()
            .background(BarBg)
            .padding(bottom = bottom)
            .height(46.3.dp)
            .padding(horizontal = 15.3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            left, color = leftColor, fontSize = 14.sp, letterSpacing = (-0.65).sp,
            modifier = Modifier
                .clickable(
                    enabled = leftEnabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onLeft() }
                .padding(vertical = 12.dp)
        )
        if (count == 0) {
            Text("请选择", color = PickGray, fontSize = 14.sp, letterSpacing = (-0.65).sp)
        } else {
            Row(
                Modifier
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onRight() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.then(numberPop).size(17.7.dp).clip(CircleShape).background(PickOrange), contentAlignment = Alignment.Center) {
                    Text("$count", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(6.7.dp))
                Text("已完成", color = PickOrange, fontSize = 14.sp, letterSpacing = (-0.65).sp)
            }
        }
    }
}

/** 选择圈：未选 = 半透明黑底 + 白环；选中 = 绿底 + 白对勾。 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPickCircle(
    selected: Boolean,
    center: Offset,
    radius: Float
) {
    if (selected) {
        drawCircle(PickGreen, radius, center)
        val p = Path().apply {
            moveTo(center.x - radius * 0.45f, center.y + radius * 0.02f)
            lineTo(center.x - radius * 0.12f, center.y + radius * 0.36f)
            lineTo(center.x + radius * 0.48f, center.y - radius * 0.34f)
        }
        drawPath(p, Color.White, style = Stroke(radius * 0.17f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    } else {
        drawCircle(Color.Black.copy(alpha = 0.25f), radius, center)
        drawCircle(Color.White, radius - 0.65.dp.toPx(), center, style = Stroke(1.3.dp.toPx()))
    }
}

@Composable
private fun WhiteBackArrow() {
    Canvas(Modifier.size(17.dp, 15.dp)) {
        val s = 1.5.dp.toPx()
        val p = Path().apply {
            moveTo(size.width * 0.52f, 0.9.dp.toPx()); lineTo(0.9.dp.toPx(), size.height / 2f)
            lineTo(size.width * 0.52f, size.height - 0.9.dp.toPx())
            moveTo(0.9.dp.toPx(), size.height / 2f); lineTo(size.width - 0.9.dp.toPx(), size.height / 2f)
        }
        drawPath(p, Color.White, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/**
 * 全屏黑底对话框（相册 / 预览 / 标注共用）。
 * 关键：必须在 DialogProperties 里传 decorFitsSystemWindows = false —— Compose 的 Dialog 每次重组都会按这个属性
 * 重设窗口，只在 SideEffect 里手动设会被覆盖，窗口就留在状态栏下面，顶栏上方多出一截灰条。
 * 内容 lambda 收到状态栏高度 topInset，用来把顶栏内容推到状态栏下面。
 */
@Composable
internal fun FullScreenImageDialog(
    onDismiss: () -> Unit,
    content: @Composable (topInset: Dp) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        PickerWindowStyle()
        val view = LocalView.current
        val density = LocalDensity.current
        val ctx = LocalContext.current
        val statusPx = remember {
            val id = ctx.resources.getIdentifier("status_bar_height", "dimen", "android")
            if (id > 0) ctx.resources.getDimensionPixelSize(id) else 0
        }
        // 保险：个别系统上窗口仍然停在状态栏下面，这时不能再加状态栏高度，否则顶栏上方多出一截。
        var belowStatusBar by remember { mutableStateOf(false) }
        val insetTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val fallback = if (statusPx > 0) with(density) { statusPx.toDp() } else 29.7.dp
        val top = if (belowStatusBar) 0.dp else maxOf(insetTop, fallback)
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .onGloballyPositioned {
                    val loc = IntArray(2)
                    view.getLocationOnScreen(loc)
                    belowStatusBar = statusPx > 0 && loc[1] >= statusPx / 2
                }
        ) { content(top) }
    }
}

/** 让对话框铺满全屏、状态栏透明且图标为白色。 */
@Composable
private fun PickerWindowStyle() {
    val view = LocalView.current
    val animApplied = remember { booleanArrayOf(false) }
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        if (!animApplied[0]) {
            // 官方窗口动画：打开 0.5→1 放大 + 淡入，关闭 1→0.5 缩小 + 淡出，各 200ms 减速。
            window.setWindowAnimations(com.xiaobu.app.R.style.ImagePickerWindowAnim)
            animApplied[0] = true
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setDimAmount(0f)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 相册查询
// ---------------------------------------------------------------------------------------------

/** 读系统相册里的全部图片（新的在前）；没权限或出错返回空列表。 */
private suspend fun queryGalleryImages(context: Context): List<GalleryImage> = withContext(Dispatchers.IO) {
    val out = ArrayList<GalleryImage>()
    try {
        val proj = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT
        )
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj,
            "${MediaStore.Images.Media.SIZE} > 0", null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC, ${MediaStore.Images.Media._ID} DESC"
        )?.use { c ->
            val iId = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val iBucket = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
            val iName = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val iMime = c.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            val iW = c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val iH = c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            while (c.moveToNext()) {
                val id = c.getLong(iId)
                out.add(
                    GalleryImage(
                        id = id,
                        uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id),
                        bucketId = c.getLong(iBucket),
                        bucketName = c.getString(iName) ?: "其他",
                        mime = c.getString(iMime) ?: "image/*",
                        width = c.getInt(iW),
                        height = c.getInt(iH)
                    )
                )
            }
        }
    } catch (_: Exception) {
    }
    out
}
