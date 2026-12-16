package com.cpns.pematangantiu

import android.app.Application
import com.cpns.pematangantiu.data.db.AppDatabase
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.ui.theme.ThemeController

class PematanganApp : Application() {
    val repository: AttemptRepository by lazy {
        AttemptRepository(AppDatabase.get(this).attemptDao())
    }
    val themeController: ThemeController by lazy { ThemeController(this) }
}
