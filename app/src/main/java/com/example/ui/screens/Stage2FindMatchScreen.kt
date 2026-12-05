package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ShapeItem
import com.example.ui.components.GeometricShapeCanvas
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedContainer
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.PlayfulBlueContainer
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.GameUiState

@Composable
fun Stage2FindMatchScreen(
    state: GameUiState,
    onSelectOption: (ShapeItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = state.currentStage2Question ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Question Counter Chip
        Surface(
            shape = RoundedCornerShape(50),
            color = MintGreenContainer,
            border = BorderStroke(1.5.dp, MintGreen.copy(alpha = 0.5f)),
        ) {
            Text(
                text = "السؤال ${state.stage2Index + 1} من ${state.stage2Questions.size}",
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("stage2_question_counter"),
            )
        }

        // Large Target Shape Card at Top
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .testTag("stage2_target_card"),
            shape = RoundedCornerShape(28.dp),
            color = Color.White.copy(alpha = 0.96f),
            border = BorderStroke(2.5.dp, question.target.color.copy(alpha = 0.65f)),
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "أوجد الشكل المشابه لهذا الشكل:",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDark,
                    textAlign = TextAlign.Center,
                )

                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(PlayfulBlueContainer.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    GeometricShapeCanvas(
                        shapeType = question.target.shapeType,
                        color = question.target.color,
                        sizeFraction = question.target.sizeFraction,
                        rotationDegrees = question.target.rotationDegrees,
                        modifier = Modifier.size(120.dp),
                    )
                }

                Text(
                    text = "تذكر: نطابق الشكل الهندسي حتى لو تغيّر اللون أو الحجم!",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkDark.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        // 2x2 Options Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            question.options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowOptions.forEachIndexed { colIndex, option ->
                        val flatIndex = rowIndex * 2 + colIndex
                        val isCorrectMatch = option.shapeType == question.target.shapeType
                        val isRevealedCorrect = state.stage2AnsweredCorrectly && isCorrectMatch
                        val isWrongSelected = option.id in state.stage2SelectedWrongIds

                        val scale by animateFloatAsState(
                            targetValue = if (isRevealedCorrect) 1.05f else 1f,
                            animationSpec = spring(dampingRatio = 0.55f),
                            label = "optScale",
                        )

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp)
                                .scale(scale)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(enabled = !state.stage2AnsweredCorrectly) {
                                    onSelectOption(option)
                                }
                                .testTag("stage2_option_$flatIndex"),
                            shape = RoundedCornerShape(24.dp),
                            color = when {
                                isRevealedCorrect -> MintGreenContainer
                                isWrongSelected -> CoralRedContainer
                                else -> Color.White.copy(alpha = 0.96f)
                            },
                            border = BorderStroke(
                                width = if (isRevealedCorrect || isWrongSelected) 3.dp else 1.5.dp,
                                color = when {
                                    isRevealedCorrect -> MintGreen
                                    isWrongSelected -> CoralRed
                                    else -> BorderSoft
                                },
                            ),
                            shadowElevation = if (isRevealedCorrect) 8.dp else 3.dp,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                GeometricShapeCanvas(
                                    shapeType = option.shapeType,
                                    color = option.color,
                                    sizeFraction = option.sizeFraction,
                                    rotationDegrees = option.rotationDegrees,
                                    modifier = Modifier.size(92.dp),
                                )

                                if (isRevealedCorrect) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MintGreen),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "إجابة صحيحة",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SunnyGold,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .size(28.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}
