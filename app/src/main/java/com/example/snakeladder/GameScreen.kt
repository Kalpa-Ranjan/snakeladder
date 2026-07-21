package com.example.snakeladder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun SnakeLadderApp() {
    var gameState by remember { mutableStateOf<GameState?>(null) }

    val state = gameState
    if (state == null) {
        SetupScreen(onStart = { names -> gameState = newGame(names) })
    } else {
        GameScreen(
            state = state,
            onRoll = { gameState = applyRoll(state, Random.nextInt(1, 7)) },
            onNewGame = { gameState = null },
        )
    }
}

@Composable
fun GameScreen(state: GameState, onRoll: () -> Unit, onNewGame: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
    ) {
        PlayerRow(state)

        BoardView(state = state, modifier = Modifier.padding(vertical = 8.dp))

        Text(
            text = state.message,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            DiceFace(value = state.lastRoll)
        }

        Button(
            onClick = onRoll,
            enabled = state.phase == GamePhase.ROLLING,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text("Roll Dice")
        }
    }

    if (state.phase == GamePhase.WON) {
        val winner = state.players.first { it.id == state.winnerId }
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                Button(onClick = onNewGame) { Text("New Game") }
            },
            title = { Text("${winner.name} wins!") },
            text = { Text("Reached square $BOARD_SIZE first.") },
        )
    }
}

@Composable
private fun PlayerRow(state: GameState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        state.players.forEach { player ->
            val isCurrent = player.id == state.currentPlayer.id && state.phase == GamePhase.ROLLING
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(player.color)
                        .border(
                            width = if (isCurrent) 2.dp else 0.dp,
                            color = Color.Black,
                            shape = CircleShape,
                        ),
                )
                Text(
                    text = player.name,
                    style = if (isCurrent) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall,
                )
                Text(text = "${player.position}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun DiceFace(value: Int?) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(2.dp, Color(0xFF3E2723), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = value?.toString() ?: "-",
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}