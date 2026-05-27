package com.example.clearlife.features.social

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import com.example.clearlife.R
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.features.tutorial.TutorialActivity
import com.example.clearlife.utils.BottomNavManager
import com.example.clearlife.utils.TopBarManager
import com.example.clearlife.features.stats.StatisticsActivity
import com.example.clearlife.ui.theme.ClearLifeTheme
import com.example.clearlife.features.notifications.NotificationsActivity
import com.example.clearlife.features.profile.ProfileActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.clearlife.features.social.FriendsScreen

class FriendsActivity : AppCompatActivity() {

    private val viewModel: FriendsViewModel by viewModels()

    private lateinit var btnInformativa: Button
    private lateinit var btnNotifiche: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_friends)

        btnInformativa = findViewById(R.id.btnInformativa)
        btnNotifiche = findViewById(R.id.btnNotifiche)

        setupToolbar()
        setupBottomNavigation()

        viewModel.errorMessage.observe(this) { errore ->
            Toast.makeText(this, errore, Toast.LENGTH_LONG).show()
        }

        viewModel.ascoltaRichiesteRicevute()
        viewModel.ascoltaNotifiche()
        viewModel.ascoltaAmici()
        viewModel.ascoltaClassificheAmici()

        val composeContainer = findViewById<ComposeView>(R.id.composeContainer)

        composeContainer.setContent {
            ClearLifeTheme {
                FriendsScreen(viewModel = viewModel)
            }
        }
    }

    private fun setupToolbar() {
        TopBarManager.setupTopBar(this)
    }

    private fun setupBottomNavigation() {
        BottomNavManager.setupBottomNavigation(this, R.id.nav_amici)
    }
}