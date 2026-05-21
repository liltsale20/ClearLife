package com.example.clearlife.bloccoApp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class BlockedAppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appName = intent.getStringExtra("appName") ?: "questa app"

        setContent {
            BlockedAppScreen(
                appName = appName
            )
        }
    }
}