package com.example.clearlife.features.challenges

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChallengeActivityTest {

    private fun createIntent(tipo: String): Intent =
        Intent(ApplicationProvider.getApplicationContext(), ChallengeActivity::class.java)
            .putExtra("tipoSfida", tipo)

    @Test
    fun aperturaSfidaFumo_activitySiApre() {

        val scenario = ActivityScenario.launch<ChallengeActivity>(
            createIntent("FUMO")
        )

        scenario.onActivity { activity ->
            assert(!activity.isFinishing)
            assert(!activity.isDestroyed)
        }

        scenario.close()
    }

    @Test
    fun aperturaSfidaAlcol_activitySiApre() {

        val scenario = ActivityScenario.launch<ChallengeActivity>(
            createIntent("ALCOL")
        )

        scenario.onActivity { activity ->
            assert(!activity.isFinishing)
            assert(!activity.isDestroyed)
        }

        scenario.close()
    }
}