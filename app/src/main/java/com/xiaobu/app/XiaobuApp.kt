package com.xiaobu.app

import android.app.Application
import com.xiaobu.app.data.Repo
import kotlinx.coroutines.launch

class XiaobuApp : Application() {
    lateinit var repo: Repo
        private set

    override fun onCreate() {
        super.onCreate()
        com.xiaobu.app.util.CrashLog.install(this)
        repo = Repo(this)
        // 本地自动备份：每天首次打开应用时在本机留一份（对照官方备份列表；失败不影响使用）。
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            runCatching { com.xiaobu.app.ui.settings.LocalBackups.autoBackupIfDue(repo) }
            runCatching { repo.purgeExpiredTrash() }
        }
    }
}

/** 全局取 Repo 的入口。 */
object App {
    lateinit var repo: Repo
        internal set
}
