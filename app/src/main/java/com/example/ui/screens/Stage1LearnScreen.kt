package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ShapeType
import com.example.ui.components.GeometricShapeCanvas
import com.example.ui.components.Playful3DButton
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.PlayfulBlueContainer
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldContainer
import com.example.viewmodel.GameUiState

@Composable
fun Stage1LearnScreen(
    state: GameUiState,
    onSelectShape: (ShapeType) -> Unit,
    onReplayVoice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeShape = state.selectedLearnShape ?: ShapeType.CIRCLE
    val explored = state.progress.exploredShapesStage1

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp
        val columns = if (isWide) 3 else 2

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Discovery Progress Chip
            Surface(
                shape = RoundedCornerShape(50),
                color = PlayfulBlueContainer,
                border = BorderStroke(1.5.dp, PlayfulBlue.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = "تعرّفت على ${explored.size} من ${ShapeType.entries.size} أشكال",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("stage1_discovery_counter"),
                )
            }

            // Active Shape Spotlight Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .testTag("stage1_spotlight_card"),
                shape = RoundedCornerShape(28.dp),
                color = Color.White.copy(alpha = 0.96f),
                border = BorderStroke(2.5.dp, activeShape.defaultColor),
                shadowElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(126.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(activeShape.defaultColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        GeometricShapeCanvas(
                            shapeType = activeShape,
                            color = activeShape.defaultColor,
                            showCuteFace = true,
                            modifier = Modifier.size(102.dp),
                        )
                    }

                    Text(
                        text = activeShape.arabicName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = activeShape.defaultColor,
                        modifier = Modifier.testTag("stage1_active_shape_name"),
                    )

                    Text(
                        text = activeShape.simpleDefinition,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = InkDark,
                        textAlign = TextAlign.Center,
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SunnyGoldContainer,
                    ) {
                        Text(
                            text = activeShape.funExamples,
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }

                    Playful3DButton(
                        text = stringResource(R.string.btn_listen_again),
                        onClick = onReplayVoice,
                        containerColor = activeShape.defaultColor,
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        modifier = Modifier.testTag("stage1_listen_button"),
                    )
                }
            }

            // Interactive 6-Shape Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ShapeType.entries.chunked(columns).forEach { rowShapes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowShapes.forEach { shape ->
                            val isSelected = shape == activeShape
                            val isExplored = shape in explored
                            val scale by animateFloatAsState(
                                targetValue = if (isSelected) 1.03f else 1f,
                                animationSpec = spring(dampingRatio = 0.6f),
                                label = "learnCardScale",
                            )

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .scale(scale)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onSelectShape(shape) }
                                    .testTag("learn_shape_${shape.name}"),
                                shape = RoundedCornerShape(22.dp),
                                color = if (isSelected) {
                                    shape.defaultColor.copy(alpha = 0.14f)
                                } else {
                                    Color.White.copy(alpha = 0.96f)
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = when {
                                        isSelected -> shape.defaultColor
                                        isExplored -> MintGreen
                                        else -> BorderSoft
                                    },
                                ),
                                shadowElevation = if (isSelected) 6.dp else 2.dp,
                            ) {
                                Box(modifier = Modifier.padding(12.dp)) {
                                    // Discovered Star Badge
                                    if (isExplored) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(MintGreenContainer),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "تم التعرف عليه",
                                                tint = MintGreen,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = SunnyGold.copy(alpha = 0.45f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(20.dp),
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        GeometricShapeCanvas(
                                            shapeType = shape,
                                            color = shape.defaultColor,
                                            showCuteFace = true,
                                            modifier = Modifier.size(70.dp),
                                        )
                                        Text(
                                            text = shape.arabicName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkDark,
                                            textAlign = TextAlign.Center,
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
}
