package com.example.clearlife.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ObiettiviRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val soglie = listOf(1, 3, 7, 14, 30, 60, 90, 180, 365)

    fun controllaObiettivi(
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")
        val uid = user.uid

        db.collection("users")
            .document(uid)
            .collection("challenges")
            .get()
            .addOnSuccessListener { snapshot ->

                snapshot.documents.forEach { doc ->
                    val tipoSfida = doc.id.lowercase()

                    val giorni = when (tipoSfida) {
                        "alcol" -> doc.getLong("giorniSobri")?.toInt() ?: 0
                        else -> doc.getLong("giorniPuliti")?.toInt() ?: 0
                    }

                    val soglieRaggiunte = soglie.filter { soglia ->
                        giorni >= soglia
                    }

                    soglieRaggiunte.forEach { soglia ->
                        val notificationId = "goal_${tipoSfida}_${soglia}"

                        val notifica = hashMapOf(
                            "id" to notificationId,
                            "type" to "goal",
                            "title" to "Obiettivo raggiunto!",
                            "message" to "Hai raggiunto $soglia giorni nella sfida $tipoSfida 💪",
                            "createdAt" to FieldValue.serverTimestamp()
                        )

                        db.collection("users")
                            .document(uid)
                            .collection("notifications")
                            .document(notificationId)
                            .set(notifica, SetOptions.merge())
                    }
                }
            }
            .addOnFailureListener {
                onError("Errore controllo obiettivi: ${it.message}")
            }
    }
}