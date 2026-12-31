package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StarTokVideoPlayer
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlumSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private const val TAG = "TikTokCamera"

private enum class DurationPreset(val label: String, val maxSeconds: Int) {
    S15("15s", 15),
    S60("60s", 60),
    M3("3m", 180),
}

@SuppressLint("MissingPermission")
@Composable
fun TikTokCameraScreen(
    onVideoConfirmed: (Uri) -> Unit,
    onClose: () -> Unit,
    onPickFromGallery: (() -> Unit)? = null,
    confirmButtonLabel: String = "Use Video",
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionsRequestedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCameraPermission = results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        hasAudioPermission = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        permissionsRequestedOnce = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission || !hasAudioPermission) {
            permissionsRequestedOnce = true
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashEnabled by remember { mutableStateOf(false) }
    var micEnabled by remember { mutableStateOf(true) }
    var timerSeconds by remember { mutableIntStateOf(0) } // 0, 3, or 10
    var selectedDuration by remember { mutableStateOf(DurationPreset.S15) }

    var countdownRemaining by remember { mutableIntStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var recordedFile by remember { mutableStateOf<File?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    fun stopActiveRecording() {
        runCatching { activeRecording?.stop() }
        activeRecording = null
    }

    BackHandler {
        when {
            isRecording -> stopActiveRecording()
            countdownRemaining > 0 -> countdownRemaining = 0
            recordedFile != null -> {
                recordedFile?.delete()
                recordedFile = null
                elapsedMs = 0L
            }
            else -> onClose()
        }
    }

    // Bind CameraX whenever permission or lensFacing changes and not in preview mode
    DisposableEffect(hasCameraPermission, lensFacing, recordedFile == null) {
        if (!hasCameraPermission || recordedFile != null) {
            return@DisposableEffect onDispose { }
        }
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var providerRef: ProcessCameraProvider? = null

        val listener = Runnable {
            runCatching {
                val provider = cameraProviderFuture.get()
                providerRef = provider
                val rotation = view.display?.rotation ?: Surface.ROTATION_0
                val preview = Preview.Builder()
                    .setTargetRotation(rotation)
                    .build()
                    .also { it.surfaceProvider = previewView.surfaceProvider }

                val qualitySelector = QualitySelector.fromOrderedList(
                    listOf(Quality.HD, Quality.FHD, Quality.SD),
                    FallbackStrategy.lowerQualityOrHigherThan(Quality.SD),
                )
                val recorder = Recorder.Builder()
                    .setQualitySelector(qualitySelector)
                    .build()
                val capture = VideoCapture.Builder(recorder)
                    .setTargetRotation(rotation)
                    .build()

                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()
                val finalSelector = if (provider.hasCamera(selector)) {
                    selector
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                provider.unbindAll()
                val camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    finalSelector,
                    preview,
                    capture,
                )
                boundCamera = camera
                videoCapture = capture
                cameraError = null
                if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                    flashEnabled = false
                }
                camera.cameraControl.enableTorch(flashEnabled && camera.cameraInfo.hasFlashUnit())
            }.onFailure { err ->
                Log.e(TAG, "CameraX bind failed", err)
                cameraError = err.localizedMessage ?: "Camera could not be started on this device."
            }
        }
        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            stopActiveRecording()
            runCatching { providerRef?.unbindAll() }
            boundCamera = null
            videoCapture = null
        }
    }

    LaunchedEffect(flashEnabled, boundCamera, lensFacing) {
        val cam = boundCamera ?: return@LaunchedEffect
        val allowTorch = flashEnabled &&
            lensFacing == CameraSelector.LENS_FACING_BACK &&
            cam.cameraInfo.hasFlashUnit()
        runCatching { cam.cameraControl.enableTorch(allowTorch) }
    }

    fun startRecordingNow() {
        val capture = videoCapture ?: run {
            cameraError = "Camera is still warming up. Please try again."
            return
        }
        cameraError = null
        val outputDir = File(context.filesDir, "startok_recordings").apply { mkdirs() }
        val outputFile = File(outputDir, "startok_${System.currentTimeMillis()}.mp4")
        val outputOptions = FileOutputOptions.Builder(outputFile).build()
        val mainExecutor = ContextCompat.getMainExecutor(context)

        val pending = capture.output.prepareRecording(context, outputOptions).apply {
            if (micEnabled && hasAudioPermission) {
                withAudioEnabled()
            }
        }

        val maxDurationMs = selectedDuration.maxSeconds * 1000L
        elapsedMs = 0L

        activeRecording = pending.start(mainExecutor) { event ->
            when (event) {
                is VideoRecordEvent.Start -> {
                    isRecording = true
                }
                is VideoRecordEvent.Status -> {
                    val recordedMs = event.recordingStats.recordedDurationNanos / 1_000_000L
                    elapsedMs = recordedMs
                    if (recordedMs >= maxDurationMs) {
                        stopActiveRecording()
                    }
                }
                is VideoRecordEvent.Finalize -> {
                    isRecording = false
                    activeRecording = null
                    if (event.hasError()) {
                        Log.e(TAG, "Recording finalize error=${event.error}", event.cause)
                        outputFile.delete()
                        cameraError = "Recording failed (${event.error}). Please try again."
                    } else {
                        recordedFile = outputFile
                    }
                }
            }
        }
    }

    LaunchedEffect(countdownRemaining) {
        if (countdownRemaining <= 0) return@LaunchedEffect
        while (countdownRemaining > 0) {
            delay(1000L)
            countdownRemaining -= 1
            if (countdownRemaining == 0) {
                startRecordingNow()
            }
        }
    }

    val previewPulse = rememberInfiniteTransition(label = "rec_pulse").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "rec_alpha",
    )

    // Post-recording preview mode
    val finishedFile = recordedFile
    if (finishedFile != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
        ) {
            StarTokVideoPlayer(
                videoUri = Uri.fromFile(finishedFile).toString(),
                thumbnailUri = "",
                isActive = true,
                isMuted = false,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(12.dp),
            ) {
                IconButton(
                    onClick = {
                        finishedFile.delete()
                        recordedFile = null
                        elapsedMs = 0L
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBlack.copy(alpha = 0.55f))
                        .testTag("camera_preview_retake_top"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Retake video", tint = Color.White)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                        )
                    )
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Preview (${formatSeconds((elapsedMs / 1000L).toInt())})",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            finishedFile.delete()
                            recordedFile = null
                            elapsedMs = 0L
                        },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("camera_retake_button"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Retake", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onVideoConfirmed(Uri.fromFile(finishedFile)) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonMagenta,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(52.dp)
                            .testTag("camera_use_video_button"),
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(confirmButtonLabel, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    // Permission missing screen
    if (!hasCameraPermission) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = PlumSurface,
                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = "Allow Camera & Microphone",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = if (permissionsRequestedOnce) {
                            "Camera permission is required to record TikTok-style videos inside StarTok. Allow access to start filming."
                        } else {
                            "StarTok uses your camera and mic to record vertical videos directly inside the app."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    NeonGradientButton(
                        text = "Grant Permission",
                        icon = Icons.Filled.Videocam,
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                            )
                        },
                        testTag = "camera_grant_permission_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("camera_permission_close_button"),
                    ) {
                        Text("Back", color = TextPrimary)
                    }
                }
            }
        }
        return
    }

    // Live TikTok Camera Studio
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle top & bottom gradient scrims for crisp control visibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(ObsidianBlack.copy(alpha = 0.65f), Color.Transparent))
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.82f)))
                ),
        )

        // Top Bar (Close + Recording Timer Pill)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = {
                    if (isRecording) stopActiveRecording() else onClose()
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack.copy(alpha = 0.45f))
                    .testTag("camera_close_button"),
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close camera", tint = Color.White)
            }

            if (isRecording) {
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NeonRed.copy(alpha = previewPulse.value)),
                        )
                        Text(
                            text = "${formatSeconds((elapsedMs / 1000L).toInt())} / ${formatSeconds(selectedDuration.maxSeconds)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            } else {
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = if (micEnabled && hasAudioPermission) "StarTok Camera · Mic On" else "StarTok Camera · Muted",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(Modifier.size(48.dp))
        }

        // Right Side TikTok Vertical Tool Rail
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CameraToolButton(
                icon = Icons.Filled.Cameraswitch,
                label = "Flip",
                enabled = !isRecording && countdownRemaining == 0,
                onClick = {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                        CameraSelector.LENS_FACING_FRONT
                    } else {
                        CameraSelector.LENS_FACING_BACK
                    }
                },
                testTag = "camera_flip_button",
            )
            CameraToolButton(
                icon = if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                label = if (flashEnabled) "Flash On" else "Flash",
                accent = if (flashEnabled) NeonCyan else Color.White,
                enabled = lensFacing == CameraSelector.LENS_FACING_BACK,
                onClick = { flashEnabled = !flashEnabled },
                testTag = "camera_flash_button",
            )
            CameraToolButton(
                icon = Icons.Filled.Timer,
                label = if (timerSeconds == 0) "Timer" else "${timerSeconds}s",
                accent = if (timerSeconds > 0) NeonCyan else Color.White,
                enabled = !isRecording && countdownRemaining == 0,
                onClick = {
                    timerSeconds = when (timerSeconds) {
                        0 -> 3
                        3 -> 10
                        else -> 0
                    }
                },
                testTag = "camera_timer_button",
            )
            CameraToolButton(
                icon = if (micEnabled && hasAudioPermission) Icons.Filled.Mic else Icons.Filled.MicOff,
                label = if (micEnabled && hasAudioPermission) "Mic On" else "Muted",
                accent = if (micEnabled && hasAudioPermission) Color.White else NeonRed,
                enabled = !isRecording,
                onClick = {
                    if (!hasAudioPermission) {
                        scope.launch {
                            permissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                        }
                    } else {
                        micEnabled = !micEnabled
                    }
                },
                testTag = "camera_mic_button",
            )
        }

        // Countdown Overlay (3s / 10s)
        AnimatedVisibility(
            visible = countdownRemaining > 0,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = countdownRemaining.toString(),
                    fontSize = 60.sp,
                    color = NeonCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        // Bottom Controls: Duration selector + Record ring + Gallery button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!cameraError.isNullOrBlank()) {
                Surface(
                    color = NeonRed.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = cameraError ?: "",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            // Duration pills (15s / 60s / 3m)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DurationPreset.entries.forEach { preset ->
                    val selected = preset == selectedDuration
                    Surface(
                        color = if (selected) Color.White else ObsidianBlack.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(enabled = !isRecording && countdownRemaining == 0) {
                                selectedDuration = preset
                            }
                            .testTag("camera_duration_${preset.label}"),
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) ObsidianBlack else Color.White,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Gallery shortcut
                if (onPickFromGallery != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable(enabled = !isRecording) { onPickFromGallery() }
                            .padding(6.dp)
                            .testTag("camera_gallery_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianBlack.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoLibrary,
                                contentDescription = "Pick from gallery",
                                tint = Color.White,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Gallery", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                } else {
                    Spacer(Modifier.size(60.dp))
                }

                // TikTok-style glowing record button with live progress arc
                val maxMs = selectedDuration.maxSeconds * 1000f
                val progress = if (isRecording) (elapsedMs / maxMs).coerceIn(0f, 1f) else 0f

                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .clickable {
                            when {
                                isRecording -> stopActiveRecording()
                                countdownRemaining > 0 -> countdownRemaining = 0
                                timerSeconds > 0 -> countdownRemaining = timerSeconds
                                else -> startRecordingNow()
                            }
                        }
                        .testTag("camera_record_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 6.dp.toPx()
                        drawArc(
                            color = Color.White.copy(alpha = 0.35f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                        if (isRecording) {
                            drawArc(
                                brush = Brush.sweepGradient(listOf(NeonMagenta, ElectricPurple, NeonCyan, NeonMagenta)),
                                startAngle = -90f,
                                sweepAngle = progress * 360f,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(if (isRecording) 34.dp else 64.dp)
                            .clip(if (isRecording) RoundedCornerShape(10.dp) else CircleShape)
                            .background(if (isRecording) NeonRed else NeonMagenta),
                    )
                }

                Spacer(Modifier.size(60.dp))
            }
        }
    }
}

@Composable
private fun CameraToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    accent: Color = Color.White,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(ObsidianBlack.copy(alpha = if (enabled) 0.48f else 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accent else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.4f),
        )
    }
}

private fun formatSeconds(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
