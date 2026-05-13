package com.example.clearlife

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class HomeActivity : AppCompatActivity() {

    private lateinit var viewModel: HomeViewModel

    private lateinit var btnAccount: Button
    private lateinit var txtBenvenuto: TextView
    private lateinit var txtEmailUtente: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        setContentView(R.layout.activity_home)

        btnAccount = findViewById(R.id.btnAccount)
        txtBenvenuto = findViewById(R.id.txtBenvenuto)
        txtEmailUtente = findViewById(R.id.txtEmailUtente)

        txtBenvenuto.text = "Bentornato!"

        osservaViewModel()

        viewModel.mostraDatiUtente()
        viewModel.creaProfiloSeNonEsiste()

        btnAccount.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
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

        // Pulisce lo stack delle Activity e impedisce di tornare alla Home con Indietro
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
