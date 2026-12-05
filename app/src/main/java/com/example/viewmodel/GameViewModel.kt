package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioFeedback
import com.example.data.ProgressRepository
import com.example.game.QuestionGenerator
import com.example.model.ChampionChallengeQuestion
import com.example.model.DragMatchRound
import com.example.model.FeedbackState
import com.example.model.FindMatchQuestion
import com.example.model.GameStage
import com.example.model.OddOneOutQuestion
import com.example.model.SavedGameProgress
import com.example.model.ScreenDestination
import com.example.model.ShapeItem
import com.example.model.ShapeType
import com.example.model.StageCompletionReward
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val isLoaded: Boolean = false,
    val destination: ScreenDestination = ScreenDestination.HomeMap,
    val progress: SavedGameProgress = SavedGameProgress(),
    val feedback: FeedbackState = FeedbackState.Idle,
    val mascotMessage: String = "أهلاً بك يا بطل! اختر المرحلة الأولى لنبدأ مغامرة الأشكال!",
    val lockedStageNotice: String? = null,
    val showRestartDialog: Boolean = false,
    val pendingMedalReward: StageCompletionReward? = null,

    // Stage 1: Learn the Shape
    val selectedLearnShape: ShapeType? = null,

    // Stage 2: Find the Matching Shape
    val stage2Questions: List<FindMatchQuestion> = emptyList(),
    val stage2Index: Int = 0,
    val stage2AnsweredCorrectly: Boolean = false,
    val stage2SelectedWrongIds: Set<String> = emptySet(),

    // Stage 3: Drag and Match
    val stage3Rounds: List<DragMatchRound> = emptyList(),
    val stage3Index: Int = 0,
    val stage3MatchedShapes: Set<ShapeType> = emptySet(),
    val stage3SelectedRightId: String? = null,

    // Stage 4: Spot the Odd One Out
    val stage4Questions: List<OddOneOutQuestion> = emptyList(),
    val stage4Index: Int = 0,
    val stage4AnsweredCorrectly: Boolean = false,
    val stage4SelectedWrongIds: Set<String> = emptySet(),

    // Stage 5: Champions Challenge
    val stage5Questions: List<ChampionChallengeQuestion> = emptyList(),
    val stage5Index: Int = 0,
    val stage5FoundTileIds: Set<String> = emptySet(),
    val stage5WrongTileId: String? = null,
) {
    val currentStage2Question: FindMatchQuestion?
        get() = stage2Questions.getOrNull(stage2Index)

    val currentStage3Round: DragMatchRound?
        get() = stage3Rounds.getOrNull(stage3Index)

    val isStage3RoundComplete: Boolean
        get() {
            val round = currentStage3Round ?: return false
            return round.rightItems.all { it.shapeType in stage3MatchedShapes }
        }

    val currentStage4Question: OddOneOutQuestion?
        get() = stage4Questions.getOrNull(stage4Index)

    val currentStage5Question: ChampionChallengeQuestion?
        get() = stage5Questions.getOrNull(stage5Index)

    val isStage5RoundComplete: Boolean
        get() {
            val q = currentStage5Question ?: return false
            return stage5FoundTileIds.size >= q.expectedMatchCount
        }

    fun stageProgressFraction(stage: GameStage): Float = when (stage) {
        GameStage.STAGE_1_LEARN ->
            progress.exploredShapesStage1.size.toFloat() / ShapeType.entries.size.toFloat()
        GameStage.STAGE_2_FIND_MATCH -> {
            if (stage2Questions.isEmpty()) 0f
            else {
                val done = stage2Index + if (stage2AnsweredCorrectly) 1 else 0
                done.toFloat() / stage2Questions.size.toFloat()
            }
        }
        GameStage.STAGE_3_DRAG_MATCH -> {
            if (stage3Rounds.isEmpty()) 0f
            else {
                val done = stage3Index + if (isStage3RoundComplete) 1 else 0
                done.toFloat() / stage3Rounds.size.toFloat()
            }
        }
        GameStage.STAGE_4_ODD_ONE_OUT -> {
            if (stage4Questions.isEmpty()) 0f
            else {
                val done = stage4Index + if (stage4AnsweredCorrectly) 1 else 0
                done.toFloat() / stage4Questions.size.toFloat()
            }
        }
        GameStage.STAGE_5_CHAMPIONS -> {
            if (stage5Questions.isEmpty()) 0f
            else {
                val done = stage5Index + if (isStage5RoundComplete) 1 else 0
                done.toFloat() / stage5Questions.size.toFloat()
            }
        }
    }.coerceIn(0f, 1f)

    fun canAdvanceCurrentStage(stage: GameStage): Boolean = when (stage) {
        GameStage.STAGE_1_LEARN -> progress.exploredShapesStage1.size >= ShapeType.entries.size
        GameStage.STAGE_2_FIND_MATCH -> stage2AnsweredCorrectly
        GameStage.STAGE_3_DRAG_MATCH -> isStage3RoundComplete
        GameStage.STAGE_4_ODD_ONE_OUT -> stage4AnsweredCorrectly
        GameStage.STAGE_5_CHAMPIONS -> isStage5RoundComplete
    }

    fun isOnLastQuestionOfStage(stage: GameStage): Boolean = when (stage) {
        GameStage.STAGE_1_LEARN -> true
        GameStage.STAGE_2_FIND_MATCH -> stage2Index >= (stage2Questions.size - 1).coerceAtLeast(0)
        GameStage.STAGE_3_DRAG_MATCH -> stage3Index >= (stage3Rounds.size - 1).coerceAtLeast(0)
        GameStage.STAGE_4_ODD_ONE_OUT -> stage4Index >= (stage4Questions.size - 1).coerceAtLeast(0)
        GameStage.STAGE_5_CHAMPIONS -> stage5Index >= (stage5Questions.size - 1).coerceAtLeast(0)
    }
}

class GameViewModel(
    private val repository: ProgressRepository,
    private val audio: AudioFeedback,
    private val questionGenerator: QuestionGenerator = QuestionGenerator(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var eventCounter = 1L

    private val praiseMessages = listOf(
        "أحسنت يا بطل! إجابة رائعة!",
        "ممتاز جداً! ملاحظتك قوية!",
        "رائع! أنت ذكي جداً!",
        "برافو! نجمة جديدة لك!",
        "عمل مدهش يا بطل الأشكال!",
    )

    init {
        viewModelScope.launch {
            val saved = repository.progressFlow.first()
            audio.setMuted(saved.isMuted)
            val greetingName = saved.childName.ifBlank { "بطل" }
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    progress = saved,
                    mascotMessage = "أهلاً بك يا $greetingName! هل أنت مستعد لمغامرة الأشكال الممتعة؟",
                    stage2Questions = questionGenerator.generateFindMatchQuestions(),
                    stage3Rounds = questionGenerator.generateDragMatchRounds(),
                    stage4Questions = questionGenerator.generateOddOneOutQuestions(),
                    stage5Questions = questionGenerator.generateChampionQuestions(),
                )
            }
        }
    }

    private fun nextEventId(): Long = ++eventCounter

    private fun randomPraise(): String = praiseMessages[(eventCounter % praiseMessages.size).toInt()]

    private fun persistProgress(progress: SavedGameProgress) {
        viewModelScope.launch {
            repository.saveProgress(progress)
        }
    }

    fun updateChildName(name: String) {
        val trimmed = name.take(24)
        val updated = _uiState.value.progress.copy(childName = trimmed)
        val display = trimmed.ifBlank { "بطل" }
        _uiState.update {
            it.copy(
                progress = updated,
                mascotMessage = "أهلاً بك يا $display! هيا نكتشف عالم الأشكال معاً!",
            )
        }
        persistProgress(updated)
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.progress.isMuted
        audio.setMuted(newMuted)
        val updated = _uiState.value.progress.copy(isMuted = newMuted)
        _uiState.update { it.copy(progress = updated) }
        persistProgress(updated)
    }

    fun dismissLockedNotice() {
        _uiState.update { it.copy(lockedStageNotice = null) }
    }

    fun requestRestartDialog() {
        audio.playTapSound()
        _uiState.update { it.copy(showRestartDialog = true) }
    }

    fun dismissRestartDialog() {
        _uiState.update { it.copy(showRestartDialog = false) }
    }

    fun restartEntireGame() {
        audio.playTapSound()
        val preservedName = _uiState.value.progress.childName
        val preservedMuted = _uiState.value.progress.isMuted
        val freshProgress = SavedGameProgress(
            childName = preservedName,
            isMuted = preservedMuted,
        )
        viewModelScope.launch {
            repository.clearProgress()
        }
        val display = preservedName.ifBlank { "بطل" }
        _uiState.update {
            GameUiState(
                isLoaded = true,
                destination = ScreenDestination.HomeMap,
                progress = freshProgress,
                mascotMessage = "مغامرة جديدة تبدأ الآن يا $display! هيا نجمع النجوم!",
                stage2Questions = questionGenerator.generateFindMatchQuestions(),
                stage3Rounds = questionGenerator.generateDragMatchRounds(),
                stage4Questions = questionGenerator.generateOddOneOutQuestions(),
                stage5Questions = questionGenerator.generateChampionQuestions(),
            )
        }
    }

    fun goHome() {
        audio.playTapSound()
        val display = _uiState.value.progress.childName.ifBlank { "بطل" }
        _uiState.update {
            it.copy(
                destination = ScreenDestination.HomeMap,
                feedback = FeedbackState.Idle,
                lockedStageNotice = null,
                pendingMedalReward = null,
                mascotMessage = "مرحباً بعودتك يا $display! اختر مرحلتك لتكمل المغامرة!",
            )
        }
    }

    fun openCertificate() {
        if (!_uiState.value.progress.allStagesCompleted) return
        audio.playCelebrationSound()
        _uiState.update {
            it.copy(
                destination = ScreenDestination.VictoryCertificate,
                pendingMedalReward = null,
                feedback = FeedbackState.Idle,
            )
        }
    }

    fun openStage(stage: GameStage) {
        val current = _uiState.value
        // Strictly enforce sequential unlocking: cannot jump ahead without completing prior stage
        if (stage.number > current.progress.highestUnlockedStage) {
            audio.playWrongSound()
            val notice = "أكمل المرحلة السابقة أولاً يا بطل لفتح مرحلة «${stage.arabicTitle}»!"
            _uiState.update {
                it.copy(
                    lockedStageNotice = notice,
                    mascotMessage = notice,
                )
            }
            audio.speakArabic("أكمل المرحلة السابقة أولاً لفتح هذه المرحلة")
            return
        }

        audio.playTapSound()
        when (stage) {
            GameStage.STAGE_1_LEARN -> {
                val prompt = "اضغط على أي شكل لتتعرف عليه وتسمع اسمه!"
                _uiState.update {
                    it.copy(
                        destination = ScreenDestination.StagePlay(stage),
                        feedback = FeedbackState.Idle,
                        lockedStageNotice = null,
                        selectedLearnShape = it.selectedLearnShape ?: ShapeType.CIRCLE,
                        mascotMessage = prompt,
                    )
                }
                audio.speakArabic(prompt)
            }

            GameStage.STAGE_2_FIND_MATCH -> {
                val questions = questionGenerator.generateFindMatchQuestions()
                val prompt = "ابحث عن الشكل المطابق للشكل في الأعلى، حتى لو اختلف لونه أو حجمه!"
                _uiState.update {
                    it.copy(
                        destination = ScreenDestination.StagePlay(stage),
                        feedback = FeedbackState.Idle,
                        lockedStageNotice = null,
                        stage2Questions = questions,
                        stage2Index = 0,
                        stage2AnsweredCorrectly = false,
                        stage2SelectedWrongIds = emptySet(),
                        mascotMessage = prompt,
                    )
                }
                audio.speakArabic(prompt)
            }

            GameStage.STAGE_3_DRAG_MATCH -> {
                val rounds = questionGenerator.generateDragMatchRounds()
                val prompt = "اسحب كل شكل من اليمين وضعه على الشكل المطابق له في اليسار!"
                _uiState.update {
                    it.copy(
                        destination = ScreenDestination.StagePlay(stage),
                        feedback = FeedbackState.Idle,
                        lockedStageNotice = null,
                        stage3Rounds = rounds,
                        stage3Index = 0,
                        stage3MatchedShapes = emptySet(),
                        stage3SelectedRightId = null,
                        mascotMessage = prompt,
                    )
                }
                audio.speakArabic(prompt)
            }

            GameStage.STAGE_4_ODD_ONE_OUT -> {
                val questions = questionGenerator.generateOddOneOutQuestions()
                val prompt = "انظر جيداً! ثلاثة أشكال متشابهة وواحد مختلف، أين الشكل المختلف؟"
                _uiState.update {
                    it.copy(
                        destination = ScreenDestination.StagePlay(stage),
                        feedback = FeedbackState.Idle,
                        lockedStageNotice = null,
                        stage4Questions = questions,
                        stage4Index = 0,
                        stage4AnsweredCorrectly = false,
                        stage4SelectedWrongIds = emptySet(),
                        mascotMessage = prompt,
                    )
                }
                audio.speakArabic(prompt)
            }

            GameStage.STAGE_5_CHAMPIONS -> {
                val questions = questionGenerator.generateChampionQuestions()
                val targetName = questions.firstOrNull()?.targetShape?.arabicName ?: ""
                val prompt = "تحدي الأبطال! اضغط على كل شكل من نوع $targetName مهما اختلف لونه أو حجمه!"
                _uiState.update {
                    it.copy(
                        destination = ScreenDestination.StagePlay(stage),
                        feedback = FeedbackState.Idle,
                        lockedStageNotice = null,
                        stage5Questions = questions,
                        stage5Index = 0,
                        stage5FoundTileIds = emptySet(),
                        stage5WrongTileId = null,
                        mascotMessage = prompt,
                    )
                }
                audio.speakArabic(prompt)
            }
        }
    }

    // ==================== STAGE 1: LEARN THE SHAPE ====================

    fun selectLearnShape(shape: ShapeType) {
        val current = _uiState.value
        val isNewDiscovery = shape !in current.progress.exploredShapesStage1
        val newExplored = current.progress.exploredShapesStage1 + shape

        val updatedProgress = if (isNewDiscovery) {
            current.progress.copy(
                exploredShapesStage1 = newExplored,
                totalStars = current.progress.totalStars + 1,
                correctAnswers = current.progress.correctAnswers + 1,
            )
        } else {
            current.progress
        }

        if (isNewDiscovery) {
            audio.playCorrectSound()
        } else {
            audio.playTapSound()
        }
        audio.speakArabic("${shape.arabicName}. ${shape.simpleDefinition}")

        val allExploredNow = newExplored.size >= ShapeType.entries.size
        val message = if (allExploredNow) {
            "رائع! لقد تعرفت على جميع الأشكال الستة! اضغط على «إنهاء المرحلة» لتحصل على ميداليتك!"
        } else {
            "هذا هو ${shape.arabicName}! ${shape.simpleDefinition}"
        }

        _uiState.update {
            it.copy(
                progress = updatedProgress,
                selectedLearnShape = shape,
                mascotMessage = message,
                feedback = if (isNewDiscovery) {
                    FeedbackState.Success("تعلمت شكل ${shape.arabicName}! ⭐", nextEventId())
                } else {
                    FeedbackState.Idle
                },
            )
        }
        if (isNewDiscovery) {
            persistProgress(updatedProgress)
        }
    }

    fun replaySelectedShapeVoice() {
        val shape = _uiState.value.selectedLearnShape ?: return
        audio.playTapSound()
        audio.speakArabic("${shape.arabicName}. ${shape.simpleDefinition}")
    }

    // ==================== STAGE 2: FIND THE MATCHING SHAPE ====================

    fun selectFindMatchOption(option: ShapeItem) {
        val current = _uiState.value
        val question = current.currentStage2Question ?: return
        if (current.stage2AnsweredCorrectly) return

        // Match strictly by geometric shapeType (ignoring color and size!)
        if (option.shapeType == question.target.shapeType) {
            val praise = randomPraise()
            val updatedProgress = current.progress.copy(
                totalStars = current.progress.totalStars + 1,
                correctAnswers = current.progress.correctAnswers + 1,
            )
            audio.playCorrectSound()
            audio.speakArabic("أحسنت! هذا أيضاً ${option.shapeType.arabicName}")
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage2AnsweredCorrectly = true,
                    mascotMessage = "$praise كلاهما ${option.shapeType.arabicName} رغم اختلاف اللون والحجم!",
                    feedback = FeedbackState.Success(praise, nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        } else {
            val updatedProgress = current.progress.copy(
                wrongAnswers = current.progress.wrongAnswers + 1,
            )
            audio.playWrongSound()
            audio.speakArabic("حاول مرة أخرى، أنت تستطيع!")
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage2SelectedWrongIds = it.stage2SelectedWrongIds + option.id,
                    mascotMessage = "حاول مرة أخرى، أنت تستطيع! هذا ${option.shapeType.arabicName}، نريد ${question.target.shapeType.arabicName}.",
                    feedback = FeedbackState.TryAgain("حاول مرة أخرى، أنت تستطيع!", nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        }
    }

    // ==================== STAGE 3: DRAG AND MATCH ====================

    fun selectRightDragItem(itemId: String?) {
        audio.playTapSound()
        _uiState.update { it.copy(stage3SelectedRightId = itemId) }
    }

    fun attemptDragMatch(rightItemId: String, leftTargetId: String) {
        val current = _uiState.value
        val round = current.currentStage3Round ?: return
        val rightItem = round.rightItems.firstOrNull { it.id == rightItemId } ?: return
        val leftTarget = round.leftTargets.firstOrNull { it.id == leftTargetId } ?: return

        // Ignore if already matched
        if (rightItem.shapeType in current.stage3MatchedShapes ||
            leftTarget.shapeType in current.stage3MatchedShapes
        ) {
            return
        }

        // Strict geometric shape matching (ignoring color & size)
        if (rightItem.shapeType == leftTarget.shapeType) {
            val newMatched = current.stage3MatchedShapes + rightItem.shapeType
            val updatedProgress = current.progress.copy(
                totalStars = current.progress.totalStars + 1,
                correctAnswers = current.progress.correctAnswers + 1,
            )
            val praise = randomPraise()
            val allPaired = round.rightItems.all { it.shapeType in newMatched }
            val msg = if (allPaired) {
                "$praise لقد طابقت جميع الأشكال في هذه الجولة!"
            } else {
                "$praise طابقت ${rightItem.shapeType.arabicName} بنجاح!"
            }
            audio.playCorrectSound()
            audio.speakArabic("أحسنت! طابقت ${rightItem.shapeType.arabicName}")
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage3MatchedShapes = newMatched,
                    stage3SelectedRightId = null,
                    mascotMessage = msg,
                    feedback = FeedbackState.Success(praise, nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        } else {
            val updatedProgress = current.progress.copy(
                wrongAnswers = current.progress.wrongAnswers + 1,
            )
            audio.playWrongSound()
            audio.speakArabic("حاول مرة أخرى، أنت تستطيع!")
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage3SelectedRightId = null,
                    mascotMessage = "حاول مرة أخرى، أنت تستطيع! طابق ${rightItem.shapeType.arabicName} مع ${rightItem.shapeType.arabicName} المشابه له.",
                    feedback = FeedbackState.TryAgain("حاول مرة أخرى، أنت تستطيع!", nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        }
    }

    // ==================== STAGE 4: SPOT THE ODD ONE OUT ====================

    fun selectOddOneOutOption(option: ShapeItem) {
        val current = _uiState.value
        val question = current.currentStage4Question ?: return
        if (current.stage4AnsweredCorrectly) return

        if (option.shapeType == question.oddShape) {
            val praise = randomPraise()
            val updatedProgress = current.progress.copy(
                totalStars = current.progress.totalStars + 1,
                correctAnswers = current.progress.correctAnswers + 1,
            )
            audio.playCorrectSound()
            audio.speakArabic("رائع! ${option.shapeType.arabicName} هو الشكل المختلف!")
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage4AnsweredCorrectly = true,
                    mascotMessage = "$praise الشكل المختلف هو ${option.shapeType.arabicName} والباقي ${question.majorityShape.arabicName}!",
                    feedback = FeedbackState.Success(praise, nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        } else {
            val updatedProgress = current.progress.copy(
                wrongAnswers = current.progress.wrongAnswers + 1,
            )
            audio.playWrongSound()
            audio.speakArabic("حاول مرة أخرى، أنت تستطيع!")
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage4SelectedWrongIds = it.stage4SelectedWrongIds + option.id,
                    mascotMessage = "حاول مرة أخرى، أنت تستطيع! هذا ${option.shapeType.arabicName} ويوجد مثله أشكال أخرى، ابحث عن الشكل الوحيد المختلف!",
                    feedback = FeedbackState.TryAgain("حاول مرة أخرى، أنت تستطيع!", nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        }
    }

    // ==================== STAGE 5: CHAMPIONS CHALLENGE ====================

    fun selectChampionTile(tile: ShapeItem) {
        val current = _uiState.value
        val question = current.currentStage5Question ?: return
        if (current.isStage5RoundComplete || tile.id in current.stage5FoundTileIds) return

        if (tile.shapeType == question.targetShape) {
            val newFound = current.stage5FoundTileIds + tile.id
            val updatedProgress = current.progress.copy(
                totalStars = current.progress.totalStars + 1,
                correctAnswers = current.progress.correctAnswers + 1,
            )
            val remaining = question.expectedMatchCount - newFound.size
            val praise = randomPraise()
            val msg = if (remaining <= 0) {
                "$praise وجدت كل أشكال ${question.targetShape.arabicName} بنجاح!"
            } else {
                "ممتاز! بقي $remaining من أشكال ${question.targetShape.arabicName}!"
            }
            audio.playCorrectSound()
            if (remaining <= 0) {
                audio.speakArabic("رائع يا بطل! وجدت جميع الأشكال المتشابهة")
            }
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage5FoundTileIds = newFound,
                    stage5WrongTileId = null,
                    mascotMessage = msg,
                    feedback = FeedbackState.Success(praise, nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        } else {
            val updatedProgress = current.progress.copy(
                wrongAnswers = current.progress.wrongAnswers + 1,
            )
            audio.playWrongSound()
            audio.speakArabic("حاول مرة أخرى، أنت تستطيع!")
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    stage5WrongTileId = tile.id,
                    mascotMessage = "حاول مرة أخرى، أنت تستطيع! هذا ${tile.shapeType.arabicName}، ونحن نبحث عن ${question.targetShape.arabicName} فقط.",
                    feedback = FeedbackState.TryAgain("حاول مرة أخرى، أنت تستطيع!", nextEventId()),
                )
            }
            persistProgress(updatedProgress)
        }
    }

    // ==================== REPEAT QUESTION & NEXT QUESTION ====================

    fun repeatCurrentQuestion() {
        val current = _uiState.value
        val stage = (current.destination as? ScreenDestination.StagePlay)?.stage ?: return
        audio.playTapSound()

        when (stage) {
            GameStage.STAGE_1_LEARN -> {
                val shape = current.selectedLearnShape ?: ShapeType.CIRCLE
                audio.speakArabic("${shape.arabicName}. ${shape.simpleDefinition}")
                _uiState.update {
                    it.copy(mascotMessage = "استمع جيداً: هذا هو ${shape.arabicName}! ${shape.simpleDefinition}")
                }
            }

            GameStage.STAGE_2_FIND_MATCH -> {
                val q = current.currentStage2Question ?: return
                val reshuffled = q.copy(options = q.options.shuffled())
                val updatedList = current.stage2Questions.toMutableList().also { it[current.stage2Index] = reshuffled }
                val msg = "أعدنا السؤال! اختر الشكل المطابق للشكل في الأعلى."
                audio.speakArabic(msg)
                _uiState.update {
                    it.copy(
                        stage2Questions = updatedList,
                        stage2AnsweredCorrectly = false,
                        stage2SelectedWrongIds = emptySet(),
                        feedback = FeedbackState.Idle,
                        mascotMessage = msg,
                    )
                }
            }

            GameStage.STAGE_3_DRAG_MATCH -> {
                val round = current.currentStage3Round ?: return
                val reshuffledRound = round.copy(leftTargets = round.leftTargets.shuffled())
                val updatedList = current.stage3Rounds.toMutableList().also { it[current.stage3Index] = reshuffledRound }
                val msg = "أعدنا الجولة! اسحب كل شكل إلى شكله المطابق في اليسار."
                audio.speakArabic(msg)
                _uiState.update {
                    it.copy(
                        stage3Rounds = updatedList,
                        stage3MatchedShapes = emptySet(),
                        stage3SelectedRightId = null,
                        feedback = FeedbackState.Idle,
                        mascotMessage = msg,
                    )
                }
            }

            GameStage.STAGE_4_ODD_ONE_OUT -> {
                val q = current.currentStage4Question ?: return
                val reshuffled = q.copy(options = q.options.shuffled())
                val updatedList = current.stage4Questions.toMutableList().also { it[current.stage4Index] = reshuffled }
                val msg = "أعدنا السؤال! ابحث عن الشكل الوحيد المختلف."
                audio.speakArabic(msg)
                _uiState.update {
                    it.copy(
                        stage4Questions = updatedList,
                        stage4AnsweredCorrectly = false,
                        stage4SelectedWrongIds = emptySet(),
                        feedback = FeedbackState.Idle,
                        mascotMessage = msg,
                    )
                }
            }

            GameStage.STAGE_5_CHAMPIONS -> {
                val q = current.currentStage5Question ?: return
                val reshuffled = q.copy(tiles = q.tiles.shuffled())
                val updatedList = current.stage5Questions.toMutableList().also { it[current.stage5Index] = reshuffled }
                val msg = "أعدنا التحدي! اختر كل أشكال ${q.targetShape.arabicName} فقط!"
                audio.speakArabic(msg)
                _uiState.update {
                    it.copy(
                        stage5Questions = updatedList,
                        stage5FoundTileIds = emptySet(),
                        stage5WrongTileId = null,
                        feedback = FeedbackState.Idle,
                        mascotMessage = msg,
                    )
                }
            }
        }
    }

    fun nextQuestionOrFinishStage() {
        val current = _uiState.value
        val stage = (current.destination as? ScreenDestination.StagePlay)?.stage ?: return
        if (!current.canAdvanceCurrentStage(stage)) {
            audio.playWrongSound()
            _uiState.update {
                it.copy(
                    feedback = FeedbackState.TryAgain("أجب عن السؤال أولاً لتنتقل للتالي!", nextEventId())
                )
            }
            return
        }

        if (current.isOnLastQuestionOfStage(stage)) {
            completeStage(stage)
            return
        }

        audio.playTapSound()
        when (stage) {
            GameStage.STAGE_2_FIND_MATCH -> {
                val nextIdx = current.stage2Index + 1
                _uiState.update {
                    it.copy(
                        stage2Index = nextIdx,
                        stage2AnsweredCorrectly = false,
                        stage2SelectedWrongIds = emptySet(),
                        feedback = FeedbackState.Idle,
                        mascotMessage = "سؤال جديد! أين الشكل المطابق للشكل الكبير في الأعلى؟",
                    )
                }
            }

            GameStage.STAGE_3_DRAG_MATCH -> {
                val nextIdx = current.stage3Index + 1
                _uiState.update {
                    it.copy(
                        stage3Index = nextIdx,
                        stage3MatchedShapes = emptySet(),
                        stage3SelectedRightId = null,
                        feedback = FeedbackState.Idle,
                        mascotMessage = "جولة جديدة! اسحب كل شكل وضعه بجانب شكله المطابق!",
                    )
                }
            }

            GameStage.STAGE_4_ODD_ONE_OUT -> {
                val nextIdx = current.stage4Index + 1
                _uiState.update {
                    it.copy(
                        stage4Index = nextIdx,
                        stage4AnsweredCorrectly = false,
                        stage4SelectedWrongIds = emptySet(),
                        feedback = FeedbackState.Idle,
                        mascotMessage = "سؤال جديد! أي شكل من الأربعة يختلف عن البقية؟",
                    )
                }
            }

            GameStage.STAGE_5_CHAMPIONS -> {
                val nextIdx = current.stage5Index + 1
                val nextShape = current.stage5Questions.getOrNull(nextIdx)?.targetShape?.arabicName ?: ""
                val msg = "التحدي التالي! اختر جميع أشكال $nextShape مهما اختلف اللون أو الحجم أو الاتجاه!"
                audio.speakArabic("اختر جميع أشكال $nextShape")
                _uiState.update {
                    it.copy(
                        stage5Index = nextIdx,
                        stage5FoundTileIds = emptySet(),
                        stage5WrongTileId = null,
                        feedback = FeedbackState.Idle,
                        mascotMessage = msg,
                    )
                }
            }

            GameStage.STAGE_1_LEARN -> completeStage(stage)
        }
    }

    private fun completeStage(stage: GameStage) {
        val current = _uiState.value
        val newCompleted = current.progress.completedStages + stage.number
        val nextUnlocked = (stage.number + 1).coerceAtMost(GameStage.entries.size)
        val updatedUnlocked = maxOf(current.progress.highestUnlockedStage, nextUnlocked)

        val updatedProgress = current.progress.copy(
            completedStages = newCompleted,
            highestUnlockedStage = updatedUnlocked,
        )

        audio.playCelebrationSound()
        audio.speakArabic("مبارك يا بطل! حصلت على ${stage.medalTitle}")

        _uiState.update {
            it.copy(
                progress = updatedProgress,
                feedback = FeedbackState.Success("مبارك! حصلت على ${stage.medalTitle}!", nextEventId()),
                pendingMedalReward = StageCompletionReward(
                    completedStage = stage,
                    medalTitle = stage.medalTitle,
                    isFinalStage = stage == GameStage.STAGE_5_CHAMPIONS,
                ),
            )
        }
        persistProgress(updatedProgress)
    }

    fun continueFromMedalModal() {
        val reward = _uiState.value.pendingMedalReward ?: return
        _uiState.update { it.copy(pendingMedalReward = null) }
        if (reward.isFinalStage) {
            openCertificate()
        } else {
            val next = reward.completedStage.nextStage()
            if (next != null) {
                openStage(next)
            } else {
                goHome()
            }
        }
    }

    override fun onCleared() {
        audio.release()
        super.onCleared()
    }

    class Factory(
        private val repository: ProgressRepository,
        private val audio: AudioFeedback,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, audio) as T
        }
    }
}
