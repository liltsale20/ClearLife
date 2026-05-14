package com.example.clearlife.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SocialChallengeScreen() {
    Column(
        modifier = Modifier.padding(20.dp)
    ) {
        Text(
            text = "Sfida Social Media",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Qui gestirai tempo senza social, ore recuperate e obiettivi giornalieri."
        )
    }
}

