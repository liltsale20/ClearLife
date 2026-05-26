package com.example.clearlife.features.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.compose.ui.platform.ComposeView
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import com.example.clearlife.features.challenges.screens.MedaglieObiettivi
import com.example.clearlife.features.social.FriendsViewModel
import com.example.clearlife.features.social.FriendsActivity
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.features.stats.StatisticsActivity
import com.example.clearlife.features.notifications.NotificationsActivity
import com.example.clearlife.features.tutorial.TutorialActivity
import com.example.clearlife.features.settings.AccountSettingsActivity
import com.example.clearlife.MainActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.clearlife.R

class ProfileActivity : AppCompatActivity() {

    private lateinit var viewModel: ProfileViewModel
    private lateinit var viewModelPerMedaglie : FriendsViewModel
    private lateinit var credentialManager: CredentialManager

    private lateinit var btnImpostazioniAccount: CardView
    private lateinit var btnTrasformaAccount: CardView
    private lateinit var btnLogout: CardView
    private lateinit var btnEliminaAccount: CardView

    private lateinit var txtNomeProfilo: TextView
    private lateinit var txtEmailProfilo: TextView
    private lateinit var txtCittaProfilo: TextView
    private lateinit var txtObiettivoProfilo: TextView
    private lateinit var btnInformativa: Button
    private lateinit var btnNotifiche: Button
    private lateinit var bottomNavHome: BottomNavigationView

    private lateinit var btnTemaApp: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Qui crei il ViewModel, crei il CredentialManager, e carichi l’XML.

        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        credentialManager = CredentialManager.create(this)

        viewModelPerMedaglie = ViewModelProvider(this)[FriendsViewModel::class.java]
        viewModelPerMedaglie.ascoltaNotifiche()


        setContentView(R.layout.activity_profile)

        val composeMedaglie = findViewById<ComposeView>(R.id.composeMedaglieObiettivi)

        viewModelPerMedaglie.notifiche.observe(this) { notifiche ->
            composeMedaglie.setContent {
                MedaglieObiettivi(
                    notifiche = notifiche
                )
            }
        }

        //Poi colleghi le variabili agli elementi XML:

        btnImpostazioniAccount = findViewById(R.id.btnImpostazioniAccount)
        btnTrasformaAccount = findViewById(R.id.btnTrasformaAccount)
        btnLogout = findViewById(R.id.btnLogout)
        btnEliminaAccount = findViewById(R.id.btnEliminaAccount)

        txtNomeProfilo = findViewById(R.id.txtNomeProfilo)
        txtEmailProfilo = findViewById(R.id.txtEmailProfilo)
        txtCittaProfilo = findViewById(R.id.txtCittaProfilo)
        txtObiettivoProfilo = findViewById(R.id.txtObiettivoProfilo)

        btnInformativa = findViewById(R.id.btnInformativa)
        btnNotifiche = findViewById(R.id.btnNotifiche)

        bottomNavHome = findViewById(R.id.bottomNavHome)
        bottomNavHome.itemIconTintList = null

        btnTemaApp = findViewById(R.id.btnTemaApp)

        setupToolbar()
        setupBottomNavigation()

        /*

                Poi chiami:

                osservaViewModel()

                Questa è una delle parti più importanti.

                Serve per dire:

                ProfileActivity resta in ascolto del ViewModel.
                Quando il ViewModel cambia qualcosa, aggiorno la schermata.


         */

        osservaViewModel()

        btnImpostazioniAccount.setOnClickListener {
            startActivity(Intent(this, AccountSettingsActivity::class.java))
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

    /*
            Quando la schermata diventa visibile, dici al ViewModel:

            inizia ad ascoltare il profilo utente su Firestore
     */

    override fun onStart() {
        super.onStart()
        viewModel.ascoltaDatiProfiloRealtime()
    }

    /*

            Quando la schermata non è più visibile, dici:

            smetti di ascoltare Firestore
     */

    override fun onStop() {
        super.onStop()
        viewModel.fermaListenerProfilo()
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

                R.id.nav_amici -> { startActivity(Intent(this, FriendsActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_profilo -> {
                    true
                }

                else -> false
            }
        }
    }

    private fun osservaViewModel() {
        viewModel.profile.observe(this) { profile ->
            if (profile == null) {
                txtCittaProfilo.text = "Città non inserita"
                txtObiettivoProfilo.text = "Obiettivo non inserito"
                return@observe

                /*
                    return@observe serve a uscire solo dal blocco dell’observe,
                    non da tutta la funzione esterna.

                    Qui significa:

                    Se profile è null:
                        - imposto città e obiettivo
                        - esco da questo blocco observe
                        - non eseguo il codice sotto
                 */
            }

            if (profile.isGuest) {
                txtNomeProfilo.text = "Utente ospite"
                txtEmailProfilo.text = "Account temporaneo"

                btnImpostazioniAccount.visibility = View.GONE
                btnTrasformaAccount.visibility = View.VISIBLE
            } else {
                txtNomeProfilo.text =
                    profile.nomeCompleto.takeIf { it.isNotBlank() } ?: "Utente"

                txtEmailProfilo.text =
                    profile.email.takeIf { it.isNotBlank() } ?: "Email non disponibile"

                btnImpostazioniAccount.visibility = View.VISIBLE
                btnTrasformaAccount.visibility = View.GONE
            }

            txtCittaProfilo.text =
                profile.citta.takeIf { it.isNotBlank() } ?: "Città non inserita"

            txtObiettivoProfilo.text =
                profile.obiettivo.takeIf { it.isNotBlank() } ?: "Obiettivo non inserito"
        }

        viewModel.goToMain.observe(this) { shouldGo ->
            if (shouldGo) {
                goToMainActivity()
            }
        }

        /*

            QUESTO SUCCEDE SOLO IN ALCUNE OPERAZIONI

            Succede dopo:

                logout
                eliminazione account
                utente non autenticato
         */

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
            btnImpostazioniAccount.isEnabled = !loading
        }
    }

    /*

        Questo serve per evitare doppi click.

        Quando il ViewModel sta facendo operazioni Firebase, fa:

                _isLoading.value = true

        La Activity riceve loading = true, quindi disabilita i bottoni.

        Quando finisce:

                _isLoading.value = false

        I bottoni vengono riabilitati.
     */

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

        /*

            Questa riga prepara la richiesta di accesso Google.

            default_web_client_id è il Web Client ID generato da Firebase dentro i file values.xml.

            Serve a dire a Google:

            questa richiesta di accesso appartiene al progetto Firebase ClearLife

            Senza questo ID corretto, Google non sa per quale progetto deve generare il token.

         */

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        /*

            Qui stai dicendo:

            Credential Manager, voglio una credenziale Google.

            Credential Manager è il sistema Android moderno che gestisce il recupero delle credenziali.

            Quindi non stai ancora facendo login Firebase.

            Stai solo preparando una richiesta per ottenere un account Google/token Google.

          */

        //IN QUESTO CASO OCCORRE UTILIZZARE UNA COUROTINE

        /*

            Serve perché questa funzione:

            credentialManager.getCredential(...)

            è una funzione sospesa.

            Cioè non restituisce il risultato immediatamente.

            Deve:

            aprire la schermata Google
            aspettare che l’utente scelga un account
            ottenere il token
            ritornare il risultato

            Questa operazione può richiedere tempo.

            In Kotlin, le funzioni che possono “aspettare” senza bloccare l’app si chiamano suspend function.

            getCredential() va chiamata dentro una coroutine.


            COSA SUCCEDE DAVVERO

            Che cos’è una coroutine in parole semplici?

            Una coroutine è un modo per fare operazioni lente senza congelare l’interfaccia.

            Senza coroutine, una cosa lenta potrebbe bloccare la schermata:

            utente preme Google
            app si blocca
            UI congelata

            Con coroutine:

            utente preme Google
            parte la richiesta Google
            la UI resta viva
            quando Google risponde, il codice continua

            Quindi questa parte:

            lifecycleScope.launch {
                ...
            }

            significa:

            avvia questo lavoro asincrono legato al ciclo di vita della ProfileActivity


            lifecycleScope è una coroutine collegata alla Activity.

            Significa:

            se la ProfileActivity viene distrutta,
            anche la coroutine viene cancellata automaticamente

            Questo è più sicuro rispetto a lanciare un lavoro non controllato.
         */

        lifecycleScope.launch {
            try {

                /*

                        Android apre la schermata/account picker Google.

                        L’utente sceglie un account Google.

                        Se va bene, ottieni:

                        result

                        Dentro result c’è una credenziale.

                        Attenzione: questa non è ancora una credenziale Firebase.
                        È una credenziale Google.
                 */
                val result = credentialManager.getCredential(
                    context = this@ProfileActivity,
                    request = request
                )

                val credential = result.credential //Prendo la credenziale dal risultato

                //POI CONTROLLO SIA DAVVERO UNA CREDENZIALE GOOGLE VALIDA

                if (
                    credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {

                    /*

                            Converto la credenziale in GoogleIdTokenCredential
                                val googleIdTokenCredential =
                                    GoogleIdTokenCredential.createFrom(credential.data)

                                Qui prendi i dati della credenziale e li trasformi in un oggetto specifico Google:

                                GoogleIdTokenCredential

                                Questo oggetto contiene il token Google.
                     */
                    val googleIdTokenCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)

                    /*

                            L’idToken è una stringa speciale generata da Google.

                            È come una prova firmata che dice:

                            questo utente ha scelto davvero questo account Google
                            questo account Google è valido
                            questa richiesta appartiene al tuo progetto

                            Firebase può usare questo token per creare una credenziale Firebase.
                     */

                    val idToken = googleIdTokenCredential.idToken

                    /*
                            Questa riga è fondamentale.

                                Trasforma il token Google in una credenziale Firebase:

                                Google ID token
                                ↓
                                Firebase AuthCredential

                                Questa credenziale può essere usata da Firebase Authentication.

                                Ma attenzione: qui ancora non hai collegato niente.

                                Hai solo creato la credenziale.
                     */

                    val firebaseCredential =
                        GoogleAuthProvider.getCredential(idToken, null)

                    /*

                            Qui la ProfileActivity finisce il suo lavoro.

                                Ha ottenuto la credenziale Google/Firebase e la passa al ViewModel.

                                Il ViewModel poi farà:

                                user.linkWithCredential(credential)

                                Questa è la parte che trasforma l’ospite.
                     */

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

        // Pulisce lo stack delle Activity e impedisce di tornare alla Home con Indietro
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
