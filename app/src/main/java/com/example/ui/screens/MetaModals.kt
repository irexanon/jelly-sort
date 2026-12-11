package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActiveModal
import com.example.model.JellyColor
import com.example.model.LevelRecord
import com.example.model.PlayerState
import com.example.ui.components.CandyAvatar
import com.example.ui.components.CandyAvatars
import com.example.ui.components.CandyModalShell
import com.example.ui.components.CandyStyle
import com.example.ui.components.CreamWellCard
import com.example.ui.components.FrozenColumnOverlay
import com.example.ui.components.GlossyButton
import com.example.ui.components.GlossyCircleButton
import com.example.ui.components.JellyBlock
import com.example.ui.components.StrokedText
import com.example.ui.theme.CandyAmber
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CandyBlue
import com.example.ui.theme.CandyGreen
import com.example.ui.theme.CandyGreenTop
import com.example.ui.theme.CandyRed
import com.example.ui.theme.CreamWell
import com.example.ui.theme.DynaPuffFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalAdaptiveSpec
import com.example.ui.theme.OnCandyAmber
import com.example.ui.theme.OnCreamWell
import com.example.ui.theme.PrimaryAmethyst
import com.example.ui.theme.RoyalBackdrop
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalRim
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.SurfaceContainer

private data class DailyDayReward(
    val day: Int,
    val label: String,
    val sub: String,
    val icon: ImageVector,
    val iconTint: Color
)

private val DailySchedule = listOf(
    DailyDayReward(1, "250", "Coins", Icons.Rounded.MonetizationOn, Color(0xFFB86200)),
    DailyDayReward(2, "500", "Coins", Icons.Rounded.MonetizationOn, Color(0xFFB86200)),
    DailyDayReward(3, "x2", "Shuffle", Icons.Rounded.Shuffle, PrimaryAmethyst),
    DailyDayReward(4, "30m", "∞ Lives", Icons.Rounded.Favorite, CandyRed),
    DailyDayReward(5, "1,000", "Coins", Icons.Rounded.MonetizationOn, Color(0xFFB86200)),
    DailyDayReward(6, "x2", "Wand", Icons.Rounded.AutoFixHigh, CandyBlue),
    DailyDayReward(7, "2,500 Coins + 1hr ∞ Lives", "Day 7 Grand Chest", Icons.Rounded.CardGiftcard, GoldCoin)
)

@Composable
fun DailyRewardsModal(
    streak: Int,
    claimableToday: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val activeDay = (streak % 7) + 1

    CandyModalShell(
        title = "Daily Bonus",
        titleColor = GoldCoin,
        onDismiss = onDismiss
    ) {
        for (rowIdx in 0..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (adaptive.isNarrowPhone) 6.dp else 8.dp)
            ) {
                for (colIdx in 0..2) {
                    val item = DailySchedule[rowIdx * 3 + colIdx]
                    val isClaimed = if (claimableToday) item.day < activeDay else item.day <= (if (streak == 0) 0 else ((streak - 1) % 7) + 1)
                    val isToday = claimableToday && item.day == activeDay
                    val tileShape = RoundedCornerShape(18.dp)
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = tileShape,
                        color = if (isToday) CandyAmberTop else CreamWell,
                        border = BorderStroke(
                            width = if (isToday) 2.5.dp else 2.dp,
                            color = when {
                                isToday -> CreamWell
                                isClaimed -> CandyGreen
                                else -> RoyalRim
                            }
                        ),
                        shadowElevation = if (isToday) 6.dp else 3.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Day ${item.day}",
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (adaptive.isNarrowPhone) 10.sp else 11.sp,
                                color = if (isToday) OnCandyAmber else OnCreamWell.copy(alpha = 0.7f)
                            )
                            Spacer(Modifier.height(4.dp))
                            if (isClaimed) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Claimed",
                                    tint = CandyGreen,
                                    modifier = Modifier.size(if (adaptive.isNarrowPhone) 24.dp else 28.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.sub,
                                    tint = if (isToday) OnCandyAmber else item.iconTint,
                                    modifier = Modifier.size(if (adaptive.isNarrowPhone) 22.dp else 26.dp)
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (isClaimed) "Done" else "${item.label} ${item.sub}",
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (adaptive.isNarrowPhone) 10.sp else 11.sp,
                                color = if (isToday) OnCandyAmber else OnCreamWell,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        val day7 = DailySchedule[6]
        val isDay7Today = claimableToday && activeDay == 7
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = RoyalDeep,
            border = BorderStroke(if (isDay7Today) 3.dp else 2.5.dp, GoldCoin),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (adaptive.isNarrowPhone) 46.dp else 54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(CandyAmberTop, CandyAmber)))
                        .border(2.dp, CreamWell, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Day 7 Grand Chest",
                        tint = OnCandyAmber,
                        modifier = Modifier.size(if (adaptive.isNarrowPhone) 26.dp else 32.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    StrokedText(
                        text = day7.sub,
                        fontSize = if (adaptive.isNarrowPhone) 15.sp else 17.sp,
                        color = GoldCoin,
                        strokeWidthPx = 4f,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = day7.label,
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = CreamWell
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        GlossyButton(
            text = if (claimableToday) "Claim Day $activeDay" else "Claimed Today",
            onClick = onClaim,
            enabled = claimableToday,
            style = CandyStyle.GREEN,
            fontSize = if (adaptive.isNarrowPhone) 17.sp else 19.sp,
            testTag = "daily_claim_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PiggyBankModal(
    savedCoins: Int,
    onBreakPiggy: () -> Unit,
    onDismiss: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val canBreak = savedCoins >= PlayerState.PIGGY_BANK_MIN_BREAK
    val progress = (savedCoins.toFloat() / PlayerState.PIGGY_BANK_CAPACITY.toFloat()).coerceIn(0f, 1f)

    CandyModalShell(
        title = "Piggy Bank",
        onDismiss = onDismiss
    ) {
        Box(
            modifier = Modifier
                .size(adaptive.heroIllustrationSize)
                .shadow(16.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .border(3.5.dp, GoldCoin, RoundedCornerShape(26.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_piggy_bank_1797003995216),
                contentDescription = "Piggy Bank",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(Modifier.height(14.dp))

        CreamWellCard(padding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved Coins",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnCreamWell
                )
                Text(
                    text = "$savedCoins / ${PlayerState.PIGGY_BANK_CAPACITY}",
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = PrimaryAmethyst
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(RoyalDeep)
                    .border(2.dp, RoyalRim, RoundedCornerShape(50))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceAtLeast(0.05f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(CandyAmberTop, GoldCoin)))
                )
            }
            if (!canBreak) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Collect ${PlayerState.PIGGY_BANK_MIN_BREAK - savedCoins} more coins (+10 per win) to unlock breaking!",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = OnCreamWell.copy(alpha = 0.74f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        StrokedText(
            text = "Fills as you play",
            fontSize = 15.sp,
            color = Color.White,
            strokeWidthPx = 4f
        )

        Spacer(Modifier.height(12.dp))

        GlossyButton(
            text = if (canBreak) "Break for $1.99" else "Keep Saving",
            onClick = if (canBreak) onBreakPiggy else onDismiss,
            style = if (canBreak) CandyStyle.AMBER else CandyStyle.BLUE,
            icon = Icons.Rounded.Savings,
            fontSize = if (adaptive.isNarrowPhone) 16.sp else 18.sp,
            testTag = "piggy_break_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun StarterPackModal(
    expiresMs: Long,
    nowMs: Long,
    onBuyStarterPack: () -> Unit,
    onDismiss: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val remainingMs = (expiresMs - nowMs).coerceAtLeast(0L)
    val hrs = remainingMs / 3_600_000L
    val mins = (remainingMs % 3_600_000L) / 60_000L
    val secs = (remainingMs % 60_000L) / 1_000L

    CandyModalShell(
        title = "Welcome Gift",
        headerBadge = "Limited Time Offer",
        onDismiss = onDismiss
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = RoyalDeep,
            border = BorderStroke(2.dp, RoyalRim)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = GoldCoin,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "%02d:%02d:%02d".format(hrs, mins, secs),
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = GoldCoin
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        CreamWellCard(padding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (adaptive.isNarrowPhone) 6.dp else 8.dp)
            ) {
                StarterItemTile(Icons.Rounded.MonetizationOn, "1,000", "Coins", Color(0xFFB86200), Modifier.weight(1f))
                StarterItemTile(Icons.Rounded.AutoAwesome, "x3 Each", "Boosters", PrimaryAmethyst, Modifier.weight(1f))
                StarterItemTile(Icons.Rounded.Favorite, "1 Hour", "∞ Lives", CandyRed, Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(16.dp))

        GlossyButton(
            text = "Claim for $1.99",
            onClick = onBuyStarterPack,
            style = CandyStyle.GREEN,
            fontSize = if (adaptive.isNarrowPhone) 17.sp else 19.sp,
            testTag = "starter_pack_buy_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StarterItemTile(
    icon: ImageVector,
    amount: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainer,
        border = BorderStroke(1.5.dp, Color(0xFFDAD0EB))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = amount,
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = OnCreamWell,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                fontFamily = RubikFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = OnCreamWell.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProfileAvatarsModal(
    playerState: PlayerState,
    levelRecords: Map<Int, LevelRecord>,
    onSaveProfile: (name: String, avatarId: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    var draftName by remember(playerState.playerName) { mutableStateOf(playerState.playerName) }
    var draftAvatar by remember(playerState.avatarId) { mutableIntStateOf(playerState.avatarId) }
    val totalStars = remember(levelRecords) { levelRecords.values.sumOf { it.stars } }
    val completedCount = remember(levelRecords) { levelRecords.values.count { it.completed } }

    CandyModalShell(
        title = "Profile",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CreamWell,
                border = BorderStroke(2.dp, RoyalRim)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CandyAvatar(
                        avatarId = draftAvatar,
                        size = if (adaptive.isNarrowPhone) 42.dp else 48.dp,
                        borderColor = CandyGreen,
                        borderWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    if (playerState.isUnder13) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playerState.playerName,
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = OnCreamWell,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Kid-Safe Name (Under 13)",
                                fontFamily = RubikFamily,
                                fontSize = 11.sp,
                                color = CandyGreen
                            )
                        }
                    } else {
                        BasicTextField(
                            value = draftName,
                            onValueChange = { if (it.length <= 16) draftName = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = OnCreamWell
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_name_input")
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CandyGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit name",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatMiniBox("Levels", "$completedCount", Modifier.weight(1f))
                StatMiniBox("Stars", "$totalStars", Modifier.weight(1f))
                StatMiniBox("Combo", "x${playerState.bestCombo}", Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))

            // 4x3 Avatar Grid bounded cleanly on wide tablet modals so tiles remain crisp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in 0..2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0..3) {
                            val meta = CandyAvatars[row * 4 + col]
                            val selected = draftAvatar == meta.id
                            val shape = RoundedCornerShape(16.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("avatar_option_${meta.id}")
                                    .clip(shape)
                                    .background(Brush.verticalGradient(listOf(meta.bgTop, meta.bgBottom)))
                                    .border(
                                        width = if (selected) 3.5.dp else 2.dp,
                                        color = if (selected) CandyGreenTop else CreamWell,
                                        shape = shape
                                    )
                                    .clickable { draftAvatar = meta.id },
                                contentAlignment = Alignment.Center
                            ) {
                                CandyAvatar(
                                    avatarId = meta.id,
                                    size = if (adaptive.isNarrowPhone) 42.dp else 50.dp,
                                    borderColor = Color.Transparent,
                                    borderWidth = 0.dp
                                )
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(CandyGreen)
                                            .border(1.5.dp, CreamWell, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected avatar",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            GlossyButton(
                text = "Save Profile",
                onClick = {
                    val clean = draftName.trim().ifBlank { playerState.playerName }
                    onSaveProfile(if (playerState.isUnder13) playerState.playerName else clean, draftAvatar)
                },
                style = CandyStyle.GREEN,
                fontSize = if (adaptive.isNarrowPhone) 16.sp else 18.sp,
                testTag = "profile_save_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatMiniBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = RoyalDeep.copy(alpha = 0.72f),
        border = BorderStroke(1.5.dp, RoyalRim)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = GoldCoin,
                maxLines = 1
            )
            Text(
                text = label,
                fontFamily = RubikFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = CreamWell.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun FeatureUnlockModal(
    modal: ActiveModal.FeatureUnlock,
    onContinue: () -> Unit
) {
    CandyModalShell(
        title = "New Feature!",
        titleColor = GoldCoin,
        headerSubtitle = "Unlocked at Level ${modal.levelNumber}",
        onDismiss = onContinue
    ) {
        CreamWellCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 78.dp, height = 108.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(RoyalDeep)
                        .border(2.5.dp, GoldCoin, RoundedCornerShape(16.dp))
                        .padding(6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        JellyBlock(JellyColor.BLUE, Modifier.fillMaxWidth().weight(1f))
                        JellyBlock(JellyColor.PINK, Modifier.fillMaxWidth().weight(1f))
                    }
                    FrozenColumnOverlay(movesRemaining = 2)
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = null,
                        tint = PrimaryAmethyst,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = modal.featureTitle,
                        fontFamily = DynaPuffFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = OnCreamWell
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = modal.featureDescription,
                    fontFamily = RubikFamily,
                    fontSize = 13.sp,
                    color = OnCreamWell.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        GlossyButton(
            text = "Awesome!",
            onClick = onContinue,
            style = CandyStyle.GREEN,
            fontSize = 18.sp,
            testTag = "feature_unlock_continue_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun RateUsModal(
    onSubmitRating: (stars: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    var selectedStars by remember { mutableIntStateOf(5) }

    CandyModalShell(
        title = "Rate Us",
        onDismiss = onDismiss,
        showCloseButton = false,
        topFloatingContent = if (!adaptive.isShortHeight) {
            {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 18.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CandyGreen,
                        border = BorderStroke(2.5.dp, CreamWell),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = GoldCoin,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            StrokedText(
                                text = "Level Cleared!",
                                fontSize = 15.sp,
                                color = Color.White,
                                strokeWidthPx = 4f
                            )
                        }
                    }
                }
            }
        } else null
    ) {
        StrokedText(
            text = "Enjoying Jelly Sort? Tap the jelly stars!",
            fontSize = if (adaptive.isNarrowPhone) 13.sp else 15.sp,
            color = Color.White,
            strokeWidthPx = 4f,
            fontFamily = RubikFamily,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        CreamWellCard(padding = PaddingValues(vertical = 14.dp, horizontal = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(if (adaptive.isNarrowPhone) 5.dp else 8.dp)
            ) {
                for (star in 1..5) {
                    val active = star <= selectedStars
                    val shape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .testTag("rate_star_$star")
                            .shadow(if (active) 4.dp else 1.dp, shape)
                            .clip(shape)
                            .background(
                                if (active) Brush.verticalGradient(listOf(CandyAmberTop, CandyAmber))
                                else Brush.verticalGradient(listOf(SurfaceContainer, SurfaceContainer))
                            )
                            .border(
                                width = 2.dp,
                                color = if (active) RoyalRim else Color(0xFFDAD0EB),
                                shape = shape
                            )
                            .clickable { selectedStars = star },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Rate $star stars",
                            tint = if (active) Color.White else Color(0xFFBDB1CF),
                            modifier = Modifier.size(if (adaptive.isNarrowPhone) 24.dp else 30.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlossyButton(
                text = "Not now",
                onClick = onDismiss,
                style = CandyStyle.BLUE,
                fontSize = if (adaptive.isNarrowPhone) 14.sp else 16.sp,
                testTag = "rate_later_button",
                modifier = Modifier.weight(1f)
            )
            GlossyButton(
                text = "Rate",
                onClick = { onSubmitRating(selectedStars) },
                style = CandyStyle.GREEN,
                fontSize = if (adaptive.isNarrowPhone) 15.sp else 17.sp,
                testTag = "rate_submit_button",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun AccountDataDeletionModal(
    playerState: PlayerState,
    onRestorePurchases: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onConfirmDeleteAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    var confirmStep by remember { mutableStateOf(false) }

    CandyModalShell(
        title = "Account & Data",
        onDismiss = onDismiss,
        showCloseButton = false,
        topFloatingContent = if (!adaptive.isVeryShortHeight) {
            {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Settings",
                        onClick = onDismiss,
                        style = CandyStyle.BLUE,
                        size = 44.dp,
                        iconSize = 22.dp
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalBackdrop,
                        border = BorderStroke(2.dp, RoyalRim),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = CandyGreenTop,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Local Save Ready",
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        } else null
    ) {
        CreamWellCard(padding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CandyGreen)
                            .border(2.dp, RoyalRim, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Local Profile",
                            fontFamily = DynaPuffFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnCreamWell,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Player: ${playerState.playerName}",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = CandyGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Lv.${playerState.highestUnlockedLevel}",
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = OnCreamWell.copy(alpha = 0.72f)
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFDAD0EB), thickness = 1.dp)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Player ID",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = OnCreamWell.copy(alpha = 0.7f)
                )
                Text(
                    text = playerState.playerId,
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = OnCreamWell
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        CreamWellCard(padding = PaddingValues(10.dp)) {
            AccountActionRow(
                label = "Ad & Privacy Settings",
                icon = Icons.Rounded.ChevronRight,
                onClick = onOpenPrivacy,
                testTag = "account_privacy_button"
            )
            Spacer(Modifier.height(8.dp))
            AccountActionRow(
                label = "Restore Purchases",
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                onClick = onRestorePurchases,
                testTag = "account_restore_button"
            )
        }

        if (confirmStep) {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFDAD6),
                border = BorderStroke(2.dp, CandyRed)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Permanently erase all 200-level stars, coins, boosters, and profile data on this device? This cannot be undone.",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color(0xFF410002),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlossyButton(
                            text = "Cancel",
                            onClick = { confirmStep = false },
                            style = CandyStyle.CREAM,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        GlossyButton(
                            text = "Confirm Delete",
                            onClick = onConfirmDeleteAll,
                            style = CandyStyle.RED,
                            fontSize = 13.sp,
                            testTag = "account_delete_confirm_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        GlossyButton(
            text = "Delete Account",
            onClick = { confirmStep = true },
            style = CandyStyle.RED,
            icon = Icons.Rounded.DeleteForever,
            fontSize = 17.sp,
            testTag = "account_delete_start_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AccountActionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = OnCreamWell,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryAmethyst,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun UpdateConnectionGateModal(onContinueOffline: () -> Unit) {
    CandyModalShell(
        title = "App Version",
        headerSubtitle = "Jelly Sort v${PlayerState.APP_VERSION}",
        onDismiss = onContinueOffline
    ) {
        CreamWellCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = "Update status",
                    tint = PrimaryAmethyst,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "You're Up to Date!",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = OnCreamWell
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "All 200 levels, events, and rewards work seamlessly offline on version ${PlayerState.APP_VERSION}.",
                    fontFamily = RubikFamily,
                    fontSize = 13.sp,
                    color = OnCreamWell.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        GlossyButton(
            text = "Back to Game",
            onClick = onContinueOffline,
            style = CandyStyle.GREEN,
            testTag = "update_gate_continue_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NoInternetModal(
    onRetry: () -> Unit,
    onContinueOffline: () -> Unit
) {
    CandyModalShell(
        title = "Offline Mode",
        headerSubtitle = "No Internet Connection",
        onDismiss = onContinueOffline
    ) {
        CreamWellCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = "Offline mode",
                    tint = CandyRed,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "No Connection Needed!",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = OnCreamWell
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Jelly Sort runs 100% locally so you can keep solving puzzles anytime, anywhere.",
                    fontFamily = RubikFamily,
                    fontSize = 13.sp,
                    color = OnCreamWell.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlossyButton(
                text = "Retry",
                onClick = onRetry,
                style = CandyStyle.BLUE,
                icon = Icons.Rounded.Refresh,
                fontSize = 14.sp,
                testTag = "no_internet_retry_button",
                modifier = Modifier.weight(1f)
            )
            GlossyButton(
                text = "Play Offline",
                onClick = onContinueOffline,
                style = CandyStyle.GREEN,
                fontSize = 14.sp,
                testTag = "no_internet_play_offline_button",
                modifier = Modifier.weight(1.2f)
            )
        }
    }
}

@Composable
fun LegalInfoModal(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    CandyModalShell(
        title = title,
        onDismiss = onDismiss
    ) {
        CreamWellCard {
            Text(
                text = body,
                fontFamily = RubikFamily,
                fontSize = 13.sp,
                color = OnCreamWell
            )
        }
        Spacer(Modifier.height(14.dp))
        GlossyButton(
            text = "Close",
            onClick = onDismiss,
            style = CandyStyle.BLUE,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun DevPanelModal(
    onAddCoins: () -> Unit,
    onRefillLives: () -> Unit,
    onAddBoosters: () -> Unit,
    onUnlockNext10: () -> Unit,
    onUnlockAll200: () -> Unit,
    onJumpLevel: (Int) -> Unit,
    onPreviewModal: (ActiveModal) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    CandyModalShell(
        title = "DEV QA Panel",
        headerSubtitle = "Hidden Test Controls (v${PlayerState.APP_VERSION})",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyButton("+1,000 Coins", onAddCoins, style = CandyStyle.AMBER, fontSize = 13.sp, modifier = Modifier.weight(1f))
                GlossyButton("Refill Lives", onRefillLives, style = CandyStyle.PINK, fontSize = 13.sp, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyButton("+5 Boosters", onAddBoosters, style = CandyStyle.BLUE, fontSize = 13.sp, modifier = Modifier.weight(1f))
                GlossyButton("Unlock +10 Lv", onUnlockNext10, style = CandyStyle.GREEN, fontSize = 13.sp, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyButton("Unlock All 200", onUnlockAll200, style = CandyStyle.PURPLE, fontSize = 13.sp, modifier = Modifier.weight(1f))
                GlossyButton("Lv 15 (Ice)", { onJumpLevel(15) }, style = CandyStyle.BLUE, fontSize = 13.sp, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyButton("Lv 10 (Hard)", { onJumpLevel(10) }, style = CandyStyle.RED, fontSize = 13.sp, modifier = Modifier.weight(1f))
                GlossyButton("Lv 61 (6-Col)", { onJumpLevel(61) }, style = CandyStyle.PURPLE, fontSize = 13.sp, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyButton("Rate Us", { onPreviewModal(ActiveModal.RateUs) }, style = CandyStyle.CREAM, fontSize = 12.sp, modifier = Modifier.weight(1f))
                GlossyButton("Starter Pack", { onPreviewModal(ActiveModal.StarterPack) }, style = CandyStyle.CREAM, fontSize = 12.sp, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyButton("Update Gate", { onPreviewModal(ActiveModal.UpdateConnectionGate) }, style = CandyStyle.CREAM, fontSize = 12.sp, modifier = Modifier.weight(1f))
                GlossyButton("No Internet", { onPreviewModal(ActiveModal.NoInternet) }, style = CandyStyle.CREAM, fontSize = 12.sp, modifier = Modifier.weight(1f))
            }
            GlossyButton(
                text = "WIPE ALL DATA & RESTART",
                onClick = onResetAll,
                style = CandyStyle.RED,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
