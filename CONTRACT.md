# 小布 Android 工程 — 开发契约（三个并行开发组共用）

工程：`~/workspace/xiaobu/`，包名 `com.xiaobu.app`，Kotlin + Jetpack Compose，
minSdk 22 / targetSdk 34，应用名“小布”。**全部代码自己写，不复制幕布官方代码/图片/商标。**

## 已完成的基础层（不要改动这些文件，除非契约明确允许）
- `data/Entities.kt`：Doc / Node / DocVersion / DayStatus
- `data/Daos.kt`：DocDao / NodeDao / VersionDao / DayStatusDao
- `data/AppDatabase.kt`：Room 数据库 `xiaobu.db`
- `data/Repo.kt`：`Repo` 类（全部数据操作入口）
- `data/Prefs.kt`：`Prefs`（SharedPreferences + StateFlow）
- `data/Entities.kt` 中的 `newId()`
- `util/Json.kt`：`Json.nodesToJson / nodesFromJson`（节点快照序列化）
- `util/Files.kt`：`formatEditTime/formatDate`、`copyImageToPrivate`、
  `privateImageFile`、`shareFile`、`shareText`
- `ui/theme/Theme.kt`：`XiaobuTheme(appearance)`、`LocalPalette`、`XiaobuColors`
- `ui/nav/Nav.kt`：`Routes`、`NavActions`
- `MainActivity.kt`：NavHost（路由已接好，引用各屏函数签名）
- `XiaobuApp.kt`：`App.repo` 全局取 Repo
- `ui/widgets/`：DailyNoteWidget / Tiles / ReminderReceiver（C 组可改 Widget）
- `AndroidManifest.xml`、`res/`（图标、字符串、FileProvider、shortcuts、widget）

## 取数据的方式
```kotlin
val repo = App.repo                 // data.Repo
val prefs = repo.prefs              // data.Prefs
// Flow 订阅：val docs by repo.rootDocs().collectAsState(initial = emptyList())
// 写操作：rememberCoroutineScope().launch { repo.createDoc("标题") }
```

## Repo 主要 API（见 Repo.kt 全文）
- 文档：`docsIn(parentId): Flow<List<Doc>>`、`rootDocs()`、`trashDocs()`、`templates()`、
  `shortcutDocs()`、`recentDocs(limit)`、`getDoc(id)`、`createDoc(title, parentId, isFolder, isTemplate, isDailyNote)`、
  `updateDoc(doc)`、`touchDoc(doc)`、`trashDoc(doc)`、`restoreDoc(doc)`、`deleteForever(doc)`、
  `duplicateDoc(src, newTitle)`、`moveDoc(doc, newParentId)`、`setShortcut(doc, on)`、
  `setCover(doc, color)`、`setDocPassword(doc, password?)`、`checkDocPassword(doc, pw)`、
  `refreshDocStats(docId)`、`searchAll(q): List<Doc>`
- 节点：`nodesOf(docId): Flow<List<Node>>`、`nodesOfNow(docId)`、`addNode(docId, parentId, order, text)`、
  `updateNode(node)`、`deleteNode(node)`（含子树）、`duplicateNode(docId, node, newParentId, order)`
- 模板：`saveAsTemplate(src, name)`、`createFromTemplate(tpl, title?)`
- 版本：`saveVersion(doc)`、`restoreVersion(version)`、`versions.versionsOf(docId): Flow<List<DocVersion>>`
- 打卡：`todayKey()`、`getTodayStatus()`、`setTodayStatus(status, note)`、`statusesOfMonth("yyyy-MM")`
- 示例：`seedIfEmpty()`（MainActivity 首次启动时调用——已由主代理处理，各组不要重复调用）

## Doc / Node 关键字段
- Doc：`id, title, parentId(null=根）, isFolder, isTemplate, isTrash, trashedAt,
  coverColor(0=默认，否则ARGB), isShortcut, isEncrypted, passwordHash, createdAt, updatedAt,
  wordCount, nodeCount, lastNodeId, isDailyNote`
- Node：`id, docId, parentId(null=顶级）, order, text, desc, collapsed, isTodo, todoDone,
  remindAt, bold, italic, underline, strike, highlight, textColor(0=默认）, isTitle,
  imagePath(相对路径 images/xxx.jpg), tableJson, clozeHidden, tag, linkUrl, icon(emoji)`

## Prefs 关键项（StateFlow，collectAsState 读取）
`appearance(0跟随/1浅色/2深色)`、`fontSize(0小/1默认/2大)`、`lineSpacing(0/1/2)`、
`markdownEnabled`、`imageSize(0小图/1大图)`、`descStyle(0第一行/1全部)`、`vibrate`、
`todoSound`、`pushEnabled`、`rememberPosition`、`enterTopicMode(0点圆点/1点文字)`、
`todayStatus`、`hideWatermark`、`proUnlocked(恒 true，本地已解锁）`、
`appLockEnabled`、`appLockPasswordHash`、`installDate`、`lastDocId`、`firstLaunch`、
`toolbarOrder(CSV)`、`toolbarHidden(CSV)`。
对应 setter：`setAppearance/setFontSize/...`（见 Prefs.kt）。

## 自定义工具栏菜单 key（B 组编辑器与 C 组自定义页共用）
一级：`font(字体样式） desc(描述） image(图片） todo(待办） remind(日期提醒）
table(表格） cloze(挖空） quote(引用） tag(标签） link(链接） icon(主题图标）
delete(删除） copy(复制） undo(撤销） redo(重做）`
默认顺序即上面顺序。二级（点 font 展开）：`bold 粗体 / italic 斜体 / underline 下划线 /
strike 删除线 / highlight 荧光笔 / color 文字颜色 / title 标题`。

## 设计规范
- 白底（深色模式用 `LocalPalette.current` 的 bg/surface/text/hint/divider），
  标题黑 #1D1D1F、正文 #16181A、次要文字 #75757D、分隔线 #EBECEC、
  主紫 #5856D5（主按钮/链接/选中态）、危险红 #EF042A。
- 全部文案用中文；不要用官方 SFProText（系统字体）；图标用 Material Icons 或自己画，
  不要复制官方图片资源。
- 字体大小映射：fontSize 0/1/2 → 节点正文 14/16/18sp，文档标题 22/24/26sp。
  行间距：lineSpacing 0/1/2 → 1.0/1.25/1.5 倍。
- 图片显示：imageSize 0=小图（高 120dp）/1=大图（全宽，最高 320dp）。
- 图片加载用 Coil：`AsyncImage(model = privateImageFile(context, node.imagePath), ...)`，
  选图用 `rememberLauncherForActivityResult(ActivityResultContracts.GetContent())`，
  存图用 `copyImageToPrivate(context, uri)`。

## 硬约束
- minSdk 22：不要用 `java.time`（用 `SimpleDateFormat`/`Calendar`）；
  API 23+ 的能力（指纹、精确闹钟、桌面快捷方式 API 26）必须加版本判断；
  `POST_NOTIFICATIONS` 只在 API 33+ 申请。
- 不要新增任何 Gradle 依赖；不要联网；不要账号登录；不要调用 gradle（构建由主代理统一做）。
- 不要修改其他组的文件；不要修改基础层文件（除契约明确允许的 MainActivity 意图处理）。
- 每个文件都要完整可编译：import 齐全、无占位 TODO、无伪造的假实现。
- 遇到拿不准的细节，选最简单可用的实现，并在文件顶部用注释说明。
