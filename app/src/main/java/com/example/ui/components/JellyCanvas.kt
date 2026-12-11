package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.JellyColor
import com.example.model.JellyShape
import com.example.model.MockAdState
import com.example.model.RewardedAdAction
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CreamWell
import com.example.ui.theme.DynaPuffFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceDeep
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.OnCreamWell
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SourceCodeProFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Glossy 3D translucent candy jelly block rendered with Jetpack Compose Canvas.
 * Matches the Stitch jelly specification: vertical candy gradient, specular rim highlight,
 * internal bubbles, colorblind-accessible geometric symbol, and squishy bounce physics.
 */
@Composable
fun JellyBlock(
    color: JellyColor,
    modifier: Modifier = Modifier,
    isLifted: Boolean = false,
    isSmashHighlight: Boolean = false,
    landedSeq: Int = 0,
    cornerRadiusDp: Dp = 10.dp
) {
    val reducedMotion = LocalReducedMotion.current
    val liftOffset by animateDpAsState(
        targetValue = if (isLifted && !reducedMotion) (-9).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "jellyLift"
    )

    // Gentle floating bob when lifted/selected
    val bobDp = if (isLifted && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "jellyBob")
        val bob by infinite.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "bobY"
        )
        bob.dp
    } else 0.dp

    // Juicy squash-and-stretch jiggle when a jelly lands into this slot
    val squashX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }
    LaunchedEffect(landedSeq) {
        if (landedSeq > 0 && !reducedMotion) {
            squashX.snapTo(1.22f)
            squashY.snapTo(0.76f)
            launch {
                squashX.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                squashY.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    val topCol = remember(color) { Color(color.topHex) }
    val botCol = remember(color) { Color(color.bottomHex) }
    val rimCol = remember(color) { Color(color.rimHex) }
    val symbolCol = remember(color) { if (color.darkSymbol) RoyalDeep else Color.White }

    Canvas(
        modifier = modifier
            .offset(y = liftOffset + bobDp)
            .graphicsLayer {
                scaleX = squashX.value * (if (isLifted && !reducedMotion) 1.04f else 1f)
                scaleY = squashY.value * (if (isLifted && !reducedMotion) 1.04f else 1f)
                transformOrigin = TransformOrigin(0.5f, 0.92f)
            }
            .semantics { contentDescription = "${color.displayName} jelly" }
    ) {
        val w = size.width
        val h = size.height
        val cr = min(cornerRadiusDp.toPx(), min(w, h) * 0.34f)
        val inset = 1.5.dp.toPx()

        // Outer soft drop shadow
        drawRoundRect(
            color = RoyalDeep.copy(alpha = 0.42f),
            topLeft = Offset(inset, inset + 2.5.dp.toPx()),
            size = Size(w - inset * 2, h - inset * 2),
            cornerRadius = CornerRadius(cr, cr)
        )

        // Main glossy vertical gradient body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(topCol, botCol)),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2, h - inset * 2),
            cornerRadius = CornerRadius(cr, cr)
        )

        // Inner bottom candy depth bounce
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.16f)),
                startY = h * 0.65f,
                endY = h
            ),
            topLeft = Offset(inset + 2f, h * 0.65f),
            size = Size(w - (inset + 2f) * 2, h * 0.32f),
            cornerRadius = CornerRadius(cr * 0.7f, cr * 0.7f)
        )

        // Specular top-left candy gloss highlight
        drawRoundRect(
            color = Color.White.copy(alpha = 0.44f),
            topLeft = Offset(w * 0.14f, h * 0.11f),
            size = Size(w * 0.62f, h * 0.20f),
            cornerRadius = CornerRadius(h * 0.12f, h * 0.12f)
        )
        // Tiny jelly air bubbles
        drawCircle(
            color = Color.White.copy(alpha = 0.34f),
            radius = min(w, h) * 0.06f,
            center = Offset(w * 0.80f, h * 0.25f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.24f),
            radius = min(w, h) * 0.042f,
            center = Offset(w * 0.22f, h * 0.74f)
        )

        // Crisp glossy candy rim stroke
        drawRoundRect(
            color = if (isSmashHighlight) GoldCoin else rimCol.copy(alpha = 0.92f),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2, h - inset * 2),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(width = if (isSmashHighlight || isLifted) 2.5.dp.toPx() else 1.5.dp.toPx())
        )

        // Colorblind accessibility shape mark centered cleanly inside the jelly
        val cx = w * 0.5f
        val cy = h * 0.54f
        val sr = min(w, h) * 0.23f

        when (color.shape) {
            JellyShape.CIRCLE -> {
                drawCircle(
                    color = symbolCol.copy(alpha = 0.94f),
                    radius = sr,
                    center = Offset(cx, cy)
                )
            }
            JellyShape.SQUARE -> {
                val side = sr * 1.75f
                drawRoundRect(
                    color = symbolCol.copy(alpha = 0.94f),
                    topLeft = Offset(cx - side / 2f, cy - side / 2f),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(side * 0.22f, side * 0.22f)
                )
            }
            JellyShape.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(cx, cy - sr * 1.15f)
                    lineTo(cx + sr * 1.1f, cy + sr * 0.85f)
                    lineTo(cx - sr * 1.1f, cy + sr * 0.85f)
                    close()
                }
                drawPath(path, color = symbolCol.copy(alpha = 0.95f))
            }
            JellyShape.DIAMOND -> {
                val path = Path().apply {
                    moveTo(cx, cy - sr * 1.18f)
                    lineTo(cx + sr * 1.05f, cy)
                    lineTo(cx, cy + sr * 1.18f)
                    lineTo(cx - sr * 1.05f, cy)
                    close()
                }
                drawPath(path, color = symbolCol.copy(alpha = 0.95f))
            }
            JellyShape.STAR -> {
                val path = Path()
                val points = 5
                val outerR = sr * 1.24f
                val innerR = sr * 0.54f
                for (i in 0 until points * 2) {
                    val angle = -PI / 2.0 + i * PI / points
                    val radius = if (i % 2 == 0) outerR else innerR
                    val px = cx + (cos(angle) * radius).toFloat()
                    val py = cy + (sin(angle) * radius).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = symbolCol.copy(alpha = 0.95f))
            }
            JellyShape.HEART -> {
                val path = Path().apply {
                    moveTo(cx, cy + sr * 0.95f)
                    cubicTo(
                        cx - sr * 1.45f, cy + sr * 0.1f,
                        cx - sr * 1.15f, cy - sr * 1.05f,
                        cx, cy - sr * 0.28f
                    )
                    cubicTo(
                        cx + sr * 1.15f, cy - sr * 1.05f,
                        cx + sr * 1.45f, cy + sr * 0.1f,
                        cx, cy + sr * 0.95f
                    )
                    close()
                }
                drawPath(path, color = symbolCol.copy(alpha = 0.95f))
            }
        }
    }
}

@Composable
fun FrozenColumnOverlay(
    movesRemaining: Int,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        IceCyan.copy(alpha = 0.52f),
                        IceDeep.copy(alpha = 0.36f),
                        IceCyan.copy(alpha = 0.56f)
                    )
                )
            )
            .border(2.dp, Color.White.copy(alpha = 0.85f), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Diagonal crystal ice reflections
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(0f, size.height * 0.22f),
                end = Offset(size.width * 0.65f, 0f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.32f),
                start = Offset(size.width * 0.2f, size.height * 0.72f),
                end = Offset(size.width, size.height * 0.48f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AcUnit,
                contentDescription = "Frozen column",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(IceDeep)
                    .border(2.dp, Color.White, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$movesRemaining",
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Local simulated ad preview (Zero network calls). Enforces Families Policy under-13 non-personalized tag.
 */
@Composable
fun MockAdOverlay(
    adState: MockAdState,
    isUnder13: Boolean,
    onRewardComplete: (RewardedAdAction) -> Unit,
    onInterstitialComplete: () -> Unit,
    onCancelRewarded: () -> Unit
) {
    when (adState) {
        MockAdState.None -> Unit
        is MockAdState.Rewarded -> {
            val totalSeconds = 4
            var secondsLeft by remember(adState) { mutableIntStateOf(totalSeconds) }
            LaunchedEffect(adState) {
                while (secondsLeft > 0) {
                    delay(1000L)
                    secondsLeft--
                }
            }
            CandyModalShell(
                title = adState.title,
                headerSubtitle = if (isUnder13) "Family-Safe Simulated Reward Video" else "Simulated Reward Video",
                onDismiss = if (secondsLeft == 0) ({ onRewardComplete(adState.action) }) else onCancelRewarded
            ) {
                CreamWellCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(listOf(CandyAmberTop, GoldCoin))
                                )
                                .border(3.dp, RoyalDeep, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (secondsLeft == 0) Icons.Rounded.Verified else Icons.Rounded.PlayCircle,
                                contentDescription = "Reward video preview",
                                tint = RoyalDeep,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (secondsLeft == 0) "Reward Ready!" else "Reward unlocks in ${secondsLeft}s",
                            fontFamily = DynaPuffFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = OnCreamWell
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = adState.rewardLabel,
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = OnCreamWell.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (totalSeconds - secondsLeft).toFloat() / totalSeconds.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFF0A8A0A),
                            trackColor = Color(0xFFDAD0EB)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isUnder13) {
                                "Non-personalized local demo preview (Under-13 mode)"
                            } else {
                                "Local offline demo preview — no network required"
                            },
                            fontFamily = RubikFamily,
                            fontSize = 11.sp,
                            color = OnCreamWell.copy(alpha = 0.62f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                GlossyButton(
                    text = if (secondsLeft == 0) "CLAIM REWARD" else "WAIT (${secondsLeft}s)...",
                    onClick = { onRewardComplete(adState.action) },
                    enabled = secondsLeft == 0,
                    style = CandyStyle.GREEN,
                    testTag = "claim_reward_video_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        is MockAdState.Interstitial -> {
            val totalSeconds = 3
            var secondsLeft by remember(adState) { mutableIntStateOf(totalSeconds) }
            LaunchedEffect(adState) {
                while (secondsLeft > 0) {
                    delay(1000L)
                    secondsLeft--
                }
            }
            CandyModalShell(
                title = "Quick Break",
                headerSubtitle = if (isUnder13) "Family-Safe Non-Personalized Break" else "Simulated Interstitial Break",
                onDismiss = if (secondsLeft == 0) onInterstitialComplete else null,
                showCloseButton = secondsLeft == 0
            ) {
                CreamWellCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Thanks for playing Jelly Sort!",
                            fontFamily = DynaPuffFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = OnCreamWell,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Remove breaks anytime with the No Ads pack in the Shop.",
                            fontFamily = RubikFamily,
                            fontSize = 13.sp,
                            color = OnCreamWell.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (totalSeconds - secondsLeft).toFloat() / totalSeconds.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFF5203DD),
                            trackColor = Color(0xFFDAD0EB)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                GlossyButton(
                    text = if (secondsLeft == 0) "CONTINUE" else "SKIP IN ${secondsLeft}s",
                    onClick = onInterstitialComplete,
                    enabled = secondsLeft == 0,
                    style = CandyStyle.BLUE,
                    testTag = "continue_interstitial_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
