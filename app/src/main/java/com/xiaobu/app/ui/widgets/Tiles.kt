package com.xiaobu.app.ui.widgets

import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.xiaobu.app.MainActivity

/** 快捷磁贴：新建文档 / 搜索 / 速记（API 24+）。 */
@RequiresApi(Build.VERSION_CODES.N)
class CreateDocTileService : TileService() {
    override fun onClick() {
        super.onClick()
        startActivityAndCollapse(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra("xiaobu_action", "create")
        )
    }
}

@RequiresApi(Build.VERSION_CODES.N)
class SearchTileService : TileService() {
    override fun onClick() {
        super.onClick()
        startActivityAndCollapse(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra("xiaobu_action", "search")
        )
    }
}

@RequiresApi(Build.VERSION_CODES.N)
class DailyNoteTileService : TileService() {
    override fun onClick() {
        super.onClick()
        startActivityAndCollapse(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra("xiaobu_action", "daily_note")
        )
    }
}
