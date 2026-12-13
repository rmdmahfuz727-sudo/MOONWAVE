package com.music.bitchord.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.music.bitchord.ui.components.LocalLiquidGlassEnabled
import com.music.bitchord.ui.components.isGlassSupported
import com.music.bitchord.ui.components.lightweightLiquidGlass
import java.io.File
import java.io.FileOutputStream

/** Configurable community and contributor destinations for MOONWAVE. */
object CommunityConfig {
    const val MOONWAVE_GITHUB_URL = "https://github.com/rmdmahfuz727-sudo/MOONWAVE"
    const val MOONWAVE_ISSUES_URL = "https://github.com/rmdmahfuz727-sudo/MOONWAVE/issues"
    const val BITCHORD_GITHUB_URL = "https://github.com/kushagrasinghx/BitChord"
    const val MOCHY_GITHUB_URL = "https://github.com/realidkroo/mochy-music"

    /** Optional community Discord invite URL; hidden unless configured. */
    const val DISCORD_SERVER_URL = ""

    /** Optional project Ko-fi URL; hidden unless configured. */
    const val KOFI_URL = ""

    /** Optional project donation URL; hidden unless configured. */
    const val DONATION_URL = ""
}

data class ContributorProfile(
    val name: String,
    val handle: String,
    val roleRes: Int,
    val bioRes: Int,
    val avatarModel: Any,
    val repoUrl: String,
    val extras: List<Pair<String, String>> = emptyList(),
)

/** Theme-adaptive surface tokens matching deep black editorial cards on dark mode. */
object SettingsTokens {
    val DarkBackground = Color.Black
    val DarkCard = Color(0xFF1C1C1E)
    val DarkElevated = Color(0xFF28282C)
    val DarkIconBadge = Color(0xFF333338)
    val DarkMutedText = Color(0xFF8E8E93)
    val DarkSubtleDivider = Color.White.copy(alpha = 0.12f)
    val UpdateGreen = Color(0xFF88FF76)
    val IdCardSurface = Color(0xFF1A1A1D)
    val IdCardDot = Color.White.copy(alpha = 0.08f)

    val CardRadius = 22.dp
    val PillRadius = 16.dp
    val CardShape = RoundedCornerShape(CardRadius)
    val PillShape = RoundedCornerShape(PillRadius)

    @Composable
    fun isDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

    @Composable
    fun pageBackground(): Color = if (isDark()) DarkBackground else MaterialTheme.colorScheme.background

    @Composable
    fun cardContainer(): Color = if (isDark()) DarkCard else MaterialTheme.colorScheme.surfaceVariant

    @Composable
    fun elevatedContainer(): Color = if (isDark()) DarkElevated else MaterialTheme.colorScheme.surface

    @Composable
    fun iconBadgeBackground(): Color =
        if (isDark()) DarkIconBadge else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    @Composable
    fun mutedText(): Color = if (isDark()) DarkMutedText else MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    fun hairline(): Color =
        if (isDark()) DarkSubtleDivider else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
}

/** Applies subtle press-bounce feedback when motion is enabled. */
fun Modifier.pressBounce(
    interactionSource: InteractionSource,
    reduceAnimation: Boolean,
    pressedScale: Float = 0.97f,
): Modifier = composed {
    if (reduceAnimation) return@composed this
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "pressBounce",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Clips and styles a settings card with optional subtle Liquid Glass rim when active. */
@Composable
fun Modifier.editorialCardSurface(
    shape: CornerBasedShape = SettingsTokens.CardShape,
    containerColor: Color = SettingsTokens.cardContainer(),
    glassAccent: Boolean = false,
): Modifier {
    val useGlass = glassAccent && LocalLiquidGlassEnabled.current && isGlassSupported()
    val dark = SettingsTokens.isDark()
    return this
        .clip(shape)
        .then(
            if (useGlass) {
                Modifier.lightweightLiquidGlass(
                    shape = shape,
                    fallbackColor = containerColor,
                )
            } else {
                Modifier
                    .background(containerColor)
                    .border(
                        width = 0.5.dp,
                        color = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
                        shape = shape,
                    )
            },
        )
}

/** Opens only validated http/https external URLs. */
fun Context.openExternalUrl(rawUrl: String): Boolean {
    val clean = rawUrl.trim()
    if (clean.isBlank()) return false
    val normalized = if ("://" in clean) clean else "https://$clean"
    val parsed = runCatching { Uri.parse(normalized) }.getOrNull() ?: return false
    val scheme = parsed.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return false
    if (parsed.host.isNullOrBlank()) return false
    return runCatching {
        startActivity(Intent(Intent.ACTION_VIEW, parsed).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)
}

/** Copies a user-selected image into app-private storage so avatar art persists safely across restarts. */
fun saveProfileAvatarCopy(context: Context, sourceUri: Uri): String? {
    return runCatching {
        val dir = File(context.filesDir, "profile").apply { mkdirs() }
        dir.listFiles()?.forEach { old -> old.delete() }
        val target = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        Uri.fromFile(target).toString()
    }.getOrNull()
}

fun formatCardNumber(raw: String): String =
    raw.filter { it.isDigit() }.chunked(4).joinToString(" ").ifBlank { raw }
