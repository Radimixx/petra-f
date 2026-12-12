package cz.petraf.game

import android.content.Context

/** Nejvyšší skóre pro každou obtížnost zvlášť (SharedPreferences). */
class HighScoreStore(context: Context) {

    private val prefs = context.getSharedPreferences("petra_f_scores", Context.MODE_PRIVATE)

    fun best(difficulty: Difficulty): Int = prefs.getInt(key(difficulty), 0)

    /** Uloží skóre, pokud je nový rekord. Vrací true, když jde o nový rekord. */
    fun submit(difficulty: Difficulty, score: Int): Boolean {
        val old = best(difficulty)
        return if (score > old) {
            prefs.edit().putInt(key(difficulty), score).apply()
            true
        } else {
            false
        }
    }

    private fun key(difficulty: Difficulty) = "best_${difficulty.name}"
}
