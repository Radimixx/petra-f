package cz.petraf.game

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

/** Jednoduchá navigace mezi obrazovkami bez dalších knihoven. */
sealed interface AppScreen {
    data object Menu : AppScreen
    data class Playing(val difficulty: Difficulty, val session: Int) : AppScreen
    data class Over(val result: GameResult) : AppScreen
}

@Composable
fun PetraFApp() {
    val context = LocalContext.current
    val store = remember { HighScoreStore(context.applicationContext) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.STREDNI) }
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Menu) }
    var session by remember { mutableIntStateOf(0) }

    fun startGame(d: Difficulty) {
        session += 1
        screen = AppScreen.Playing(d, session)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = AppColors.Background) {
        when (val current = screen) {
            AppScreen.Menu -> {
                val best = remember(difficulty, current) { store.best(difficulty) }
                MenuScreen(
                    difficulty = difficulty,
                    bestScore = best,
                    onDifficultyChange = { difficulty = it },
                    onPlay = { startGame(difficulty) }
                )
            }

            is AppScreen.Playing -> key(current.session) {
                GameScreen(
                    difficulty = current.difficulty,
                    onGameOver = { outcome ->
                        val isRecord = store.submit(outcome.difficulty, outcome.score)
                        screen = AppScreen.Over(
                            GameResult(
                                outcome = outcome,
                                best = store.best(outcome.difficulty),
                                isNewRecord = isRecord
                            )
                        )
                    },
                    onExitToMenu = { screen = AppScreen.Menu }
                )
            }

            is AppScreen.Over -> GameOverScreen(
                result = current.result,
                onPlayAgain = { startGame(current.result.outcome.difficulty) },
                onMenu = { screen = AppScreen.Menu }
            )
        }
    }
}
