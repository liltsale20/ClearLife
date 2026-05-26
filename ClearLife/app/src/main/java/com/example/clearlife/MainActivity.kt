package com.example.clearlife

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.clearlife.features.challenges.ChallengePreviewActivity
import com.example.clearlife.features.home.HomeActivity
import com.firebase.ui.auth.AuthUI

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel //QUA RICHIAMA L'ISTANZA DEL VIEWMODEL DEL MAIN

    private lateinit var btnAccount: Button
    private lateinit var btnGuest: Button
    private lateinit var btnFumo: Button
    private lateinit var btnAzzardo: Button
    private lateinit var btnMedia: Button
    private lateinit var btnAlcol: Button

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            goToHomeActivity()
        } else {
            viewModel.abilitaBottoni()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setContentView(R.layout.activity_main)

        btnAccount = findViewById(R.id.btnAccount)
        btnGuest = findViewById(R.id.btnGuest)

        osservaViewModel()

        viewModel.controllaUtenteAutenticato()

        btnAccount.setOnClickListener {
            viewModel.disabilitaBottoni()
            openFirebaseUI()
        }

        btnGuest.setOnClickListener {
            viewModel.loginComeOspite()
        }

        /*

            Nella MainActivity, quando premi un bottone, mandi alla nuova Activity un’informazione:

                private fun apriPreviewSfida(nomeSfida: String) {
                    val intent = Intent(this, ChallengePreviewActivity::class.java)
                    intent.putExtra("nomeSfida", nomeSfida)
                    startActivity(intent)
                }

                Esempio:

                        btnFumo.setOnClickListener {
                            apriPreviewSfida("Fumo")
                        }

                        btnAzzardo.setOnClickListener {
                            apriPreviewSfida("Azzardo")
                        }

                        btnMedia.setOnClickListener {
                            apriPreviewSfida("Social Media")
                        }

                        btnAlcol.setOnClickListener {
                            apriPreviewSfida("Alcol")
                        }

                Quindi non apri 4 Activity diverse. Apri sempre questa:

                ChallengePreviewActivity

                Però le passi un valore diverso:

                        "Fumo"
                        "Azzardo"
                        "Social Media"
                        "Alcol"

                 Nella ChallengePreviewActivity, recuperi quel valore:

                    val nomeSfida = intent.getStringExtra("nomeSfida") ?: "Sfida"
         */

        btnFumo = findViewById(R.id.btnIniziaSfidaFumo)
        btnAzzardo = findViewById(R.id.btnIniziaSfidaAzzardo)
        btnMedia = findViewById(R.id.btnIniziaSfidaMedia)
        btnAlcol = findViewById(R.id.btnIniziaSfidaAlcol)

        btnFumo.setOnClickListener {
            apriPreviewSfida("Fumo")
        }

        btnAzzardo.setOnClickListener {
            apriPreviewSfida("Azzardo")
        }

        btnMedia.setOnClickListener {
            apriPreviewSfida("Social Media")
        }

        btnAlcol.setOnClickListener {
            apriPreviewSfida("Alcol")
        }
    }

    private fun osservaViewModel() {
        viewModel.goToHome.observe(this) { shouldGo ->
            if (shouldGo) {
                goToHomeActivity()
            }
        }
        //PRATICAMENTE IL VALORE CHE RICEVE DAL LIVE DATA VA A FINIRE DENTRO ShouldGo, QUINDI SE THIS = FALSE, ShouldGo = FLASE,
        // LO STESSO PER TRUE


        viewModel.buttonsEnabled.observe(this) { enabled ->
            btnAccount.isEnabled = enabled
            btnGuest.isEnabled = enabled
        }

        //PRATICAMENTE IL VALORE CHE RICEVE DAL LIVE DATA VA A FINIRE DENTRO ENABLE, QUINDI SE THIS = FALSE, ENABLE = FLASE,
        // LO STESSO PER TRUE

        viewModel.errorMessage.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun openFirebaseUI() {
        val providers = arrayListOf(
            AuthUI.IdpConfig.EmailBuilder().build(),
            AuthUI.IdpConfig.GoogleBuilder().build()
        )

        val signInIntent = AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setLogo(R.mipmap.ic_launcher)
            .setTheme(R.style.Theme_ClearLife)
            .build()

        signInLauncher.launch(signInIntent)
    }

    private fun goToHomeActivity() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun apriPreviewSfida(nomeSfida: String) {
        val intent = Intent(this, ChallengePreviewActivity::class.java)
        intent.putExtra("nomeSfida", nomeSfida)
        startActivity(intent)
    }
}