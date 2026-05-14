package com.example.clearlife

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var viewModel: HomeViewModel

    private lateinit var txtBenvenuto: TextView
    private lateinit var txtEmailUtente: TextView

    private lateinit var btnSfidaFumo: Button
    private lateinit var btnSfidaAzzardo: Button
    private lateinit var btnSfidaMedia: Button
    private lateinit var btnSfidaAlcol: Button

    private lateinit var btnInformativa: Button
    private lateinit var btnNotifiche: Button

    private lateinit var bottomNavHome: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        setContentView(R.layout.activity_home)

        inizializzaView()
        osservaViewModel()
        setupToolbar()
        setupBottomNavigation()
        setupSfide()

        txtBenvenuto.text = "Bentornato!"

        viewModel.mostraDatiUtente()
        viewModel.creaProfiloSeNonEsiste()
    }

    private fun inizializzaView() {
        txtBenvenuto = findViewById(R.id.txtBenvenuto)
        txtEmailUtente = findViewById(R.id.txtEmailUtente)

        btnSfidaFumo = findViewById(R.id.btnSfidaFumo)
        btnSfidaAzzardo = findViewById(R.id.btnSfidaAzzardo)
        btnSfidaMedia = findViewById(R.id.btnSfidaMedia)
        btnSfidaAlcol = findViewById(R.id.btnSfidaAlcol)

        btnInformativa = findViewById(R.id.btnInformativa)
        btnNotifiche = findViewById(R.id.btnNotifiche)

        bottomNavHome = findViewById(R.id.bottomNavHome)
        bottomNavHome.itemIconTintList = null //SERVE PER FORZARE I COLORI DELLA NAVBAR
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
        bottomNavHome.selectedItemId = R.id.nav_home

        bottomNavHome.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    true
                }

                R.id.nav_statistiche -> {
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

    private fun setupSfide() {
        btnSfidaFumo.setOnClickListener {
            apriSfida("FUMO")
        }

        btnSfidaAzzardo.setOnClickListener {
            apriSfida("AZZARDO")
        }

        btnSfidaMedia.setOnClickListener {
            apriSfida("SOCIAL")
        }

        btnSfidaAlcol.setOnClickListener {
            apriSfida("ALCOL")
        }
    }

    private fun osservaViewModel() {
        viewModel.txtEmailUtente.observe(this) { testo ->
            txtEmailUtente.text = testo
        }

        viewModel.goToMain.observe(this) { shouldGo ->
            if (shouldGo) {
                goToMainActivity()
            }
        }

        viewModel.errorMessage.observe(this) { messaggio ->
            Toast.makeText(this, messaggio, Toast.LENGTH_LONG).show()
        }
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun apriSfida(tipoSfida: String) {
        val intent = Intent(this, ChallengeActivity::class.java)
        intent.putExtra("tipoSfida", tipoSfida)
        startActivity(intent)
    }
}