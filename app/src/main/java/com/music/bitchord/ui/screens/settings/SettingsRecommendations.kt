package com.music.bitchord.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.AudioQuality
import com.music.bitchord.data.settings.BitPerfectMode
import com.music.bitchord.playback.AudioOutputStatus
import com.music.bitchord.ui.components.isGlassSupported
import com.music.bitchord.ui.icons.SfIcons
import com.music.bitchord.ui.screens.SettingsCategory

data class SettingsRecommendation(
    val canonicalId: String,
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector,
    val destination: SettingDestination =
        requireNotNull(SettingsInventory.byId(canonicalId)) {
            "Missing canonical setting '$canonicalId' in SettingsInventory"
        }.destination,
)

/** Computes up to three real contextual setting shortcuts from live settings and hardware state. */
@Composable
fun rememberSettingsRecommendations(
    signedIn: Boolean,
): List<SettingsRecommendation> {
    val eqEnabled by AppSettings.equalizerEnabled.collectAsStateWithLifecycle()
    val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val bitPerfect by AppSettings.bitPerfectMode.collectAsStateWithLifecycle()
    val smartFade by AppSettings.smartFadeEnabled.collectAsStateWithLifecycle()
    val animatedCanvas by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
    val lastfmEnabled by AppSettings.lastfmEnabled.collectAsStateWithLifecycle()
    val outputStatus by AudioOutputStatus.current.collectAsStateWithLifecycle()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val glassSupported = remember { isGlassSupported() }

    return remember(
        eqEnabled,
        wifiQuality,
        bitPerfect,
        smartFade,
        animatedCanvas,
        liquidGlass,
        lastfmEnabled,
        outputStatus.isUsb,
        signedIn,
        reduceAnimation,
        glassSupported,
    ) {
        buildList {
            if (outputStatus.isUsb && bitPerfect == BitPerfectMode.OFF && Build.VERSION.SDK_INT >= 27) {
                add(
                    SettingsRecommendation(
                        canonicalId = "bit_perfect_mode",
                        titleRes = R.string.rec_usb_dac_title,
                        subtitleRes = R.string.rec_usb_dac_subtitle,
                        icon = SfIcons.Usb,
                    ),
                )
            }
            if (!eqEnabled) {
                add(
                    SettingsRecommendation(
                        canonicalId = "equalizer_dsp",
                        titleRes = R.string.rec_audio_lab_title,
                        subtitleRes = R.string.rec_audio_lab_subtitle,
                        icon = SfIcons.GraphicEq,
                    ),
                )
            }
            if (wifiQuality != AudioQuality.LOSSLESS) {
                add(
                    SettingsRecommendation(
                        canonicalId = "audio_quality_wifi",
                        titleRes = R.string.rec_playback_quality_title,
                        subtitleRes = R.string.rec_playback_quality_subtitle,
                        icon = SfIcons.PlayCircle,
                    ),
                )
            }
            if (!animatedCanvas) {
                add(
                    SettingsRecommendation(
                        canonicalId = "animated_canvas",
                        titleRes = R.string.rec_now_playing_title,
                        subtitleRes = R.string.rec_now_playing_subtitle,
                        icon = SfIcons.MusicNote,
                    ),
                )
            }
            if (glassSupported && !liquidGlass) {
                add(
                    SettingsRecommendation(
                        canonicalId = "liquid_glass",
                        titleRes = R.string.rec_customization_title,
                        subtitleRes = R.string.rec_customization_subtitle,
                        icon = SfIcons.Appearance,
                    ),
                )
            }
            if (!signedIn || !lastfmEnabled) {
                add(
                    SettingsRecommendation(
                        canonicalId = "account_scrobbling",
                        titleRes = R.string.rec_integrations_title,
                        subtitleRes = R.string.rec_integrations_subtitle,
                        icon = SfIcons.Groups,
                    ),
                )
            }
            if (isEmpty()) {
                add(
                    SettingsRecommendation(
                        canonicalId = "equalizer_dsp",
                        titleRes = R.string.settings_cat_audio_lab,
                        subtitleRes = R.string.rec_audio_lab_subtitle,
                        icon = SfIcons.GraphicEq,
                    ),
                )
                add(
                    SettingsRecommendation(
                        canonicalId = "animated_canvas",
                        titleRes = R.string.settings_cat_now_playing,
                        subtitleRes = R.string.rec_now_playing_subtitle,
                        icon = SfIcons.MusicNote,
                    ),
                )
            }
        }.take(3)
    }
}

@Composable
fun RecommendedSettingsSection(
    recommendations: List<SettingsRecommendation>,
    reduceAnimation: Boolean,
    onSelect: (SettingDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (recommendations.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .editorialCardSurface(shape = SettingsTokens.CardShape)
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.recommended_for_you),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = (-0.2).sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recommendations.forEach { rec ->
                val interaction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .pressBounce(interaction, reduceAnimation, pressedScale = 0.98f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SettingsTokens.elevatedContainer())
                        .clickable(interactionSource = interaction, indication = null) {
                            onSelect(rec.destination)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SettingsTokens.iconBadgeBackground()),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = rec.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(rec.titleRes),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(rec.subtitleRes),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = SettingsTokens.mutedText(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = SfIcons.ChevronRight,
                        contentDescription = null,
                        tint = SettingsTokens.mutedText().copy(alpha = 0.75f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    reduceAnimation: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.975f)
            .fillMaxWidth()
            .editorialCardSurface(shape = SettingsTokens.CardShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SettingsTokens.iconBadgeBackground()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    letterSpacing = (-0.2).sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = SettingsTokens.mutedText(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = SfIcons.ChevronRight,
            contentDescription = null,
            tint = SettingsTokens.mutedText().copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
        )
    }
}
