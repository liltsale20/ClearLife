package com.example.clearlife.features.stats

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
import com.example.clearlife.features.notifications.NotificationsActivity
import com.example.clearlife.features.profile.ProfileActivity
import com.example.clearlife.features.social.FriendsActivity
import com.example.clearlife.features.tutorial.TutorialActivity
import com.example.clearlife.utils.BottomNavManager
import com.example.clearlife.utils.TopBarManager
import com.example.clearlife.ui.theme.ClearLifeTheme
import com.google.android.material.bottomnavigation.BottomNavigationView

class StatisticsActivity : AppCompatActivity() {
    private val viewModel: StatisticsViewModel by viewModels()
    private lateinit var btnInformativa: Button
    private lateinit var btnNotifiche: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_statistics)

        btnInformativa = findViewById(R.id.btnInformativa)
        btnNotifiche = findViewById(R.id.btnNotifiche)

        setupToolbar()
        setupBottomNavigation()

        viewModel.errorMessage.observe(this) { errore ->
            Toast.makeText(this, errore, Toast.LENGTH_LONG).show()
        }

        viewModel.ascoltaStatisticheSfide()
        viewModel.ascoltaStoricoAlcol()
        viewModel.ascoltaStoricoFumo()
        viewModel.ascoltaStoricoAzzardo()
        viewModel.ascoltaStoricoSocial()

        val composeContainer = findViewById<ComposeView>(R.id.composeContainer)

        composeContainer.setContent {
            ClearLifeTheme {
                StatisticsScreen(viewModel = viewModel)
            }
        }
    }

    private fun setupToolbar() {
        TopBarManager.setupTopBar(this)
    }

    private fun setupBottomNavigation() {
        BottomNavManager.setupBottomNavigation(this, R.id.nav_statistiche)
    }
}