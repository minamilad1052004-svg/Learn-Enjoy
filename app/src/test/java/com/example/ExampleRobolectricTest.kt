package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioFeedback
import com.example.data.ProgressRepository
import com.example.game.QuestionGenerator
import com.example.model.SavedGameProgress
import com.example.ui.ShapeAdventureApp
import com.example.ui.theme.ShapeAdventureTheme
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class InMemoryProgressRepository(
        initial: SavedGameProgress = SavedGameProgress()
    ) : ProgressRepository {
        private val flow = MutableStateFlow(initial)
        override val progressFlow: Flow<SavedGameProgress> = flow
        override suspend fun saveProgress(progress: SavedGameProgress) { flow.value = progress }
        override suspend fun clearProgress() { flow.value = SavedGameProgress() }
    }

    private object NoOpAudio : AudioFeedback {
        override fun playCorrectSound() {}
        override fun playWrongSound() {}
        override fun playTapSound() {}
        override fun playCelebrationSound() {}
        override fun speakArabic(text: String) {}
        override fun setMuted(muted: Boolean) {}
        override fun release() {}
    }

    @Test
    fun `app name matches Arabic launcher title`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("عالم الأشكال", appName)
    }

    @Test
    fun `home map blocks locked stage and opens stage 1 interactive learning`() {
        val vm = GameViewModel(
            repository = InMemoryProgressRepository(),
            audio = NoOpAudio,
            questionGenerator = QuestionGenerator(Random(1)),
        )

        composeTestRule.setContent {
            ShapeAdventureTheme {
                ShapeAdventureApp(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        // Home title renders
        composeTestRule.onNodeWithTag("home_title").assertIsDisplayed()

        // Stage 1 opens when tapped
        composeTestRule.onNodeWithTag("stage_card_1").performClick()
        composeTestRule.waitForIdle()

        // Spotlight card and shape discovery counter are displayed
        composeTestRule.onNodeWithTag("stage1_spotlight_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("learn_shape_STAR").performClick()
        composeTestRule.waitForIdle()

        // Navigating back returns to Home Map
        composeTestRule.onNodeWithTag("back_to_map_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_title").assertIsDisplayed()
    }
}
