package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.LevelGenerator
import com.example.model.BoardUiState
import com.example.model.BoosterType
import com.example.model.ColumnState
import com.example.model.HintSuggestion
import com.example.model.JellyColor
import com.example.model.PourAnimationEvent
import com.example.model.TraySlot
import com.example.ui.components.CandyMeadowBackground
import com.example.ui.components.CandyStyle
import com.example.ui.components.ColumnSparkleBurst
import com.example.ui.components.FlyingJellyArcOverlay
import com.example.ui.components.FrozenColumnOverlay
import com.example.ui.components.GlossyCircleButton
import com.example.ui.components.JellyBlock
import com.example.ui.components.StrokedText
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CandyBlue
import com.example.ui.theme.CandyBlueTop
import com.example.ui.theme.CandyGreen
import com.example.ui.theme.CandyGreenTop
import com.example.ui.theme.CandyPinkTop
import com.example.ui.theme.CandyRed
import com.example.ui.theme.CandyRedTop
import com.example.ui.theme.CreamWell
import com.example.ui.theme.DynaPuffFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.IceCyan
import com.example.ui.theme.LocalAdaptiveSpec
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.OnCandyAmber
import com.example.ui.theme.OnCreamWell
import com.example.ui.theme.PrimaryContainerAmethyst
import com.example.ui.theme.RoyalBackdrop
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalRim
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SourceCodeProFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private data class ActiveDragSession(
    val fromColumn: Int?,
    val fromTray: Int?,
    val color: JellyColor,
    val count: Int,
    val pointerInRoot: Offset
)

@Composable
fun GameplayScreen(
    board: BoardUiState,
    boosterCounts: Map<BoosterType, Int>,
    onPauseClick: () -> Unit,
    onColumnTap: (Int) -> Unit,
    onJellyTap: (colIdx: Int, jellyIdx: Int) -> Unit,
    onTrayTap: (Int) -> Unit,
    onBoosterTap: (BoosterType) -> Unit,
    onDirectColumnPour: (Int, Int) -> Unit = { _, _ -> },
    onDirectColumnToTray: (Int, Int) -> Unit = { _, _ -> },
    onDirectTrayToColumn: (Int, Int) -> Unit = { _, _ -> }
) {
    val reducedMotion = LocalReducedMotion.current
    val adaptive = LocalAdaptiveSpec.current
    val density = LocalDensity.current

    var showComboBanner by remember { mutableStateOf(false) }
    var showLevel1Guide by remember(board.levelConfig.level) {
        mutableStateOf(board.levelConfig.level == 1)
    }

    // Coordinate maps relative to the root GameplayScreen Box for flying arc & drag drop targeting
    var rootOffsetInWindow by remember { mutableStateOf(Offset.Zero) }
    val columnBounds = remember { mutableStateMapOf<Int, Rect>() }
    val trayBounds = remember { mutableStateMapOf<Int, Rect>() }

    // Flying pour arc & landing squash-stretch orchestration
    val flightProgress = remember { Animatable(1f) }
    var animatingPourEvent by remember { mutableStateOf<PourAnimationEvent?>(null) }
    var landedAnimEvent by remember { mutableStateOf<PourAnimationEvent?>(null) }

    // Drag-to-pour live state
    var dragSession by remember { mutableStateOf<ActiveDragSession?>(null) }
    val dragHitSlopPx = with(density) { 14.dp.toPx() }

    LaunchedEffect(board.pourAnimSeq) {
        val ev = board.lastPourEvent ?: return@LaunchedEffect
        if (board.pourAnimSeq <= 0) return@LaunchedEffect
        if (reducedMotion) {
            animatingPourEvent = null
            landedAnimEvent = ev
        } else {
            animatingPourEvent = ev
            flightProgress.snapTo(0f)
            flightProgress.animateTo(1f, tween(durationMillis = 225))
            animatingPourEvent = null
            landedAnimEvent = ev
        }
    }

    // Clear drag if board changes externally or booster mode is entered
    LaunchedEffect(board.activeBoosterMode, board.levelConfig.level) {
        dragSession = null
    }

    val hoverTargetCol: Int? = remember(dragSession) {
        val d = dragSession ?: return@remember null
        val p = d.pointerInRoot
        columnBounds.entries.firstOrNull { (idx, rect) ->
            idx != d.fromColumn && rect.inflate(dragHitSlopPx).contains(p)
        }?.key
    }
    val hoverTargetTray: Int? = remember(dragSession) {
        val d = dragSession ?: return@remember null
        if (d.fromColumn == null) return@remember null
        val p = d.pointerInRoot
        trayBounds.entries.firstOrNull { (_, rect) ->
            rect.inflate(dragHitSlopPx).contains(p)
        }?.key
    }

    // Highlight valid drop destinations when a column/tray jelly is selected OR dragged
    val activeMoveColor: JellyColor? = remember(
        dragSession,
        board.selectedColumnIndex,
        board.selectedTrayIndex,
        board.columns,
        board.tray
    ) {
        dragSession?.color
            ?: board.selectedColumnIndex?.let { board.columns.getOrNull(it)?.topColor }
            ?: board.selectedTrayIndex?.let { board.tray.getOrNull(it)?.jelly }
    }
    val activeSourceColumn: Int? = dragSession?.fromColumn ?: board.selectedColumnIndex
    val validTargetColumns: Set<Int> = remember(activeMoveColor, activeSourceColumn, board.columns) {
        if (activeMoveColor == null) emptySet()
        else board.columns.indices.filter { idx ->
            idx != activeSourceColumn && board.columns[idx].canReceive(activeMoveColor)
        }.toSet()
    }
    val highlightEmptyTraySlots = (dragSession?.fromColumn != null) ||
        (board.selectedColumnIndex != null && board.activeBoosterMode == null)

    // Live guided suggestion on Level 1 when guide is open
    val level1Move = remember(board.columns, board.tray, showLevel1Guide) {
        if (board.levelConfig.level == 1 && showLevel1Guide) {
            LevelGenerator.findBestHintMove(board.columns, board.tray)
        } else null
    }
    val guideSourceCol: Int? = if (showLevel1Guide && board.selectedColumnIndex == null) {
        level1Move?.sourceColumn?.takeIf { it >= 0 }
    } else null
    val guideTargetCol: Int? = if (showLevel1Guide && board.selectedColumnIndex != null) {
        val sel = board.selectedColumnIndex
        val selColor = board.columns.getOrNull(sel)?.topColor
        if (level1Move != null && level1Move.sourceColumn == sel) {
            level1Move.targetColumn
        } else if (selColor != null) {
            board.columns.indices.firstOrNull { idx -> idx != sel && board.columns[idx].canReceive(selColor) }
        } else null
    } else null

    LaunchedEffect(board.comboDisplaySeq) {
        if (board.comboDisplaySeq > 0 && board.combo >= 2) {
            showComboBanner = true
            delay(1600L)
            showComboBanner = false
        }
    }

    val compactControls = adaptive.isNarrowPhone || adaptive.isShortHeight

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOffsetInWindow = coords.positionInWindow()
            }
    ) {
        CandyMeadowBackground(darkenAlpha = 0.34f, blurred = true)

        if (adaptive.useLandscapeGameplaySplit) {
            // Landscape split layout: Board on left, Goal/Guide/Tray/Boosters on right
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = adaptive.screenHorizontalPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GameplayTopHud(
                        board = board,
                        reducedMotion = reducedMotion,
                        compact = true,
                        onPauseClick = onPauseClick
                    )
                    Spacer(Modifier.height(6.dp))
                    GameplayBoardCard(
                        board = board,
                        guideSourceCol = guideSourceCol,
                        guideTargetCol = guideTargetCol,
                        validTargetColumns = validTargetColumns,
                        hoverTargetCol = hoverTargetCol,
                        dragFromColumn = dragSession?.fromColumn,
                        animatingPourEvent = animatingPourEvent,
                        landedAnimEvent = landedAnimEvent,
                        showComboBanner = showComboBanner,
                        rootOffsetInWindow = rootOffsetInWindow,
                        columnBounds = columnBounds,
                        onColumnBoundsChanged = { idx, rect -> columnBounds[idx] = rect },
                        onColumnTap = onColumnTap,
                        onJellyTap = onJellyTap,
                        onColumnDragStart = { colIdx, color, count, posInRoot ->
                            dragSession = ActiveDragSession(colIdx, null, color, count, posInRoot)
                        },
                        onDragDelta = { delta ->
                            dragSession = dragSession?.copy(pointerInRoot = dragSession!!.pointerInRoot + delta)
                        },
                        onDragEnd = {
                            val d = dragSession
                            dragSession = null
                            if (d?.fromColumn != null) {
                                when {
                                    hoverTargetCol != null -> onDirectColumnPour(d.fromColumn, hoverTargetCol)
                                    hoverTargetTray != null -> onDirectColumnToTray(d.fromColumn, hoverTargetTray)
                                }
                            }
                        },
                        onDragCancel = { dragSession = null },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GameplayGoalBar(
                        board = board,
                        isLevel1 = board.levelConfig.level == 1,
                        guideVisible = showLevel1Guide,
                        compact = true,
                        onToggleGuide = { showLevel1Guide = !showLevel1Guide }
                    )

                    AnimatedVisibility(visible = board.levelConfig.level == 1 && showLevel1Guide) {
                        Level1GuideCard(
                            selectedColumn = board.selectedColumnIndex,
                            movesUsed = board.movesUsed,
                            suggestedMove = level1Move,
                            onHideGuide = { showLevel1Guide = false }
                        )
                    }

                    TrayPanel(
                        tray = board.tray,
                        selectedTrayIndex = board.selectedTrayIndex,
                        hintTrayIndex = board.hint?.let { if (it.sourceColumn < 0) -1 - it.sourceColumn else null },
                        highlightEmptyTargets = highlightEmptyTraySlots,
                        hoverTargetTray = hoverTargetTray,
                        animatingPourEvent = animatingPourEvent,
                        landedAnimEvent = landedAnimEvent,
                        rootOffsetInWindow = rootOffsetInWindow,
                        compact = true,
                        isInteractionLocked = board.activeBoosterMode != null,
                        onTrayBoundsChanged = { idx, rect -> trayBounds[idx] = rect },
                        onTrayTap = onTrayTap,
                        onTrayDragStart = { trayIdx, color, posInRoot ->
                            dragSession = ActiveDragSession(null, trayIdx, color, 1, posInRoot)
                        },
                        onDragDelta = { delta ->
                            dragSession = dragSession?.copy(pointerInRoot = dragSession!!.pointerInRoot + delta)
                        },
                        onDragEnd = {
                            val d = dragSession
                            dragSession = null
                            if (d?.fromTray != null && hoverTargetCol != null) {
                                onDirectTrayToColumn(d.fromTray, hoverTargetCol)
                            }
                        },
                        onDragCancel = { dragSession = null }
                    )

                    BoosterActionRow(
                        boosterCounts = boosterCounts,
                        activeMode = board.activeBoosterMode,
                        compact = true,
                        onBoosterTap = onBoosterTap
                    )
                }
            }
        } else {
            // Portrait / Tablet centered column layout
            val outerHPad = if (adaptive.isNarrowPhone) 8.dp else adaptive.screenHorizontalPadding
            val outerVPad = if (adaptive.isShortHeight) 4.dp else 6.dp
            val gap = if (adaptive.isShortHeight || adaptive.isNarrowPhone) 6.dp else 8.dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = outerHPad, vertical = outerVPad),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .widthIn(max = adaptive.contentMaxWidth),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GameplayTopHud(
                        board = board,
                        reducedMotion = reducedMotion,
                        compact = compactControls,
                        onPauseClick = onPauseClick
                    )

                    Spacer(Modifier.height(gap))

                    GameplayGoalBar(
                        board = board,
                        isLevel1 = board.levelConfig.level == 1,
                        guideVisible = showLevel1Guide,
                        compact = adaptive.isNarrowPhone,
                        onToggleGuide = { showLevel1Guide = !showLevel1Guide }
                    )

                    AnimatedVisibility(visible = board.levelConfig.level == 1 && showLevel1Guide) {
                        Column {
                            Spacer(Modifier.height(6.dp))
                            Level1GuideCard(
                                selectedColumn = board.selectedColumnIndex,
                                movesUsed = board.movesUsed,
                                suggestedMove = level1Move,
                                onHideGuide = { showLevel1Guide = false }
                            )
                        }
                    }

                    Spacer(Modifier.height(gap))

                    GameplayBoardCard(
                        board = board,
                        guideSourceCol = guideSourceCol,
                        guideTargetCol = guideTargetCol,
                        validTargetColumns = validTargetColumns,
                        hoverTargetCol = hoverTargetCol,
                        dragFromColumn = dragSession?.fromColumn,
                        animatingPourEvent = animatingPourEvent,
                        landedAnimEvent = landedAnimEvent,
                        showComboBanner = showComboBanner,
                        rootOffsetInWindow = rootOffsetInWindow,
                        columnBounds = columnBounds,
                        onColumnBoundsChanged = { idx, rect -> columnBounds[idx] = rect },
                        onColumnTap = onColumnTap,
                        onJellyTap = onJellyTap,
                        onColumnDragStart = { colIdx, color, count, posInRoot ->
                            dragSession = ActiveDragSession(colIdx, null, color, count, posInRoot)
                        },
                        onDragDelta = { delta ->
                            dragSession = dragSession?.copy(pointerInRoot = dragSession!!.pointerInRoot + delta)
                        },
                        onDragEnd = {
                            val d = dragSession
                            dragSession = null
                            if (d?.fromColumn != null) {
                                when {
                                    hoverTargetCol != null -> onDirectColumnPour(d.fromColumn, hoverTargetCol)
                                    hoverTargetTray != null -> onDirectColumnToTray(d.fromColumn, hoverTargetTray)
                                }
                            }
                        },
                        onDragCancel = { dragSession = null },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    Spacer(Modifier.height(gap))

                    TrayPanel(
                        tray = board.tray,
                        selectedTrayIndex = board.selectedTrayIndex,
                        hintTrayIndex = board.hint?.let { if (it.sourceColumn < 0) -1 - it.sourceColumn else null },
                        highlightEmptyTargets = highlightEmptyTraySlots,
                        hoverTargetTray = hoverTargetTray,
                        animatingPourEvent = animatingPourEvent,
                        landedAnimEvent = landedAnimEvent,
                        rootOffsetInWindow = rootOffsetInWindow,
                        compact = compactControls,
                        isInteractionLocked = board.activeBoosterMode != null,
                        onTrayBoundsChanged = { idx, rect -> trayBounds[idx] = rect },
                        onTrayTap = onTrayTap,
                        onTrayDragStart = { trayIdx, color, posInRoot ->
                            dragSession = ActiveDragSession(null, trayIdx, color, 1, posInRoot)
                        },
                        onDragDelta = { delta ->
                            dragSession = dragSession?.copy(pointerInRoot = dragSession!!.pointerInRoot + delta)
                        },
                        onDragEnd = {
                            val d = dragSession
                            dragSession = null
                            if (d?.fromTray != null && hoverTargetCol != null) {
                                onDirectTrayToColumn(d.fromTray, hoverTargetCol)
                            }
                        },
                        onDragCancel = { dragSession = null }
                    )

                    Spacer(Modifier.height(gap))

                    BoosterActionRow(
                        boosterCounts = boosterCounts,
                        activeMode = board.activeBoosterMode,
                        compact = compactControls,
                        onBoosterTap = onBoosterTap
                    )
                }
            }
        }

        // Flying parabolic jelly arc overlay
        if (animatingPourEvent != null) {
            FlyingJellyArcOverlay(
                event = animatingPourEvent,
                progress = flightProgress.value,
                columnBounds = columnBounds,
                trayBounds = trayBounds
            )
        }

        // Live floating finger-following jelly stack during drag-to-pour
        dragSession?.let { drag ->
            val refColRect = columnBounds[drag.fromColumn ?: hoverTargetCol ?: 0]
            val blockW = refColRect?.let {
                with(density) { (it.width - 8.dp.toPx()).coerceAtLeast(32f).toDp() }
            } ?: 44.dp
            val blockH = refColRect?.let {
                with(density) { (it.height / ColumnState.CAPACITY.toFloat() - 4.dp.toPx()).coerceAtLeast(20f).toDp() }
            } ?: 34.dp
            val blockWPx = with(density) { blockW.toPx() }
            val blockHPx = with(density) { blockH.toPx() }
            val visibleCount = drag.count.coerceIn(1, 3)

            Column(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (drag.pointerInRoot.x - blockWPx / 2f).roundToInt(),
                            y = (drag.pointerInRoot.y - blockHPx * visibleCount * 0.72f).roundToInt()
                        )
                    }
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        alpha = 0.96f
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                repeat(visibleCount) {
                    JellyBlock(
                        color = drag.color,
                        isLifted = true,
                        modifier = Modifier.size(width = blockW, height = blockH)
                    )
                }
            }
        }
    }
}

@Composable
private fun GameplayBoardCard(
    board: BoardUiState,
    guideSourceCol: Int?,
    guideTargetCol: Int?,
    validTargetColumns: Set<Int>,
    hoverTargetCol: Int?,
    dragFromColumn: Int?,
    animatingPourEvent: PourAnimationEvent?,
    landedAnimEvent: PourAnimationEvent?,
    showComboBanner: Boolean,
    rootOffsetInWindow: Offset,
    columnBounds: Map<Int, Rect>,
    onColumnBoundsChanged: (Int, Rect) -> Unit,
    onColumnTap: (Int) -> Unit,
    onJellyTap: (colIdx: Int, jellyIdx: Int) -> Unit,
    onColumnDragStart: (colIdx: Int, color: JellyColor, count: Int, posInRoot: Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpec.current
    val colSpacing = if (adaptive.isNarrowPhone) 4.dp else 6.dp

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(if (adaptive.isNarrowPhone) 20.dp else 26.dp),
            color = RoyalDeep.copy(alpha = 0.86f),
            border = BorderStroke(
                width = 2.5.dp,
                color = if (board.activeBoosterMode != null) GoldCoin else RoyalRim
            ),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (adaptive.isNarrowPhone) 6.dp else 8.dp, vertical = 8.dp)
            ) {
                // Active booster targeting banner or Hint banner
                if (board.activeBoosterMode != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldCoin,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = when (board.activeBoosterMode) {
                                BoosterType.SMASH -> "SMASH: Tap any unlocked jelly to pop it!"
                                BoosterType.WAND -> "WAND: Tap any column to auto-sort its top jelly!"
                                else -> ""
                            },
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (adaptive.isNarrowPhone) 11.sp else 12.sp,
                            color = RoyalDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                } else if (board.hint != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldCoin,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "Hint",
                                tint = RoyalDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (board.hint.sourceColumn >= 0) {
                                    "Try pouring Col ${board.hint.sourceColumn + 1} → Col ${board.hint.targetColumn + 1}"
                                } else {
                                    "Place Tray jelly → Col ${board.hint.targetColumn + 1}"
                                },
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (adaptive.isNarrowPhone) 11.sp else 12.sp,
                                color = RoyalDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Column State Markers Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(colSpacing)
                ) {
                    board.columns.forEachIndexed { idx, col ->
                        val isSelected = board.selectedColumnIndex == idx || dragFromColumn == idx
                        val isHintSrc = board.hint?.sourceColumn == idx || guideSourceCol == idx
                        val isHintDst = board.hint?.targetColumn == idx || guideTargetCol == idx
                        ColumnStatusMarker(
                            column = col,
                            isSelected = isSelected,
                            isValidDrop = idx in validTargetColumns,
                            isHoverTarget = hoverTargetCol == idx,
                            isHintSource = isHintSrc,
                            isHintTarget = isHintDst,
                            compact = adaptive.isNarrowPhone || adaptive.isShortHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Main Columns Grid (4..7 columns responsive)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(colSpacing),
                    verticalAlignment = Alignment.Bottom
                ) {
                    board.columns.forEachIndexed { colIdx, column ->
                        val isSelected = board.selectedColumnIndex == colIdx
                        val isHintHighlight = board.hint?.sourceColumn == colIdx ||
                            board.hint?.targetColumn == colIdx ||
                            guideSourceCol == colIdx ||
                            guideTargetCol == colIdx

                        JellyColumnView(
                            colIdx = colIdx,
                            column = column,
                            isSelected = isSelected,
                            isValidDropTarget = colIdx in validTargetColumns,
                            isHoverDropTarget = hoverTargetCol == colIdx,
                            isDraggingFromThis = dragFromColumn == colIdx,
                            isHintHighlight = isHintHighlight,
                            isSmashMode = board.activeBoosterMode == BoosterType.SMASH,
                            isBoosterModeActive = board.activeBoosterMode != null,
                            shakeSeq = if (board.shakeColumnIndex == colIdx) board.shakeSeq else 0,
                            hiddenDestinationSlotRange = if (animatingPourEvent?.toColumn == colIdx) {
                                animatingPourEvent.toStartSlot until (animatingPourEvent.toStartSlot + animatingPourEvent.count)
                            } else null,
                            landedSlotRange = if (landedAnimEvent?.toColumn == colIdx) {
                                landedAnimEvent.toStartSlot until (landedAnimEvent.toStartSlot + landedAnimEvent.count)
                            } else null,
                            landedSeq = landedAnimEvent?.seq ?: 0,
                            rootOffsetInWindow = rootOffsetInWindow,
                            onBoundsMeasured = { rect -> onColumnBoundsChanged(colIdx, rect) },
                            onColumnTap = { onColumnTap(colIdx) },
                            onJellyTap = { jellyIdx -> onJellyTap(colIdx, jellyIdx) },
                            onDragStart = { color, count, posInRoot ->
                                onColumnDragStart(colIdx, color, count, posInRoot)
                            },
                            onDragDelta = onDragDelta,
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        // Sparkle burst on newly sorted column
        ColumnSparkleBurst(
            burstSeq = board.sortedBurstSeq,
            columnIndex = board.lastSortedColumnIndex,
            columnBounds = columnBounds
        )

        // Floating Combo xN Pop-Up
        AnimatedVisibility(
            visible = showComboBanner && board.combo >= 2,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = CandyPinkTop,
                border = BorderStroke(3.dp, GoldCoin),
                shadowElevation = 10.dp
            ) {
                StrokedText(
                    text = "COMBO x${board.combo}!",
                    fontSize = if (adaptive.isNarrowPhone) 18.sp else 22.sp,
                    color = GoldCoin,
                    strokeWidthPx = 6f,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun GameplayTopHud(
    board: BoardUiState,
    reducedMotion: Boolean,
    compact: Boolean,
    onPauseClick: () -> Unit
) {
    val cfg = board.levelConfig
    val moveRatio = (board.movesLeft.toFloat() / cfg.moveLimit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val currentProjectedStars = cfg.starsForMovesRemaining(board.movesLeft)
    val hudHeight = if (compact) 44.dp else 48.dp

    val pulseScale = if (board.isLowMoves && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "lowMovesPulse")
        val s by infinite.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "movesScale"
        )
        s
    } else 1f

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
    ) {
        GlossyCircleButton(
            icon = Icons.Rounded.Pause,
            contentDescription = "Pause game",
            onClick = onPauseClick,
            style = CandyStyle.BLUE,
            size = hudHeight,
            iconSize = if (compact) 22.dp else 24.dp,
            testTag = "gameplay_pause_button"
        )

        // Centered Level + 3-Star Progress Pill
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(hudHeight),
            shape = RoundedCornerShape(50),
            color = PrimaryContainerAmethyst,
            border = BorderStroke(2.dp, CreamWell),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (compact) 9.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
            ) {
                StrokedText(
                    text = if (cfg.isHard) "Lv ${cfg.level}!" else if (compact) "Lv ${cfg.level}" else "Level ${cfg.level}",
                    fontSize = if (compact) 13.sp else 14.sp,
                    color = if (cfg.isHard) GoldCoin else Color.White,
                    strokeWidthPx = 4f,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compact) 8.dp else 10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(RoyalDeep)
                        .border(1.dp, RoyalRim, RoundedCornerShape(50))
                        .padding(1.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(moveRatio)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(CandyGreenTop, CandyGreen)))
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    for (s in 1..3) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (s <= currentProjectedStars) GoldCoin else Color(0xFF4B3D78),
                            modifier = Modifier.size(if (compact) 14.dp else 16.dp)
                        )
                    }
                }
            }
        }

        // Moves Counter Pill (Blue default, Red pulsing when <= 5 moves)
        Box(
            modifier = Modifier
                .scale(pulseScale)
                .height(hudHeight)
                .testTag("gameplay_moves_pill")
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        if (board.isLowMoves) listOf(CandyRedTop, CandyRed) else listOf(CandyBlueTop, CandyBlue)
                    )
                )
                .border(2.dp, if (board.isLowMoves) GoldCoin else CreamWell, RoundedCornerShape(50))
                .padding(horizontal = if (compact) 10.dp else 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Moves",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 11.sp,
                    color = CreamWell,
                    maxLines = 1
                )
                StrokedText(
                    text = "${board.movesLeft}",
                    fontSize = if (compact) 17.sp else 19.sp,
                    color = Color.White,
                    strokeWidthPx = 4f,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GameplayGoalBar(
    board: BoardUiState,
    isLevel1: Boolean,
    guideVisible: Boolean,
    compact: Boolean,
    onToggleGuide: () -> Unit
) {
    val done = board.sortedColumnsCount
    val goal = board.goalColumnsCount.coerceAtLeast(1)
    val frac = (done.toFloat() / goal.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = RoyalDeep.copy(alpha = 0.85f),
        border = BorderStroke(1.5.dp, RoyalRim.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 10.dp else 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
        ) {
            Text(
                text = "Sort $goal columns",
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 12.sp else 13.sp,
                color = CreamWell,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF3A296E))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(CandyGreenTop, CandyGreen)))
                )
            }
            Text(
                text = "$done/$goal",
                fontFamily = SourceCodeProFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 12.sp else 13.sp,
                color = GoldCoin,
                maxLines = 1
            )
            if (isLevel1) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (guideVisible) GoldCoin else RoyalBackdrop,
                    border = BorderStroke(1.dp, CreamWell.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .testTag("level1_guide_toggle")
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleGuide)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Toggle game guide",
                            tint = if (guideVisible) RoyalDeep else CreamWell,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (guideVisible) "Hide Guide" else "Guide",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = if (guideVisible) RoyalDeep else CreamWell,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Level1GuideCard(
    selectedColumn: Int?,
    movesUsed: Int,
    suggestedMove: HintSuggestion?,
    onHideGuide: () -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val stepTitle: String
    val stepBody: String
    when {
        selectedColumn != null -> {
            val dstText = if (suggestedMove != null && suggestedMove.sourceColumn == selectedColumn) {
                "Column ${suggestedMove.targetColumn + 1}"
            } else {
                "a column with the same top color or an empty column"
            }
            stepTitle = "Step 2: Tap $dstText to Pour!"
            stepBody = "Matching top jellies pour onto the same color or into any empty column. Fill 7 of one color to lock a column!"
        }
        movesUsed == 0 -> {
            val srcText = if (suggestedMove != null && suggestedMove.sourceColumn >= 0) {
                "Column ${suggestedMove.sourceColumn + 1}"
            } else {
                "any column"
            }
            stepTitle = "Level 1 Guide • Tap or Drag $srcText"
            stepBody = "Tap or drag top matching jellies onto the same color or an empty column. Tray slots hold 1 extra jelly anytime!"
        }
        else -> {
            val srcText = if (suggestedMove != null && suggestedMove.sourceColumn >= 0) {
                "Column ${suggestedMove.sourceColumn + 1} → Column ${suggestedMove.targetColumn + 1}"
            } else {
                "matching colors together"
            }
            stepTitle = "Great Pour! Keep Going"
            stepBody = "Next tip: try $srcText. Fill all 7 slots in a column with one color & shape to sort and lock it!"
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level1_guide_card"),
        shape = RoundedCornerShape(18.dp),
        color = CreamWell,
        border = BorderStroke(2.5.dp, GoldCoin),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (adaptive.isNarrowPhone) 10.dp else 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (adaptive.isNarrowPhone) 32.dp else 36.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(CandyAmberTop, GoldCoin)))
                    .border(1.5.dp, RoyalDeep, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = "How to play guide",
                    tint = OnCandyAmber,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stepTitle,
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (adaptive.isNarrowPhone) 12.sp else 13.sp,
                    color = OnCreamWell,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stepBody,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (adaptive.isNarrowPhone) 10.sp else 11.sp,
                    lineHeight = 14.sp,
                    color = OnCreamWell.copy(alpha = 0.85f)
                )
            }
            Text(
                text = "Got it",
                fontFamily = RubikFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = PrimaryContainerAmethyst,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GoldCoin.copy(alpha = 0.35f))
                    .clickable(onClick = onHideGuide)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun ColumnStatusMarker(
    column: ColumnState,
    isSelected: Boolean,
    isValidDrop: Boolean,
    isHoverTarget: Boolean,
    isHintSource: Boolean,
    isHintTarget: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val tabShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    val bgColor = when {
        column.isSorted -> CandyGreen
        column.isFrozen -> CandyBlue
        isHoverTarget && isValidDrop -> CandyGreenTop
        isSelected -> PrimaryContainerAmethyst
        isHintSource -> GoldCoin
        isHintTarget -> CandyGreenTop
        isValidDrop -> CandyGreen.copy(alpha = 0.72f)
        else -> RoyalBackdrop
    }
    val borderColor = when {
        column.isSorted || column.isFrozen || isSelected || isHoverTarget -> Color.White
        isHintSource || isHintTarget -> GoldCoin
        isValidDrop -> CandyGreenTop
        else -> RoyalRim
    }

    Box(
        modifier = modifier
            .height(if (compact) 24.dp else 28.dp)
            .clip(tabShape)
            .background(bgColor)
            .border(1.8.dp, borderColor, tabShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            column.isSorted -> {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Sorted column",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            column.isFrozen -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = "Frozen",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${column.frozenMovesRemaining}",
                        fontFamily = SourceCodeProFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
            }
            isSelected -> {
                Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = "Selected column",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
            isHoverTarget && isValidDrop -> {
                Text(
                    text = "DROP",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    color = RoyalDeep,
                    maxLines = 1
                )
            }
            isHintSource || isHintTarget -> {
                Text(
                    text = if (isHintSource) "TAP" else "DROP",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    color = RoyalDeep,
                    maxLines = 1
                )
            }
            isValidDrop -> {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Valid drop target",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color(0xFF9F8CCC),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun JellyColumnView(
    colIdx: Int,
    column: ColumnState,
    isSelected: Boolean,
    isValidDropTarget: Boolean,
    isHoverDropTarget: Boolean,
    isDraggingFromThis: Boolean,
    isHintHighlight: Boolean,
    isSmashMode: Boolean,
    isBoosterModeActive: Boolean,
    shakeSeq: Int,
    hiddenDestinationSlotRange: IntRange?,
    landedSlotRange: IntRange?,
    landedSeq: Int,
    rootOffsetInWindow: Offset,
    onBoundsMeasured: (Rect) -> Unit,
    onColumnTap: () -> Unit,
    onJellyTap: (Int) -> Unit,
    onDragStart: (color: JellyColor, count: Int, posInRoot: Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeSeq) {
        if (shakeSeq > 0 && !reducedMotion) {
            shakeOffset.snapTo(0f)
            val targets = listOf(-12f, 12f, -9f, 9f, -4f, 0f)
            for (t in targets) {
                shakeOffset.animateTo(t, tween(42))
            }
        }
    }

    // Celebration pop when column becomes 7/7 sorted
    val sortedPop = remember { Animatable(1f) }
    LaunchedEffect(column.isSorted) {
        if (column.isSorted && !reducedMotion) {
            sortedPop.snapTo(1.09f)
            sortedPop.animateTo(1f, tween(300))
        }
    }

    var localBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    val latestColumn by rememberUpdatedState(column)
    val latestBoosterActive by rememberUpdatedState(isBoosterModeActive)

    val colShape = RoundedCornerShape(16.dp)
    val borderColor = when {
        column.isSorted -> CandyGreenTop
        isHoverDropTarget && isValidDropTarget -> Color.White
        isSelected || isDraggingFromThis -> GoldCoin
        isValidDropTarget -> CandyGreenTop
        isHintHighlight -> CandyAmberTop
        column.isFrozen -> IceCyan
        else -> RoyalRim.copy(alpha = 0.48f)
    }
    val bgColor = when {
        column.isSorted -> CandyGreen.copy(alpha = 0.24f)
        isHoverDropTarget && isValidDropTarget -> CandyGreen.copy(alpha = 0.28f)
        isValidDropTarget -> CandyGreen.copy(alpha = 0.14f)
        else -> Color(0xFF2B1B63).copy(alpha = 0.72f)
    }
    val topRunStartIndex = (column.jellies.size - column.topRunCount).coerceAtLeast(0)

    Box(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .scale(sortedPop.value)
            .onGloballyPositioned { coords ->
                val rect = coords.boundsInWindow().translate(-rootOffsetInWindow)
                localBoundsInRoot = rect
                onBoundsMeasured(rect)
            }
            .testTag("board_column_$colIdx")
            .clip(colShape)
            .background(bgColor)
            .border(
                width = if (isSelected || column.isSorted || isHintHighlight || isValidDropTarget || isDraggingFromThis) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = colShape
            )
            .pointerInput(colIdx) {
                detectDragGestures(
                    onDragStart = { localPos ->
                        val col = latestColumn
                        val topCol = col.topColor
                        if (!latestBoosterActive && !col.isFrozen && !col.isSorted && topCol != null) {
                            onDragStart(topCol, col.topRunCount, localBoundsInRoot.topLeft + localPos)
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragDelta(dragAmount)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
            .clickable(onClick = onColumnTap)
            .padding(horizontal = 3.dp, vertical = 5.dp)
    ) {
        // Stack of 7 slots rendered top-to-bottom (slot 6 down to slot 0)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (slotFromTop in (ColumnState.CAPACITY - 1) downTo 0) {
                val jelly = column.jellies.getOrNull(slotFromTop)
                val isTopRun = jelly != null && slotFromTop >= topRunStartIndex
                val isHiddenForFlight = hiddenDestinationSlotRange?.contains(slotFromTop) == true
                val isHiddenForDrag = isDraggingFromThis && isTopRun
                val isLifted = isSelected && isTopRun
                val slotLandedSeq = if (landedSlotRange?.contains(slotFromTop) == true) landedSeq else 0

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (jelly != null && !isHiddenForFlight && !isHiddenForDrag) {
                        JellyBlock(
                            color = jelly,
                            isLifted = isLifted,
                            isSmashHighlight = isSmashMode && !column.isFrozen && !column.isSorted,
                            landedSeq = slotLandedSeq,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (isSmashMode) {
                                        Modifier.clickable { onJellyTap(slotFromTop) }
                                    } else Modifier
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoyalDeep.copy(alpha = 0.34f))
                        )
                    }
                }
            }
        }

        if (column.isFrozen) {
            FrozenColumnOverlay(movesRemaining = column.frozenMovesRemaining)
        }
    }
}

@Composable
private fun TrayPanel(
    tray: List<TraySlot>,
    selectedTrayIndex: Int?,
    hintTrayIndex: Int?,
    highlightEmptyTargets: Boolean,
    hoverTargetTray: Int?,
    animatingPourEvent: PourAnimationEvent?,
    landedAnimEvent: PourAnimationEvent?,
    rootOffsetInWindow: Offset,
    compact: Boolean,
    isInteractionLocked: Boolean,
    onTrayBoundsChanged: (Int, Rect) -> Unit,
    onTrayTap: (Int) -> Unit,
    onTrayDragStart: (trayIdx: Int, color: JellyColor, posInRoot: Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val slotSize = if (compact) 46.dp else 54.dp
    val lockSlotSize = if (compact) 42.dp else 48.dp
    val slotGap = if (compact) 8.dp else 12.dp
    val latestLocked by rememberUpdatedState(isInteractionLocked)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = RoyalDeep.copy(alpha = 0.88f),
        border = BorderStroke(2.dp, RoyalRim),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 6.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StrokedText(
                text = "Tray",
                fontSize = if (compact) 15.sp else 16.sp,
                color = Color.White,
                strokeWidthPx = 4f
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(slotGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tray.forEachIndexed { idx, slot ->
                    val isSelected = selectedTrayIndex == idx
                    val isHint = hintTrayIndex == idx
                    val isHiddenForFlight = animatingPourEvent != null && animatingPourEvent.toColumn == (-1 - idx)
                    val landedSeq = if (landedAnimEvent != null && landedAnimEvent.toColumn == (-1 - idx)) landedAnimEvent.seq else 0
                    val isValidEmptyTarget = highlightEmptyTargets && !slot.isLocked && slot.jelly == null
                    val isHover = hoverTargetTray == idx

                    if (slot.isLocked) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .testTag("tray_slot_$idx")
                                .clickable { onTrayTap(idx) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(lockSlotSize)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(CandyAmberTop, GoldCoin)))
                                    .border(2.dp, CreamWell, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Watch video to unlock third tray slot",
                                    tint = OnCandyAmber,
                                    modifier = Modifier.size(if (compact) 19.dp else 22.dp)
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Watch video",
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 9.sp else 10.sp,
                                color = CreamWell,
                                maxLines = 1
                            )
                        }
                    } else {
                        var slotBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
                        val latestSlot by rememberUpdatedState(slot)

                        Box(
                            modifier = Modifier
                                .size(slotSize)
                                .onGloballyPositioned { coords ->
                                    val rect = coords.boundsInWindow().translate(-rootOffsetInWindow)
                                    slotBoundsInRoot = rect
                                    onTrayBoundsChanged(idx, rect)
                                }
                                .testTag("tray_slot_$idx")
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isHover && slot.jelly == null -> CandyGreen.copy(alpha = 0.35f)
                                        isValidEmptyTarget -> CandyGreen.copy(alpha = 0.16f)
                                        else -> Color(0xFF28185E)
                                    }
                                )
                                .border(
                                    width = if (isSelected || isHint || (isHover && slot.jelly == null) || isValidEmptyTarget) 3.dp else 2.dp,
                                    color = when {
                                        isSelected || isHint -> GoldCoin
                                        isHover && slot.jelly == null -> Color.White
                                        isValidEmptyTarget -> CandyGreenTop
                                        else -> RoyalRim
                                    },
                                    shape = CircleShape
                                )
                                .pointerInput(idx) {
                                    detectDragGestures(
                                        onDragStart = { localPos ->
                                            val curJelly = latestSlot.jelly
                                            if (!latestLocked && curJelly != null) {
                                                onTrayDragStart(idx, curJelly, slotBoundsInRoot.topLeft + localPos)
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            onDragDelta(dragAmount)
                                        },
                                        onDragEnd = onDragEnd,
                                        onDragCancel = onDragCancel
                                    )
                                }
                                .clickable { onTrayTap(idx) }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (slot.jelly != null && !isHiddenForFlight) {
                                JellyBlock(
                                    color = slot.jelly,
                                    isLifted = isSelected,
                                    landedSeq = landedSeq,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(RoyalRim.copy(alpha = 0.25f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoosterActionRow(
    boosterCounts: Map<BoosterType, Int>,
    activeMode: BoosterType?,
    compact: Boolean,
    onBoosterTap: (BoosterType) -> Unit
) {
    val specs = listOf(
        BoosterType.SHUFFLE to Icons.Rounded.Shuffle,
        BoosterType.UNDO to Icons.AutoMirrored.Rounded.Undo,
        BoosterType.SMASH to Icons.Rounded.Gavel,
        BoosterType.WAND to Icons.Rounded.AutoFixHigh
    )
    val btnSize = if (compact) 48.dp else 58.dp
    val iconSize = if (compact) 23.dp else 28.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 2.dp else 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        specs.forEach { (type, icon) ->
            val count = boosterCounts[type] ?: 0
            val selected = activeMode == type
            val buttonStyle = when {
                selected -> CandyStyle.AMBER
                count > 0 -> CandyStyle.GREEN
                else -> CandyStyle.BLUE
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GlossyCircleButton(
                    icon = icon,
                    contentDescription = "${type.title} booster",
                    onClick = { onBoosterTap(type) },
                    style = buttonStyle,
                    size = btnSize,
                    iconSize = iconSize,
                    badgeText = if (count > 0) "$count" else "+",
                    badgeColor = if (count > 0) CandyRed else CandyAmberTop,
                    badgeTextColor = if (count > 0) Color.White else OnCandyAmber,
                    selected = selected,
                    testTag = "booster_${type.name.lowercase()}_button"
                )
                Text(
                    text = type.title.split(" ").last(),
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 11.sp,
                    color = if (selected) GoldCoin else CreamWell,
                    maxLines = 1
                )
            }
        }
    }
}
