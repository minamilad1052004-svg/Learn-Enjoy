package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.RosePink
import com.example.ui.theme.ShapeColorPalette
import com.example.ui.theme.TangerineOrange

enum class GameStage(
    val number: Int,
    val arabicTitle: String,
    val arabicSubtitle: String,
    val medalTitle: String,
    val accentColor: Color,
) {
    STAGE_1_LEARN(
        number = 1,
        arabicTitle = "تعرف على الشكل",
        arabicSubtitle = "اضغط على كل شكل لتسمع اسمه وتتعرف عليه",
        medalTitle = "ميدالية المستكشف الصغير",
        accentColor = PlayfulBlue,
    ),
    STAGE_2_FIND_MATCH(
        number = 2,
        arabicTitle = "أوجد الشكل المشابه",
        arabicSubtitle = "اختر الشكل المطابق حتى لو اختلف لونه أو حجمه",
        medalTitle = "ميدالية الملاحظ الذكي",
        accentColor = MintGreen,
    ),
    STAGE_3_DRAG_MATCH(
        number = 3,
        arabicTitle = "اسحب وطابق",
        arabicSubtitle = "اسحب كل شكل من اليمين وضعه على الشكل المطابق في اليسار",
        medalTitle = "ميدالية البارع الماهر",
        accentColor = TangerineOrange,
    ),
    STAGE_4_ODD_ONE_OUT(
        number = 4,
        arabicTitle = "اكتشف الاختلاف",
        arabicSubtitle = "ثلاثة أشكال متشابهة وواحد مختلف، أين المختلف؟",
        medalTitle = "ميدالية المحقق العبقري",
        accentColor = RosePink,
    ),
    STAGE_5_CHAMPIONS(
        number = 5,
        arabicTitle = "تحدي الأبطال",
        arabicSubtitle = "اختر كل الأشكال المتشابهة في الشكل الأساسي فقط",
        medalTitle = "ميدالية بطل الأشكال",
        accentColor = BerryPurple,
    );

    fun nextStage(): GameStage? = entries.firstOrNull { it.number == this.number + 1 }

    companion object {
        fun fromNumber(number: Int): GameStage =
            entries.firstOrNull { it.number == number } ?: STAGE_1_LEARN
    }
}

data class ShapeItem(
    val id: String,
    val shapeType: ShapeType,
    val colorIndex: Int,
    val sizeFraction: Float = 1.0f,
    val rotationDegrees: Float = 0f,
) {
    val color: Color
        get() = ShapeColorPalette[colorIndex.mod(ShapeColorPalette.size)]
}

data class FindMatchQuestion(
    val id: String,
    val target: ShapeItem,
    val options: List<ShapeItem>,
)

data class DragMatchRound(
    val id: String,
    val rightItems: List<ShapeItem>,
    val leftTargets: List<ShapeItem>,
)

data class OddOneOutQuestion(
    val id: String,
    val majorityShape: ShapeType,
    val oddShape: ShapeType,
    val options: List<ShapeItem>,
)

data class ChampionChallengeQuestion(
    val id: String,
    val targetShape: ShapeType,
    val tiles: List<ShapeItem>,
) {
    val expectedMatchCount: Int
        get() = tiles.count { it.shapeType == targetShape }
}

data class SavedGameProgress(
    val childName: String = "",
    val highestUnlockedStage: Int = 1,
    val completedStages: Set<Int> = emptySet(),
    val exploredShapesStage1: Set<ShapeType> = emptySet(),
    val totalStars: Int = 0,
    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val isMuted: Boolean = false,
) {
    val earnedMedalsCount: Int
        get() = completedStages.size

    val allStagesCompleted: Boolean
        get() = completedStages.size >= GameStage.entries.size

    val overallProgressFraction: Float
        get() {
            val stageFraction = completedStages.size.toFloat() / GameStage.entries.size.toFloat()
            val stage1Bonus = if (1 !in completedStages) {
                (exploredShapesStage1.size.toFloat() / ShapeType.entries.size.toFloat()) * 0.2f
            } else {
                0f
            }
            return (stageFraction + stage1Bonus).coerceIn(0f, 1f)
        }

    val completionPercentage: Int
        get() = (overallProgressFraction * 100f).toInt().coerceIn(0, 100)

    val accuracyPercentage: Int
        get() {
            val totalAttempts = correctAnswers + wrongAnswers
            return if (totalAttempts == 0) 100 else ((correctAnswers * 100f) / totalAttempts).toInt()
        }
}

sealed class ScreenDestination {
    data object HomeMap : ScreenDestination()
    data class StagePlay(val stage: GameStage) : ScreenDestination()
    data object VictoryCertificate : ScreenDestination()
}

sealed class FeedbackState {
    data object Idle : FeedbackState()
    data class Success(val message: String, val eventId: Long) : FeedbackState()
    data class TryAgain(val message: String, val eventId: Long) : FeedbackState()
}

data class StageCompletionReward(
    val completedStage: GameStage,
    val medalTitle: String,
    val isFinalStage: Boolean,
)
