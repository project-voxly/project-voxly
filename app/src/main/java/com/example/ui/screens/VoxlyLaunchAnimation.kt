package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.VoxlyPrismColors
import com.example.ui.theme.VoxlyCobalt
import com.example.ui.theme.VoxlyCoral
import com.example.ui.theme.VoxlyCyan
import com.example.ui.theme.VoxlyViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Post-registration cinematic Voxly launch overlay recreated natively at 60fps
 * from the user's reference choreography (watermark-free, resolution-independent):
 *
 * 1) Full crisp Voxly logo rests on porcelain #F8F9FC with a subtle luminous halo.
 * 2) The wordmark softens away while the V-ribbon mark expands boldly forward.
 * 3) A rounded midnight-navy portal frame forms at center (mirroring 0:04).
 * 4) The portal smoothly irises open edge-to-edge to reveal the real live Voxly UI beneath.
 */
@Composable
fun VoxlyCinematicLaunchOverlay(
    soundEnabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var canSkip by remember { mutableStateOf(false) }
    var dismissed by remember { mutableStateOf(false) }

    // Plays the clean trimmed intro audio extracted from the user's video
    DisposableEffect(soundEnabled) {
        val player: MediaPlayer? = if (soundEnabled) {
            runCatching {
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    val afd = context.resources.openRawResourceFd(R.raw.voxly_intro_sound)
                    if (afd != null) {
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                        isLooping = false
                        setVolume(0.75f, 0.75f)
                        prepare()
                        start()
                    }
                }
            }.getOrNull()
        } else {
            null
        }
        onDispose {
            runCatching {
                player?.stop()
            }
            runCatching {
                player?.release()
            }
        }
    }

    // Animation drivers
    val fullLogoAlpha = remember { Animatable(0f) }
    val fullLogoScale = remember { Animatable(0.92f) }
    val auraProgress = remember { Animatable(0f) }

    val ribbonMarkAlpha = remember { Animatable(0f) }
    val ribbonMarkScale = remember { Animatable(0.72f) }
    val ribbonMarkRotation = remember { Animatable(-8f) }

    val portalCardAlpha = remember { Animatable(0f) }
    val portalCardScaleX = remember { Animatable(0.78f) }
    val portalCardScaleY = remember { Animatable(0.84f) }

    // 0f = solid midnight portal; 1f = fully opened transparent cutout revealing live app
    val portalOpenProgress = remember { Animatable(0f) }
    val backdropAlpha = remember { Animatable(1f) }

    val finishNow: () -> Unit = {
        if (!dismissed) {
            dismissed = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        val smoothZoomEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
        val dramaticExpandEasing = CubicBezierEasing(0.65f, 0.0f, 0.25f, 1.0f)

        // Phase 1 (0.0s -> 1.8s): Full Voxly logo floats in cleanly on #F8F9FC
        launch {
            fullLogoAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            fullLogoScale.animateTo(1.0f, tween(680, easing = smoothZoomEasing))
        }
        launch {
            auraProgress.animateTo(1f, tween(1800, easing = LinearEasing))
        }
        delay(600L)
        canSkip = true
        delay(1150L)

        // Phase 2 (1.75s -> 2.75s): Wordmark recedes; bold V ribbon leaps forward
        launch {
            fullLogoAlpha.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            fullLogoScale.animateTo(1.08f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            ribbonMarkAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        }
        launch {
            ribbonMarkScale.animateTo(1.38f, tween(760, easing = smoothZoomEasing))
        }
        launch {
            ribbonMarkRotation.animateTo(0f, tween(760, easing = smoothZoomEasing))
        }
        delay(680L)

        // Phase 3 (2.43s -> 3.35s): Rounded Voxly Midnight Navy portal card rises
        launch {
            ribbonMarkAlpha.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
        }
        launch {
            ribbonMarkScale.animateTo(1.65f, tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            portalCardAlpha.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        }
        launch {
            portalCardScaleX.animateTo(1f, tween(460, easing = smoothZoomEasing))
        }
        launch {
            portalCardScaleY.animateTo(1f, tween(460, easing = smoothZoomEasing))
        }
        delay(560L)

        // Phase 4 (2.99s -> 4.25s): Portal smoothly opens & expands edge-to-edge revealing live app
        launch {
            portalOpenProgress.animateTo(1f, tween(920, easing = dramaticExpandEasing))
        }
        delay(620L)
        backdropAlpha.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
        finishNow()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = backdropAlpha.value }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = canSkip,
                onClick = finishNow
            )
            .testTag("voxly_cinematic_launch_overlay"),
        contentAlignment = Alignment.Center
    ) {
        val wPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val hPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Porcelain backdrop with an expanding rounded transparent portal window once Phase 4 starts
        Canvas(modifier = Modifier.fillMaxSize()) {
            val open = portalOpenProgress.value
            val porcelainColor = Color(0xFFF8F9FC)

            if (open <= 0.001f) {
                // Solid porcelain canvas + subtle breathing Voxly prism aura
                drawRect(color = porcelainColor)
                val auraAlpha = (0.11f * auraProgress.value * (1f - portalCardAlpha.value)).coerceIn(0f, 0.14f)
                if (auraAlpha > 0.002f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(VoxlyCyan.copy(alpha = auraAlpha), Color.Transparent),
                            center = Offset(size.width * 0.28f, size.height * 0.34f),
                            radius = size.width * 0.56f
                        ),
                        center = Offset(size.width * 0.28f, size.height * 0.34f),
                        radius = size.width * 0.56f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(VoxlyCoral.copy(alpha = auraAlpha * 0.9f), Color.Transparent),
                            center = Offset(size.width * 0.74f, size.height * 0.38f),
                            radius = size.width * 0.54f
                        ),
                        center = Offset(size.width * 0.74f, size.height * 0.38f),
                        radius = size.width * 0.54f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(VoxlyViolet.copy(alpha = auraAlpha * 0.85f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.62f),
                            radius = size.width * 0.58f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.62f),
                        radius = size.width * 0.58f
                    )
                }
            } else {
                // Cutout frame expands from a crisp rounded phone portal to full screen, revealing live Home UI
                val startW = (size.width * 0.52f).coerceAtMost(size.height * 0.34f)
                val startH = (size.height * 0.62f).coerceAtLeast(startW * 1.65f)
                val curW = startW + (size.width - startW) * open
                val curH = startH + (size.height - startH) * open
                val left = (size.width - curW) / 2f
                val top = (size.height - curH) / 2f
                val cornerPx = (34.dp.toPx() * (1f - open)).coerceAtLeast(0f)

                val cutoutPath = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    addRoundRect(
                        RoundRect(
                            left = left,
                            top = top,
                            right = left + curW,
                            bottom = top + curH,
                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                        )
                    )
                }
                drawPath(path = cutoutPath, color = porcelainColor)

                // Crisp midnight-navy inner glow tint fading out as the real Home Screen emerges
                val veilAlpha = (1f - (open * 1.25f)).coerceIn(0f, 1f)
                if (veilAlpha > 0.01f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A1333).copy(alpha = veilAlpha),
                                Color(0xFF0E1842).copy(alpha = veilAlpha)
                            )
                        ),
                        topLeft = Offset(left, top),
                        size = Size(curW, curH),
                        cornerRadius = CornerRadius(cornerPx, cornerPx)
                    )
                }

                // Luminous prism frame edge trailing out cleanly
                val borderAlpha = ((1f - open) * 0.9f).coerceIn(0f, 1f)
                if (borderAlpha > 0.01f) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = VoxlyPrismColors.map { it.copy(alpha = borderAlpha) }
                        ),
                        topLeft = Offset(left, top),
                        size = Size(curW, curH),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = 2.4.dp.toPx())
                    )
                }
            }
        }

        // Phase 1: Full Voxly Logo ("V" ribbon + "Voxly" + "LANGUAGE LEARNING")
        if (fullLogoAlpha.value > 0.01f) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_voxly_full),
                contentDescription = "Voxly",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(250.dp)
                    .graphicsLayer {
                        alpha = fullLogoAlpha.value
                        scaleX = fullLogoScale.value
                        scaleY = fullLogoScale.value
                    }
            )
        }

        // Phase 2: Dynamic expanded V-ribbon morph leap
        if (ribbonMarkAlpha.value > 0.01f) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_voxly_mark),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer {
                        alpha = ribbonMarkAlpha.value
                        scaleX = ribbonMarkScale.value
                        scaleY = ribbonMarkScale.value
                        rotationZ = ribbonMarkRotation.value
                    }
            )
        }

        // Phase 3: Rounded Midnight Navy portal silhouette (holds smoothly right before cutout reveal)
        if (portalCardAlpha.value > 0.01f && portalOpenProgress.value <= 0.001f) {
            val density = LocalDensity.current.density.coerceAtLeast(1f)
            val portalW = ((wPx * 0.52f).coerceAtMost(hPx * 0.34f) / density).dp
            val portalH = ((hPx * 0.62f).coerceAtLeast((wPx * 0.52f).coerceAtMost(hPx * 0.34f) * 1.65f) / density).dp
            Box(
                modifier = Modifier
                    .size(width = portalW, height = portalH)
                    .graphicsLayer {
                        alpha = portalCardAlpha.value
                        scaleX = portalCardScaleX.value
                        scaleY = portalCardScaleY.value
                    }
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0A1333), Color(0xFF070C1F))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                VoxlyCobalt.copy(alpha = 0.65f),
                                VoxlyCyan.copy(alpha = 0.45f),
                                VoxlyViolet.copy(alpha = 0.55f),
                                VoxlyCoral.copy(alpha = 0.45f)
                            )
                        ),
                        cornerRadius = CornerRadius(34.dp.toPx(), 34.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
    }
}
