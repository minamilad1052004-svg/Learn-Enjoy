package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.StageCompletionReward
import com.example.ui.theme.CoralRed
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldContainer
import com.example.ui.theme.SunnyGoldDark

@Composable
fun StageMedalCelebrationDialog(
    reward: StageCompletionReward,
    totalStars: Int,
    onContinue: () -> Unit,
    onGoHome: () -> Unit,
) {
    Dialog(onDismissRequest = onGoHome) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stage_medal_dialog"),
            shape = RoundedCornerShape(30.dp),
            color = SkyCream,
            border = BorderStroke(3.dp, SunnyGold),
            shadowElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(SunnyGoldContainer)
                        .border(3.dp, SunnyGold, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (reward.isFinalStage) {
                            Icons.Rounded.EmojiEvents
                        } else {
                            Icons.Rounded.WorkspacePremium
                        },
                        contentDescription = reward.medalTitle,
                        tint = SunnyGoldDark,
                        modifier = Modifier.size(52.dp),
                    )
                }

                Text(
                    text = "أحسنت يا بطل! 🎉",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PlayfulBlue,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "أنهيت المرحلة ${reward.completedStage.number}: ${reward.completedStage.arabicTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDark,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SunnyGoldContainer,
                    border = BorderStroke(1.5.dp, SunnyGold),
                ) {
                    Text(
                        text = "🏅 ${reward.medalTitle}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SunnyGoldDark,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("medal_dialog_title"),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = SunnyGold,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "مجموع نجومك الآن: $totalStars",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkMuted,
                    )
                }

                Playful3DButton(
                    text = if (reward.isFinalStage) {
                        stringResource(R.string.btn_view_certificate)
                    } else {
                        stringResource(R.string.btn_continue_next_stage)
                    },
                    onClick = onContinue,
                    containerColor = MintGreen,
                    icon = if (reward.isFinalStage) {
                        Icons.Rounded.EmojiEvents
                    } else {
                        Icons.AutoMirrored.Rounded.ArrowForward
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medal_continue_button"),
                )

                Playful3DButton(
                    text = stringResource(R.string.btn_back_to_map),
                    onClick = onGoHome,
                    containerColor = PlayfulBlue,
                    icon = Icons.Rounded.Home,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medal_home_button"),
                )
            }
        }
    }
}

@Composable
fun RestartConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SkyCream,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(R.string.restart_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                color = InkDark,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.restart_dialog_message),
                style = MaterialTheme.typography.bodyLarge,
                color = InkMuted,
            )
        },
        confirmButton = {
            Playful3DButton(
                text = stringResource(R.string.btn_confirm_restart),
                onClick = onConfirm,
                containerColor = CoralRed,
                contentColor = Color.White,
                modifier = Modifier.testTag("confirm_restart_button"),
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_restart_button"),
            ) {
                Text(
                    text = stringResource(R.string.btn_cancel),
                    style = MaterialTheme.typography.titleSmall,
                    color = PlayfulBlue,
                )
            }
        },
    )
}
