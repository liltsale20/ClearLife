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
import com.example.clearlife.features.notifications.NotificationsActivity
import com.example.clearlife.features.profile.ProfileActivity
import com.example.clearlife.features.stats.StatisticsActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.clearlife.features.social.FriendsScreen

class FriendsActivity : AppCompatActivity() {

    private val viewModel: FriendsViewModel by viewModels()

    private lateinit var btnInformativa: Button
    private lateinit var btnNotifiche: Button
    private lateinit var bottomNavHome: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_friends)

        btnInformativa = findViewById(R.id.btnInformativa)
        btnNotifiche = findViewById(R.id.btnNotifiche)
        bottomNavHome = findViewById(R.id.bottomNavHome)
        bottomNavHome.itemIconTintList = null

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
            FriendsScreen(viewModel = viewModel)
        }
    }

    private fun setupToolbar() {
        btnInformativa.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tutorial ClearLife")
                .setMessage("Vuoi iniziare il tutorial dell'app?")
                .setPositiveButton("Inizia") { _, _ ->
                    startActivity(Intent(this, TutorialActivity::class.java))
                }
                .setNegativeButton("Salta", null)
                .show()
        }

        btnNotifiche.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
    }

    private fun setupBottomNavigation() {
        bottomNavHome.selectedItemId = R.id.nav_amici

        bottomNavHome.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_statistiche -> {
                    startActivity(Intent(this, StatisticsActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_amici -> {
                    true
                }

                R.id.nav_profilo -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }

                else -> false
            }
        }
    }
}