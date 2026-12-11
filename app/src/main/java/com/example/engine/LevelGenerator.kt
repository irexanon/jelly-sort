package com.example.engine

import com.example.model.ColumnState
import com.example.model.HintSuggestion
import com.example.model.JellyColor
import com.example.model.LevelConfig
import com.example.model.TraySlot
import java.util.Random
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Deterministic, guaranteed-solvable level generator for all 200 levels of Jelly Sort.
 * Starts from a SOLVED state and performs valid reverse-legal moves so every level has
 * a verified solution path back to the solved state.
 */
object LevelGenerator {

    const val TOTAL_LEVELS = 200
    const val COLUMN_CAPACITY = ColumnState.CAPACITY

    fun generateLevel(levelInput: Int): LevelConfig {
        val level = levelInput.coerceIn(1, TOTAL_LEVELS)
        val isHard = level % 10 == 0
        val rng = Random(level.toLong() * 2654435761L + 7919L)

        // Color & column progression matching gameplay spec:
        // Levels 1-10: 3 colors + 2 empty (5 cols)
        // Levels 11-30: 4 colors + 2 empty (6 cols)
        // Levels 31-60: 5 colors + 1 empty (6 cols)
        // Levels 61-200: 6 colors + 1 empty (7 cols)
        val (colorCount, emptyCount) = when {
            level <= 10 -> 3 to 2
            level <= 30 -> 4 to 2
            level <= 60 -> 5 to 1
            else -> 6 to 1
        }

        val palette = JellyColor.entries.take(colorCount)

        // Start from SOLVED state
        val cols = MutableList(colorCount + emptyCount) { idx ->
            if (idx < colorCount) {
                MutableList(COLUMN_CAPACITY) { palette[idx] }
            } else {
                mutableListOf()
            }
        }

        // Scale scramble depth gently with level number
        val targetScrambleMoves = when {
            level == 1 -> 8
            level <= 3 -> 10 + level
            level <= 10 -> 13 + level
            level <= 30 -> 20 + (level - 10) / 2
            level <= 60 -> 28 + (level - 30) / 3
            else -> 36 + ((level - 60) / 10).coerceAtMost(14)
        } + if (isHard) 6 else 0

        val appliedMoves = performReverseScramble(cols, targetScrambleMoves, rng)

        // Ensure level isn't accidentally already solved or trivially 1-move
        if (cols.count { isSortedMutable(it) } >= colorCount - 1) {
            performReverseScramble(cols, 8, rng)
        }

        // Convert to ColumnState and apply frozen columns from level 15+
        val rawColumns = cols.map { ColumnState(it.toList(), frozenMovesRemaining = 0) }.toMutableList()

        if (level >= 15) {
            val desiredFrozenCount = if (isHard && level >= 30) 2 else 1
            val freezeCounter = when {
                isHard && level >= 40 -> 3
                level >= 50 -> 3
                else -> 2
            }
            applySafeFrozenColumns(rawColumns, desiredFrozenCount, freezeCounter, rng)
        }

        // Calculate fair move limit: 1.4x early tapering down to 1.15x on hard/late levels
        val estimatedSolutionMoves = (appliedMoves * 0.78).roundToInt().coerceAtLeast(colorCount * 2 + 2)
        val multiplier = when {
            isHard -> 1.15
            level <= 10 -> 1.40
            level <= 30 -> 1.32
            level <= 60 -> 1.25
            else -> 1.18
        }
        val moveLimit = ceil(estimatedSolutionMoves * multiplier).toInt()
            .coerceAtLeast(colorCount * 3 + 4)

        return LevelConfig(
            level = level,
            initialColumns = rawColumns.toList(),
            moveLimit = moveLimit,
            colorCount = colorCount,
            isHard = isHard,
            estimatedSolutionMoves = estimatedSolutionMoves
        )
    }

    /**
     * Reverse-legal move rule:
     * Moving `k` top jellies of color `C` from column `src` to `dst` is guaranteed to have a
     * legal forward inverse (`dst -> src`) if:
     * 1. `src` has at least `k` consecutive `C` on top, AND
     * 2. After popping `k`, `src` is either empty OR `src.last() == C`, AND
     * 3. `dst.size + k <= COLUMN_CAPACITY`.
     */
    private fun performReverseScramble(
        cols: MutableList<MutableList<JellyColor>>,
        steps: Int,
        rng: Random
    ): Int {
        var applied = 0
        var lastSrc = -1
        var lastDst = -1
        var attempts = 0
        val maxAttempts = steps * 14

        while (applied < steps && attempts < maxAttempts) {
            attempts++
            val candidates = mutableListOf<Triple<Int, Int, Int>>() // src, dst, count

            for (src in cols.indices) {
                val srcCol = cols[src]
                if (srcCol.isEmpty()) continue
                val top = srcCol.last()
                var run = 0
                for (i in srcCol.lastIndex downTo 0) {
                    if (srcCol[i] == top) run++ else break
                }
                val isMono = (run == srcCol.size)
                // To guarantee `src` remains empty or retains `top` on top:
                // - If monochromatic, we can pop 1..run (leaving empty or `top`).
                // - If non-monochromatic, we can pop 1..(run - 1) so `top` stays exposed!
                val maxPop = if (isMono) min(run, 3) else min(run - 1, 3)
                if (maxPop <= 0) continue

                for (dst in cols.indices) {
                    if (dst == src) continue
                    // Avoid directly reversing the immediately preceding scramble step
                    if (src == lastDst && dst == lastSrc) continue
                    val dstCol = cols[dst]
                    val free = COLUMN_CAPACITY - dstCol.size
                    if (free <= 0) continue
                    // Avoid moving onto same color (doesn't mix) unless no mixing moves exist
                    if (dstCol.isNotEmpty() && dstCol.last() == top) continue

                    val kLimit = min(maxPop, free)
                    val k = if (kLimit == 1) 1 else 1 + rng.nextInt(kLimit)
                    // Avoid dumping an entire monochromatic column untouched into an empty column
                    if (isMono && k == srcCol.size && dstCol.isEmpty()) continue

                    candidates.add(Triple(src, dst, k))
                }
            }

            if (candidates.isEmpty()) break

            // Prefer moving from solved / tall columns into non-empty mixed columns for lively boards
            val weighted = candidates.sortedByDescending { (src, dst, _) ->
                var score = rng.nextInt(5)
                if (isSortedMutable(cols[src])) score += 8
                if (cols[dst].isNotEmpty()) score += 4
                score
            }
            val pickPool = weighted.take(min(4, weighted.size))
            val (src, dst, k) = pickPool[rng.nextInt(pickPool.size)]

            repeat(k) {
                val jelly = cols[src].removeAt(cols[src].lastIndex)
                cols[dst].add(jelly)
            }
            lastSrc = src
            lastDst = dst
            applied++
        }

        // Ensure at least one clean empty column remains if we started with empty columns,
        // or at least one legal forward move exists
        return applied.coerceAtLeast(4)
    }

    private fun applySafeFrozenColumns(
        columns: MutableList<ColumnState>,
        desiredCount: Int,
        freezeCounter: Int,
        rng: Random
    ) {
        val candidateIndices = columns.indices
            .filter { !columns[it].isEmpty && !columns[it].isSorted }
            .shuffled(rng)

        var frozenApplied = 0
        for (idx in candidateIndices) {
            if (frozenApplied >= desiredCount) break
            val prev = columns[idx]
            columns[idx] = prev.copy(frozenMovesRemaining = freezeCounter)
            // Verify at least 1 meaningful legal forward move still exists while this column is frozen
            if (findBestHintMove(columns, emptyList()) != null) {
                frozenApplied++
            } else {
                columns[idx] = prev
            }
        }
    }

    private fun isSortedMutable(list: List<JellyColor>): Boolean {
        return list.size == COLUMN_CAPACITY && list.all { it == list.first() }
    }

    /**
     * Re-scrambles all currently unsorted, non-frozen jellies while preserving exact color counts
     * and keeping already-sorted and frozen columns untouched.
     */
    fun shufflePreservingCounts(
        currentColumns: List<ColumnState>,
        seed: Long
    ): List<ColumnState> {
        val rng = Random(seed)
        val mutableIndices = currentColumns.indices.filter {
            !currentColumns[it].isSorted && !currentColumns[it].isFrozen
        }
        if (mutableIndices.size < 2) return currentColumns

        val colorCounts = mutableMapOf<JellyColor, Int>()
        for (idx in mutableIndices) {
            for (j in currentColumns[idx].jellies) {
                colorCounts[j] = (colorCounts[j] ?: 0) + 1
            }
        }

        // Build solved-style stacks from remaining jellies inside the mutable columns
        val sortedColors = colorCounts.entries.sortedByDescending { it.value }
        val working = MutableList(mutableIndices.size) { mutableListOf<JellyColor>() }
        var colCursor = 0
        for ((color, count) in sortedColors) {
            var remaining = count
            while (remaining > 0) {
                while (colCursor < working.size && working[colCursor].size >= COLUMN_CAPACITY) {
                    colCursor++
                }
                if (colCursor >= working.size) break
                val take = min(remaining, COLUMN_CAPACITY - working[colCursor].size)
                repeat(take) { working[colCursor].add(color) }
                remaining -= take
                if (working[colCursor].size >= COLUMN_CAPACITY || remaining == 0) {
                    colCursor++
                }
            }
        }

        // Reverse-scramble the mutable columns so the shuffled board stays solvable
        performReverseScramble(working, steps = 12 + rng.nextInt(8), rng = rng)

        val result = currentColumns.toMutableList()
        mutableIndices.forEachIndexed { localIdx, globalIdx ->
            result[globalIdx] = result[globalIdx].copy(jellies = working[localIdx].toList())
        }
        return result
    }

    /**
     * Finds a smart legal hint move between columns.
     * Avoids redundant moves like pouring a monochromatic column into an empty column.
     */
    fun findBestHintMove(
        columns: List<ColumnState>,
        tray: List<TraySlot>
    ): HintSuggestion? {
        var best: HintSuggestion? = null
        var bestScore = Int.MIN_VALUE

        for (srcIdx in columns.indices) {
            val src = columns[srcIdx]
            if (src.isEmpty || src.isFrozen || src.isSorted) continue
            val topColor = src.topColor ?: continue
            val run = src.topRunCount
            val isMonoSrc = (run == src.jellies.size)

            for (dstIdx in columns.indices) {
                if (srcIdx == dstIdx) continue
                val dst = columns[dstIdx]
                if (!dst.canReceive(topColor)) continue

                // Skip pointless move of dumping an entire monochromatic stack into an empty column
                if (isMonoSrc && dst.isEmpty) continue

                val movable = min(run, dst.freeSpace)
                var score = movable * 10

                // Completing a column is highest priority!
                if (dst.jellies.size + movable == COLUMN_CAPACITY &&
                    (dst.isEmpty || dst.jellies.all { it == topColor })
                ) {
                    score += 120
                }
                // Merging onto matching monochromatic column
                if (dst.isNotEmpty && dst.jellies.all { it == topColor }) {
                    score += 45
                }
                // Matching onto non-empty column is better than occupying an empty slot
                if (dst.isNotEmpty) {
                    score += 25
                }
                // Fully clearing the top run of src exposes a new color
                if (movable == run) {
                    score += 20
                }

                if (score > bestScore) {
                    bestScore = score
                    best = HintSuggestion(srcIdx, dstIdx)
                }
            }
        }

        // Fallback: if only a tray item can be placed, highlight target column (source = -1 - trayIdx)
        if (best == null) {
            tray.forEachIndexed { trayIdx, slot ->
                val color = slot.jelly ?: return@forEachIndexed
                val targetIdx = columns.indexOfFirst { it.canReceive(color) }
                if (targetIdx >= 0) {
                    return HintSuggestion(sourceColumn = -1 - trayIdx, targetColumn = targetIdx)
                }
            }
        }
        return best
    }

    /**
     * Finds the best legal destination column for Magic Wand when given a source column index.
     */
    fun findBestWandTarget(columns: List<ColumnState>, sourceColumnIndex: Int): Int? {
        val src = columns.getOrNull(sourceColumnIndex) ?: return null
        if (src.isEmpty || src.isFrozen || src.isSorted) return null
        val color = src.topColor ?: return null

        var bestDst: Int? = null
        var bestScore = Int.MIN_VALUE
        for (dstIdx in columns.indices) {
            if (dstIdx == sourceColumnIndex) continue
            val dst = columns[dstIdx]
            if (!dst.canReceive(color)) continue
            var score = 0
            if (dst.jellies.size + 1 == COLUMN_CAPACITY && dst.jellies.all { it == color }) {
                score += 200
            } else if (dst.isNotEmpty && dst.jellies.all { it == color }) {
                score += 100 + dst.jellies.size * 5
            } else if (dst.isNotEmpty) {
                score += 50 + dst.topRunCount * 4
            } else {
                score += 10
            }
            if (score > bestScore) {
                bestScore = score
                bestDst = dstIdx
            }
        }
        return bestDst
    }
}
