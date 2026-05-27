package com.example.clearlife.features.notifications

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.clearlife.features.social.FriendsViewModel
import com.example.clearlife.features.notifications.NotificationsScreen

class NotificationsActivity : AppCompatActivity() {

    private val viewModel: FriendsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        viewModel.controllaObiettivi()
        viewModel.ascoltaNotifiche()
        viewModel.ascoltaRichiesteRicevute()

        viewModel.errorMessage.observe(this) { errore ->
            Toast.makeText(this, errore, Toast.LENGTH_LONG).show()
        }

        setContent {
            NotificationsScreen(
                viewModel = viewModel,
                onBackClick = {
                    finish()
                }
            )
        }
    }
}