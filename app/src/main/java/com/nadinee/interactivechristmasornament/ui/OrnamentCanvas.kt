package com.nadinee.interactivechristmasornament.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.nadinee.interactivechristmasornament.model.OrnamentColor
import com.nadinee.interactivechristmasornament.model.OrnamentConfig
import com.nadinee.interactivechristmasornament.model.OrnamentDecoration
import com.nadinee.interactivechristmasornament.model.OrnamentFinish
import com.nadinee.interactivechristmasornament.model.OrnamentPattern
import com.nadinee.interactivechristmasornament.model.OrnamentShape
import com.nadinee.interactivechristmasornament.ui.theme.CreamInk
import com.nadinee.interactivechristmasornament.ui.theme.GoldAccent
import com.nadinee.interactivechristmasornament.ui.theme.GoldBright
import com.nadinee.interactivechristmasornament.ui.theme.GoldDeep
import com.nadinee.interactivechristmasornament.ui.theme.GoldLight
import com.nadinee.interactivechristmasornament.ui.theme.GoldShadow
import com.nadinee.interactivechristmasornament.ui.theme.VelvetCrimson
import com.nadinee.interactivechristmasornament.ui.theme.VelvetLuxury
import com.nadinee.interactivechristmasornament.ui.theme.WorkshopDeep
import com.nadinee.interactivechristmasornament.ui.theme.WorkshopGlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private class SnowflakeParticle(
    var x: Float,
    var y: Float,
    val radius: Float,
    val speed: Float,
    val drift: Float,
    val alpha: Float
)

private class SparkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val decay: Float,
    val size: Float,
    val isGold: Boolean
)

private class BokehLight(
    val xFrac: Float,
    val yFrac: Float,
    val radiusFrac: Float,
    val color: Color
)

private class OrnamentPhysicsState {
    var rotation: Float = 0.25f
    var angularVelocity: Float = 0.004f
    var isDragging: Boolean = false
    var wobblePhase: Float = 0f
    var wobbleAmp: Float = 0f
    var glowIntensity: Float = 0f
    var elapsed: Float = 0f
    var snowInitialized: Boolean = false
    var lastW: Float = 0f
    var lastH: Float = 0f

    val sparks = mutableListOf<SparkParticle>()
    val snowflakes = mutableListOf<SnowflakeParticle>()
    val rng = Random(2026)

    val bokehLights = listOf(
        BokehLight(0.14f, 0.18f, 0.07f, Color(0x24E9C349)),
        BokehLight(0.86f, 0.22f, 0.09f, Color(0x1CE9C349)),
        BokehLight(0.20f, 0.76f, 0.08f, Color(0x47126B49)),
        BokehLight(0.83f, 0.72f, 0.075f, Color(0x1FE9C349)),
        BokehLight(0.50f, 0.14f, 0.105f, Color(0x17E9C349))
    )

    fun ensureSnow(width: Float, height: Float) {
        if (width <= 0f || height <= 0f) return
        if (!snowInitialized || abs(width - lastW) > 80f || abs(height - lastH) > 80f) {
            snowflakes.clear()
            repeat(32) {
                snowflakes.add(
                    SnowflakeParticle(
                        x = rng.nextFloat() * width,
                        y = rng.nextFloat() * height,
                        radius = 1.2f + rng.nextFloat() * 2.4f,
                        speed = 0.35f + rng.nextFloat() * 0.65f,
                        drift = (rng.nextFloat() - 0.5f) * 0.35f,
                        alpha = 0.25f + rng.nextFloat() * 0.55f
                    )
                )
            }
            snowInitialized = true
            lastW = width
            lastH = height
        }
    }

    fun triggerPulse(strength: Float, spinBoost: Float = 0f, centerX: Float = lastW / 2f, centerY: Float = lastH / 2f) {
        glowIntensity = min(1f, glowIntensity + strength)
        wobbleAmp = max(wobbleAmp, 0.095f * strength)
        if (spinBoost != 0f) {
            angularVelocity = spinBoost
        }
        val count = (18 * strength).toInt().coerceAtLeast(6)
        val cx = if (centerX > 0f) centerX else 180f
        val cy = if (centerY > 0f) centerY else 180f
        val scale = (min(lastW, lastH) / 300f).coerceIn(0.6f, 1.8f)
        repeat(count) {
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = (1.6f + rng.nextFloat() * 4.2f) * scale
            sparks.add(
                SparkParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 44f * scale,
                    y = cy + (rng.nextFloat() - 0.5f) * 44f * scale,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.9f * scale,
                    life = 1f,
                    decay = 0.018f + rng.nextFloat() * 0.022f,
                    size = (2.0f + rng.nextFloat() * 3.0f) * scale,
                    isGold = rng.nextFloat() > 0.28f
                )
            )
        }
        if (sparks.size > 90) {
            sparks.subList(0, sparks.size - 90).clear()
        }
    }

    fun step(dtScale: Float, snowEnabled: Boolean) {
        elapsed += 0.016f * dtScale
        if (!isDragging) {
            rotation += angularVelocity * dtScale
            val damping = Math.pow(0.965, dtScale.toDouble()).toFloat()
            angularVelocity *= damping
            if (abs(angularVelocity) < 0.0022f) {
                angularVelocity = if (angularVelocity >= 0f) 0.0022f else -0.0022f
            }
        }
        if (wobbleAmp > 0.001f) {
            wobblePhase += 0.24f * dtScale
            wobbleAmp *= Math.pow(0.94, dtScale.toDouble()).toFloat()
        }
        if (glowIntensity > 0.001f) {
            glowIntensity *= Math.pow(0.955, dtScale.toDouble()).toFloat()
        }
        if (snowEnabled && lastW > 0f && lastH > 0f) {
            for (s in snowflakes) {
                s.y += s.speed * dtScale * (lastH / 320f).coerceIn(0.8f, 1.8f)
                s.x += (s.drift + sin(elapsed + s.y * 0.02f) * 0.18f) * dtScale
                if (s.y > lastH + 8f) {
                    s.y = -8f
                    s.x = rng.nextFloat() * lastW
                }
                if (s.x < -6f) s.x = lastW + 4f
                if (s.x > lastW + 6f) s.x = -4f
            }
        }
        val iter = sparks.iterator()
        while (iter.hasNext()) {
            val sp = iter.next()
            sp.x += sp.vx * dtScale
            sp.y += sp.vy * dtScale
            sp.vy += 0.04f * dtScale
            sp.life -= sp.decay * dtScale
            if (sp.life <= 0f) iter.remove()
        }
    }
}

@Composable
fun InteractiveOrnamentCanvas(
    config: OrnamentConfig,
    snowEnabled: Boolean,
    pulseToken: Int,
    pulseStrength: Float,
    spinBoost: Float,
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    val physics = remember { OrnamentPhysicsState() }
    var frameTick by remember { mutableIntStateOf(0) }
    var lastPulseHandled by remember { mutableIntStateOf(pulseToken) }
    var currentGlow by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(pulseToken) {
        if (pulseToken != lastPulseHandled) {
            lastPulseHandled = pulseToken
            physics.triggerPulse(
                strength = pulseStrength,
                spinBoost = spinBoost,
                centerX = physics.lastW / 2f,
                centerY = physics.lastH / 2f
            )
        }
    }

    LaunchedEffect(snowEnabled) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dtScale = if (lastNanos == 0L) {
                    1f
                } else {
                    ((nanos - lastNanos) / 16_666_667f).coerceIn(0.4f, 2.5f)
                }
                lastNanos = nanos
                physics.step(dtScale, snowEnabled)
                currentGlow = physics.glowIntensity
                frameTick++
            }
        }
    }

    Canvas(
        modifier = modifier
            .semantics { contentDescription = contentDescriptionText }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    physics.isDragging = true
                    var dragDist = 0f
                    var lastDragDelta = 0f
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            break
                        }
                        val delta = change.positionChange()
                        if (abs(delta.x) > 0.2f || abs(delta.y) > 0.2f) {
                            change.consume()
                        }
                        dragDist += abs(delta.x) + abs(delta.y)
                        val deltaAngle = delta.x * 0.011f
                        physics.rotation += deltaAngle
                        lastDragDelta = deltaAngle * 0.85f
                        physics.angularVelocity = lastDragDelta
                    }
                    physics.isDragging = false
                    if (dragDist < 18f) {
                        physics.triggerPulse(
                            strength = 1.0f,
                            centerX = down.position.x,
                            centerY = down.position.y
                        )
                    } else if (abs(lastDragDelta) < 0.002f) {
                        physics.angularVelocity = 0.003f
                    }
                }
            }
    ) {
        // Consume frameTick to force redraw each frame
        val tick = frameTick
        @Suppress("UNUSED_EXPRESSION")
        tick

        val w = size.width
        val h = size.height
        physics.ensureSnow(w, h)

        val cx = w / 2f
        val cy = h / 2f - h * 0.015f
        val unit = min(w, h) / 292f

        // Background radial emerald-to-obsidian glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(WorkshopGlow, WorkshopDeep),
                center = Offset(cx, cy),
                radius = max(w, h) * 0.68f
            )
        )

        // Bokeh lights
        physics.bokehLights.forEachIndexed { idx, b ->
            val pulse = 0.85f + sin(physics.elapsed * 1.4f + idx) * 0.15f
            drawCircle(
                color = b.color,
                radius = min(w, h) * b.radiusFrac * pulse,
                center = Offset(w * b.xFrac, h * b.yFrac)
            )
        }

        // Snowflakes
        if (snowEnabled) {
            for (s in physics.snowflakes) {
                drawCircle(
                    color = CreamInk.copy(alpha = s.alpha),
                    radius = s.radius,
                    center = Offset(s.x, s.y)
                )
            }
        }

        // Warm golden aura pulsing behind the ornament
        val baseGlow = (0.18f + currentGlow * 0.52f + sin(physics.elapsed * 2f) * 0.04f).coerceIn(0f, 0.85f)
        val auraRadius = (138f + currentGlow * 28f) * unit
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GoldLight.copy(alpha = baseGlow),
                    GoldAccent.copy(alpha = baseGlow * 0.35f),
                    Color.Transparent
                ),
                center = Offset(cx, cy + 12f * unit),
                radius = auraRadius
            ),
            radius = auraRadius * 1.15f,
            center = Offset(cx, cy + 12f * unit)
        )

        // Hanging string pivot wobble transform
        val pivotY = 8f * unit
        val wobbleDegrees = Math.toDegrees((sin(physics.wobblePhase) * physics.wobbleAmp).toDouble()).toFloat()
        rotate(degrees = wobbleDegrees, pivot = Offset(cx, pivotY)) {
            drawOrnamentBody(
                cx = cx,
                cy = cy,
                unit = unit,
                config = config,
                rotation = physics.rotation,
                elapsed = physics.elapsed,
                stringTopY = 0f,
                includeGlitter = true
            )
        }

        // Interactive sparks
        for (sp in physics.sparks) {
            val baseColor = if (sp.isGold) GoldLight else CreamInk
            drawCircle(
                color = baseColor.copy(alpha = sp.life.coerceIn(0f, 1f)),
                radius = (sp.size * sp.life).coerceAtLeast(0.5f),
                center = Offset(sp.x, sp.y)
            )
        }
    }
}

@Composable
fun OrnamentThumbnail(
    config: OrnamentConfig,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f + h * 0.04f
        val unit = min(w, h) / 260f

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(WorkshopGlow, WorkshopDeep),
                center = Offset(cx, cy),
                radius = max(w, h) * 0.72f
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldLight.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, cy),
                radius = min(w, h) * 0.46f
            ),
            radius = min(w, h) * 0.46f,
            center = Offset(cx, cy)
        )

        drawOrnamentBody(
            cx = cx,
            cy = cy,
            unit = unit,
            config = config,
            rotation = 0.22f,
            elapsed = 0.5f,
            stringTopY = 0f,
            includeGlitter = true
        )
    }
}

private fun DrawScope.drawOrnamentBody(
    cx: Float,
    cy: Float,
    unit: Float,
    config: OrnamentConfig,
    rotation: Float,
    elapsed: Float,
    stringTopY: Float,
    includeGlitter: Boolean
) {
    val colorObj = config.color
    val isGlass = config.finish == OrnamentFinish.GLOSSY || config.finish == OrnamentFinish.FROSTED

    // Bell clapper
    if (config.shape == OrnamentShape.BELL) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldBright, GoldAccent, GoldDeep),
                center = Offset(cx - 3f * unit, cy + 90f * unit),
                radius = 16f * unit
            ),
            radius = 11f * unit,
            center = Offset(cx, cy + 94f * unit)
        )
    }

    // Luxury bottom crystal diamond drop
    if (config.decoration == OrnamentDecoration.LUXURY && config.shape != OrnamentShape.BELL) {
        val botY = if (config.shape == OrnamentShape.SPHERE) cy + 96f * unit else cy + 93f * unit
        drawLine(
            color = GoldLight,
            start = Offset(cx, botY),
            end = Offset(cx, botY + 14f * unit),
            strokeWidth = 1.6f * unit
        )
        val dropPath = Path().apply {
            moveTo(cx, botY + 12f * unit)
            lineTo(cx + 6.5f * unit, botY + 21f * unit)
            lineTo(cx, botY + 32f * unit)
            lineTo(cx - 6.5f * unit, botY + 21f * unit)
            close()
        }
        drawPath(path = dropPath, color = GoldBright)
    }

    val shapePath = buildOrnamentPath(cx, cy, unit, config.shape)

    clipPath(shapePath) {
        val boxLeft = cx - 110f * unit
        val boxTop = cy - 110f * unit
        val boxSize = Size(220f * unit, 240f * unit)

        // Blown glass interior bokeh & back-wall pattern
        if (isGlass) {
            val innerAlpha = if (config.finish == OrnamentFinish.GLOSSY) 0.52f else 0.32f
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldBright.copy(alpha = 0.38f * innerAlpha),
                        Color(0xFF0E3B2C).copy(alpha = 0.50f * innerAlpha),
                        WorkshopDeep.copy(alpha = 0.88f * innerAlpha)
                    ),
                    center = Offset(cx + 18f * unit, cy + 20f * unit),
                    radius = 86f * unit
                ),
                topLeft = Offset(boxLeft, boxTop),
                size = boxSize
            )
            drawPatternPass(cx, cy, unit, config.pattern, colorObj, rotation, isBackWall = true)
        }

        // Main spherical gradient
        val baseAlpha = when (config.finish) {
            OrnamentFinish.GLOSSY -> 0.64f
            OrnamentFinish.FROSTED -> 0.78f
            OrnamentFinish.MATTE, OrnamentFinish.GLITTER -> 1.0f
        }
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to colorObj.lightColor.copy(alpha = baseAlpha),
                    0.48f to colorObj.baseColor.copy(alpha = baseAlpha),
                    1.0f to colorObj.darkColor.copy(alpha = baseAlpha)
                ),
                center = Offset(cx - 30f * unit, cy - 28f * unit),
                radius = 118f * unit
            ),
            topLeft = Offset(boxLeft, boxTop),
            size = boxSize
        )

        // Finish overlays
        when (config.finish) {
            OrnamentFinish.FROSTED -> {
                drawRect(
                    color = Color(0xFFF5FAFF).copy(alpha = 0.22f),
                    topLeft = Offset(boxLeft, boxTop),
                    size = boxSize
                )
            }
            OrnamentFinish.MATTE -> {
                drawRect(
                    color = Color(0xFF081410).copy(alpha = 0.14f),
                    topLeft = Offset(boxLeft, boxTop),
                    size = boxSize
                )
            }
            OrnamentFinish.GLITTER, OrnamentFinish.GLOSSY -> Unit
        }

        // Front-wall rotating pattern
        drawPatternPass(cx, cy, unit, config.pattern, colorObj, rotation, isBackWall = false)

        // Twinkling glitter finish specks
        if (config.finish == OrnamentFinish.GLITTER && includeGlitter) {
            for (i in 0 until 48) {
                val theta = (i * 1.7f + rotation * 1.2f) % (2f * PI.toFloat())
                val cosT = cos(theta)
                if (cosT < 0f) continue
                val gx = cx + sin(theta) * (20f + (i * 13) % 62) * unit
                val gy = cy + (-60f + ((i * 29) % 145)) * unit
                val twinkle = 0.25f + 0.75f * abs(sin(elapsed * 4f + i))
                drawCircle(
                    color = Color(0xFFFFF5D2).copy(alpha = (twinkle * cosT).coerceIn(0f, 1f)),
                    radius = 1.45f * unit,
                    center = Offset(gx, gy)
                )
            }
        }

        // Classic & Luxury surface decorations
        when (config.decoration) {
            OrnamentDecoration.MINIMAL -> Unit
            OrnamentDecoration.CLASSIC -> {
                val bandRect = Rect(
                    left = cx - 86f * unit,
                    top = cy + 12f * unit - 15f * unit,
                    right = cx + 86f * unit,
                    bottom = cy + 12f * unit + 15f * unit
                )
                drawArc(
                    color = GoldLight.copy(alpha = 0.78f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = bandRect.topLeft,
                    size = bandRect.size,
                    style = Stroke(width = 1.8f * unit)
                )
                drawSwagGarland(cx, cy - 28f * unit, 72f * unit, 16f * unit, GoldLight.copy(alpha = 0.65f), false, unit)
            }
            OrnamentDecoration.LUXURY -> {
                drawSwagGarland(cx, cy - 32f * unit, 74f * unit, 20f * unit, GoldBright, true, unit)
                drawSwagGarland(cx, cy + 36f * unit, 72f * unit, 18f * unit, GoldBright, true, unit)

                val bandRect = Rect(
                    left = cx - 86f * unit,
                    top = cy + 12f * unit - 16f * unit,
                    right = cx + 86f * unit,
                    bottom = cy + 12f * unit + 16f * unit
                )
                drawArc(
                    color = GoldLight.copy(alpha = 0.90f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = bandRect.topLeft,
                    size = bandRect.size,
                    style = Stroke(width = 2.4f * unit)
                )

                for (i in 0 until 6) {
                    val theta = (i / 6f) * 2f * PI.toFloat() + rotation
                    val cosT = cos(theta)
                    if (cosT <= 0f) continue
                    val mx = cx + sin(theta) * 82f * unit
                    val my = cy + (12f + cosT * 14f) * unit
                    withTransform({
                        translate(mx, my)
                        scale(scaleX = max(0.35f, cosT), scaleY = 1f, pivot = Offset.Zero)
                    }) {
                        drawCircle(color = GoldBright, radius = 5.5f * unit, center = Offset.Zero)
                        drawCircle(
                            color = if (i % 2 == 0) OrnamentColor.RED.baseColor else Color(0xFFFFF8E1),
                            radius = 3.2f * unit,
                            center = Offset.Zero
                        )
                    }
                }
            }
        }

        // Specular highlight
        val specAlpha = when (config.finish) {
            OrnamentFinish.GLOSSY -> 0.72f
            OrnamentFinish.FROSTED -> 0.28f
            OrnamentFinish.GLITTER -> 0.45f
            OrnamentFinish.MATTE -> 0.14f
        }
        withTransform({
            translate(cx - 34f * unit, cy - 26f * unit)
            rotate(degrees = -26f, pivot = Offset.Zero)
        }) {
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = specAlpha), Color.Transparent),
                    start = Offset(-20f * unit, -36f * unit),
                    end = Offset(14f * unit, 26f * unit)
                ),
                topLeft = Offset(-20f * unit, -36f * unit),
                size = Size(40f * unit, 72f * unit)
            )
        }

        // Bottom-right caustic bounce light for blown glass
        if (isGlass) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFEFCC).copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(cx + 38f * unit, cy + 48f * unit),
                    radius = 34f * unit
                ),
                radius = 34f * unit,
                center = Offset(cx + 38f * unit, cy + 48f * unit)
            )
        }
    }

    // Double rim light outline
    drawPath(
        path = shapePath,
        color = if (isGlass) Color(0xFFFFF8E1).copy(alpha = 0.52f) else Color(0xFFFFEFCC).copy(alpha = 0.32f),
        style = Stroke(width = if (isGlass) 2.4f * unit else 1.8f * unit)
    )

    // Ornate top cap & velvet bow
    val capY = when (config.shape) {
        OrnamentShape.SPHERE -> cy - 72f * unit
        OrnamentShape.TEARDROP -> cy - 82f * unit
        OrnamentShape.BELL -> cy - 74f * unit
    }
    drawOrnateCap(cx, capY, stringTopY, config.decoration, config.shape, unit)
}

private fun buildOrnamentPath(cx: Float, cy: Float, unit: Float, shape: OrnamentShape): Path {
    return Path().apply {
        when (shape) {
            OrnamentShape.SPHERE -> {
                addOval(
                    Rect(
                        left = cx - 84f * unit,
                        top = cy + 12f * unit - 84f * unit,
                        right = cx + 84f * unit,
                        bottom = cy + 12f * unit + 84f * unit
                    )
                )
            }
            OrnamentShape.TEARDROP -> {
                moveTo(cx, cy - 78f * unit)
                cubicTo(
                    cx + 38f * unit, cy - 35f * unit,
                    cx + 82f * unit, cy + 15f * unit,
                    cx + 68f * unit, cy + 64f * unit
                )
                cubicTo(
                    cx + 56f * unit, cy + 102f * unit,
                    cx - 56f * unit, cy + 102f * unit,
                    cx - 68f * unit, cy + 64f * unit
                )
                cubicTo(
                    cx - 82f * unit, cy + 15f * unit,
                    cx - 38f * unit, cy - 35f * unit,
                    cx, cy - 78f * unit
                )
                close()
            }
            OrnamentShape.BELL -> {
                moveTo(cx - 26f * unit, cy - 68f * unit)
                cubicTo(
                    cx + 26f * unit, cy - 68f * unit,
                    cx + 52f * unit, cy - 35f * unit,
                    cx + 58f * unit, cy + 18f * unit
                )
                cubicTo(
                    cx + 64f * unit, cy + 56f * unit,
                    cx + 86f * unit, cy + 72f * unit,
                    cx + 86f * unit, cy + 84f * unit
                )
                quadraticTo(
                    cx, cy + 102f * unit,
                    cx - 86f * unit, cy + 84f * unit
                )
                cubicTo(
                    cx - 86f * unit, cy + 72f * unit,
                    cx - 64f * unit, cy + 56f * unit,
                    cx - 58f * unit, cy + 18f * unit
                )
                cubicTo(
                    cx - 52f * unit, cy - 35f * unit,
                    cx - 26f * unit, cy - 68f * unit,
                    cx - 26f * unit, cy - 68f * unit
                )
                close()
            }
        }
    }
}

private fun DrawScope.drawPatternPass(
    cx: Float,
    cy: Float,
    unit: Float,
    pattern: OrnamentPattern,
    colorObj: OrnamentColor,
    rotation: Float,
    isBackWall: Boolean
) {
    if (pattern == OrnamentPattern.NONE) return
    val accent = colorObj.accentColor
    val depthAlpha = if (isBackWall) 0.22f else 0.88f

    when (pattern) {
        OrnamentPattern.SNOWFLAKE, OrnamentPattern.STARS -> {
            val cols = 6
            val rows = 3
            for (row in 0 until rows) {
                val yOff = ((row - 1) * 44f + 14f) * unit
                val rowRadius = (if (row == 1) 82f else 66f) * unit
                for (col in 0 until cols) {
                    val theta = (col / cols.toFloat()) * 2f * PI.toFloat() + rotation + (row % 2) * 0.5f
                    val cosT = cos(theta)
                    if (if (isBackWall) cosT >= 0f else cosT < 0f) continue
                    val absCos = abs(cosT)
                    val px = cx + sin(theta) * rowRadius * 0.92f
                    val py = cy + yOff
                    val alpha = max(0.06f, absCos * depthAlpha).coerceIn(0f, 1f)
                    withTransform({
                        translate(px, py)
                        scale(scaleX = max(0.25f, absCos), scaleY = 1f, pivot = Offset.Zero)
                    }) {
                        val r = (if (row == 1) 12.5f else 9.5f) * unit
                        if (pattern == OrnamentPattern.SNOWFLAKE) {
                            drawSnowflakeMotif(r, accent.copy(alpha = alpha), 1.45f * unit)
                        } else {
                            drawStarMotif(r, accent.copy(alpha = alpha))
                        }
                    }
                }
            }
        }
        OrnamentPattern.STRIPES -> {
            val span = 224f
            for (i in -3..3) {
                val dir = if (isBackWall) -1f else 1f
                val raw = ((rotation * 34f * dir + i * 32f) % span + span) % span
                val offset = (raw - span / 2f) * unit
                val alpha = max(0f, 1f - abs(offset / unit) / 96f) * if (isBackWall) 0.16f else 0.58f
                if (alpha <= 0.01f) continue
                val stripePath = Path().apply {
                    moveTo(cx + offset - 26f * dir * unit, cy - 85f * unit)
                    quadraticTo(
                        cx + offset * 1.15f, cy + 12f * unit,
                        cx + offset + 26f * dir * unit, cy + 110f * unit
                    )
                }
                drawPath(
                    path = stripePath,
                    color = accent.copy(alpha = alpha.coerceIn(0f, 1f)),
                    style = Stroke(width = 4f * unit, cap = StrokeCap.Round)
                )
            }
        }
        OrnamentPattern.SWIRLS -> {
            for (i in 0 until 4) {
                val theta = (i / 4f) * 2f * PI.toFloat() + rotation
                val cosT = cos(theta)
                if (if (isBackWall) cosT >= 0f else cosT < 0f) continue
                val px = cx + sin(theta) * 68f * unit
                val alpha = (abs(cosT) * if (isBackWall) 0.20f else 0.78f).coerceIn(0f, 1f)
                val swirlPath = Path().apply {
                    moveTo(px - 22f * unit, cy - 22f * unit)
                    cubicTo(
                        px + 18f * unit, cy - 42f * unit,
                        px - 18f * unit, cy + 48f * unit,
                        px + 24f * unit, cy + 28f * unit
                    )
                }
                drawPath(
                    path = swirlPath,
                    color = accent.copy(alpha = alpha),
                    style = Stroke(width = 2.4f * unit, cap = StrokeCap.Round)
                )
            }
        }
        OrnamentPattern.NONE -> Unit
    }
}

private fun DrawScope.drawSnowflakeMotif(radius: Float, color: Color, strokeWidth: Float) {
    for (i in 0 until 6) {
        rotate(degrees = i * 60f, pivot = Offset.Zero) {
            drawLine(color = color, start = Offset.Zero, end = Offset(0f, radius), strokeWidth = strokeWidth, cap = StrokeCap.Round)
            drawLine(
                color = color,
                start = Offset(0f, radius * 0.55f),
                end = Offset(-radius * 0.28f, radius * 0.78f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(0f, radius * 0.55f),
                end = Offset(radius * 0.28f, radius * 0.78f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawStarMotif(radius: Float, color: Color) {
    val path = Path().apply {
        for (i in 0 until 8) {
            val rad = if (i % 2 == 0) radius else radius * 0.35f
            val angle = i * (PI.toFloat() / 4f)
            val x = cos(angle) * rad
            val y = sin(angle) * rad
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawSwagGarland(
    cx: Float,
    yBase: Float,
    halfWidth: Float,
    sag: Float,
    color: Color,
    beads: Boolean,
    unit: Float
) {
    val swags = 4
    val step = (halfWidth * 2f) / swags
    for (i in 0 until swags) {
        val x1 = cx - halfWidth + i * step
        val x2 = x1 + step
        val xm = (x1 + x2) / 2f
        val swagPath = Path().apply {
            moveTo(x1, yBase)
            quadraticTo(xm, yBase + sag, x2, yBase)
        }
        drawPath(path = swagPath, color = color, style = Stroke(width = 1.6f * unit))
        if (beads) {
            drawCircle(color = Color(0xFFFFF3C4), radius = 2.3f * unit, center = Offset(xm, yBase + sag * 0.52f))
            drawCircle(color = GoldAccent, radius = 1.8f * unit, center = Offset(x1, yBase))
        }
    }
}

private fun DrawScope.drawOrnateCap(
    cx: Float,
    capY: Float,
    stringTopY: Float,
    decoration: OrnamentDecoration,
    shape: OrnamentShape,
    unit: Float
) {
    val w = (if (shape == OrnamentShape.TEARDROP) 14f else 17f) * unit
    val cordColor = if (decoration == OrnamentDecoration.LUXURY) GoldBright else GoldAccent
    val cordWidth = (if (decoration == OrnamentDecoration.LUXURY) 2.2f else 1.6f) * unit

    // Hanging string
    drawLine(
        color = cordColor,
        start = Offset(cx, stringTopY),
        end = Offset(cx, capY - 22f * unit),
        strokeWidth = cordWidth
    )

    // Hanging ring
    drawCircle(
        color = GoldBright,
        radius = (if (decoration == OrnamentDecoration.MINIMAL) 5f else 6.5f) * unit,
        center = Offset(cx, capY - 17f * unit),
        style = Stroke(width = 2.1f * unit)
    )

    val capBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to GoldDeep,
            0.35f to GoldBright,
            0.70f to GoldAccent,
            1.0f to GoldShadow
        ),
        start = Offset(cx - w, capY),
        end = Offset(cx + w, capY)
    )

    if (decoration == OrnamentDecoration.MINIMAL) {
        drawRoundRect(
            brush = capBrush,
            topLeft = Offset(cx - w + 3f * unit, capY - 11f * unit),
            size = Size((w - 3f * unit) * 2f, 13f * unit),
            cornerRadius = CornerRadius(3f * unit, 3f * unit)
        )
    } else {
        val crownPath = Path().apply {
            moveTo(cx - w + 2f * unit, capY - 12f * unit)
            lineTo(cx + w - 2f * unit, capY - 12f * unit)
            lineTo(cx + w + 2f * unit, capY + 2f * unit)
            val teeth = 5
            for (i in teeth downTo 0) {
                val tx = cx - w - 2f * unit + ((w * 2f + 4f * unit) * i) / teeth
                val ty = if (i % 2 == 0) capY + 5f * unit else capY + 1f * unit
                lineTo(tx, ty)
            }
            close()
        }
        drawPath(path = crownPath, brush = capBrush)

        for (i in -2..2) {
            drawLine(
                color = GoldShadow.copy(alpha = 0.55f),
                start = Offset(cx + i * 5f * unit, capY - 11f * unit),
                end = Offset(cx + i * 5.8f * unit, capY + 2f * unit),
                strokeWidth = 1f * unit
            )
        }
    }

    // Velvet crimson bow
    if (decoration == OrnamentDecoration.CLASSIC || decoration == OrnamentDecoration.LUXURY) {
        val bowY = capY - 11f * unit
        val bowFill = if (decoration == OrnamentDecoration.LUXURY) VelvetLuxury else VelvetCrimson
        val bowStrokeW = (if (decoration == OrnamentDecoration.LUXURY) 1.2f else 0.7f) * unit

        val leftLoop = Path().apply {
            moveTo(cx, bowY)
            cubicTo(cx - 18f * unit, bowY - 12f * unit, cx - 22f * unit, bowY + 6f * unit, cx, bowY + 2f * unit)
        }
        drawPath(leftLoop, color = bowFill)
        drawPath(leftLoop, color = GoldLight, style = Stroke(width = bowStrokeW))

        val rightLoop = Path().apply {
            moveTo(cx, bowY)
            cubicTo(cx + 18f * unit, bowY - 12f * unit, cx + 22f * unit, bowY + 6f * unit, cx, bowY + 2f * unit)
        }
        drawPath(rightLoop, color = bowFill)
        drawPath(rightLoop, color = GoldLight, style = Stroke(width = bowStrokeW))

        if (decoration == OrnamentDecoration.LUXURY) {
            drawCircle(color = GoldBright, radius = 4.6f * unit, center = Offset(cx, bowY))
            drawCircle(color = OrnamentColor.RED.baseColor, radius = 2.7f * unit, center = Offset(cx, bowY))
        } else {
            drawCircle(color = GoldAccent, radius = 3.1f * unit, center = Offset(cx, bowY))
        }
    }
}
