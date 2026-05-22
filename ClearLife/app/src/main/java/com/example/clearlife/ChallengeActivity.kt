package com.example.clearlife

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import com.example.clearlife.compose.AlcolChallengeScreen
import com.example.clearlife.compose.AzzardoChallengeScreen
import com.example.clearlife.compose.FumoChallengeScreen
import com.example.clearlife.compose.SocialChallengeScreen
import com.google.android.material.bottomnavigation.BottomNavigationView

class ChallengeActivity : AppCompatActivity() {

    private val viewModel: ChallengeViewModel by viewModels()

    private lateinit var btnInformativa: Button
    private lateinit var btnNotifiche: Button

    private lateinit var bottomNavHome: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tipoSfida = intent.getStringExtra("tipoSfida")

        if (tipoSfida == null) {
            finish()
            return
        }

        setContentView(R.layout.activity_challenge)

        btnInformativa = findViewById(R.id.btnInformativa)
        btnNotifiche = findViewById(R.id.btnNotifiche)
        bottomNavHome = findViewById(R.id.bottomNavHome)
        bottomNavHome.itemIconTintList = null

        setupToolbar()
        setupBottomNavigation()

        viewModel.errorMessage.observe(this) { errore ->
            Toast.makeText(this, errore, Toast.LENGTH_LONG).show()
        }

        viewModel.impostaSfida(tipoSfida)
        viewModel.creaSfida(tipoSfida)


        // QUESTO IF FA PARTIRE L'ASCOLTO DELLA SFIDA ALCOL DEL VIEW MODEL
        //fa partire l’ascolto del documento Firebase

        //-------> ORA VAI SU VIEW MODEL
        if (tipoSfida == "ALCOL") {
            viewModel.ascoltaSfidaAlcol()
        }
        if (tipoSfida == "FUMO"){
            viewModel.ascoltaSfidaFumo()
        }
        if (tipoSfida=="SOCIAL")
        {
            viewModel.ascoltaSfidaSocial()
        }
        if (tipoSfida=="AZZARDO")
        {
            viewModel.ascoltaSfidaAzzardo()
        }

        val composeContainer = findViewById<ComposeView>(R.id.composeContainer)

        composeContainer.setContent {
            when (tipoSfida) {
                "FUMO" -> FumoChallengeScreen(viewModel)
                "AZZARDO" -> AzzardoChallengeScreen(viewModel)
                "SOCIAL" -> SocialChallengeScreen(viewModel)
                "ALCOL" -> AlcolChallengeScreen(viewModel)
                else -> finish()
            }
        }
    }

    private fun setupToolbar() {
        btnInformativa.setOnClickListener {
            // Vuoto per ora
        }

        btnNotifiche.setOnClickListener {
            // Vuoto per ora
        }
    }

    private fun setupBottomNavigation() {
        bottomNavHome.selectedItemId = R.id.nav_profilo

        bottomNavHome.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_statistiche -> { startActivity(Intent(this, StatisticsActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_amici -> {
                    true
                }

                R.id.nav_profilo -> { startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }

                else -> false
            }
        }
    }
}