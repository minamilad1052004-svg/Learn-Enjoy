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
import androidx.compose.material.icons.rounded.Search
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
import com.example.ui.theme.RosePink
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.GameUiState

@Composable
fun Stage4OddOneOutScreen(
    state: GameUiState,
    onSelectOption: (ShapeItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = state.currentStage4Question ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = RosePink.copy(alpha = 0.16f),
            border = BorderStroke(1.5.dp, RosePink.copy(alpha = 0.5f)),
        ) {
            Text(
                text = "السؤال ${state.stage4Index + 1} من ${state.stage4Questions.size}",
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("stage4_question_counter"),
            )
        }

        // Prompt Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.96f),
            border = BorderStroke(2.dp, RosePink.copy(alpha = 0.45f)),
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(RosePink.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = RosePink,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "أين الشكل المختلف عن البقية؟",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkDark,
                    )
                    Text(
                        text = "ثلاثة أشكال متشابهة في الشكل الهندسي وواحد فقط مختلف!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDark.copy(alpha = 0.72f),
                    )
                }
            }
        }

        // 2x2 Grid of 4 Shapes
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            question.options.chunked(2).forEachIndexed { rowIdx, rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    rowOptions.forEachIndexed { colIdx, option ->
                        val flatIndex = rowIdx * 2 + colIdx
                        val isOdd = option.shapeType == question.oddShape
                        val isRevealedOdd = state.stage4AnsweredCorrectly && isOdd
                        val isWrongSelected = option.id in state.stage4SelectedWrongIds

                        val scale by animateFloatAsState(
                            targetValue = if (isRevealedOdd) 1.06f else 1f,
                            animationSpec = spring(dampingRatio = 0.55f),
                            label = "oddScale",
                        )

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(152.dp)
                                .scale(scale)
                                .clip(RoundedCornerShape(26.dp))
                                .clickable(enabled = !state.stage4AnsweredCorrectly) {
                                    onSelectOption(option)
                                }
                                .testTag("stage4_option_$flatIndex"),
                            shape = RoundedCornerShape(26.dp),
                            color = when {
                                isRevealedOdd -> MintGreenContainer
                                isWrongSelected -> CoralRedContainer
                                else -> Color.White.copy(alpha = 0.96f)
                            },
                            border = BorderStroke(
                                width = if (isRevealedOdd || isWrongSelected) 3.dp else 1.5.dp,
                                color = when {
                                    isRevealedOdd -> MintGreen
                                    isWrongSelected -> CoralRed
                                    else -> BorderSoft
                                },
                            ),
                            shadowElevation = if (isRevealedOdd) 8.dp else 3.dp,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                GeometricShapeCanvas(
                                    shapeType = option.shapeType,
                                    color = option.color,
                                    sizeFraction = option.sizeFraction,
                                    rotationDegrees = option.rotationDegrees,
                                    modifier = Modifier.size(104.dp),
                                )

                                if (isRevealedOdd) {
                                    Surface(
                                        modifier = Modifier.align(Alignment.BottomCenter),
                                        shape = RoundedCornerShape(50),
                                        color = MintGreen,
                                    ) {
                                        Text(
                                            text = "المختلف: ${option.shapeType.arabicName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(MintGreen),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "إجابة صحيحة",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SunnyGold,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .size(24.dp),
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
