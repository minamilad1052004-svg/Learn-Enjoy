package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GameStage
import com.example.model.ScreenDestination
import com.example.ui.components.CartoonWorldBackground
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameStageHeader
import com.example.ui.components.MascotSpeechCard
import com.example.ui.components.RestartConfirmationDialog
import com.example.ui.components.StageActionFooter
import com.example.ui.components.StageMedalCelebrationDialog
import com.example.ui.screens.HomeMapScreen
import com.example.ui.screens.Stage1LearnScreen
import com.example.ui.screens.Stage2FindMatchScreen
import com.example.ui.screens.Stage3DragMatchScreen
import com.example.ui.screens.Stage4OddOneOutScreen
import com.example.ui.screens.Stage5ChampionsScreen
import com.example.ui.screens.VictoryCertificateScreen
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel

@Composable
fun ShapeAdventureApp(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ShapeAdventureContent(
        state = state,
        onStageClick = viewModel::openStage,
        onChildNameChange = viewModel::updateChildName,
        onToggleMute = viewModel::toggleMute,
        onRequestRestart = viewModel::requestRestartDialog,
        onConfirmRestart = viewModel::restartEntireGame,
        onDismissRestart = viewModel::dismissRestartDialog,
        onOpenCertificate = viewModel::openCertificate,
        onBackHome = viewModel::goHome,
        onSelectLearnShape = viewModel::selectLearnShape,
        onReplayLearnVoice = viewModel::replaySelectedShapeVoice,
        onSelectStage2Option = viewModel::selectFindMatchOption,
        onAttemptStage3Match = viewModel::attemptDragMatch,
        onSelectStage3Right = viewModel::selectRightDragItem,
        onSelectStage4Option = viewModel::selectOddOneOutOption,
        onSelectStage5Tile = viewModel::selectChampionTile,
        onRepeatQuestion = viewModel::repeatCurrentQuestion,
        onNextQuestion = viewModel::nextQuestionOrFinishStage,
        onContinueFromMedal = viewModel::continueFromMedalModal,
        modifier = modifier,
    )
}

@Composable
fun ShapeAdventureContent(
    state: GameUiState,
    onStageClick: (GameStage) -> Unit,
    onChildNameChange: (String) -> Unit,
    onToggleMute: () -> Unit,
    onRequestRestart: () -> Unit,
    onConfirmRestart: () -> Unit,
    onDismissRestart: () -> Unit,
    onOpenCertificate: () -> Unit,
    onBackHome: () -> Unit,
    onSelectLearnShape: (com.example.model.ShapeType) -> Unit,
    onReplayLearnVoice: () -> Unit,
    onSelectStage2Option: (com.example.model.ShapeItem) -> Unit,
    onAttemptStage3Match: (String, String) -> Unit,
    onSelectStage3Right: (String?) -> Unit,
    onSelectStage4Option: (com.example.model.ShapeItem) -> Unit,
    onSelectStage5Tile: (com.example.model.ShapeItem) -> Unit,
    onRepeatQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onContinueFromMedal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CartoonWorldBackground(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (val dest = state.destination) {
                ScreenDestination.HomeMap -> {
                    HomeMapScreen(
                        state = state,
                        onStageClick = onStageClick,
                        onChildNameChange = onChildNameChange,
                        onToggleMute = onToggleMute,
                        onRequestRestart = onRequestRestart,
                        onOpenCertificate = onOpenCertificate,
                    )
                }

                is ScreenDestination.StagePlay -> {
                    BackHandler { onBackHome() }
                    val stage = dest.stage
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GameStageHeader(
                            stage = stage,
                            progress = state.progress,
                            stageProgressFraction = state.stageProgressFraction(stage),
                            onBackClick = onBackHome,
                            onToggleMute = onToggleMute,
                            modifier = Modifier.widthIn(max = 760.dp),
                        )

                        MascotSpeechCard(
                            message = state.mascotMessage,
                            feedback = state.feedback,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            when (stage) {
                                GameStage.STAGE_1_LEARN -> Stage1LearnScreen(
                                    state = state,
                                    onSelectShape = onSelectLearnShape,
                                    onReplayVoice = onReplayLearnVoice,
                                )

                                GameStage.STAGE_2_FIND_MATCH -> Stage2FindMatchScreen(
                                    state = state,
                                    onSelectOption = onSelectStage2Option,
                                )

                                GameStage.STAGE_3_DRAG_MATCH -> Stage3DragMatchScreen(
                                    state = state,
                                    onAttemptMatch = onAttemptStage3Match,
                                    onSelectRightItem = onSelectStage3Right,
                                )

                                GameStage.STAGE_4_ODD_ONE_OUT -> Stage4OddOneOutScreen(
                                    state = state,
                                    onSelectOption = onSelectStage4Option,
                                )

                                GameStage.STAGE_5_CHAMPIONS -> Stage5ChampionsScreen(
                                    state = state,
                                    onSelectTile = onSelectStage5Tile,
                                )
                            }
                        }

                        StageActionFooter(
                            canAdvance = state.canAdvanceCurrentStage(stage),
                            isLastQuestion = state.isOnLastQuestionOfStage(stage),
                            onRepeatClick = onRepeatQuestion,
                            onNextClick = onNextQuestion,
                            modifier = Modifier.widthIn(max = 760.dp),
                        )
                    }
                }

                ScreenDestination.VictoryCertificate -> {
                    VictoryCertificateScreen(
                        progress = state.progress,
                        onChildNameChange = onChildNameChange,
                        onPlayAgain = onConfirmRestart,
                        onBackHome = onBackHome,
                    )
                }
            }

            // Celebratory Falling Stars & Confetti Overlay
            CelebrationConfettiOverlay(feedback = state.feedback)
        }

        // Stage Completed Medal Reward Modal
        val reward = state.pendingMedalReward
        if (reward != null) {
            StageMedalCelebrationDialog(
                reward = reward,
                totalStars = state.progress.totalStars,
                onContinue = onContinueFromMedal,
                onGoHome = onBackHome,
            )
        }

        // Restart Confirmation Dialog
        if (state.showRestartDialog) {
            RestartConfirmationDialog(
                onConfirm = onConfirmRestart,
                onDismiss = onDismissRestart,
            )
        }
    }
}
