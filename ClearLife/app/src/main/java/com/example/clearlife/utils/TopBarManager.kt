package com.example.clearlife.utils

import android.content.Intent
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.clearlife.R
import com.example.clearlife.data.repository.ChallengeRepository
import com.example.clearlife.features.notifications.NotificationsActivity
import com.example.clearlife.features.tutorial.TutorialActivity

object TopBarManager {

    private val challengeRepository = ChallengeRepository()

    /**
     * Inizializza la Toolbar comune per tutte le Activity che la includono.
     * Gestisce il comportamento della guida rapida, l'apertura delle notifiche
     * e l'ascolto real-time del badge notifiche non lette.
     */
    fun setupTopBar(activity: AppCompatActivity) {
        val btnInformativa = activity.findViewById<Button>(R.id.btnInformativa) ?: return
        val btnNotifiche = activity.findViewById<Button>(R.id.btnNotifiche) ?: return
        val txtBadgeNotifiche = activity.findViewById<TextView>(R.id.txtBadgeNotifiche)

        // 1. Gestione click bottone Informativa/Tutorial
        btnInformativa.setOnClickListener {
            AlertDialog.Builder(activity)
                .setTitle("Tutorial ClearLife")
                .setMessage("Vuoi iniziare il tutorial dell'app?")
                .setPositiveButton("Inizia") { _, _ ->
                    activity.startActivity(Intent(activity, TutorialActivity::class.java))
                }
                .setNegativeButton("Salta", null)
                .show()
        }

        // 2. Gestione click bottone Notifiche
        btnNotifiche.setOnClickListener {
            activity.startActivity(Intent(activity, NotificationsActivity::class.java))
        }

        // 3. Ascolto real-time delle notifiche non lette per gestire il badge in tutte le pagine
        challengeRepository.ascoltaNotificheNonLette { conteggio ->
            if (txtBadgeNotifiche != null) {
                if (conteggio > 0) {
                    txtBadgeNotifiche.visibility = View.VISIBLE
                    txtBadgeNotifiche.text = conteggio.toString()
                } else {
                    txtBadgeNotifiche.visibility = View.GONE
                }
            }
        }
    }
}