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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.CaptionAiHelper
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StarTokVideoPlayer
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlumSurface
import com.example.ui.theme.PlumSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.StarTokViewModel
import kotlinx.coroutines.launch

@Composable
fun UploadScreen(
    viewModel: StarTokViewModel,
    onPublished: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var videoUri by remember { mutableStateOf("") }
    var thumbnailUri by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var hashtags by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf("public") }
    var useExternalUrl by remember { mutableStateOf(false) }
    var isGeneratingAi by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var showCamera by remember { mutableStateOf(false) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            videoUri = uri.toString()
        }
    }

    val thumbnailPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            thumbnailUri = uri.toString()
        }
    }

    if (showCamera) {
        TikTokCameraScreen(
            onVideoConfirmed = { recordedUri ->
                videoUri = recordedUri.toString()
                useExternalUrl = false
                showCamera = false
            },
            onClose = { showCamera = false },
            onPickFromGallery = {
                showCamera = false
                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            },
            confirmButtonLabel = "Use Video",
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Upload Video",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
        )
        Text(
            text = "Record a vertical video with the StarTok Camera, pick from gallery, or attach a public HTTPS stream URL.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        NeonGradientButton(
            text = "Record with StarTok Camera",
            icon = Icons.Filled.Videocam,
            onClick = { showCamera = true },
            testTag = "open_tiktok_camera_button",
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !useExternalUrl,
                onClick = { useExternalUrl = false },
                label = { Text("Device Video") },
                leadingIcon = { Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricPurple.copy(alpha = 0.35f)),
            )
            FilterChip(
                selected = useExternalUrl,
                onClick = { useExternalUrl = true },
                label = { Text("HTTPS Video URL") },
                leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricPurple.copy(alpha = 0.35f)),
            )
        }

        if (!useExternalUrl) {
            Surface(
                color = PlumSurface,
                border = BorderStroke(1.dp, if (videoUri.isNotBlank()) NeonCyan else ElectricPurple.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    }
                    .testTag("pick_video_button"),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudUpload,
                        contentDescription = "Select video",
                        tint = if (videoUri.isNotBlank()) NeonCyan else ElectricPurple,
                        modifier = Modifier.size(40.dp),
                    )
                    Text(
                        text = if (videoUri.isNotBlank()) "Video selected & ready" else "Tap to pick a video",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (videoUri.isNotBlank()) videoUri.take(64) else "MP4 / MOV via Android Photo Picker",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
            }
        } else {
            OutlinedTextField(
                value = videoUri,
                onValueChange = { videoUri = it },
                label = { Text("Public HTTPS MP4/HLS Video URL") },
                placeholder = { Text("https://cdn.yourdomain.com/video.mp4") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_url_input"),
            )
        }

        if (videoUri.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
            ) {
                StarTokVideoPlayer(
                    videoUri = videoUri,
                    thumbnailUri = thumbnailUri,
                    isActive = true,
                    isMuted = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Optional thumbnail picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PlumSurfaceElevated)
                    .border(1.dp, ElectricPurple.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (thumbnailUri.isNotBlank()) {
                    AsyncImage(
                        model = thumbnailUri,
                        contentDescription = "Selected thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().aspectRatio(1f),
                    )
                } else {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = TextMuted)
                }
            }
            OutlinedButton(
                onClick = {
                    thumbnailPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.testTag("pick_thumbnail_button"),
            ) {
                Text(if (thumbnailUri.isNotBlank()) "Change Thumbnail" else "Select Thumbnail (Optional)")
            }
        }

        OutlinedTextField(
            value = caption,
            onValueChange = { if (it.length <= 500) caption = it },
            label = { Text("Caption") },
            placeholder = { Text("Tell viewers what this moment is about…") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("upload_caption_input"),
        )

        OutlinedTextField(
            value = hashtags,
            onValueChange = { hashtags = it },
            label = { Text("Hashtags (space or comma separated)") },
            placeholder = { Text("startok music neon creator") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("upload_hashtags_input"),
        )

        OutlinedButton(
            onClick = {
                aiError = null
                isGeneratingAi = true
                scope.launch {
                    val result = CaptionAiHelper.generateCaptionAndHashtags(
                        context = context,
                        topicHint = caption.trim(),
                    )
                    isGeneratingAi = false
                    result.onSuccess { generated ->
                        caption = generated.caption.take(500)
                        hashtags = generated.hashtags.joinToString(" ")
                    }.onFailure { err ->
                        aiError = err.message ?: "AI caption generation failed."
                    }
                }
            },
            enabled = !isGeneratingAi && !isBusy,
            border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_ai_caption_button"),
        ) {
            if (isGeneratingAi) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = NeonCyan,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Generate caption with AI",
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.size(8.dp))
            Text(
                text = if (isGeneratingAi) "Generating Caption..." else "Generate Caption & Hashtags with AI",
                color = TextPrimary,
            )
        }

        if (!aiError.isNullOrBlank()) {
            Text(
                text = aiError ?: "",
                color = NeonRed,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Visibility", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = visibility == "public",
                    onClick = { visibility = "public" },
                    label = { Text("Public (Home Feed)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan.copy(alpha = 0.25f)),
                )
                FilterChip(
                    selected = visibility == "private",
                    onClick = { visibility = "private" },
                    label = { Text("Private (Only Me)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonMagenta.copy(alpha = 0.25f)),
                )
            }
        }

        Surface(
            color = PlumSurfaceElevated.copy(alpha = 0.75f),
            border = BorderStroke(1.dp, NeonGold.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = NeonGold, modifier = Modifier.size(18.dp))
                Text(
                    text = "Cloud video transcoding/storage (Firebase Storage, Cloudflare Stream, or Mux) is not provisioned in this sandbox. Device videos save their local URI for instant playback on this device; use an HTTPS MP4 URL to share across devices.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }

        NeonGradientButton(
            text = "Publish to StarTok",
            onClick = {
                if (videoUri.isBlank()) {
                    viewModel.showMessage("Please select a video or paste a valid HTTPS URL first.")
                } else {
                    viewModel.publishVideo(
                        videoUri = videoUri,
                        thumbnailUri = thumbnailUri.ifBlank { null },
                        caption = caption,
                        hashtagsRaw = hashtags,
                        visibility = visibility,
                        onPublished = {
                            videoUri = ""
                            thumbnailUri = ""
                            caption = ""
                            hashtags = ""
                            onPublished()
                        },
                    )
                }
            },
            enabled = videoUri.isNotBlank(),
            loading = isBusy,
            icon = Icons.Filled.CloudUpload,
            testTag = "publish_video_button",
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(16.dp))
    }
}
