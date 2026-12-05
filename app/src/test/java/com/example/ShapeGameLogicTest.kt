package com.example

import com.example.audio.AudioFeedback
import com.example.data.ProgressRepository
import com.example.game.QuestionGenerator
import com.example.model.FeedbackState
import com.example.model.GameStage
import com.example.model.SavedGameProgress
import com.example.model.ScreenDestination
import com.example.model.ShapeType
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class ShapeGameLogicTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeProgressRepository : ProgressRepository {
        val state = MutableStateFlow(SavedGameProgress())
        override val progressFlow: Flow<SavedGameProgress> = state
        override suspend fun saveProgress(progress: SavedGameProgress) {
            state.value = progress
        }
        override suspend fun clearProgress() {
            state.value = SavedGameProgress(
                childName = state.value.childName,
                isMuted = state.value.isMuted,
            )
        }
    }

    private class FakeAudioFeedback : AudioFeedback {
        var correctCount = 0
        var wrongCount = 0
        var celebrationCount = 0
        val spokenTexts = mutableListOf<String>()

        override fun playCorrectSound() { correctCount++ }
        override fun playWrongSound() { wrongCount++ }
        override fun playTapSound() {}
        override fun playCelebrationSound() { celebrationCount++ }
        override fun speakArabic(text: String) { spokenTexts.add(text) }
        override fun setMuted(muted: Boolean) {}
        override fun release() {}
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `question generator enforces geometric shape matching independent of color and size`() {
        val generator = QuestionGenerator(Random(42))

        // Stage 2: 6 unique target shapes, matching option has DIFFERENT color and size
        val s2 = generator.generateFindMatchQuestions()
        assertEquals(6, s2.size)
        assertEquals(6, s2.map { it.target.shapeType }.toSet().size)
        s2.forEach { q ->
            assertEquals(4, q.options.size)
            val correct = q.options.single { it.shapeType == q.target.shapeType }
            assertNotEquals("Correct shape must differ in color from target", q.target.colorIndex, correct.colorIndex)
            assertTrue("Correct shape must differ in size from target", correct.sizeFraction < q.target.sizeFraction)
            assertTrue(
                "At least one distractor should share target color to prevent color-guessing",
                q.options.any { it.shapeType != q.target.shapeType && it.colorIndex == q.target.colorIndex }
            )
        }

        // Stage 3: 3 progressive rounds (3, 3, 4 pairs), different colors between right and left
        val s3 = generator.generateDragMatchRounds()
        assertEquals(listOf(3, 3, 4), s3.map { it.rightItems.size })
        s3.forEach { round ->
            round.rightItems.forEach { right ->
                val leftMatch = round.leftTargets.single { it.shapeType == right.shapeType }
                assertNotEquals(right.colorIndex, leftMatch.colorIndex)
            }
        }

        // Stage 4: 6 unique majority shapes, 3 same shape + 1 odd shape
        val s4 = generator.generateOddOneOutQuestions()
        assertEquals(6, s4.size)
        assertEquals(6, s4.map { it.majorityShape }.toSet().size)
        s4.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(3, q.options.count { it.shapeType == q.majorityShape })
            assertEquals(1, q.options.count { it.shapeType == q.oddShape })
        }

        // Stage 5: 5 unique target shapes, escalating grid sizes 6..8
        val s5 = generator.generateChampionQuestions()
        assertEquals(5, s5.size)
        assertEquals(5, s5.map { it.targetShape }.toSet().size)
        assertTrue(s5.last().tiles.size > s5.first().tiles.size)
    }

    @Test
    fun `full five stage adventure enforces unlocking awards medals and resets cleanly`() = runTest {
        val repo = FakeProgressRepository()
        val audio = FakeAudioFeedback()
        val vm = GameViewModel(repo, audio, QuestionGenerator(Random(7)))
        advanceUntilIdle()

        // Locked stages cannot be opened before completing Stage 1
        vm.openStage(GameStage.STAGE_2_FIND_MATCH)
        assertEquals(ScreenDestination.HomeMap, vm.uiState.value.destination)
        assertNotNull(vm.uiState.value.lockedStageNotice)

        // Update optional child name
        vm.updateChildName("سارة")
        advanceUntilIdle()
        assertEquals("سارة", repo.state.value.childName)

        // --- Stage 1: Explore all 6 shapes ---
        vm.openStage(GameStage.STAGE_1_LEARN)
        assertEquals(ScreenDestination.StagePlay(GameStage.STAGE_1_LEARN), vm.uiState.value.destination)
        ShapeType.entries.forEach { shape ->
            vm.selectLearnShape(shape)
        }
        advanceUntilIdle()
        assertEquals(6, vm.uiState.value.progress.exploredShapesStage1.size)
        assertEquals(6, vm.uiState.value.progress.totalStars)
        assertTrue(vm.uiState.value.canAdvanceCurrentStage(GameStage.STAGE_1_LEARN))

        vm.nextQuestionOrFinishStage()
        advanceUntilIdle()
        assertEquals(GameStage.STAGE_1_LEARN, vm.uiState.value.pendingMedalReward?.completedStage)
        assertEquals(2, vm.uiState.value.progress.highestUnlockedStage)

        // Proceed to Stage 2 from medal modal
        vm.continueFromMedalModal()
        assertEquals(ScreenDestination.StagePlay(GameStage.STAGE_2_FIND_MATCH), vm.uiState.value.destination)

        // --- Stage 2: Test wrong answer message, repeat question, then complete all 6 ---
        val firstQ = vm.uiState.value.currentStage2Question!!
        val wrongOpt = firstQ.options.first { it.shapeType != firstQ.target.shapeType }
        vm.selectFindMatchOption(wrongOpt)
        assertEquals(1, vm.uiState.value.progress.wrongAnswers)
        assertTrue(vm.uiState.value.feedback is FeedbackState.TryAgain)
        assertEquals("حاول مرة أخرى، أنت تستطيع!", (vm.uiState.value.feedback as FeedbackState.TryAgain).message)

        vm.repeatCurrentQuestion()
        assertTrue(vm.uiState.value.stage2SelectedWrongIds.isEmpty())

        repeat(6) {
            val q = vm.uiState.value.currentStage2Question!!
            val rightOpt = q.options.first { it.shapeType == q.target.shapeType }
            vm.selectFindMatchOption(rightOpt)
            assertTrue(vm.uiState.value.stage2AnsweredCorrectly)
            vm.nextQuestionOrFinishStage()
        }
        advanceUntilIdle()
        assertEquals(3, vm.uiState.value.progress.highestUnlockedStage)
        vm.continueFromMedalModal()

        // --- Stage 3: Drag & Match all 3 rounds ---
        assertEquals(ScreenDestination.StagePlay(GameStage.STAGE_3_DRAG_MATCH), vm.uiState.value.destination)
        repeat(3) {
            val round = vm.uiState.value.currentStage3Round!!
            round.rightItems.forEach { rightItem ->
                val target = round.leftTargets.single { it.shapeType == rightItem.shapeType }
                vm.attemptDragMatch(rightItem.id, target.id)
            }
            assertTrue(vm.uiState.value.isStage3RoundComplete)
            vm.nextQuestionOrFinishStage()
        }
        advanceUntilIdle()
        assertEquals(4, vm.uiState.value.progress.highestUnlockedStage)
        vm.continueFromMedalModal()

        // --- Stage 4: Odd One Out all 6 questions ---
        assertEquals(ScreenDestination.StagePlay(GameStage.STAGE_4_ODD_ONE_OUT), vm.uiState.value.destination)
        repeat(6) {
            val q = vm.uiState.value.currentStage4Question!!
            val odd = q.options.single { it.shapeType == q.oddShape }
            vm.selectOddOneOutOption(odd)
            assertTrue(vm.uiState.value.stage4AnsweredCorrectly)
            vm.nextQuestionOrFinishStage()
        }
        advanceUntilIdle()
        assertEquals(5, vm.uiState.value.progress.highestUnlockedStage)
        vm.continueFromMedalModal()

        // --- Stage 5: Champions Challenge all 5 rounds ---
        assertEquals(ScreenDestination.StagePlay(GameStage.STAGE_5_CHAMPIONS), vm.uiState.value.destination)
        repeat(5) {
            val q = vm.uiState.value.currentStage5Question!!
            q.tiles.filter { it.shapeType == q.targetShape }.forEach { matchTile ->
                vm.selectChampionTile(matchTile)
            }
            assertTrue(vm.uiState.value.isStage5RoundComplete)
            vm.nextQuestionOrFinishStage()
        }
        advanceUntilIdle()

        // All 5 stages completed -> Champion medal & Victory Certificate!
        assertTrue(vm.uiState.value.progress.allStagesCompleted)
        assertEquals(100, vm.uiState.value.progress.completionPercentage)
        assertEquals(5, vm.uiState.value.progress.earnedMedalsCount)
        assertTrue(vm.uiState.value.pendingMedalReward?.isFinalStage == true)

        vm.continueFromMedalModal()
        assertEquals(ScreenDestination.VictoryCertificate, vm.uiState.value.destination)

        // Restart game preserves child name and resets progress cleanly
        vm.restartEntireGame()
        advanceUntilIdle()
        assertEquals(ScreenDestination.HomeMap, vm.uiState.value.destination)
        assertEquals(0, vm.uiState.value.progress.totalStars)
        assertEquals(1, vm.uiState.value.progress.highestUnlockedStage)
        assertFalse(vm.uiState.value.progress.allStagesCompleted)
        assertEquals("سارة", vm.uiState.value.progress.childName)
    }
}
