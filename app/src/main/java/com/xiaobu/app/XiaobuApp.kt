package com.xiaobu.app

import android.app.Application
import com.xiaobu.app.data.Repo

class XiaobuApp : Application() {
    lateinit var repo: Repo
        private set

    override fun onCreate() {
        super.onCreate()
        repo = Repo(this)
    }
}

/** 全局取 Repo 的入口。 */
object App {
    lateinit var repo: Repo
        internal set
}
