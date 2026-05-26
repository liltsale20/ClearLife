package com.example.clearlife.features.appblock

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.clearlife.features.challenges.ChallengeActivity
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.R

@Composable
fun BlockedAppScreen(
    appName: String
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2A0505))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF1F1)
            ),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.fantasma),
                    contentDescription = "App bloccata",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "ACCESSO NEGATO",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF991B1B)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "$appName è bloccata.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF1F2937)
                )

                Spacer(Modifier.height(18.dp))

                Surface(
                    color = Color(0xFFFFDADA),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        modifier = Modifier.padding(16.dp),
                        text = "Ti abbiamo beccato 👀\nNiente scuse: torna subito alla sfida.",
                        color = Color(0xFF7F1D1D),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(12.dp))

                TextButton(
                    onClick = {
                        context.startActivity(
                            Intent(context, HomeActivity::class.java)
                        )
                        (context as? Activity)?.finish()
                    }
                ) {
                    Text(
                        text = "Torna alla Home",
                        color = Color(0xFF991B1B)
                    )
                }
            }
        }
    }
}
