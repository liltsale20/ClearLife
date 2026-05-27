package com.example.clearlife.features.challenges

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import com.example.clearlife.R
import com.example.clearlife.features.challenges.screens.AlcolChallengeScreen
import com.example.clearlife.features.challenges.screens.AzzardoChallengeScreen
import com.example.clearlife.features.challenges.screens.FumoChallengeScreen
import com.example.clearlife.features.challenges.screens.SocialChallengeScreen
import com.example.clearlife.features.stats.StatisticsActivity
import com.example.clearlife.ui.theme.ClearLifeTheme
import com.example.clearlife.utils.BottomNavManager
import com.example.clearlife.utils.TopBarManager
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

        setupToolbar()
        setupBottomNavigation()

        viewModel.errorMessage.observe(this) { errore ->
            Toast.makeText(this, errore, Toast.LENGTH_LONG).show()
        }

        viewModel.impostaSfida(tipoSfida)

        //NON PIU UTILIZZATA
        //viewModel.creaSfida(tipoSfida)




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
            ClearLifeTheme {
                when (tipoSfida) {
                    "FUMO" -> FumoChallengeScreen(viewModel)
                    "AZZARDO" -> AzzardoChallengeScreen(viewModel)
                    "SOCIAL" -> SocialChallengeScreen(viewModel)
                    "ALCOL" -> AlcolChallengeScreen(viewModel)
                    else -> finish()
                }
            }
        }
    }

    private fun setupToolbar() {
        TopBarManager.setupTopBar(this)
    }

    private fun setupBottomNavigation() {
        BottomNavManager.setupBottomNavigation(this, 0) // Nessun elemento selezionato nella bottom nav per le sfide
    }
}