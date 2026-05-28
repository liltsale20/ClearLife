package com.example.clearlife.features.appblock

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.clearlife.R
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

@Composable
fun AccessibilityDisclosureDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var consentChecked by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxSize()
            ) {
                Text(
                    text = stringResource(R.string.accessibility_disclosure_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Perché ClearLife richiede questo permesso?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Text(
                        text = "Il Servizio di Accessibilità è essenziale per la funzione di 'Blocco App'. Senza di esso, ClearLife non può sapere quando stai aprendo un'app che hai deciso di limitare.",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Cosa facciamo:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    BulletPoint("Monitoriamo l'apertura delle app (Package Name).")
                    BulletPoint("Mostriamo una schermata di blocco se l'app è nella tua lista nera.")
                    BulletPoint("Registriamo il tentativo per aiutarti a vedere i tuoi progressi.")

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Cosa NON facciamo:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    BulletPoint("NON leggiamo i tuoi messaggi o testi.")
                    BulletPoint("NON vediamo le tue password o dati sensibili.")
                    BulletPoint("NON inviamo i tuoi dati di navigazione a terzi.")
                    BulletPoint("NON vendiamo le tue informazioni.")

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    TextButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.privacy_policy_url)))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Leggi la Privacy Policy completa")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Checkbox(
                        checked = consentChecked,
                        onCheckedChange = { consentChecked = it }
                    )
                    Text(
                        text = stringResource(R.string.accessibility_consent_checkbox),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Button(
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = consentChecked,
                    onClick = {
                        val prefs = context.getSharedPreferences("accessibility_consent", Context.MODE_PRIVATE)
                        prefs.edit().putBoolean("user_consented", true).apply()
                        
                        onDismiss()
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                ) {
                    Text(stringResource(R.string.accessibility_btn_enable))
                }
                
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDismiss
                ) {
                    Text("Annulla", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun BulletPoint(text: String) {
    Row(modifier = Modifier.padding(bottom = 4.dp)) {
        Text("• ", fontWeight = FontWeight.Bold)
        Text(text, fontSize = 14.sp, color = Color.DarkGray)
    }
}