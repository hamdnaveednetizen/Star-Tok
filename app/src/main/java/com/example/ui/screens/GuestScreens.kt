package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StarTokLogoWordmark
import com.example.ui.components.StarTokVideoPlayer
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlumSurface
import com.example.ui.theme.PlumSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay

private data class PreviewSlide(
    val imageRes: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
    val tagLine: String,
    val accent: Color,
)

@Composable
fun GuestHomeScreen(
    onOpenProfileLogin: () -> Unit,
    onNavigateToDiscover: () -> Unit,
) {
    val slides = remember {
        listOf(
            PreviewSlide(
                imageRes = R.drawable.img_startok_auth_bg,
                badge = "Preview Reel · 1/3",
                title = "Swipe vertical stories in full screen",
                subtitle = "Tap Profile below to sign in and unlock real creator videos, likes, comments & uploads.",
                tagLine = "#StarTok  #ForYou  #VerticalVideo",
                accent = NeonCyan,
            ),
            PreviewSlide(
                imageRes = R.drawable.img_startok_discover_banner,
                badge = "Preview Reel · 2/3",
                title = "Discover creators & go LIVE",
                subtitle = "Join real-time LIVE chat rooms with your favorite creators after signing in.",
                tagLine = "#LiveNow  #Creators  #StarTokLive",
                accent = NeonMagenta,
            ),
            PreviewSlide(
                imageRes = R.drawable.img_gift_showcase,
                badge = "Preview Reel · 3/3",
                title = "Send TikTok-priced virtual gifts",
                subtitle = "70 coins from \$0.99 — support creators directly during LIVE sessions.",
                tagLine = "#Gifts  #Coins  #SupportCreators",
                accent = NeonGold,
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    var isPaused by remember { mutableStateOf(false) }
    var reelProgress by remember(pagerState.currentPage) { mutableFloatStateOf(0f) }

    // Auto-advance preview reel every 6 seconds while playing
    LaunchedEffect(pagerState.currentPage, isPaused) {
        if (isPaused) return@LaunchedEffect
        val stepMs = 60L
        val durationMs = 6000L
        var elapsed = (reelProgress * durationMs).toLong()
        while (elapsed < durationMs && !isPaused) {
            delay(stepMs)
            elapsed += stepMs
            reelProgress = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)
        }
        if (!isPaused && elapsed >= durationMs) {
            val next = (pagerState.currentPage + 1) % slides.size
            reelProgress = 0f
            pagerState.animateScrollToPage(next)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "preview_reel_motion")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.04f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kb_scale",
    )
    val kenBurnsShiftX by infiniteTransition.animateFloat(
        initialValue = -24f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kb_shift_x",
    )
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "disc_rot",
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    val previewEmblem = if (LocalInspectionMode.current) painterResource(R.drawable.img_startok_icon_fg) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("guest_preview_pager"),
        ) { page ->
            val slide = slides[page]
            val previewImage = if (LocalInspectionMode.current) painterResource(slide.imageRes) else null

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { isPaused = !isPaused },
            ) {
                AsyncImage(
                    model = slide.imageRes,
                    contentDescription = slide.title,
                    placeholder = previewImage,
                    error = previewImage,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!isPaused) {
                                scaleX = kenBurnsScale
                                scaleY = kenBurnsScale
                                translationX = kenBurnsShiftX
                            } else {
                                scaleX = 1.08f
                                scaleY = 1.08f
                            }
                        },
                )

                // Ambient glowing neon particles moving across the stage
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val p = if (isPaused) 0.5f else (wavePhase / (Math.PI * 2).toFloat())
                    val orbs = listOf(
                        Triple(0.18f, (0.78f - p * 0.5f).mod(1f), slide.accent.copy(alpha = 0.24f)),
                        Triple(0.82f, (0.35f - p * 0.4f).mod(1f), ElectricPurple.copy(alpha = 0.28f)),
                        Triple(0.55f, (0.90f - p * 0.6f).mod(1f), NeonMagenta.copy(alpha = 0.20f)),
                        Triple(0.32f, (0.25f - p * 0.3f).mod(1f), NeonCyan.copy(alpha = 0.16f)),
                    )
                    orbs.forEachIndexed { idx, (fx, fy, color) ->
                        drawCircle(
                            color = color,
                            radius = (42f + idx * 24f),
                            center = Offset(w * fx, h * fy),
                        )
                    }
                }

                // Readability scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.62f),
                                    ObsidianBlack.copy(alpha = 0.20f),
                                    ObsidianBlack.copy(alpha = 0.88f),
                                )
                            )
                        ),
                )

                if (isPaused) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Resume preview",
                            tint = Color.White,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }

                // Bottom caption & animated audio waveform
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 86.dp, bottom = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = slide.accent.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, slide.accent.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPaused) Icons.Filled.Pause else Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = slide.accent,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = slide.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = slide.accent,
                                )
                            }
                        }
                    }

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = slide.tagLine,
                        style = MaterialTheme.typography.labelMedium,
                        color = slide.accent,
                    )
                    Spacer(Modifier.height(2.dp))
                    NeonGradientButton(
                        text = "Open Profile to Sign In",
                        icon = Icons.Filled.Person,
                        onClick = onOpenProfileLogin,
                        testTag = "guest_home_sign_in_button",
                        modifier = Modifier.widthIn(max = 270.dp),
                    )
                }
            }
        }

        // Top TikTok-style feed bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StarTokLogoWordmark()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Following",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenProfileLogin() }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "For You",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 28.dp, height = 2.5.dp)
                            .background(NeonCyan, RoundedCornerShape(999.dp)),
                    )
                }
            }
            IconButton(
                onClick = onNavigateToDiscover,
                modifier = Modifier.testTag("guest_home_search_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Discover",
                    tint = TextPrimary,
                )
            }
        }

        // Right-side TikTok action rail (opens Profile sign-in)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clickable { onOpenProfileLogin() }
                    .testTag("guest_action_profile"),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.img_startok_icon_fg,
                    contentDescription = "Sign in",
                    placeholder = previewEmblem,
                    error = previewEmblem,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, ElectricPurple, CircleShape),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(NeonMagenta),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            GuestRailAction(icon = Icons.Filled.FavoriteBorder, label = "Like", onClick = onOpenProfileLogin)
            GuestRailAction(icon = Icons.Filled.ChatBubble, label = "Comment", onClick = onOpenProfileLogin)
            GuestRailAction(icon = Icons.Filled.CardGiftcard, label = "Gifts", tint = NeonGold, onClick = onOpenProfileLogin)
            GuestRailAction(icon = Icons.Filled.Share, label = "Share", onClick = onOpenProfileLogin)
            // Spinning TikTok-style music disc
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer { rotationZ = if (isPaused) 0f else discRotation }
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(listOf(ElectricPurple, ObsidianBlack, NeonCyan, ObsidianBlack, ElectricPurple))
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Smooth looping playback progress bar at the very bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.White.copy(alpha = 0.16f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(reelProgress)
                    .height(3.dp)
                    .background(Brush.horizontalGradient(listOf(ElectricPurple, NeonCyan, NeonMagenta))),
            )
        }
    }
}

@Composable
private fun GuestRailAction(
    icon: ImageVector,
    label: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
        )
    }
}

@Composable
fun GuestDiscoverScreen(
    onOpenProfileLogin: () -> Unit,
) {
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_startok_discover_banner) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "Discover",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            Surface(
                color = PlumSurface,
                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { onOpenProfileLogin() }
                    .testTag("guest_discover_search"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted)
                    Text(
                        text = "Sign in to search creators, hashtags & videos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                    )
                }
            }
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.img_startok_discover_banner,
                    contentDescription = "Discover StarTok creators",
                    placeholder = previewBanner,
                    error = previewBanner,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.85f))
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Explore Trending Creators",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Live videos & profiles load right after Google Sign-In.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            }
        }
        item {
            Surface(
                color = PlumSurface,
                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoLibrary,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(36.dp),
                    )
                    Text(
                        text = "Sign in to load live community videos",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "StarTok protects all creator profiles and videos behind verified authentication.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    NeonGradientButton(
                        text = "Sign In on Profile",
                        icon = Icons.Filled.Person,
                        onClick = onOpenProfileLogin,
                        testTag = "guest_discover_sign_in_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun GuestUploadScreen(
    onOpenProfileLogin: () -> Unit,
) {
    val context = LocalContext.current
    var showCamera by remember { mutableStateOf(false) }
    var selectedVideoUri by remember { mutableStateOf<String?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            selectedVideoUri = uri.toString()
        }
    }

    if (showCamera) {
        TikTokCameraScreen(
            onVideoConfirmed = { uri ->
                selectedVideoUri = uri.toString()
                showCamera = false
            },
            onClose = { showCamera = false },
            onPickFromGallery = {
                showCamera = false
                galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            },
            confirmButtonLabel = "Use Video",
        )
        return
    }

    val previewUri = selectedVideoUri
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = PlumSurface,
            border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (previewUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                    ) {
                        StarTokVideoPlayer(
                            videoUri = previewUri,
                            thumbnailUri = "",
                            isActive = true,
                            isMuted = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Text(
                        text = "Video Ready!",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Sign in from Profile to publish this video with AI captions and hashtags.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    NeonGradientButton(
                        text = "Sign In to Post Video",
                        icon = Icons.Filled.Person,
                        onClick = onOpenProfileLogin,
                        testTag = "guest_upload_sign_in_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showCamera = true },
                            border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("guest_open_camera_button"),
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Camera", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = {
                                galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("guest_pick_gallery_button"),
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery", color = TextPrimary)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(NeonMagenta.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = null,
                            tint = NeonMagenta,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Text(
                        text = "Creator Camera & Gallery",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Record TikTok-style videos with the StarTok Camera or choose a video from your Gallery using the zero-permission Photo Picker.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    NeonGradientButton(
                        text = "Open Camera (Record Video)",
                        icon = Icons.Filled.Videocam,
                        onClick = { showCamera = true },
                        testTag = "guest_open_camera_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = {
                            galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("guest_pick_gallery_button"),
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Upload from Gallery", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onOpenProfileLogin,
                        border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guest_upload_sign_in_button"),
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = ElectricPurple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign In to Publish", color = TextPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun GuestLiveScreen(
    onOpenProfileLogin: () -> Unit,
) {
    val previewGift = if (LocalInspectionMode.current) painterResource(R.drawable.img_gift_showcase) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "LIVE",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            Surface(
                color = PlumSurface,
                border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.38f)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.img_gift_showcase,
                        contentDescription = "LIVE virtual gifts",
                        placeholder = previewGift,
                        error = previewGift,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.5.dp, NeonGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                    )
                    Text(
                        text = "Watch LIVE & Send Virtual Gifts",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Join real-time creator rooms, live chat, and TikTok-priced virtual gifts by signing in from Profile.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onOpenProfileLogin,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("guest_live_sign_in_button"),
                        ) {
                            Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Join LIVE")
                        }
                        OutlinedButton(
                            onClick = onOpenProfileLogin,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gift Store")
                        }
                    }
                }
            }
        }
    }
}
