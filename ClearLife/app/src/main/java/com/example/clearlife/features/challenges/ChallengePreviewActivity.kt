package com.example.clearlife.features.challenges

import com.example.clearlife.R

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ChallengePreviewActivity : AppCompatActivity() {

    private lateinit var titoloSfida: TextView
    private lateinit var testoMotivazione: TextView
    private lateinit var numeroVerde: TextView

    private lateinit var icona1: TextView
    private lateinit var icona2: TextView
    private lateinit var icona3: TextView

    private lateinit var obiettivo1: TextView
    private lateinit var obiettivo2: TextView
    private lateinit var obiettivo3: TextView

    private lateinit var descrizione1: TextView
    private lateinit var descrizione2: TextView
    private lateinit var descrizione3: TextView

    private lateinit var btnLoginPreview: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_challenge_preview)

        titoloSfida = findViewById(R.id.titoloSfida)
        testoMotivazione = findViewById(R.id.testoMotivazione)
        numeroVerde = findViewById(R.id.numeroVerde)

        icona1 = findViewById(R.id.icona1)
        icona2 = findViewById(R.id.icona2)
        icona3 = findViewById(R.id.icona3)

        obiettivo1 = findViewById(R.id.obiettivo1)
        obiettivo2 = findViewById(R.id.obiettivo2)
        obiettivo3 = findViewById(R.id.obiettivo3)

        descrizione1 = findViewById(R.id.descrizione1)
        descrizione2 = findViewById(R.id.descrizione2)
        descrizione3 = findViewById(R.id.descrizione3)

        btnLoginPreview = findViewById(R.id.btnLoginPreview)

        val nomeSfida = intent.getStringExtra("nomeSfida")

        if (nomeSfida == null) {
            finish()
            return
        }

        titoloSfida.text = nomeSfida
        numeroVerde.visibility = View.GONE

        when (nomeSfida) {
            "Fumo" -> {
                mostraDatiFumo()
                impostaNumeroTelefono("800554088")
            }

            "Azzardo" -> {
                mostraDatiAzzardo()
                impostaNumeroTelefono("800558822")
            }

            "Social Media" -> {
                mostraDatiSocialMedia()
                numeroVerde.visibility = View.GONE
            }

            "Alcol" -> {
                mostraDatiAlcol()
                impostaNumeroTelefono("800632000")
            }

            else -> {
                finish()
            }
        }

        btnLoginPreview.setOnClickListener {
            finish()
        }
    }

    private fun impostaNumeroTelefono(numero: String) {
        numeroVerde.text = "📞 Numero verde: $numero\nTocca per chiamare"
        numeroVerde.visibility = View.VISIBLE

        numeroVerde.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero"))
            startActivity(intent)
        }
    }

    private fun mostraDatiFumo() {
        testoMotivazione.text =
            "Ogni sigaretta evitata è un passo verso un corpo più libero e una mente più forte."

        icona1.text = "💰"
        obiettivo1.text = "Controllo del denaro"
        descrizione1.text =
            "Riduci le tue spese."

        icona2.text = "🫁"
        obiettivo2.text = "Respirazione migliore"
        descrizione2.text =
            "I polmoni iniziano gradualmente a lavorare meglio e ti senti meno affaticato."

        icona3.text = "⚡"
        obiettivo3.text = "Più energia"
        descrizione3.text =
            "Il corpo riceve più ossigeno e affronta meglio le attività quotidiane."
    }

    private fun mostraDatiAzzardo() {
        testoMotivazione.text =
            "Riprendere il controllo significa scegliere il tuo futuro invece di lasciarlo al caso."

        icona1.text = "💰"
        obiettivo1.text = "Controllo del denaro"
        descrizione1.text =
            "Riduci le perdite e impari a gestire meglio le tue spese."

        icona2.text = "🧘"
        obiettivo2.text = "Meno stress"
        descrizione2.text =
            "La mente si libera dall’ansia legata a puntate, perdite e rincorse."

        icona3.text = "🧠"
        obiettivo3.text = "Decisioni più lucide"
        descrizione3.text =
            "Impari a fermarti prima dell’impulso e a scegliere con più consapevolezza."
    }

    private fun mostraDatiSocialMedia() {
        testoMotivazione.text =
            "Meno tempo online significa più spazio per vivere davvero ciò che hai davanti."

        icona1.text = "🎯"
        obiettivo1.text = "Più concentrazione"
        descrizione1.text =
            "Riduci le distrazioni e riesci a dedicarti meglio a studio, lavoro e obiettivi."

        icona2.text = "💪"
        obiettivo2.text = "Migliore autostima"
        descrizione2.text =
            "Diminuisce il confronto continuo con gli altri e cresce l’attenzione su te stesso."

        icona3.text = "⏳"
        obiettivo3.text = "Più tempo libero"
        descrizione3.text =
            "Recuperi ore preziose da usare per passioni, relazioni e benessere personale."
    }

    private fun mostraDatiAlcol() {
        testoMotivazione.text =
            "Ogni scelta lucida rafforza il tuo corpo, la tua mente e il tuo percorso."

        icona1.text = "💡"
        obiettivo1.text = "Maggiore lucidità"
        descrizione1.text =
            "La mente diventa più chiara e riesci a prendere decisioni migliori."

        icona2.text = "🌙"
        obiettivo2.text = "Sonno più regolare"
        descrizione2.text =
            "Il riposo migliora e il corpo recupera energie in modo più naturale."

        icona3.text = "❤️"
        obiettivo3.text = "Migliore salute fisica"
        descrizione3.text =
            "Riduci il carico sul corpo e favorisci un benessere generale più stabile."
    }
}