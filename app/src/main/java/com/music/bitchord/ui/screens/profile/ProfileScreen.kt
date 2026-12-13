package com.music.bitchord.ui.screens.profile

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.R
import com.music.bitchord.data.model.Account
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.ui.components.thumbnailBorder
import com.music.bitchord.ui.icons.SfIcons
import com.music.bitchord.ui.screens.settings.CommunityConfig
import com.music.bitchord.ui.screens.settings.ContributorProfile
import com.music.bitchord.ui.screens.settings.SettingsTokens
import com.music.bitchord.ui.screens.settings.editorialCardSurface
import com.music.bitchord.ui.screens.settings.openExternalUrl
import com.music.bitchord.ui.screens.settings.pressBounce
import com.music.bitchord.ui.screens.settings.saveProfileAvatarCopy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AvatarSize = 88.dp
private val ContentSideInset = 24.dp
private val RevealEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private data class ProfileSocialLink(
    val label: String,
    val valueHint: String,
    val url: String,
    val icon: ImageVector? = null,
    val drawableRes: Int? = null,
)

private val ContributorsCatalog = listOf(
    ContributorProfile(
        name = "Kushagra Singh",
        handle = "@kushagrasinghx",
        roleRes = R.string.contributor_role_upstream,
        bioRes = R.string.about_credits_bitchord_subtitle,
        avatarModel = "https://github.com/kushagrasinghx.png",
        repoUrl = CommunityConfig.BITCHORD_GITHUB_URL,
    ),
    ContributorProfile(
        name = "idkroo",
        handle = "@realidkroo",
        roleRes = R.string.contributor_role_design,
        bioRes = R.string.about_credits_mochy_subtitle,
        avatarModel = "https://github.com/realidkroo.png",
        repoUrl = CommunityConfig.MOCHY_GITHUB_URL,
    ),
)

private val OpenSourceLibraries = listOf(
    "BitChord" to "Upstream core, audio engine & playback architecture",
    "Mochy Music" to "Home screen & collection UI design and assets",
    "NewPipe Extractor" to "Stream extraction & metadata parsing",
    "Gramophone" to "Lyrics parser & playback foundations",
    "AndroidX Media3" to "ExoPlayer & media session framework",
    "LRCLIB" to "Synced lyrics database",
    "Jaudiotagger" to "Audio tag reading & metadata",
    "Android Liquid Glass" to "Refraction & glass surface shaders",
    "FFmpeg · libusb · Oboe" to "USB DAC & native audio DSP stack",
)

/**
 * Editorial Profile screen with dynamic blurred artwork backdrop, gradient fade,
 * circular avatar, profile information, configured donation & social links,
 * and contributor profile pager mode.
 */
@Composable
fun ProfileScreen(
    developerSpace: Boolean,
    initialDeveloperIndex: Int,
    signedIn: Boolean,
    account: Account?,
    bottomPadding: PaddingValues,
    onSignIn: () -> Unit,
    onSwitchChannel: () -> Unit,
    onOpenAccountScrobbling: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (developerSpace) {
        MeetDevelopersContent(
            bottomPadding = bottomPadding,
            modifier = modifier,
        )
    } else {
        UserProfileContent(
            signedIn = signedIn,
            account = account,
            bottomPadding = bottomPadding,
            onSignIn = onSignIn,
            onSwitchChannel = onSwitchChannel,
            onOpenAccountScrobbling = onOpenAccountScrobbling,
            modifier = modifier,
        )
    }
}

@Composable
private fun UserProfileContent(
    signedIn: Boolean,
    account: Account?,
    bottomPadding: PaddingValues,
    onSignIn: () -> Unit,
    onSwitchChannel: () -> Unit,
    onOpenAccountScrobbling: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val customName by AppSettings.profileDisplayName.collectAsStateWithLifecycle()
    val customBio by AppSettings.profileBio.collectAsStateWithLifecycle()
    val customAvatar by AppSettings.profileAvatarUri.collectAsStateWithLifecycle()
    val customDonation by AppSettings.profileDonationUrl.collectAsStateWithLifecycle()
    val customInstagram by AppSettings.profileInstagramUrl.collectAsStateWithLifecycle()
    val customDiscord by AppSettings.profileDiscordUrl.collectAsStateWithLifecycle()
    val customThreads by AppSettings.profileThreadsUrl.collectAsStateWithLifecycle()
    val customWebsite by AppSettings.profileWebsiteUrl.collectAsStateWithLifecycle()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { picked ->
        if (picked != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) { saveProfileAvatarCopy(context, picked) }
                if (saved != null) AppSettings.setProfileAvatarUri(saved)
            }
        }
    }

    val effectiveName = customName.ifBlank {
        account?.name?.takeIf { it.isNotBlank() } ?: stringResource(R.string.dashboard_listener_fallback)
    }
    val effectiveAvatar: Any? = customAvatar.ifBlank { null } ?: account?.thumbnailUrl
    val effectiveDonation = customDonation.ifBlank { CommunityConfig.DONATION_URL }
    val effectiveSocials = remember(
        customInstagram,
        customDiscord,
        customThreads,
        customWebsite,
    ) {
        buildList {
            if (customInstagram.isNotBlank()) {
                add(ProfileSocialLink("Instagram", customInstagram, customInstagram, drawableRes = R.drawable.ic_instagram))
            }
            val discord = customDiscord.ifBlank { CommunityConfig.DISCORD_SERVER_URL }
            if (discord.isNotBlank()) {
                add(ProfileSocialLink("Discord", discord, discord, icon = SfIcons.Groups))
            }
            if (customThreads.isNotBlank()) {
                add(ProfileSocialLink("Threads", customThreads, customThreads, icon = SfIcons.Share))
            }
            if (customWebsite.isNotBlank()) {
                add(ProfileSocialLink("Website / GitHub", customWebsite, customWebsite, icon = SfIcons.Language))
            }
        }
    }

    val reveal = remember { Animatable(if (reduceAnimation) 1f else 0f) }
    LaunchedEffect(reduceAnimation) {
        if (!reduceAnimation && reveal.value < 1f) {
            reveal.animateTo(1f, tween(780, easing = RevealEasing))
        } else {
            reveal.snapTo(1f)
        }
    }

    fun Modifier.riseStep(step: Int): Modifier = graphicsLayer {
        if (reduceAnimation) return@graphicsLayer
        val p = ((reveal.value - step * 0.09f) / 0.58f).coerceIn(0f, 1f)
        alpha = p
        translationY = (1f - p) * 22.dp.toPx()
    }

    val scrollState = rememberScrollState()
    val topStatusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bannerHeight = topStatusBar + 148.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsTokens.pageBackground())
            .verticalScroll(scrollState),
    ) {
        ProfileBannerHeader(
            avatarModel = effectiveAvatar,
            displayName = effectiveName,
            scrollValue = scrollState.value,
            bannerHeight = bannerHeight,
            reduceDynamicBlur = reduceDynamicBlur,
            editableAvatar = true,
            onAvatarClick = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSideInset),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .riseStep(0),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = effectiveName,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            letterSpacing = (-1.1).sp,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val emailOrHandle = account?.email?.takeIf { signedIn && it.isNotBlank() }
                    if (emailOrHandle != null) {
                        Text(
                            text = emailOrHandle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SettingsTokens.mutedText(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SettingsTokens.cardContainer())
                        .clickable { showEditDialog = true }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = SfIcons.Pencil,
                            contentDescription = stringResource(R.string.profile_edit),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.profile_edit),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            Column(Modifier.riseStep(1)) {
                HairlineDivider(Modifier.padding(top = 18.dp))
                Text(
                    text = customBio.ifBlank { stringResource(R.string.profile_bio_empty_hint) },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp,
                    ),
                    color = if (customBio.isBlank()) SettingsTokens.mutedText() else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = customBio.isBlank()) { showEditDialog = true }
                        .padding(vertical = 18.dp),
                )
                HairlineDivider()
            }

            // Account Information section (only backed by real account state)
            Column(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .riseStep(2),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionHeading(stringResource(R.string.profile_account_section))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .editorialCardSurface(shape = SettingsTokens.CardShape)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SettingsTokens.iconBadgeBackground()),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (signedIn) SfIcons.Person else SfIcons.Login,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = account?.name ?: stringResource(if (signedIn) R.string.signed_in else R.string.not_signed_in),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = account?.email?.takeIf { it.isNotBlank() }
                                    ?: stringResource(if (signedIn) R.string.youtube_music_account else R.string.tap_to_sign_in_google),
                                style = MaterialTheme.typography.bodySmall,
                                color = SettingsTokens.mutedText(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionChip(
                            label = stringResource(if (signedIn) R.string.switch_account else R.string.sign_in),
                            onClick = { if (signedIn) onSwitchChannel() else onSignIn() },
                            modifier = Modifier.weight(1f),
                        )
                        ActionChip(
                            label = stringResource(R.string.account_scrobbling),
                            onClick = onOpenAccountScrobbling,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Support / Donation section — visible ONLY when a donation URL is configured
            if (effectiveDonation.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .padding(top = 22.dp)
                        .riseStep(3),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeading(stringResource(R.string.profile_support_section))
                    SocialOrSupportRow(
                        label = stringResource(R.string.profile_donate_button),
                        subtitle = effectiveDonation,
                        icon = SfIcons.HeartFill,
                        iconTint = Color(0xFFFA2D48),
                        reduceAnimation = reduceAnimation,
                        onClick = { context.openExternalUrl(effectiveDonation) },
                    )
                }
            }

            // Socials section — displays configured social platforms cleanly
            if (effectiveSocials.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .padding(top = 22.dp)
                        .riseStep(4),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeading(stringResource(R.string.profile_socials_section))
                    effectiveSocials.forEach { social ->
                        SocialOrSupportRow(
                            label = social.label,
                            subtitle = social.valueHint,
                            icon = social.icon,
                            drawableRes = social.drawableRes,
                            reduceAnimation = reduceAnimation,
                            onClick = { context.openExternalUrl(social.url) },
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .editorialCardSurface(shape = RoundedCornerShape(16.dp))
                        .clickable { showEditDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.profile_configure_links_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SettingsTokens.mutedText(),
                    )
                }
            }

            Spacer(Modifier.height(bottomPadding.calculateBottomPadding() + 36.dp))
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = customName,
            initialBio = customBio,
            hasCustomAvatar = customAvatar.isNotBlank(),
            initialDonation = customDonation,
            initialInstagram = customInstagram,
            initialDiscord = customDiscord,
            initialThreads = customThreads,
            initialWebsite = customWebsite,
            onPickAvatar = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onClearAvatar = { AppSettings.setProfileAvatarUri("") },
            onSave = { name, bio, donation, insta, discord, threads, website ->
                AppSettings.setProfileDisplayName(name)
                AppSettings.setProfileBio(bio)
                AppSettings.setProfileDonationUrl(donation)
                AppSettings.setProfileInstagramUrl(insta)
                AppSettings.setProfileDiscordUrl(discord)
                AppSettings.setProfileThreadsUrl(threads)
                AppSettings.setProfileWebsiteUrl(website)
                showEditDialog = false
            },
            onDismiss = { showEditDialog = false },
        )
    }
}

@Composable
private fun MeetDevelopersContent(
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val topStatusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bannerHeight = topStatusBar + 140.dp
    var showLicenseDialog by remember { mutableStateOf(false) }

    val reveal = remember { Animatable(if (reduceAnimation) 1f else 0f) }
    LaunchedEffect(reduceAnimation) {
        if (!reduceAnimation && reveal.value < 1f) {
            reveal.animateTo(1f, tween(760, easing = RevealEasing))
        } else {
            reveal.snapTo(1f)
        }
    }
    fun Modifier.riseStep(step: Int): Modifier = graphicsLayer {
        if (reduceAnimation) return@graphicsLayer
        val p = ((reveal.value - step * 0.09f) / 0.58f).coerceIn(0f, 1f)
        alpha = p
        translationY = (1f - p) * 20.dp.toPx()
    }

    val founderAvatar = R.drawable.dev_mahfuz
    val founderGradient = remember {
        Brush.linearGradient(listOf(Color(0xFF8C7AE6), Color(0xFF00D2FF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsTokens.pageBackground()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
        ) {
            // Branded aurora banner, drawn from the theme instead of a blown-up
            // portrait: it stays legible in light and dark and never depends on
            // a device blur effect being available.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bannerHeight),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF6F5BD6).copy(
                                        alpha = if (SettingsTokens.isDark()) 0.55f else 0.20f,
                                    ),
                                    Color(0xFF2E8BC0).copy(
                                        alpha = if (SettingsTokens.isDark()) 0.28f else 0.10f,
                                    ),
                                    SettingsTokens.pageBackground(),
                                ),
                            ),
                        ),
                )
                Image(
                    painter = painterResource(R.drawable.ic_logo),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = topStatusBar + 22.dp, end = 26.dp)
                        .size(92.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .alpha(if (SettingsTokens.isDark()) 0.20f else 0.12f),
                )
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = ContentSideInset)
                    .offset(y = (-54).dp),
            ) {
                // Hero Founder & Lead Developer Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .riseStep(0)
                        .editorialCardSurface(shape = SettingsTokens.CardShape)
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, founderGradient, CircleShape)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(SettingsTokens.iconBadgeBackground()),
                        ) {
                            Image(
                                painter = painterResource(founderAvatar),
                                contentDescription = stringResource(R.string.mahfuz_rahman),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SettingsTokens.elevatedContainer())
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.founder_lead_developer),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.2.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.mahfuz_rahman),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp,
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "@rmdmahfuz727-sudo",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = SettingsTokens.mutedText(),
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.contributor_mahfuz_bio),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                    )
                    Spacer(Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SocialOrSupportRow(
                            label = stringResource(R.string.github_profile),
                            subtitle = "github.com/rmdmahfuz727-sudo",
                            icon = SfIcons.Person,
                            reduceAnimation = reduceAnimation,
                            onClick = { context.openExternalUrl("https://github.com/rmdmahfuz727-sudo") },
                        )
                        SocialOrSupportRow(
                            label = stringResource(R.string.issue_tracker),
                            subtitle = CommunityConfig.MOONWAVE_ISSUES_URL.removePrefix("https://"),
                            icon = SfIcons.Info,
                            reduceAnimation = reduceAnimation,
                            onClick = { context.openExternalUrl(CommunityConfig.MOONWAVE_ISSUES_URL) },
                        )
                        if (CommunityConfig.DISCORD_SERVER_URL.isNotBlank()) {
                            SocialOrSupportRow(
                                label = "Discord",
                                subtitle = CommunityConfig.DISCORD_SERVER_URL.removePrefix("https://"),
                                icon = SfIcons.Groups,
                                reduceAnimation = reduceAnimation,
                                onClick = { context.openExternalUrl(CommunityConfig.DISCORD_SERVER_URL) },
                            )
                        }
                        if (CommunityConfig.DONATION_URL.isNotBlank()) {
                            SocialOrSupportRow(
                                label = stringResource(R.string.profile_donate_button),
                                subtitle = CommunityConfig.DONATION_URL.removePrefix("https://"),
                                icon = SfIcons.HeartFill,
                                reduceAnimation = reduceAnimation,
                                onClick = { context.openExternalUrl(CommunityConfig.DONATION_URL) },
                            )
                        }
                    }
                }

                // Contributors Section
                Spacer(Modifier.height(22.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.riseStep(1),
                ) {
                    SectionHeading(stringResource(R.string.contributors_section))
                    ContributorsCatalog.forEach { person ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .editorialCardSurface(shape = SettingsTokens.CardShape)
                                .clickable { context.openExternalUrl(person.repoUrl) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            AsyncImage(
                                model = person.avatarModel,
                                contentDescription = person.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(SettingsTokens.iconBadgeBackground())
                                    .thumbnailBorder(CircleShape),
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = person.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${stringResource(person.roleRes)} · ${person.handle}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = SettingsTokens.mutedText(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = stringResource(person.bioRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SettingsTokens.mutedText(),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = SfIcons.ChevronRight,
                                contentDescription = null,
                                tint = SettingsTokens.mutedText(),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // Open Source Credits Section
                Spacer(Modifier.height(22.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.riseStep(2),
                ) {
                    SectionHeading(stringResource(R.string.open_source_credits))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .editorialCardSurface(shape = SettingsTokens.CardShape)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OpenSourceLibraries.forEach { (libName, role) ->
                            Column {
                                Text(
                                    text = libName,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = role,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SettingsTokens.mutedText(),
                                )
                            }
                        }
                    }
                    SocialOrSupportRow(
                        label = stringResource(R.string.about_license),
                        subtitle = stringResource(R.string.about_license_summary),
                        icon = SfIcons.Info,
                        reduceAnimation = reduceAnimation,
                        onClick = { showLicenseDialog = true },
                    )
                }

                Spacer(Modifier.height(bottomPadding.calculateBottomPadding() + 48.dp))
            }
        }
    }

    if (showLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showLicenseDialog = false },
            title = { Text(stringResource(R.string.gpl_license_title)) },
            text = {
                Text(
                    text = stringResource(R.string.about_license_summary),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenseDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
}

@Composable
private fun ProfileBannerHeader(
    avatarModel: Any?,
    displayName: String,
    scrollValue: Int,
    bannerHeight: Dp,
    reduceDynamicBlur: Boolean,
    editableAvatar: Boolean,
    onAvatarClick: () -> Unit,
) {
    val pageBackground = SettingsTokens.pageBackground()
    val bannerHeightPx = with(LocalDensity.current) { bannerHeight.toPx() }.coerceAtLeast(1f)
    val collapseFraction = (scrollValue / bannerHeightPx).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight + AvatarSize / 2),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .graphicsLayer {
                    translationY = scrollValue * 0.42f
                    alpha = 1f - collapseFraction * 0.55f
                }
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF28282E),
                            Color(0xFF18181C),
                            pageBackground,
                        ),
                    ),
                ),
        ) {
            if (avatarModel != null) {
                AsyncImage(
                    model = avatarModel,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!reduceDynamicBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                renderEffect = RenderEffect
                                    .createBlurEffect(52f, 52f, Shader.TileMode.CLAMP)
                                    .asComposeRenderEffect()
                            }
                        }
                        .drawWithContent {
                            drawContent()
                            drawRect(Color.Black.copy(alpha = 0.36f))
                            drawRect(
                                Brush.verticalGradient(
                                    0.45f to Color.Transparent,
                                    1f to pageBackground,
                                ),
                            )
                        },
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0xFF2C2C34),
                                0.6f to Color(0xFF1A1A20),
                                1f to pageBackground,
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_logo),
                        contentDescription = null,
                        alpha = 0.14f,
                        modifier = Modifier.size(64.dp),
                    )
                }
            }
        }

        // Large circular avatar overlapping the faded banner floor
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = ContentSideInset - 2.dp)
                .size(AvatarSize)
                .graphicsLayer {
                    val scale = 1f - 0.16f * collapseFraction
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 1f)
                }
                .clip(CircleShape)
                .background(SettingsTokens.cardContainer())
                .thumbnailBorder(CircleShape)
                .then(
                    if (editableAvatar) Modifier.clickable(onClick = onAvatarClick)
                    else Modifier,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (avatarModel != null) {
                AsyncImage(
                    model = avatarModel,
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = SfIcons.Person,
                    contentDescription = displayName,
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    modifier = Modifier.size(36.dp),
                )
            }
            if (editableAvatar) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onBackground)
                        .border(2.dp, pageBackground, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SfIcons.Pencil,
                        contentDescription = stringResource(R.string.profile_change_photo),
                        tint = MaterialTheme.colorScheme.background,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            letterSpacing = (-0.4).sp,
        ),
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.8.dp)
            .background(SettingsTokens.hairline()),
    )
}

@Composable
private fun ActionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SettingsTokens.elevatedContainer())
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SocialOrSupportRow(
    label: String,
    subtitle: String,
    icon: ImageVector? = null,
    drawableRes: Int? = null,
    iconTint: Color = MaterialTheme.colorScheme.onBackground,
    reduceAnimation: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressBounce(interaction, reduceAnimation, pressedScale = 0.965f)
            .fillMaxWidth()
            .editorialCardSurface(shape = RoundedCornerShape(16.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(SettingsTokens.iconBadgeBackground()),
            contentAlignment = Alignment.Center,
        ) {
            when {
                drawableRes != null -> Icon(
                    painter = painterResource(drawableRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
                icon != null -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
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
            tint = SettingsTokens.mutedText().copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialBio: String,
    hasCustomAvatar: Boolean,
    initialDonation: String,
    initialInstagram: String,
    initialDiscord: String,
    initialThreads: String,
    initialWebsite: String,
    onPickAvatar: () -> Unit,
    onClearAvatar: () -> Unit,
    onSave: (
        name: String,
        bio: String,
        donation: String,
        instagram: String,
        discord: String,
        threads: String,
        website: String,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var bio by remember { mutableStateOf(initialBio) }
    var donation by remember { mutableStateOf(initialDonation) }
    var instagram by remember { mutableStateOf(initialInstagram) }
    var discord by remember { mutableStateOf(initialDiscord) }
    var threads by remember { mutableStateOf(initialThreads) }
    var website by remember { mutableStateOf(initialWebsite) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionChip(
                        label = stringResource(R.string.profile_change_photo),
                        onClick = onPickAvatar,
                        modifier = Modifier.weight(1f),
                    )
                    if (hasCustomAvatar) {
                        ActionChip(
                            label = stringResource(R.string.profile_remove_photo),
                            onClick = onClearAvatar,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.profile_field_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(stringResource(R.string.profile_field_bio)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = donation,
                    onValueChange = { donation = it },
                    label = { Text(stringResource(R.string.profile_field_donation_url)) },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = instagram,
                    onValueChange = { instagram = it },
                    label = { Text("Instagram URL") },
                    placeholder = { Text("https://instagram.com/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = discord,
                    onValueChange = { discord = it },
                    label = { Text("Discord URL") },
                    placeholder = { Text("https://discord.gg/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = threads,
                    onValueChange = { threads = it },
                    label = { Text("Threads URL") },
                    placeholder = { Text("https://threads.net/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = website,
                    onValueChange = { website = it },
                    label = { Text("GitHub / Website URL") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, bio, donation, instagram, discord, threads, website) },
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}
