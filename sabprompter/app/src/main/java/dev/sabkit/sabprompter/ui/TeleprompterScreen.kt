package dev.sabkit.sabprompter.ui

import android.net.Uri
import android.widget.Toast
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlipCameraAndroid

import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.sabkit.sabprompter.SabAccent
import dev.sabkit.sabprompter.SabBg
import dev.sabkit.sabprompter.SabOnAccent
import dev.sabkit.sabprompter.SabSurfaceElevated
import dev.sabkit.sabprompter.SabTextMuted
import dev.sabkit.sabprompter.SabTextPrimary
import dev.sabkit.sabprompter.SabTextSecondary
import dev.sabkit.sabprompter.camera.CameraManager
import dev.sabkit.sabprompter.data.Script
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TeleprompterScreen(
    script: Script,
    onBack: () -> Unit,
    onRecordingFinished: (videoUri: Uri, durationMs: Long) -> Unit
) {

    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()


    val cameraManager = remember { CameraManager(context, lifecycleOwner) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    // Teleprompter Settings
    var scrollSpeed by remember { mutableFloatStateOf(script.scrollSpeed) } // 10..150
    var fontSize by remember { mutableFloatStateOf(script.fontSize) }     // 18..48
    var isMirrored by remember { mutableStateOf(script.isMirrored) }
    var textAlign by remember { mutableStateOf(TextAlign.Center) }
    var overlayOpacity by remember { mutableFloatStateOf(0.6f) } // 0.1 to 0.9

    // State
    var isScrolling by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var countdownValue by remember { mutableIntStateOf(0) } // 3, 2, 1, 0
    var recordingDurationMs by remember { mutableLongStateOf(0L) }
    var showSettingsPanel by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Auto-scroll loop
    LaunchedEffect(isScrolling, scrollSpeed) {
        if (isScrolling) {
            while (isScrolling) {
                val delayTime = (1000f / (scrollSpeed * 0.8f)).toLong().coerceIn(10L, 100L)
                val step = 2
                scrollState.scrollBy(step.toFloat())
                if (scrollState.value >= scrollState.maxValue) {
                    isScrolling = false
                    break
                }
                delay(delayTime)
            }
        }
    }

    // Countdown effect before recording
    LaunchedEffect(countdownValue) {
        if (countdownValue > 0) {
            delay(1000L)
            countdownValue -= 1
            if (countdownValue == 0) {
                // Start Camera Recording
                cameraManager.startRecording(
                    onDurationUpdate = { duration ->
                        recordingDurationMs = duration
                    },
                    onRecordingFinished = { videoUri ->
                        onRecordingFinished(videoUri, recordingDurationMs)
                    },
                    onError = { error ->

                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                        isRecording = false
                        isScrolling = false
                    }
                )
                isRecording = true
                isScrolling = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SabBg)
    ) {
        // Camera Preview (Full Screen)
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { view ->
                    previewView = view
                    cameraManager.startCamera(
                        previewView = view,
                        useFrontCamera = true,
                        onError = { err -> Toast.makeText(ctx, err, Toast.LENGTH_SHORT).show() }
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Teleprompter Text Overlay Container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = overlayOpacity))
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        // Manual swipe to adjust scroll position
                        scrollState.dispatchRawDelta(-dragAmount)
                    }
                }
        ) {
            // Reading Focus Guide (Horizontal gold guideline)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.Center)
                    .background(SabAccent.copy(alpha = 0.5f))
            )

            // Prompter Text Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .graphicsLayer {
                        if (isMirrored) {
                            scaleX = -1f
                        }
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    horizontalAlignment = when (textAlign) {
                        TextAlign.Left -> Alignment.Start
                        TextAlign.Right -> Alignment.End
                        else -> Alignment.CenterHorizontally
                    }
                ) {
                    // Top spacing so text starts near middle of screen
                    Spacer(modifier = Modifier.height(300.dp))

                    Text(
                        text = script.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.45f).sp,
                            fontWeight = FontWeight.Bold,
                            color = SabTextPrimary,
                            textAlign = textAlign
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Bottom spacing so text finishes near middle
                    Spacer(modifier = Modifier.height(500.dp))
                }
            }
        }

        // Top Header Bar Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (isRecording) {
                        cameraManager.stopRecording()
                    }
                    onBack()
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SabSurfaceElevated.copy(alpha = 0.8f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = SabTextPrimary
                )

            }

            // Recording Status / Timer
            if (isRecording) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .border(1.dp, Color.Red, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatDuration(recordingDurationMs),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SabTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                }
            } else {
                Text(
                    text = script.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SabTextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Row {
                IconButton(
                    onClick = {
                        previewView?.let { view ->
                            cameraManager.toggleCamera(view, onError = { err ->
                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                            })
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SabSurfaceElevated.copy(alpha = 0.8f))
                ) {
                    Icon(
                        imageVector = Icons.Default.FlipCameraAndroid,
                        contentDescription = "Changer de Caméra",
                        tint = SabTextPrimary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { showSettingsPanel = !showSettingsPanel },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (showSettingsPanel) SabAccent else SabSurfaceElevated.copy(alpha = 0.8f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Réglages",
                        tint = if (showSettingsPanel) SabOnAccent else SabTextPrimary
                    )
                }
            }
        }

        // Countdown Overlay
        if (countdownValue > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$countdownValue",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 120.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SabAccent
                    )
                )
            }
        }

        // Settings Controls Drawer / Panel
        AnimatedVisibility(
            visible = showSettingsPanel,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp, start = 16.dp, end = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SabSurfaceElevated.copy(alpha = 0.95f))
                    .border(1.dp, SabAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Réglages du Téléprompteur",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SabAccent,
                        fontWeight = FontWeight.Bold
                    )
                )

                // Vitesse de défilement
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = SabTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Vitesse: ${scrollSpeed.toInt()}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SabTextPrimary),
                        modifier = Modifier.width(110.dp)
                    )
                    Slider(
                        value = scrollSpeed,
                        onValueChange = { scrollSpeed = it },
                        valueRange = 10f..120f,
                        colors = SliderDefaults.colors(
                            thumbColor = SabAccent,
                            activeTrackColor = SabAccent,
                            inactiveTrackColor = SabTextMuted
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Taille du texte
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FormatSize,
                        contentDescription = null,
                        tint = SabTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Taille: ${fontSize.toInt()}sp",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SabTextPrimary),
                        modifier = Modifier.width(110.dp)
                    )
                    Slider(
                        value = fontSize,
                        onValueChange = { fontSize = it },
                        valueRange = 18f..48f,
                        colors = SliderDefaults.colors(
                            thumbColor = SabAccent,
                            activeTrackColor = SabAccent,
                            inactiveTrackColor = SabTextMuted
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Mode Miroir & Alignement
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isMirrored) SabAccent else SabSurfaceElevated)
                            .clickable { isMirrored = !isMirrored }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flip,
                            contentDescription = null,
                            tint = if (isMirrored) SabOnAccent else SabTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mode Miroir",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isMirrored) SabOnAccent else SabTextPrimary
                            )
                        )
                    }

                    Row {
                        IconButton(onClick = { textAlign = TextAlign.Left }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.FormatAlignLeft,
                                contentDescription = "Gauche",
                                tint = if (textAlign == TextAlign.Left) SabAccent else SabTextMuted
                            )
                        }
                        IconButton(onClick = { textAlign = TextAlign.Center }) {
                            Icon(
                                imageVector = Icons.Default.FormatAlignCenter,
                                contentDescription = "Centre",
                                tint = if (textAlign == TextAlign.Center) SabAccent else SabTextMuted
                            )
                        }
                        IconButton(onClick = { textAlign = TextAlign.Right }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.FormatAlignRight,
                                contentDescription = "Droite",
                                tint = if (textAlign == TextAlign.Right) SabAccent else SabTextMuted
                            )
                        }
                    }
                }
            }
        }

        // Bottom Controls Bar (Record, Play/Pause Prompter, Stop, Reset)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp, start = 24.dp, end = 24.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset position
            IconButton(
                onClick = {
                    isScrolling = false
                    coroutineScope.launch { scrollState.scrollTo(0) }
                },
                modifier = Modifier

                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SabSurfaceElevated.copy(alpha = 0.8f))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Recommencer",
                    tint = SabTextPrimary
                )
            }

            // Main Recording Button (Gold Ring / Red Dot)
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(SabSurfaceElevated.copy(alpha = 0.8f))
                    .border(3.dp, SabAccent, CircleShape)
                    .clickable {
                        if (isRecording) {
                            // Stop recording
                            cameraManager.stopRecording()
                            isRecording = false
                            isScrolling = false
                        } else {
                            // Start countdown
                            countdownValue = 3
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isRecording) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Red)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                }
            }

            // Play / Pause Prompter Scroll Only (without recording)
            IconButton(
                onClick = {
                    if (isRecording) {
                        if (isPaused) {
                            cameraManager.resumeRecording()
                            isPaused = false
                            isScrolling = true
                        } else {
                            cameraManager.pauseRecording()
                            isPaused = true
                            isScrolling = false
                        }
                    } else {
                        isScrolling = !isScrolling
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SabSurfaceElevated.copy(alpha = 0.8f))
            ) {
                Icon(
                    imageVector = if (isScrolling) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isScrolling) "Pause" else "Lecture Texte",
                    tint = SabAccent
                )
            }
        }
    }
}

private fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.FRANCE, "%02d:%02d", minutes, seconds)
}
