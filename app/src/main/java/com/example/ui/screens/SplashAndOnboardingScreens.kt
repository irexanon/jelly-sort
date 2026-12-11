package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.JellyColor
import com.example.ui.components.CandyMeadowBackground
import com.example.ui.components.CandyModalShell
import com.example.ui.components.CandyStyle
import com.example.ui.components.CreamWellCard
import com.example.ui.components.GlossyButton
import com.example.ui.components.GlossyCircleButton
import com.example.ui.components.JellyBlock
import com.example.ui.components.StrokedText
import com.example.ui.theme.CandyAmber
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CandyBlue
import com.example.ui.theme.CandyGreen
import com.example.ui.theme.CandyGreenTop
import com.example.ui.theme.CreamWell
import com.example.ui.theme.DynaPuffFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalAdaptiveSpec
import com.example.ui.theme.OnCandyAmber
import com.example.ui.theme.OnCreamWell
import com.example.ui.theme.PrimaryAmethyst
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalRim
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SurfaceContainer
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    var targetProgress by remember { mutableFloatStateOf(0.15f) }
    var ready by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(220)
        targetProgress = 0.62f
        delay(350)
        targetProgress = 1f
        delay(300)
        ready = true
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 360),
        label = "splashProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = ready, onClick = onFinished)
    ) {
        CandyMeadowBackground(darkenAlpha = 0.18f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (adaptive.isNarrowPhone) 18.dp else 28.dp,
                    vertical = if (adaptive.isShortHeight) 16.dp else 32.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(if (adaptive.isShortHeight) 6.dp else 12.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val logoSize = adaptive.splashLogoSize
                val logoCorner = if (adaptive.isVeryShortHeight) 24.dp else 36.dp
                Box(
                    modifier = Modifier
                        .size(logoSize)
                        .shadow(16.dp, RoundedCornerShape(logoCorner))
                        .clip(RoundedCornerShape(logoCorner))
                        .border(4.dp, CreamWell, RoundedCornerShape(logoCorner))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_jelly_sort_icon_1797003959514),
                        contentDescription = "Jelly Sort logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(if (adaptive.isShortHeight) 14.dp else 22.dp))

                StrokedText(
                    text = "JELLY SORT",
                    fontSize = when {
                        adaptive.isVeryShortHeight -> 32.sp
                        adaptive.isNarrowPhone -> 36.sp
                        else -> 42.sp
                    },
                    color = GoldCoin,
                    strokeWidthPx = 10f
                )
                Spacer(Modifier.height(6.dp))
                StrokedText(
                    text = "Sweet Color Puzzle Saga",
                    fontSize = if (adaptive.isNarrowPhone || adaptive.isVeryShortHeight) 15.sp else 18.sp,
                    color = CreamWell,
                    strokeWidthPx = 5f
                )
            }

            Spacer(Modifier.height(if (adaptive.isShortHeight) 16.dp else 24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (ready) {
                    GlossyButton(
                        text = "Tap to Play",
                        onClick = onFinished,
                        style = CandyStyle.GREEN,
                        icon = Icons.Rounded.PlayArrow,
                        fontSize = if (adaptive.isNarrowPhone) 18.sp else 20.sp,
                        testTag = "splash_play_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "Loading juicy jellies...",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CreamWell
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .clip(RoundedCornerShape(50))
                            .background(RoyalDeep)
                            .border(2.5.dp, CreamWell, RoundedCornerShape(50))
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0.05f, 1f))
                                .fillMaxSize()
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(listOf(CandyGreenTop, GoldCoin))
                                )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "200 Solvable Levels • Offline Ready",
                    fontFamily = RubikFamily,
                    fontSize = 12.sp,
                    color = CreamWell.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PrivacyConsentScreen(
    onConsentChosen: (personalizedAds: Boolean) -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    var personalizedAds by remember { mutableStateOf(true) }
    var analyticsEnabled by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        CandyMeadowBackground(darkenAlpha = 0.42f, blurred = true)

        CandyModalShell(
            title = "Privacy & Ads",
            headerIcon = Icons.Rounded.Shield,
            onDismiss = null,
            showCloseButton = false
        ) {
            CreamWellCard(padding = PaddingValues(if (adaptive.isNarrowPhone) 12.dp else 16.dp)) {
                Text(
                    text = "We save your saga progress locally on your device and keep Jelly Sort free with optional rewarded videos. Choose your preferences below.",
                    fontFamily = RubikFamily,
                    fontSize = 13.sp,
                    color = OnCreamWell
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFDAD0EB))
                Spacer(Modifier.height(10.dp))

                CandyToggleRow(
                    title = "Personalized Ads",
                    subtitle = "Tailored offers & game rewards",
                    checked = personalizedAds,
                    onToggle = { personalizedAds = !personalizedAds },
                    testTag = "privacy_personalized_toggle"
                )

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFFDAD0EB))
                Spacer(Modifier.height(10.dp))

                CandyToggleRow(
                    title = "Analytics & Crash Logs",
                    subtitle = "Helps fix bugs & balance levels",
                    checked = analyticsEnabled,
                    onToggle = { analyticsEnabled = !analyticsEnabled },
                    testTag = "privacy_analytics_toggle"
                )
            }

            Spacer(Modifier.height(14.dp))

            GlossyButton(
                text = "Accept & Play",
                onClick = { onConsentChosen(personalizedAds) },
                style = CandyStyle.GREEN,
                fontSize = if (adaptive.isNarrowPhone) 17.sp else 19.sp,
                testTag = "privacy_accept_button",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Use Essential Only",
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = CreamWell,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .testTag("privacy_essential_button")
                    .clickable { onConsentChosen(false) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun CandyToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnCreamWell,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = RubikFamily,
                fontSize = 11.sp,
                color = OnCreamWell.copy(alpha = 0.72f)
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(32.dp)
                .testTag(testTag)
                .clip(RoundedCornerShape(50))
                .background(if (checked) CandyGreen else Color(0xFFB5A9C9))
                .border(2.dp, RoyalRim, RoundedCornerShape(50))
                .clickable(onClick = onToggle)
                .padding(horizontal = 4.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(CreamWell)
            )
        }
    }
}

@Composable
fun AgeGateScreen(
    onAgeConfirmed: (ageYears: Int) -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    var selectedAge by remember { mutableIntStateOf(24) }
    val isUnder13 = selectedAge < 13

    Box(modifier = Modifier.fillMaxSize()) {
        CandyMeadowBackground(darkenAlpha = 0.42f, blurred = true)

        CandyModalShell(
            title = "Age Check",
            headerIcon = Icons.Rounded.Cake,
            onDismiss = null,
            showCloseButton = false
        ) {
            CreamWellCard(padding = PaddingValues(if (adaptive.isNarrowPhone) 12.dp else 16.dp)) {
                Text(
                    text = "How old are you?",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = OnCreamWell,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Used only to apply Families & age-appropriate settings. Never shared publicly.",
                    fontFamily = RubikFamily,
                    fontSize = 12.sp,
                    color = OnCreamWell.copy(alpha = 0.76f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyCircleButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = "Decrease age",
                        onClick = { if (selectedAge > 4) selectedAge-- },
                        style = CandyStyle.BLUE,
                        size = if (adaptive.isNarrowPhone) 44.dp else 48.dp,
                        testTag = "age_minus_button"
                    )
                    Spacer(Modifier.width(if (adaptive.isNarrowPhone) 12.dp else 18.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceContainer,
                        border = BorderStroke(2.dp, RoyalRim),
                        modifier = Modifier.widthIn(min = if (adaptive.isNarrowPhone) 100.dp else 116.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (selectedAge >= 99) "99+" else "$selectedAge",
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (adaptive.isNarrowPhone) 30.sp else 34.sp,
                                color = OnCreamWell
                            )
                            Text(
                                text = "Years Old",
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = OnCreamWell.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Spacer(Modifier.width(if (adaptive.isNarrowPhone) 12.dp else 18.dp))
                    GlossyCircleButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Increase age",
                        onClick = { if (selectedAge < 99) selectedAge++ },
                        style = CandyStyle.BLUE,
                        size = if (adaptive.isNarrowPhone) 44.dp else 48.dp,
                        testTag = "age_plus_button"
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val brackets = listOf("Under 13" to 10, "13 – 17" to 15, "18+" to 24)
                    brackets.forEach { (label, presetAge) ->
                        val active = when (presetAge) {
                            10 -> selectedAge < 13
                            15 -> selectedAge in 13..17
                            else -> selectedAge >= 18
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedAge = presetAge },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) CandyAmberTop else SurfaceContainer,
                            border = BorderStroke(
                                width = if (active) 2.dp else 1.5.dp,
                                color = if (active) CandyAmber else Color(0xFFDAD0EB)
                            ),
                            shadowElevation = if (active) 4.dp else 0.dp
                        ) {
                            Text(
                                text = label,
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (adaptive.isNarrowPhone) 11.sp else 12.sp,
                                color = if (active) OnCandyAmber else OnCreamWell,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    }
                }

                if (isUnder13) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, CandyGreen.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = CandyGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Kid-Safe Mode active: personalized ads disabled & safe generated display name used.",
                                fontFamily = RubikFamily,
                                fontSize = 11.sp,
                                color = Color(0xFF1B5E20)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            GlossyButton(
                text = "Continue",
                onClick = { onAgeConfirmed(selectedAge) },
                style = CandyStyle.GREEN,
                fontSize = if (adaptive.isNarrowPhone) 17.sp else 19.sp,
                testTag = "age_confirm_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun HowToPlayScreen(
    onStartPlaying: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val thumbSize = if (adaptive.isNarrowPhone) 48.dp else 56.dp

    Box(modifier = Modifier.fillMaxSize()) {
        CandyMeadowBackground(darkenAlpha = 0.42f, blurred = true)

        CandyModalShell(
            title = "How to Play",
            onDismiss = onStartPlaying,
            showCloseButton = true
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Step 1
                CreamWellCard(padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(thumbSize)
                                .clip(RoundedCornerShape(16.dp))
                                .background(RoyalDeep)
                                .border(2.dp, RoyalRim, RoundedCornerShape(16.dp))
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            JellyBlock(JellyColor.AMBER, Modifier.fillMaxSize(), isLifted = false)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sort Matching Jellies",
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (adaptive.isNarrowPhone) 15.sp else 16.sp,
                                color = OnCreamWell
                            )
                            Text(
                                text = "Stack 7 same-color jellies into one column to lock and clear it.",
                                fontFamily = RubikFamily,
                                fontSize = 12.sp,
                                color = OnCreamWell.copy(alpha = 0.82f)
                            )
                        }
                    }
                }

                // Step 2
                CreamWellCard(padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(thumbSize)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CandyBlue.copy(alpha = 0.16f))
                                .border(2.dp, RoyalRim, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = CandyBlue,
                                modifier = Modifier.size(if (adaptive.isNarrowPhone) 28.dp else 32.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Park in Holding Tray",
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (adaptive.isNarrowPhone) 15.sp else 16.sp,
                                color = OnCreamWell
                            )
                            Text(
                                text = "Tap a column then tap a tray slot to park one top jelly anytime.",
                                fontFamily = RubikFamily,
                                fontSize = 12.sp,
                                color = OnCreamWell.copy(alpha = 0.82f)
                            )
                        }
                    }
                }

                // Step 3
                CreamWellCard(padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(thumbSize)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CandyAmberTop.copy(alpha = 0.25f))
                                .border(2.dp, RoyalRim, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                tint = PrimaryAmethyst,
                                modifier = Modifier.size(if (adaptive.isNarrowPhone) 28.dp else 32.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Combos & Power-Ups",
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (adaptive.isNarrowPhone) 15.sp else 16.sp,
                                color = OnCreamWell
                            )
                            Text(
                                text = "Chain quick pours for Combo x5 coins and use Shuffle, Undo, Smash, or Wand!",
                                fontFamily = RubikFamily,
                                fontSize = 12.sp,
                                color = OnCreamWell.copy(alpha = 0.82f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            GlossyButton(
                text = "Let's Play!",
                onClick = onStartPlaying,
                style = CandyStyle.GREEN,
                icon = Icons.Rounded.PlayArrow,
                fontSize = if (adaptive.isNarrowPhone) 17.sp else 19.sp,
                testTag = "how_to_play_start_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
