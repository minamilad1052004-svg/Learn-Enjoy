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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ShapeItem
import com.example.ui.components.GeometricShapeCanvas
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleContainer
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedContainer
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldContainer
import com.example.viewmodel.GameUiState

@Composable
fun Stage5ChampionsScreen(
    state: GameUiState,
    onSelectTile: (ShapeItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = state.currentStage5Question ?: return
    val foundCount = state.stage5FoundTileIds.size
    val expectedCount = question.expectedMatchCount

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 660.dp -> 4
            question.tiles.size >= 8 -> 2
            else -> 2
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Round & Found Progress Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BerryPurpleContainer,
                    border = BorderStroke(1.5.dp, BerryPurple.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = "التحدي ${state.stage5Index + 1} من ${state.stage5Questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("stage5_round_counter"),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyGoldContainer,
                ) {
                    Text(
                        text = "وجدت $foundCount من $expectedCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkDark,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("stage5_found_counter"),
                    )
                }
            }

            // Neutral Outline Target Prompt Card (teaches pure shape recognition, not color!)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .testTag("stage5_target_banner"),
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.96f),
                border = BorderStroke(2.5.dp, BerryPurple),
                shadowElevation = 5.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(BerryPurpleContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        GeometricShapeCanvas(
                            shapeType = question.targetShape,
                            color = BerryPurple,
                            outlineOnly = true,
                            modifier = Modifier.size(50.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "اضغط على كل أشكال: ${question.targetShape.arabicName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = BerryPurple,
                        )
                        Text(
                            text = "ركّز على الشكل الأساسي فقط مهما اختلف اللون أو الحجم أو الاتجاه!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = InkDark.copy(alpha = 0.78f),
                        )
                    }
                }
            }

            // Multi-Select Varied Shapes Grid (different colors, sizes, and rotations!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                question.tiles.chunked(columns).forEachIndexed { rowIdx, rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowTiles.forEachIndexed { colIdx, tile ->
                            val flatIndex = rowIdx * columns + colIdx
                            val isFound = tile.id in state.stage5FoundTileIds
                            val isLastWrong = state.stage5WrongTileId == tile.id
                            val scale by animateFloatAsState(
                                targetValue = if (isFound) 1.04f else 1f,
                                animationSpec = spring(dampingRatio = 0.55f),
                                label = "champTileScale",
                            )

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(114.dp)
                                    .scale(scale)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(enabled = !isFound && !state.isStage5RoundComplete) {
                                        onSelectTile(tile)
                                    }
                                    .testTag("stage5_tile_$flatIndex"),
                                shape = RoundedCornerShape(22.dp),
                                color = when {
                                    isFound -> MintGreenContainer
                                    isLastWrong -> CoralRedContainer
                                    else -> Color.White.copy(alpha = 0.96f)
                                },
                                border = BorderStroke(
                                    width = if (isFound || isLastWrong) 3.dp else 1.5.dp,
                                    color = when {
                                        isFound -> MintGreen
                                        isLastWrong -> CoralRed
                                        else -> BorderSoft
                                    },
                                ),
                                shadowElevation = if (isFound) 6.dp else 3.dp,
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    GeometricShapeCanvas(
                                        shapeType = tile.shapeType,
                                        color = tile.color,
                                        sizeFraction = tile.sizeFraction,
                                        rotationDegrees = tile.rotationDegrees,
                                        modifier = Modifier.size(84.dp),
                                    )

                                    if (isFound) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(MintGreen),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "مطابقة صحيحة",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = SunnyGold,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .size(22.dp),
                                        )
                                    }
                                }
                            }
                        }

                        if (rowTiles.size < columns) {
                            repeat(columns - rowTiles.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
