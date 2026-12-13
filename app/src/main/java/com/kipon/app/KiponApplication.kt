package com.kipon.app

import android.app.Application
import com.kipon.app.data.local.KiponDatabase
import com.kipon.app.data.local.KiponPreferences
import com.kipon.app.data.repository.KiponRepository

class KiponApplication : Application() {
    lateinit var repository: KiponRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = KiponDatabase.getInstance(this)
        val prefs = KiponPreferences(this)
        repository = KiponRepository(db.kiponDao(), prefs)
    }
}
