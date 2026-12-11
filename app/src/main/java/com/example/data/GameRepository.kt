package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BoosterType
import com.example.model.LevelRecord
import com.example.model.PlayerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.playerDataStore: DataStore<Preferences> by preferencesDataStore(name = "jelly_sort_prefs")

class GameRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.playerDataStore
    private val db = AppDatabase.getInstance(appContext)
    private val levelDao = db.levelProgressDao()

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val LIVES = intPreferencesKey("lives")
        val LAST_LIFE_REGEN_MS = longPreferencesKey("last_life_regen_ms")
        val INFINITE_LIVES_UNTIL_MS = longPreferencesKey("infinite_lives_until_ms")
        val HIGHEST_UNLOCKED_LEVEL = intPreferencesKey("highest_unlocked_level")
        val BOOSTER_SHUFFLE = intPreferencesKey("booster_shuffle")
        val BOOSTER_UNDO = intPreferencesKey("booster_undo")
        val BOOSTER_SMASH = intPreferencesKey("booster_smash")
        val BOOSTER_WAND = intPreferencesKey("booster_wand")
        val SEEN_BOOSTER_TUTORIALS = stringSetPreferencesKey("seen_booster_tutorials")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DAILY_CLAIM_DATE = stringPreferencesKey("last_daily_claim_date")
        val PIGGY_BANK_COINS = intPreferencesKey("piggy_bank_coins")
        val STARTER_PACK_EXPIRES_MS = longPreferencesKey("starter_pack_expires_ms")
        val STARTER_PACK_PURCHASED = booleanPreferencesKey("starter_pack_purchased")
        val REMOVE_ADS_PURCHASED = booleanPreferencesKey("remove_ads_purchased")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val AVATAR_ID = intPreferencesKey("avatar_id")
        val AGE_YEARS = intPreferencesKey("age_years")
        val IS_UNDER_13 = booleanPreferencesKey("is_under_13")
        val PERSONALIZED_ADS = booleanPreferencesKey("personalized_ads")
        val PRIVACY_CONSENT_DONE = booleanPreferencesKey("privacy_consent_done")
        val AGE_GATE_DONE = booleanPreferencesKey("age_gate_done")
        val HOW_TO_PLAY_DONE = booleanPreferencesKey("how_to_play_done")
        val SEEN_ICE_UNLOCK = booleanPreferencesKey("seen_ice_unlock")
        val RATED_VERSION = stringPreferencesKey("rated_version")
        val BEST_COMBO = intPreferencesKey("best_combo")
        val TOTAL_TROPHIES = intPreferencesKey("total_trophies")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val LEVELS_SINCE_INTERSTITIAL = intPreferencesKey("levels_since_interstitial")
        val LEADERBOARD_SEASON_START_MS = longPreferencesKey("leaderboard_season_start_ms")
        val PLAYER_ID = stringPreferencesKey("player_id")
    }

    val playerStateFlow: Flow<PlayerState> = dataStore.data.map { prefs ->
        val seenSet = prefs[Keys.SEEN_BOOSTER_TUTORIALS].orEmpty()
            .mapNotNull { name -> BoosterType.entries.firstOrNull { it.name == name } }
            .toSet()

        PlayerState(
            coins = prefs[Keys.COINS] ?: 250,
            lives = prefs[Keys.LIVES] ?: PlayerState.MAX_LIVES,
            lastLifeRegenMs = prefs[Keys.LAST_LIFE_REGEN_MS] ?: 0L,
            infiniteLivesUntilMs = prefs[Keys.INFINITE_LIVES_UNTIL_MS] ?: 0L,
            highestUnlockedLevel = prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1,
            boosters = mapOf(
                BoosterType.SHUFFLE to (prefs[Keys.BOOSTER_SHUFFLE] ?: 2),
                BoosterType.UNDO to (prefs[Keys.BOOSTER_UNDO] ?: 2),
                BoosterType.SMASH to (prefs[Keys.BOOSTER_SMASH] ?: 2),
                BoosterType.WAND to (prefs[Keys.BOOSTER_WAND] ?: 2)
            ),
            seenBoosterTutorials = seenSet,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            lastDailyClaimDate = prefs[Keys.LAST_DAILY_CLAIM_DATE] ?: "",
            piggyBankCoins = prefs[Keys.PIGGY_BANK_COINS] ?: 20,
            starterPackExpiresMs = prefs[Keys.STARTER_PACK_EXPIRES_MS] ?: 0L,
            starterPackPurchased = prefs[Keys.STARTER_PACK_PURCHASED] ?: false,
            removeAdsPurchased = prefs[Keys.REMOVE_ADS_PURCHASED] ?: false,
            playerName = prefs[Keys.PLAYER_NAME] ?: "SweetSorter",
            avatarId = prefs[Keys.AVATAR_ID] ?: 0,
            ageYears = prefs[Keys.AGE_YEARS] ?: 22,
            isUnder13 = prefs[Keys.IS_UNDER_13] ?: false,
            personalizedAdsAllowed = prefs[Keys.PERSONALIZED_ADS] ?: false,
            privacyConsentDone = prefs[Keys.PRIVACY_CONSENT_DONE] ?: false,
            ageGateDone = prefs[Keys.AGE_GATE_DONE] ?: false,
            howToPlayDone = prefs[Keys.HOW_TO_PLAY_DONE] ?: false,
            seenIceUnlock = prefs[Keys.SEEN_ICE_UNLOCK] ?: false,
            ratedAppVersion = prefs[Keys.RATED_VERSION] ?: "",
            bestCombo = prefs[Keys.BEST_COMBO] ?: 1,
            totalTrophies = prefs[Keys.TOTAL_TROPHIES] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            reducedMotionOverride = prefs[Keys.REDUCED_MOTION] ?: false,
            levelsSinceInterstitial = prefs[Keys.LEVELS_SINCE_INTERSTITIAL] ?: 0,
            leaderboardSeasonStartMs = prefs[Keys.LEADERBOARD_SEASON_START_MS] ?: 0L,
            playerId = prefs[Keys.PLAYER_ID] ?: "JS-849201"
        )
    }

    val levelRecordsFlow: Flow<Map<Int, LevelRecord>> = levelDao.observeAllProgress().map { list ->
        list.associate { entity ->
            entity.level to LevelRecord(
                level = entity.level,
                stars = entity.stars,
                bestMovesRemaining = entity.bestMovesRemaining,
                completed = entity.completed
            )
        }
    }

    suspend fun savePlayerState(state: PlayerState) {
        dataStore.edit { prefs ->
            prefs[Keys.COINS] = state.coins
            prefs[Keys.LIVES] = state.lives
            prefs[Keys.LAST_LIFE_REGEN_MS] = state.lastLifeRegenMs
            prefs[Keys.INFINITE_LIVES_UNTIL_MS] = state.infiniteLivesUntilMs
            prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = state.highestUnlockedLevel
            prefs[Keys.BOOSTER_SHUFFLE] = state.boosters[BoosterType.SHUFFLE] ?: 0
            prefs[Keys.BOOSTER_UNDO] = state.boosters[BoosterType.UNDO] ?: 0
            prefs[Keys.BOOSTER_SMASH] = state.boosters[BoosterType.SMASH] ?: 0
            prefs[Keys.BOOSTER_WAND] = state.boosters[BoosterType.WAND] ?: 0
            prefs[Keys.SEEN_BOOSTER_TUTORIALS] = state.seenBoosterTutorials.map { it.name }.toSet()
            prefs[Keys.DAILY_STREAK] = state.dailyStreak
            prefs[Keys.LAST_DAILY_CLAIM_DATE] = state.lastDailyClaimDate
            prefs[Keys.PIGGY_BANK_COINS] = state.piggyBankCoins
            prefs[Keys.STARTER_PACK_EXPIRES_MS] = state.starterPackExpiresMs
            prefs[Keys.STARTER_PACK_PURCHASED] = state.starterPackPurchased
            prefs[Keys.REMOVE_ADS_PURCHASED] = state.removeAdsPurchased
            prefs[Keys.PLAYER_NAME] = state.playerName
            prefs[Keys.AVATAR_ID] = state.avatarId
            prefs[Keys.AGE_YEARS] = state.ageYears
            prefs[Keys.IS_UNDER_13] = state.isUnder13
            prefs[Keys.PERSONALIZED_ADS] = state.personalizedAdsAllowed
            prefs[Keys.PRIVACY_CONSENT_DONE] = state.privacyConsentDone
            prefs[Keys.AGE_GATE_DONE] = state.ageGateDone
            prefs[Keys.HOW_TO_PLAY_DONE] = state.howToPlayDone
            prefs[Keys.SEEN_ICE_UNLOCK] = state.seenIceUnlock
            prefs[Keys.RATED_VERSION] = state.ratedAppVersion
            prefs[Keys.BEST_COMBO] = state.bestCombo
            prefs[Keys.TOTAL_TROPHIES] = state.totalTrophies
            prefs[Keys.SOUND_ENABLED] = state.soundEnabled
            prefs[Keys.MUSIC_ENABLED] = state.musicEnabled
            prefs[Keys.VIBRATION_ENABLED] = state.vibrationEnabled
            prefs[Keys.LANGUAGE_CODE] = state.languageCode
            prefs[Keys.REDUCED_MOTION] = state.reducedMotionOverride
            prefs[Keys.LEVELS_SINCE_INTERSTITIAL] = state.levelsSinceInterstitial
            prefs[Keys.LEADERBOARD_SEASON_START_MS] = state.leaderboardSeasonStartMs
            prefs[Keys.PLAYER_ID] = state.playerId
        }
    }

    suspend fun recordLevelVictory(level: Int, stars: Int, movesRemaining: Int) {
        val existing = levelDao.getLevel(level)
        val merged = LevelProgressEntity(
            level = level,
            stars = maxOf(existing?.stars ?: 0, stars),
            bestMovesRemaining = maxOf(existing?.bestMovesRemaining ?: 0, movesRemaining),
            completed = true
        )
        levelDao.upsert(merged)
    }

    suspend fun clearAllLocalData() {
        dataStore.edit { it.clear() }
        levelDao.clearAll()
    }
}
