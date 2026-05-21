package com.example.clearlife.bloccoApp

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.example.clearlife.data.ChallengeRepository

class SocialAccessibilityService : AccessibilityService() {

    private val challengeRepository = ChallengeRepository()

    private var ultimaAppBloccata: String? = null
    private var ultimoBloccoMillis: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) {
            return
        }

        val packageName = event.packageName?.toString() ?: return

        //getSheredprefences non legge Compose.
        //
        //Legge direttamente: la memoria locale dell’app nel telefono

        val socialPrefs = getSharedPreferences("social_block", Context.MODE_PRIVATE)
        val azzardoPrefs = getSharedPreferences("azzardo_block", Context.MODE_PRIVATE)

        val socialBloccoAttivo = socialPrefs.getBoolean("bloccoAttivo", false)
        val socialAppBloccate = socialPrefs.getStringSet("appBloccate", emptySet()) ?: emptySet()

        val azzardoBloccoAttivo = azzardoPrefs.getBoolean("bloccoAttivo", false)
        val azzardoAppBloccate = azzardoPrefs.getStringSet("appBloccate", emptySet()) ?: emptySet()

        if (socialBloccoAttivo && socialAppBloccate.contains(packageName)) {
            bloccaApp(packageName, "SOCIAL")
            return
        }

        if (azzardoBloccoAttivo && azzardoAppBloccate.contains(packageName)) {
            bloccaApp(packageName, "AZZARDO")
            return
        }

    }

    private fun bloccaApp(packageName: String, tipoBlocco: String) {
        val adesso = System.currentTimeMillis()

        val possoRegistrareTentativo =
            packageName != ultimaAppBloccata || adesso - ultimoBloccoMillis > 3000

        val appName = getAppName(packageName)

        val intent = Intent(this, BlockedAppActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("appName", appName)
        }

        startActivity(intent)

        if (possoRegistrareTentativo) {
            when (tipoBlocco) {
                "SOCIAL" -> {
                    challengeRepository.registraTentativoBloccatoSocial(
                        onSuccess = {},
                        onError = {}
                    )
                }

                "AZZARDO" -> {
                    challengeRepository.registraTentativoBloccatoAzzardo(
                        onSuccess = {},
                        onError = {}
                    )
                }
            }

            ultimaAppBloccata = packageName
            ultimoBloccoMillis = adesso
        }
    }

    private fun getAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName
        }
    }

    override fun onInterrupt() {}
}