package com.example.clearlife.features.sos

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.clearlife.ui.theme.ClearLifeTheme

class SosSupportActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tipoSfida = intent.getStringExtra("tipoSfida")

        if (tipoSfida == null) {
            finish()
            return
        }

        setContent {
            ClearLifeTheme {
                SosSupportScreen(
                    tipoSfida = tipoSfida,
                    onBackClick = { finish() }
                )
            }
        }
    }
}
