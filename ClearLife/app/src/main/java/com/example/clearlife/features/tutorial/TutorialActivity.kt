package com.example.clearlife.features.tutorial

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.clearlife.features.tutorial.TutorialScreen
import com.example.clearlife.ui.theme.ClearLifeTheme //è una funzione dentro theme.kt

class TutorialActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ClearLifeTheme {
                TutorialScreen(
                    onFinish = {
                        finish()
                    }
                )
            }
        }
    }
}