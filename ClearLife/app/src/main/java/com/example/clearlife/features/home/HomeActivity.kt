package com.example.clearlife.features.home

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.clearlife.R
import com.example.clearlife.MainActivity
import com.example.clearlife.features.tutorial.TutorialActivity
import com.example.clearlife.features.notifications.NotificationsActivity
import com.example.clearlife.features.stats.StatisticsActivity
import com.example.clearlife.features.social.FriendsActivity
import com.example.clearlife.features.profile.ProfileActivity
import com.example.clearlife.features.challenges.ChallengeActivity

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
    private lateinit var txtBadgeNotifiche: TextView

    private lateinit var bottomNavHome: BottomNavigationView

    private lateinit var txtRisparmioTotale: TextView
    private lateinit var txtSfideAttive: TextView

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
        viewModel.ascoltaRiepilogoHome()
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
        txtBadgeNotifiche = findViewById(R.id.txtBadgeNotifiche)

        bottomNavHome = findViewById(R.id.bottomNavHome)
        bottomNavHome.itemIconTintList = null //SERVE PER FORZARE I COLORI DELLA NAVBAR

        txtRisparmioTotale = findViewById(R.id.txtRisparmioTotale)
        txtSfideAttive = findViewById(R.id.txtSfideAttive)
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
        bottomNavHome.selectedItemId = R.id.nav_home

        bottomNavHome.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    true
                }

                R.id.nav_statistiche -> { startActivity(Intent(this, StatisticsActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_amici -> { startActivity(Intent(this, FriendsActivity::class.java))
                    finish()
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

        viewModel.risparmioTotale.observe(this) { valore ->
            txtRisparmioTotale.text = "€ %.2f".format(valore)
        }

        viewModel.sfideAttive.observe(this) { valore ->
            txtSfideAttive.text = valore.toString()
        }

        viewModel.notificheNonLette.observe(this) { conteggio ->
            if (conteggio > 0) {
                txtBadgeNotifiche.visibility = android.view.View.VISIBLE
                txtBadgeNotifiche.text = conteggio.toString()
            } else {
                txtBadgeNotifiche.visibility = android.view.View.GONE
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