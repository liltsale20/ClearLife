package com.example.clearlife.bloccoApp

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.clearlife.ChallengeActivity
import com.example.clearlife.HomeActivity

@Composable
fun BlockedAppScreen(
    appName: String
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🚫",
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(Modifier.height(18.dp))

        Text(
            text = "$appName è bloccata",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF111827)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Hai scelto di proteggere il tuo percorso. Torna alla sfida e resisti all’impulso.",
            color = Color(0xFF6B7280)
        )

        Spacer(Modifier.height(28.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            onClick = {
                context.startActivity(Intent(context, HomeActivity::class.java))
                (context as? Activity)?.finish()
            }
        ) {
            Text("Ho capito")
        }
    }
}

