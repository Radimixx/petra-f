package cz.petraf.game

import androidx.compose.ui.graphics.Color

/**
 * Skupiny jídla. Emoji jsou vybraná tak, aby se zobrazila i na Androidu 8 (Emoji 5.0).
 */
enum class FoodGroup(
    val label: String,
    val color: Color,
    val icon: String,
    val foods: List<String>
) {
    OVOCE(
        "Ovoce", Color(0xFFE53935), "🍎",
        listOf("🍎", "🍌", "🍇", "🍓", "🍊", "🍐", "🍒", "🍉", "🍍", "🍑", "🥝")
    ),
    ZELENINA(
        "Zelenina", Color(0xFF2E7D32), "🥕",
        listOf("🥕", "🥦", "🥒", "🍅", "🌽", "🥔", "🍆")
    ),
    SLADKOSTI(
        "Sladkosti", Color(0xFFD81B60), "🍩",
        listOf("🍰", "🍩", "🍪", "🍫", "🍬", "🍭", "🍦", "🎂", "🍮")
    ),
    PECIVO(
        "Pečivo", Color(0xFFEF8F00), "🥐",
        listOf("🥐", "🥖", "🍞", "🥨", "🥞")
    ),
    BILKOVINY(
        "Bílkoviny", Color(0xFF1565C0), "🍗",
        listOf("🥚", "🍗", "🥩", "🐟", "🧀", "🥛", "🍖", "🦐")
    );

    val upperLabel: String get() = label.uppercase()
}

/**
 * Obtížnost.
 * fallSpeed      – rychlost pádu jako podíl výšky obrazovky za sekundu
 * spawnInterval  – průměrný počet sekund mezi novými jídly
 * wrongChance    – pravděpodobnost, že spadne jídlo z JINÉ skupiny (nástraha)
 * catchesPerTarget – po kolika správných úlovcích se změní cílová skupina
 */
enum class Difficulty(
    val label: String,
    val description: String,
    val fallSpeed: Float,
    val spawnInterval: Float,
    val wrongChance: Float,
    val catchesPerTarget: Int
) {
    KLIDNA("Klidná", "Pomalé padání, méně nástrah", 0.20f, 1.15f, 0.35f, 8),
    STREDNI("Střední", "Svižnější tempo, víc nástrah", 0.28f, 0.85f, 0.50f, 8),
    RYCHLA("Rychlá", "Déšť jídla a hodně nástrah", 0.38f, 0.62f, 0.62f, 10)
}

/** Výsledek jedné hry, jak ho předá herní obrazovka. */
data class GameOutcome(
    val difficulty: Difficulty,
    val score: Int,
    val reason: String,
    val caughtCorrect: Int,
    val maxCombo: Int
)

/** Výsledek doplněný o nejlepší skóre – pro obrazovku Konec hry. */
data class GameResult(
    val outcome: GameOutcome,
    val best: Int,
    val isNewRecord: Boolean
)
