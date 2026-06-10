package com.example.clearlife

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirebaseConnectionTest {

    @Test
    fun verificaInizializzazioneFirebase() {
        // Otteniamo il contesto dell'app
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext

        // Verifica che Firebase sia inizializzato (l'SDK lo fa automaticamente all'avvio)
        val app = FirebaseApp.getInstance()
        assertNotNull("Firebase non è stato inizializzato correttamente", app)

        // Verifica che Auth sia raggiungibile
        val auth = FirebaseAuth.getInstance()
        assertNotNull("FirebaseAuth non è disponibile", auth)

        // Verifica che Firestore sia raggiungibile
        val db = FirebaseFirestore.getInstance()
        assertNotNull("FirebaseFirestore non è disponibile", db)
    }
}