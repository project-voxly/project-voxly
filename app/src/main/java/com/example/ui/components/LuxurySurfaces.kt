package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VoxlyCobalt
import com.example.ui.theme.VoxlyCoral
import com.example.ui.theme.VoxlyCyan
import com.example.ui.theme.VoxlyPeach
import com.example.ui.theme.VoxlyViolet
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared signature Voxly V-ribbon spectrum colors (Cobalt -> Cyan -> Violet -> Coral -> Peach).
 */
val VoxlyPrismColors: List<Color> = listOf(
    VoxlyCobalt,
    VoxlyCyan,
    VoxlyViolet,
    VoxlyCoral,
    VoxlyPeach
)

fun voxlyPrismBrush(alpha: Float = 1f): Brush = Brush.linearGradient(
    colors = VoxlyPrismColors.map { it.copy(alpha = alpha) }
)

/**
 * Luminous diagonal prism border drawn directly from the Voxly ribbon spectrum.
 */
fun Modifier.voxlyPrismBorder(
    width: Dp = 1.6.dp,
    shape: Shape = RoundedCornerShape(28.dp),
    alpha: Float = 0.85f
): Modifier = this.border(
    width = width,
    brush = voxlyPrismBrush(alpha = alpha),
    shape = shape
)

/**
 * Rich layered Voxly Midnight Navy header backdrop with translucent crystal sheen
 * and signature cyan-violet-coral bloom.
 */
fun Modifier.luxuryHeaderBackground(
    accent: Color,
    deepBase: Color = Color(0xFF0A1333),
    midBase: Color = Color(0xFF16214D)
): Modifier = this
    .background(
        Brush.verticalGradient(
            colors = listOf(deepBase, midBase.copy(alpha = 0.96f))
        )
    )
    .drawBehind {
        if (size.width <= 1f || size.height <= 1f) return@drawBehind
        // Top-right ribbon bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.30f), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.18f),
                radius = (size.width * 0.62f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.88f, size.height * 0.18f),
            radius = (size.width * 0.62f).coerceAtLeast(1f)
        )
        // Secondary cyan-cobalt bloom on top-left
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(VoxlyCyan.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.12f, 0f),
                radius = (size.width * 0.50f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.12f, 0f),
            radius = (size.width * 0.50f).coerceAtLeast(1f)
        )
        // Diagonal crystal glass sheen
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.08f),
                    Color.Transparent,
                    VoxlyCoral.copy(alpha = 0.06f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }

/**
 * Delicate Voxly prism gradient hairline separating headers from content.
 */
@Composable
fun LuxuryAccentHairline(
    accent: Color,
    goldHint: Color = VoxlyCyan,
    height: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        VoxlyCobalt.copy(alpha = 0.18f),
                        goldHint.copy(alpha = 0.85f),
                        VoxlyViolet,
                        accent.copy(alpha = 0.92f),
                        VoxlyCoral.copy(alpha = 0.72f),
                        Color.Transparent
                    )
                )
            )
    )
}

/**
 * True multi-orb refractive Liquid Glass background wash harmonized with the Voxly logo:
 * crisp porcelain #F8F9FC (light) or midnight navy #070C1F (dark) with cobalt/cyan/violet/coral orbs.
 */
fun Modifier.liquidGlassBackdrop(
    baseColor: Color,
    primaryOrb: Color = VoxlyCobalt,
    secondaryOrb: Color = VoxlyViolet,
    tertiaryOrb: Color = VoxlyCoral,
    isDark: Boolean
): Modifier = this
    .background(
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(Color(0xFF060B1E), Color(0xFF0B1435), Color(0xFF080E26))
            } else {
                listOf(Color(0xFFF3F6FE), Color(0xFFF8F9FC), Color(0xFFF6F2FA))
            }
        )
    )
    .drawBehind {
        if (size.width <= 1f || size.height <= 1f) return@drawBehind
        val alphaTop = if (isDark) 0.28f else 0.18f
        val alphaMid = if (isDark) 0.22f else 0.14f
        val alphaBot = if (isDark) 0.22f else 0.14f

        // Top-right liquid orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryOrb.copy(alpha = alphaTop), Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.10f),
                radius = (size.width * 0.85f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.86f, size.height * 0.10f),
            radius = (size.width * 0.85f).coerceAtLeast(1f)
        )
        // Mid-left liquid orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryOrb.copy(alpha = alphaMid), Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.44f),
                radius = (size.width * 0.82f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.12f, size.height * 0.44f),
            radius = (size.width * 0.82f).coerceAtLeast(1f)
        )
        // Bottom-right liquid orb (subtle coral-peach warmth from logo bubble)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiaryOrb.copy(alpha = alphaBot), Color.Transparent),
                center = Offset(size.width * 0.80f, size.height * 0.86f),
                radius = (size.width * 0.80f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.80f, size.height * 0.86f),
            radius = (size.width * 0.80f).coerceAtLeast(1f)
        )
        // Frosted crystalline specular veil across the viewport
        drawRect(
            brush = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent,
                        VoxlyCyan.copy(alpha = 0.03f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.46f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.36f)
                    )
                },
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }

/**
 * Animated Liquid Glass backdrop with slow, low-GPU-cost drifting luminous Voxly orbs.
 */
fun Modifier.animatedLiquidGlassBackdrop(
    baseColor: Color,
    primaryOrb: Color = VoxlyCobalt,
    secondaryOrb: Color = VoxlyCyan,
    tertiaryOrb: Color = VoxlyCoral,
    isDark: Boolean
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "liquid_glass_backdrop_drift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_drift_phase"
    )
    this
        .background(
            Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF060B1E), Color(0xFF0B1435), Color(0xFF080E26))
                } else {
                    listOf(Color(0xFFF3F6FE), Color(0xFFF8F9FC), Color(0xFFF6F2FA))
                }
            )
        )
        .drawBehind {
            if (size.width <= 1f || size.height <= 1f) return@drawBehind
            val dx1 = cos(phase.toDouble()).toFloat() * size.width * 0.09f
            val dy1 = sin(phase.toDouble()).toFloat() * size.height * 0.05f
            val dx2 = sin(phase.toDouble() + 1.4).toFloat() * size.width * 0.08f
            val dy2 = cos(phase.toDouble() + 0.9).toFloat() * size.height * 0.06f
            val dx3 = cos(phase.toDouble() + 3.1).toFloat() * size.width * 0.07f
            val dy3 = sin(phase.toDouble() + 2.3).toFloat() * size.height * 0.05f

            val alphaTop = if (isDark) 0.30f else 0.20f
            val alphaMid = if (isDark) 0.24f else 0.16f
            val alphaBot = if (isDark) 0.24f else 0.16f

            val c1 = Offset(size.width * 0.84f + dx1, size.height * 0.12f + dy1)
            val r1 = (size.width * 0.86f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryOrb.copy(alpha = alphaTop), Color.Transparent),
                    center = c1,
                    radius = r1
                ),
                center = c1,
                radius = r1
            )

            val c2 = Offset(size.width * 0.14f + dx2, size.height * 0.44f + dy2)
            val r2 = (size.width * 0.82f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryOrb.copy(alpha = alphaMid), Color.Transparent),
                    center = c2,
                    radius = r2
                ),
                center = c2,
                radius = r2
            )

            val c3 = Offset(size.width * 0.78f + dx3, size.height * 0.84f + dy3)
            val r3 = (size.width * 0.80f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiaryOrb.copy(alpha = alphaBot), Color.Transparent),
                    center = c3,
                    radius = r3
                ),
                center = c3,
                radius = r3
            )

            drawRect(
                brush = Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent,
                            VoxlyViolet.copy(alpha = 0.04f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.48f),
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.36f)
                        )
                    },
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
        }
}

/**
 * Subtle diagonal specular shimmer sweep for hero cards and league banners.
 */
fun Modifier.liquidShimmerOverlay(
    accent: Color = VoxlyCyan,
    durationMillis: Int = 4600,
    peakAlpha: Float = 0.14f
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "liquid_shimmer")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )
    drawWithContent {
        drawContent()
        if (size.width <= 1f || size.height <= 1f) return@drawWithContent
        val startX = size.width * (progress - 0.32f)
        val endX = size.width * (progress + 0.32f)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    accent.copy(alpha = peakAlpha * 0.65f),
                    Color.White.copy(alpha = peakAlpha),
                    VoxlyCoral.copy(alpha = peakAlpha * 0.35f),
                    Color.Transparent
                ),
                start = Offset(startX, 0f),
                end = Offset(endX, size.height)
            )
        )
    }
}

/**
 * Backwards-compatible helper routed straight into the richer Liquid Glass multi-orb wash.
 */
fun Modifier.luxuryAtmosphere(
    baseColor: Color,
    topTint: Color,
    bottomTint: Color = topTint.copy(alpha = 0.65f),
    isDark: Boolean
): Modifier = liquidGlassBackdrop(
    baseColor = baseColor,
    primaryOrb = topTint,
    secondaryOrb = bottomTint,
    tertiaryOrb = if (isDark) VoxlyCyan else VoxlyCoral,
    isDark = isDark
)

/**
 * Frosted translucent Liquid Glass card surface with diagonal specular gloss
 * and crisp double-tone white-to-accent rim border.
 */
fun Modifier.liquidGlassCard(
    isDark: Boolean,
    accent: Color = VoxlyCobalt,
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.25.dp
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.13f),
                    Color(0xFF121C44).copy(alpha = 0.62f),
                    VoxlyCobalt.copy(alpha = 0.08f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.88f),
                    Color(0xFFF8F9FC).copy(alpha = 0.72f),
                    Color.White.copy(alpha = 0.80f)
                )
            }
        )
    )
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.42f),
                    accent.copy(alpha = 0.42f),
                    VoxlyCoral.copy(alpha = 0.22f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.96f),
                    accent.copy(alpha = 0.30f),
                    VoxlyCoral.copy(alpha = 0.18f)
                )
            }
        ),
        shape = shape
    )

/**
 * Luminous metallic gradient rim border for hero containers.
 */
fun Modifier.luxuryMetallicBorder(
    accent: Color,
    width: Dp = 1.4.dp,
    shape: Shape = RoundedCornerShape(22.dp),
    topHighlightAlpha: Float = 0.55f
): Modifier = this.border(
    width = width,
    brush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = topHighlightAlpha),
            accent.copy(alpha = 0.65f),
            VoxlyCoral.copy(alpha = 0.32f)
        )
    ),
    shape = shape
)
