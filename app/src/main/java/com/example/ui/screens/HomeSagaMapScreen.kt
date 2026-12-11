package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppTab
import com.example.model.LevelRecord
import com.example.model.PlayerState
import com.example.ui.components.CandyAvatar
import com.example.ui.components.CandyMeadowBackground
import com.example.ui.components.CandyStyle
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
import com.example.ui.theme.LocalAdaptiveSpec
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PrimaryAmethyst
import com.example.ui.theme.PrimaryContainerAmethyst
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalRim
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SourceCodeProFamily
import kotlin.math.sin

@Composable
fun MainShellScreen(
    activeTab: AppTab,
    playerState: PlayerState,
    levelRecords: Map<Int, LevelRecord>,
    nowMs: Long,
    isDailyClaimable: Boolean,
    isStarterPackActive: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onLevelNodeClick: (Int) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLives: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenPiggy: () -> Unit,
    onOpenStarterPack: () -> Unit,
    onOpenPowerUpShop: () -> Unit,
    onPurchaseRemoveAds: () -> Unit,
    onPurchaseBasicBundle: () -> Unit,
    onPurchaseProBundle: () -> Unit,
    onPurchaseCoinPack: (coins: Int, priceLabel: String) -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current

    Box(modifier = Modifier.fillMaxSize()) {
        CandyMeadowBackground(darkenAlpha = if (activeTab == AppTab.HOME) 0.18f else 0.36f)

        val tabContent: @Composable () -> Unit = {
            when (activeTab) {
                AppTab.HOME -> {
                    SagaMapContent(
                        playerState = playerState,
                        levelRecords = levelRecords,
                        nowMs = nowMs,
                        isDailyClaimable = isDailyClaimable,
                        isStarterPackActive = isStarterPackActive,
                        onLevelNodeClick = onLevelNodeClick,
                        onOpenDaily = onOpenDaily,
                        onOpenPiggy = onOpenPiggy,
                        onOpenStarterPack = onOpenStarterPack,
                        onOpenShop = { onSelectTab(AppTab.SHOP) }
                    )
                }
                AppTab.SHOP -> {
                    ShopBundlesScreen(
                        playerState = playerState,
                        isStarterPackActive = isStarterPackActive,
                        onOpenStarterPack = onOpenStarterPack,
                        onOpenPowerUpShop = onOpenPowerUpShop,
                        onPurchaseRemoveAds = onPurchaseRemoveAds,
                        onPurchaseBasicBundle = onPurchaseBasicBundle,
                        onPurchaseProBundle = onPurchaseProBundle,
                        onPurchaseCoinPack = onPurchaseCoinPack
                    )
                }
                AppTab.EVENTS -> {
                    EventsLeaderboardScreen(
                        playerState = playerState,
                        nowMs = nowMs,
                        onPlayCurrentLevel = {
                            onLevelNodeClick(playerState.highestUnlockedLevel.coerceAtMost(PlayerState.TOTAL_LEVELS))
                        }
                    )
                }
            }
        }

        if (adaptive.useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                CandyNavigationRail(
                    activeTab = activeTab,
                    onSelectTab = onSelectTab
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HomeTopHud(
                        playerState = playerState,
                        nowMs = nowMs,
                        onOpenProfile = onOpenProfile,
                        onOpenLives = onOpenLives,
                        onOpenShop = { onSelectTab(AppTab.SHOP) },
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.widthIn(max = adaptive.contentMaxWidth)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        tabContent()
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeTopHud(
                    playerState = playerState,
                    nowMs = nowMs,
                    onOpenProfile = onOpenProfile,
                    onOpenLives = onOpenLives,
                    onOpenShop = { onSelectTab(AppTab.SHOP) },
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.widthIn(max = adaptive.contentMaxWidth)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    tabContent()
                }

                CandyBottomNavBar(
                    activeTab = activeTab,
                    onSelectTab = onSelectTab
                )
            }
        }
    }
}

@Composable
private fun HomeTopHud(
    playerState: PlayerState,
    nowMs: Long,
    onOpenProfile: () -> Unit,
    onOpenLives: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpec.current
    val isNarrow = adaptive.isNarrowPhone
    val avatarSize = if (isNarrow) 42.dp else 48.dp
    val settingsSize = if (isNarrow) 42.dp else 46.dp
    val pillHPad = if (isNarrow) 6.dp else 8.dp
    val plusBadgeSize = if (isNarrow) 19.dp else 22.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = adaptive.screenHorizontalPadding, vertical = if (adaptive.isShortHeight) 5.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isNarrow) 6.dp else 8.dp)
    ) {
        CandyAvatar(
            avatarId = playerState.avatarId,
            size = avatarSize,
            modifier = Modifier
                .testTag("hud_profile_button")
                .clickable(onClick = onOpenProfile)
        )

        LivesHudPill(
            playerState = playerState,
            nowMs = nowMs,
            onClick = onOpenLives,
            isNarrow = isNarrow,
            modifier = Modifier.weight(1f)
        )

        // Coins pill
        Surface(
            modifier = Modifier
                .weight(1f)
                .testTag("hud_coins_button")
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onOpenShop),
            shape = RoundedCornerShape(50),
            color = RoyalDeep.copy(alpha = 0.88f),
            border = BorderStroke(2.dp, RoyalRim)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = pillHPad, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = "Coins",
                    tint = GoldCoin,
                    modifier = Modifier.size(if (isNarrow) 19.dp else 22.dp)
                )
                Text(
                    text = formatCompactNumber(playerState.coins),
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isNarrow) 12.sp else 14.sp,
                    color = Color.White,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(plusBadgeSize)
                        .clip(CircleShape)
                        .background(CandyGreenTop),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Get more coins",
                        tint = RoyalDeep,
                        modifier = Modifier.size(if (isNarrow) 14.dp else 16.dp)
                    )
                }
            }
        }

        GlossyCircleButton(
            icon = Icons.Rounded.Settings,
            contentDescription = "Settings",
            onClick = onOpenSettings,
            style = CandyStyle.PURPLE,
            size = settingsSize,
            iconSize = if (isNarrow) 21.dp else 24.dp,
            testTag = "hud_settings_button"
        )
    }
}

@Composable
private fun LivesHudPill(
    playerState: PlayerState,
    nowMs: Long,
    onClick: () -> Unit,
    isNarrow: Boolean,
    modifier: Modifier = Modifier
) {
    val hasInfinite = playerState.hasInfiniteLives(nowMs)
    val subText = remember(playerState.lives, playerState.lastLifeRegenMs, playerState.infiniteLivesUntilMs, nowMs) {
        when {
            hasInfinite -> formatMmSs((playerState.infiniteLivesUntilMs - nowMs).coerceAtLeast(0L))
            playerState.lives >= PlayerState.MAX_LIVES -> "FULL"
            else -> {
                val elapsed = (nowMs - playerState.lastLifeRegenMs).coerceAtLeast(0L)
                val remaining = (PlayerState.LIFE_REGEN_INTERVAL_MS - (elapsed % PlayerState.LIFE_REGEN_INTERVAL_MS))
                formatMmSs(remaining)
            }
        }
    }

    Surface(
        modifier = modifier
            .testTag("hud_lives_button")
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = RoyalDeep.copy(alpha = 0.88f),
        border = BorderStroke(2.dp, if (hasInfinite) GoldCoin else RoyalRim)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (isNarrow) 6.dp else 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Lives",
                    tint = CandyRedTop,
                    modifier = Modifier.size(if (isNarrow) 21.dp else 24.dp)
                )
                Text(
                    text = if (hasInfinite) "∞" else "${playerState.lives}",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isNarrow) 10.sp else 11.sp,
                    color = Color.White
                )
            }
            Text(
                text = subText,
                fontFamily = SourceCodeProFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isNarrow) 11.sp else 12.sp,
                color = if (hasInfinite) GoldCoin else CreamWell,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(if (isNarrow) 19.dp else 22.dp)
                    .clip(CircleShape)
                    .background(CandyGreenTop),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Refill lives",
                    tint = RoyalDeep,
                    modifier = Modifier.size(if (isNarrow) 14.dp else 16.dp)
                )
            }
        }
    }
}

@Composable
private fun SagaMapContent(
    playerState: PlayerState,
    levelRecords: Map<Int, LevelRecord>,
    nowMs: Long,
    isDailyClaimable: Boolean,
    isStarterPackActive: Boolean,
    onLevelNodeClick: (Int) -> Unit,
    onOpenDaily: () -> Unit,
    onOpenPiggy: () -> Unit,
    onOpenStarterPack: () -> Unit,
    onOpenShop: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val currentLevel = playerState.highestUnlockedLevel.coerceIn(1, PlayerState.TOTAL_LEVELS)
    val listState = rememberLazyListState()

    LaunchedEffect(currentLevel) {
        val targetIndex = (PlayerState.TOTAL_LEVELS - currentLevel + 1).coerceIn(0, PlayerState.TOTAL_LEVELS)
        listState.scrollToItem((targetIndex - 3).coerceAtLeast(0))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val waveAmp = adaptive.sagaWaveAmplitude(maxWidth)
        val compactBadges = adaptive.isNarrowPhone || adaptive.isShortHeight

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("saga_map_list"),
            contentPadding = PaddingValues(top = 14.dp, bottom = if (adaptive.isShortHeight) 82.dp else 94.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "more_levels_soon") {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = PrimaryAmethyst.copy(alpha = 0.92f),
                    border = BorderStroke(3.dp, GoldCoin)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_victory_trophy_1797003993996),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(2.dp, GoldCoin, CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            StrokedText(
                                text = "More levels soon!",
                                fontSize = 18.sp,
                                color = GoldCoin,
                                strokeWidthPx = 5f,
                                textAlign = TextAlign.Start
                            )
                            Text(
                                text = "Conquer all 200 juicy puzzles!",
                                fontFamily = RubikFamily,
                                fontSize = 12.sp,
                                color = CreamWell
                            )
                        }
                    }
                }
            }

            items(
                count = PlayerState.TOTAL_LEVELS,
                key = { idx -> PlayerState.TOTAL_LEVELS - idx }
            ) { idx ->
                val levelNum = PlayerState.TOTAL_LEVELS - idx
                val record = levelRecords[levelNum]
                val isCurrent = levelNum == currentLevel
                val isUnlocked = levelNum <= currentLevel
                val isHard = levelNum % 10 == 0
                val xOffsetDp = (sin(levelNum * 0.72) * waveAmp.value).toFloat().dp

                SagaLevelNodeRow(
                    level = levelNum,
                    xOffset = xOffsetDp,
                    stars = record?.stars ?: 0,
                    isCurrent = isCurrent,
                    isUnlocked = isUnlocked,
                    isHard = isHard,
                    playerAvatarId = playerState.avatarId,
                    onClick = { if (isUnlocked) onLevelNodeClick(levelNum) }
                )
            }
        }

        // Floating left utility badges: Daily & Piggy Bank
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = if (adaptive.isNarrowPhone) 6.dp else 10.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactBadges) 6.dp else 10.dp)
        ) {
            FloatingMapBadge(
                icon = Icons.Rounded.CalendarMonth,
                label = "Daily",
                style = CandyStyle.AMBER,
                badgeText = if (isDailyClaimable) "!" else null,
                compact = compactBadges,
                testTag = "map_daily_button",
                onClick = onOpenDaily
            )
            FloatingMapBadge(
                icon = Icons.Rounded.Savings,
                label = "${playerState.piggyBankCoins}",
                style = CandyStyle.PINK,
                badgeText = if (playerState.piggyBankCoins >= PlayerState.PIGGY_BANK_MIN_BREAK) "★" else null,
                compact = compactBadges,
                testTag = "map_piggy_button",
                onClick = onOpenPiggy
            )
        }

        // Floating right utility badges: Starter Pack & No Ads
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = if (adaptive.isNarrowPhone) 6.dp else 10.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactBadges) 6.dp else 10.dp)
        ) {
            if (isStarterPackActive) {
                val remHrs = ((playerState.starterPackExpiresMs - nowMs).coerceAtLeast(0L) / 3_600_000L)
                FloatingMapBadge(
                    icon = Icons.Rounded.CardGiftcard,
                    label = "${remHrs}h Deal",
                    style = CandyStyle.GREEN,
                    badgeText = "80%",
                    compact = compactBadges,
                    testTag = "map_starter_pack_button",
                    onClick = onOpenStarterPack
                )
            }
            if (!playerState.removeAdsPurchased) {
                FloatingMapBadge(
                    icon = Icons.Rounded.Block,
                    label = "No Ads",
                    style = CandyStyle.RED,
                    badgeText = null,
                    compact = compactBadges,
                    testTag = "map_no_ads_button",
                    onClick = onOpenShop
                )
            }
        }

        // Quick floating PLAY current level CTA
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 32.dp, vertical = if (adaptive.isShortHeight) 8.dp else 14.dp)
                .widthIn(max = 360.dp)
        ) {
            GlossyButton(
                text = "PLAY LEVEL $currentLevel",
                onClick = { onLevelNodeClick(currentLevel) },
                style = if (currentLevel % 10 == 0) CandyStyle.RED else CandyStyle.GREEN,
                icon = Icons.Rounded.PlayArrow,
                fontSize = if (adaptive.isNarrowPhone) 16.sp else 18.sp,
                testTag = "map_play_current_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FloatingMapBadge(
    icon: ImageVector,
    label: String,
    style: CandyStyle,
    badgeText: String?,
    compact: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        GlossyCircleButton(
            icon = icon,
            contentDescription = label,
            onClick = onClick,
            style = style,
            size = if (compact) 42.dp else 48.dp,
            iconSize = if (compact) 20.dp else 24.dp,
            badgeText = badgeText,
            badgeColor = CandyRed
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = RoyalDeep.copy(alpha = 0.88f),
            border = BorderStroke(1.5.dp, CreamWell.copy(alpha = 0.8f)),
            modifier = Modifier.offset(y = (-6).dp)
        ) {
            Text(
                text = label,
                fontFamily = RubikFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 9.sp else 10.sp,
                color = CreamWell,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun SagaLevelNodeRow(
    level: Int,
    xOffset: Dp,
    stars: Int,
    isCurrent: Boolean,
    isUnlocked: Boolean,
    isHard: Boolean,
    playerAvatarId: Int,
    onClick: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val pulseScale = if (isCurrent && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "nodePulse")
        val anim by infinite.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
            label = "nodeScale"
        )
        anim
    } else 1f

    val nodeTop = when {
        !isUnlocked -> Color(0xFF5A4E82)
        isHard -> CandyRedTop
        isCurrent -> CandyAmberTop
        stars > 0 -> CandyGreenTop
        else -> CandyBlueTop
    }
    val nodeBot = when {
        !isUnlocked -> Color(0xFF3A315C)
        isHard -> CandyRed
        isCurrent -> CandyAmber
        stars > 0 -> CandyGreen
        else -> CandyBlue
    }
    val nodeSize = if (isCurrent) 68.dp else 58.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.offset(x = xOffset),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isCurrent) {
                CandyAvatar(
                    avatarId = playerAvatarId,
                    size = 42.dp,
                    borderColor = GoldCoin,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(nodeSize)
                        .scale(pulseScale)
                        .testTag("level_node_$level")
                        .shadow(if (isCurrent) 10.dp else 4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(nodeTop, nodeBot)))
                        .border(
                            width = if (isCurrent) 4.dp else 3.dp,
                            color = if (isCurrent || isHard) GoldCoin else CreamWell,
                            shape = CircleShape
                        )
                        .clickable(enabled = isUnlocked, onClick = onClick),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isUnlocked) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked level $level",
                                tint = CreamWell.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "$level",
                                fontFamily = DynaPuffFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = CreamWell.copy(alpha = 0.75f)
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isHard) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Hard level",
                                    tint = GoldCoin,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            StrokedText(
                                text = "$level",
                                fontSize = if (isCurrent) 22.sp else 18.sp,
                                color = Color.White,
                                strokeWidthPx = 5f
                            )
                        }
                    }
                }

                if (stars > 0) {
                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        repeat(3) { sIdx ->
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (sIdx < stars) GoldCoin else RoyalDeep.copy(alpha = 0.5f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                } else if (isHard && isUnlocked) {
                    Text(
                        text = "HARD",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = GoldCoin,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(50))
                            .background(CandyRed)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }

        if (level > 1) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .offset(x = xOffset * 0.72f)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) GoldCoin.copy(alpha = 0.9f) else CreamWell.copy(alpha = 0.35f))
                    .border(1.5.dp, RoyalDeep, CircleShape)
            )
        }
    }
}

@Composable
private fun CandyNavigationRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        color = RoyalDeep,
        border = BorderStroke(2.dp, RoyalRim),
        shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 18.dp)
                .width(84.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val items = listOf(
                Triple(AppTab.HOME, "Home", Icons.Rounded.Home),
                Triple(AppTab.SHOP, "Shop", Icons.Rounded.ShoppingBag),
                Triple(AppTab.EVENTS, "Events", Icons.Rounded.EmojiEvents)
            )
            items.forEach { (tab, label, icon) ->
                val selected = activeTab == tab
                val shape = RoundedCornerShape(18.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nav_tab_${tab.name.lowercase()}")
                        .clip(shape)
                        .background(
                            if (selected) {
                                Brush.verticalGradient(listOf(PrimaryContainerAmethyst, PrimaryAmethyst))
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .then(if (selected) Modifier.border(2.dp, GoldCoin, shape) else Modifier)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) GoldCoin else CreamWell.copy(alpha = 0.72f),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = label,
                        fontFamily = DynaPuffFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (selected) Color.White else CreamWell.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CandyBottomNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    Surface(
        color = RoyalDeep,
        border = BorderStroke(2.dp, RoyalRim),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = if (adaptive.isNarrowPhone) 10.dp else 16.dp,
                    vertical = if (adaptive.isShortHeight) 6.dp else 8.dp
                ),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Triple(AppTab.SHOP, "Shop", Icons.Rounded.ShoppingBag),
                Triple(AppTab.HOME, "Home", Icons.Rounded.Home),
                Triple(AppTab.EVENTS, "Events", Icons.Rounded.EmojiEvents)
            )
            items.forEach { (tab, label, icon) ->
                val selected = activeTab == tab
                val shape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}")
                        .clip(shape)
                        .background(
                            if (selected) {
                                Brush.verticalGradient(listOf(PrimaryContainerAmethyst, PrimaryAmethyst))
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .then(
                            if (selected) Modifier.border(2.dp, GoldCoin, shape) else Modifier
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = if (adaptive.isShortHeight) 8.dp else 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) GoldCoin else CreamWell.copy(alpha = 0.72f),
                        modifier = Modifier.size(if (adaptive.isNarrowPhone) 21.dp else 24.dp)
                    )
                    Spacer(Modifier.width(if (adaptive.isNarrowPhone) 4.dp else 6.dp))
                    Text(
                        text = label,
                        fontFamily = DynaPuffFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (adaptive.isNarrowPhone) 13.sp else 14.sp,
                        color = if (selected) Color.White else CreamWell.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

fun formatMmSs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}

fun formatCompactNumber(value: Int): String {
    return if (value >= 10_000) {
        String.format("%.1fK", value / 1000f)
    } else {
        "%,d".format(value)
    }
}
