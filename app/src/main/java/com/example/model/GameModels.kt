package com.example.model

enum class JellyShape {
    CIRCLE,
    STAR,
    TRIANGLE,
    DIAMOND,
    HEART,
    SQUARE
}

enum class JellyColor(
    val displayName: String,
    val topHex: Long,
    val bottomHex: Long,
    val rimHex: Long,
    val shape: JellyShape,
    val darkSymbol: Boolean = false
) {
    RED("Berry Red", 0xFFFF5F5F, 0xFFB90F19, 0xFFFFB3B3, JellyShape.CIRCLE, false),
    AMBER("Lemon Gold", 0xFFFFD732, 0xFFCD7800, 0xFFFFF0A6, JellyShape.STAR, true),
    GREEN("Lime Mint", 0xFF41EB55, 0xFF0A9119, 0xFFB2FFB8, JellyShape.TRIANGLE, false),
    BLUE("Sky Berry", 0xFF46A5FF, 0xFF0F55D7, 0xFFB3DAFF, JellyShape.DIAMOND, false),
    PINK("Bubblegum", 0xFFFF5FB4, 0xFFBE1469, 0xFFFFB8DF, JellyShape.HEART, false),
    PURPLE("Grape Pop", 0xFFAA69FF, 0xFF5F23CD, 0xFFDEC2FF, JellyShape.SQUARE, false)
}

enum class BoosterType(
    val title: String,
    val shortDescription: String,
    val tutorialBody: String,
    val coinPrice: Int
) {
    SHUFFLE(
        title = "Shuffle",
        shortDescription = "Remix all unsorted jellies into a fresh solvable layout",
        tutorialBody = "Stuck in a jam? Tap Shuffle to remix every unsorted jelly while keeping all sorted columns locked!",
        coinPrice = 150
    ),
    UNDO(
        title = "Undo",
        shortDescription = "Step back and reverse your previous moves",
        tutorialBody = "Changed your mind? Tap Undo to rewind your last pour, recover your move, and try another path.",
        coinPrice = 80
    ),
    SMASH(
        title = "Smash",
        shortDescription = "Tap any jelly to pop it off the board and free space",
        tutorialBody = "Activate Smash, then tap any unlocked jelly on the board to pop it and instantly free up space!",
        coinPrice = 180
    ),
    WAND(
        title = "Magic Wand",
        shortDescription = "Automatically sort a column's top jelly to the best column",
        tutorialBody = "Activate Magic Wand, then tap any column to magically zip its top jelly into the best matching spot!",
        coinPrice = 200
    )
}

data class ColumnState(
    val jellies: List<JellyColor>,
    val frozenMovesRemaining: Int = 0
) {
    companion object {
        const val CAPACITY = 7
    }

    val isEmpty: Boolean get() = jellies.isEmpty()
    val isNotEmpty: Boolean get() = jellies.isNotEmpty()
    val isFull: Boolean get() = jellies.size >= CAPACITY
    val isFrozen: Boolean get() = frozenMovesRemaining > 0
    val isSorted: Boolean get() = jellies.size == CAPACITY && jellies.all { it == jellies.first() }
    val topColor: JellyColor? get() = jellies.lastOrNull()
    val freeSpace: Int get() = (CAPACITY - jellies.size).coerceAtLeast(0)

    val topRunCount: Int
        get() {
            val top = jellies.lastOrNull() ?: return 0
            var count = 0
            for (i in jellies.lastIndex downTo 0) {
                if (jellies[i] == top) count++ else break
            }
            return count
        }

    fun canReceive(color: JellyColor): Boolean {
        if (isFrozen || isSorted || isFull) return false
        return isEmpty || topColor == color
    }
}

data class TraySlot(
    val jelly: JellyColor? = null,
    val isLocked: Boolean = false
)

data class HintSuggestion(
    val sourceColumn: Int,
    val targetColumn: Int
)

data class BoardSnapshot(
    val columns: List<ColumnState>,
    val tray: List<TraySlot>,
    val movesLeft: Int,
    val movesUsed: Int,
    val combo: Int,
    val comboBonusCoins: Int,
    val lastComboTimestampMs: Long
)

data class LevelConfig(
    val level: Int,
    val initialColumns: List<ColumnState>,
    val moveLimit: Int,
    val colorCount: Int,
    val isHard: Boolean,
    val estimatedSolutionMoves: Int
) {
    val star3MinMovesLeft: Int get() = kotlin.math.ceil(moveLimit * 0.40).toInt()
    val star2MinMovesLeft: Int get() = kotlin.math.ceil(moveLimit * 0.20).toInt()

    fun starsForMovesRemaining(movesRemaining: Int): Int {
        if (moveLimit <= 0) return 1
        val pct = movesRemaining.toFloat() / moveLimit.toFloat()
        return when {
            pct >= 0.40f -> 3
            pct >= 0.20f -> 2
            else -> 1
        }
    }
}

data class LevelRecord(
    val level: Int,
    val stars: Int,
    val bestMovesRemaining: Int,
    val completed: Boolean
)

enum class AppTab {
    SHOP,
    HOME,
    EVENTS
}

enum class RootDestination {
    SPLASH,
    PRIVACY_CONSENT,
    AGE_GATE,
    HOW_TO_PLAY,
    MAIN_SHELL,
    GAMEPLAY
}

enum class RewardedAdAction {
    UNLOCK_TRAY_SLOT,
    ADD_FIVE_MOVES,
    DOUBLE_WIN_COINS,
    FREE_LIFE,
    FREE_BOOSTER_SHUFFLE,
    FREE_BOOSTER_UNDO,
    FREE_BOOSTER_SMASH,
    FREE_BOOSTER_WAND
}

sealed interface MockAdState {
    data object None : MockAdState
    data class Rewarded(
        val title: String,
        val rewardLabel: String,
        val action: RewardedAdAction
    ) : MockAdState

    data class Interstitial(
        val pendingNextLevel: Int?
    ) : MockAdState
}

data class LevelCompleteSummary(
    val level: Int,
    val starsEarned: Int,
    val baseCoins: Int,
    val starCoins: Int,
    val comboBonusCoins: Int,
    val maxComboReached: Int,
    val isHard: Boolean,
    val doubled: Boolean = false
) {
    val totalCoins: Int get() = (baseCoins + starCoins + comboBonusCoins) * if (doubled) 2 else 1
}

sealed interface ActiveModal {
    data object None : ActiveModal
    data class LevelStart(val level: Int) : ActiveModal
    data class HardLevelWarning(val level: Int) : ActiveModal
    data object PauseSettings : ActiveModal
    data class LevelComplete(val summary: LevelCompleteSummary) : ActiveModal
    data object LevelFailed : ActiveModal
    data object RefillLives : ActiveModal
    data object OutOfLives : ActiveModal
    data object PowerUpShop : ActiveModal
    data object DailyRewards : ActiveModal
    data object ProfileAvatars : ActiveModal
    data class FeatureUnlock(
        val featureTitle: String,
        val featureDescription: String,
        val levelNumber: Int
    ) : ActiveModal

    data object RateUs : ActiveModal
    data object AccountDataDeletion : ActiveModal
    data object PiggyBank : ActiveModal
    data object StarterPack : ActiveModal
    data class BoosterTutorial(val booster: BoosterType) : ActiveModal
    data object UpdateConnectionGate : ActiveModal
    data object NoInternet : ActiveModal
    data object DevPanel : ActiveModal
    data class LegalInfo(val title: String, val body: String) : ActiveModal
}

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val avatarId: Int,
    val trophies: Int,
    val isPlayer: Boolean
)

data class PlayerState(
    val coins: Int = 250,
    val lives: Int = MAX_LIVES,
    val lastLifeRegenMs: Long = 0L,
    val infiniteLivesUntilMs: Long = 0L,
    val highestUnlockedLevel: Int = 1,
    val boosters: Map<BoosterType, Int> = mapOf(
        BoosterType.SHUFFLE to 2,
        BoosterType.UNDO to 2,
        BoosterType.SMASH to 2,
        BoosterType.WAND to 2
    ),
    val seenBoosterTutorials: Set<BoosterType> = emptySet(),
    val dailyStreak: Int = 0,
    val lastDailyClaimDate: String = "",
    val piggyBankCoins: Int = 20,
    val starterPackExpiresMs: Long = 0L,
    val starterPackPurchased: Boolean = false,
    val removeAdsPurchased: Boolean = false,
    val playerName: String = "SweetSorter",
    val avatarId: Int = 0,
    val ageYears: Int = 22,
    val isUnder13: Boolean = false,
    val personalizedAdsAllowed: Boolean = false,
    val privacyConsentDone: Boolean = false,
    val ageGateDone: Boolean = false,
    val howToPlayDone: Boolean = false,
    val seenIceUnlock: Boolean = false,
    val ratedAppVersion: String = "",
    val bestCombo: Int = 1,
    val totalTrophies: Int = 0,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val languageCode: String = "en",
    val reducedMotionOverride: Boolean = false,
    val levelsSinceInterstitial: Int = 0,
    val leaderboardSeasonStartMs: Long = 0L,
    val playerId: String = "JS-849201"
) {
    companion object {
        const val MAX_LIVES = 5
        const val LIFE_REGEN_INTERVAL_MS = 20L * 60L * 1000L // 20 minutes
        const val PIGGY_BANK_MIN_BREAK = 100
        const val PIGGY_BANK_CAPACITY = 500
        const val APP_VERSION = "1.4.2"
        const val TOTAL_LEVELS = 200
    }

    fun hasInfiniteLives(nowMs: Long): Boolean = infiniteLivesUntilMs > nowMs
}

data class PourAnimationEvent(
    val seq: Int,
    val fromColumn: Int,      // >= 0 for board column, -1 - trayIdx for tray slot
    val toColumn: Int,        // >= 0 for board column, -1 - trayIdx for tray slot
    val color: JellyColor,
    val count: Int,
    val fromTopSlot: Int,     // 0..6 slot index of the top-most moved jelly (0 for tray)
    val toStartSlot: Int      // 0..6 slot index where moved stack starts landing (0 for tray)
)

data class BoardUiState(
    val levelConfig: LevelConfig,
    val columns: List<ColumnState>,
    val tray: List<TraySlot> = listOf(
        TraySlot(jelly = null, isLocked = false),
        TraySlot(jelly = null, isLocked = false),
        TraySlot(jelly = null, isLocked = true)
    ),
    val selectedColumnIndex: Int? = null,
    val selectedTrayIndex: Int? = null,
    val movesLeft: Int = levelConfig.moveLimit,
    val movesUsed: Int = 0,
    val activeBoosterMode: BoosterType? = null,
    val combo: Int = 1,
    val maxComboInLevel: Int = 1,
    val comboDisplaySeq: Int = 0,
    val comboBonusCoins: Int = 0,
    val hint: HintSuggestion? = null,
    val shakeColumnIndex: Int? = null,
    val shakeSeq: Int = 0,
    val undoStackSize: Int = 0,
    val trayAdUnlockedThisLevel: Boolean = false,
    val lastMoveTimestampMs: Long = 0L,
    val pourAnimSeq: Int = 0,
    val lastPourEvent: PourAnimationEvent? = null,
    val lastSortedColumnIndex: Int? = null,
    val sortedBurstSeq: Int = 0
) {
    val sortedColumnsCount: Int get() = columns.count { it.isSorted }
    val goalColumnsCount: Int get() = levelConfig.colorCount
    val isVictory: Boolean get() = sortedColumnsCount >= goalColumnsCount && tray.all { it.jelly == null }
    val isLowMoves: Boolean get() = movesLeft <= 5
}
