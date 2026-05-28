package com.example.clearlife.features.appblock

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.example.clearlife.data.repository.ChallengeRepository
import java.util.Collections.emptySet

class SocialAccessibilityService : AccessibilityService() {

    private lateinit var challengeRepository: ChallengeRepository

    private var ultimaAppBloccata: String? = null
    private var ultimoBloccoMillis: Long = 0L

    override fun onCreate() {
        super.onCreate()

        try {
            challengeRepository = ChallengeRepository()
            Log.d("SOCIAL_SERVICE", "Repository inizializzato")
        } catch (e: Exception) {
            Log.e("SOCIAL_SERVICE", "Errore inizializzazione repository", e)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("SOCIAL_SERVICE", "Servizio Accessibility collegato")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        try {
            if (event == null) return

            Log.d("SOCIAL_SERVICE", "Evento ricevuto: $event")

            if (
                event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
            ) return

            val packageName = event.packageName?.toString() ?: return

            Log.d("SOCIAL_SERVICE", "Package aperto: $packageName")

            // Verifica consenso (Compliance Play Store)
            val consentPrefs = getSharedPreferences("accessibility_consent", Context.MODE_PRIVATE)
            if (!consentPrefs.getBoolean("user_consented", false)) {
                Log.w("SOCIAL_SERVICE", "Consenso non trovato, blocco non eseguito")
                return
            }

            val socialPrefs = getSharedPreferences("social_block", Context.MODE_PRIVATE)
            val azzardoPrefs = getSharedPreferences("azzardo_block", Context.MODE_PRIVATE)

            val socialBloccoAttivo = socialPrefs.getBoolean("bloccoAttivo", false)
            val socialAppBloccate = socialPrefs.getStringSet("appBloccate", emptySet()) ?: emptySet()

            val azzardoBloccoAttivo = azzardoPrefs.getBoolean("bloccoAttivo", false)
            val azzardoAppBloccate = azzardoPrefs.getStringSet("appBloccate", emptySet()) ?: emptySet()

            Log.d("SOCIAL_SERVICE", "Social attivo: $socialBloccoAttivo")
            Log.d("SOCIAL_SERVICE", "Social app bloccate: $socialAppBloccate")
            Log.d("SOCIAL_SERVICE", "Azzardo attivo: $azzardoBloccoAttivo")
            Log.d("SOCIAL_SERVICE", "Azzardo app bloccate: $azzardoAppBloccate")

            if (socialBloccoAttivo && socialAppBloccate.contains(packageName)) {
                bloccaApp(packageName, "SOCIAL")
                return
            }

            if (azzardoBloccoAttivo && azzardoAppBloccate.contains(packageName)) {
                bloccaApp(packageName, "AZZARDO")
                return
            }

        } catch (e: Exception) {
            Log.e("SOCIAL_SERVICE", "Errore in onAccessibilityEvent", e)
        }
    }

    private fun bloccaApp(packageName: String, tipoBlocco: String) {
        try {
            val adesso = System.currentTimeMillis()

            val possoRegistrareTentativo =
                packageName != ultimaAppBloccata || adesso - ultimoBloccoMillis > 3000

            val appName = getAppName(packageName)

            Log.d("SOCIAL_SERVICE", "Blocco app: $appName - tipo: $tipoBlocco")



            val intent = Intent(this, BlockedAppActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                putExtra("appName", appName)
            }

            startActivity(intent)

            if (possoRegistrareTentativo) {
                registraTentativo(tipoBlocco)

                ultimaAppBloccata = packageName
                ultimoBloccoMillis = adesso
            }

        } catch (e: Exception) {
            Log.e("SOCIAL_SERVICE", "Errore durante bloccaApp", e)
        }
    }

    private fun registraTentativo(tipoBlocco: String) {
        try {
            if (!::challengeRepository.isInitialized) {
                Log.e("SOCIAL_SERVICE", "Repository non inizializzato")
                return
            }

            when (tipoBlocco) {
                "SOCIAL" -> {
                    challengeRepository.registraTentativoBloccatoSocial(
                        onSuccess = {
                            Log.d("SOCIAL_SERVICE", "Tentativo social registrato")
                        },
                        onError = {
                            Log.e("SOCIAL_SERVICE", "Errore registrazione social")
                        }
                    )
                }

                "AZZARDO" -> {
                    challengeRepository.registraTentativoBloccatoAzzardo(
                        onSuccess = {
                            Log.d("SOCIAL_SERVICE", "Tentativo azzardo registrato")
                        },
                        onError = {
                            Log.e("SOCIAL_SERVICE", "Errore registrazione azzardo")
                        }
                    )
                }
            }

        } catch (e: Exception) {
            Log.e("SOCIAL_SERVICE", "Crash durante registraTentativo", e)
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

    override fun onInterrupt() {
        Log.d("SOCIAL_SERVICE", "Servizio interrotto")
    }
}