package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.ShapeItem
import com.example.ui.components.GeometricShapeCanvas
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.PlayfulBlueContainer
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldContainer
import com.example.ui.theme.TangerineOrange
import com.example.viewmodel.GameUiState
import kotlin.math.roundToInt

@Composable
fun Stage3DragMatchScreen(
    state: GameUiState,
    onAttemptMatch: (rightItemId: String, leftTargetId: String) -> Unit,
    onSelectRightItem: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val round = state.currentStage3Round ?: return
    val density = LocalDensity.current

    var containerRootOrigin by remember { mutableStateOf(Offset.Zero) }
    val targetBoundsInRoot = remember(round.id) { mutableStateMapOf<String, Rect>() }
    val rightBoundsInRoot = remember(round.id) { mutableStateMapOf<String, Rect>() }

    var draggingItem by remember(round.id) { mutableStateOf<ShapeItem?>(null) }
    var dragPointerRoot by remember(round.id) { mutableStateOf(Offset.Zero) }
    var hoveredTargetId by remember(round.id) { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerRootOrigin = coords.positionInRoot()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Round Counter & Pairs Progress
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyGoldContainer,
                    border = BorderStroke(1.5.dp, TangerineOrange.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = "الجولة ${state.stage3Index + 1} من ${state.stage3Rounds.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("stage3_round_counter"),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MintGreenContainer,
                ) {
                    Text(
                        text = "تمت مطابقة ${state.stage3MatchedShapes.size} من ${round.rightItems.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkDark,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("stage3_matched_counter"),
                    )
                }
            }

            Text(
                text = "اسحب كل شكل من اليمين وضعه على شكله المطابق في اليسار (أو اضغط عليه ثم اضغط على المطابق)",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 620.dp),
            )

            // Two-Column Drag & Drop Arena
            // Because LayoutDirection is RTL: First Column = Right Side, Second Column = Left Side
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 660.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // RIGHT SIDE (Draggable Source Shapes)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlayfulBlueContainer,
                    ) {
                        Text(
                            text = "اسحب من هنا",
                            style = MaterialTheme.typography.labelLarge,
                            color = PlayfulBlue,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        )
                    }

                    round.rightItems.forEachIndexed { idx, item ->
                        val isMatched = item.shapeType in state.stage3MatchedShapes
                        val isSelected = state.stage3SelectedRightId == item.id
                        val isCurrentlyDragging = draggingItem?.id == item.id

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .onGloballyPositioned { coords ->
                                    rightBoundsInRoot[item.id] = coords.boundsInRoot()
                                }
                                .alpha(if (isMatched || isCurrentlyDragging) 0.35f else 1f)
                                .clip(RoundedCornerShape(22.dp))
                                .then(
                                    if (!isMatched) {
                                        Modifier
                                            .clickable {
                                                val next = if (isSelected) null else item.id
                                                onSelectRightItem(next)
                                            }
                                            .pointerInput(round.id, item.id, isMatched) {
                                                detectDragGestures(
                                                    onDragStart = { localOffset ->
                                                        val cardRect = rightBoundsInRoot[item.id]
                                                        if (cardRect != null) {
                                                            draggingItem = item
                                                            dragPointerRoot = cardRect.topLeft + localOffset
                                                        }
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        dragPointerRoot += dragAmount
                                                        hoveredTargetId = targetBoundsInRoot.entries
                                                            .firstOrNull { (_, rect) ->
                                                                rect.inflate(22f).contains(dragPointerRoot)
                                                            }?.key
                                                    },
                                                    onDragEnd = {
                                                        val droppedOn = hoveredTargetId
                                                            ?: targetBoundsInRoot.entries
                                                                .firstOrNull { (_, rect) ->
                                                                    rect.inflate(28f).contains(dragPointerRoot)
                                                                }?.key
                                                        if (droppedOn != null) {
                                                            onAttemptMatch(item.id, droppedOn)
                                                        }
                                                        draggingItem = null
                                                        hoveredTargetId = null
                                                    },
                                                    onDragCancel = {
                                                        draggingItem = null
                                                        hoveredTargetId = null
                                                    },
                                                )
                                            }
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("stage3_right_$idx"),
                            shape = RoundedCornerShape(22.dp),
                            color = when {
                                isMatched -> MintGreenContainer
                                isSelected -> PlayfulBlueContainer
                                else -> Color.White.copy(alpha = 0.96f)
                            },
                            border = BorderStroke(
                                width = if (isSelected || isMatched) 3.dp else 2.dp,
                                color = when {
                                    isMatched -> MintGreen
                                    isSelected -> PlayfulBlue
                                    else -> TangerineOrange.copy(alpha = 0.5f)
                                },
                            ),
                            shadowElevation = if (isMatched) 0.dp else 4.dp,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                GeometricShapeCanvas(
                                    shapeType = item.shapeType,
                                    color = item.color,
                                    sizeFraction = item.sizeFraction,
                                    modifier = Modifier.size(74.dp),
                                )
                                if (!isMatched) {
                                    Icon(
                                        imageVector = Icons.Rounded.DragIndicator,
                                        contentDescription = "اسحب الشكل",
                                        tint = InkMuted.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .size(20.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "تمت المطابقة",
                                        tint = MintGreen,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // LEFT SIDE (Drop Target Slots)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintGreenContainer,
                    ) {
                        Text(
                            text = "ضع الشكل هنا",
                            style = MaterialTheme.typography.labelLarge,
                            color = MintGreen,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        )
                    }

                    round.leftTargets.forEachIndexed { idx, target ->
                        val isMatched = target.shapeType in state.stage3MatchedShapes
                        val isHovered = hoveredTargetId == target.id && !isMatched
                        val awaitingTap = state.stage3SelectedRightId != null && !isMatched

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .onGloballyPositioned { coords ->
                                    targetBoundsInRoot[target.id] = coords.boundsInRoot()
                                }
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(enabled = awaitingTap) {
                                    val selectedId = state.stage3SelectedRightId
                                    if (selectedId != null) {
                                        onAttemptMatch(selectedId, target.id)
                                    }
                                }
                                .testTag("stage3_left_$idx"),
                            shape = RoundedCornerShape(22.dp),
                            color = when {
                                isMatched -> MintGreenContainer
                                isHovered -> PlayfulBlueContainer
                                awaitingTap -> SunnyGoldContainer.copy(alpha = 0.55f)
                                else -> Color.White.copy(alpha = 0.92f)
                            },
                            border = BorderStroke(
                                width = if (isMatched || isHovered || awaitingTap) 3.dp else 2.dp,
                                color = when {
                                    isMatched -> MintGreen
                                    isHovered -> PlayfulBlue
                                    awaitingTap -> SunnyGold
                                    else -> BorderSoft
                                },
                            ),
                            shadowElevation = if (isHovered || isMatched) 6.dp else 2.dp,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                GeometricShapeCanvas(
                                    shapeType = target.shapeType,
                                    color = target.color,
                                    sizeFraction = target.sizeFraction,
                                    modifier = Modifier.size(74.dp),
                                )

                                if (isMatched) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MintGreen),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "مطابقة صحيحة",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SunnyGold,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Floating Dragged Shape Ghost Card
        val activeDrag = draggingItem
        if (activeDrag != null) {
            val ghostSizeDp = 92.dp
            val ghostHalfPx = with(density) { (ghostSizeDp / 2).toPx() }
            val relativeOffset = dragPointerRoot - containerRootOrigin

            Surface(
                modifier = Modifier
                    .zIndex(10f)
                    .offset {
                        IntOffset(
                            x = (relativeOffset.x - ghostHalfPx).roundToInt(),
                            y = (relativeOffset.y - ghostHalfPx).roundToInt(),
                        )
                    }
                    .size(ghostSizeDp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(3.dp, PlayfulBlue),
                shadowElevation = 14.dp,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GeometricShapeCanvas(
                        shapeType = activeDrag.shapeType,
                        color = activeDrag.color,
                        sizeFraction = activeDrag.sizeFraction,
                        modifier = Modifier.size(70.dp),
                    )
                }
            }
        }
    }
}
