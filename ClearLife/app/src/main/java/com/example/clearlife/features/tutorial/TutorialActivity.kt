package com.example.clearlife.features.tutorial

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.clearlife.features.tutorial.TutorialScreen

class TutorialActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TutorialScreen(
                onFinish = {
                    finish()
                }
            )
        }
    }
}