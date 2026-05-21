package com.example.clearlife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.clearlife.compose.Tutorial.TutorialScreen

class TutorialActivity : ComponentActivity() {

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