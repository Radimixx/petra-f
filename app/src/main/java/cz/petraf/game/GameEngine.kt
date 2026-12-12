package cz.petraf.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class GameEvent { CORRECT, WRONG, COMBO_LOST, TARGET_CHANGED }

class FallingFood(
    val emoji: String,
    val group: FoodGroup,
    var x: Float,
    var y: Float,
    val speed: Float,
    val radius: Float,
    var rotation: Float,
    val spin: Float
)

class FloatingText(
    val text: String,
    val color: Color,
    var x: Float,
    var y: Float,
    val size: Float,
    var life: Float,
    val maxLife: Float
)

class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val size: Float,
    var life: Float,
    val maxLife: Float
)

/**
 * Herní logika nezávislá na vykreslování.
 *
 * PRAVIDLA:
 *  - Správné jídlo na talíři: +10 bodů × násobič (násobič roste o 1 za každých 5 úlovků v sérii, max ×5).
 *  - Jídlo z jiné skupiny na talíři: −1 život, kombo se vynuluje, vibrace + červený záblesk.
 *  - Správné jídlo spadne mimo talíř: život NEUBÍRÁ, jen vynuluje kombo.
 *  - Jídlo z jiné skupiny spadne mimo talíř: v pořádku, nic se neděje.
 *  - Po [Difficulty.catchesPerTarget] správných úlovcích se cílová skupina změní,
 *    padající jídlo se smaže a zobrazí se banner „NOVÝ CÍL!“.
 *  - Hra končí, když dojdou životy (start: 3).
 */
class GameEngine(
    val difficulty: Difficulty,
    private val random: Random = Random.Default,
    private val onEvent: (GameEvent) -> Unit
) {
    companion object {
        const val MAX_LIVES = 3
        const val BASE_POINTS = 10
        private const val BANNER_TIME = 2.2f
    }

    var width = 0f
        private set
    var height = 0f
        private set

    val foods = ArrayList<FallingFood>()
    val texts = ArrayList<FloatingText>()
    val particles = ArrayList<Particle>()

    // Stav sledovaný Compose UI (HUD, banner, konec hry)
    var score by mutableIntStateOf(0)
        private set
    var lives by mutableIntStateOf(MAX_LIVES)
        private set
    var combo by mutableIntStateOf(0)
        private set
    var target by mutableStateOf(FoodGroup.entries.random(random))
        private set
    var bannerTitle by mutableStateOf("Připrav se!")
        private set
    var bannerVisible by mutableStateOf(true)
        private set
    var isOver by mutableStateOf(false)
        private set

    // Stav čtený jen při kreslení
    var maxCombo = 0
        private set
    var caughtCorrect = 0
        private set
    var gameOverReason = ""
        private set
    var flash = 0f
        private set
    var shake = 0f
        private set
    var elapsed = 0f
        private set
    var plateX = 0f
        private set
    var catchPulse = 0f
        private set

    private var plateTargetX = 0f
    private var spawnTimer = 1.2f
    private var bannerTimer = BANNER_TIME
    private var catchesSinceChange = 0

    val plateWidth: Float get() = width * 0.28f
    val plateHeight: Float get() = width * 0.06f
    val plateTop: Float get() = height * 0.86f
    val foodRadius: Float get() = width * 0.065f
    val multiplier: Int get() = min(5, 1 + combo / 5)

    fun setSize(w: Float, h: Float) {
        if (w <= 0f || h <= 0f) return
        val first = width == 0f
        width = w
        height = h
        val half = plateWidth / 2f
        if (first) {
            plateX = w / 2f
            plateTargetX = w / 2f
        } else {
            plateX = plateX.coerceIn(half, w - half)
            plateTargetX = plateTargetX.coerceIn(half, w - half)
        }
    }

    fun setPlateTarget(x: Float) {
        if (width <= 0f || isOver) return
        val half = plateWidth / 2f
        plateTargetX = x.coerceIn(half, width - half)
    }

    /** Jeden krok simulace; dt v sekundách. */
    fun update(dt: Float) {
        if (width <= 0f) return
        elapsed += dt
        if (!isOver) updateGameplay(dt)
        updateEffects(dt)
    }

    fun outcome(): GameOutcome = GameOutcome(
        difficulty = difficulty,
        score = score,
        reason = gameOverReason,
        caughtCorrect = caughtCorrect,
        maxCombo = maxCombo
    )

    private fun updateGameplay(dt: Float) {
        // Plynulý pohyb talíře za prstem
        plateX += (plateTargetX - plateX) * min(1f, dt * 22f)

        // Nová jídla
        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            spawnFood()
            spawnTimer = currentSpawnInterval() * (0.75f + random.nextFloat() * 0.5f)
        }

        val speedMul = speedMultiplier()
        val frameTarget = target
        val top = plateTop
        val halfPlate = plateWidth / 2f
        val caught = ArrayList<FallingFood>()
        val missed = ArrayList<FallingFood>()

        val iterator = foods.iterator()
        while (iterator.hasNext()) {
            val f = iterator.next()
            val prevBottom = f.y + f.radius * 0.6f
            f.y += f.speed * speedMul * dt
            f.rotation += f.spin * dt
            val bottom = f.y + f.radius * 0.6f
            val overPlate = abs(f.x - plateX) <= halfPlate + f.radius * 0.35f
            if (overPlate && prevBottom <= top + plateHeight && bottom >= top) {
                iterator.remove()
                caught.add(f)
            } else if (f.y - f.radius > height) {
                iterator.remove()
                missed.add(f)
            }
        }

        for (f in caught) {
            if (isOver || target != frameTarget) break
            handleCatch(f, frameTarget)
        }
        if (!isOver && target == frameTarget) {
            for (f in missed) handleMiss(f, frameTarget)
        }
    }

    private fun handleCatch(f: FallingFood, expected: FoodGroup) {
        if (f.group == expected) {
            combo += 1
            if (combo > maxCombo) maxCombo = combo
            val mult = multiplier
            val points = BASE_POINTS * mult
            score += points
            caughtCorrect += 1
            catchesSinceChange += 1
            catchPulse = 1f
            val label = if (mult > 1) "+$points  ×$mult" else "+$points"
            texts.add(
                FloatingText(label, Color(0xFF2E7D32), f.x, plateTop - foodRadius, foodRadius * 0.8f, 0.9f, 0.9f)
            )
            burst(f.x, plateTop, f.group.color, 14)
            onEvent(GameEvent.CORRECT)
            if (catchesSinceChange >= difficulty.catchesPerTarget) changeTarget()
        } else {
            lives -= 1
            combo = 0
            flash = 1f
            shake = 1f
            texts.add(
                FloatingText("CHYBA!", Color(0xFFD32F2F), f.x, plateTop - foodRadius, foodRadius * 0.95f, 1.1f, 1.1f)
            )
            burst(f.x, plateTop, Color(0xFF616161), 18)
            onEvent(GameEvent.WRONG)
            if (lives <= 0) {
                lives = 0
                isOver = true
                bannerVisible = false
                gameOverReason = "Došly ti všechny životy. Poslední chyba: ${f.emoji} patří do skupiny " +
                    "${f.group.label}, ale chytat se mělo: ${expected.label}."
            }
        }
    }

    private fun handleMiss(f: FallingFood, expected: FoodGroup) {
        if (f.group != expected) return
        val textX = f.x
        val textY = height * 0.80f
        if (combo > 0) {
            combo = 0
            texts.add(FloatingText("Kombo ztraceno", Color(0xFFEF6C00), textX, textY, foodRadius * 0.6f, 1.0f, 1.0f))
            onEvent(GameEvent.COMBO_LOST)
        } else {
            texts.add(FloatingText("Uteklo!", Color(0xFF8D6E63), textX, textY, foodRadius * 0.55f, 0.8f, 0.8f))
        }
    }

    private fun changeTarget() {
        val newTarget = FoodGroup.entries.filter { it != target }.random(random)
        for (f in foods) burst(f.x, f.y, Color.White, 6)
        foods.clear()
        target = newTarget
        catchesSinceChange = 0
        bannerTitle = "NOVÝ CÍL!"
        bannerVisible = true
        bannerTimer = BANNER_TIME
        spawnTimer = 1.0f
        onEvent(GameEvent.TARGET_CHANGED)
    }

    private fun spawnFood() {
        val wrongChance = min(0.8f, difficulty.wrongChance + elapsed / 600f)
        val group = if (random.nextFloat() < wrongChance) {
            FoodGroup.entries.filter { it != target }.random(random)
        } else {
            target
        }
        val r = foodRadius
        val x = r + random.nextFloat() * (width - 2f * r)
        val speed = height * difficulty.fallSpeed * (0.85f + random.nextFloat() * 0.35f)
        foods.add(
            FallingFood(
                emoji = group.foods.random(random),
                group = group,
                x = x,
                y = -r,
                speed = speed,
                radius = r,
                rotation = random.nextFloat() * 360f,
                spin = (random.nextFloat() - 0.5f) * 120f
            )
        )
    }

    /** Hra postupně zrychluje se skóre i s časem (max. +85 %). */
    private fun speedMultiplier(): Float = 1f + min(0.85f, score / 1500f + elapsed / 240f)

    private fun currentSpawnInterval(): Float = difficulty.spawnInterval / sqrt(speedMultiplier())

    private fun updateEffects(dt: Float) {
        val ti = texts.iterator()
        while (ti.hasNext()) {
            val t = ti.next()
            t.life -= dt
            t.y -= height * 0.09f * dt
            if (t.life <= 0f) ti.remove()
        }
        val pi = particles.iterator()
        while (pi.hasNext()) {
            val p = pi.next()
            p.life -= dt
            p.vy += height * 1.2f * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.life <= 0f) pi.remove()
        }
        flash = (flash - dt * 2.5f).coerceAtLeast(0f)
        shake = (shake - dt * 3f).coerceAtLeast(0f)
        catchPulse = (catchPulse - dt * 5f).coerceAtLeast(0f)
        if (bannerVisible) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerVisible = false
        }
    }

    private fun burst(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = random.nextFloat() * 2f * Math.PI.toFloat()
            val speed = width * (0.25f + random.nextFloat() * 0.45f)
            val life = 0.4f + random.nextFloat() * 0.35f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - width * 0.3f,
                    color = color,
                    size = width * (0.008f + random.nextFloat() * 0.01f),
                    life = life,
                    maxLife = life
                )
            )
        }
    }
}
