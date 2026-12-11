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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HelpOutline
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.LevelGenerator
import com.example.model.BoardUiState
import com.example.model.BoosterType
import com.example.model.ColumnState
import com.example.model.TraySlot
import com.example.ui.components.CandyMeadowBackground
import com.example.ui.components.CandyStyle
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

@Composable
fun GameplayScreen(
    board: BoardUiState,
    boosterCounts: Map<BoosterType, Int>,
    onPauseClick: () -> Unit,
    onColumnTap: (Int) -> Unit,
    onJellyTap: (colIdx: Int, jellyIdx: Int) -> Unit,
    onTrayTap: (Int) -> Unit,
    onBoosterTap: (BoosterType) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var showComboBanner by remember { mutableStateOf(false) }
    var showLevel1Guide by remember(board.levelConfig.level) {
        mutableStateOf(board.levelConfig.level == 1)
    }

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

    Box(modifier = Modifier.fillMaxSize()) {
        CandyMeadowBackground(darkenAlpha = 0.34f, blurred = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Single-Row Gameplay HUD (Pause | Level + 3-Star Bar | Moves Pill)
            GameplayTopHud(
                board = board,
                reducedMotion = reducedMotion,
                onPauseClick = onPauseClick
            )

            Spacer(Modifier.height(6.dp))

            // 2. Slim Goal Bar ("Sort X columns")
            GameplayGoalBar(
                board = board,
                isLevel1 = board.levelConfig.level == 1,
                guideVisible = showLevel1Guide,
                onToggleGuide = { showLevel1Guide = !showLevel1Guide }
            )

            // Interactive Level 1 Game Guide Card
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

            Spacer(Modifier.height(6.dp))

            // 3. Board Area inside Dark Glass Panel with Floating Combo / Hint / Booster Mode overlays
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(26.dp),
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
                            .padding(horizontal = 8.dp, vertical = 10.dp)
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
                                    fontSize = 12.sp,
                                    color = RoyalDeep,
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
                                        fontSize = 12.sp,
                                        color = RoyalDeep
                                    )
                                }
                            }
                        }

                        // Column State Markers Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            board.columns.forEachIndexed { idx, col ->
                                val isSelected = board.selectedColumnIndex == idx
                                val isHintSrc = board.hint?.sourceColumn == idx || guideSourceCol == idx
                                val isHintDst = board.hint?.targetColumn == idx || guideTargetCol == idx
                                ColumnStatusMarker(
                                    column = col,
                                    isSelected = isSelected,
                                    isHintSource = isHintSrc,
                                    isHintTarget = isHintDst,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Main Columns Grid (5..7 columns responsive)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                    isHintHighlight = isHintHighlight,
                                    isSmashMode = board.activeBoosterMode == BoosterType.SMASH,
                                    shakeSeq = if (board.shakeColumnIndex == colIdx) board.shakeSeq else 0,
                                    onColumnTap = { onColumnTap(colIdx) },
                                    onJellyTap = { jellyIdx -> onJellyTap(colIdx, jellyIdx) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                // Floating Combo xN Pop-Up
                androidx.compose.animation.AnimatedVisibility(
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
                            fontSize = 22.sp,
                            color = GoldCoin,
                            strokeWidthPx = 6f,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 4. 3-Slot Tray Panel
            TrayPanel(
                tray = board.tray,
                selectedTrayIndex = board.selectedTrayIndex,
                hintTrayIndex = board.hint?.let { if (it.sourceColumn < 0) -1 - it.sourceColumn else null },
                onTrayTap = onTrayTap
            )

            Spacer(Modifier.height(10.dp))

            // 5. Four Large Booster Buttons (Shuffle, Undo, Smash, Wand)
            BoosterActionRow(
                boosterCounts = boosterCounts,
                activeMode = board.activeBoosterMode,
                onBoosterTap = onBoosterTap
            )
        }
    }
}

@Composable
private fun GameplayTopHud(
    board: BoardUiState,
    reducedMotion: Boolean,
    onPauseClick: () -> Unit
) {
    val cfg = board.levelConfig
    val moveRatio = (board.movesLeft.toFloat() / cfg.moveLimit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val currentProjectedStars = cfg.starsForMovesRemaining(board.movesLeft)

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
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlossyCircleButton(
            icon = Icons.Rounded.Pause,
            contentDescription = "Pause game",
            onClick = onPauseClick,
            style = CandyStyle.BLUE,
            size = 48.dp,
            iconSize = 24.dp,
            testTag = "gameplay_pause_button"
        )

        // Centered Level + 3-Star Progress Pill
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(50),
            color = PrimaryContainerAmethyst,
            border = BorderStroke(2.dp, CreamWell),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StrokedText(
                    text = if (cfg.isHard) "Lv ${cfg.level}!" else "Level ${cfg.level}",
                    fontSize = 14.sp,
                    color = if (cfg.isHard) GoldCoin else Color.White,
                    strokeWidthPx = 4f
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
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
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Moves Counter Pill (Blue default, Red pulsing when <= 5 moves)
        Box(
            modifier = Modifier
                .scale(pulseScale)
                .height(48.dp)
                .testTag("gameplay_moves_pill")
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        if (board.isLowMoves) listOf(CandyRedTop, CandyRed) else listOf(CandyBlueTop, CandyBlue)
                    )
                )
                .border(2.dp, if (board.isLowMoves) GoldCoin else CreamWell, RoundedCornerShape(50))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Moves",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = CreamWell
                )
                StrokedText(
                    text = "${board.movesLeft}",
                    fontSize = 19.sp,
                    color = Color.White,
                    strokeWidthPx = 4f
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Sort $goal columns",
                fontFamily = DynaPuffFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = CreamWell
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
                fontSize = 13.sp,
                color = GoldCoin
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
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "Toggle game guide",
                            tint = if (guideVisible) RoyalDeep else CreamWell,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (guideVisible) "Hide Guide" else "Guide",
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = if (guideVisible) RoyalDeep else CreamWell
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
    suggestedMove: com.example.model.HintSuggestion?,
    onHideGuide: () -> Unit
) {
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
            stepTitle = "Level 1 Guide • Step 1: Tap $srcText"
            stepBody = "Tap a column to lift its top matching jellies, then tap a matching top color or empty column to pour. Tray slots hold 1 extra jelly anytime!"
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
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(CandyAmberTop, GoldCoin)))
                    .border(1.5.dp, RoyalDeep, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = "How to play guide",
                    tint = OnCandyAmber,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stepTitle,
                    fontFamily = DynaPuffFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = OnCreamWell
                )
                Text(
                    text = stepBody,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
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
    isHintSource: Boolean,
    isHintTarget: Boolean,
    modifier: Modifier = Modifier
) {
    val tabShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    val bgColor = when {
        column.isSorted -> CandyGreen
        column.isFrozen -> CandyBlue
        isSelected -> PrimaryContainerAmethyst
        isHintSource -> GoldCoin
        isHintTarget -> CandyGreenTop
        else -> RoyalBackdrop
    }
    val borderColor = when {
        column.isSorted || column.isFrozen || isSelected -> Color.White
        isHintSource || isHintTarget -> GoldCoin
        else -> RoyalRim
    }

    Box(
        modifier = modifier
            .height(28.dp)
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
                    modifier = Modifier.size(18.dp)
                )
            }
            column.isFrozen -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = "Frozen",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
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
                    modifier = Modifier.size(16.dp)
                )
            }
            isHintSource || isHintTarget -> {
                Text(
                    text = if (isHintSource) "TAP" else "DROP",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    color = RoyalDeep
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color(0xFF9F8CCC),
                    modifier = Modifier.size(18.dp)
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
    isHintHighlight: Boolean,
    isSmashMode: Boolean,
    shakeSeq: Int,
    onColumnTap: () -> Unit,
    onJellyTap: (Int) -> Unit,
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

    // Subtle celebration pop when column becomes sorted!
    val sortedPop = remember { Animatable(1f) }
    LaunchedEffect(column.isSorted) {
        if (column.isSorted && !reducedMotion) {
            sortedPop.snapTo(1.09f)
            sortedPop.animateTo(1f, tween(300))
        }
    }

    val colShape = RoundedCornerShape(16.dp)
    val borderColor = when {
        column.isSorted -> CandyGreenTop
        isSelected -> GoldCoin
        isHintHighlight -> CandyAmberTop
        column.isFrozen -> IceCyan
        else -> RoyalRim.copy(alpha = 0.48f)
    }
    val bgColor = when {
        column.isSorted -> CandyGreen.copy(alpha = 0.24f)
        else -> Color(0xFF2B1B63).copy(alpha = 0.72f)
    }
    val topRunStartIndex = (column.jellies.size - column.topRunCount).coerceAtLeast(0)

    Box(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .scale(sortedPop.value)
            .testTag("board_column_$colIdx")
            .clip(colShape)
            .background(bgColor)
            .border(
                width = if (isSelected || column.isSorted || isHintHighlight) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = colShape
            )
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
                val isLifted = isSelected && jelly != null && slotFromTop >= topRunStartIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (jelly != null) {
                        JellyBlock(
                            color = jelly,
                            isLifted = isLifted,
                            isSmashHighlight = isSmashMode && !column.isFrozen && !column.isSorted,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (isSmashMode) {
                                        Modifier.clickable { onJellyTap(slotFromTop) }
                                    } else Modifier
                                )
                        )
                    } else {
                        // Subtle recessed empty slot guide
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
    onTrayTap: (Int) -> Unit
) {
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
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StrokedText(
                text = "Tray",
                fontSize = 16.sp,
                color = Color.White,
                strokeWidthPx = 4f
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tray.forEachIndexed { idx, slot ->
                    val isSelected = selectedTrayIndex == idx
                    val isHint = hintTrayIndex == idx

                    if (slot.isLocked) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .testTag("tray_slot_$idx")
                                .clickable { onTrayTap(idx) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(CandyAmberTop, GoldCoin)))
                                    .border(2.dp, CreamWell, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Watch video to unlock third tray slot",
                                    tint = OnCandyAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Watch video",
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = CreamWell,
                                maxLines = 1
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("tray_slot_$idx")
                                .clip(CircleShape)
                                .background(Color(0xFF28185E))
                                .border(
                                    width = if (isSelected || isHint) 3.dp else 2.dp,
                                    color = if (isSelected || isHint) GoldCoin else RoyalRim,
                                    shape = CircleShape
                                )
                                .clickable { onTrayTap(idx) }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (slot.jelly != null) {
                                JellyBlock(
                                    color = slot.jelly,
                                    isLifted = isSelected,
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
    onBoosterTap: (BoosterType) -> Unit
) {
    val specs = listOf(
        BoosterType.SHUFFLE to Icons.Rounded.Shuffle,
        BoosterType.UNDO to Icons.AutoMirrored.Rounded.Undo,
        BoosterType.SMASH to Icons.Rounded.Gavel,
        BoosterType.WAND to Icons.Rounded.AutoFixHigh
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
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
                    size = 58.dp,
                    iconSize = 28.dp,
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
                    fontSize = 11.sp,
                    color = if (selected) GoldCoin else CreamWell
                )
            }
        }
    }
}
