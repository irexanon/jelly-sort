package com.example

import com.example.engine.LevelGenerator
import com.example.model.ColumnState
import com.example.model.JellyColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelGeneratorTest {

    @Test
    fun all200LevelsAreDeterministicValidAndHaveLegalOpeningMove() {
        for (level in 1..LevelGenerator.TOTAL_LEVELS) {
            val first = LevelGenerator.generateLevel(level)
            val second = LevelGenerator.generateLevel(level)

            // Determinism
            assertEquals("Level $level should be deterministic", first.initialColumns, second.initialColumns)
            assertEquals("Level $level moveLimit should be deterministic", first.moveLimit, second.moveLimit)

            // Color count progression
            val expectedColors = when {
                level <= 10 -> 3
                level <= 30 -> 4
                level <= 60 -> 5
                else -> 6
            }
            assertEquals("Level $level color count mismatch", expectedColors, first.colorCount)

            // Hard level every 10th level
            assertEquals("Level $level hard flag mismatch", level % 10 == 0, first.isHard)

            // No column exceeds capacity 7 & exact 7 jellies per color
            val counts = mutableMapOf<JellyColor, Int>()
            first.initialColumns.forEach { col ->
                assertTrue("Level $level column overflow", col.jellies.size <= ColumnState.CAPACITY)
                col.jellies.forEach { color ->
                    counts[color] = (counts[color] ?: 0) + 1
                }
            }
            assertEquals("Level $level distinct color count", expectedColors, counts.size)
            counts.values.forEach { count ->
                assertEquals("Level $level every color must have exactly 7 jellies", 7, count)
            }

            // Frozen columns only from level 15+
            val frozenCount = first.initialColumns.count { it.isFrozen }
            if (level < 15) {
                assertEquals("Level $level should have no frozen columns", 0, frozenCount)
            } else {
                assertTrue("Level $level should have at least 1 frozen column", frozenCount >= 1)
            }

            // Every level must have a valid opening move even with frozen columns active
            val openingHint = LevelGenerator.findBestHintMove(first.initialColumns, emptyList())
            assertNotNull("Level $level must have a legal opening move", openingHint)
        }
    }

    @Test
    fun starCalculationFollowsPercentageRules() {
        val cfg = LevelGenerator.generateLevel(1).copy(moveLimit = 20)
        assertEquals(3, cfg.starsForMovesRemaining(8)) // 40%
        assertEquals(3, cfg.starsForMovesRemaining(12))
        assertEquals(2, cfg.starsForMovesRemaining(7)) // 35%
        assertEquals(2, cfg.starsForMovesRemaining(4)) // 20%
        assertEquals(1, cfg.starsForMovesRemaining(3)) // 15%
        assertEquals(1, cfg.starsForMovesRemaining(0))
    }

    @Test
    fun shufflePreservesCountsAndKeepsSortedAndFrozenColumnsIntact() {
        val sortedCol = ColumnState(List(7) { JellyColor.RED })
        val frozenCol = ColumnState(listOf(JellyColor.BLUE, JellyColor.GREEN), frozenMovesRemaining = 2)
        val mixed1 = ColumnState(listOf(JellyColor.AMBER, JellyColor.BLUE, JellyColor.AMBER, JellyColor.GREEN))
        val mixed2 = ColumnState(listOf(JellyColor.GREEN, JellyColor.AMBER, JellyColor.BLUE))
        val emptyCol = ColumnState(emptyList())

        val original = listOf(sortedCol, frozenCol, mixed1, mixed2, emptyCol)
        val shuffled = LevelGenerator.shufflePreservingCounts(original, seed = 42L)

        assertEquals(sortedCol, shuffled[0])
        assertEquals(frozenCol, shuffled[1])
        assertFalse(shuffled.any { it.jellies.size > 7 })

        val beforeCounts = original.flatMap { it.jellies }.groupingBy { it }.eachCount()
        val afterCounts = shuffled.flatMap { it.jellies }.groupingBy { it }.eachCount()
        assertEquals(beforeCounts, afterCounts)
    }
}
