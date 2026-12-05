package com.example.game

import com.example.model.ChampionChallengeQuestion
import com.example.model.DragMatchRound
import com.example.model.FindMatchQuestion
import com.example.model.OddOneOutQuestion
import com.example.model.ShapeItem
import com.example.model.ShapeType
import com.example.ui.theme.ShapeColorPalette
import kotlin.random.Random

/**
 * Generates randomized, non-repeating educational questions with progressive difficulty.
 * Every question guarantees that matching depends strictly on geometric shape, NEVER color or size.
 */
class QuestionGenerator(
    private val random: Random = Random.Default,
) {
    private val colorIndices = ShapeColorPalette.indices.toList()

    /**
     * Stage 2: 6 randomized non-repeating questions (one for each geometric shape).
     * Target is large with one color; the matching choice has a DIFFERENT color and DIFFERENT size,
     * while a distractor intentionally shares the target's color so the child matches by form only.
     */
    fun generateFindMatchQuestions(): List<FindMatchQuestion> {
        val orderedTargets = ShapeType.entries.shuffled(random)
        return orderedTargets.mapIndexed { index, targetShape ->
            val shuffledColors = colorIndices.shuffled(random)
            val targetColor = shuffledColors[0]
            val matchColor = shuffledColors[1] // Guaranteed different from target!

            val targetItem = ShapeItem(
                id = "s2_q${index}_target",
                shapeType = targetShape,
                colorIndex = targetColor,
                sizeFraction = 1.0f,
                rotationDegrees = 0f,
            )

            // Slightly increase variation in later questions
            val matchSize = if (index % 2 == 0) 0.74f else 0.66f
            val matchRotation = if (index >= 4 && targetShape != ShapeType.CIRCLE) {
                listOf(-15f, 15f).random(random)
            } else {
                0f
            }

            val correctOption = ShapeItem(
                id = "s2_q${index}_opt_correct",
                shapeType = targetShape,
                colorIndex = matchColor,
                sizeFraction = matchSize,
                rotationDegrees = matchRotation,
            )

            val distractorShapes = ShapeType.entries
                .filter { it != targetShape }
                .shuffled(random)
                .take(3)

            val distractors = distractorShapes.mapIndexed { dIdx, dShape ->
                // First distractor intentionally copies targetColor to prevent color-guessing!
                val dColor = if (dIdx == 0) targetColor else shuffledColors[(dIdx + 2) % shuffledColors.size]
                val dSize = listOf(0.84f, 0.94f, 0.72f)[dIdx % 3]
                ShapeItem(
                    id = "s2_q${index}_opt_d$dIdx",
                    shapeType = dShape,
                    colorIndex = dColor,
                    sizeFraction = dSize,
                    rotationDegrees = 0f,
                )
            }

            FindMatchQuestion(
                id = "s2_q$index",
                target = targetItem,
                options = (listOf(correctOption) + distractors).shuffled(random),
            )
        }
    }

    /**
     * Stage 3: 3 progressive Drag & Match rounds.
     * Round 1: 3 shapes, Round 2: the remaining 3 shapes, Round 3: 4 shapes.
     * Left targets always use different colors and sizes than right draggables, and are shuffled
     * so they never align straight across by default.
     */
    fun generateDragMatchRounds(): List<DragMatchRound> {
        val allShuffled = ShapeType.entries.shuffled(random)
        val roundShapeGroups = listOf(
            allShuffled.take(3),
            allShuffled.drop(3).take(3),
            ShapeType.entries.shuffled(random).take(4),
        )

        return roundShapeGroups.mapIndexed { roundIdx, shapes ->
            val rightColors = colorIndices.shuffled(random)
            val rightItems = shapes.mapIndexed { idx, shape ->
                ShapeItem(
                    id = "s3_r${roundIdx}_right_$idx",
                    shapeType = shape,
                    colorIndex = rightColors[idx % rightColors.size],
                    sizeFraction = if (idx % 2 == 0) 0.95f else 0.78f,
                )
            }

            val leftItemsUnshuffled = shapes.mapIndexed { idx, shape ->
                val rightColor = rightColors[idx % rightColors.size]
                val leftColor = colorIndices.filter { it != rightColor }.random(random)
                ShapeItem(
                    id = "s3_r${roundIdx}_left_$idx",
                    shapeType = shape,
                    colorIndex = leftColor,
                    sizeFraction = if (idx % 2 == 0) 0.72f else 0.96f,
                )
            }

            var shuffledLeft = leftItemsUnshuffled.shuffled(random)
            // Ensure left side isn't identical order to right side for fun matching
            var attempts = 0
            while (shuffledLeft.map { it.shapeType } == rightItems.map { it.shapeType } && attempts < 6) {
                shuffledLeft = leftItemsUnshuffled.shuffled(random)
                attempts++
            }

            DragMatchRound(
                id = "s3_r$roundIdx",
                rightItems = rightItems,
                leftTargets = shuffledLeft,
            )
        }
    }

    /**
     * Stage 4: 6 randomized Spot-the-Odd-One-Out questions with escalating difficulty.
     * 3 shapes share the SAME geometric form (with varied colors, sizes, and progressive rotations),
     * and 1 shape is geometrically different (sharing a color with one of the 3 to prevent color shortcuts).
     */
    fun generateOddOneOutQuestions(): List<OddOneOutQuestion> {
        val orderedMajorities = ShapeType.entries.shuffled(random)
        return orderedMajorities.mapIndexed { index, majorityShape ->
            val oddShape = pickOddShapeForDifficulty(majorityShape, index)
            val colors = colorIndices.shuffled(random)

            val sizes = listOf(0.68f, 0.85f, 1.0f).shuffled(random)
            val rotations = when {
                index < 2 -> listOf(0f, 0f, 0f)
                index < 4 -> listOf(-18f, 0f, 18f)
                else -> listOf(-30f, 15f, 34f)
            }

            val majorityItems = (0 until 3).map { mIdx ->
                ShapeItem(
                    id = "s4_q${index}_maj_$mIdx",
                    shapeType = majorityShape,
                    colorIndex = colors[mIdx],
                    sizeFraction = sizes[mIdx],
                    rotationDegrees = rotations[mIdx],
                )
            }

            // Odd shape shares colors[0] so the child CANNOT pick by unique color!
            val oddItem = ShapeItem(
                id = "s4_q${index}_odd",
                shapeType = oddShape,
                colorIndex = colors[0],
                sizeFraction = listOf(0.76f, 0.92f).random(random),
                rotationDegrees = if (index >= 4) listOf(-20f, 20f).random(random) else 0f,
            )

            OddOneOutQuestion(
                id = "s4_q$index",
                majorityShape = majorityShape,
                oddShape = oddShape,
                options = (majorityItems + oddItem).shuffled(random),
            )
        }
    }

    private fun pickOddShapeForDifficulty(majorityShape: ShapeType, questionIndex: Int): ShapeType {
        // Later rounds can pair visually closer shapes (e.g., Square vs Rectangle) for deeper visual discrimination
        if (questionIndex >= 4) {
            val trickyPairs = mapOf(
                ShapeType.SQUARE to ShapeType.RECTANGLE,
                ShapeType.RECTANGLE to ShapeType.SQUARE,
                ShapeType.CIRCLE to ShapeType.HEART,
                ShapeType.STAR to ShapeType.TRIANGLE,
            )
            val preferred = trickyPairs[majorityShape]
            if (preferred != null) return preferred
        }
        return ShapeType.entries.filter { it != majorityShape }.random(random)
    }

    /**
     * Stage 5: 5 progressive Champions Challenge rounds.
     * Displays 6 to 8 shapes with varied sizes, colors, and rotation angles.
     * Child must tap ALL tiles matching the fundamental geometric shape.
     */
    fun generateChampionQuestions(): List<ChampionChallengeQuestion> {
        val targetShapes = ShapeType.entries.shuffled(random).take(5)
        val rotationPool = listOf(-36f, -20f, 0f, 18f, 32f, 45f)
        val sizePool = listOf(0.62f, 0.78f, 0.92f, 1.0f)

        return targetShapes.mapIndexed { roundIdx, targetShape ->
            val (totalTiles, targetCount) = when (roundIdx) {
                0, 1 -> 6 to 2
                2 -> 6 to 3
                else -> 8 to 3
            }

            val colorsForTargets = colorIndices.shuffled(random)
            val targetTiles = (0 until targetCount).map { tIdx ->
                ShapeItem(
                    id = "s5_r${roundIdx}_t_$tIdx",
                    shapeType = targetShape,
                    colorIndex = colorsForTargets[tIdx % colorsForTargets.size],
                    sizeFraction = sizePool[tIdx % sizePool.size],
                    rotationDegrees = rotationPool[(roundIdx + tIdx * 2) % rotationPool.size],
                )
            }

            val otherShapes = ShapeType.entries.filter { it != targetShape }
            val distractorCount = totalTiles - targetCount
            val distractorTiles = (0 until distractorCount).map { dIdx ->
                val shape = otherShapes[(roundIdx + dIdx) % otherShapes.size]
                ShapeItem(
                    id = "s5_r${roundIdx}_d_$dIdx",
                    shapeType = shape,
                    // Intentionally reuse colors from target tiles so only shape matters!
                    colorIndex = colorsForTargets[dIdx % colorsForTargets.size],
                    sizeFraction = sizePool[(dIdx + 1) % sizePool.size],
                    rotationDegrees = rotationPool[(dIdx * 2 + 1) % rotationPool.size],
                )
            }

            ChampionChallengeQuestion(
                id = "s5_r$roundIdx",
                targetShape = targetShape,
                tiles = (targetTiles + distractorTiles).shuffled(random),
            )
        }
    }
}
