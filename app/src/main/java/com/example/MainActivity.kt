package com.example

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ActiveModal
import com.example.model.RootDestination
import com.example.ui.components.MockAdOverlay
import com.example.ui.screens.AccountDataDeletionModal
import com.example.ui.screens.AgeGateScreen
import com.example.ui.screens.BoosterTutorialModal
import com.example.ui.screens.DailyRewardsModal
import com.example.ui.screens.DevPanelModal
import com.example.ui.screens.FeatureUnlockModal
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HardLevelWarningModal
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.LegalInfoModal
import com.example.ui.screens.LevelCompleteModal
import com.example.ui.screens.LevelFailedModal
import com.example.ui.screens.LevelStartModal
import com.example.ui.screens.LivesRefillModal
import com.example.ui.screens.MainShellScreen
import com.example.ui.screens.NoInternetModal
import com.example.ui.screens.PauseSettingsModal
import com.example.ui.screens.PiggyBankModal
import com.example.ui.screens.PowerUpShopModal
import com.example.ui.screens.PrivacyConsentScreen
import com.example.ui.screens.ProfileAvatarsModal
import com.example.ui.screens.RateUsModal
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StarterPackModal
import com.example.ui.screens.UpdateConnectionGateModal
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.JellySortTheme
import com.example.ui.theme.ProvideAdaptiveSpec
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RubikFamily
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JellySortApp()
        }
    }
}

@Composable
fun JellySortApp(vm: GameViewModel = viewModel()) {
    val context = LocalContext.current
    val systemReducedMotion = remember {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Throwable) {
            false
        }
    }

    val playerState by vm.playerState.collectAsStateWithLifecycle()
    val levelRecords by vm.levelRecords.collectAsStateWithLifecycle()
    val destination by vm.destination.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val activeModal by vm.activeModal.collectAsStateWithLifecycle()
    val mockAdState by vm.mockAdState.collectAsStateWithLifecycle()
    val boardState by vm.boardState.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val effectiveReducedMotion = systemReducedMotion || playerState.reducedMotionOverride

    BackHandler(enabled = destination == RootDestination.GAMEPLAY || activeModal != ActiveModal.None || activeTab != com.example.model.AppTab.HOME) {
        vm.onBackPressed()
    }

    JellySortTheme(reducedMotion = effectiveReducedMotion) {
        ProvideAdaptiveSpec {
            Box(modifier = Modifier.fillMaxSize()) {
            // Primary Screen Layer
            when (destination) {
                RootDestination.SPLASH -> {
                    SplashScreen(onFinished = vm::onSplashFinished)
                }

                RootDestination.PRIVACY_CONSENT -> {
                    PrivacyConsentScreen(onConsentChosen = vm::onPrivacyConsentChosen)
                }

                RootDestination.AGE_GATE -> {
                    AgeGateScreen(onAgeConfirmed = vm::onAgeConfirmed)
                }

                RootDestination.HOW_TO_PLAY -> {
                    HowToPlayScreen(onStartPlaying = vm::onHowToPlayFinished)
                }

                RootDestination.MAIN_SHELL -> {
                    // Observe 1-second clock ONLY inside MainShell so GameplayScreen never recomposes on timer ticks
                    val nowMs by vm.nowMs.collectAsStateWithLifecycle()
                    MainShellScreen(
                        activeTab = activeTab,
                        playerState = playerState,
                        levelRecords = levelRecords,
                        nowMs = nowMs,
                        isDailyClaimable = vm.isDailyClaimableToday(),
                        isStarterPackActive = vm.isStarterPackActive(nowMs),
                        onSelectTab = vm::selectTab,
                        onLevelNodeClick = vm::onLevelNodeTapped,
                        onOpenProfile = { vm.openModal(ActiveModal.ProfileAvatars) },
                        onOpenLives = { vm.openModal(ActiveModal.RefillLives) },
                        onOpenSettings = { vm.openModal(ActiveModal.PauseSettings) },
                        onOpenDaily = { vm.openModal(ActiveModal.DailyRewards) },
                        onOpenPiggy = { vm.openModal(ActiveModal.PiggyBank) },
                        onOpenStarterPack = { vm.openModal(ActiveModal.StarterPack) },
                        onOpenPowerUpShop = { vm.openModal(ActiveModal.PowerUpShop) },
                        onPurchaseRemoveAds = vm::purchaseRemoveAds,
                        onPurchaseBasicBundle = vm::purchaseBasicBundle,
                        onPurchaseProBundle = vm::purchaseProBundle,
                        onPurchaseCoinPack = vm::purchaseCoinPack
                    )
                }

                RootDestination.GAMEPLAY -> {
                    val board = boardState
                    if (board != null) {
                        GameplayScreen(
                            board = board,
                            boosterCounts = playerState.boosters,
                            onPauseClick = { vm.openModal(ActiveModal.PauseSettings) },
                            onColumnTap = vm::onColumnTapped,
                            onJellyTap = vm::onJellyTapped,
                            onTrayTap = vm::onTraySlotTapped,
                            onBoosterTap = vm::onBoosterTapped,
                            onDirectColumnPour = vm::onDirectColumnPour,
                            onDirectColumnToTray = vm::onDirectColumnToTray,
                            onDirectTrayToColumn = vm::onDirectTrayToColumn
                        )
                    }
                }
            }

            // Active Modal Layer
            when (val modal = activeModal) {
                ActiveModal.None -> Unit

                is ActiveModal.LevelStart -> {
                    LevelStartModal(
                        level = modal.level,
                        playerState = playerState,
                        onPlay = { preBoosters -> vm.startLevel(modal.level, preBoosters) },
                        onDismiss = vm::dismissModal
                    )
                }

                is ActiveModal.HardLevelWarning -> {
                    HardLevelWarningModal(
                        level = modal.level,
                        onAccept = { vm.proceedFromHardWarning(modal.level) },
                        onDismiss = vm::dismissModal
                    )
                }

                is ActiveModal.BoosterTutorial -> {
                    BoosterTutorialModal(
                        booster = modal.booster,
                        onGotIt = { vm.confirmBoosterTutorial(modal.booster) }
                    )
                }

                ActiveModal.PauseSettings -> {
                    PauseSettingsModal(
                        inGameplay = destination == RootDestination.GAMEPLAY,
                        playerState = playerState,
                        onToggleSound = vm::toggleSound,
                        onToggleMusic = vm::toggleMusic,
                        onToggleVibration = vm::toggleVibration,
                        onSelectLanguage = vm::setLanguage,
                        onOpenAccountData = { vm.openModal(ActiveModal.AccountDataDeletion) },
                        onOpenLegal = { title, body -> vm.openModal(ActiveModal.LegalInfo(title, body)) },
                        onOpenDevPanel = { vm.openModal(ActiveModal.DevPanel) },
                        onRestartLevel = { vm.restartCurrentLevel(consumeLifeOnFailure = false) },
                        onQuitToMap = { vm.quitToMap(deductLifeIfActive = true) },
                        onDismiss = vm::dismissModal
                    )
                }

                is ActiveModal.LevelComplete -> {
                    LevelCompleteModal(
                        summary = modal.summary,
                        onWatchDoubleCoins = vm::requestDoubleWinCoinsAd,
                        onNextLevel = { vm.onLevelCompleteContinue(goToNextLevel = true) },
                        onBackToMap = { vm.onLevelCompleteContinue(goToNextLevel = false) }
                    )
                }

                ActiveModal.LevelFailed -> {
                    LevelFailedModal(
                        level = boardState?.levelConfig?.level ?: playerState.highestUnlockedLevel,
                        coins = playerState.coins,
                        onWatchVideoForMoves = vm::requestFiveExtraMovesAd,
                        onBuyMovesWithCoins = vm::buyFiveExtraMovesWithCoins,
                        onTryAgain = { vm.restartCurrentLevel(consumeLifeOnFailure = true) },
                        onQuitToMap = { vm.quitToMap(deductLifeIfActive = true) }
                    )
                }

                ActiveModal.RefillLives, ActiveModal.OutOfLives -> {
                    val nowMs by vm.nowMs.collectAsStateWithLifecycle()
                    LivesRefillModal(
                        isOutOfLives = modal == ActiveModal.OutOfLives,
                        playerState = playerState,
                        nowMs = nowMs,
                        onWatchVideoForLife = vm::watchAdForFreeLife,
                        onRefillFullWithCoins = vm::refillLivesWithCoins,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.PowerUpShop -> {
                    PowerUpShopModal(
                        playerState = playerState,
                        onBuyWithCoins = vm::buyBoosterWithCoins,
                        onWatchAdForBooster = vm::watchAdForBooster,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.DailyRewards -> {
                    DailyRewardsModal(
                        streak = playerState.dailyStreak,
                        claimableToday = vm.isDailyClaimableToday(),
                        onClaim = vm::claimDailyReward,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.PiggyBank -> {
                    PiggyBankModal(
                        savedCoins = playerState.piggyBankCoins,
                        onBreakPiggy = vm::breakPiggyBank,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.StarterPack -> {
                    val nowMs by vm.nowMs.collectAsStateWithLifecycle()
                    StarterPackModal(
                        expiresMs = playerState.starterPackExpiresMs,
                        nowMs = nowMs,
                        onBuyStarterPack = vm::purchaseStarterPack,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.ProfileAvatars -> {
                    ProfileAvatarsModal(
                        playerState = playerState,
                        levelRecords = levelRecords,
                        onSaveProfile = vm::saveProfile,
                        onDismiss = vm::dismissModal
                    )
                }

                is ActiveModal.FeatureUnlock -> {
                    FeatureUnlockModal(
                        modal = modal,
                        onContinue = vm::dismissModal
                    )
                }

                ActiveModal.RateUs -> {
                    RateUsModal(
                        onSubmitRating = vm::submitRating,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.AccountDataDeletion -> {
                    AccountDataDeletionModal(
                        playerState = playerState,
                        onRestorePurchases = vm::restoreLocalPurchases,
                        onOpenPrivacy = {
                            vm.openModal(
                                ActiveModal.LegalInfo(
                                    title = "Privacy Settings",
                                    body = if (playerState.isUnder13) {
                                        "Kid-Safe Families Mode is active (Age < 13). Personalized ads are permanently disabled and display names are auto-generated."
                                    } else {
                                        "Personalized Ad Preview: ${if (playerState.personalizedAdsAllowed) "Enabled" else "Essential Only"}.\nAll data remains locally stored on your device."
                                    }
                                )
                            )
                        },
                        onConfirmDeleteAll = vm::wipeAllDataAndReset,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.UpdateConnectionGate -> {
                    UpdateConnectionGateModal(onContinueOffline = vm::dismissModal)
                }

                ActiveModal.NoInternet -> {
                    NoInternetModal(
                        onRetry = { vm.showToast("Offline mode verified — all 200 levels ready!") },
                        onContinueOffline = vm::dismissModal
                    )
                }

                is ActiveModal.LegalInfo -> {
                    LegalInfoModal(
                        title = modal.title,
                        body = modal.body,
                        onDismiss = vm::dismissModal
                    )
                }

                ActiveModal.DevPanel -> {
                    DevPanelModal(
                        onAddCoins = vm::devAddCoins,
                        onRefillLives = vm::devRefillLives,
                        onAddBoosters = vm::devAddBoosters,
                        onUnlockNext10 = { vm.devUnlockLevels(10) },
                        onUnlockAll200 = { vm.devUnlockLevels(200) },
                        onJumpLevel = vm::devJumpToLevel,
                        onPreviewModal = vm::openModal,
                        onResetAll = vm::wipeAllDataAndReset,
                        onDismiss = vm::dismissModal
                    )
                }
            }

            // Highest Z-Index: Local Simulated Ad Overlay
            MockAdOverlay(
                adState = mockAdState,
                isUnder13 = playerState.isUnder13,
                onRewardComplete = vm::onRewardedAdCompleted,
                onInterstitialComplete = vm::onInterstitialCompleted,
                onCancelRewarded = vm::onRewardedAdCancelled
            )

            // Non-intrusive Candy Toast Pill
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp, start = 24.dp, end = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalDeep.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, GoldCoin),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = toastMessage.orEmpty(),
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
        }
    }
}
