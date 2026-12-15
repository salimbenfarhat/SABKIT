package dev.sabkit.sabnotes.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sabkit.sabnotes.R
import dev.sabkit.sabnotes.SabAccent
import dev.sabkit.sabnotes.SabAccentText
import dev.sabkit.sabnotes.SabBg
import dev.sabkit.sabnotes.SabSurfaceElevated
import dev.sabkit.sabnotes.SabTextMuted
import dev.sabkit.sabnotes.SabTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun isAnimationDisabled(context: Context): Boolean {
    return try {
        val durationScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f
        )
        durationScale == 0f
    } catch (_: Exception) {
        false
    }
}

private fun playSplashSound(context: Context) {
    try {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager?.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 30)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 100)
        }
    } catch (_: Exception) {}
}

@Composable
fun SabnotesSplashLogo(
    logoAlpha: Float = 1f,
    glowAlpha: Float = 0f
) {
    Box(
        contentAlignment = Alignment.Center
    ) {
        if (glowAlpha > 0f) {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .graphicsLayer(alpha = glowAlpha)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                SabAccent.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer(alpha = logoAlpha)
        ) {
            Surface(
                color = SabSurfaceElevated,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .size(96.dp)
                    .border(2.dp, SabAccent, RoundedCornerShape(24.dp))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        tint = SabAccentText,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "SABNOTES",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    letterSpacing = 2.sp,
                    color = SabAccentText
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Capture Rapide & Dictée Vocale 🎙️",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    letterSpacing = 0.5.sp,
                    color = SabTextSecondary
                )
            )
        }
    }
}

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val context = LocalContext.current
    val isNoAnim = remember { isAnimationDisabled(context) }

    val logoAlpha = remember { Animatable(if (isNoAnim) 1f else 0f) }
    val glowAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (isNoAnim) {
            playSplashSound(context)
            delay(300)
            onSplashFinished()
        } else {
            playSplashSound(context)
            launch {
                logoAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 600, easing = LinearOutSlowInEasing)
                )
            }
            launch {
                glowAlpha.animateTo(
                    targetValue = 0.8f,
                    animationSpec = tween(durationMillis = 300)
                )
                glowAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 500)
                )
            }
            delay(1200)
            onSplashFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SabBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "SABKIT · MODULE 05",
            style = MaterialTheme.typography.labelSmall,
            color = SabTextMuted,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
        )

        SabnotesSplashLogo(
            logoAlpha = logoAlpha.value,
            glowAlpha = glowAlpha.value
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SAB", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White)
                Text("LAB", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SabAccent)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "Digital Experience Laboratory",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = SabTextMuted
            )
        }
    }
}
