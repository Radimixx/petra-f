package cz.petraf.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.sin

@Composable
fun GameScreen(
    difficulty: Difficulty,
    onGameOver: (GameOutcome) -> Unit,
    onExitToMenu: () -> Unit
) {
    val context = LocalContext.current
    val feedback = remember { GameFeedback(context.applicationContext) }
    DisposableEffect(feedback) {
        onDispose { feedback.release() }
    }

    val engine = remember(difficulty) { GameEngine(difficulty) { event -> feedback.play(event) } }
    var paused by remember { mutableStateOf(false) }
    var frameTime by remember { mutableLongStateOf(0L) }
    val currentOnGameOver by rememberUpdatedState(onGameOver)

    // Automatická pauza, když aplikace odejde do pozadí
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !engine.isOver) paused = true
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Systémové tlačítko Zpět = pauza / pokračovat
    BackHandler(enabled = !engine.isOver) { paused = !paused }

    // Herní smyčka synchronizovaná s obnovovací frekvencí displeje (60 FPS a víc)
    LaunchedEffect(engine) {
        var last = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    if (!paused) engine.update(dt)
                }
                last = now
                frameTime = now
            }
        }
    }

    // Konec hry: krátce necháme doběhnout efekty a pak přepneme obrazovku
    LaunchedEffect(engine.isOver) {
        if (engine.isOver) {
            delay(1100)
            currentOnGameOver(engine.outcome())
        }
    }

    val emojiPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    }
    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(160, 255, 255, 255))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.GameGradient)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { engine.setSize(it.width.toFloat(), it.height.toFloat()) }
                .pointerInput(engine) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (!paused) engine.setPlateTarget(down.position.x)
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break
                            val change = pressed.last()
                            if (!paused) engine.setPlateTarget(change.position.x)
                            change.consume()
                        }
                    }
                }
        ) {
            // Čtení frameTime zajistí překreslení v každém snímku
            if (frameTime >= 0L) drawGame(engine, emojiPaint, textPaint)
        }

        Hud(
            engine = engine,
            onPause = { if (!engine.isOver) paused = true },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        )

        AnimatedVisibility(
            visible = engine.bannerVisible && !engine.isOver && !paused,
            enter = fadeIn() + scaleIn(initialScale = 0.6f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            TargetBanner(title = engine.bannerTitle, group = engine.target)
        }

        if (engine.isOver) {
            Text(
                text = "KONEC HRY",
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(20.dp))
                    .background(AppColors.Bad)
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black
            )
        }

        if (paused && !engine.isOver) {
            PauseOverlay(
                score = engine.score,
                target = engine.target,
                onResume = { paused = false },
                onMenu = onExitToMenu
            )
        }
    }
}

/** Vykreslení celé herní scény na Canvas. */
private fun DrawScope.drawGame(engine: GameEngine, emojiPaint: Paint, textPaint: Paint) {
    if (engine.width <= 0f) return
    val w = size.width
    val h = size.height
    val target = engine.target

    // "Stůl" pod talířem
    val tableTop = engine.plateTop + engine.plateHeight * 0.5f
    drawRect(color = AppColors.Table, topLeft = Offset(0f, tableTop), size = Size(w, h - tableTop))
    drawRect(color = Color(0xFFFFCC80), topLeft = Offset(0f, tableTop), size = Size(w, h * 0.006f))

    val shakeX = if (engine.shake > 0f) sin(engine.elapsed * 90f) * engine.shake * w * 0.02f else 0f

    translate(left = shakeX) {
        // Padající jídlo
        for (f in engine.foods) {
            drawCircle(
                color = Color.White.copy(alpha = 0.6f),
                radius = f.radius * 0.95f,
                center = Offset(f.x, f.y)
            )
            val emoji = f.food.emoji
            val custom = f.food.custom
            if (emoji != null) {
                drawIntoCanvas { canvas ->
                    val nc = canvas.nativeCanvas
                    emojiPaint.textSize = f.radius * 1.35f
                    nc.save()
                    nc.rotate(f.rotation, f.x, f.y)
                    nc.drawText(emoji, f.x, f.y + emojiPaint.textSize * 0.35f, emojiPaint)
                    nc.restore()
                }
            } else if (custom != null) {
                rotate(degrees = f.rotation, pivot = Offset(f.x, f.y)) {
                    drawCustomFood(custom, Offset(f.x, f.y), f.radius * 0.85f)
                }
            }
        }

        // Talíř (okraj v barvě aktuální cílové skupiny)
        val pw = engine.plateWidth
        val ph = engine.plateHeight
        val px = engine.plateX
        val top = engine.plateTop - engine.catchPulse * ph * 0.3f
        drawOval(
            color = Color.Black.copy(alpha = 0.15f),
            topLeft = Offset(px - pw * 0.5f, top + ph * 0.45f),
            size = Size(pw, ph * 0.9f)
        )
        drawOval(
            color = target.color,
            topLeft = Offset(px - pw * 0.5f, top),
            size = Size(pw, ph)
        )
        drawOval(
            color = Color.White,
            topLeft = Offset(px - pw * 0.45f, top + ph * 0.1f),
            size = Size(pw * 0.9f, ph * 0.75f)
        )
        drawOval(
            color = Color(0xFFEEEEEE),
            topLeft = Offset(px - pw * 0.3f, top + ph * 0.25f),
            size = Size(pw * 0.6f, ph * 0.42f)
        )

        // Částice
        for (p in engine.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(color = p.color.copy(alpha = alpha), radius = p.size, center = Offset(p.x, p.y))
        }

        // Plovoucí texty +10 / CHYBA!
        drawIntoCanvas { canvas ->
            for (t in engine.texts) {
                val alpha = (t.life / t.maxLife).coerceIn(0f, 1f)
                textPaint.textSize = t.size
                textPaint.color = t.color.copy(alpha = alpha).toArgb()
                val margin = textPaint.measureText(t.text) / 2f + 8f
                val x = if (margin * 2f < w) t.x.coerceIn(margin, w - margin) else w / 2f
                canvas.nativeCanvas.drawText(t.text, x, t.y, textPaint)
            }
        }
    }

    // Červený záblesk při chybě
    if (engine.flash > 0f) {
        drawRect(color = Color(0xFFFF1744).copy(alpha = engine.flash * 0.35f))
    }
}

@Composable
private fun Hud(engine: GameEngine, onPause: () -> Unit, modifier: Modifier = Modifier) {
    val pulse by animateFloatAsState(
        targetValue = if (engine.bannerVisible) 1.06f else 1f,
        label = "badgePulse"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.85f))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SKÓRE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextMuted
                )
                Text(
                    text = "${engine.score}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = AppColors.TextDark
                )
            }
            if (engine.combo >= 2) {
                Text(
                    text = "KOMBO ${engine.combo} · ×${engine.multiplier}",
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Good)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(10.dp))
            }
            Row {
                repeat(GameEngine.MAX_LIVES) { i ->
                    Text(
                        text = "♥",
                        fontSize = 28.sp,
                        color = if (i < engine.lives) AppColors.Heart else AppColors.HeartEmpty
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            PauseButton(onClick = onPause)
        }
        Spacer(Modifier.height(8.dp))
        TargetBadge(
            group = engine.target,
            modifier = Modifier
                .fillMaxWidth()
                .scale(pulse)
        )
    }
}

@Composable
private fun TargetBadge(group: FoodGroup, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(group.color)
            .border(3.dp, Color.White, shape)
            .padding(vertical = 10.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = group.icon, fontSize = 26.sp)
        Spacer(Modifier.width(10.dp))
        Text(
            text = "CHYTEJ: ${group.upperLabel}",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun PauseButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(AppColors.Accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                Modifier
                    .size(width = 5.dp, height = 18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
            )
            Box(
                Modifier
                    .size(width = 5.dp, height = 18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun TargetBanner(title: String, group: FoodGroup) {
    Column(
        modifier = Modifier
            .padding(32.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White)
            .border(4.dp, group.color, RoundedCornerShape(28.dp))
            .padding(horizontal = 28.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextMuted
        )
        Text(text = group.icon, fontSize = 56.sp)
        Text(
            text = "CHYTEJ: ${group.upperLabel}",
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            color = group.color,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Ostatní jídlo nech spadnout!",
            fontSize = 15.sp,
            color = AppColors.TextDark
        )
    }
}

@Composable
private fun PauseOverlay(
    score: Int,
    target: FoodGroup,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .pointerInput(Unit) {
                // Zachytí dotyky, aby se pod pauzou nehýbal talíř
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Pauza",
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.TextDark
            )
            Spacer(Modifier.height(8.dp))
            Text(text = "Skóre: $score", fontSize = 18.sp, color = AppColors.TextMuted)
            Text(
                text = "Cíl: ${target.icon} ${target.label}",
                fontSize = 18.sp,
                color = target.color,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onResume,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Accent)
            ) {
                Text(text = "Pokračovat", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Text(
                    text = "Menu",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextDark
                )
            }
        }
    }
}
