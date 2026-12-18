package com.xiaobu.app.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * 崩溃记录：未捕获异常的堆栈写到 filesDir/last_crash.txt，然后交给系统默认处理（照常闪退）。
 * 下次启动时弹出内容并可复制，方便把报错原样发出来定位问题。
 */
object CrashLog {
    private fun file(c: Context) = File(c.filesDir, "last_crash.txt")

    fun install(c: Context) {
        val app = c.applicationContext
        val old = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching {
                val sw = java.io.StringWriter()
                e.printStackTrace(java.io.PrintWriter(sw))
                file(app).writeText("thread=${t.name}\n$sw")
            }
            old?.uncaughtException(t, e)
        }
    }

    fun read(c: Context): String? =
        runCatching { file(c).takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() } }.getOrNull()

    fun clear(c: Context) {
        runCatching { file(c).delete() }
    }
}

/** 上次崩溃的堆栈弹窗（有记录才显示）。 */
@Composable
fun CrashReportDialog() {
    val ctx = LocalContext.current
    var text by remember { mutableStateOf(CrashLog.read(ctx)) }
    val t = text ?: return
    AlertDialog(
        onDismissRequest = { CrashLog.clear(ctx); text = null },
        title = { Text("上次运行崩溃了") },
        text = {
            Text(
                t.take(6000),
                fontSize = 11.sp,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("crash", t))
                android.widget.Toast.makeText(ctx, "已复制", android.widget.Toast.LENGTH_SHORT).show()
            }) { Text("复制") }
        },
        dismissButton = {
            TextButton(onClick = { CrashLog.clear(ctx); text = null }) { Text("关闭") }
        }
    )
}
