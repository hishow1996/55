package com.xiaobu.app.ui.editor

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.xiaobu.app.R
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 相册里的一张图。 */
data class GalleryItem(val id: Long, val uri: Uri, val bucketId: Long, val bucketName: String)

private class GalleryAlbum(val bucketId: Long, val name: String, val items: List<GalleryItem>)

// 官方插图用的是 PictureSelector 3.x 默认深色样式（w0.smali：openGallery(图片)、不显示 GIF、不显示相机），
// 颜色 / 尺寸来自官方 4.3.3 的 ps_* 资源。
private val PsGrey = Color(0xFF393A3E)      // ps_color_grey：标题栏 / 底栏
private val PsWhite = Color.White
private val PsHint = Color(0xFF9B9B9B)      // ps_color_9b
private val PsGreen = Color(0xFF20C064)     // ps_color_20c064：完成按钮底
private val PsOrange = Color(0xFFFA632D)    // ps_color_fa632d：数字角标 / 选中点
private const val PsMaxSelect = 9           // PictureSelector 默认最多选 9 张
private val PsCameraTile = Color(0xFF999999)  // 官方“拍摄”格底色（同机截图实测）
private val PsCameraIcon = Color(0xFFC7C7C7)  // 官方“拍摄”格相机图标色
private const val ShotBucketId = -2L          // 本页拍的照片归到“Camera”相册

/** 把 uri 的图片原样拷到缓存目录，给图片编辑器当源文件；失败返回 null。 */
private fun copyUriToCache(context: android.content.Context, uri: Uri): File? = runCatching {
    val out = File(context.cacheDir, "edit_src_${System.nanoTime()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        out.outputStream().use { input.copyTo(it) }
    } ?: return null
    out.takeIf { it.length() > 0 }
}.getOrNull()

private fun readPermission(): String =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
    else Manifest.permission.READ_EXTERNAL_STORAGE

private fun queryGallery(context: android.content.Context): List<GalleryItem> {
    val out = ArrayList<GalleryItem>()
    val proj = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.BUCKET_ID,
        MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Images.Media.MIME_TYPE
    )
    runCatching {
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->
            val iId = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val iB = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
            val iN = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val iM = c.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            while (c.moveToNext()) {
                if (c.getString(iM) == "image/gif") continue // 官方 isGif(false)
                val id = c.getLong(iId)
                out.add(
                    GalleryItem(
                        id,
                        ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id),
                        c.getLong(iB),
                        c.getString(iN) ?: ""
                    )
                )
            }
        }
    }
    return out
}

/**
 * 官方“插入图片”的相册选择页（PictureSelector 默认深色样式）：
 * 48dp 标题栏（返回箭头 / 居中相册名 + 下拉箭头 / 右侧“取消”），4 列方格，右上角圆形勾选，
 * 底栏“预览”+ 右侧“请选择 / 完 成”，最多 9 张；点相册名弹出相册列表，点图片进大图预览。
 * 选中的图片按顺序通过 [onDone] 交给调用方；没有读取相册权限时调用 [onNoPermission]（由调用方退回系统选择器）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ImageGalleryDialog(
    onDismiss: () -> Unit,
    onDone: (List<Uri>) -> Unit,
    onNoPermission: () -> Unit
) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, readPermission()) == PackageManager.PERMISSION_GRANTED)
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) granted = true else onNoPermission()
    }
    LaunchedEffect(Unit) { if (!granted) permLauncher.launch(readPermission()) }
    if (!granted) return

    var all by remember { mutableStateOf<List<GalleryItem>?>(null) }
    LaunchedEffect(granted) { all = withContext(Dispatchers.IO) { queryGallery(context) } }
    val captured = remember { mutableStateListOf<GalleryItem>() } // 本页拍的照片（排在最前）

    val albums = remember(all, captured.toList()) {
        val list = captured.toList() + (all ?: emptyList())
        val byBucket = list.groupBy { it.bucketId }.map { (id, items) -> GalleryAlbum(id, items.first().bucketName, items) }
        listOf(GalleryAlbum(-1, "相机胶卷", list)) + byBucket.sortedByDescending { it.items.size }
    }
    var albumIdx by remember { mutableStateOf(0) }
    var showAlbums by remember { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<GalleryItem>() }
    var preview by remember { mutableStateOf<Pair<List<GalleryItem>, Int>?>(null) }
    val album = albums.getOrNull(albumIdx) ?: albums.first()

    // ---- 拍摄（官方相册第一格“拍摄”）：拍完的照片排在最前并自动选中 ----
    var shotUri by remember { mutableStateOf<Uri?>(null) }
    val shotLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val out = shotUri
        shotUri = null
        if (out == null) return@rememberLauncherForActivityResult
        if (ok) {
            val id = runCatching { ContentUris.parseId(out) }.getOrElse { -System.nanoTime() }
            val item = GalleryItem(id, out, ShotBucketId, "Camera")
            captured.add(0, item)
            if (selected.size < PsMaxSelect) selected.add(item)
        } else {
            runCatching { context.contentResolver.delete(out, null, null) }
        }
    }
    fun takePhoto() {
        val uri: Uri? = runCatching {
            if (Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/Camera")
                }
                context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            } else {
                val f = File(context.cacheDir, "shot_${System.currentTimeMillis()}.jpg")
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
            }
        }.getOrNull()
        if (uri == null) {
            Toast.makeText(context, "无法启动相机", Toast.LENGTH_SHORT).show()
            return
        }
        shotUri = uri
        runCatching { shotLauncher.launch(uri) }.onFailure {
            shotUri = null
            Toast.makeText(context, "无法启动相机", Toast.LENGTH_SHORT).show()
        }
    }

    // ---- 预览页“编辑”：图片编辑器（涂鸦 / 文字 / 马赛克 / 裁剪），完成后用编辑结果替换这张图 ----
    var editing by remember { mutableStateOf<GalleryItem?>(null) }
    var editSrc by remember { mutableStateOf<File?>(null) }
    LaunchedEffect(editing) {
        val cur = editing
        editSrc = if (cur == null) null else withContext(Dispatchers.IO) { copyUriToCache(context, cur.uri) }
        if (cur != null && editSrc == null) {
            Toast.makeText(context, "图片已损坏", Toast.LENGTH_SHORT).show()
            editing = null
        }
    }

    fun toggle(it: GalleryItem) {
        val at = selected.indexOfFirst { s -> s.id == it.id }
        if (at >= 0) selected.removeAt(at)
        else if (selected.size >= PsMaxSelect) {
            Toast.makeText(context, "你最多只能选择${PsMaxSelect}张照片", Toast.LENGTH_SHORT).show()
        } else selected.add(it)
    }

    Dialog(
        onDismissRequest = {
            if (editing != null) editing = null
            else if (preview != null) preview = null
            else if (showAlbums) showAlbums = false
            else onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Column(Modifier.fillMaxSize()) {
                // ---- 标题栏（ps_title_bar）----
                Box(Modifier.fillMaxWidth().background(PsGrey).statusBarsPadding().height(48.dp)) {
                    androidx.compose.foundation.Image(
                        painterResource(R.drawable.psel_back), null,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(width = 42.dp, height = 32.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null,
                                onClick = onDismiss
                            )
                    )
                    Row(
                        Modifier
                            .align(Alignment.Center)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null
                            ) { showAlbums = !showAlbums },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            album.name, color = PsWhite, fontSize = 18.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 108.dp)
                        )
                        androidx.compose.foundation.Image(
                            painterResource(R.drawable.psel_arrow), null,
                            modifier = Modifier.size(21.dp).rotate(if (showAlbums) 180f else 0f)
                        )
                    }
                    Text(
                        "取消", color = PsWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null,
                                onClick = onDismiss
                            )
                            .padding(horizontal = 15.dp, vertical = 5.dp)
                    )
                }
                // ---- 图片网格 ----
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    val items = album.items
                    if (all != null && items.isEmpty()) {
                        Text(
                            "你可以使用相机拍摄照片或视频", color = Color(0xFFAAB2BD), fontSize = 14.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // 官方第一格是灰色“拍摄”格（同机截图），点它打开相机
                        item(key = "camera_tile") { CameraTile(onClick = { takePhoto() }) }
                        itemsIndexed(items, key = { _, it -> it.id }) { index, it ->
                            val order = selected.indexOfFirst { s -> s.id == it.id }
                            val isSel = order >= 0
                            val full = !isSel && selected.size >= PsMaxSelect
                            Box(
                                Modifier
                                    .aspectRatio(1f)
                                    .clickable { preview = items to index }
                            ) {
                                AsyncImage(
                                    model = it.uri, contentDescription = null,
                                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                                )
                                // 选中盖 ps_color_80、满 9 张后未选的盖 ps_color_half_white，平时盖 ps_color_20。
                                Box(
                                    Modifier.fillMaxSize().background(
                                        if (isSel) Color(0x80000000) else if (full) Color(0x99FFFFFF) else Color(0x20000000)
                                    )
                                )
                                Box(
                                    Modifier
                                        .align(Alignment.TopEnd)
                                        .size(45.dp)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() }, indication = null
                                        ) { toggle(it) },
                                    contentAlignment = Alignment.TopEnd
                                ) {
                                    androidx.compose.foundation.Image(
                                        painterResource(if (isSel) R.drawable.psel_check_on else R.drawable.psel_check_off),
                                        null, modifier = Modifier.padding(8.dp).size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                // ---- 底栏（ps_bottom_nav_bar + CompleteSelectView）----
                GalleryBottomBar(
                    selectedCount = selected.size,
                    onPreview = { if (selected.isNotEmpty()) preview = selected.toList() to 0 },
                    onDone = { onDone(selected.map { it.uri }) }
                )
            }
            // ---- 相册列表（ps_window_folder）----
            if (showAlbums) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color(0x80000000))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            showAlbums = false
                        }
                ) {
                    val maxH = (LocalConfiguration.current.screenHeightDp * 0.6f).dp
                    LazyColumn(
                        Modifier
                            .statusBarsPadding()
                            .padding(top = 48.dp)
                            .fillMaxWidth()
                            .heightIn(max = maxH)
                            .background(PsWhite, RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                    ) {
                        items(albums.size) { i ->
                            val a = albums[i]
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { albumIdx = i; showAlbums = false }
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(50.dp)) {
                                    AsyncImage(
                                        model = a.items.firstOrNull()?.uri, contentDescription = null,
                                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                                    )
                                    if (i == albumIdx) {
                                        Box(
                                            Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(12.dp)
                                                .background(PsOrange, CircleShape)
                                        )
                                    }
                                }
                                Text(
                                    "${a.name} (${a.items.size})", fontSize = 16.sp, color = Color(0xFF4D4D4D),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(start = 10.dp, top = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
            // ---- 大图预览（ps_fragment_preview）----
            preview?.let { (list, start) ->
                GalleryPreview(
                    list = list, start = start, selected = selected,
                    onToggle = { toggle(it) },
                    onBack = { preview = null },
                    onEdit = { editing = it },
                    onDone = { onDone(selected.map { it.uri }) }
                )
            }
            // ---- 图片编辑器（官方：预览页点“编辑”进入）----
            val src = editSrc
            val cur = editing
            if (cur != null && src != null) {
                ImageAnnotationEditor(
                    sourceFile = src,
                    onCancel = { editing = null },
                    onDone = { out ->
                        val replaced = GalleryItem(-System.nanoTime(), Uri.fromFile(out), cur.bucketId, cur.bucketName)
                        val at = selected.indexOfFirst { it.id == cur.id }
                        if (at >= 0) selected[at] = replaced
                        else if (selected.size < PsMaxSelect) selected.add(replaced)
                        preview?.let { (list, _) ->
                            val newList = list.map { if (it.id == cur.id) replaced else it }
                            preview = newList to newList.indexOfFirst { it.id == replaced.id }.coerceAtLeast(0)
                        }
                        editing = null
                    }
                )
            }
        }
    }
}

@Composable
private fun GalleryBottomBar(selectedCount: Int, onPreview: () -> Unit, onDone: () -> Unit) {
    Box(Modifier.fillMaxWidth().background(PsGrey).navigationBarsPadding().height(45.dp)) {
        Text(
            if (selectedCount > 0) "预览($selectedCount)" else "预览",
            color = if (selectedCount > 0) PsOrange else PsHint, fontSize = 14.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clickable(enabled = selectedCount > 0, interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    onPreview()
                }
                .padding(horizontal = 15.dp, vertical = 10.dp)
        )
        CompleteSelectView(selectedCount, onDone, Modifier.align(Alignment.CenterEnd).padding(end = 15.dp))
    }
}

/**
 * 右下角“请选择 / [n] 已完成”。官方同机截图：没选时灰色“请选择”；选中后是橙色数字角标 + 橙色“已完成”，
 * 没有绿色按钮底（旧版画了绿底“完 成”）。
 */
@Composable
private fun CompleteSelectView(count: Int, onDone: () -> Unit, modifier: Modifier = Modifier) {
    if (count == 0) {
        Text("请选择", color = PsHint, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = modifier)
    } else {
        Row(
            modifier
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDone)
                .padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(16.dp).background(PsOrange, CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("$count", color = PsWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
            Spacer(Modifier.width(5.dp))
            Text("已完成", color = PsOrange, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/** 相册第一格“拍摄”：灰底 + 浅灰相机图标 + 白色“拍摄”（尺寸 / 颜色量自官方截图）。 */
@Composable
private fun CameraTile(onClick: () -> Unit) {
    Box(
        Modifier
            .aspectRatio(1f)
            .background(PsCameraTile)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(34.dp, 30.dp)) {
                val w = size.width
                val h = size.height
                // 机身 + 顶部凸起
                drawRoundRect(PsCameraIcon, Offset(0f, h * 0.15f), Size(w, h * 0.85f), CornerRadius(5.dp.toPx()))
                drawRoundRect(PsCameraIcon, Offset(w * 0.30f, 0f), Size(w * 0.40f, h * 0.30f), CornerRadius(3.dp.toPx()))
                // 镜头：底色圆环
                drawCircle(PsCameraTile, radius = h * 0.27f, center = Offset(w / 2f, h * 0.58f), style = Stroke(2.5.dp.toPx()))
                drawCircle(PsCameraTile, radius = h * 0.10f, center = Offset(w / 2f, h * 0.58f))
            }
            Spacer(Modifier.height(10.dp))
            Text("拍摄", color = PsWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GalleryPreview(
    list: List<GalleryItem>,
    start: Int,
    selected: SnapshotStateList<GalleryItem>,
    onToggle: (GalleryItem) -> Unit,
    onBack: () -> Unit,
    onEdit: (GalleryItem) -> Unit,
    onDone: () -> Unit
) {
    val pager = rememberPagerState(initialPage = start.coerceIn(0, (list.size - 1).coerceAtLeast(0))) { list.size }
    val cur = list.getOrNull(pager.currentPage)
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            AsyncImage(
                model = list[page].uri, contentDescription = null,
                contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()
            )
        }
        // 顶栏：返回 / “当前/总数” / 勾选圆
        Box(Modifier.fillMaxWidth().background(PsGrey).statusBarsPadding().height(48.dp)) {
            androidx.compose.foundation.Image(
                painterResource(R.drawable.psel_back), null,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(width = 42.dp, height = 32.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onBack)
            )
            Text(
                "${pager.currentPage + 1}/${list.size}", color = PsWhite, fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Center)
            )
            if (cur != null) {
                val isSel = selected.any { it.id == cur.id }
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .size(48.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            onToggle(cur)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painterResource(if (isSel) R.drawable.psel_check_on else R.drawable.psel_check_off),
                        null, modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        // 底部：官方预览页底栏只有“编辑”（左）和“[n] 已完成”（右），没有已选缩略图条
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(PsGrey)
                .navigationBarsPadding()
                .height(45.dp)
        ) {
            Text(
                "编辑", color = PsWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        cur?.let(onEdit)
                    }
                    .padding(horizontal = 15.dp, vertical = 10.dp)
            )
            CompleteSelectView(
                if (selected.isEmpty()) 0 else selected.size, onDone,
                Modifier.align(Alignment.CenterEnd).padding(end = 15.dp)
            )
        }
    }
}
