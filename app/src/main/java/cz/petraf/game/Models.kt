package cz.petraf.game

import androidx.compose.ui.graphics.Color

/** Jídla nakreslená vlastní grafikou (pro ně emoji neexistuje nebo se na starších telefonech nezobrazí). */
enum class CustomIcon { RIZEK, BUCEK, KLOBASA, KNEDLIKY, DORT, CIBULE, HRASEK }

/** Jedno jídlo: buď emoji, nebo vlastní obrázek. */
data class Food(
    val name: String,
    val emoji: String? = null,
    val custom: CustomIcon? = null
)

/**
 * Skupiny jídla. Emoji jsou vybraná tak, aby se zobrazila i na Androidu 8 (Emoji 5.0).
 */
enum class FoodGroup(
    val label: String,
    val color: Color,
    val icon: String,
    val foods: List<Food>
) {
    MASO(
        "Maso", Color(0xFFB71C1C), "🍗",
        listOf(
            Food("řízek", custom = CustomIcon.RIZEK),
            Food("kuře", emoji = "🍗"),
            Food("bůček", custom = CustomIcon.BUCEK),
            Food("vinná klobása", custom = CustomIcon.KLOBASA)
        )
    ),
    PRILOHY(
        "Přílohy", Color(0xFFEF8F00), "🍝",
        listOf(
            Food("brambory", emoji = "🥔"),
            Food("špagety", emoji = "🍝"),
            Food("knedlíky", custom = CustomIcon.KNEDLIKY),
            Food("pizza", emoji = "🍕")
        )
    ),
    SLADKOSTI(
        "Sladkosti", Color(0xFFD81B60), "🍫",
        listOf(
            Food("čokoládový dort", custom = CustomIcon.DORT),
            Food("zmrzlina", emoji = "🍦"),
            Food("čokoláda", emoji = "🍫"),
            Food("sušenka", emoji = "🍪"),
            Food("bonbóny", emoji = "🍬")
        )
    ),
    OVOCE(
        "Ovoce", Color(0xFF7B1FA2), "🍎",
        listOf(
            Food("meloun", emoji = "🍉"),
            Food("hruška", emoji = "🍐"),
            Food("jablko", emoji = "🍎"),
            Food("hroznové víno", emoji = "🍇"),
            Food("banán", emoji = "🍌")
        )
    ),
    ZELENINA(
        "Zelenina", Color(0xFF2E7D32), "🥕",
        listOf(
            Food("mrkev", emoji = "🥕"),
            Food("cibule", custom = CustomIcon.CIBULE),
            Food("hrášek", custom = CustomIcon.HRASEK)
        )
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
