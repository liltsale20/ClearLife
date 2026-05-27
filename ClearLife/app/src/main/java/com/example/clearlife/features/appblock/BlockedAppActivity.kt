package com.example.clearlife.features.appblock

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.clearlife.ui.theme.ClearLifeTheme

class BlockedAppActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appName = intent.getStringExtra("appName") ?: "questa app"

        setContent {
            ClearLifeTheme {
                BlockedAppScreen(
                    appName = appName
                )
            }
        }
    }
}