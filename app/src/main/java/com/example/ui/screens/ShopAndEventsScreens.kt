package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LeaderboardEntry
import com.example.model.PlayerState
import com.example.ui.components.CandyAvatar
import com.example.ui.components.CandyStyle
import com.example.ui.components.GlossyButton
import com.example.ui.components.StrokedText
import com.example.ui.theme.CandyAmber
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CandyBlue
import com.example.ui.theme.CandyBlueTop
import com.example.ui.theme.CandyGreen
import com.example.ui.theme.CandyRed
import com.example.ui.theme.CreamWell
import com.example.ui.theme.DynaPuffFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalAdaptiveSpec
import com.example.ui.theme.OnCandyAmber
import com.example.ui.theme.OnCreamWell
import com.example.ui.theme.PrimaryAmethyst
import com.example.ui.theme.PrimaryContainerAmethyst
import com.example.ui.theme.RoyalBackdrop
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalRim
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SourceCodeProFamily

/**
 * Responsive Shop & Bundles screen:
 * Cream cards with thick RoyalRim borders and glossy colored footer strips,
 * fixed button spacing/sizing on all widths + 2-column grid on tablets/foldables.
 */
@Composable
fun ShopBundlesScreen(
    playerState: PlayerState,
    isStarterPackActive: Boolean,
    onOpenStarterPack: () -> Unit,
    onOpenPowerUpShop: () -> Unit,
    onPurchaseRemoveAds: () -> Unit,
    onPurchaseBasicBundle: () -> Unit,
    onPurchaseProBundle: () -> Unit,
    onPurchaseCoinPack: (coins: Int, priceLabel: String) -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val coinPacks = remember {
        listOf(
            Triple("500 Coins", 500, "$0.99"),
            Triple("1,200 Coins", 1200, "$1.99"),
            Triple("3,000 Coins", 3000, "$4.99"),
            Triple("7,500 Coins", 7500, "$9.99")
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = adaptive.contentMaxWidth),
            contentPadding = PaddingValues(horizontal = adaptive.screenHorizontalPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: Shop Title + Boosters Shortcut
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StrokedText(
                        text = "Shop",
                        fontSize = if (adaptive.isNarrowPhone) 24.sp else 28.sp,
                        color = GoldCoin,
                        strokeWidthPx = 6f,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    GlossyButton(
                        text = "Boosters",
                        onClick = onOpenPowerUpShop,
                        style = CandyStyle.BLUE,
                        icon = Icons.Rounded.AutoAwesome,
                        fontSize = 14.sp,
                        minHeight = 46.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        testTag = "shop_open_powerups_button"
                    )
                }
            }

            // Optional Limited-Time Starter Pack Banner
            if (isStarterPackActive) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = PrimaryAmethyst,
                        border = BorderStroke(3.dp, GoldCoin),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WELCOME GIFT • 80% OFF",
                                    fontFamily = RubikFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = GoldCoin,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StrokedText(
                                    text = "Starter Pack",
                                    fontSize = if (adaptive.isNarrowPhone) 18.sp else 20.sp,
                                    color = Color.White,
                                    strokeWidthPx = 5f,
                                    textAlign = TextAlign.Start,
                                    maxLines = 1
                                )
                                Text(
                                    text = "1,000 Coins + 3x Boosters + 1h ∞",
                                    fontFamily = RubikFamily,
                                    fontSize = 12.sp,
                                    color = CreamWell,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            GlossyButton(
                                text = "View",
                                onClick = onOpenStarterPack,
                                style = CandyStyle.GREEN,
                                icon = Icons.Rounded.CardGiftcard,
                                fontSize = 14.sp,
                                minHeight = 46.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.widthIn(min = 84.dp),
                                testTag = "shop_starter_pack_button"
                            )
                        }
                    }
                }
            }

            // 1. Remove Ads Card
            item {
                StitchShopStripCard(
                    footerTitle = "Remove Ads",
                    footerTopColor = CandyAmberTop,
                    footerBottomColor = CandyAmber,
                    footerTitleColor = OnCandyAmber,
                    footerStrokeTitle = false,
                    priceText = if (playerState.removeAdsPurchased) "Owned" else "$3.99",
                    buttonEnabled = !playerState.removeAdsPurchased,
                    buttonTestTag = "shop_remove_ads_button",
                    onButtonClick = onPurchaseRemoveAds
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (adaptive.isNarrowPhone) 50.dp else 58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (playerState.removeAdsPurchased) CandyGreen.copy(alpha = 0.16f) else CandyRed.copy(alpha = 0.14f))
                                .border(2.dp, if (playerState.removeAdsPurchased) CandyGreen else CandyRed, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playerState.removeAdsPurchased) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                contentDescription = "Remove ads",
                                tint = if (playerState.removeAdsPurchased) CandyGreen else CandyRed,
                                modifier = Modifier.size(if (adaptive.isNarrowPhone) 28.dp else 34.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ShopBulletLine("Remove obligatory ads")
                            ShopBulletLine("Remove banner ads")
                            ShopBulletLine("Keep optional reward ads")
                        }
                    }
                }
            }

            // 2. "Bundles" Section Banner
            item {
                StitchSectionBanner("Bundles")
            }

            // 3 & 4. Basic Bundle & Pro Bundle (Side-by-side on >=600dp tablets/foldables)
            if (adaptive.shopColumns >= 2) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BasicBundleCard(
                            onPurchase = onPurchaseBasicBundle,
                            modifier = Modifier.weight(1f)
                        )
                        ProBundleCard(
                            onPurchase = onPurchaseProBundle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    BasicBundleCard(onPurchase = onPurchaseBasicBundle)
                }
                item {
                    ProBundleCard(onPurchase = onPurchaseProBundle)
                }
            }

            // 5. "Coins" Section Banner
            item {
                StitchSectionBanner("Coins")
            }

            // 6. Coin Packs (2x2 grid on wide screens, single column on phones)
            if (adaptive.shopColumns >= 2) {
                items(coinPacks.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { (label, amount, price) ->
                            CoinPackCard(
                                label = label,
                                amount = amount,
                                price = price,
                                onPurchase = { onPurchaseCoinPack(amount, price) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(coinPacks) { (label, amount, price) ->
                    CoinPackCard(
                        label = label,
                        amount = amount,
                        price = price,
                        onPurchase = { onPurchaseCoinPack(amount, price) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BasicBundleCard(
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    StitchShopStripCard(
        footerTitle = "Basic Bundle",
        footerTopColor = PrimaryContainerAmethyst,
        footerBottomColor = PrimaryAmethyst,
        footerTitleColor = Color.White,
        footerStrokeTitle = true,
        priceText = "$2.99",
        buttonEnabled = true,
        buttonTestTag = "shop_basic_bundle_button",
        onButtonClick = onPurchase,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BundleRewardBadge(Icons.Rounded.MonetizationOn, "500", "Coins", Color(0xFFB86200), Modifier.weight(1f))
            BundleRewardBadge(Icons.Rounded.Shuffle, "x2", "Shuffle", PrimaryAmethyst, Modifier.weight(1f))
            BundleRewardBadge(Icons.Rounded.Gavel, "x2", "Smash", CandyRed, Modifier.weight(1f))
            BundleRewardBadge(Icons.Rounded.AutoFixHigh, "x2", "Wand", CandyBlue, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProBundleCard(
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    StitchShopStripCard(
        footerTitle = "Pro Bundle",
        footerTopColor = CandyBlueTop,
        footerBottomColor = CandyBlue,
        footerTitleColor = Color.White,
        footerStrokeTitle = true,
        priceText = "$7.99",
        buttonEnabled = true,
        buttonTestTag = "shop_pro_bundle_button",
        onButtonClick = onPurchase,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BundleRewardBadge(Icons.Rounded.MonetizationOn, "1,500", "Coins", Color(0xFFB86200), Modifier.weight(1f))
            BundleRewardBadge(Icons.Rounded.Favorite, "2hr", "∞ Lives", CandyRed, Modifier.weight(1f))
            BundleRewardBadge(Icons.Rounded.AutoAwesome, "x5", "All 4", PrimaryAmethyst, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CoinPackCard(
    label: String,
    amount: Int,
    price: String,
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpec.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CreamWell,
        border = BorderStroke(3.5.dp, RoyalRim),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (adaptive.isNarrowPhone) 11.dp else 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (adaptive.isNarrowPhone) 42.dp else 48.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(CandyAmberTop, GoldCoin)))
                        .border(2.dp, RoyalRim, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = OnCandyAmber,
                        modifier = Modifier.size(if (adaptive.isNarrowPhone) 24.dp else 28.dp)
                    )
                }
                Spacer(Modifier.width(if (adaptive.isNarrowPhone) 9.dp else 12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        fontFamily = DynaPuffFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (adaptive.isNarrowPhone) 16.sp else 18.sp,
                        color = OnCreamWell,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Instant coin top-up",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = OnCreamWell.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            GlossyButton(
                text = price,
                onClick = onPurchase,
                style = CandyStyle.GREEN,
                fontSize = 15.sp,
                minHeight = 46.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.widthIn(min = 86.dp),
                testTag = "shop_coin_pack_$amount"
            )
        }
    }
}

@Composable
private fun StitchSectionBanner(title: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PrimaryAmethyst,
        border = BorderStroke(2.5.dp, CreamWell),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PrimaryContainerAmethyst, PrimaryAmethyst)))
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            StrokedText(
                text = title,
                fontSize = 20.sp,
                color = Color.White,
                strokeWidthPx = 5f
            )
        }
    }
}

@Composable
private fun StitchShopStripCard(
    footerTitle: String,
    footerTopColor: Color,
    footerBottomColor: Color,
    footerTitleColor: Color,
    footerStrokeTitle: Boolean,
    priceText: String,
    buttonEnabled: Boolean,
    buttonTestTag: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    bodyContent: @Composable () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val cardShape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape)
            .clip(cardShape)
            .background(CreamWell)
            .border(3.5.dp, RoyalRim, cardShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (adaptive.isNarrowPhone) 12.dp else 14.dp)
        ) {
            bodyContent()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(footerTopColor, footerBottomColor)))
                .padding(horizontal = if (adaptive.isNarrowPhone) 12.dp else 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (footerStrokeTitle) {
                StrokedText(
                    text = footerTitle,
                    fontSize = if (adaptive.isNarrowPhone) 16.sp else 18.sp,
                    color = footerTitleColor,
                    strokeWidthPx = 4.5f,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = footerTitle,
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (adaptive.isNarrowPhone) 16.sp else 18.sp,
                    color = footerTitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.width(10.dp))
            GlossyButton(
                text = priceText,
                onClick = onButtonClick,
                enabled = buttonEnabled,
                style = CandyStyle.GREEN,
                fontSize = 15.sp,
                minHeight = 46.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.widthIn(min = 86.dp),
                testTag = buttonTestTag
            )
        }
    }
}

@Composable
private fun ShopBulletLine(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = CandyGreen,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            fontFamily = RubikFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = OnCreamWell
        )
    }
}

@Composable
private fun BundleRewardBadge(
    icon: ImageVector,
    amount: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpec.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (adaptive.isNarrowPhone) 40.dp else 46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.14f))
                .border(1.5.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(if (adaptive.isNarrowPhone) 22.dp else 26.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = amount,
            fontFamily = DynaPuffFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (adaptive.isNarrowPhone) 13.sp else 14.sp,
            color = OnCreamWell,
            maxLines = 1
        )
        Text(
            text = label,
            fontFamily = RubikFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (adaptive.isNarrowPhone) 10.sp else 11.sp,
            color = OnCreamWell.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Responsive Events & Jelly Cup Leaderboard screen:
 * Supports single column on phones and split 2-pane (prize left + leaderboard right) on >=700dp screens.
 */
@Composable
fun EventsLeaderboardScreen(
    playerState: PlayerState,
    nowMs: Long,
    onPlayCurrentLevel: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val seasonDurationMs = 3L * 24L * 60L * 60L * 1000L
    val startMs = if (playerState.leaderboardSeasonStartMs > 0L) playerState.leaderboardSeasonStartMs else nowMs
    val elapsedMs = (nowMs - startMs).coerceAtLeast(0L) % seasonDurationMs
    val remainingMs = (seasonDurationMs - elapsedMs).coerceAtLeast(0L)
    val driftTicks = (elapsedMs / 90_000L).toInt()

    val entries = remember(playerState.totalTrophies, playerState.playerName, playerState.avatarId, driftTicks) {
        val rivals = listOf(
            Triple("SugarQueen", 3, 210 + driftTicks * 2),
            Triple("MintyPop", 4, 185 + (driftTicks * 3) / 2),
            Triple("BerryBlast", 6, 160 + driftTicks),
            Triple("LemonDrop", 0, 135 + driftTicks),
            Triple("GummyKing", 2, 115 + (driftTicks * 2) / 3),
            Triple("StarrySwirl", 9, 95 + driftTicks / 2),
            Triple("FrostPanda", 1, 80 + driftTicks / 2),
            Triple("CandyFox", 7, 65 + driftTicks / 3),
            Triple("JuicyFrog", 5, 50 + driftTicks / 3),
            Triple("PlumKoala", 11, 35),
            Triple("ChillyPenguin", 8, 20),
            Triple("SunnyChick", 10, 10)
        )
        val combined = rivals.map { (name, av, score) ->
            LeaderboardEntry(0, name, av, score, isPlayer = false)
        } + LeaderboardEntry(
            rank = 0,
            name = playerState.playerName,
            avatarId = playerState.avatarId,
            trophies = playerState.totalTrophies,
            isPlayer = true
        )
        combined.sortedByDescending { it.trophies }.mapIndexed { idx, item ->
            item.copy(rank = idx + 1)
        }
    }

    val playerRank = entries.firstOrNull { it.isPlayer }?.rank ?: entries.size

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (adaptive.eventsTwoPane) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = adaptive.contentMaxWidth)
                    .padding(horizontal = adaptive.screenHorizontalPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EventsHeaderRow(remainingMs = remainingMs, isNarrow = false)
                    EventsPrizeBanner(playerRank = playerRank, onPlayCurrentLevel = onPlayCurrentLevel)
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1.12f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(entries, key = { "${it.rank}_${it.name}_${it.isPlayer}" }) { entry ->
                        LeaderboardEntryRow(entry = entry, isUnder13 = playerState.isUnder13, isNarrow = false)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = adaptive.contentMaxWidth),
                contentPadding = PaddingValues(horizontal = adaptive.screenHorizontalPadding, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    EventsHeaderRow(remainingMs = remainingMs, isNarrow = adaptive.isNarrowPhone)
                }
                item {
                    EventsPrizeBanner(playerRank = playerRank, onPlayCurrentLevel = onPlayCurrentLevel)
                }
                items(entries, key = { "${it.rank}_${it.name}_${it.isPlayer}" }) { entry ->
                    LeaderboardEntryRow(
                        entry = entry,
                        isUnder13 = playerState.isUnder13,
                        isNarrow = adaptive.isNarrowPhone
                    )
                }
            }
        }
    }
}

@Composable
private fun EventsHeaderRow(remainingMs: Long, isNarrow: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StrokedText(
            text = "Jelly Cup",
            fontSize = if (isNarrow) 23.sp else 28.sp,
            color = GoldCoin,
            strokeWidthPx = 6f,
            textAlign = TextAlign.Start,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = RoyalBackdrop,
            border = BorderStroke(2.dp, CreamWell),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = if (isNarrow) 10.dp else 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = GoldCoin,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = formatDaysHoursMins(remainingMs),
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isNarrow) 11.sp else 12.sp,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EventsPrizeBanner(playerRank: Int, onPlayCurrentLevel: () -> Unit) {
    val adaptive = LocalAdaptiveSpec.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = RoyalDeep,
        border = BorderStroke(3.5.dp, CreamWell),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StrokedText(
                        text = "1st Place Prize",
                        fontSize = if (adaptive.isNarrowPhone) 18.sp else 20.sp,
                        color = GoldCoin,
                        strokeWidthPx = 4.5f,
                        textAlign = TextAlign.Start,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Clear levels to earn Jelly Trophies!",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = CreamWell.copy(alpha = 0.9f),
                        maxLines = 2
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CandyAmberTop,
                    border = BorderStroke(2.5.dp, CreamWell),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (adaptive.isNarrowPhone) 9.dp else 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Grand Prize",
                            tint = OnCandyAmber,
                            modifier = Modifier.size(if (adaptive.isNarrowPhone) 19.dp else 22.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "5,000",
                            fontFamily = DynaPuffFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (adaptive.isNarrowPhone) 16.sp else 18.sp,
                            color = OnCandyAmber,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            GlossyButton(
                text = "Play for Trophies (You: #$playerRank)",
                onClick = onPlayCurrentLevel,
                style = CandyStyle.GREEN,
                icon = Icons.Rounded.PlayArrow,
                fontSize = 14.sp,
                testTag = "events_play_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LeaderboardEntryRow(
    entry: LeaderboardEntry,
    isUnder13: Boolean,
    isNarrow: Boolean
) {
    val highlight = entry.isPlayer
    val isFirst = entry.rank == 1
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (highlight) Color(0xFFFFF8DC) else CreamWell,
        border = BorderStroke(
            width = if (isFirst || highlight) 3.5.dp else 2.dp,
            color = when {
                highlight -> CandyAmber
                isFirst -> GoldCoin
                else -> RoyalRim.copy(alpha = 0.7f)
            }
        ),
        shadowElevation = if (isFirst || highlight) 6.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isNarrow) 10.dp else 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (isNarrow) 32.dp else 36.dp)
                    .clip(CircleShape)
                    .background(
                        when (entry.rank) {
                            1 -> GoldCoin
                            2 -> Color(0xFFCBD5E1)
                            3 -> Color(0xFFD97706)
                            else -> PrimaryAmethyst.copy(alpha = 0.14f)
                        }
                    )
                    .border(
                        width = if (entry.rank <= 3) 2.dp else 1.dp,
                        color = if (entry.rank <= 3) RoyalRim else Color(0xFFDAD0EB),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${entry.rank}",
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isNarrow) 13.sp else 15.sp,
                    color = if (entry.rank <= 3) RoyalDeep else OnCreamWell
                )
            }

            Spacer(Modifier.width(if (isNarrow) 8.dp else 10.dp))

            CandyAvatar(
                avatarId = entry.avatarId,
                size = if (isNarrow) 38.dp else 42.dp,
                borderColor = if (isFirst || highlight) GoldCoin else RoyalRim
            )

            Spacer(Modifier.width(if (isNarrow) 8.dp else 10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (entry.isPlayer) "${entry.name} (You)" else entry.name,
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isNarrow) 14.sp else 15.sp,
                    color = OnCreamWell,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.isPlayer && isUnder13) {
                    Text(
                        text = "Kid-Safe Display Name",
                        fontFamily = RubikFamily,
                        fontSize = 11.sp,
                        color = CandyGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isFirst) CandyAmberTop.copy(alpha = 0.3f) else PrimaryAmethyst.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, if (isFirst) GoldCoin else RoyalRim.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (isNarrow) 8.dp else 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Trophies",
                        tint = Color(0xFFB86200),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${entry.trophies}",
                        fontFamily = SourceCodeProFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isNarrow) 13.sp else 14.sp,
                        color = OnCreamWell,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun formatDaysHoursMins(ms: Long): String {
    val totalMin = (ms / 60_000L).coerceAtLeast(0L)
    val days = totalMin / (24L * 60L)
    val hours = (totalMin % (24L * 60L)) / 60L
    val mins = totalMin % 60L
    return "${days}d ${hours}h ${mins}m"
}
