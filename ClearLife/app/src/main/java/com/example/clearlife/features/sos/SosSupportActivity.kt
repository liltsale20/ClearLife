package com.example.clearlife.features.sos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class SosSupportActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tipoSfida = intent.getStringExtra("tipoSfida")

        if (tipoSfida == null) {
            finish()
            return
        }

        setContent {
            SosSupportScreen(
                tipoSfida = tipoSfida,
                onBackClick = { finish() }
            )
        }
    }
}