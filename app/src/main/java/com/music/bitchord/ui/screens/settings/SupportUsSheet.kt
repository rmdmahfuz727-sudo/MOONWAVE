package com.music.bitchord.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import com.music.bitchord.ui.icons.SfIcons

/** Controls voluntary, non-intrusive Support Us prompt scheduling. */
object SupportPromptScheduler {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun shouldShowReminder(
        enabled: Boolean,
        dismissed: Boolean,
        lastShownMs: Long,
        intervalDays: Int,
        nowMs: Long,
        isPlaying: Boolean,
        playerExpanded: Boolean,
    ): Boolean {
        if (!enabled || dismissed || isPlaying || playerExpanded) return false
        if (lastShownMs <= 0L) return true
        val elapsedMs = nowMs - lastShownMs
        return elapsedMs >= intervalDays.coerceAtLeast(3) * DAY_MS
    }
}

@Composable
fun SupportUsReminderHost(
    isPlaying: Boolean,
    playerExpanded: Boolean,
) {
    val enabled by AppSettings.supportPromptEnabled.collectAsStateWithLifecycle()
    val dismissed by AppSettings.supportPromptDismissed.collectAsStateWithLifecycle()
    val lastShownMs by AppSettings.supportPromptLastShownMs.collectAsStateWithLifecycle()
    val intervalDays by AppSettings.supportPromptIntervalDays.collectAsStateWithLifecycle()
    var showReminder by remember { mutableStateOf(false) }

    LaunchedEffect(enabled, dismissed, lastShownMs, intervalDays, isPlaying, playerExpanded) {
        if (!showReminder && SupportPromptScheduler.shouldShowReminder(
                enabled = enabled,
                dismissed = dismissed,
                lastShownMs = lastShownMs,
                intervalDays = intervalDays,
                nowMs = System.currentTimeMillis(),
                isPlaying = isPlaying,
                playerExpanded = playerExpanded,
            )
        ) {
            AppSettings.markSupportPromptShown()
            showReminder = true
        }
    }

    if (showReminder) {
        SupportUsModalSheet(onDismiss = { showReminder = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportUsModalSheet(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    fun openSafeUrl(url: String) {
        if (url.isBlank()) {
            Toast.makeText(context, context.getString(R.string.support_link_unavailable), Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            context.openExternalUrl(url)
        }.onFailure {
            Toast.makeText(context, context.getString(R.string.support_link_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SettingsTokens.pageBackground(),
        contentColor = MaterialTheme.colorScheme.onBackground,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = SettingsTokens.hairline()) },
        shape = shape,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = bottomInset + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .padding(top = 10.dp)
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(0.5.dp, SettingsTokens.hairline(), RoundedCornerShape(22.dp)),
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.support_moonwave_heading),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.6).sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.support_moonwave_body),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                color = SettingsTokens.mutedText(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (CommunityConfig.KOFI_URL.isNotBlank()) {
                    SupportSheetActionButton(
                        label = stringResource(R.string.support_on_kofi),
                        icon = Icons.Rounded.Coffee,
                        style = SupportButtonStyle.Primary,
                        onClick = {
                            haptics.play(Haptic.Select)
                            AppSettings.markSupportPromptShown()
                            openSafeUrl(CommunityConfig.KOFI_URL)
                            onDismiss()
                        },
                    )
                }
                if (CommunityConfig.DONATION_URL.isNotBlank()) {
                    SupportSheetActionButton(
                        label = stringResource(R.string.profile_donate_button),
                        icon = SfIcons.HeartFill,
                        style = SupportButtonStyle.Primary,
                        onClick = {
                            haptics.play(Haptic.Select)
                            AppSettings.markSupportPromptShown()
                            openSafeUrl(CommunityConfig.DONATION_URL)
                            onDismiss()
                        },
                    )
                }
                SupportSheetActionButton(
                    label = stringResource(R.string.star_on_github),
                    icon = Icons.Rounded.Star,
                    style = SupportButtonStyle.Secondary,
                    onClick = {
                        haptics.play(Haptic.Select)
                        AppSettings.markSupportPromptShown()
                        openSafeUrl(CommunityConfig.MOONWAVE_GITHUB_URL)
                        onDismiss()
                    },
                )
                Spacer(Modifier.height(2.dp))
                SupportSheetActionButton(
                    label = stringResource(R.string.no_thanks),
                    icon = null,
                    style = SupportButtonStyle.Dismiss,
                    onClick = {
                        haptics.play(Haptic.Tap)
                        AppSettings.markSupportPromptShown()
                        AppSettings.setSupportPromptDismissed(true)
                        onDismiss()
                    },
                )
            }
        }
    }
}

private enum class SupportButtonStyle { Primary, Secondary, Dismiss }

@Composable
private fun SupportSheetActionButton(
    label: String,
    icon: ImageVector?,
    style: SupportButtonStyle,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val background = when (style) {
        SupportButtonStyle.Primary -> MaterialTheme.colorScheme.onBackground
        SupportButtonStyle.Secondary -> SettingsTokens.elevatedContainer()
        SupportButtonStyle.Dismiss -> Color.Transparent
    }
    val foreground = when (style) {
        SupportButtonStyle.Primary -> MaterialTheme.colorScheme.background
        SupportButtonStyle.Secondary -> MaterialTheme.colorScheme.onBackground
        SupportButtonStyle.Dismiss -> SettingsTokens.mutedText()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (style == SupportButtonStyle.Dismiss) 48.dp else 56.dp)
            .clip(shape)
            .background(background)
            .then(
                if (style == SupportButtonStyle.Secondary) {
                    Modifier.border(0.5.dp, SettingsTokens.hairline(), shape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = foreground,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (style == SupportButtonStyle.Primary) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = foreground,
        )
    }
}
