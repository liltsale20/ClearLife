package com.example.clearlife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.clearlife.compose.SosSupportScreen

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