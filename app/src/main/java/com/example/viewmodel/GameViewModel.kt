package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.engine.GameSoundManager
import com.example.engine.LevelGenerator
import com.example.model.ActiveModal
import com.example.model.AppTab
import com.example.model.BoardSnapshot
import com.example.model.BoardUiState
import com.example.model.BoosterType
import com.example.model.ColumnState
import com.example.model.LevelCompleteSummary
import com.example.model.LevelRecord
import com.example.model.MockAdState
import com.example.model.PlayerState
import com.example.model.PourAnimationEvent
import com.example.model.RewardedAdAction
import com.example.model.RootDestination
import com.example.model.TraySlot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    val soundManager = GameSoundManager(application)

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _levelRecords = MutableStateFlow<Map<Int, LevelRecord>>(emptyMap())
    val levelRecords: StateFlow<Map<Int, LevelRecord>> = _levelRecords.asStateFlow()

    private val _nowMs = MutableStateFlow(System.currentTimeMillis())
    val nowMs: StateFlow<Long> = _nowMs.asStateFlow()

    private val _destination = MutableStateFlow(RootDestination.SPLASH)
    val destination: StateFlow<RootDestination> = _destination.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _activeModal = MutableStateFlow<ActiveModal>(ActiveModal.None)
    val activeModal: StateFlow<ActiveModal> = _activeModal.asStateFlow()

    private val _mockAdState = MutableStateFlow<MockAdState>(MockAdState.None)
    val mockAdState: StateFlow<MockAdState> = _mockAdState.asStateFlow()

    private val _boardState = MutableStateFlow<BoardUiState?>(null)
    val boardState: StateFlow<BoardUiState?> = _boardState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val undoStack = ArrayDeque<BoardSnapshot>()
    private var lastComboTimestampMs: Long = 0L
    private var idleHintJob: Job? = null
    private var toastJob: Job? = null
    private var initializedFromDisk = false

    init {
        viewModelScope.launch {
            repository.playerStateFlow.collect { saved ->
                val now = System.currentTimeMillis()
                val normalized = reconcileTimers(saved, now)
                _playerState.value = normalized
                soundManager.soundEnabled = normalized.soundEnabled
                soundManager.musicEnabled = normalized.musicEnabled
                soundManager.vibrationEnabled = normalized.vibrationEnabled
                if (normalized != saved) {
                    repository.savePlayerState(normalized)
                }
                initializedFromDisk = true
            }
        }

        viewModelScope.launch {
            repository.levelRecordsFlow.collect { records ->
                _levelRecords.value = records
            }
        }

        // Lightweight 1-second clock ticker (isolated from BoardUiState so gameplay never recomposes!)
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val now = System.currentTimeMillis()
                _nowMs.value = now
                if (initializedFromDisk) {
                    val current = _playerState.value
                    val updated = reconcileTimers(current, now)
                    if (updated.lives != current.lives || updated.lastLifeRegenMs != current.lastLifeRegenMs) {
                        updatePlayerState { updated }
                    }
                }
            }
        }
    }

    private fun reconcileTimers(state: PlayerState, nowMs: Long): PlayerState {
        var result = state
        if (result.leaderboardSeasonStartMs == 0L) {
            result = result.copy(leaderboardSeasonStartMs = nowMs - 14L * 3_600_000L)
        }
        if (result.lives < PlayerState.MAX_LIVES) {
            val anchor = if (result.lastLifeRegenMs == 0L) nowMs else result.lastLifeRegenMs
            val elapsed = (nowMs - anchor).coerceAtLeast(0L)
            val gained = (elapsed / PlayerState.LIFE_REGEN_INTERVAL_MS).toInt()
            if (gained > 0) {
                val newLives = (result.lives + gained).coerceAtMost(PlayerState.MAX_LIVES)
                val newAnchor = if (newLives >= PlayerState.MAX_LIVES) {
                    0L
                } else {
                    anchor + gained * PlayerState.LIFE_REGEN_INTERVAL_MS
                }
                result = result.copy(lives = newLives, lastLifeRegenMs = newAnchor)
            } else if (result.lastLifeRegenMs == 0L) {
                result = result.copy(lastLifeRegenMs = nowMs)
            }
        }
        return result
    }

    private fun updatePlayerState(transform: (PlayerState) -> PlayerState) {
        val next = transform(_playerState.value)
        _playerState.value = next
        soundManager.soundEnabled = next.soundEnabled
        soundManager.musicEnabled = next.musicEnabled
        soundManager.vibrationEnabled = next.vibrationEnabled
        viewModelScope.launch {
            repository.savePlayerState(next)
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2400L)
            _toastMessage.value = null
        }
    }

    // --- Navigation & Onboarding ---

    fun onSplashFinished() {
        soundManager.playTap()
        val p = _playerState.value
        _destination.value = when {
            !p.privacyConsentDone -> RootDestination.PRIVACY_CONSENT
            !p.ageGateDone -> RootDestination.AGE_GATE
            !p.howToPlayDone -> RootDestination.HOW_TO_PLAY
            else -> RootDestination.MAIN_SHELL
        }
        if (_destination.value == RootDestination.MAIN_SHELL && isDailyClaimableToday()) {
            _activeModal.value = ActiveModal.DailyRewards
        }
    }

    fun onPrivacyConsentChosen(personalizedAds: Boolean) {
        soundManager.playTap()
        updatePlayerState {
            it.copy(
                privacyConsentDone = true,
                personalizedAdsAllowed = if (it.isUnder13) false else personalizedAds
            )
        }
        val p = _playerState.value
        _destination.value = when {
            !p.ageGateDone -> RootDestination.AGE_GATE
            !p.howToPlayDone -> RootDestination.HOW_TO_PLAY
            else -> RootDestination.MAIN_SHELL
        }
    }

    fun onAgeConfirmed(ageYears: Int) {
        soundManager.playTap()
        val under13 = ageYears < 13
        val safeName = if (under13) {
            "JellyBuddy${(100..999).random()}"
        } else {
            _playerState.value.playerName
        }
        updatePlayerState {
            it.copy(
                ageYears = ageYears,
                isUnder13 = under13,
                ageGateDone = true,
                personalizedAdsAllowed = if (under13) false else it.personalizedAdsAllowed,
                playerName = safeName
            )
        }
        _destination.value = if (!_playerState.value.howToPlayDone) {
            RootDestination.HOW_TO_PLAY
        } else {
            RootDestination.MAIN_SHELL
        }
    }

    fun onHowToPlayFinished() {
        soundManager.playTap()
        updatePlayerState { it.copy(howToPlayDone = true) }
        _destination.value = RootDestination.MAIN_SHELL
        if (isDailyClaimableToday()) {
            _activeModal.value = ActiveModal.DailyRewards
        }
    }

    fun selectTab(tab: AppTab) {
        soundManager.playTap()
        _activeTab.value = tab
    }

    fun openModal(modal: ActiveModal) {
        soundManager.playTap()
        _activeModal.value = modal
    }

    fun dismissModal() {
        soundManager.playTap()
        _activeModal.value = ActiveModal.None
        if (_destination.value == RootDestination.GAMEPLAY) {
            scheduleIdleHint()
        }
    }

    fun onBackPressed(): Boolean {
        if (_mockAdState.value != MockAdState.None) {
            return true
        }
        if (_activeModal.value != ActiveModal.None) {
            if (_activeModal.value is ActiveModal.LevelComplete ||
                _activeModal.value is ActiveModal.LevelFailed
            ) {
                quitToMap(deductLifeIfActive = false)
            } else {
                dismissModal()
            }
            return true
        }
        if (_destination.value == RootDestination.GAMEPLAY) {
            _activeModal.value = ActiveModal.PauseSettings
            idleHintJob?.cancel()
            return true
        }
        if (_destination.value == RootDestination.MAIN_SHELL && _activeTab.value != AppTab.HOME) {
            _activeTab.value = AppTab.HOME
            return true
        }
        return false
    }

    // --- Level Entry & Gameplay Initialization ---

    fun onLevelNodeTapped(level: Int) {
        soundManager.playTap()
        val p = _playerState.value
        val now = System.currentTimeMillis()
        if (p.lives <= 0 && !p.hasInfiniteLives(now)) {
            _activeModal.value = ActiveModal.OutOfLives
            return
        }
        if (level % 10 == 0) {
            _activeModal.value = ActiveModal.HardLevelWarning(level)
        } else {
            _activeModal.value = ActiveModal.LevelStart(level)
        }
    }

    fun proceedFromHardWarning(level: Int) {
        soundManager.playTap()
        _activeModal.value = ActiveModal.LevelStart(level)
    }

    fun startLevel(level: Int, preGameBoosters: Set<BoosterType> = emptySet()) {
        val p = _playerState.value
        val now = System.currentTimeMillis()
        if (p.lives <= 0 && !p.hasInfiniteLives(now)) {
            _activeModal.value = ActiveModal.OutOfLives
            return
        }

        soundManager.playTap()
        val config = LevelGenerator.generateLevel(level)
        var columns = config.initialColumns
        var moveLimit = config.moveLimit
        var tray = listOf(
            TraySlot(null, isLocked = false),
            TraySlot(null, isLocked = false),
            TraySlot(null, isLocked = true)
        )
        var trayUnlocked = false

        // Apply selected pre-game boosters from inventory
        val spentBoosters = mutableSetOf<BoosterType>()
        if (BoosterType.SHUFFLE in preGameBoosters && (p.boosters[BoosterType.SHUFFLE] ?: 0) > 0) {
            moveLimit += 3
            spentBoosters.add(BoosterType.SHUFFLE)
        }
        if (BoosterType.SMASH in preGameBoosters && (p.boosters[BoosterType.SMASH] ?: 0) > 0) {
            tray = listOf(TraySlot(null, false), TraySlot(null, false), TraySlot(null, false))
            trayUnlocked = true
            spentBoosters.add(BoosterType.SMASH)
        }
        if (BoosterType.WAND in preGameBoosters && (p.boosters[BoosterType.WAND] ?: 0) > 0) {
            val hint = LevelGenerator.findBestHintMove(columns, emptyList())
            if (hint != null && hint.sourceColumn >= 0) {
                val src = columns[hint.sourceColumn]
                val dst = columns[hint.targetColumn]
                val top = src.topColor
                if (top != null && dst.canReceive(top)) {
                    val m = columns.toMutableList()
                    m[hint.sourceColumn] = src.copy(jellies = src.jellies.dropLast(1))
                    m[hint.targetColumn] = dst.copy(jellies = dst.jellies + top)
                    columns = m
                    spentBoosters.add(BoosterType.WAND)
                }
            }
        }

        if (spentBoosters.isNotEmpty()) {
            updatePlayerState { cur ->
                val updatedMap = cur.boosters.toMutableMap()
                spentBoosters.forEach { b ->
                    updatedMap[b] = ((updatedMap[b] ?: 0) - 1).coerceAtLeast(0)
                }
                cur.copy(boosters = updatedMap)
            }
        }

        undoStack.clear()
        lastComboTimestampMs = 0L
        _boardState.value = BoardUiState(
            levelConfig = config.copy(moveLimit = moveLimit),
            columns = columns,
            tray = tray,
            movesLeft = moveLimit,
            trayAdUnlockedThisLevel = trayUnlocked,
            lastMoveTimestampMs = now
        )
        _destination.value = RootDestination.GAMEPLAY

        // First time reaching Level 15: showcase Ice Columns feature unlock!
        if (level >= 15 && !_playerState.value.seenIceUnlock) {
            updatePlayerState { it.copy(seenIceUnlock = true) }
            _activeModal.value = ActiveModal.FeatureUnlock(
                featureTitle = "Ice Columns!",
                featureDescription = "Frozen columns are sealed in ice. Make successful pours in other columns to crack the ice counter down to 0!",
                levelNumber = 15
            )
            idleHintJob?.cancel()
        } else {
            _activeModal.value = ActiveModal.None
            scheduleIdleHint()
        }
    }

    fun restartCurrentLevel(consumeLifeOnFailure: Boolean = false) {
        val currentLevel = _boardState.value?.levelConfig?.level ?: return
        if (consumeLifeOnFailure) {
            val now = System.currentTimeMillis()
            val p = _playerState.value
            if (!p.hasInfiniteLives(now)) {
                val nextLives = (p.lives - 1).coerceAtLeast(0)
                val anchor = if (p.lives == PlayerState.MAX_LIVES) now else p.lastLifeRegenMs
                updatePlayerState { it.copy(lives = nextLives, lastLifeRegenMs = anchor) }
                if (nextLives <= 0) {
                    _activeModal.value = ActiveModal.RefillLives
                    return
                }
            }
        }
        startLevel(currentLevel)
    }

    fun quitToMap(deductLifeIfActive: Boolean = true) {
        idleHintJob?.cancel()
        val board = _boardState.value
        if (deductLifeIfActive && board != null && board.movesUsed > 0 && !board.isVictory) {
            deductOneLife()
        }
        _activeModal.value = ActiveModal.None
        _destination.value = RootDestination.MAIN_SHELL
        _activeTab.value = AppTab.HOME
    }

    private fun deductOneLife() {
        val now = System.currentTimeMillis()
        val p = _playerState.value
        if (p.hasInfiniteLives(now)) return
        val nextLives = (p.lives - 1).coerceAtLeast(0)
        val anchor = if (p.lives == PlayerState.MAX_LIVES || p.lastLifeRegenMs == 0L) now else p.lastLifeRegenMs
        updatePlayerState { it.copy(lives = nextLives, lastLifeRegenMs = anchor) }
    }

    // --- Core Gameplay Actions ---

    fun onColumnTapped(colIdx: Int) {
        val board = _boardState.value ?: return
        if (_activeModal.value != ActiveModal.None || _mockAdState.value != MockAdState.None) return
        if (colIdx !in board.columns.indices) return

        // Handle active WAND mode
        if (board.activeBoosterMode == BoosterType.WAND) {
            executeWandOnColumn(colIdx)
            return
        }
        // Handle active SMASH mode (fallback tapping column smashes top jelly)
        if (board.activeBoosterMode == BoosterType.SMASH) {
            val col = board.columns[colIdx]
            if (col.isEmpty || col.isFrozen || col.isSorted) {
                triggerIllegalShake(colIdx)
            } else {
                executeSmashJelly(colIdx, col.jellies.lastIndex)
            }
            return
        }

        // Case 1: Placing a selected Tray jelly onto a column
        val selectedTray = board.selectedTrayIndex
        if (selectedTray != null) {
            executeTrayToColumn(board, selectedTray, colIdx)
            return
        }

        // Case 2: No column currently selected -> select this column
        val selectedCol = board.selectedColumnIndex
        if (selectedCol == null) {
            val col = board.columns[colIdx]
            if (col.isEmpty || col.isFrozen || col.isSorted) {
                triggerIllegalShake(colIdx)
                return
            }
            soundManager.playSelect()
            _boardState.value = board.copy(
                selectedColumnIndex = colIdx,
                selectedTrayIndex = null,
                hint = null
            )
            scheduleIdleHint()
            return
        }

        // Case 3: Tapping same column -> deselect
        if (selectedCol == colIdx) {
            soundManager.playTap()
            _boardState.value = board.copy(selectedColumnIndex = null)
            scheduleIdleHint()
            return
        }

        // Case 4: Pour from selectedCol -> colIdx
        executeColumnToColumn(board, selectedCol, colIdx)
    }

    /**
     * Atomic drag-to-pour between two board columns.
     */
    fun onDirectColumnPour(srcCol: Int, dstCol: Int) {
        val board = _boardState.value ?: return
        if (_activeModal.value != ActiveModal.None || _mockAdState.value != MockAdState.None) return
        if (board.activeBoosterMode != null) return
        if (srcCol !in board.columns.indices || dstCol !in board.columns.indices || srcCol == dstCol) return
        executeColumnToColumn(board, srcCol, dstCol)
    }

    /**
     * Atomic drag-to-park from a board column into a tray slot.
     */
    fun onDirectColumnToTray(srcCol: Int, trayIdx: Int) {
        val board = _boardState.value ?: return
        if (_activeModal.value != ActiveModal.None || _mockAdState.value != MockAdState.None) return
        if (board.activeBoosterMode != null) return
        if (srcCol !in board.columns.indices || trayIdx !in board.tray.indices) return

        val slot = board.tray[trayIdx]
        if (slot.isLocked) {
            onTraySlotTapped(trayIdx)
            return
        }
        if (slot.jelly != null) {
            triggerIllegalShake(srcCol)
            return
        }
        executeColumnToTray(board, srcCol, trayIdx)
    }

    /**
     * Atomic drag-to-place from a tray slot onto a board column.
     */
    fun onDirectTrayToColumn(trayIdx: Int, dstCol: Int) {
        val board = _boardState.value ?: return
        if (_activeModal.value != ActiveModal.None || _mockAdState.value != MockAdState.None) return
        if (board.activeBoosterMode != null) return
        if (trayIdx !in board.tray.indices || dstCol !in board.columns.indices) return
        executeTrayToColumn(board, trayIdx, dstCol)
    }

    private fun executeColumnToColumn(board: BoardUiState, srcColIdx: Int, dstColIdx: Int) {
        val src = board.columns[srcColIdx]
        val dst = board.columns[dstColIdx]
        val topColor = src.topColor
        if (topColor == null || src.isFrozen || src.isSorted || !dst.canReceive(topColor)) {
            triggerIllegalShake(dstColIdx)
            return
        }

        val movable = min(src.topRunCount, dst.freeSpace)
        if (movable <= 0) {
            triggerIllegalShake(dstColIdx)
            return
        }

        pushUndoSnapshot(board)
        val newCols = board.columns.toMutableList()
        val movedList = src.jellies.takeLast(movable)
        val fromTopSlot = src.jellies.lastIndex
        val toStartSlot = dst.jellies.size
        newCols[srcColIdx] = src.copy(jellies = src.jellies.dropLast(movable))
        val updatedDst = dst.copy(jellies = dst.jellies + movedList)
        newCols[dstColIdx] = updatedDst
        decrementOtherFrozenColumns(newCols, excluded = setOf(srcColIdx, dstColIdx))

        finishSuccessfulAction(
            prevBoard = board,
            newColumns = newCols,
            newTray = board.tray,
            movedCount = movable,
            justSortedColumnIndex = if (updatedDst.isSorted) dstColIdx else null,
            pourEvent = PourAnimationEvent(
                seq = board.pourAnimSeq + 1,
                fromColumn = srcColIdx,
                toColumn = dstColIdx,
                color = topColor,
                count = movable,
                fromTopSlot = fromTopSlot,
                toStartSlot = toStartSlot
            )
        )
    }

    private fun executeTrayToColumn(board: BoardUiState, trayIdx: Int, colIdx: Int) {
        val traySlot = board.tray.getOrNull(trayIdx)
        val trayJelly = traySlot?.jelly
        val targetCol = board.columns[colIdx]
        if (trayJelly != null && targetCol.canReceive(trayJelly)) {
            pushUndoSnapshot(board)
            val toStartSlot = targetCol.jellies.size
            val newCols = board.columns.toMutableList()
            val updatedTarget = targetCol.copy(jellies = targetCol.jellies + trayJelly)
            newCols[colIdx] = updatedTarget
            decrementOtherFrozenColumns(newCols, excluded = setOf(colIdx))

            val newTray = board.tray.toMutableList()
            newTray[trayIdx] = traySlot.copy(jelly = null)

            finishSuccessfulAction(
                prevBoard = board,
                newColumns = newCols,
                newTray = newTray,
                movedCount = 1,
                justSortedColumnIndex = if (updatedTarget.isSorted) colIdx else null,
                pourEvent = PourAnimationEvent(
                    seq = board.pourAnimSeq + 1,
                    fromColumn = -1 - trayIdx,
                    toColumn = colIdx,
                    color = trayJelly,
                    count = 1,
                    fromTopSlot = 0,
                    toStartSlot = toStartSlot
                )
            )
        } else {
            triggerIllegalShake(colIdx)
        }
    }

    private fun executeColumnToTray(board: BoardUiState, srcIdx: Int, slotIdx: Int) {
        val src = board.columns[srcIdx]
        val slot = board.tray[slotIdx]
        val topJelly = src.topColor
        if (topJelly == null || src.isFrozen || src.isSorted) {
            triggerIllegalShake(srcIdx)
            return
        }

        pushUndoSnapshot(board)
        val fromTopSlot = src.jellies.lastIndex
        val newCols = board.columns.toMutableList()
        newCols[srcIdx] = src.copy(jellies = src.jellies.dropLast(1))
        decrementOtherFrozenColumns(newCols, excluded = setOf(srcIdx))

        val newTray = board.tray.toMutableList()
        newTray[slotIdx] = slot.copy(jelly = topJelly)

        finishSuccessfulAction(
            prevBoard = board,
            newColumns = newCols,
            newTray = newTray,
            movedCount = 1,
            justSortedColumnIndex = null,
            pourEvent = PourAnimationEvent(
                seq = board.pourAnimSeq + 1,
                fromColumn = srcIdx,
                toColumn = -1 - slotIdx,
                color = topJelly,
                count = 1,
                fromTopSlot = fromTopSlot,
                toStartSlot = 0
            )
        )
    }

    fun onJellyTapped(colIdx: Int, jellyIndex: Int) {
        val board = _boardState.value ?: return
        if (board.activeBoosterMode == BoosterType.SMASH) {
            executeSmashJelly(colIdx, jellyIndex)
        } else {
            onColumnTapped(colIdx)
        }
    }

    fun onTraySlotTapped(slotIdx: Int) {
        val board = _boardState.value ?: return
        if (_activeModal.value != ActiveModal.None || _mockAdState.value != MockAdState.None) return
        val slot = board.tray.getOrNull(slotIdx) ?: return

        // Cancel booster targeting mode if tapping tray
        if (board.activeBoosterMode != null) {
            _boardState.value = board.copy(activeBoosterMode = null)
        }

        if (slot.isLocked) {
            soundManager.playTap()
            _mockAdState.value = MockAdState.Rewarded(
                title = "Unlock 3rd Tray Slot",
                rewardLabel = "Park an extra jelly for this entire level!",
                action = RewardedAdAction.UNLOCK_TRAY_SLOT
            )
            idleHintJob?.cancel()
            return
        }

        // Slot already contains a jelly -> select/deselect it
        if (slot.jelly != null) {
            soundManager.playSelect()
            val nextSelected = if (board.selectedTrayIndex == slotIdx) null else slotIdx
            _boardState.value = board.copy(
                selectedTrayIndex = nextSelected,
                selectedColumnIndex = null,
                hint = null
            )
            scheduleIdleHint()
            return
        }

        // Slot is empty: if a column is selected, park ONE top jelly into this tray slot!
        val srcIdx = board.selectedColumnIndex
        if (srcIdx == null) {
            showToast("Tap a column first, then tap an empty tray slot to park its top jelly.")
            soundManager.playIllegal()
            return
        }

        executeColumnToTray(board, srcIdx, slotIdx)
    }

    private fun decrementOtherFrozenColumns(cols: MutableList<ColumnState>, excluded: Set<Int>) {
        for (i in cols.indices) {
            if (i !in excluded && cols[i].frozenMovesRemaining > 0) {
                cols[i] = cols[i].copy(frozenMovesRemaining = cols[i].frozenMovesRemaining - 1)
            }
        }
    }

    private fun finishSuccessfulAction(
        prevBoard: BoardUiState,
        newColumns: List<ColumnState>,
        newTray: List<TraySlot>,
        movedCount: Int,
        justSortedColumnIndex: Int?,
        pourEvent: PourAnimationEvent
    ) {
        val now = System.currentTimeMillis()
        val nextMovesLeft = (prevBoard.movesLeft - 1).coerceAtLeast(0)
        val nextMovesUsed = prevBoard.movesUsed + 1
        val justSortedColumn = justSortedColumnIndex != null

        var nextCombo = prevBoard.combo
        var nextComboSeq = prevBoard.comboDisplaySeq
        var nextComboBonus = prevBoard.comboBonusCoins

        if (movedCount >= 2 || justSortedColumn) {
            nextCombo = if (lastComboTimestampMs > 0L && (now - lastComboTimestampMs) <= 4_000L) {
                (prevBoard.combo + 1).coerceAtMost(5)
            } else {
                2
            }
            lastComboTimestampMs = now
            nextComboSeq++
            nextComboBonus += nextCombo * 3
            if (justSortedColumn) {
                soundManager.playColumnSorted()
            } else {
                soundManager.playCombo(nextCombo)
            }
        } else {
            if (lastComboTimestampMs > 0L && (now - lastComboTimestampMs) > 4_000L) {
                nextCombo = 1
            }
            soundManager.playPour(movedCount)
        }

        val updated = prevBoard.copy(
            columns = newColumns,
            tray = newTray,
            selectedColumnIndex = null,
            selectedTrayIndex = null,
            movesLeft = nextMovesLeft,
            movesUsed = nextMovesUsed,
            activeBoosterMode = null,
            combo = nextCombo,
            maxComboInLevel = maxOf(prevBoard.maxComboInLevel, nextCombo),
            comboDisplaySeq = nextComboSeq,
            comboBonusCoins = nextComboBonus,
            hint = null,
            undoStackSize = undoStack.size,
            lastMoveTimestampMs = now,
            pourAnimSeq = pourEvent.seq,
            lastPourEvent = pourEvent,
            lastSortedColumnIndex = justSortedColumnIndex ?: prevBoard.lastSortedColumnIndex,
            sortedBurstSeq = if (justSortedColumn) prevBoard.sortedBurstSeq + 1 else prevBoard.sortedBurstSeq
        )
        _boardState.value = updated

        when {
            updated.isVictory -> {
                idleHintJob?.cancel()
                viewModelScope.launch {
                    delay(340L)
                    handleLevelVictory(updated)
                }
            }
            updated.movesLeft <= 0 -> handleLevelFailed()
            else -> scheduleIdleHint()
        }
    }

    private fun triggerIllegalShake(colIdx: Int) {
        soundManager.playIllegal()
        val board = _boardState.value ?: return
        _boardState.value = board.copy(
            selectedColumnIndex = null,
            selectedTrayIndex = null,
            shakeColumnIndex = colIdx,
            shakeSeq = board.shakeSeq + 1
        )
        scheduleIdleHint()
    }

    private fun pushUndoSnapshot(board: BoardUiState) {
        if (undoStack.size >= 30) {
            undoStack.removeFirst()
        }
        undoStack.addLast(
            BoardSnapshot(
                columns = board.columns,
                tray = board.tray,
                movesLeft = board.movesLeft,
                movesUsed = board.movesUsed,
                combo = board.combo,
                comboBonusCoins = board.comboBonusCoins,
                lastComboTimestampMs = lastComboTimestampMs
            )
        )
    }

    private fun scheduleIdleHint() {
        idleHintJob?.cancel()
        if (_destination.value != RootDestination.GAMEPLAY) return
        idleHintJob = viewModelScope.launch {
            delay(8_000L)
            val board = _boardState.value ?: return@launch
            if (_activeModal.value == ActiveModal.None && _mockAdState.value == MockAdState.None) {
                val suggestion = LevelGenerator.findBestHintMove(board.columns, board.tray)
                if (suggestion != null) {
                    _boardState.value = board.copy(hint = suggestion)
                }
            }
        }
    }

    // --- Boosters ---

    fun onBoosterTapped(booster: BoosterType) {
        val board = _boardState.value ?: return
        val p = _playerState.value
        val count = p.boosters[booster] ?: 0
        if (count <= 0) {
            soundManager.playTap()
            _activeModal.value = ActiveModal.PowerUpShop
            return
        }

        // Show first-use tutorial overlay once per booster
        if (booster !in p.seenBoosterTutorials) {
            soundManager.playTap()
            updatePlayerState { it.copy(seenBoosterTutorials = it.seenBoosterTutorials + booster) }
            _activeModal.value = ActiveModal.BoosterTutorial(booster)
            return
        }

        executeBoosterOrToggleMode(booster, board)
    }

    fun confirmBoosterTutorial(booster: BoosterType) {
        _activeModal.value = ActiveModal.None
        val board = _boardState.value ?: return
        executeBoosterOrToggleMode(booster, board)
    }

    private fun executeBoosterOrToggleMode(booster: BoosterType, board: BoardUiState) {
        when (booster) {
            BoosterType.SHUFFLE -> {
                pushUndoSnapshot(board)
                val shuffled = LevelGenerator.shufflePreservingCounts(
                    currentColumns = board.columns,
                    seed = System.currentTimeMillis()
                )
                consumeOneBooster(BoosterType.SHUFFLE)
                soundManager.playBooster()
                _boardState.value = board.copy(
                    columns = shuffled,
                    selectedColumnIndex = null,
                    selectedTrayIndex = null,
                    activeBoosterMode = null,
                    hint = null,
                    undoStackSize = undoStack.size
                )
                showToast("Board shuffled into a fresh solvable layout!")
                scheduleIdleHint()
            }

            BoosterType.UNDO -> {
                if (undoStack.isEmpty()) {
                    soundManager.playIllegal()
                    showToast("No moves to undo yet!")
                    return
                }
                val snap = undoStack.removeLast()
                lastComboTimestampMs = snap.lastComboTimestampMs
                consumeOneBooster(BoosterType.UNDO)
                soundManager.playBooster()
                _boardState.value = board.copy(
                    columns = snap.columns,
                    tray = snap.tray,
                    movesLeft = snap.movesLeft,
                    movesUsed = snap.movesUsed,
                    combo = snap.combo,
                    comboBonusCoins = snap.comboBonusCoins,
                    selectedColumnIndex = null,
                    selectedTrayIndex = null,
                    activeBoosterMode = null,
                    hint = null,
                    undoStackSize = undoStack.size
                )
                scheduleIdleHint()
            }

            BoosterType.SMASH -> {
                soundManager.playSelect()
                val nextMode = if (board.activeBoosterMode == BoosterType.SMASH) null else BoosterType.SMASH
                _boardState.value = board.copy(
                    activeBoosterMode = nextMode,
                    selectedColumnIndex = null,
                    selectedTrayIndex = null
                )
            }

            BoosterType.WAND -> {
                soundManager.playSelect()
                val nextMode = if (board.activeBoosterMode == BoosterType.WAND) null else BoosterType.WAND
                _boardState.value = board.copy(
                    activeBoosterMode = nextMode,
                    selectedColumnIndex = null,
                    selectedTrayIndex = null
                )
            }
        }
    }

    private fun executeSmashJelly(colIdx: Int, jellyIndex: Int) {
        val board = _boardState.value ?: return
        val col = board.columns.getOrNull(colIdx) ?: return
        if (col.isFrozen || col.isSorted || jellyIndex !in col.jellies.indices) {
            triggerIllegalShake(colIdx)
            return
        }
        pushUndoSnapshot(board)
        val newList = col.jellies.toMutableList().apply { removeAt(jellyIndex) }
        val newCols = board.columns.toMutableList().apply {
            this[colIdx] = col.copy(jellies = newList)
        }
        consumeOneBooster(BoosterType.SMASH)
        soundManager.playBooster()
        val updated = board.copy(
            columns = newCols,
            activeBoosterMode = null,
            selectedColumnIndex = null,
            selectedTrayIndex = null,
            hint = null,
            undoStackSize = undoStack.size
        )
        _boardState.value = updated
        if (updated.isVictory) {
            handleLevelVictory(updated)
        } else {
            scheduleIdleHint()
        }
    }

    private fun executeWandOnColumn(colIdx: Int) {
        val board = _boardState.value ?: return
        val dstIdx = LevelGenerator.findBestWandTarget(board.columns, colIdx)
        if (dstIdx == null) {
            triggerIllegalShake(colIdx)
            showToast("No matching spot available for that column right now")
            return
        }
        pushUndoSnapshot(board)
        val src = board.columns[colIdx]
        val dst = board.columns[dstIdx]
        val jelly = src.topColor ?: return
        val fromTopSlot = src.jellies.lastIndex
        val toStartSlot = dst.jellies.size
        val newCols = board.columns.toMutableList()
        newCols[colIdx] = src.copy(jellies = src.jellies.dropLast(1))
        val updatedDst = dst.copy(jellies = dst.jellies + jelly)
        newCols[dstIdx] = updatedDst

        consumeOneBooster(BoosterType.WAND)
        soundManager.playBooster()
        if (updatedDst.isSorted) soundManager.playColumnSorted()

        val nextSeq = board.pourAnimSeq + 1
        val updated = board.copy(
            columns = newCols,
            activeBoosterMode = null,
            selectedColumnIndex = null,
            selectedTrayIndex = null,
            hint = null,
            undoStackSize = undoStack.size,
            pourAnimSeq = nextSeq,
            lastPourEvent = PourAnimationEvent(
                seq = nextSeq,
                fromColumn = colIdx,
                toColumn = dstIdx,
                color = jelly,
                count = 1,
                fromTopSlot = fromTopSlot,
                toStartSlot = toStartSlot
            ),
            lastSortedColumnIndex = if (updatedDst.isSorted) dstIdx else board.lastSortedColumnIndex,
            sortedBurstSeq = if (updatedDst.isSorted) board.sortedBurstSeq + 1 else board.sortedBurstSeq
        )
        _boardState.value = updated
        if (updated.isVictory) {
            idleHintJob?.cancel()
            viewModelScope.launch {
                delay(340L)
                handleLevelVictory(updated)
            }
        } else {
            scheduleIdleHint()
        }
    }

    private fun consumeOneBooster(booster: BoosterType) {
        updatePlayerState { cur ->
            val updatedMap = cur.boosters.toMutableMap()
            updatedMap[booster] = ((updatedMap[booster] ?: 0) - 1).coerceAtLeast(0)
            cur.copy(boosters = updatedMap)
        }
    }

    // --- Victory & Fail Handling ---

    private fun handleLevelVictory(board: BoardUiState) {
        idleHintJob?.cancel()
        soundManager.playVictory()
        val cfg = board.levelConfig
        val stars = cfg.starsForMovesRemaining(board.movesLeft)
        val baseCoins = if (cfg.isHard) 25 else 10
        val starCoins = stars * if (cfg.isHard) 10 else 5
        val comboBonus = board.comboBonusCoins
        val totalEarned = baseCoins + starCoins + comboBonus
        val trophyGain = if (cfg.isHard) 25 else 10
        val now = System.currentTimeMillis()

        val summary = LevelCompleteSummary(
            level = cfg.level,
            starsEarned = stars,
            baseCoins = baseCoins,
            starCoins = starCoins,
            comboBonusCoins = comboBonus,
            maxComboReached = board.maxComboInLevel,
            isHard = cfg.isHard,
            doubled = false
        )

        viewModelScope.launch {
            repository.recordLevelVictory(cfg.level, stars, board.movesLeft)
        }

        updatePlayerState { cur ->
            val unlockNext = maxOf(cur.highestUnlockedLevel, (cfg.level + 1).coerceAtMost(PlayerState.TOTAL_LEVELS))
            val starterExpires = if (cfg.level == 5 && cur.starterPackExpiresMs == 0L && !cur.starterPackPurchased) {
                now + 24L * 3_600_000L
            } else {
                cur.starterPackExpiresMs
            }
            cur.copy(
                coins = cur.coins + totalEarned,
                highestUnlockedLevel = unlockNext,
                piggyBankCoins = (cur.piggyBankCoins + 10).coerceAtMost(PlayerState.PIGGY_BANK_CAPACITY),
                bestCombo = maxOf(cur.bestCombo, board.maxComboInLevel),
                totalTrophies = cur.totalTrophies + trophyGain,
                starterPackExpiresMs = starterExpires,
                levelsSinceInterstitial = cur.levelsSinceInterstitial + 1
            )
        }

        _activeModal.value = ActiveModal.LevelComplete(summary)
    }

    private fun handleLevelFailed() {
        idleHintJob?.cancel()
        soundManager.playFail()
        _activeModal.value = ActiveModal.LevelFailed
    }

    fun requestDoubleWinCoinsAd() {
        val current = _activeModal.value as? ActiveModal.LevelComplete ?: return
        if (current.summary.doubled) return
        soundManager.playTap()
        _mockAdState.value = MockAdState.Rewarded(
            title = "Double Your Reward!",
            rewardLabel = "Earn +${current.summary.totalCoins} extra gold coins!",
            action = RewardedAdAction.DOUBLE_WIN_COINS
        )
    }

    fun onLevelCompleteContinue(goToNextLevel: Boolean) {
        val completed = (_activeModal.value as? ActiveModal.LevelComplete)?.summary ?: return
        soundManager.playTap()
        val p = _playerState.value

        // Rate Us popup after win on levels 8, 20, 40 (max once per version)
        if (completed.level in setOf(8, 20, 40) && p.ratedAppVersion != PlayerState.APP_VERSION) {
            _activeModal.value = ActiveModal.RateUs
            if (!goToNextLevel) {
                _destination.value = RootDestination.MAIN_SHELL
            }
            return
        }

        val nextLevel = if (goToNextLevel && completed.level < PlayerState.TOTAL_LEVELS) {
            completed.level + 1
        } else {
            null
        }

        // Ad compliance: NEVER in first 3 levels; interstitial max once every 3 levels after level 6; skipped if No Ads
        val shouldShowInterstitial = !p.removeAdsPurchased &&
            completed.level > 6 &&
            p.levelsSinceInterstitial >= 3

        if (shouldShowInterstitial) {
            updatePlayerState { it.copy(levelsSinceInterstitial = 0) }
            _activeModal.value = ActiveModal.None
            _mockAdState.value = MockAdState.Interstitial(pendingNextLevel = nextLevel)
            return
        }

        advanceAfterWin(nextLevel)
    }

    private fun advanceAfterWin(nextLevel: Int?) {
        _activeModal.value = ActiveModal.None
        if (nextLevel != null) {
            onLevelNodeTapped(nextLevel)
        } else {
            _destination.value = RootDestination.MAIN_SHELL
            _activeTab.value = AppTab.HOME
        }
    }

    fun buyFiveExtraMovesWithCoins() {
        val board = _boardState.value ?: return
        val p = _playerState.value
        if (p.coins < 120) {
            soundManager.playIllegal()
            showToast("Not enough coins (need 120)")
            return
        }
        soundManager.playCoin()
        updatePlayerState { it.copy(coins = it.coins - 120) }
        _boardState.value = board.copy(movesLeft = board.movesLeft + 5)
        _activeModal.value = ActiveModal.None
        showToast("+5 Moves added! Keep sorting!")
        scheduleIdleHint()
    }

    fun requestFiveExtraMovesAd() {
        soundManager.playTap()
        _mockAdState.value = MockAdState.Rewarded(
            title = "+5 Extra Moves",
            rewardLabel = "Continue this level with 5 extra moves!",
            action = RewardedAdAction.ADD_FIVE_MOVES
        )
    }

    // --- Simulated Ad Callbacks ---

    fun onRewardedAdCompleted(action: RewardedAdAction) {
        _mockAdState.value = MockAdState.None
        soundManager.playCoin()
        when (action) {
            RewardedAdAction.UNLOCK_TRAY_SLOT -> {
                val board = _boardState.value ?: return
                val updatedTray = board.tray.mapIndexed { idx, slot ->
                    if (idx == 2) slot.copy(isLocked = false) else slot
                }
                _boardState.value = board.copy(tray = updatedTray, trayAdUnlockedThisLevel = true)
                showToast("3rd Tray slot unlocked for this level!")
                scheduleIdleHint()
            }

            RewardedAdAction.ADD_FIVE_MOVES -> {
                val board = _boardState.value ?: return
                _boardState.value = board.copy(movesLeft = board.movesLeft + 5)
                _activeModal.value = ActiveModal.None
                showToast("+5 Moves granted!")
                scheduleIdleHint()
            }

            RewardedAdAction.DOUBLE_WIN_COINS -> {
                val modal = _activeModal.value as? ActiveModal.LevelComplete ?: return
                if (!modal.summary.doubled) {
                    val bonus = modal.summary.totalCoins
                    updatePlayerState { it.copy(coins = it.coins + bonus) }
                    _activeModal.value = ActiveModal.LevelComplete(modal.summary.copy(doubled = true))
                    showToast("2X Coins! +$bonus bonus coins added!")
                }
            }

            RewardedAdAction.FREE_LIFE -> {
                updatePlayerState { cur ->
                    val nextLives = (cur.lives + 1).coerceAtMost(PlayerState.MAX_LIVES)
                    cur.copy(
                        lives = nextLives,
                        lastLifeRegenMs = if (nextLives >= PlayerState.MAX_LIVES) 0L else cur.lastLifeRegenMs
                    )
                }
                _activeModal.value = ActiveModal.None
                showToast("+1 Life restored!")
            }

            RewardedAdAction.FREE_BOOSTER_SHUFFLE -> grantBooster(BoosterType.SHUFFLE, 1)
            RewardedAdAction.FREE_BOOSTER_UNDO -> grantBooster(BoosterType.UNDO, 1)
            RewardedAdAction.FREE_BOOSTER_SMASH -> grantBooster(BoosterType.SMASH, 1)
            RewardedAdAction.FREE_BOOSTER_WAND -> grantBooster(BoosterType.WAND, 1)
        }
    }

    fun onRewardedAdCancelled() {
        _mockAdState.value = MockAdState.None
        if (_destination.value == RootDestination.GAMEPLAY && _activeModal.value == ActiveModal.None) {
            scheduleIdleHint()
        }
    }

    fun onInterstitialCompleted() {
        val pending = (_mockAdState.value as? MockAdState.Interstitial)?.pendingNextLevel
        _mockAdState.value = MockAdState.None
        advanceAfterWin(pending)
    }

    private fun grantBooster(booster: BoosterType, amount: Int) {
        updatePlayerState { cur ->
            val m = cur.boosters.toMutableMap()
            m[booster] = (m[booster] ?: 0) + amount
            cur.copy(boosters = m)
        }
        showToast("+$amount ${booster.title} added!")
    }

    // --- Economy, Shop, Daily Rewards, Piggy Bank, Profile & Settings ---

    fun buyBoosterWithCoins(booster: BoosterType) {
        val p = _playerState.value
        if (p.coins < booster.coinPrice) {
            soundManager.playIllegal()
            showToast("Need ${booster.coinPrice} coins for ${booster.title}")
            return
        }
        soundManager.playCoin()
        updatePlayerState { cur ->
            val m = cur.boosters.toMutableMap()
            m[booster] = (m[booster] ?: 0) + 1
            cur.copy(coins = cur.coins - booster.coinPrice, boosters = m)
        }
        showToast("Bought +1 ${booster.title}!")
    }

    fun watchAdForBooster(booster: BoosterType) {
        soundManager.playTap()
        val action = when (booster) {
            BoosterType.SHUFFLE -> RewardedAdAction.FREE_BOOSTER_SHUFFLE
            BoosterType.UNDO -> RewardedAdAction.FREE_BOOSTER_UNDO
            BoosterType.SMASH -> RewardedAdAction.FREE_BOOSTER_SMASH
            BoosterType.WAND -> RewardedAdAction.FREE_BOOSTER_WAND
        }
        _mockAdState.value = MockAdState.Rewarded(
            title = "Free ${booster.title}!",
            rewardLabel = "Earn +1 ${booster.title} booster for free!",
            action = action
        )
    }

    fun refillLivesWithCoins() {
        val cost = 200
        if (_playerState.value.coins < cost) {
            soundManager.playIllegal()
            showToast("Need $cost coins to refill all lives")
            return
        }
        soundManager.playCoin()
        updatePlayerState { it.copy(coins = it.coins - cost, lives = PlayerState.MAX_LIVES, lastLifeRegenMs = 0L) }
        _activeModal.value = ActiveModal.None
        showToast("Lives refilled to 5/5!")
    }

    fun watchAdForFreeLife() {
        soundManager.playTap()
        _mockAdState.value = MockAdState.Rewarded(
            title = "Free Life!",
            rewardLabel = "Restore +1 Heart right now!",
            action = RewardedAdAction.FREE_LIFE
        )
    }

    fun purchaseRemoveAds() {
        if (_playerState.value.removeAdsPurchased) return
        soundManager.playCoin()
        updatePlayerState { it.copy(removeAdsPurchased = true, coins = it.coins + 300) }
        showToast("Ads removed forever + 300 bonus coins!")
    }

    fun purchaseBasicBundle() {
        soundManager.playCoin()
        updatePlayerState { cur ->
            val m = cur.boosters.toMutableMap()
            BoosterType.entries.forEach { b -> m[b] = (m[b] ?: 0) + 2 }
            cur.copy(coins = cur.coins + 500, boosters = m)
        }
        showToast("Basic Bundle unlocked: +500 Coins & 2x Boosters!")
    }

    fun purchaseProBundle() {
        val now = System.currentTimeMillis()
        soundManager.playCoin()
        updatePlayerState { cur ->
            val m = cur.boosters.toMutableMap()
            BoosterType.entries.forEach { b -> m[b] = (m[b] ?: 0) + 5 }
            val infUntil = maxOf(cur.infiniteLivesUntilMs, now) + 2L * 3_600_000L
            cur.copy(coins = cur.coins + 1500, boosters = m, infiniteLivesUntilMs = infUntil)
        }
        showToast("Pro Bundle unlocked: +1,500 Coins, 5x Boosters & 2h ∞ Lives!")
    }

    fun purchaseCoinPack(amount: Int, priceLabel: String) {
        soundManager.playCoin()
        updatePlayerState { it.copy(coins = it.coins + amount) }
        showToast("+$amount Coins added (Mock $priceLabel)!")
    }

    fun purchaseStarterPack() {
        val now = System.currentTimeMillis()
        soundManager.playCoin()
        updatePlayerState { cur ->
            val m = cur.boosters.toMutableMap()
            BoosterType.entries.forEach { b -> m[b] = (m[b] ?: 0) + 3 }
            val infUntil = maxOf(cur.infiniteLivesUntilMs, now) + 3_600_000L
            cur.copy(
                coins = cur.coins + 1000,
                boosters = m,
                infiniteLivesUntilMs = infUntil,
                starterPackPurchased = true
            )
        }
        _activeModal.value = ActiveModal.None
        showToast("Welcome Gift claimed! +1,000 Coins, 3x Boosters & 1h ∞ Lives!")
    }

    fun breakPiggyBank() {
        val saved = _playerState.value.piggyBankCoins
        if (saved < PlayerState.PIGGY_BANK_MIN_BREAK) return
        soundManager.playVictory()
        updatePlayerState { it.copy(coins = it.coins + saved, piggyBankCoins = 0) }
        _activeModal.value = ActiveModal.None
        showToast("Smashed Piggy Bank for +$saved Coins!")
    }

    fun isStarterPackActive(nowMs: Long = _nowMs.value): Boolean {
        val p = _playerState.value
        return !p.starterPackPurchased && p.starterPackExpiresMs > nowMs
    }

    fun isDailyClaimableToday(): Boolean {
        return _playerState.value.lastDailyClaimDate != todayDateString()
    }

    fun claimDailyReward() {
        if (!isDailyClaimableToday()) return
        val today = todayDateString()
        val yesterday = yesterdayDateString()
        val p = _playerState.value
        val nextStreak = if (p.lastDailyClaimDate == yesterday) p.dailyStreak + 1 else 1
        val dayIndex = ((nextStreak - 1) % 7) + 1 // 1..7
        val now = System.currentTimeMillis()

        soundManager.playVictory()
        updatePlayerState { cur ->
            val m = cur.boosters.toMutableMap()
            var coinsAdd = 0
            var infAddMs = 0L
            when (dayIndex) {
                1 -> coinsAdd = 250
                2 -> coinsAdd = 500
                3 -> m[BoosterType.SHUFFLE] = (m[BoosterType.SHUFFLE] ?: 0) + 2
                4 -> infAddMs = 30L * 60_000L
                5 -> coinsAdd = 1000
                6 -> m[BoosterType.WAND] = (m[BoosterType.WAND] ?: 0) + 2
                7 -> {
                    coinsAdd = 2500
                    infAddMs = 60L * 60_000L
                }
            }
            val newInf = if (infAddMs > 0L) maxOf(cur.infiniteLivesUntilMs, now) + infAddMs else cur.infiniteLivesUntilMs
            cur.copy(
                coins = cur.coins + coinsAdd,
                boosters = m,
                infiniteLivesUntilMs = newInf,
                dailyStreak = nextStreak,
                lastDailyClaimDate = today
            )
        }
        showToast("Day $dayIndex Daily Reward claimed!")
        _activeModal.value = ActiveModal.None
    }

    fun saveProfile(name: String, avatarId: Int) {
        soundManager.playTap()
        updatePlayerState { it.copy(playerName = name, avatarId = avatarId) }
        _activeModal.value = ActiveModal.None
        showToast("Profile updated!")
    }

    fun submitRating(stars: Int) {
        soundManager.playCoin()
        updatePlayerState { it.copy(ratedAppVersion = PlayerState.APP_VERSION) }
        _activeModal.value = ActiveModal.None
        showToast("Thank you for your $stars-star feedback!")
    }

    fun toggleSound(enabled: Boolean) {
        updatePlayerState { it.copy(soundEnabled = enabled) }
        if (enabled) soundManager.playTap()
    }

    fun toggleMusic(enabled: Boolean) {
        updatePlayerState { it.copy(musicEnabled = enabled) }
    }

    fun toggleVibration(enabled: Boolean) {
        updatePlayerState { it.copy(vibrationEnabled = enabled) }
        if (enabled) soundManager.playTap()
    }

    fun toggleReducedMotion(enabled: Boolean) {
        updatePlayerState { it.copy(reducedMotionOverride = enabled) }
    }

    fun setLanguage(code: String) {
        soundManager.playTap()
        updatePlayerState { it.copy(languageCode = code) }
        showToast("Language set to ${code.uppercase()}")
    }

    fun restoreLocalPurchases() {
        soundManager.playTap()
        showToast("Local purchases verified on this device!")
    }

    fun wipeAllDataAndReset() {
        idleHintJob?.cancel()
        soundManager.stopAmbientMusic()
        viewModelScope.launch {
            repository.clearAllLocalData()
            undoStack.clear()
            _boardState.value = null
            _activeModal.value = ActiveModal.None
            _mockAdState.value = MockAdState.None
            _playerState.value = PlayerState()
            _levelRecords.value = emptyMap()
            _destination.value = RootDestination.PRIVACY_CONSENT
            showToast("All local data cleared.")
        }
    }

    // --- Hidden DEV QA Panel Actions ---

    fun devAddCoins() {
        soundManager.playCoin()
        updatePlayerState { it.copy(coins = it.coins + 1000) }
        showToast("DEV: +1,000 Coins")
    }

    fun devRefillLives() {
        soundManager.playCoin()
        updatePlayerState { it.copy(lives = PlayerState.MAX_LIVES, lastLifeRegenMs = 0L) }
        showToast("DEV: Lives full (5/5)")
    }

    fun devAddBoosters() {
        soundManager.playCoin()
        updatePlayerState { cur ->
            val m = cur.boosters.toMutableMap()
            BoosterType.entries.forEach { b -> m[b] = (m[b] ?: 0) + 5 }
            cur.copy(boosters = m)
        }
        showToast("DEV: +5 all boosters")
    }

    fun devUnlockLevels(delta: Int) {
        soundManager.playCoin()
        updatePlayerState {
            it.copy(highestUnlockedLevel = (it.highestUnlockedLevel + delta).coerceAtMost(PlayerState.TOTAL_LEVELS))
        }
        showToast("DEV: Unlocked up to Level ${_playerState.value.highestUnlockedLevel}")
    }

    fun devJumpToLevel(level: Int) {
        updatePlayerState { it.copy(highestUnlockedLevel = maxOf(it.highestUnlockedLevel, level)) }
        _activeModal.value = ActiveModal.None
        startLevel(level)
    }

    private fun todayDateString(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    private fun yesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.stopAmbientMusic()
    }
}
