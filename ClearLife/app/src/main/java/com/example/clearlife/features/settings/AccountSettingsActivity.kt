package com.example.clearlife.features.settings

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.clearlife.R

class AccountSettingsActivity : AppCompatActivity() {

    private lateinit var viewModel: AccountSettingsViewModel

    private lateinit var edtCitta: EditText
    private lateinit var edtDataNascita: EditText
    private lateinit var edtGenere: EditText
    private lateinit var edtObiettivo: EditText
    private lateinit var edtSfidaPrincipale: EditText
    private lateinit var edtTelefono: EditText
    private lateinit var edtBio: EditText

    private lateinit var btnSalva: Button
    private lateinit var btnChiudi: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[AccountSettingsViewModel::class.java]

        setContentView(R.layout.activity_account_settings)

        edtCitta = findViewById(R.id.edtCitta)
        edtDataNascita = findViewById(R.id.edtDataNascita)
        edtGenere = findViewById(R.id.edtGenere)
        edtObiettivo = findViewById(R.id.edtObiettivo)
        edtSfidaPrincipale = findViewById(R.id.edtSfidaPrincipale)
        edtTelefono = findViewById(R.id.edtTelefono)
        edtBio = findViewById(R.id.edtBio)

        btnSalva = findViewById(R.id.btnSalva)
        btnChiudi = findViewById(R.id.btnChiudi)

        osservaViewModel()

        viewModel.caricaDatiEsistenti()

        btnSalva.setOnClickListener {
            viewModel.salvaDati(
                citta = edtCitta.text.toString(),
                dataNascita = edtDataNascita.text.toString(),
                genere = edtGenere.text.toString(),
                obiettivo = edtObiettivo.text.toString(),
                sfidaPrincipale = edtSfidaPrincipale.text.toString(),
                telefono = edtTelefono.text.toString(),
                bio = edtBio.text.toString()
            )
        }

        btnChiudi.setOnClickListener {
            finish()
        }
    }

    private fun osservaViewModel() {
        viewModel.profile.observe(this) { profile ->
            if (profile != null) {
                edtCitta.setText(profile.citta)
                edtDataNascita.setText(profile.dataNascita)
                edtGenere.setText(profile.genere)
                edtObiettivo.setText(profile.obiettivo)
                edtSfidaPrincipale.setText(profile.sfidaPrincipale)
                edtTelefono.setText(profile.telefono)
                edtBio.setText(profile.bio)
            }
        }

        viewModel.toastMessage.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }

        viewModel.goBack.observe(this) { shouldGoBack ->
            if (shouldGoBack) {
                finish()
            }
        }

        viewModel.isLoading.observe(this) { loading ->
            btnSalva.isEnabled = !loading
            btnChiudi.isEnabled = !loading
        }
    }
}
