package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GameStage
import com.example.model.ShapeType
import com.example.ui.components.AnimatedGameProgressBar
import com.example.ui.components.GeometricShapeCanvas
import com.example.ui.components.MascotSpeechCard
import com.example.ui.components.Playful3DButton
import com.example.ui.components.StatBadgePill
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedContainer
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.PlayfulBlueContainer
import com.example.ui.theme.PlayfulBlueDark
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldContainer
import com.example.viewmodel.GameUiState

@Composable
fun HomeMapScreen(
    state: GameUiState,
    onStageClick: (GameStage) -> Unit,
    onChildNameChange: (String) -> Unit,
    onToggleMute: () -> Unit,
    onRequestRestart: () -> Unit,
    onOpenCertificate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 640.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Title Header + Mute & Restart Controls
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.game_full_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = PlayfulBlueDark,
                                modifier = Modifier.testTag("home_title"),
                            )
                            Text(
                                text = stringResource(R.string.game_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = SunnyGoldContainer,
                                shadowElevation = 2.dp,
                            ) {
                                IconButton(
                                    onClick = onToggleMute,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("home_mute_button"),
                                ) {
                                    Icon(
                                        imageVector = if (state.progress.isMuted) {
                                            Icons.AutoMirrored.Rounded.VolumeOff
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        },
                                        contentDescription = stringResource(R.string.sound_toggle_cd),
                                        tint = if (state.progress.isMuted) CoralRed else PlayfulBlueDark,
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = CoralRedContainer,
                                shadowElevation = 2.dp,
                            ) {
                                IconButton(
                                    onClick = onRequestRestart,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("restart_game_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = stringResource(R.string.btn_restart_game),
                                        tint = CoralRed,
                                    )
                                }
                            }
                        }
                    }

                    // Animated Mascot Greeting
                    MascotSpeechCard(
                        message = state.mascotMessage,
                        feedback = state.feedback,
                    )
                }
            }

            // Locked stage gentle notice banner
            item {
                AnimatedVisibility(
                    visible = state.lockedStageNotice != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .testTag("locked_stage_banner"),
                        shape = RoundedCornerShape(18.dp),
                        color = CoralRedContainer,
                        border = BorderStroke(1.5.dp, CoralRed),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = CoralRed,
                            )
                            Text(
                                text = state.lockedStageNotice.orEmpty(),
                                style = MaterialTheme.typography.titleSmall,
                                color = InkDark,
                            )
                        }
                    }
                }
            }

            // Progress, Medals & Optional Child Name Dashboard
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White.copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, PlayfulBlue.copy(alpha = 0.2f)),
                    shadowElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Optional Child Name Input
                        OutlinedTextField(
                            value = state.progress.childName,
                            onValueChange = onChildNameChange,
                            label = { Text(stringResource(R.string.child_name_label)) },
                            placeholder = { Text(stringResource(R.string.child_name_placeholder)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = PlayfulBlue,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PlayfulBlue,
                                unfocusedBorderColor = BorderSoft,
                                focusedContainerColor = PlayfulBlueContainer.copy(alpha = 0.2f),
                                unfocusedContainerColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("child_name_input"),
                        )

                        // Progress Percentage & Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.progress_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDark,
                            )
                            Text(
                                text = "${state.progress.completionPercentage}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = PlayfulBlueDark,
                                modifier = Modifier.testTag("home_completion_percent"),
                            )
                        }

                        AnimatedGameProgressBar(
                            progress = state.progress.overallProgressFraction,
                            accentColor = PlayfulBlue,
                            modifier = Modifier.testTag("home_progress_bar"),
                        )

                        // Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            StatBadgePill(
                                icon = Icons.Rounded.Star,
                                iconTint = SunnyGold,
                                value = "${state.progress.totalStars} نجمة",
                                backgroundColor = SunnyGoldContainer,
                                modifier = Modifier.testTag("home_stars_badge"),
                            )
                            StatBadgePill(
                                icon = Icons.Rounded.CheckCircle,
                                iconTint = MintGreen,
                                value = "${state.progress.correctAnswers} صحيحة",
                                backgroundColor = MintGreenContainer,
                            )
                            StatBadgePill(
                                icon = Icons.Rounded.Close,
                                iconTint = CoralRed,
                                value = "${state.progress.wrongAnswers} خطأ",
                                backgroundColor = CoralRedContainer,
                            )
                        }

                        // Earned Medals Strip (5 Stage Medals)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GameStage.entries.forEach { stage ->
                                val earned = stage.number in state.progress.completedStages
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (earned) SunnyGoldContainer else BorderSoft.copy(alpha = 0.5f)
                                            )
                                            .border(
                                                width = 2.dp,
                                                color = if (earned) SunnyGold else BorderSoft,
                                                shape = CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (earned) {
                                                Icons.Rounded.WorkspacePremium
                                            } else {
                                                Icons.Rounded.Lock
                                            },
                                            contentDescription = stage.medalTitle,
                                            tint = if (earned) SunnyGold else InkMuted.copy(alpha = 0.5f),
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "م${stage.number}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (earned) InkDark else InkMuted,
                                    )
                                }
                            }
                        }

                        // Certificate CTA when all stages are completed
                        if (state.progress.allStagesCompleted) {
                            Playful3DButton(
                                text = stringResource(R.string.btn_view_certificate),
                                onClick = onOpenCertificate,
                                containerColor = SunnyGold,
                                contentColor = InkDark,
                                icon = Icons.Rounded.EmojiEvents,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_certificate_button"),
                            )
                        }
                    }
                }
            }

            // Adventure Stages Title
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(top = 4.dp),
                ) {
                    Text(
                        text = "مراحل المغامرة الخمس",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkDark,
                    )
                }
            }

            // Stage Cards (Adaptive 1-column on phones, 2-column grid on tablets)
            item {
                val stages = GameStage.entries
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (isWideScreen) {
                        stages.chunked(2).forEach { rowStages ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowStages.forEach { stage ->
                                    StageMapCard(
                                        stage = stage,
                                        isUnlocked = stage.number <= state.progress.highestUnlockedStage,
                                        isCompleted = stage.number in state.progress.completedStages,
                                        onClick = { onStageClick(stage) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowStages.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        stages.forEach { stage ->
                            StageMapCard(
                                stage = stage,
                                isUnlocked = stage.number <= state.progress.highestUnlockedStage,
                                isCompleted = stage.number in state.progress.completedStages,
                                onClick = { onStageClick(stage) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Bottom Restart Game Button
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(top = 4.dp, bottom = 12.dp),
                ) {
                    Playful3DButton(
                        text = stringResource(R.string.btn_restart_game),
                        onClick = onRequestRestart,
                        containerColor = CoralRed,
                        contentColor = Color.White,
                        icon = Icons.Rounded.RestartAlt,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_bottom_restart_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun StageMapCard(
    stage: GameStage,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewShape = when (stage) {
        GameStage.STAGE_1_LEARN -> ShapeType.CIRCLE
        GameStage.STAGE_2_FIND_MATCH -> ShapeType.SQUARE
        GameStage.STAGE_3_DRAG_MATCH -> ShapeType.TRIANGLE
        GameStage.STAGE_4_ODD_ONE_OUT -> ShapeType.HEART
        GameStage.STAGE_5_CHAMPIONS -> ShapeType.STAR
    }

    Surface(
        modifier = modifier
            .alpha(if (isUnlocked) 1f else 0.72f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("stage_card_${stage.number}"),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.96f),
        border = BorderStroke(
            width = if (isUnlocked) 2.5.dp else 1.5.dp,
            color = when {
                isCompleted -> MintGreen
                isUnlocked -> stage.accentColor
                else -> BorderSoft
            },
        ),
        shadowElevation = if (isUnlocked) 5.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Stage Shape Emblem
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(stage.accentColor.copy(alpha = if (isUnlocked) 0.16f else 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                if (isUnlocked) {
                    GeometricShapeCanvas(
                        shapeType = previewShape,
                        color = stage.accentColor,
                        showCuteFace = stage == GameStage.STAGE_1_LEARN,
                        modifier = Modifier.size(46.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "مقفلة",
                        tint = InkMuted,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isUnlocked) stage.accentColor else BorderSoft,
                    ) {
                        Text(
                            text = "المرحلة ${stage.number}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isUnlocked) Color.White else InkMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }

                    if (isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MintGreenContainer,
                        ) {
                            Text(
                                text = "مكتملة 🏅",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MintGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Text(
                    text = stage.arabicTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = stage.arabicSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Action indicator circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> MintGreen
                            isUnlocked -> stage.accentColor
                            else -> BorderSoft
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when {
                        isCompleted -> Icons.Rounded.CheckCircle
                        isUnlocked -> Icons.Rounded.PlayArrow
                        else -> Icons.Rounded.Lock
                    },
                    contentDescription = null,
                    tint = if (isUnlocked) Color.White else InkMuted,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
