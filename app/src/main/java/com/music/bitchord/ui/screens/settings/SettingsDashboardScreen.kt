package com.music.bitchord.ui.screens.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.BuildConfig
import com.music.bitchord.R
import com.music.bitchord.data.AppUpdateChecker
import com.music.bitchord.data.model.Account
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.stats.ListeningStats
import com.music.bitchord.data.stats.ReplayPeriod
import com.music.bitchord.ui.components.thumbnailBorder
import com.music.bitchord.ui.icons.SfIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ContributorAvatars: List<Any> = listOf(
    R.drawable.dev_mahfuz,
    "https://github.com/kushagrasinghx.png",
    "https://github.com/realidkroo.png",
)

/**
 * Settings & Profile Hub landing experience: greeting header, interactive listener ID card,
 * live listening stats, app version/about card, community links, and main settings CTA.
 */
@Composable
fun SettingsDashboardScreen(
    signedIn: Boolean,
    account: Account?,
    updateAvailable: AppUpdateChecker.UpdateInfo?,
    contentPadding: PaddingValues,
    onOpenProfile: () -> Unit,
    onOpenDevelopers: () -> Unit,
    onOpenReplay: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAboutSection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val customName by AppSettings.profileDisplayName.collectAsStateWithLifecycle()
    val customAvatar by AppSettings.profileAvatarUri.collectAsStateWithLifecycle()
    val customBio by AppSettings.profileBio.collectAsStateWithLifecycle()
    val cardNumber by AppSettings.profileCardNumber.collectAsStateWithLifecycle()
    val userDiscord by AppSettings.profileDiscordUrl.collectAsStateWithLifecycle()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val peerRevision by ListeningStats.peerRevision.collectAsStateWithLifecycle()

    var totalListeningMs by remember { mutableLongStateOf(0L) }
    var distinctSongs by remember { mutableStateOf(0) }
    var sinceLabel by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(peerRevision) {
        val summary = ListeningStats.summary(ReplayPeriod.ALL_TIME)
        totalListeningMs = summary.totalMs
        distinctSongs = summary.distinctSongs
        sinceLabel = withContext(Dispatchers.IO) {
            ListeningStats.allMonths().firstOrNull()?.let { ym ->
                ym.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))
            }
        }
    }

    val displayName = customName.ifBlank { account?.name.orEmpty() }
    val avatarModel: Any? = customAvatar.ifBlank { null } ?: account?.thumbnailUrl
    val greetingPrefix = remember {
        when (LocalTime.now().hour) {
            in 5..11 -> R.string.dashboard_greeting_morning
            in 12..16 -> R.string.dashboard_greeting_afternoon
            in 17..21 -> R.string.dashboard_greeting_evening
            else -> R.string.dashboard_greeting_night
        }
    }
    val greetingText = if (displayName.isBlank()) {
        stringResource(greetingPrefix)
    } else {
        "${stringResource(greetingPrefix)}, ${displayName.substringBefore(' ')}"
    }

    var cardExpanded by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsTokens.pageBackground())
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
    ) {
        // Brand mark + collapsible personalized greeting header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 14.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                    ),
                    color = SettingsTokens.mutedText(),
                )
                Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SettingsTokens.cardContainer())
                    .clickable { cardExpanded = !cardExpanded }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Text(
                    text = stringResource(
                        if (cardExpanded) R.string.dashboard_hide_card else R.string.dashboard_show_card,
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = SettingsTokens.mutedText(),
                )
            }
        }

        // Collapsible atmospheric ID card leading to full Profile Screen
        AnimatedVisibility(
            visible = cardExpanded,
            enter = expandVertically(tween(240)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(180)),
        ) {
            Column {
                ListenerIdCard(
                    displayName = displayName.ifBlank { stringResource(R.string.dashboard_listener_fallback) },
                    subtitle = customBio.ifBlank {
                        account?.email?.takeIf { it.isNotBlank() }
                            ?: stringResource(
                                if (signedIn) R.string.youtube_music_account else R.string.dashboard_tap_profile_hint,
                            )
                    },
                    avatarModel = avatarModel,
                    cardNumber = cardNumber,
                    sinceLabel = sinceLabel,
                    signedIn = signedIn,
                    reduceAnimation = reduceAnimation,
                    onClick = onOpenProfile,
                )
                Spacer(Modifier.height(16.dp))
            }
        }

        // Real Listening Statistics Card
        ListeningTimeDashboardCard(
            totalMs = totalListeningMs,
            distinctSongs = distinctSongs,
            reduceAnimation = reduceAnimation,
            onViewStats = onOpenReplay,
        )

        Spacer(Modifier.height(14.dp))

        // App Version & Update / About Card
        VersionDashboardCard(
            updateAvailable = updateAvailable,
            reduceAnimation = reduceAnimation,
            onCardClick = onOpenAboutSection,
            onPillClick = onOpenAboutSection,
        )

        Spacer(Modifier.height(14.dp))

        // Community: Developer & Contributors
        DeveloperCommunityCard(
            reduceAnimation = reduceAnimation,
            onClick = onOpenDevelopers,
        )

        Spacer(Modifier.height(12.dp))

        // Community: Discord, when one is configured.
        val discordTarget = CommunityConfig.DISCORD_SERVER_URL.ifBlank { userDiscord }
        if (discordTarget.isNotBlank()) {
            CommunityActionCard(
                title = stringResource(R.string.dashboard_join_discord),
                subtitle = stringResource(R.string.dashboard_community_subtitle),
                icon = SfIcons.Groups,
                accentColor = Color(0xFF5865F2),
                reduceAnimation = reduceAnimation,
                onClick = { context.openExternalUrl(discordTarget) },
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )

        OpenSettingsEntryCard(
            reduceAnimation = reduceAnimation,
            onClick = onOpenSettings,
        )

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ListenerIdCard(
    displayName: String,
    subtitle: String,
    avatarModel: Any?,
    cardNumber: String,
    sinceLabel: String?,
    signedIn: Boolean,
    reduceAnimation: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val dark = SettingsTokens.isDark()
    val baseColor = if (dark) SettingsTokens.IdCardSurface else MaterialTheme.colorScheme.surfaceVariant
    val dotColor = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.07f)

    Box(
        modifier = Modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.968f)
            .fillMaxWidth()
            .editorialCardSurface(
                shape = RoundedCornerShape(24.dp),
                containerColor = baseColor,
                glassAccent = true,
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        // Dot-grid atmospheric backdrop matching the reference ID card aesthetic
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = 18.dp.toPx()
            val radius = 1.15.dp.toPx()
            var y = step / 2f
            while (y < size.height) {
                var x = step / 2f
                while (x < size.width) {
                    drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (avatarModel != null) {
                    AsyncImage(
                        model = avatarModel,
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .thumbnailBorder(CircleShape),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(SettingsTokens.iconBadgeBackground())
                            .thumbnailBorder(CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = SfIcons.Person,
                            contentDescription = displayName,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (signedIn) Color(0xFF30D158).copy(alpha = 0.18f)
                                    else SettingsTokens.iconBadgeBackground(),
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (signedIn) R.string.dashboard_badge_synced else R.string.dashboard_badge_local,
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (signedIn) Color(0xFF30D158) else SettingsTokens.mutedText(),
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SettingsTokens.mutedText(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = SfIcons.ChevronRight,
                    contentDescription = null,
                    tint = SettingsTokens.mutedText(),
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(SettingsTokens.hairline()),
            )
            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = formatCardNumber(cardNumber),
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = SettingsTokens.mutedText(),
                )
                Text(
                    text = if (sinceLabel != null) {
                        stringResource(R.string.dashboard_listening_since, sinceLabel)
                    } else {
                        stringResource(R.string.dashboard_view_profile)
                    },
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                )
            }
        }
    }
}

@Composable
private fun ListeningTimeDashboardCard(
    totalMs: Long,
    distinctSongs: Int,
    reduceAnimation: Boolean,
    onViewStats: () -> Unit,
) {
    val totalMinutes = (totalMs / 60_000L).coerceAtLeast(0L)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.975f)
            .fillMaxWidth()
            .editorialCardSurface(shape = SettingsTokens.CardShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onViewStats)
            .padding(20.dp),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val scale = ((maxWidth.value / 320f).coerceIn(0.75f, 1.15f)) *
                when {
                    hours >= 1000 -> 0.78f
                    hours >= 100 -> 0.88f
                    else -> 1f
                }
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetricUnit(hours.toString(), stringResource(R.string.dashboard_unit_hours), scale)
                Box(
                    modifier = Modifier
                        .padding(horizontal = (14 * scale).dp)
                        .width(1.dp)
                        .height((32 * scale).dp)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f)),
                )
                MetricUnit(minutes.toString(), stringResource(R.string.dashboard_unit_minutes), scale)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.dashboard_total_listening_time),
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.End,
                    ),
                    color = SettingsTokens.mutedText(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(SettingsTokens.hairline()),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (distinctSongs > 0) {
                    stringResource(R.string.dashboard_view_stats_tracks, distinctSongs)
                } else {
                    stringResource(R.string.dashboard_view_stats)
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                color = SettingsTokens.mutedText(),
            )
            Icon(
                imageVector = SfIcons.ChevronRight,
                contentDescription = null,
                tint = SettingsTokens.mutedText(),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun MetricUnit(value: String, unit: String, scale: Float) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = value,
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = (42f * scale).sp,
                letterSpacing = (-1.8).sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = (18f * scale).sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 2.dp, bottom = (5 * scale).dp),
        )
    }
}

@Composable
private fun VersionDashboardCard(
    updateAvailable: AppUpdateChecker.UpdateInfo?,
    reduceAnimation: Boolean,
    onCardClick: () -> Unit,
    onPillClick: () -> Unit,
) {
    val hasUpdate = updateAvailable != null
    val interaction = remember { MutableInteractionSource() }
    val versionClean = remember { BuildConfig.VERSION_NAME.substringBefore(' ') }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.975f)
            .fillMaxWidth()
            .editorialCardSurface(shape = SettingsTokens.CardShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onCardClick)
            .padding(20.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.dashboard_version_about),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                color = SettingsTokens.mutedText(),
            )
            Text(
                text = versionClean,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    letterSpacing = (-1.6).sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (updateAvailable != null) {
                Text(
                    text = stringResource(R.string.update_available, updateAvailable.version),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SettingsTokens.UpdateGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        VersionActionCapsule(
            hasUpdate = hasUpdate,
            onClick = onPillClick,
        )
    }
}

@Composable
private fun VersionActionCapsule(
    hasUpdate: Boolean,
    onClick: () -> Unit,
) {
    val label = stringResource(
        if (hasUpdate) R.string.dashboard_capsule_update else R.string.dashboard_capsule_about,
    )
    val pop = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(label) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        pop.animateTo(0.88f, tween(90, easing = FastOutSlowInEasing))
        pop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
            .clip(CircleShape)
            .background(
                if (hasUpdate) SettingsTokens.UpdateGreen.copy(alpha = 0.22f)
                else SettingsTokens.iconBadgeBackground(),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                (scaleIn(spring(dampingRatio = 0.5f, stiffness = 420f), initialScale = 0.4f) + fadeIn(tween(150))) togetherWith
                    (scaleOut(tween(120), targetScale = 0.4f) + fadeOut(tween(110))) using
                    SizeTransform(clip = false) { _, _ ->
                        spring(dampingRatio = 0.65f, stiffness = 380f, visibilityThreshold = IntSize.VisibilityThreshold)
                    }
            },
            label = "versionCapsule",
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                color = if (hasUpdate) SettingsTokens.UpdateGreen else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun DeveloperCommunityCard(
    reduceAnimation: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val spread by animateFloatAsState(
        targetValue = if (pressed && !reduceAnimation) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "devStackSpread",
    )
    val face = 30.dp
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.975f)
            .fillMaxWidth()
            .editorialCardSurface(shape = SettingsTokens.CardShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Box(Modifier.size(width = face + face * 0.45f * (ContributorAvatars.size - 1) + 8.dp, height = face)) {
            ContributorAvatars.forEachIndexed { index, avatarModel ->
                AsyncImage(
                    model = avatarModel,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(face)
                        .zIndex((ContributorAvatars.size - index).toFloat())
                        .graphicsLayer {
                            translationX = index * face.toPx() * (0.42f + 0.25f * spread)
                        }
                        .clip(CircleShape)
                        .background(SettingsTokens.iconBadgeBackground())
                        .border(1.5.dp, SettingsTokens.cardContainer(), CircleShape),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.dashboard_meet_developers),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = (-0.3).sp,
            ),
            color = SettingsTokens.mutedText(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = SfIcons.ChevronRight,
            contentDescription = null,
            tint = SettingsTokens.mutedText(),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun CommunityActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    reduceAnimation: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.975f)
            .fillMaxWidth()
            .editorialCardSurface(shape = SettingsTokens.CardShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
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
        Icon(
            imageVector = SfIcons.ChevronRight,
            contentDescription = null,
            tint = SettingsTokens.mutedText(),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun OpenSettingsEntryCard(
    reduceAnimation: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.97f)
            .fillMaxWidth()
            .height(64.dp)
            .editorialCardSurface(shape = SettingsTokens.CardShape, glassAccent = true)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.onBackground,
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SfIcons.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.background,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = stringResource(R.string.dashboard_open_settings),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = SfIcons.ChevronRight,
            contentDescription = null,
            tint = SettingsTokens.mutedText(),
            modifier = Modifier.size(18.dp),
        )
    }
}
