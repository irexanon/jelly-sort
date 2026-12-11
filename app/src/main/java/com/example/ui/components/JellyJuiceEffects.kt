package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.ColumnState
import com.example.model.PourAnimationEvent
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CandyBlueTop
import com.example.ui.theme.CandyGreenTop
import com.example.ui.theme.CandyPinkTop
import com.example.ui.theme.CandyRedTop
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalReducedMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Helper to compute the center Offset of a slot inside a column Rect (slot 0 = bottom, slot 6 = top).
 */
fun columnSlotCenter(colRect: Rect, slotIndex: Int): Offset {
    val clamped = slotIndex.coerceIn(0, ColumnState.CAPACITY - 1)
    val slotHeight = colRect.height / ColumnState.CAPACITY.toFloat()
    val fromTopIdx = (ColumnState.CAPACITY - 1) - clamped
    val y = colRect.top + (fromTopIdx + 0.5f) * slotHeight
    return Offset(colRect.center.x, y)
}

/**
 * Smooth parabolic flying jelly animation overlay.
 * Renders the exact poured jelly run arcing gracefully from source column/tray to target!
 */
@Composable
fun FlyingJellyArcOverlay(
    event: PourAnimationEvent?,
    progress: Float,
    columnBounds: Map<Int, Rect>,
    trayBounds: Map<Int, Rect>,
    modifier: Modifier = Modifier
) {
    if (event == null || progress >= 1f || progress <= 0f) return
    val density = LocalDensity.current

    val startRect = if (event.fromColumn >= 0) {
        columnBounds[event.fromColumn]
    } else {
        trayBounds[-1 - event.fromColumn]
    } ?: return

    val endRect = if (event.toColumn >= 0) {
        columnBounds[event.toColumn]
    } else {
        trayBounds[-1 - event.toColumn]
    } ?: return

    val startCenter = if (event.fromColumn >= 0) {
        columnSlotCenter(startRect, event.fromTopSlot)
    } else {
        startRect.center
    }

    val endCenter = if (event.toColumn >= 0) {
        columnSlotCenter(endRect, event.toStartSlot + event.count - 1)
    } else {
        endRect.center
    }

    // Parabolic trajectory whose peak scales adaptively with the vertical layout
    val t = FastOutSlowInEasing.transform(progress.coerceIn(0f, 1f))
    val baseArcDp = if (endRect.height < with(density) { 220.dp.toPx() }) 52.dp else 86.dp
    val arcLiftPx = with(density) { baseArcDp.toPx() }
    val curX = startCenter.x + (endCenter.x - startCenter.x) * t
    val linearY = startCenter.y + (endCenter.y - startCenter.y) * t
    val arcY = linearY - sin(t * PI).toFloat() * arcLiftPx

    val directionSign = if (endCenter.x >= startCenter.x) 1f else -1f
    val tiltDeg = sin(t * PI).toFloat() * 14f * directionSign
    val stretchScale = 1f + sin(t * PI).toFloat() * 0.14f

    val blockWidthPx = if (event.toColumn >= 0) {
        (endRect.width - with(density) { 8.dp.toPx() }).coerceAtLeast(28f)
    } else {
        with(density) { 42.dp.toPx() }
    }
    val blockHeightPx = if (event.toColumn >= 0) {
        (endRect.height / ColumnState.CAPACITY.toFloat() - with(density) { 4.dp.toPx() }).coerceAtLeast(18f)
    } else {
        with(density) { 38.dp.toPx() }
    }
    val blockW = with(density) { blockWidthPx.toDp() }
    val blockH = with(density) { blockHeightPx.toDp() }
    val visibleStackCount = event.count.coerceIn(1, 3)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .offset {
                    val totalH = blockHeightPx * visibleStackCount
                    IntOffset(
                        x = (curX - blockWidthPx / 2f).roundToInt(),
                        y = (arcY - totalH / 2f).roundToInt()
                    )
                }
                .graphicsLayer {
                    rotationZ = tiltDeg
                    scaleX = stretchScale
                    scaleY = 1f / (1f + (stretchScale - 1f) * 0.35f)
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            repeat(visibleStackCount) {
                JellyBlock(
                    color = event.color,
                    isLifted = true,
                    modifier = Modifier.size(width = blockW, height = blockH)
                )
            }
        }
    }
}

/**
 * Radial sparkle + glossy candy droplet burst triggered when a column locks 7/7 sorted!
 */
@Composable
fun ColumnSparkleBurst(
    burstSeq: Int,
    columnIndex: Int?,
    columnBounds: Map<Int, Rect>,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    if (burstSeq <= 0 || columnIndex == null || reducedMotion) return
    val rect = columnBounds[columnIndex] ?: return

    val progress = remember(burstSeq) { Animatable(0f) }
    LaunchedEffect(burstSeq) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 720, easing = FastOutSlowInEasing))
    }

    val p = progress.value
    if (p <= 0f || p >= 1f) return

    val particles = remember(burstSeq) {
        val colors = listOf(GoldCoin, Color.White, CandyGreenTop, CandyAmberTop, CandyPinkTop, CandyBlueTop)
        List(18) { i ->
            val angle = (i.toFloat() / 18f) * (2f * PI.toFloat()) + (i % 3) * 0.14f
            val dist = 56f + (i % 4) * 32f
            val sz = 7f + (i % 3) * 4.5f
            Triple(angle, dist, colors[i % colors.size] to sz)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(rect.center.x, rect.top + rect.height * 0.35f)
        val alpha = (1f - p).coerceIn(0f, 1f)

        drawCircle(
            color = GoldCoin.copy(alpha = alpha * 0.65f),
            radius = rect.width * (0.4f + p * 1.15f),
            center = origin,
            style = Stroke(width = (8f * (1f - p)).coerceAtLeast(1.5f))
        )

        particles.forEachIndexed { idx, (angle, dist, colorAndSize) ->
            val (col, baseSize) = colorAndSize
            val r = dist * (0.15f + p * 1.35f)
            val gravity = p * p * 48f
            val px = origin.x + cos(angle) * r
            val py = origin.y + sin(angle) * r + gravity
            val curSize = baseSize * (1f - p * 0.45f)

            if (idx % 2 == 0) {
                val starPath = Path().apply {
                    moveTo(px, py - curSize)
                    lineTo(px + curSize * 0.32f, py - curSize * 0.32f)
                    lineTo(px + curSize, py)
                    lineTo(px + curSize * 0.32f, py + curSize * 0.32f)
                    lineTo(px, py + curSize)
                    lineTo(px - curSize * 0.32f, py + curSize * 0.32f)
                    lineTo(px - curSize, py)
                    lineTo(px - curSize * 0.32f, py - curSize * 0.32f)
                    close()
                }
                rotate(degrees = p * 140f + idx * 20f, pivot = Offset(px, py)) {
                    drawPath(starPath, color = col.copy(alpha = alpha))
                }
            } else {
                drawCircle(
                    color = col.copy(alpha = alpha),
                    radius = curSize * 0.55f,
                    center = Offset(px, py)
                )
            }
        }
    }
}

private data class ConfettiPiece(
    val xFraction: Float,
    val startYOffset: Float,
    val speed: Float,
    val swayAmplitude: Float,
    val swayFreq: Float,
    val widthDp: Float,
    val heightDp: Float,
    val color: Color,
    val initialAngle: Float,
    val spinSpeed: Float
)

/**
 * Celebratory falling candy confetti shower for Level Complete!
 */
@Composable
fun VictoryConfettiOverlay(modifier: Modifier = Modifier) {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return

    val pieces = remember {
        val palette = listOf(GoldCoin, CandyPinkTop, CandyGreenTop, CandyBlueTop, CandyRedTop, CandyAmberTop, Color.White)
        List(44) { idx ->
            val seed = (idx * 73 + 19) % 97
            ConfettiPiece(
                xFraction = ((idx * 29 + 11) % 100) / 100f,
                startYOffset = -((seed % 40) / 40f),
                speed = 0.55f + (idx % 5) * 0.14f,
                swayAmplitude = 18f + (idx % 4) * 10f,
                swayFreq = 2f + (idx % 3),
                widthDp = 7f + (idx % 3) * 3f,
                heightDp = 12f + (idx % 4) * 3.5f,
                color = palette[idx % palette.size],
                initialAngle = (idx * 37f) % 360f,
                spinSpeed = if (idx % 2 == 0) 240f else -210f
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "victoryConfetti")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 3600, easing = LinearEasing), RepeatMode.Restart),
        label = "confettiPhase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        pieces.forEach { piece ->
            val rawY = (piece.startYOffset + phase * piece.speed * 1.85f) % 1.25f
            val y = (rawY - 0.12f) * size.height
            val x = piece.xFraction * size.width +
                sin(phase * 2f * PI.toFloat() * piece.swayFreq + piece.initialAngle) * piece.swayAmplitude
            val w = piece.widthDp.dp.toPx()
            val h = piece.heightDp.dp.toPx()
            val angle = piece.initialAngle + phase * piece.spinSpeed

            rotate(degrees = angle, pivot = Offset(x, y)) {
                drawRoundRect(
                    color = piece.color.copy(alpha = 0.90f),
                    topLeft = Offset(x - w / 2f, y - h / 2f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(w * 0.35f, w * 0.35f)
                )
            }
        }
    }
}
