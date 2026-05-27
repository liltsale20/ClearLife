package com.example.clearlife.features.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.cardview.widget.CardView
import androidx.compose.ui.platform.ComposeView
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.clearlife.MainActivity
import com.example.clearlife.R
import com.example.clearlife.features.challenges.screens.MedaglieObiettivi
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.features.social.FriendsActivity
import com.example.clearlife.features.social.FriendsViewModel
import com.example.clearlife.features.sos.NumeriVerdi
import com.example.clearlife.features.stats.StatisticsActivity
import com.example.clearlife.utils.BottomNavManager
import com.example.clearlife.utils.TopBarManager
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var viewModel: ProfileViewModel
    private lateinit var viewModelPerMedaglie: FriendsViewModel
    private lateinit var credentialManager: CredentialManager

    private lateinit var btnTrasformaAccount: CardView
    private lateinit var btnLogout: CardView

    private lateinit var btnNumeriVerdi: CardView
    private lateinit var btnEliminaAccount: CardView
    private lateinit var btnTemaApp: CardView
    private lateinit var btnCambiaFoto: View
    private lateinit var imgProfilo: ImageView
    private lateinit var txtEmojiProfilo: TextView

    private lateinit var txtNomeProfilo: TextView
    private lateinit var txtEmailProfilo: TextView

    private val selezionaFotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.caricaFotoProfilo(this, it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        viewModelPerMedaglie = ViewModelProvider(this)[FriendsViewModel::class.java]
        credentialManager = CredentialManager.create(this)

        setContentView(R.layout.activity_profile)

        val composeMedaglie = findViewById<ComposeView>(R.id.composeMedaglieObiettivi)

        viewModelPerMedaglie.ascoltaNotifiche()
        viewModelPerMedaglie.notifiche.observe(this) { notifiche ->
            composeMedaglie.setContent {
                MedaglieObiettivi(notifiche = notifiche)
            }
        }

        btnTrasformaAccount = findViewById(R.id.btnTrasformaAccount)
        btnLogout = findViewById(R.id.btnLogout)
        btnEliminaAccount = findViewById(R.id.btnEliminaAccount)
        btnTemaApp = findViewById(R.id.btnTemaApp)
        btnCambiaFoto = findViewById(R.id.btnCambiaFoto)
        imgProfilo = findViewById(R.id.imgProfilo)
        txtEmojiProfilo = findViewById(R.id.txtEmojiProfilo)
        btnNumeriVerdi = findViewById(R.id.btnNumeriVerdi)

        txtNomeProfilo = findViewById(R.id.txtNomeProfilo)
        txtEmailProfilo = findViewById(R.id.txtEmailProfilo)

        setupToolbar()
        setupBottomNavigation()
        osservaViewModel()

        btnCambiaFoto.setOnClickListener {
            selezionaFotoLauncher.launch("image/*")
        }

        btnNumeriVerdi.setOnClickListener {
            startActivity(Intent(this, NumeriVerdi::class.java))
        }

        btnTrasformaAccount.setOnClickListener {
            trasformaOspiteInAccount()
        }

        btnTemaApp.setOnClickListener {
            mostraDialogTema()
        }

        btnLogout.setOnClickListener {
            viewModel.logout(this)
        }

        btnEliminaAccount.setOnClickListener {
            confermaEliminazioneAccount()
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.ascoltaDatiProfiloRealtime()
    }

    override fun onStop() {
        super.onStop()
        viewModel.fermaListenerProfilo()
    }

    private fun setupToolbar() {
        TopBarManager.setupTopBar(this)
    }

    private fun setupBottomNavigation() {
        BottomNavManager.setupBottomNavigation(this, R.id.nav_profilo)
    }

    private fun osservaViewModel() {
        viewModel.profile.observe(this) { profile ->
            if (profile == null) {
                txtNomeProfilo.text = "Utente"
                txtEmailProfilo.text = "Email non disponibile"
                btnTrasformaAccount.visibility = View.GONE
                txtEmojiProfilo.visibility = View.VISIBLE
                imgProfilo.visibility = View.GONE
                return@observe
            }

            if (profile.fotoProfilo.isNotBlank()) {
                txtEmojiProfilo.visibility = View.GONE
                imgProfilo.visibility = View.VISIBLE
                imgProfilo.load(profile.fotoProfilo) {
                    crossfade(true)
                    transformations(CircleCropTransformation())
                }
            } else {
                txtEmojiProfilo.visibility = View.VISIBLE
                imgProfilo.visibility = View.GONE
            }

            if (profile.guest) {
                txtNomeProfilo.text = "Utente ospite"
                txtEmailProfilo.text = "Account temporaneo"
                btnTrasformaAccount.visibility = View.VISIBLE
            } else {
                txtNomeProfilo.text = profile.nomeCompleto.ifBlank { "Utente" }
                txtEmailProfilo.text = profile.email.ifBlank { "Email non disponibile" }
                btnTrasformaAccount.visibility = View.GONE
            }
        }

        viewModel.goToMain.observe(this) { shouldGo ->
            if (shouldGo) {
                goToMainActivity()
            }
        }

        viewModel.toastMessage.observe(this) { message ->
            if (message == "LOGOUT_OSPITE") {
                confermaLogoutOspite()
            } else {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.isLoading.observe(this) { loading ->
            btnLogout.isEnabled = !loading
            btnEliminaAccount.isEnabled = !loading
            btnTrasformaAccount.isEnabled = !loading
            btnTemaApp.isEnabled = !loading
            btnCambiaFoto.isEnabled = !loading
        }
    }

    private fun trasformaOspiteInAccount() {
        AlertDialog.Builder(this)
            .setTitle("Trasforma account")
            .setMessage("Scegli come trasformare il tuo account ospite.")
            .setPositiveButton("Email") { _, _ ->
                trasformaOspiteConEmail()
            }
            .setNegativeButton("Google") { _, _ ->
                trasformaOspiteConGoogle()
            }
            .setNeutralButton("Annulla", null)
            .show()
    }

    private fun trasformaOspiteConEmail() {
        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.setPadding(48, 20, 48, 0)

        val edtEmail = android.widget.EditText(this)
        edtEmail.hint = "Email"
        edtEmail.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

        val edtPassword = android.widget.EditText(this)
        edtPassword.hint = "Password"
        edtPassword.inputType =
            android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD

        layout.addView(edtEmail)
        layout.addView(edtPassword)

        AlertDialog.Builder(this)
            .setTitle("Crea account con Email")
            .setMessage("Inserisci email e password per trasformare l'account ospite.")
            .setView(layout)
            .setNegativeButton("Annulla", null)
            .setPositiveButton("Crea account") { _, _ ->
                val email = edtEmail.text.toString().trim()
                val password = edtPassword.text.toString().trim()

                if (email.isBlank() || password.length < 6) {
                    Toast.makeText(
                        this,
                        "Inserisci un'email valida e una password di almeno 6 caratteri",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setPositiveButton
                }

                viewModel.collegaEmailAllOspite(email, password)
            }
            .show()
    }

    private fun trasformaOspiteConGoogle() {
        val googleIdOption = GetSignInWithGoogleOption.Builder(
            getString(R.string.default_web_client_id)
        ).build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@ProfileActivity,
                    request = request
                )

                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)

                    val firebaseCredential =
                        GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

                    viewModel.collegaGoogleAllOspite(firebaseCredential)
                } else {
                    Toast.makeText(
                        this@ProfileActivity,
                        "Credenziale Google non valida",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (errore: GetCredentialException) {
                Toast.makeText(
                    this@ProfileActivity,
                    "Errore Google: ${errore::class.java.simpleName}\n${errore.message}",
                    Toast.LENGTH_LONG
                ).show()
            } catch (errore: Exception) {
                Toast.makeText(
                    this@ProfileActivity,
                    "Errore generico: ${errore::class.java.simpleName}\n${errore.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun confermaLogoutOspite() {
        AlertDialog.Builder(this)
            .setTitle("Uscire come ospite?")
            .setMessage(
                "Se esci come ospite perderai l'accesso a questo account temporaneo.\n\n" +
                        "Vuoi trasformarlo in un account definitivo prima di uscire?"
            )
            .setNegativeButton("Annulla", null)
            .setPositiveButton("Trasforma account") { _, _ ->
                trasformaOspiteInAccount()
            }
            .setNeutralButton("Esci comunque") { _, _ ->
                viewModel.eseguiLogout(this)
            }
            .show()
    }

    private fun confermaEliminazioneAccount() {
        AlertDialog.Builder(this)
            .setTitle("Eliminare account?")
            .setMessage("Sei sicuro di voler eliminare definitivamente il tuo account?")
            .setNegativeButton("Annulla", null)
            .setPositiveButton("Elimina") { _, _ ->
                viewModel.eliminaAccount(this)
            }
            .show()
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun mostraDialogTema() {
        val opzioni = arrayOf("Sistema", "Chiaro", "Scuro")

        AlertDialog.Builder(this)
            .setTitle("Scegli tema")
            .setItems(opzioni) { _, which ->
                when (which) {
                    0 -> AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    )

                    1 -> AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO
                    )

                    2 -> AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                    )
                }
            }
            .show()
    }
}