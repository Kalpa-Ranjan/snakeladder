package com.example.snakeladder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SetupScreen(onStart: (List<String>) -> Unit) {
    var playerCount by remember { mutableIntStateOf(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(24.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Snake & Ladder", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "How many players?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (count in 2..4) {
                FilterChip(
                    selected = playerCount == count,
                    onClick = { playerCount = count },
                    label = { Text("$count") },
                )
            }
        }

        Button(
            onClick = {
                val names = (1..playerCount).map { "Player $it" }
                onStart(names)
            },
            modifier = Modifier
                .padding(top = 32.dp)
                .size(width = 200.dp, height = 48.dp),
        ) {
            Text("Start Game")
        }
    }
}