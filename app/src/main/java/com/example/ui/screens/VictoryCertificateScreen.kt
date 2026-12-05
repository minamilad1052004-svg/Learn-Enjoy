package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GameStage
import com.example.model.SavedGameProgress
import com.example.ui.components.Playful3DButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.PlayfulBlueContainer
import com.example.ui.theme.PlayfulBlueDark
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldContainer
import com.example.ui.theme.SunnyGoldDark

@Composable
fun VictoryCertificateScreen(
    progress: SavedGameProgress,
    onChildNameChange: (String) -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBackHome() }

    val childDisplayName = progress.childName.ifBlank { stringResource(R.string.default_child_name) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Golden Virtual Achievement Certificate Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .testTag("victory_certificate_card"),
            shape = RoundedCornerShape(32.dp),
            color = Color.White,
            border = BorderStroke(
                width = 4.dp,
                brush = Brush.linearGradient(
                    colors = listOf(SunnyGold, PlayfulBlue, MintGreen, SunnyGold)
                ),
            ),
            shadowElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SkyCream, Color.White, SunnyGoldContainer.copy(alpha = 0.25f))
                        )
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header Ribbon
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyGold,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = InkDark,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.certificate_header),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                    }
                }

                // Generated Champion Trophy Medal Artwork
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .clip(CircleShape)
                        .background(SkyCream)
                        .border(4.dp, SunnyGold, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_champion_badge_1796491930211),
                        contentDescription = stringResource(R.string.champion_badge_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Text(
                    text = stringResource(R.string.certificate_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SunnyGoldDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("certificate_medal_title"),
                )

                Text(
                    text = stringResource(R.string.certificate_awarded_to),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )

                // Child Name Showcase
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PlayfulBlueContainer.copy(alpha = 0.65f),
                    border = BorderStroke(2.dp, PlayfulBlue),
                ) {
                    Text(
                        text = childDisplayName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = PlayfulBlueDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 28.dp, vertical = 8.dp)
                            .testTag("certificate_child_name"),
                    )
                }

                // Optional inline name customization right on the certificate
                OutlinedTextField(
                    value = progress.childName,
                    onValueChange = onChildNameChange,
                    label = { Text("اكتب اسمك على الشهادة (اختياري)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SunnyGoldDark,
                        unfocusedBorderColor = BorderSoft,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("certificate_name_input"),
                )

                Text(
                    text = stringResource(R.string.certificate_body),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = InkDark,
                    textAlign = TextAlign.Center,
                )

                // 3 Key Achievement Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CertificateStatTile(
                        title = stringResource(R.string.stat_total_stars),
                        value = "${progress.totalStars}",
                        icon = Icons.Rounded.Star,
                        accent = SunnyGold,
                        bg = SunnyGoldContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("certificate_stars_stat"),
                    )
                    CertificateStatTile(
                        title = stringResource(R.string.stat_correct_count),
                        value = "${progress.correctAnswers}",
                        icon = Icons.Rounded.CheckCircle,
                        accent = MintGreen,
                        bg = MintGreenContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("certificate_correct_stat"),
                    )
                    CertificateStatTile(
                        title = stringResource(R.string.stat_completion_rate),
                        value = "${progress.completionPercentage}%",
                        icon = Icons.Rounded.WorkspacePremium,
                        accent = BerryPurple,
                        bg = BerryPurple.copy(alpha = 0.14f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("certificate_completion_stat"),
                    )
                }

                // All 5 Earned Stage Medals Summary
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, BorderSoft),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "الميداليات التي حصلت عليها:",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                        )
                        GameStage.entries.forEach { stage ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = SunnyGold,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "${stage.medalTitle} (${stage.arabicTitle})",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = InkDark,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons: Play Again & Return to Map
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Playful3DButton(
                text = stringResource(R.string.btn_play_again),
                onClick = onPlayAgain,
                containerColor = MintGreen,
                contentColor = Color.White,
                icon = Icons.Rounded.Replay,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_again_button"),
            )

            Playful3DButton(
                text = stringResource(R.string.btn_back_to_map),
                onClick = onBackHome,
                containerColor = PlayfulBlue,
                contentColor = Color.White,
                icon = Icons.Rounded.Home,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("certificate_back_home_button"),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun CertificateStatTile(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(26.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = InkDark,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
