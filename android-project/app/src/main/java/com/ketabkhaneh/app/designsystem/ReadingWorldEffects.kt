package com.ketabkhaneh.app.designsystem

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ketabkhaneh.app.core.EnvironmentTimeResolver
import com.ketabkhaneh.app.database.AnimationIntensity
import com.ketabkhaneh.app.database.EnvironmentTimePhase
import com.ketabkhaneh.app.database.ReadingWorld
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class LayeredParticle(
    val xFraction: Float,
    val yFraction: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val phase: Float,
    val depthLayer: Int // 0 = far, 1 = mid, 2 = near
)

private val DustParticles = List(28) { idx ->
    val layer = idx % 3
    LayeredParticle(
        xFraction = ((idx * 37 + 11) % 97) / 100f,
        yFraction = ((idx * 53 + 19) % 93) / 100f,
        speedFactor = (0.45f + layer * 0.28f) + (idx % 4) * 0.08f,
        sizeDp = 1.0f + layer * 0.75f + (idx % 2) * 0.45f,
        phase = idx * 0.73f,
        depthLayer = layer
    )
}

private val SparklePoints = List(7) { idx ->
    LayeredParticle(
        xFraction = ((idx * 61 + 17) % 88 + 6) / 100f,
        yFraction = ((idx * 47 + 23) % 74 + 8) / 100f,
        speedFactor = 0.8f + (idx % 3) * 0.35f,
        sizeDp = 3.2f + (idx % 3) * 1.1f,
        phase = idx * 1.37f,
        depthLayer = idx % 2
    )
}

private val RainStreaks = List(40) { idx ->
    val layer = idx % 3
    LayeredParticle(
        xFraction = ((idx * 43 + 7) % 99) / 100f,
        yFraction = ((idx * 61 + 13) % 97) / 100f,
        speedFactor = 0.65f + layer * 0.48f + (idx % 5) * 0.11f,
        sizeDp = 8f + layer * 6.5f + (idx % 3) * 2.5f,
        phase = idx * 0.51f,
        depthLayer = layer
    )
}

private val WindowDroplets = List(10) { idx ->
    LayeredParticle(
        xFraction = ((idx * 67 + 9) % 90 + 5) / 100f,
        yFraction = ((idx * 39 + 15) % 85) / 100f,
        speedFactor = 0.22f + (idx % 4) * 0.09f,
        sizeDp = 1.8f + (idx % 3) * 0.8f,
        phase = idx * 1.1f,
        depthLayer = 2
    )
}

private val StarPoints = List(38) { idx ->
    val layer = idx % 3
    LayeredParticle(
        xFraction = ((idx * 41 + 17) % 96) / 100f,
        yFraction = ((idx * 29 + 5) % 68) / 100f,
        speedFactor = 0.4f + layer * 0.3f + (idx % 4) * 0.12f,
        sizeDp = 0.85f + layer * 0.6f,
        phase = idx * 0.94f,
        depthLayer = layer
    )
}

@Composable
fun ReadingWorldBackdrop(
    animationIntensity: AnimationIntensity,
    particlesEnabled: Boolean,
    lightingEffectsEnabled: Boolean,
    rainIntensity: Float,
    reducedMotion: Boolean,
    lightningEnabled: Boolean = false,
    pageTurnTrigger: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val worldConfig = LocalReadingWorldConfig.current
    val globalColors = worldConfig.colors
    val envColors = worldConfig.envColors
    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isResumed = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> false
                else -> isResumed
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activeMotion = animationIntensity != AnimationIntensity.OFF && !reducedMotion && isResumed
    val targetIntensityScale = if (reducedMotion || animationIntensity == AnimationIntensity.OFF) {
        0f
    } else {
        animationIntensity.scale
    }
    val smoothIntensity by animateFloatAsState(
        targetValue = targetIntensityScale,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "anim_intensity"
    )
    val smoothRainIntensity by animateFloatAsState(
        targetValue = rainIntensity.coerceIn(0.25f, 1.0f),
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "rain_intensity"
    )
    val smoothRainNightMix by animateFloatAsState(
        targetValue = if (EnvironmentTimeResolver.isRainyNight(worldConfig.timePhase)) 1f else 0f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "rain_night_mix"
    )
    val smoothClassicWarmthMix by animateFloatAsState(
        targetValue = when (worldConfig.timePhase) {
            EnvironmentTimePhase.DAY -> 0f
            EnvironmentTimePhase.EVENING -> 0.55f
            EnvironmentTimePhase.NIGHT -> 1f
        },
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "classic_warmth_mix"
    )

    // Continuous cyclic phase paused cleanly when off, reduced-motion, or backgrounded
    val animProgress: Float = if (activeMotion) {
        val transition = rememberInfiniteTransition(label = "world_ambient_cycle")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "world_phase"
        )
        value
    } else {
        0.22f
    }

    // Optional interactive literary page-turn shimmer ripple
    val pageTurnAnim = remember { Animatable(0f) }
    LaunchedEffect(pageTurnTrigger) {
        if (pageTurnTrigger > 0 && animationIntensity != AnimationIntensity.OFF && !reducedMotion) {
            pageTurnAnim.snapTo(0f)
            pageTurnAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
            )
        }
    }

    val lightPath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(globalColors.background)
    ) {
        Crossfade(
            targetState = worldConfig.world,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "world_backdrop_crossfade"
        ) { targetWorld ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Restrained canvas glow scaled smoothly so light-mode global text remains legible
                val luminanceScale = if (globalColors.isDark) 1.0f else 0.72f
                val baseGlow = 0.16f * luminanceScale * (0.45f + 0.55f * smoothIntensity)
                val secGlow = 0.10f * luminanceScale * (0.45f + 0.55f * smoothIntensity)

                when (targetWorld) {
                    null -> Unit
                    ReadingWorld.MAGICAL_LIBRARY -> {
                        if (lightingEffectsEnabled) {
                            val flickerA = 0.86f +
                                0.09f * sin(animProgress * 2f * PI.toFloat() * 7f) +
                                0.05f * cos(animProgress * 2f * PI.toFloat() * 13f)
                            val flickerB = 0.88f +
                                0.08f * cos(animProgress * 2f * PI.toFloat() * 5f + 1.1f) +
                                0.04f * sin(animProgress * 2f * PI.toFloat() * 11f)

                            val rayDrift = 0.03f * sin(animProgress * 2f * PI.toFloat())
                            lightPath.reset()
                            lightPath.moveTo(w * (0.58f + rayDrift), 0f)
                            lightPath.lineTo(w * (0.94f + rayDrift), 0f)
                            lightPath.lineTo(w * (0.46f + rayDrift), h * 0.72f)
                            lightPath.lineTo(w * (0.14f + rayDrift), h * 0.72f)
                            lightPath.close()
                            drawPath(
                                path = lightPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        worldConfig.ambientGlowColor.copy(alpha = baseGlow * 0.55f),
                                        Color.Transparent
                                    ),
                                    start = Offset(w * 0.78f, 0f),
                                    end = Offset(w * 0.30f, h * 0.72f)
                                )
                            )

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        worldConfig.ambientGlowColor.copy(alpha = baseGlow * flickerA),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * 0.82f, h * 0.14f),
                                    radius = w * 0.74f
                                ),
                                center = Offset(w * 0.82f, h * 0.14f),
                                radius = w * 0.74f
                            )

                            val shelfSweep = 0.05f * cos(animProgress * 2f * PI.toFloat())
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        worldConfig.secondaryGlowColor.copy(alpha = secGlow * flickerB),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * (0.16f + shelfSweep), h * 0.80f),
                                    radius = w * 0.60f
                                ),
                                center = Offset(w * (0.16f + shelfSweep), h * 0.80f),
                                radius = w * 0.60f
                            )
                        }

                        if (particlesEnabled && activeMotion && smoothIntensity > 0.02f) {
                            val activeDustCount = if (animationIntensity == AnimationIntensity.SUBTLE) 16 else DustParticles.size
                            for (i in 0 until activeDustCount) {
                                val p = DustParticles[i]
                                val y = ((p.yFraction - animProgress * p.speedFactor * 0.42f) % 1f + 1f) % 1f * h
                                val sway = 10f + p.depthLayer * 6f
                                val x = p.xFraction * w + sin(animProgress * 2f * PI.toFloat() * (1f + p.depthLayer * 0.3f) + p.phase) * sway
                                val depthAlpha = 0.45f + p.depthLayer * 0.25f
                                val twinkle = 0.4f + 0.6f * (0.5f + 0.5f * sin(animProgress * 4f * PI.toFloat() + p.phase))
                                val alpha = (0.28f * depthAlpha * twinkle * smoothIntensity).coerceIn(0f, 0.36f)
                                drawCircle(
                                    color = envColors.primaryGold.copy(alpha = alpha),
                                    radius = p.sizeDp.dp.toPx(),
                                    center = Offset(x, y)
                                )
                            }

                            if (animationIntensity == AnimationIntensity.FULL) {
                                SparklePoints.forEach { sp ->
                                    val pulse = sin(animProgress * 6f * PI.toFloat() + sp.phase)
                                    if (pulse > 0.72f) {
                                        val norm = ((pulse - 0.72f) / 0.28f) * smoothIntensity
                                        drawDelicateSparkle(
                                            center = Offset(sp.xFraction * w, sp.yFraction * h),
                                            radiusPx = sp.sizeDp.dp.toPx() * (0.7f + 0.3f * norm),
                                            color = envColors.primaryGold.copy(alpha = (norm * 0.30f).coerceIn(0f, 0.32f))
                                        )
                                    }
                                }
                            }
                        }

                        if (pageTurnAnim.value in 0.01f..0.99f) {
                            val t = pageTurnAnim.value
                            val arcAlpha = sin(t * PI.toFloat()) * 0.16f
                            val sweepX = w * (1f - t)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(envColors.primaryGold.copy(alpha = arcAlpha), Color.Transparent),
                                    center = Offset(sweepX, h * 0.42f),
                                    radius = w * 0.42f
                                ),
                                center = Offset(sweepX, h * 0.42f),
                                radius = w * 0.42f
                            )
                        }
                    }

                    ReadingWorld.RAINY_READING_ROOM -> {
                        val skyTone = lerp(Color(0xFF93B3D0), Color(0xFF28415E), smoothRainNightMix)
                        val cloudTone = lerp(Color(0xFF7B93AB), Color(0xFF3E5670), smoothRainNightMix)
                        val streakTint = lerp(Color(0xFFBFD4E8), Color(0xFF9FBBD8), smoothRainNightMix)

                        if (lightingEffectsEnabled) {
                            val cloudShift = 0.08f * sin(animProgress * 2f * PI.toFloat())
                            val skyPulse = 0.88f + 0.12f * cos(animProgress * 4f * PI.toFloat())

                            // Upper window overcast sky gradient (Day cloudy daylight <-> Night cloudy blue-gray)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        skyTone.copy(alpha = baseGlow * 1.05f * skyPulse),
                                        Color.Transparent,
                                        worldConfig.secondaryGlowColor.copy(alpha = secGlow * 1.15f)
                                    )
                                )
                            )

                            // Day: diffused sun softly hidden behind gray-blue clouds; Night: subtle moon behind clouds
                            val celestialCenter = Offset(w * (0.28f + cloudShift * 0.35f), h * 0.12f)
                            val celestialColor = lerp(Color(0xFFF3E7C8), Color(0xFFD6E5F7), smoothRainNightMix)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        celestialColor.copy(alpha = baseGlow * (0.68f - 0.18f * smoothRainNightMix)),
                                        Color.Transparent
                                    ),
                                    center = celestialCenter,
                                    radius = w * 0.34f
                                ),
                                center = celestialCenter,
                                radius = w * 0.34f
                            )
                            if (smoothRainNightMix > 0.25f) {
                                drawCircle(
                                    color = Color(0xFFE7EFFA).copy(alpha = 0.14f * smoothRainNightMix),
                                    radius = 16.dp.toPx(),
                                    center = celestialCenter
                                )
                            }

                            // Moving natural gray-blue cloud banks partially veiling sun or moon
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        cloudTone.copy(alpha = baseGlow * 0.72f),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * (0.36f + cloudShift), h * 0.14f),
                                    radius = w * 0.76f
                                ),
                                center = Offset(w * (0.36f + cloudShift), h * 0.14f),
                                radius = w * 0.76f
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        cloudTone.copy(alpha = baseGlow * 0.52f),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * (0.70f - cloudShift * 0.7f), h * 0.19f),
                                    radius = w * 0.54f
                                ),
                                center = Offset(w * (0.70f - cloudShift * 0.7f), h * 0.19f),
                                radius = w * 0.54f
                            )

                            // Cozy warm interior amber reading-lamp contrast lower-right
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        worldConfig.secondaryGlowColor.copy(alpha = secGlow * 1.25f),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * 0.86f, h * 0.78f),
                                    radius = w * 0.58f
                                ),
                                center = Offset(w * 0.86f, h * 0.78f),
                                radius = w * 0.58f
                            )
                        }

                        if (particlesEnabled && activeMotion && smoothIntensity > 0.02f) {
                            val maxStreaks = (RainStreaks.size * smoothRainIntensity).toInt().coerceAtLeast(10)
                            val count = if (animationIntensity == AnimationIntensity.SUBTLE) (maxStreaks * 0.6f).toInt() else maxStreaks
                            for (i in 0 until count) {
                                val p = RainStreaks[i]
                                val yStart = ((p.yFraction + animProgress * p.speedFactor * 3.8f) % 1f) * h
                                val xStart = ((p.xFraction - animProgress * (0.14f + p.depthLayer * 0.05f)) % 1f + 1f) % 1f * w
                                val len = p.sizeDp.dp.toPx()
                                val depthFactor = 0.45f + p.depthLayer * 0.28f
                                val streakAlpha = (0.18f * depthFactor * smoothIntensity * smoothRainIntensity)
                                    .coerceIn(0.02f, 0.24f)
                                val strokePx = (0.65f + p.depthLayer * 0.35f).dp.toPx()

                                drawLine(
                                    color = streakTint.copy(alpha = streakAlpha),
                                    start = Offset(xStart, yStart),
                                    end = Offset(xStart - len * 0.18f, yStart + len),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                            }

                            val dropletCount = if (animationIntensity == AnimationIntensity.SUBTLE) 5 else WindowDroplets.size
                            for (i in 0 until dropletCount) {
                                val d = WindowDroplets[i]
                                val progress = (d.yFraction + animProgress * d.speedFactor * 1.4f) % 1f
                                val dy = progress * h
                                val dx = d.xFraction * w + sin(progress * 6f * PI.toFloat() + d.phase) * 3.5f
                                val dropAlpha = (0.15f * smoothIntensity * smoothRainIntensity).coerceIn(0f, 0.20f)
                                drawCircle(
                                    color = streakTint.copy(alpha = dropAlpha),
                                    radius = d.sizeDp.dp.toPx(),
                                    center = Offset(dx, dy)
                                )
                            }

                            if (lightningEnabled) {
                                val wave = sin(animProgress * 2f * PI.toFloat() * 2f + 0.8f)
                                if (wave > 0.992f) {
                                    val flashAlpha = ((wave - 0.992f) / 0.008f) * 0.085f * smoothIntensity
                                    drawRect(color = Color(0xFFDCEBFF).copy(alpha = flashAlpha))
                                }
                            }
                        }
                    }

                    ReadingWorld.CLASSIC_STUDY -> {
                        if (lightingEffectsEnabled) {
                            val breath = 0.90f + 0.10f * sin(animProgress * 2f * PI.toFloat())
                            val windowShift = 0.04f * cos(animProgress * 2f * PI.toFloat())
                            // Day = softer natural window beam; Evening = richer warm lamp; Night = dim calm amber
                            val dayWindowAlpha = (1f - smoothClassicWarmthMix) * baseGlow * 0.85f
                            val lampColor = lerp(Color(0xFFDDC8A2), Color(0xFFCCA35E), smoothClassicWarmthMix)
                            val lampStrength = when {
                                smoothClassicWarmthMix < 0.3f -> 0.85f
                                smoothClassicWarmthMix < 0.75f -> 1.25f
                                else -> 0.95f
                            }

                            if (dayWindowAlpha > 0.01f) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xFFE7D8BC).copy(alpha = dayWindowAlpha), Color.Transparent),
                                        center = Offset(w * (0.78f - windowShift), h * 0.14f),
                                        radius = w * 0.72f
                                    ),
                                    center = Offset(w * (0.78f - windowShift), h * 0.14f),
                                    radius = w * 0.72f
                                )
                            }

                            // Warm desk lamp cone
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        lampColor.copy(alpha = baseGlow * lampStrength * breath),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * (0.22f + windowShift), h * 0.18f),
                                    radius = w * 0.78f
                                ),
                                center = Offset(w * (0.22f + windowShift), h * 0.18f),
                                radius = w * 0.78f
                            )

                            // Subtle polished wood-surface warm sheen near lower canvas
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        worldConfig.secondaryGlowColor.copy(alpha = secGlow * 0.85f)
                                    ),
                                    startY = h * 0.68f,
                                    endY = h
                                ),
                                topLeft = Offset(0f, h * 0.68f),
                                size = Size(w, h * 0.32f)
                            )

                            // Gentle peripheral academic shadow vignette
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = (0.08f + 0.10f * smoothClassicWarmthMix) * luminanceScale)
                                    ),
                                    center = Offset(w * 0.5f, h * 0.48f),
                                    radius = maxOf(w, h) * 0.85f
                                ),
                                center = Offset(w * 0.5f, h * 0.48f),
                                radius = maxOf(w, h) * 0.85f
                            )
                        }
                    }

                    ReadingWorld.NIGHT_OBSERVATORY -> {
                        if (lightingEffectsEnabled) {
                            val nebulaX = 0.52f + 0.08f * sin(animProgress * 2f * PI.toFloat())
                            val moonBreath = 0.88f + 0.12f * cos(animProgress * 4f * PI.toFloat())

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        worldConfig.ambientGlowColor.copy(alpha = baseGlow * 1.12f * moonBreath),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * nebulaX, h * 0.18f),
                                    radius = w * 0.86f
                                ),
                                center = Offset(w * nebulaX, h * 0.18f),
                                radius = w * 0.86f
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        worldConfig.secondaryGlowColor.copy(alpha = secGlow * 0.9f),
                                        Color.Transparent
                                    ),
                                    center = Offset(w * (0.20f - nebulaX * 0.06f), h * 0.34f),
                                    radius = w * 0.55f
                                ),
                                center = Offset(w * (0.20f - nebulaX * 0.06f), h * 0.34f),
                                radius = w * 0.55f
                            )
                        }

                        if (particlesEnabled) {
                            val starCount = if (animationIntensity == AnimationIntensity.SUBTLE) 22 else StarPoints.size
                            for (i in 0 until starCount) {
                                val star = StarPoints[i]
                                val drift = if (activeMotion) animProgress * 0.045f * star.speedFactor * smoothIntensity else 0f
                                val x = ((star.xFraction + drift) % 1f) * w
                                val y = star.yFraction * h
                                val twinkle = if (activeMotion) {
                                    0.32f + 0.68f * (0.5f + 0.5f * sin(animProgress * 6f * PI.toFloat() * (0.8f + star.depthLayer * 0.25f) + star.phase))
                                } else {
                                    0.52f
                                }
                                val starColor = if (star.depthLayer == 2) worldConfig.secondaryGlowColor else worldConfig.ambientGlowColor
                                val starAlpha = (0.40f * twinkle * (0.45f + 0.55f * smoothIntensity)).coerceIn(0f, 0.48f)
                                drawCircle(
                                    color = starColor.copy(alpha = starAlpha),
                                    radius = star.sizeDp.dp.toPx(),
                                    center = Offset(x, y)
                                )
                            }

                            if (activeMotion && animationIntensity == AnimationIntensity.FULL) {
                                val window = (animProgress * 3f) % 1f
                                if (window < 0.09f) {
                                    val t = window / 0.09f
                                    val startX = w * (0.78f - t * 0.34f)
                                    val startY = h * (0.08f + t * 0.14f)
                                    val tailLen = 34.dp.toPx() * sin(t * PI.toFloat())
                                    val alpha = sin(t * PI.toFloat()) * 0.38f * smoothIntensity
                                    drawLine(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                worldConfig.secondaryGlowColor.copy(alpha = alpha),
                                                Color.Transparent
                                            ),
                                            start = Offset(startX, startY),
                                            end = Offset(startX + tailLen, startY - tailLen * 0.42f)
                                        ),
                                        start = Offset(startX, startY),
                                        end = Offset(startX + tailLen, startY - tailLen * 0.42f),
                                        strokeWidth = 1.4.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        content()
    }
}

/**
 * Lightweight atmospheric overlay layered subtly over the Home & Showcase hero artwork
 * driven exclusively by the world's fixed identity and local environmental time state.
 */
@Composable
fun HeroAtmosphereOverlay(
    animationIntensity: AnimationIntensity,
    particlesEnabled: Boolean,
    lightingEffectsEnabled: Boolean,
    rainIntensity: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val worldConfig = LocalReadingWorldConfig.current
    val envColors = worldConfig.envColors
    val activeMotion = animationIntensity != AnimationIntensity.OFF && !reducedMotion

    val animProgress: Float = if (activeMotion) {
        val transition = rememberInfiniteTransition(label = "hero_atmosphere")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 11000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "hero_phase"
        )
        value
    } else {
        0.2f
    }

    val activeWorld = worldConfig.world ?: return
    if (!activeMotion && !lightingEffectsEnabled) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val intensityScale = if (activeMotion) animationIntensity.scale else 0.4f

        when (activeWorld) {
            ReadingWorld.MAGICAL_LIBRARY -> {
                if (lightingEffectsEnabled) {
                    val glowPulse = 0.85f + 0.15f * sin(animProgress * 2f * PI.toFloat() * 4f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(envColors.primaryGold.copy(alpha = 0.16f * glowPulse), Color.Transparent),
                            center = Offset(w * 0.25f, h * 0.28f),
                            radius = w * 0.55f
                        ),
                        center = Offset(w * 0.25f, h * 0.28f),
                        radius = w * 0.55f
                    )
                }
                if (particlesEnabled && activeMotion) {
                    for (i in 0 until 10) {
                        val p = DustParticles[i]
                        val y = ((p.yFraction - animProgress * p.speedFactor * 0.55f) % 1f + 1f) % 1f * h
                        val x = p.xFraction * w + sin(animProgress * 2f * PI.toFloat() + p.phase) * 8f
                        drawCircle(
                            color = envColors.primaryGold.copy(alpha = 0.30f * intensityScale),
                            radius = (1.1f + (i % 2) * 0.6f).dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
            }

            ReadingWorld.RAINY_READING_ROOM -> {
                val isNight = EnvironmentTimeResolver.isRainyNight(worldConfig.timePhase)
                if (lightingEffectsEnabled) {
                    val cloudShift = 0.05f * sin(animProgress * 2f * PI.toFloat())
                    val haloColor = if (isNight) Color(0xFFD5E4F7) else Color(0xFFF3E7C8)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(haloColor.copy(alpha = if (isNight) 0.12f else 0.14f), Color.Transparent),
                            center = Offset(w * (0.24f + cloudShift), h * 0.22f),
                            radius = w * 0.42f
                        ),
                        center = Offset(w * (0.24f + cloudShift), h * 0.22f),
                        radius = w * 0.42f
                    )
                }
                if (particlesEnabled && activeMotion) {
                    val streakCount = (16 * rainIntensity).toInt().coerceAtLeast(6)
                    for (i in 0 until streakCount) {
                        val p = RainStreaks[i]
                        val yStart = ((p.yFraction + animProgress * p.speedFactor * 4.5f) % 1f) * h
                        val xStart = ((p.xFraction - animProgress * 0.22f) % 1f + 1f) % 1f * w
                        val len = 10.dp.toPx()
                        drawLine(
                            color = Color(0xFFD5E4F3).copy(alpha = (if (isNight) 0.20f else 0.24f) * intensityScale * rainIntensity),
                            start = Offset(xStart, yStart),
                            end = Offset(xStart - len * 0.2f, yStart + len),
                            strokeWidth = 0.9.dp.toPx()
                        )
                    }
                }
            }

            ReadingWorld.CLASSIC_STUDY -> {
                if (lightingEffectsEnabled) {
                    val breath = 0.85f + 0.15f * cos(animProgress * 2f * PI.toFloat())
                    val phaseTint = when (worldConfig.timePhase) {
                        EnvironmentTimePhase.DAY -> Color(0xFFE7D8BC)
                        EnvironmentTimePhase.EVENING -> Color(0xFFD8A054)
                        EnvironmentTimePhase.NIGHT -> Color(0xFFBE8D4B)
                    }
                    val centerX = if (worldConfig.timePhase == EnvironmentTimePhase.DAY) w * 0.24f else w * 0.78f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(phaseTint.copy(alpha = 0.15f * breath), Color.Transparent),
                            center = Offset(centerX, h * 0.24f),
                            radius = w * 0.58f
                        ),
                        center = Offset(centerX, h * 0.24f),
                        radius = w * 0.58f
                    )
                }
            }

            ReadingWorld.NIGHT_OBSERVATORY -> {
                if (particlesEnabled && activeMotion) {
                    for (i in 0 until 14) {
                        val s = StarPoints[i]
                        val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(animProgress * 6f * PI.toFloat() + s.phase))
                        drawCircle(
                            color = Color(0xFFEAF0FF).copy(alpha = 0.36f * twinkle * intensityScale),
                            radius = (0.9f + (i % 2) * 0.5f).dp.toPx(),
                            center = Offset(s.xFraction * w, s.yFraction * h * 0.75f)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawDelicateSparkle(
    center: Offset,
    radiusPx: Float,
    color: Color
) {
    drawLine(
        color = color,
        start = Offset(center.x - radiusPx, center.y),
        end = Offset(center.x + radiusPx, center.y),
        strokeWidth = 0.9f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y - radiusPx),
        end = Offset(center.x, center.y + radiusPx),
        strokeWidth = 0.9f,
        cap = StrokeCap.Round
    )
}
