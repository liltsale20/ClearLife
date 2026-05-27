package com.example.clearlife.features.notifications

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.ViewModelProvider
import com.example.clearlife.R
import com.example.clearlife.features.social.FriendsViewModel

class NotificationsActivity : AppCompatActivity() {

    private lateinit var viewModel: FriendsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_notifications)

        viewModel = ViewModelProvider(this)[FriendsViewModel::class.java]

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        viewModel.controllaObiettivi()
        viewModel.ascoltaNotifiche()
        viewModel.ascoltaRichiesteRicevute()

        viewModel.errorMessage.observe(this) { errore ->
            Toast.makeText(this, errore, Toast.LENGTH_LONG).show()
        }

        findViewById<ComposeView>(R.id.composeNotifications).setContent {
            NotificationsScreen(
                viewModel = viewModel
            )
        }
    }
}