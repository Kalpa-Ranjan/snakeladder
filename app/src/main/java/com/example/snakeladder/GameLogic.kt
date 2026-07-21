package com.example.snakeladder

import androidx.compose.ui.graphics.Color

const val BOARD_SIZE = 100

/** Ladders: bottom cell -> top cell. */
val LADDERS: Map<Int, Int> = mapOf(
    2 to 38,
    7 to 14,
    8 to 31,
    15 to 26,
    21 to 42,
    28 to 84,
    36 to 44,
    51 to 67,
    71 to 91,
    78 to 98,
)

/** Snakes: head cell -> tail cell. */
val SNAKES: Map<Int, Int> = mapOf(
    16 to 6,
    46 to 25,
    49 to 11,
    62 to 19,
    64 to 60,
    74 to 53,
    89 to 68,
    92 to 88,
    95 to 75,
    99 to 80,
)

val PLAYER_COLORS = listOf(
    Color(0xFFE53935),
    Color(0xFF1E88E5),
    Color(0xFF43A047),
    Color(0xFFFDD835),
)

data class Player(
    val id: Int,
    val name: String,
    val color: Color,
    val position: Int = 0,
)

enum class GamePhase { ROLLING, WON }

data class GameState(
    val players: List<Player>,
    val currentPlayerIndex: Int = 0,
    val lastRoll: Int? = null,
    val phase: GamePhase = GamePhase.ROLLING,
    val winnerId: Int? = null,
    val message: String = "",
) {
    val currentPlayer: Player get() = players[currentPlayerIndex]
}

/** Resolves a snake or ladder at [cell], returning the final resting cell. */
fun resolveSnakeOrLadder(cell: Int): Int {
    LADDERS[cell]?.let { return it }
    SNAKES[cell]?.let { return it }
    return cell
}

fun newGame(playerNames: List<String>): GameState {
    val players = playerNames.mapIndexed { index, name ->
        Player(id = index, name = name, color = PLAYER_COLORS[index % PLAYER_COLORS.size])
    }
    return GameState(players = players, message = "${players[0].name}'s turn — roll the dice")
}

/** Applies a dice roll for the current player, advancing turn state. Pure function. */
fun applyRoll(state: GameState, roll: Int): GameState {
    if (state.phase != GamePhase.ROLLING) return state

    val player = state.currentPlayer
    val tentative = player.position + roll

    if (tentative > BOARD_SIZE) {
        // Overshoot: stay in place, pass turn.
        return advanceTurn(state.copy(lastRoll = roll, message = "${player.name} rolled $roll — needs exact number to finish"))
    }

    val landedOn = tentative
    val finalPos = resolveSnakeOrLadder(landedOn)

    val updatedPlayers = state.players.map {
        if (it.id == player.id) it.copy(position = finalPos) else it
    }

    if (finalPos == BOARD_SIZE) {
        return state.copy(
            players = updatedPlayers,
            lastRoll = roll,
            phase = GamePhase.WON,
            winnerId = player.id,
            message = "${player.name} wins!",
        )
    }

    val snakeOrLadderNote = when {
        landedOn != finalPos && finalPos > landedOn -> " — climbed a ladder to $finalPos!"
        landedOn != finalPos && finalPos < landedOn -> " — bitten by a snake down to $finalPos!"
        else -> ""
    }

    val extraTurn = roll == 6
    val nextMessage = if (extraTurn) {
        "${player.name} rolled a 6$snakeOrLadderNote — roll again"
    } else {
        ""
    }

    val movedState = state.copy(
        players = updatedPlayers,
        lastRoll = roll,
        message = "${player.name} moved to $finalPos$snakeOrLadderNote",
    )

    return if (extraTurn) {
        movedState.copy(message = nextMessage)
    } else {
        advanceTurn(movedState)
    }
}

private fun advanceTurn(state: GameState): GameState {
    val nextIndex = (state.currentPlayerIndex + 1) % state.players.size
    val next = state.players[nextIndex]
    return state.copy(
        currentPlayerIndex = nextIndex,
        message = "${next.name}'s turn — roll the dice",
    )
}

/** Row-major (col, row) grid coordinate for a 1..100 board cell, in boustrophedon order
 * starting bottom-left, row 0 = bottom row. */
fun cellToGridCoordinate(cell: Int): Pair<Int, Int> {
    val index = cell - 1
    val row = index / 10
    val posInRow = index % 10
    val col = if (row % 2 == 0) posInRow else 9 - posInRow
    return col to row
}