package com.example.clearlife.utils

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.clearlife.R
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.features.profile.ProfileActivity
import com.example.clearlife.features.social.FriendsActivity
import com.example.clearlife.features.stats.StatisticsActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

object BottomNavManager {

    /**
     * Inizializza la Bottom Navigation Bar comune per tutte le Activity principali.
     * Gestisce la selezione dell'elemento attivo e il cambio di Activity.
     *
     * @param activity L'activity corrente.
     * @param selectedItemId L'ID dell'elemento da selezionare (es. R.id.nav_home).
     */
    fun setupBottomNavigation(activity: AppCompatActivity, selectedItemId: Int) {
        val bottomNav = activity.findViewById<BottomNavigationView>(R.id.bottomNavHome) ?: return
        
        // Rimuove il tint predefinito per mostrare le icone originali (se necessario)
        bottomNav.itemIconTintList = null
        
        // Imposta l'elemento selezionato
        bottomNav.selectedItemId = selectedItemId

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

            val intent = when (item.itemId) {
                R.id.nav_home -> Intent(activity, HomeActivity::class.java)
                R.id.nav_statistiche -> Intent(activity, StatisticsActivity::class.java)
                R.id.nav_amici -> Intent(activity, FriendsActivity::class.java)
                R.id.nav_profilo -> Intent(activity, ProfileActivity::class.java)
                else -> null
            }

            intent?.let {
                // Aggiungiamo i flag per evitare di creare molteplici istanze delle attività se possibile
                // o per pulire lo stack se torniamo alla home.
                it.flags = Intent.FLAG_ACTIVITY_NO_ANIMATION
                activity.startActivity(it)
                activity.finish()
                activity.overridePendingTransition(0, 0)
                true
            } ?: false
        }
    }
}
