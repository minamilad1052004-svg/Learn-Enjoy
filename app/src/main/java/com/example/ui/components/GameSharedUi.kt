package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FeedbackState
import com.example.model.GameStage
import com.example.model.SavedGameProgress
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedContainer
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.PlayfulBlueDark
import com.example.ui.theme.ShapeColorPalette
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldContainer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CartoonWorldBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize().background(SkyCream)) {
        Image(
            painter = painterResource(id = R.drawable.img_world_background_1796491931329),
            contentDescription = stringResource(R.string.world_background_cd),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.42f,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SkyCream.copy(alpha = 0.55f),
                            SkyCream.copy(alpha = 0.72f),
                            SkyCream.copy(alpha = 0.35f),
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun MascotSpeechCard(
    message: String,
    feedback: FeedbackState,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mascotFloat")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatY",
    )

    val bubbleBg = when (feedback) {
        is FeedbackState.Success -> MintGreenContainer
        is FeedbackState.TryAgain -> CoralRedContainer
        FeedbackState.Idle -> Color.White
    }
    val bubbleBorder = when (feedback) {
        is FeedbackState.Success -> MintGreen
        is FeedbackState.TryAgain -> CoralRed
        FeedbackState.Idle -> PlayfulBlue.copy(alpha = 0.25f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mascot_speech_card"),
        shape = RoundedCornerShape(24.dp),
        color = bubbleBg,
        border = BorderStroke(2.dp, bubbleBorder),
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .offset(y = floatY.dp)
                    .clip(CircleShape)
                    .background(SkyCream)
                    .border(2.5.dp, SunnyGold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_happy_1796491925185),
                    contentDescription = stringResource(R.string.mascot_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = InkDark,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun Playful3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PlayfulBlue,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "btnScale",
    )

    val actualBg = if (enabled) containerColor else BorderSoft
    val bottomLip = if (enabled) lerp(containerColor, Color.Black, 0.24f) else Color(0xFFCBD5E1)
    val actualContent = if (enabled) contentColor else InkMuted

    Box(
        modifier = modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(bottomLip)
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(actualBg)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = actualContent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = actualContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StatBadgePill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = BorderStroke(1.5.dp, iconTint.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
            )
        }
    }
}

@Composable
fun AnimatedGameProgressBar(
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 220f),
        label = "progressAnim",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .border(1.5.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(50))
            .padding(2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress.coerceAtLeast(0.04f))
                .fillMaxSize()
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accentColor, lerp(accentColor, SunnyGold, 0.35f))
                    )
                )
        )
    }
}

@Composable
fun GameStageHeader(
    stage: GameStage,
    progress: SavedGameProgress,
    stageProgressFraction: Float,
    onBackClick: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, stage.accentColor.copy(alpha = 0.28f)),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = stage.accentColor.copy(alpha = 0.14f),
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("back_to_map_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_button_cd),
                            tint = stage.accentColor,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "المرحلة ${stage.number}: ${stage.arabicTitle}",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = SunnyGoldContainer,
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("stage_mute_button"),
                    ) {
                        Icon(
                            imageVector = if (progress.isMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = stringResource(R.string.sound_toggle_cd),
                            tint = if (progress.isMuted) CoralRed else PlayfulBlueDark,
                        )
                    }
                }
            }

            // Stats Strip: Stars, Correct Answers, Wrong Attempts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatBadgePill(
                    icon = Icons.Rounded.Star,
                    iconTint = SunnyGold,
                    value = "${progress.totalStars}",
                    backgroundColor = SunnyGoldContainer,
                    modifier = Modifier.testTag("hud_stars_count"),
                )
                StatBadgePill(
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = MintGreen,
                    value = "✓ ${progress.correctAnswers}",
                    backgroundColor = MintGreenContainer,
                    modifier = Modifier.testTag("hud_correct_count"),
                )
                StatBadgePill(
                    icon = Icons.Rounded.Close,
                    iconTint = CoralRed,
                    value = "✕ ${progress.wrongAnswers}",
                    backgroundColor = CoralRedContainer,
                    modifier = Modifier.testTag("hud_wrong_count"),
                )
            }

            AnimatedGameProgressBar(
                progress = stageProgressFraction,
                accentColor = stage.accentColor,
                modifier = Modifier.testTag("stage_progress_bar"),
            )
        }
    }
}

@Composable
fun StageActionFooter(
    canAdvance: Boolean,
    isLastQuestion: Boolean,
    onRepeatClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.95f),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, BorderSoft),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Playful3DButton(
                text = stringResource(R.string.btn_repeat_question),
                onClick = onRepeatClick,
                containerColor = SunnyGold,
                contentColor = InkDark,
                icon = Icons.Rounded.Refresh,
                modifier = Modifier
                    .weight(0.9f)
                    .testTag("repeat_question_button"),
            )

            Playful3DButton(
                text = if (isLastQuestion) {
                    stringResource(R.string.btn_finish_stage)
                } else {
                    stringResource(R.string.btn_next_question)
                },
                onClick = onNextClick,
                containerColor = MintGreen,
                contentColor = Color.White,
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                enabled = canAdvance,
                modifier = Modifier
                    .weight(1.1f)
                    .testTag("next_question_button"),
            )
        }
    }
}

private data class ConfettiParticle(
    val startXFraction: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val drift: Float,
    val isStar: Boolean,
)

@Composable
fun CelebrationConfettiOverlay(
    feedback: FeedbackState,
    modifier: Modifier = Modifier,
) {
    val eventId = (feedback as? FeedbackState.Success)?.eventId
    val anim = remember { Animatable(1f) }
    val particles = remember(eventId) {
        val rng = Random(eventId ?: 1L)
        List(32) {
            ConfettiParticle(
                startXFraction = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.7f,
                radius = 7f + rng.nextFloat() * 10f,
                color = ShapeColorPalette[rng.nextInt(ShapeColorPalette.size)],
                drift = (rng.nextFloat() - 0.5f) * 140f,
                isStar = rng.nextBoolean(),
            )
        }
    }

    LaunchedEffect(eventId) {
        if (eventId != null) {
            anim.snapTo(0f)
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1250, easing = LinearEasing),
            )
        }
    }

    AnimatedVisibility(
        visible = eventId != null && anim.value < 0.99f,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(240)),
        modifier = modifier.fillMaxSize(),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = anim.value
            val alpha = (1f - t).coerceIn(0f, 1f)
            particles.forEach { p ->
                val x = size.width * p.startXFraction + sin(t * PI * 3.0).toFloat() * p.drift * 0.25f + p.drift * t
                val y = -30f + t * size.height * 0.85f * p.speed
                if (p.isStar) {
                    val starColor = p.color.copy(alpha = alpha)
                    drawCircle(color = starColor, radius = p.radius * 0.85f, center = Offset(x, y))
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.7f),
                        radius = p.radius * 0.35f,
                        center = Offset(x, y),
                    )
                } else {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.radius * (0.8f + 0.2f * cos(t * 8f)),
                        center = Offset(x, y),
                    )
                }
            }
        }
    }
}
