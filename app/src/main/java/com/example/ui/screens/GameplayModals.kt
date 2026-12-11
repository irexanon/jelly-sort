package com.example.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.LevelGenerator
import com.example.model.BoosterType
import com.example.model.LevelCompleteSummary
import com.example.model.PlayerState
import com.example.ui.components.CandyMeadowBackground
import com.example.ui.components.CandyModalShell
import com.example.ui.components.CandyStyle
import com.example.ui.components.CreamWellCard
import com.example.ui.components.GlossyButton
import com.example.ui.components.GlossyCircleButton
import com.example.ui.components.StrokedText
import com.example.ui.theme.CandyAmber
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CandyBlue
import com.example.ui.theme.CandyBlueTop
import com.example.ui.theme.CandyGreen
import com.example.ui.theme.CandyGreenTop
import com.example.ui.theme.CandyRed
import com.example.ui.theme.CandyRedTop
import com.example.ui.theme.CreamWell
import com.example.ui.theme.DynaPuffFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.OnCandyAmber
import com.example.ui.theme.OnCreamWell
import com.example.ui.theme.PrimaryAmethyst
import com.example.ui.theme.RoyalBackdrop
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalRim
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.SurfaceContainer
import kotlinx.coroutines.delay

/**
 * Matches stitch_jelly_saga_ui_ux_design/level_start/code.html
 */
@Composable
fun LevelStartModal(
    level: Int,
    playerState: PlayerState,
    onPlay: (Set<BoosterType>) -> Unit,
    onDismiss: () -> Unit
) {
    val previewCfg = remember(level) { LevelGenerator.generateLevel(level) }
    var selectedBoosters by remember(level) { mutableStateOf(emptySet<BoosterType>()) }

    CandyModalShell(
        title = "Level $level",
        headerColor = if (previewCfg.isHard) CandyRed else PrimaryAmethyst,
        onDismiss = onDismiss
    ) {
        // Cream Well: Goal + 3-Star Targets
        CreamWellCard(padding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PrimaryAmethyst)
                        .border(2.dp, RoyalRim, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Sort ${previewCfg.colorCount} columns",
                        fontFamily = DynaPuffFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = OnCreamWell
                    )
                    Text(
                        text = "${previewCfg.moveLimit} Moves${if (previewCfg.isHard) " • Hard 2X Coins" else ""}",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (previewCfg.isHard) CandyRed else OnCreamWell.copy(alpha = 0.72f)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFDAD0EB), thickness = 1.dp)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StarTargetBox(stars = 1, label = "Clear", modifier = Modifier.weight(1f))
                StarTargetBox(stars = 2, label = "${previewCfg.star2MinMovesLeft}+ left", modifier = Modifier.weight(1f))
                StarTargetBox(stars = 3, label = "${previewCfg.star3MinMovesLeft}+ left", modifier = Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(14.dp))

        StrokedText(
            text = "Select Boosters",
            fontSize = 17.sp,
            color = Color.White,
            strokeWidthPx = 5f
        )

        Spacer(Modifier.height(10.dp))

        // 3 Glossy Square Dark-Purple Booster Tiles (matches Stitch level_start)
        val options = listOf(
            Triple(BoosterType.SHUFFLE, "Shuffle", Icons.Rounded.Shuffle),
            Triple(BoosterType.SMASH, "Extra Tray", Icons.Rounded.Inventory2),
            Triple(BoosterType.WAND, "Wand", Icons.Rounded.AutoFixHigh)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            options.forEach { (booster, label, icon) ->
                val count = playerState.boosters[booster] ?: 0
                val chosen = booster in selectedBoosters
                val tileShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pre_booster_${booster.name.lowercase()}")
                        .clickable(enabled = count > 0) {
                            selectedBoosters = if (chosen) selectedBoosters - booster else selectedBoosters + booster
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, end = 4.dp)
                            .clip(tileShape)
                            .background(
                                if (chosen) {
                                    Brush.verticalGradient(listOf(CandyBlueTop, CandyBlue))
                                } else {
                                    Brush.verticalGradient(listOf(Color(0xFF422C80), RoyalBackdrop))
                                }
                            )
                            .border(
                                width = if (chosen) 3.dp else 2.dp,
                                color = if (chosen) GoldCoin else CreamWell,
                                shape = tileShape
                            )
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (count > 0) Color.White else Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = label,
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    // Top-right badge (green checkmark when selected, red count otherwise)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(if (chosen) CandyGreen else CandyRed)
                            .border(2.dp, CreamWell, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (chosen) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = "$count",
                                fontFamily = SourceCodeProFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        GlossyButton(
            text = "Play",
            onClick = { onPlay(selectedBoosters) },
            style = CandyStyle.GREEN,
            icon = Icons.Rounded.PlayArrow,
            fontSize = 21.sp,
            testTag = "level_start_play_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StarTargetBox(stars: Int, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                repeat(stars) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                fontFamily = SourceCodeProFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = OnCreamWell,
                maxLines = 1
            )
        }
    }
}

/**
 * Matches stitch_jelly_saga_ui_ux_design/hard_level_warning/code.html — full-screen dramatic warning!
 */
@Composable
fun HardLevelWarningModal(
    level: Int,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CandyMeadowBackground(darkenAlpha = 0.62f, blurred = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: centered Level pill + close X on right
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalDeep,
                    border = BorderStroke(2.5.dp, GoldCoin),
                    shadowElevation = 8.dp,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    StrokedText(
                        text = "Level $level",
                        fontSize = 18.sp,
                        color = Color.White,
                        strokeWidthPx = 4f,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                    )
                }

                GlossyCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Back",
                    onClick = onDismiss,
                    style = CandyStyle.RED,
                    size = 44.dp,
                    iconSize = 22.dp,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }

            // Center Fiery Mascot + Tilted Crimson Banner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 380.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(216.dp)
                        .shadow(24.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .border(4.dp, GoldCoin, RoundedCornerShape(32.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hard_warning_mascot_1797003997427),
                        contentDescription = "Fiery red jelly bear mascot",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Slightly tilted crimson HARD LEVEL plaque
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .rotate(-2f),
                    shape = RoundedCornerShape(24.dp),
                    color = CandyRed,
                    border = BorderStroke(4.dp, GoldCoin),
                    shadowElevation = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(CandyRedTop, CandyRed)))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = GoldCoin,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        StrokedText(
                            text = "HARD LEVEL",
                            fontSize = 30.sp,
                            color = Color.White,
                            strokeWidthPx = 7f
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = GoldCoin,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                StrokedText(
                    text = "Fewer moves and locked columns ahead! Bring your boosters for 2X coin rewards.",
                    fontSize = 15.sp,
                    color = CreamWell,
                    strokeWidthPx = 4f,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3
                )
            }

            // Bottom Full-Width Glossy Green Start Level Button
            GlossyButton(
                text = "Start Level",
                onClick = onAccept,
                style = CandyStyle.GREEN,
                icon = Icons.Rounded.PlayArrow,
                fontSize = 22.sp,
                testTag = "hard_warning_accept_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
            )
        }
    }
}

@Composable
fun BoosterTutorialModal(
    booster: BoosterType,
    onGotIt: () -> Unit
) {
    CandyModalShell(
        title = "${booster.title} Booster",
        headerSubtitle = "First-Time Power-Up Tip",
        onDismiss = onGotIt
    ) {
        CreamWellCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val icon = when (booster) {
                    BoosterType.SHUFFLE -> Icons.Rounded.Shuffle
                    BoosterType.UNDO -> Icons.AutoMirrored.Rounded.Undo
                    BoosterType.SMASH -> Icons.Rounded.Gavel
                    BoosterType.WAND -> Icons.Rounded.AutoFixHigh
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(CandyBlueTop, CandyBlue)))
                        .border(3.dp, GoldCoin, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = booster.tutorialBody,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = OnCreamWell,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        GlossyButton(
            text = "Use ${booster.title}",
            onClick = onGotIt,
            style = CandyStyle.GREEN,
            testTag = "booster_tutorial_confirm_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Matches stitch_jelly_saga_ui_ux_design/level_complete/code.html — full-screen celebratory layout!
 */
@Composable
fun LevelCompleteModal(
    summary: LevelCompleteSummary,
    onWatchDoubleCoins: () -> Unit,
    onNextLevel: () -> Unit,
    onBackToMap: () -> Unit
) {
    var revealedCoins by remember(summary.totalCoins) { mutableIntStateOf(0) }
    LaunchedEffect(summary.totalCoins) {
        delay(120L)
        revealedCoins = summary.totalCoins
    }
    val animatedCoins by animateIntAsState(
        targetValue = revealedCoins,
        animationSpec = tween(durationMillis = 700),
        label = "coinCountUp"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        CandyMeadowBackground(darkenAlpha = 0.50f, blurred = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Map shortcut + 3 Giant Celebratory Stars + Well Done!
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    GlossyCircleButton(
                        icon = Icons.Rounded.Home,
                        contentDescription = "Back to Map",
                        onClick = onBackToMap,
                        style = CandyStyle.BLUE,
                        size = 44.dp,
                        iconSize = 22.dp,
                        testTag = "victory_map_button",
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalDeep.copy(alpha = 0.85f),
                        border = BorderStroke(2.dp, RoyalRim),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = if (summary.isHard) "LEVEL ${summary.level} • HARD CLEAR" else "LEVEL ${summary.level} CLEAR",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = CreamWell,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 3 Large Golden Stars (center elevated & larger)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    for (s in 1..3) {
                        val earned = s <= summary.starsEarned
                        val size = if (s == 2) 70.dp else 54.dp
                        val lift = if (s == 2) (-8).dp else 0.dp
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = if (earned) "Earned star" else "Empty star",
                            tint = if (earned) GoldCoin else Color(0xFF4B3D78),
                            modifier = Modifier
                                .size(size)
                                .offset(y = lift)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                StrokedText(
                    text = "Well Done!",
                    fontSize = 36.sp,
                    color = GoldCoin,
                    strokeWidthPx = 8f
                )
            }

            // Centerpiece: Large Golden-Bordered Trophy Card + Glossy Crimson Coin Reward Plaque
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 380.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .shadow(24.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .border(4.dp, GoldCoin, RoundedCornerShape(32.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_victory_trophy_1797003993996),
                        contentDescription = "Golden Jelly Trophy",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Glossy Crimson Coin Reward Plaque (matches Stitch bg-candy-red border-4 border-cream-well)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CandyRed,
                    border = BorderStroke(4.dp, CreamWell),
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(CandyRedTop, CandyRed)))
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (summary.doubled) "2X COINS CLAIMED!" else "EARN COINS",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = CreamWell
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = GoldCoin,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            StrokedText(
                                text = "+$animatedCoins",
                                fontSize = 36.sp,
                                color = Color.White,
                                strokeWidthPx = 7f
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Base ${summary.baseCoins} • Stars +${summary.starCoins} • Combo +${summary.comboBonusCoins} • Piggy +10",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = CreamWell.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Bottom 2-Column Footer: 2X Coins (Amber) + Claim / Next (Green)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!summary.doubled) {
                    GlossyButton(
                        text = "2X Coins",
                        subLabel = "Watch video",
                        onClick = onWatchDoubleCoins,
                        style = CandyStyle.AMBER,
                        icon = Icons.Rounded.PlayCircle,
                        fontSize = 16.sp,
                        testTag = "victory_double_coins_button",
                        modifier = Modifier.weight(1f)
                    )
                }
                GlossyButton(
                    text = if (summary.level < PlayerState.TOTAL_LEVELS) "Claim" else "All Clear!",
                    subLabel = if (summary.level < PlayerState.TOTAL_LEVELS) "Next Level" else "Back to Map",
                    onClick = onNextLevel,
                    style = CandyStyle.GREEN,
                    icon = Icons.Rounded.PlayArrow,
                    fontSize = 18.sp,
                    testTag = "victory_next_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Matches stitch_jelly_saga_ui_ux_design/level_failed/code.html
 */
@Composable
fun LevelFailedModal(
    level: Int,
    coins: Int,
    onWatchVideoForMoves: () -> Unit,
    onBuyMovesWithCoins: () -> Unit,
    onTryAgain: () -> Unit,
    onQuitToMap: () -> Unit
) {
    CandyModalShell(
        title = "Level $level",
        headerColor = PrimaryAmethyst,
        onDismiss = onQuitToMap,
        showCloseButton = true
    ) {
        // Cream Well: Giant Broken Heart + "-1"
        CreamWellCard(padding = PaddingValues(vertical = 22.dp, horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.HeartBroken,
                    contentDescription = "Lost life",
                    tint = CandyRed,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "-1",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 40.sp,
                    color = CandyRed
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Out of moves — add +5 Moves to keep playing!",
                fontFamily = RubikFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = OnCreamWell.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(14.dp))

        StrokedText(
            text = "You failed!",
            fontSize = 26.sp,
            color = Color.White,
            strokeWidthPx = 6f
        )

        Spacer(Modifier.height(14.dp))

        // Glossy Amber Coin Continue + Glossy Blue Free Video Continue
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlossyButton(
                text = "120",
                subLabel = "+5 Moves",
                onClick = onBuyMovesWithCoins,
                enabled = coins >= 120,
                style = CandyStyle.AMBER,
                icon = Icons.Rounded.MonetizationOn,
                fontSize = 16.sp,
                testTag = "failed_buy_moves_button",
                modifier = Modifier.weight(1f)
            )
            GlossyButton(
                text = "Free +5",
                subLabel = "Watch video",
                onClick = onWatchVideoForMoves,
                style = CandyStyle.BLUE,
                icon = Icons.Rounded.PlayCircle,
                fontSize = 16.sp,
                testTag = "failed_watch_video_moves_button",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Big Glossy Green Try Again (matches Stitch level_failed primary CTA)
        GlossyButton(
            text = "Try Again",
            onClick = onTryAgain,
            style = CandyStyle.GREEN,
            icon = Icons.Rounded.Refresh,
            fontSize = 20.sp,
            testTag = "failed_retry_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Matches stitch_jelly_saga_ui_ux_design/level_failed_refill_lives/code.html AND out_of_lives/code.html!
 */
@Composable
fun LivesRefillModal(
    isOutOfLives: Boolean,
    playerState: PlayerState,
    nowMs: Long,
    onWatchVideoForLife: () -> Unit,
    onRefillFullWithCoins: () -> Unit,
    onDismiss: () -> Unit
) {
    val nextLifeCountdown = remember(playerState.lives, playerState.lastLifeRegenMs, nowMs) {
        if (playerState.lives >= PlayerState.MAX_LIVES) "FULL"
        else {
            val elapsed = (nowMs - playerState.lastLifeRegenMs).coerceAtLeast(0L)
            formatMmSs(PlayerState.LIFE_REGEN_INTERVAL_MS - (elapsed % PlayerState.LIFE_REGEN_INTERVAL_MS))
        }
    }

    CandyModalShell(
        title = if (isOutOfLives) "Out of Lives" else "Refill Lives",
        headerColor = PrimaryAmethyst,
        onDismiss = onDismiss
    ) {
        // Cream Well: 5-Heart Visual Row (matches Stitch exact 5 hearts row!)
        CreamWellCard(padding = PaddingValues(vertical = 18.dp, horizontal = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..PlayerState.MAX_LIVES) {
                    val filled = i <= playerState.lives
                    Icon(
                        imageVector = if (filled) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (filled) "Full life" else "Empty life",
                        tint = if (filled) CandyRed else Color(0xFF9C8FB3),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${playerState.lives} / ${PlayerState.MAX_LIVES} Lives",
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = if (playerState.lives == 0) CandyRed else OnCreamWell,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))

        if (playerState.lives < PlayerState.MAX_LIVES) {
            if (!isOutOfLives) {
                StrokedText(
                    text = "Next life in",
                    fontSize = 16.sp,
                    color = Color.White,
                    strokeWidthPx = 4f
                )
                Spacer(Modifier.height(6.dp))
            }

            // Timer Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isOutOfLives) RoyalDeep else CreamWell,
                border = BorderStroke(2.dp, if (isOutOfLives) RoyalRim else RoyalRim)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (isOutOfLives) GoldCoin else CandyAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isOutOfLives) "Next life in $nextLifeCountdown" else nextLifeCountdown,
                        fontFamily = SourceCodeProFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (isOutOfLives) Color.White else OnCreamWell
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (isOutOfLives) {
                // Out of Lives stacked Stitch buttons + underlined Wait link
                GlossyButton(
                    text = "Watch video for 1 life",
                    onClick = onWatchVideoForLife,
                    style = CandyStyle.AMBER,
                    icon = Icons.Rounded.PlayCircle,
                    fontSize = 16.sp,
                    testTag = "lives_watch_video_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                GlossyButton(
                    text = "Refill 5 Lives • 200",
                    onClick = onRefillFullWithCoins,
                    enabled = playerState.coins >= 200,
                    style = CandyStyle.GREEN,
                    icon = Icons.Rounded.MonetizationOn,
                    fontSize = 16.sp,
                    testTag = "lives_refill_coins_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Wait",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CreamWell,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                )
            } else {
                // Refill Lives 2-column Stitch footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlossyButton(
                        text = "+1",
                        subLabel = "Free Life",
                        onClick = onWatchVideoForLife,
                        style = CandyStyle.AMBER,
                        icon = Icons.Rounded.PlayCircle,
                        fontSize = 17.sp,
                        testTag = "lives_watch_video_button",
                        modifier = Modifier.weight(1f)
                    )
                    GlossyButton(
                        text = "200",
                        subLabel = "Refill All",
                        onClick = onRefillFullWithCoins,
                        enabled = playerState.coins >= 200,
                        style = CandyStyle.GREEN,
                        icon = Icons.Rounded.MonetizationOn,
                        fontSize = 17.sp,
                        testTag = "lives_refill_coins_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            StrokedText(
                text = "Your hearts are full!",
                fontSize = 18.sp,
                color = GoldCoin,
                strokeWidthPx = 4f
            )
            Spacer(Modifier.height(12.dp))
            GlossyButton(
                text = "Back to Game",
                onClick = onDismiss,
                style = CandyStyle.GREEN,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Matches stitch_jelly_saga_ui_ux_design/power_up_shop/code.html — clean spotlight + 4-booster selector + 2-column footer!
 */
@Composable
fun PowerUpShopModal(
    playerState: PlayerState,
    onBuyWithCoins: (BoosterType) -> Unit,
    onWatchAdForBooster: (BoosterType) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedBooster by remember { mutableStateOf(BoosterType.SHUFFLE) }
    val ownedCount = playerState.boosters[selectedBooster] ?: 0
    val boosterIcon = when (selectedBooster) {
        BoosterType.SHUFFLE -> Icons.Rounded.Shuffle
        BoosterType.UNDO -> Icons.AutoMirrored.Rounded.Undo
        BoosterType.SMASH -> Icons.Rounded.Gavel
        BoosterType.WAND -> Icons.Rounded.AutoFixHigh
    }

    CandyModalShell(
        title = "Power Ups",
        headerColor = PrimaryAmethyst,
        onDismiss = onDismiss
    ) {
        // 4 Glossy Booster Selector Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BoosterType.entries.forEach { booster ->
                val active = booster == selectedBooster
                val count = playerState.boosters[booster] ?: 0
                val icon = when (booster) {
                    BoosterType.SHUFFLE -> Icons.Rounded.Shuffle
                    BoosterType.UNDO -> Icons.AutoMirrored.Rounded.Undo
                    BoosterType.SMASH -> Icons.Rounded.Gavel
                    BoosterType.WAND -> Icons.Rounded.AutoFixHigh
                }
                val shape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("powerup_tab_${booster.name.lowercase()}")
                        .clickable { selectedBooster = booster }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, end = 2.dp)
                            .clip(shape)
                            .background(
                                if (active) Brush.verticalGradient(listOf(CandyBlueTop, CandyBlue))
                                else Brush.verticalGradient(listOf(Color(0xFF422C80), RoyalBackdrop))
                            )
                            .border(
                                width = if (active) 2.5.dp else 1.5.dp,
                                color = if (active) GoldCoin else CreamWell.copy(alpha = 0.7f),
                                shape = shape
                            )
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = booster.title,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = booster.title,
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (count > 0) CandyRed else CandyAmberTop)
                            .border(1.5.dp, CreamWell, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$count",
                            fontFamily = SourceCodeProFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = if (count > 0) Color.White else OnCandyAmber
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Cream Well Spotlight (exact Stitch power_up_shop centerpiece!)
        CreamWellCard(padding = PaddingValues(vertical = 18.dp, horizontal = 16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(CandyGreenTop, CandyGreen)))
                            .border(3.dp, RoyalRim, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = boosterIcon,
                            contentDescription = selectedBooster.title,
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "+1",
                            fontFamily = DynaPuffFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 34.sp,
                            color = PrimaryAmethyst
                        )
                        Text(
                            text = "Owned: x$ownedCount",
                            fontFamily = SourceCodeProFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = OnCreamWell.copy(alpha = 0.72f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = selectedBooster.shortDescription,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = OnCreamWell,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        StrokedText(
            text = "Get ${selectedBooster.title} Boosters",
            fontSize = 20.sp,
            color = Color.White,
            strokeWidthPx = 5f
        )

        Spacer(Modifier.height(12.dp))

        // 2-Column Stitch Footer: Free +1 (Amber) | Coin Price (Green)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlossyButton(
                text = "Free +1",
                subLabel = "Watch Video",
                onClick = { onWatchAdForBooster(selectedBooster) },
                style = CandyStyle.AMBER,
                icon = Icons.Rounded.PlayCircle,
                fontSize = 15.sp,
                testTag = "powerup_ad_${selectedBooster.name.lowercase()}",
                modifier = Modifier.weight(1f)
            )
            GlossyButton(
                text = "${selectedBooster.coinPrice}",
                subLabel = "Get 1 Power Up",
                onClick = { onBuyWithCoins(selectedBooster) },
                enabled = playerState.coins >= selectedBooster.coinPrice,
                style = CandyStyle.GREEN,
                icon = Icons.Rounded.MonetizationOn,
                fontSize = 16.sp,
                testTag = "powerup_buy_${selectedBooster.name.lowercase()}",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Matches stitch_jelly_saga_ui_ux_design/pause_settings/code.html EXACTLY!
 * Clean 3-column glossy square toggles (Sound / Music / Vibrate), Language 2x2 grid,
 * 3 compact glossy pills (Privacy Policy / Terms & Data / Contact Support),
 * clean Resume/Restart/Home footer — NO cluttered extra card section below Resume!
 */
@Composable
fun PauseSettingsModal(
    inGameplay: Boolean,
    playerState: PlayerState,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenAccountData: () -> Unit,
    onOpenLegal: (title: String, body: String) -> Unit,
    onOpenDevPanel: () -> Unit,
    onRestartLevel: () -> Unit,
    onQuitToMap: () -> Unit,
    onDismiss: () -> Unit
) {
    var versionTaps by remember { mutableIntStateOf(0) }

    CandyModalShell(
        title = "Settings",
        headerColor = PrimaryAmethyst,
        onDismiss = onDismiss,
        topFloatingContent = {
            // Subtle floating top-right Lives pill (matches Stitch pause_settings)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 4.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalBackdrop,
                    border = BorderStroke(2.dp, CreamWell),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Lives",
                            tint = CandyRedTop,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${playerState.lives}",
                            fontFamily = DynaPuffFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) {
        // 1. Cream Well #1: 3-Column Glossy Square Toggle Grid (Sound, Music, Vibrate)
        CreamWellCard(padding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsToggleTile(
                    label = if (playerState.soundEnabled) "Sound On" else "Sound Off",
                    icon = if (playerState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    active = playerState.soundEnabled,
                    onClick = { onToggleSound(!playerState.soundEnabled) },
                    testTag = "settings_sound_toggle",
                    modifier = Modifier.weight(1f)
                )
                SettingsToggleTile(
                    label = if (playerState.musicEnabled) "Music On" else "Music Off",
                    icon = if (playerState.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    active = playerState.musicEnabled,
                    onClick = { onToggleMusic(!playerState.musicEnabled) },
                    testTag = "settings_music_toggle",
                    modifier = Modifier.weight(1f)
                )
                SettingsToggleTile(
                    label = if (playerState.vibrationEnabled) "Vibrate On" else "Vibrate Off",
                    icon = Icons.Rounded.Vibration,
                    active = playerState.vibrationEnabled,
                    onClick = { onToggleVibration(!playerState.vibrationEnabled) },
                    testTag = "settings_vibration_toggle",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // 2. Cream Well #2: Language Selector (2x2 grid matching Stitch pause_settings)
        CreamWellCard(padding = PaddingValues(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = PrimaryAmethyst,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Language",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnCreamWell
                )
            }
            Spacer(Modifier.height(10.dp))

            val langRows = listOf(
                listOf("en" to "English", "ur" to "Urdu"),
                listOf("hi" to "Hindi", "ar" to "Arabic")
            )
            langRows.forEachIndexed { rIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { (code, label) ->
                        val active = playerState.languageCode == code
                        val shape = RoundedCornerShape(14.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(shape)
                                .background(
                                    if (active) Brush.verticalGradient(listOf(CandyBlueTop, CandyBlue))
                                    else Brush.verticalGradient(listOf(SurfaceContainer, SurfaceContainer))
                                )
                                .border(
                                    width = if (active) 2.dp else 1.5.dp,
                                    color = if (active) RoyalRim else Color(0xFFDAD0EB),
                                    shape = shape
                                )
                                .clickable { onSelectLanguage(code) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) Color.White else OnCreamWell
                            )
                        }
                    }
                }
                if (rIdx == 0) Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        // 3. Inline Row of 3 Glossy Candy Pills (NO extra card box!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SettingsInlinePill(
                label = "Privacy Policy",
                topColor = CandyBlueTop,
                bottomColor = CandyBlue,
                textColor = Color.White,
                onClick = {
                    onOpenLegal(
                        "Privacy Policy",
                        "Jelly Sort stores all level progress, coins, boosters, and settings locally on your device. No personal data is shared externally. Under-13 players automatically use Kid-Safe non-personalized mode."
                    )
                },
                modifier = Modifier.weight(1f)
            )
            SettingsInlinePill(
                label = "Account & Data",
                topColor = CandyBlueTop,
                bottomColor = CandyBlue,
                textColor = Color.White,
                onClick = onOpenAccountData,
                modifier = Modifier.weight(1f)
            )
            SettingsInlinePill(
                label = "Contact Support",
                topColor = CandyAmberTop,
                bottomColor = CandyAmber,
                textColor = OnCandyAmber,
                onClick = {
                    onOpenLegal(
                        "Contact Support",
                        "Need help with Jelly Sort v${PlayerState.APP_VERSION}?\nPlayer ID: ${playerState.playerId}\nAll 200 levels are guaranteed solvable. Try Shuffle or Undo boosters anytime!"
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        // 4. Clean Footer Buttons (NO card box below Resume!)
        if (inGameplay) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyButton(
                    text = "Resume",
                    onClick = onDismiss,
                    style = CandyStyle.GREEN,
                    icon = Icons.Rounded.PlayArrow,
                    fontSize = 17.sp,
                    testTag = "pause_resume_button",
                    modifier = Modifier.weight(1.15f)
                )
                GlossyButton(
                    text = "Restart",
                    onClick = onRestartLevel,
                    style = CandyStyle.AMBER,
                    icon = Icons.Rounded.Refresh,
                    fontSize = 16.sp,
                    testTag = "pause_restart_button",
                    modifier = Modifier.weight(0.95f)
                )
            }
            Spacer(Modifier.height(10.dp))
            GlossyButton(
                text = "Home",
                onClick = onQuitToMap,
                style = CandyStyle.RED,
                icon = Icons.Rounded.Home,
                fontSize = 18.sp,
                testTag = "pause_home_button",
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            GlossyButton(
                text = "Home",
                onClick = onDismiss,
                style = CandyStyle.RED,
                icon = Icons.Rounded.Home,
                fontSize = 18.sp,
                testTag = "pause_home_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(8.dp))

        // Subtle Stitch version caption (tap 7x for hidden DEV panel)
        Text(
            text = "Version ${PlayerState.APP_VERSION}",
            fontFamily = SourceCodeProFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = CreamWell.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_version_text")
                .clickable {
                    versionTaps++
                    if (versionTaps >= 7) {
                        versionTaps = 0
                        onOpenDevPanel()
                    }
                }
                .padding(vertical = 2.dp)
        )
    }
}

@Composable
private fun SettingsToggleTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .aspectRatio(1.05f)
            .testTag(testTag)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(if (active) Color(0xFF0E7A20) else Color(0xFF1A103D))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 3.dp)
                .clip(shape)
                .background(
                    if (active) Brush.verticalGradient(listOf(CandyGreenTop, CandyGreen))
                    else Brush.verticalGradient(listOf(Color(0xFF3E2977), RoyalBackdrop))
                )
                .border(2.dp, if (active) CreamWell else RoyalRim, shape)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                fontFamily = RubikFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SettingsInlinePill(
    label: String,
    topColor: Color,
    bottomColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .height(44.dp)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.5.dp, CreamWell.copy(alpha = 0.9f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = RubikFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
