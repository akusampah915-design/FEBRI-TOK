package com.kingfebri.febritok.minivids.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import com.kingfebri.febritok.minivids.data.model.ProfileThemeMotif
import com.kingfebri.febritok.minivids.data.model.ProfileThemePreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-bleed illustrated profile background rendered cleanly with pure Compose Canvas
 * (zero heavy allocations, lightweight on vivo Y18) or an optional custom gallery wallpaper.
 */
@Composable
fun ProfileThemeBackground(
    theme: ProfileThemePreset,
    wallpaperBitmap: ImageBitmap? = null,
    compactPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        theme.backgroundTop,
                        theme.backgroundMid,
                        theme.backgroundBottom
                    )
                )
            )
    ) {
        if (wallpaperBitmap != null && !compactPreview) {
            Image(
                bitmap = wallpaperBitmap,
                contentDescription = "Latar Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Balanced contrast scrim so white profile labels, stats, and tabs stay sharp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x88000000),
                                theme.scrimColor.copy(alpha = 0.62f),
                                theme.gridBackground.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (theme.motif) {
                    ProfileThemeMotif.SHARINGAN_STORM -> drawSharinganStorm(theme, compactPreview)
                    ProfileThemeMotif.SPIDER_WEB -> drawSpiderWeb(theme, compactPreview)
                    ProfileThemeMotif.NIGHT_CITY -> drawNightCity(theme, compactPreview)
                    ProfileThemeMotif.CYBER_NEON -> drawCyberNeon(theme, compactPreview)
                    ProfileThemeMotif.ANIME_BURST -> drawAnimeBurst(theme, compactPreview)
                    ProfileThemeMotif.CARTOON_POP -> drawCartoonPop(theme, compactPreview)
                    ProfileThemeMotif.FLAME_AURA -> drawFlameAura(theme, compactPreview)
                    ProfileThemeMotif.ICE_CRYSTAL -> drawIceCrystal(theme, compactPreview)
                    ProfileThemeMotif.GALAXY_SWIRL -> drawGalaxySwirl(theme, compactPreview)
                    ProfileThemeMotif.VAPORWAVE_GRID -> drawVaporwaveGrid(theme, compactPreview)
                    ProfileThemeMotif.EMERALD_PULSE -> drawEmeraldPulse(theme, compactPreview)
                    ProfileThemeMotif.ROYAL_CROWN -> drawRoyalCrown(theme, compactPreview)
                }
            }

            if (!compactPreview) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x28000000),
                                    theme.scrimColor.copy(alpha = 0.25f),
                                    theme.gridBackground.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
            }
        }
    }
}

private fun DrawScope.drawSharinganStorm(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val center = Offset(w * 0.56f, h * 0.44f)

    // Radial speed burst
    val rayCount = if (compact) 16 else 28
    val maxR = w.coerceAtLeast(h) * 1.15f
    for (i in 0 until rayCount) {
        val a1 = (i * (360f / rayCount)) * PI.toFloat() / 180f
        val a2 = a1 + (0.045f)
        val path = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x + cos(a1) * maxR, center.y + sin(a1) * maxR)
            lineTo(center.x + cos(a2) * maxR, center.y + sin(a2) * maxR)
            close()
        }
        drawPath(
            path = path,
            color = if (i % 2 == 0) theme.decorPrimary.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.04f)
        )
    }

    // Starfield dust
    drawStarDust(count = if (compact) 18 else 55, seed = 101, color = Color.White.copy(alpha = 0.7f))

    // Twin stylized comic crimson eyes in upper banner zone
    val eyeY = h * (if (compact) 0.34f else 0.16f)
    val eyeRx = w * (if (compact) 0.14f else 0.125f)
    val eyeRy = eyeRx * 0.46f
    drawComicCrimsonEye(Offset(w * 0.27f, eyeY), eyeRx, eyeRy, theme.decorPrimary, flipLeft = true)
    drawComicCrimsonEye(Offset(w * 0.73f, eyeY), eyeRx, eyeRy, theme.decorPrimary, flipLeft = false)

    // Jagged glowing lightning bolts
    drawLightningBolt(
        points = listOf(
            Offset(w * 0.49f, 0f),
            Offset(w * 0.45f, h * 0.11f),
            Offset(w * 0.52f, h * 0.19f),
            Offset(w * 0.46f, h * 0.30f),
            Offset(w * 0.50f, h * 0.41f)
        ),
        glowColor = theme.decorSecondary,
        strokeBase = if (compact) 1.4f else 2.6f
    )
    drawLightningBolt(
        points = listOf(
            Offset(w * 0.87f, h * 0.42f),
            Offset(w * 0.93f, h * 0.54f),
            Offset(w * 0.84f, h * 0.65f),
            Offset(w * 0.90f, h * 0.77f)
        ),
        glowColor = theme.accentSecondary,
        strokeBase = if (compact) 1.1f else 2.1f
    )

    // Night skyline along bottom edge
    drawCitySkyline(
        baseY = h,
        heightFactor = if (compact) 0.28f else 0.22f,
        buildingColor = Color(0xFF0A0812),
        windowColor = Color(0xFFFFB84D),
        compact = compact
    )
}

private fun DrawScope.drawComicCrimsonEye(
    center: Offset,
    rx: Float,
    ry: Float,
    irisColor: Color,
    flipLeft: Boolean
) {
    val tilt = if (flipLeft) ry * 0.18f else -ry * 0.18f
    val eyePath = Path().apply {
        moveTo(center.x - rx, center.y - tilt)
        quadraticTo(center.x, center.y - ry * 1.45f, center.x + rx, center.y + tilt)
        quadraticTo(center.x, center.y + ry * 1.25f, center.x - rx, center.y - tilt)
        close()
    }
    // Outer soft glow
    drawPath(eyePath, color = irisColor.copy(alpha = 0.26f), style = Stroke(width = rx * 0.24f))
    // Sclera
    drawPath(eyePath, color = Color(0xFF6B7074))
    // Crimson iris
    val irisR = ry * 0.76f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF4057), irisColor, Color(0xFF420612)),
            center = center,
            radius = irisR
        ),
        radius = irisR,
        center = center
    )
    // Inner dark ring & pupil
    drawCircle(Color(0xFF1A050A), radius = irisR * 0.56f, center = center, style = Stroke(width = irisR * 0.11f))
    drawCircle(Color(0xFF0C0205), radius = irisR * 0.28f, center = center)
    // 3 stylized tomoe dots
    for (k in 0..2) {
        val angle = (k * 120f - 90f) * PI.toFloat() / 180f
        val dotPos = Offset(center.x + cos(angle) * irisR * 0.56f, center.y + sin(angle) * irisR * 0.56f)
        drawCircle(Color(0xFF140206), radius = irisR * 0.13f, center = dotPos)
    }
    // Specular highlight
    drawCircle(Color.White.copy(alpha = 0.65f), radius = irisR * 0.15f, center = Offset(center.x - irisR * 0.3f, center.y - irisR * 0.28f))
    // Bold comic outline
    drawPath(eyePath, color = Color(0xFF0A0A0D), style = Stroke(width = rx * 0.08f, join = StrokeJoin.Round))
}

private fun DrawScope.drawSpiderWeb(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height

    // Subtle comic halftone dot texture
    val step = if (compact) 16f else 28f
    var y = step * 0.5f
    while (y < h) {
        var x = step * 0.5f
        while (x < w) {
            val ratio = (1f - (y / h)).coerceIn(0.1f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = 0.045f * ratio),
                radius = (if (compact) 1.6f else 2.6f) * ratio,
                center = Offset(x, y)
            )
            x += step
        }
        y += step
    }

    // Large dramatic corner spider-webs
    drawCornerWeb(Offset(0f, 0f), min(w, h) * 0.85f, startDeg = 0f, endDeg = 95f, color = theme.decorPrimary.copy(alpha = 0.42f), compact = compact)
    drawCornerWeb(Offset(w, h * 0.78f), min(w, h) * 0.7f, startDeg = 160f, endDeg = 275f, color = theme.accentSecondary.copy(alpha = 0.48f), compact = compact)

    // Bold diagonal comic swing line
    drawLine(
        color = Color.White.copy(alpha = 0.55f),
        start = Offset(w * 0.05f, h * 0.02f),
        end = Offset(w * 0.92f, h * 0.52f),
        strokeWidth = if (compact) 1.2f else 2.2f
    )

    // Subtle heroic stylized mask eyes glint at top center
    val eyeY = h * (if (compact) 0.30f else 0.14f)
    val ex = w * (if (compact) 0.13f else 0.11f)
    val leftEye = Path().apply {
        moveTo(w * 0.5f - ex * 0.25f, eyeY + ex * 0.18f)
        lineTo(w * 0.5f - ex * 1.45f, eyeY - ex * 0.38f)
        quadraticTo(w * 0.5f - ex * 1.1f, eyeY + ex * 0.5f, w * 0.5f - ex * 0.25f, eyeY + ex * 0.18f)
        close()
    }
    val rightEye = Path().apply {
        moveTo(w * 0.5f + ex * 0.25f, eyeY + ex * 0.18f)
        lineTo(w * 0.5f + ex * 1.45f, eyeY - ex * 0.38f)
        quadraticTo(w * 0.5f + ex * 1.1f, eyeY + ex * 0.5f, w * 0.5f + ex * 0.25f, eyeY + ex * 0.18f)
        close()
    }
    drawPath(leftEye, Color.White.copy(alpha = 0.85f))
    drawPath(leftEye, Color(0xFF0A0A10), style = Stroke(width = if (compact) 2f else 5f, join = StrokeJoin.Round))
    drawPath(rightEye, Color.White.copy(alpha = 0.85f))
    drawPath(rightEye, Color(0xFF0A0A10), style = Stroke(width = if (compact) 2f else 5f, join = StrokeJoin.Round))

    drawCitySkyline(h, if (compact) 0.26f else 0.18f, Color(0xFF090D20), theme.accentPrimary, compact)
}

private fun DrawScope.drawCornerWeb(
    origin: Offset,
    radius: Float,
    startDeg: Float,
    endDeg: Float,
    color: Color,
    compact: Boolean
) {
    val spokes = if (compact) 6 else 9
    val rings = if (compact) 4 else 6
    val strokeW = if (compact) 1.0f else 1.8f

    for (i in 0 until spokes) {
        val deg = startDeg + (endDeg - startDeg) * (i.toFloat() / (spokes - 1))
        val rad = deg * PI.toFloat() / 180f
        drawLine(
            color = color,
            start = origin,
            end = Offset(origin.x + cos(rad) * radius, origin.y + sin(rad) * radius),
            strokeWidth = strokeW
        )
    }

    for (rIdx in 1..rings) {
        val rr = radius * (rIdx.toFloat() / rings)
        val webPath = Path()
        for (i in 0 until spokes - 1) {
            val d1 = (startDeg + (endDeg - startDeg) * (i.toFloat() / (spokes - 1))) * PI.toFloat() / 180f
            val d2 = (startDeg + (endDeg - startDeg) * ((i + 1).toFloat() / (spokes - 1))) * PI.toFloat() / 180f
            val dm = (d1 + d2) * 0.5f
            val p1 = Offset(origin.x + cos(d1) * rr, origin.y + sin(d1) * rr)
            val p2 = Offset(origin.x + cos(d2) * rr, origin.y + sin(d2) * rr)
            val ctrl = Offset(origin.x + cos(dm) * rr * 0.84f, origin.y + sin(dm) * rr * 0.84f)
            if (i == 0) webPath.moveTo(p1.x, p1.y)
            webPath.quadraticTo(ctrl.x, ctrl.y, p2.x, p2.y)
        }
        drawPath(webPath, color = color.copy(alpha = color.alpha * 0.85f), style = Stroke(width = strokeW * 0.9f))
    }
}

private fun DrawScope.drawNightCity(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawStarDust(count = if (compact) 22 else 68, seed = 202, color = Color.White.copy(alpha = 0.85f))

    // Glowing moon
    val moonCenter = Offset(w * 0.80f, h * 0.22f)
    val moonR = min(w, h) * (if (compact) 0.14f else 0.085f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x55FFE8A3), Color.Transparent),
            center = moonCenter,
            radius = moonR * 3.0f
        ),
        radius = moonR * 3.0f,
        center = moonCenter
    )
    drawCircle(Color(0xFFFFF0C2), radius = moonR, center = moonCenter)
    drawCircle(theme.backgroundTop, radius = moonR * 0.82f, center = Offset(moonCenter.x - moonR * 0.34f, moonCenter.y - moonR * 0.18f))

    // Back layer skyline
    drawCitySkyline(h, if (compact) 0.42f else 0.34f, Color(0xFF141B38), theme.accentSecondary.copy(alpha = 0.65f), compact, seedShift = 7)
    // Front layer skyline
    drawCitySkyline(h, if (compact) 0.28f else 0.22f, Color(0xFF070914), theme.decorPrimary, compact, seedShift = 0)
}

private fun DrawScope.drawCyberNeon(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.62f

    // Neon horizon glow
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, theme.accentPrimary.copy(alpha = 0.22f), theme.accentSecondary.copy(alpha = 0.28f)),
            startY = horizonY - h * 0.2f,
            endY = h
        )
    )

    // Perspective grid lines below horizon
    val cols = if (compact) 8 else 14
    for (i in -cols..cols) {
        val bottomX = w * 0.5f + i * (w / (if (compact) 4f else 6f))
        drawLine(
            color = theme.accentSecondary.copy(alpha = 0.35f),
            start = Offset(w * 0.5f, horizonY),
            end = Offset(bottomX, h),
            strokeWidth = if (compact) 1.0f else 1.6f
        )
    }
    var step = 0.08f
    while (step < 1f) {
        val yy = horizonY + (h - horizonY) * (step * step)
        drawLine(
            color = theme.accentPrimary.copy(alpha = 0.35f),
            start = Offset(0f, yy),
            end = Offset(w, yy),
            strokeWidth = if (compact) 1.0f else 1.4f
        )
        step += 0.16f
    }

    // Diagonal laser accents
    drawLine(theme.accentPrimary.copy(alpha = 0.65f), Offset(0f, h * 0.18f), Offset(w * 0.48f, 0f), strokeWidth = if (compact) 1.5f else 3f)
    drawLine(theme.accentSecondary.copy(alpha = 0.65f), Offset(w * 0.62f, 0f), Offset(w, h * 0.32f), strokeWidth = if (compact) 1.5f else 3f)
    drawStarDust(count = if (compact) 16 else 40, seed = 303, color = theme.accentSecondary.copy(alpha = 0.8f))
}

private fun DrawScope.drawAnimeBurst(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.55f, h * 0.42f)

    // Manga speed rays
    val rays = if (compact) 18 else 32
    val maxR = w.coerceAtLeast(h) * 1.2f
    for (i in 0 until rays) {
        val a = (i * (360f / rays)) * PI.toFloat() / 180f
        drawLine(
            color = theme.decorSecondary.copy(alpha = 0.12f),
            start = c,
            end = Offset(c.x + cos(a) * maxR, c.y + sin(a) * maxR),
            strokeWidth = if (compact) 1.5f else 3.2f
        )
    }

    // Floating stylized sakura petals
    val petalCount = if (compact) 12 else 26
    for (i in 0 until petalCount) {
        val px = ((i * 73 + 19) % 100) / 100f * w
        val py = ((i * 41 + 11) % 100) / 100f * h
        val pr = (if (compact) 4f else 7.5f) + (i % 3) * 2.5f
        drawOval(
            color = theme.decorPrimary.copy(alpha = 0.55f),
            topLeft = Offset(px - pr, py - pr * 0.5f),
            size = Size(pr * 2f, pr * 1.15f)
        )
    }
}

private fun DrawScope.drawCartoonPop(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.45f)

    // Bold comic starburst rays
    val rays = if (compact) 12 else 18
    val maxR = w.coerceAtLeast(h) * 1.25f
    for (i in 0 until rays step 2) {
        val a1 = (i * (360f / rays)) * PI.toFloat() / 180f
        val a2 = ((i + 1) * (360f / rays)) * PI.toFloat() / 180f
        val path = Path().apply {
            moveTo(c.x, c.y)
            lineTo(c.x + cos(a1) * maxR, c.y + sin(a1) * maxR)
            lineTo(c.x + cos(a2) * maxR, c.y + sin(a2) * maxR)
            close()
        }
        drawPath(path, color = theme.decorPrimary.copy(alpha = 0.16f))
    }

    // Playful comic bubbles & thick outlines
    val bubbles = listOf(
        Triple(0.14f, 0.22f, 0.08f),
        Triple(0.84f, 0.18f, 0.09f),
        Triple(0.22f, 0.72f, 0.07f),
        Triple(0.80f, 0.74f, 0.10f)
    )
    bubbles.forEachIndexed { idx, (fx, fy, fr) ->
        val r = min(w, h) * fr
        val color = if (idx % 2 == 0) theme.accentSecondary else theme.decorSecondary
        drawCircle(color.copy(alpha = 0.28f), radius = r, center = Offset(w * fx, h * fy))
        drawCircle(color.copy(alpha = 0.65f), radius = r, center = Offset(w * fx, h * fy), style = Stroke(width = if (compact) 1.5f else 2.6f))
    }
}

private fun DrawScope.drawFlameAura(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height

    // Layered flame tongues rising from bottom
    val count = if (compact) 5 else 8
    for (i in 0 until count) {
        val baseX = (i + 0.5f) * (w / count)
        val flameH = h * (0.36f + (i % 3) * 0.12f)
        val halfW = w / (count * 0.9f)
        val path = Path().apply {
            moveTo(baseX - halfW, h)
            quadraticTo(baseX - halfW * 0.4f, h - flameH * 0.65f, baseX, h - flameH)
            quadraticTo(baseX + halfW * 0.45f, h - flameH * 0.55f, baseX + halfW, h)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(theme.decorSecondary.copy(alpha = 0.28f), theme.decorPrimary.copy(alpha = 0.45f), Color.Transparent),
                startY = h - flameH,
                endY = h
            )
        )
    }

    drawStarDust(count = if (compact) 18 else 48, seed = 404, color = theme.decorSecondary.copy(alpha = 0.78f))
}

private fun DrawScope.drawIceCrystal(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height

    // Soft aurora ribbons
    val ribbon = Path().apply {
        moveTo(0f, h * 0.28f)
        quadraticTo(w * 0.3f, h * 0.12f, w * 0.6f, h * 0.26f)
        quadraticTo(w * 0.85f, h * 0.38f, w, h * 0.22f)
    }
    drawPath(ribbon, color = theme.decorSecondary.copy(alpha = 0.26f), style = Stroke(width = if (compact) 10f else 28f, cap = StrokeCap.Round))

    // Crystal shard vectors
    val shardPositions = listOf(0.18f to 0.22f, 0.76f to 0.28f, 0.28f to 0.72f, 0.82f to 0.76f)
    for ((fx, fy) in shardPositions) {
        val cx = w * fx
        val cy = h * fy
        val sr = min(w, h) * (if (compact) 0.12f else 0.08f)
        for (a in 0 until 6) {
            val rad = a * 60f * PI.toFloat() / 180f
            drawLine(
                color = theme.decorPrimary.copy(alpha = 0.48f),
                start = Offset(cx, cy),
                end = Offset(cx + cos(rad) * sr, cy + sin(rad) * sr),
                strokeWidth = if (compact) 1.2f else 2.2f
            )
        }
    }

    drawStarDust(count = if (compact) 20 else 55, seed = 505, color = Color.White.copy(alpha = 0.72f))
}

private fun DrawScope.drawGalaxySwirl(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height

    // Nebula glow clouds
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.decorPrimary.copy(alpha = 0.35f), Color.Transparent),
            center = Offset(w * 0.28f, h * 0.28f),
            radius = w * 0.55f
        ),
        radius = w * 0.55f,
        center = Offset(w * 0.28f, h * 0.28f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.decorSecondary.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(w * 0.76f, h * 0.65f),
            radius = w * 0.52f
        ),
        radius = w * 0.52f,
        center = Offset(w * 0.76f, h * 0.65f)
    )

    // Stylized ringed planet
    val pc = Offset(w * 0.24f, h * 0.32f)
    val pr = min(w, h) * (if (compact) 0.13f else 0.08f)
    drawCircle(
        brush = Brush.linearGradient(listOf(theme.decorSecondary, theme.decorPrimary)),
        radius = pr,
        center = pc
    )
    drawOval(
        color = Color.White.copy(alpha = 0.5f),
        topLeft = Offset(pc.x - pr * 1.9f, pc.y - pr * 0.35f),
        size = Size(pr * 3.8f, pr * 0.7f),
        style = Stroke(width = if (compact) 1.4f else 2.6f)
    )

    drawStarDust(count = if (compact) 28 else 85, seed = 606, color = Color.White.copy(alpha = 0.85f))
}

private fun DrawScope.drawVaporwaveGrid(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.60f

    // Sliced retro sun
    val sunCenter = Offset(w * 0.5f, h * 0.38f)
    val sunR = min(w, h) * (if (compact) 0.26f else 0.18f)
    drawCircle(
        brush = Brush.verticalGradient(listOf(theme.decorPrimary, theme.accentPrimary)),
        radius = sunR,
        center = sunCenter
    )
    for (s in 1..4) {
        val sliceY = sunCenter.y + sunR * (0.12f + s * 0.18f)
        drawLine(
            color = theme.backgroundMid,
            start = Offset(sunCenter.x - sunR, sliceY),
            end = Offset(sunCenter.x + sunR, sliceY),
            strokeWidth = (if (compact) 1.8f else 3.5f) * s * 0.45f
        )
    }

    // Cyan perspective floor grid
    val cols = if (compact) 6 else 12
    for (i in -cols..cols) {
        drawLine(
            color = theme.decorSecondary.copy(alpha = 0.4f),
            start = Offset(w * 0.5f, horizonY),
            end = Offset(w * 0.5f + i * w / 5f, h),
            strokeWidth = if (compact) 0.9f else 1.5f
        )
    }
    for (j in 1..4) {
        val yy = horizonY + (h - horizonY) * (j / 4f) * (j / 4f)
        drawLine(theme.decorSecondary.copy(alpha = 0.42f), Offset(0f, yy), Offset(w, yy), strokeWidth = if (compact) 0.9f else 1.5f)
    }
}

private fun DrawScope.drawEmeraldPulse(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val pulse = Offset(w * 0.5f, h * 0.42f)

    // Concentric energy rings
    for (k in 1..4) {
        drawCircle(
            color = theme.decorPrimary.copy(alpha = 0.18f - k * 0.03f),
            radius = min(w, h) * (0.22f * k),
            center = pulse,
            style = Stroke(width = if (compact) 1.2f else 2.2f)
        )
    }
    // Mountain ridge silhouettes
    val ridge = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.78f)
        lineTo(w * 0.22f, h * 0.64f)
        lineTo(w * 0.44f, h * 0.77f)
        lineTo(w * 0.68f, h * 0.60f)
        lineTo(w * 0.88f, h * 0.74f)
        lineTo(w, h * 0.66f)
        lineTo(w, h)
        close()
    }
    drawPath(ridge, Color(0xFF04100D))
    drawStarDust(count = if (compact) 18 else 46, seed = 707, color = theme.decorSecondary.copy(alpha = 0.78f))
}

private fun DrawScope.drawRoyalCrown(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.36f)

    // Subtle royal rays
    val rays = if (compact) 12 else 20
    val maxR = w.coerceAtLeast(h)
    for (i in 0 until rays) {
        val a = (i * (360f / rays)) * PI.toFloat() / 180f
        drawLine(
            color = theme.decorPrimary.copy(alpha = 0.10f),
            start = c,
            end = Offset(c.x + cos(a) * maxR, c.y + sin(a) * maxR),
            strokeWidth = if (compact) 1.4f else 2.4f
        )
    }

    // Minimalist golden crown watermark at top center
    val cw = w * (if (compact) 0.42f else 0.26f)
    val ch = cw * 0.55f
    val crownY = h * (if (compact) 0.34f else 0.15f)
    val crown = Path().apply {
        moveTo(w * 0.5f - cw * 0.5f, crownY + ch * 0.5f)
        lineTo(w * 0.5f - cw * 0.44f, crownY - ch * 0.35f)
        lineTo(w * 0.5f - cw * 0.18f, crownY + ch * 0.08f)
        lineTo(w * 0.5f, crownY - ch * 0.5f)
        lineTo(w * 0.5f + cw * 0.18f, crownY + ch * 0.08f)
        lineTo(w * 0.5f + cw * 0.44f, crownY - ch * 0.35f)
        lineTo(w * 0.5f + cw * 0.5f, crownY + ch * 0.5f)
        close()
    }
    drawPath(crown, color = theme.decorPrimary.copy(alpha = 0.24f))
    drawPath(crown, color = theme.decorSecondary.copy(alpha = 0.65f), style = Stroke(width = if (compact) 1.5f else 2.6f, join = StrokeJoin.Round))

    drawStarDust(count = if (compact) 18 else 52, seed = 808, color = theme.decorSecondary.copy(alpha = 0.85f))
}

private fun DrawScope.drawLightningBolt(
    points: List<Offset>,
    glowColor: Color,
    strokeBase: Float
) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(path, color = glowColor.copy(alpha = 0.35f), style = Stroke(width = strokeBase * 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, color = Color.White.copy(alpha = 0.92f), style = Stroke(width = strokeBase, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawCitySkyline(
    baseY: Float,
    heightFactor: Float,
    buildingColor: Color,
    windowColor: Color,
    compact: Boolean,
    seedShift: Int = 0
) {
    val w = size.width
    val h = size.height
    val count = if (compact) 8 else 14
    val slotW = w / count
    for (i in 0 until count) {
        val hash = ((i + seedShift) * 37 + 13) % 10
        val bh = h * heightFactor * (0.55f + (hash / 10f) * 0.65f)
        val bx = i * slotW
        val by = baseY - bh
        val bw = slotW * 0.92f
        drawRect(
            color = buildingColor,
            topLeft = Offset(bx, by),
            size = Size(bw, bh + 4f)
        )
        // Scattered warm glowing windows
        if (bh > 24f) {
            val winSize = if (compact) 2.5f else 4.2f
            val cols = ((bw - 8f) / (winSize * 2.4f)).toInt().coerceAtLeast(1)
            val rows = ((bh - 10f) / (winSize * 3.0f)).toInt().coerceAtLeast(1)
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (((i * 17 + r * 7 + c * 13 + seedShift) % 5) == 0) {
                        drawRoundRect(
                            color = windowColor.copy(alpha = 0.72f),
                            topLeft = Offset(bx + 5f + c * winSize * 2.3f, by + 6f + r * winSize * 2.9f),
                            size = Size(winSize, winSize * 1.2f),
                            cornerRadius = CornerRadius(1f, 1f)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStarDust(count: Int, seed: Int, color: Color) {
    val w = size.width
    val h = size.height
    for (i in 0 until count) {
        val fx = (((i * 97 + seed * 31) % 1000) / 1000f)
        val fy = (((i * 61 + seed * 17) % 1000) / 1000f)
        val r = 1.0f + ((i + seed) % 3) * 0.75f
        drawCircle(
            color = color.copy(alpha = color.alpha * (0.4f + ((i % 4) * 0.15f))),
            radius = r,
            center = Offset(fx * w, fy * h * 0.85f)
        )
    }
}
