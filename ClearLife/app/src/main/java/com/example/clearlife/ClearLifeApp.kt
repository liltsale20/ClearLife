package com.example.clearlife

import android.app.Application
import com.example.clearlife.utils.ThemeManager

class ClearLifeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Applica il tema salvato all'avvio dell'applicazione
        ThemeManager.applySavedTheme(this)
    }
}
