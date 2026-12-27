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
 * (lightweight on vivo Y18, zero copyrighted bitmap assets) or an optional custom gallery wallpaper.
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x88000000),
                                theme.scrimColor.copy(alpha = 0.65f),
                                theme.gridBackground.copy(alpha = 0.90f)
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
                    ProfileThemeMotif.OMNITRIX_HERO -> drawOmnitrixHero(theme, compactPreview)
                    ProfileThemeMotif.BOBOIBOY_KUASA -> drawBoboiboyKuasa(theme, compactPreview)
                    ProfileThemeMotif.UPIN_IPIN_CERIA -> drawUpinIpinCeria(theme, compactPreview)
                    ProfileThemeMotif.DORAEMON_SKY -> drawDoraemonSky(theme, compactPreview)
                    ProfileThemeMotif.SPONGEBOB_OCEAN -> drawSpongebobOcean(theme, compactPreview)
                    ProfileThemeMotif.NARUTO_KONOHA -> drawNarutoKonoha(theme, compactPreview)
                    ProfileThemeMotif.DRAGON_BALL_SAIYAN -> drawDragonBallSaiyan(theme, compactPreview)
                    ProfileThemeMotif.TOM_JERRY_CLASSIC -> drawTomJerryClassic(theme, compactPreview)
                    ProfileThemeMotif.AVATAR_ELEMENTS -> drawAvatarElements(theme, compactPreview)
                    ProfileThemeMotif.POWERPUFF_TRIO -> drawPowerpuffTrio(theme, compactPreview)
                    ProfileThemeMotif.IRON_MAN_ARMOR -> drawIronManArmor(theme, compactPreview)
                    ProfileThemeMotif.BATMAN_GOTHAM -> drawBatmanGotham(theme, compactPreview)
                    ProfileThemeMotif.SUPERMAN_KRYPTON -> drawSupermanKrypton(theme, compactPreview)
                    ProfileThemeMotif.CAPTAIN_SHIELD -> drawCaptainShield(theme, compactPreview)
                    ProfileThemeMotif.BLACK_PANTHER_WAKANDA -> drawBlackPantherWakanda(theme, compactPreview)
                    ProfileThemeMotif.STAR_WARS_GALAXY -> drawStarWarsGalaxy(theme, compactPreview)
                    ProfileThemeMotif.TRANSFORMER_CYBERTRON -> drawTransformerCybertron(theme, compactPreview)
                    ProfileThemeMotif.FLAME_AURA -> drawFlameAura(theme, compactPreview)
                    ProfileThemeMotif.ICE_CRYSTAL -> drawIceCrystal(theme, compactPreview)
                    ProfileThemeMotif.GALAXY_SWIRL -> drawGalaxySwirl(theme, compactPreview)
                    ProfileThemeMotif.VAPORWAVE_GRID -> drawVaporwaveGrid(theme, compactPreview)
                    ProfileThemeMotif.EMERALD_PULSE -> drawEmeraldPulse(theme, compactPreview)
                    ProfileThemeMotif.ROYAL_CROWN -> drawRoyalCrown(theme, compactPreview)
                    ProfileThemeMotif.ONE_PIECE_OCEAN -> drawOnePieceOcean(theme, compactPreview)
                    ProfileThemeMotif.DEMON_SLAYER_BLADE -> drawDemonSlayerBlade(theme, compactPreview)
                    ProfileThemeMotif.JUJUTSU_CURSED -> drawJujutsuCursed(theme, compactPreview)
                    ProfileThemeMotif.ATTACK_TITAN_WALL -> drawAttackTitanWall(theme, compactPreview)
                    ProfileThemeMotif.MY_HERO_PLUS -> drawMyHeroPlus(theme, compactPreview)
                    ProfileThemeMotif.DETECTIVE_CONAN -> drawDetectiveConan(theme, compactPreview)
                    ProfileThemeMotif.POKEMON_ADVENTURE -> drawPokemonAdventure(theme, compactPreview)
                    ProfileThemeMotif.GRAVITY_FALLS_PINE -> drawGravityFallsPine(theme, compactPreview)
                    ProfileThemeMotif.ADVENTURE_TIME_LAND -> drawAdventureTimeLand(theme, compactPreview)
                    ProfileThemeMotif.SCOOBY_RETRO -> drawScoobyRetro(theme, compactPreview)
                    ProfileThemeMotif.LOONEY_RINGS -> drawLooneyRings(theme, compactPreview)
                    ProfileThemeMotif.SONIC_TURBO -> drawSonicTurbo(theme, compactPreview)
                    ProfileThemeMotif.HULK_GAMMA -> drawHulkGamma(theme, compactPreview)
                    ProfileThemeMotif.WORLD_CARTOON -> drawWorldCartoon(theme, compactPreview)
                }
            }

            if (!compactPreview) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x2E000000),
                                    theme.scrimColor.copy(alpha = 0.38f),
                                    theme.gridBackground.copy(alpha = 0.78f)
                                )
                            )
                        )
                )
            }
        }
    }
}

// =========================================================================
// Core & Reference Themes
// =========================================================================

private fun DrawScope.drawSharinganStorm(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val center = Offset(w * 0.56f, h * 0.44f)
    drawSpeedRays(center, if (compact) 16 else 28, theme.decorPrimary.copy(alpha = 0.14f), Color.White.copy(alpha = 0.04f))
    drawStarDust(count = if (compact) 18 else 55, seed = 101, color = Color.White.copy(alpha = 0.7f))

    val eyeY = h * (if (compact) 0.34f else 0.16f)
    val eyeRx = w * (if (compact) 0.14f else 0.125f)
    val eyeRy = eyeRx * 0.46f
    drawComicCrimsonEye(Offset(w * 0.27f, eyeY), eyeRx, eyeRy, theme.decorPrimary, flipLeft = true)
    drawComicCrimsonEye(Offset(w * 0.73f, eyeY), eyeRx, eyeRy, theme.decorPrimary, flipLeft = false)

    drawLightningBolt(
        listOf(
            Offset(w * 0.49f, 0f),
            Offset(w * 0.45f, h * 0.11f),
            Offset(w * 0.52f, h * 0.19f),
            Offset(w * 0.46f, h * 0.30f),
            Offset(w * 0.50f, h * 0.41f)
        ),
        theme.decorSecondary,
        if (compact) 1.4f else 2.6f
    )
    drawLightningBolt(
        listOf(
            Offset(w * 0.87f, h * 0.42f),
            Offset(w * 0.93f, h * 0.54f),
            Offset(w * 0.84f, h * 0.65f),
            Offset(w * 0.90f, h * 0.77f)
        ),
        theme.accentSecondary,
        if (compact) 1.1f else 2.1f
    )
    drawCitySkyline(h, if (compact) 0.28f else 0.22f, Color(0xFF0A0812), Color(0xFFFFB84D), compact)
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
    drawPath(eyePath, color = irisColor.copy(alpha = 0.26f), style = Stroke(width = rx * 0.24f))
    drawPath(eyePath, color = Color(0xFF6B7074))
    val irisR = ry * 0.76f
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFF4057), irisColor, Color(0xFF420612)), center, irisR),
        radius = irisR,
        center = center
    )
    drawCircle(Color(0xFF1A050A), radius = irisR * 0.56f, center = center, style = Stroke(width = irisR * 0.11f))
    drawCircle(Color(0xFF0C0205), radius = irisR * 0.28f, center = center)
    for (k in 0..2) {
        val angle = (k * 120f - 90f) * PI.toFloat() / 180f
        drawCircle(
            Color(0xFF140206),
            radius = irisR * 0.13f,
            center = Offset(center.x + cos(angle) * irisR * 0.56f, center.y + sin(angle) * irisR * 0.56f)
        )
    }
    drawCircle(Color.White.copy(alpha = 0.65f), radius = irisR * 0.15f, center = Offset(center.x - irisR * 0.3f, center.y - irisR * 0.28f))
    drawPath(eyePath, color = Color(0xFF0A0A0D), style = Stroke(width = rx * 0.08f, join = StrokeJoin.Round))
}

private fun DrawScope.drawSpiderWeb(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawHalftoneDots(if (compact) 16f else 28f, Color.White.copy(alpha = 0.045f), if (compact) 1.6f else 2.6f)
    drawCornerWeb(Offset(0f, 0f), min(w, h) * 0.85f, 0f, 95f, theme.decorPrimary.copy(alpha = 0.42f), compact)
    drawCornerWeb(Offset(w, h * 0.78f), min(w, h) * 0.7f, 160f, 275f, theme.accentSecondary.copy(alpha = 0.48f), compact)
    drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.05f, h * 0.02f), Offset(w * 0.92f, h * 0.52f), if (compact) 1.2f else 2.2f)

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
    val outlineW = if (compact) 2f else 5f
    drawPath(leftEye, Color.White.copy(alpha = 0.85f))
    drawPath(leftEye, Color(0xFF0A0A10), style = Stroke(width = outlineW, join = StrokeJoin.Round))
    drawPath(rightEye, Color.White.copy(alpha = 0.85f))
    drawPath(rightEye, Color(0xFF0A0A10), style = Stroke(width = outlineW, join = StrokeJoin.Round))
    drawCitySkyline(h, if (compact) 0.26f else 0.18f, Color(0xFF090D20), theme.accentPrimary, compact)
}

private fun DrawScope.drawCornerWeb(origin: Offset, radius: Float, startDeg: Float, endDeg: Float, color: Color, compact: Boolean) {
    val spokes = if (compact) 6 else 9
    val rings = if (compact) 4 else 6
    val strokeW = if (compact) 1.0f else 1.8f
    for (i in 0 until spokes) {
        val rad = (startDeg + (endDeg - startDeg) * (i.toFloat() / (spokes - 1))) * PI.toFloat() / 180f
        drawLine(color, origin, Offset(origin.x + cos(rad) * radius, origin.y + sin(rad) * radius), strokeW)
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
    val moonCenter = Offset(w * 0.80f, h * 0.22f)
    val moonR = min(w, h) * (if (compact) 0.14f else 0.085f)
    drawCircle(Brush.radialGradient(listOf(Color(0x55FFE8A3), Color.Transparent), moonCenter, moonR * 3.0f), moonR * 3.0f, moonCenter)
    drawCircle(Color(0xFFFFF0C2), moonR, moonCenter)
    drawCircle(theme.backgroundTop, moonR * 0.82f, Offset(moonCenter.x - moonR * 0.34f, moonCenter.y - moonR * 0.18f))
    drawCitySkyline(h, if (compact) 0.42f else 0.34f, Color(0xFF141B38), theme.accentSecondary.copy(alpha = 0.65f), compact, seedShift = 7)
    drawCitySkyline(h, if (compact) 0.28f else 0.22f, Color(0xFF070914), theme.decorPrimary, compact, seedShift = 0)
}

private fun DrawScope.drawCyberNeon(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.62f
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, theme.accentPrimary.copy(alpha = 0.22f), theme.accentSecondary.copy(alpha = 0.28f)), horizonY - h * 0.2f, h))
    drawPerspectiveGrid(horizonY, if (compact) 8 else 14, theme.accentSecondary.copy(alpha = 0.36f), theme.accentPrimary.copy(alpha = 0.35f), compact)
    drawLine(theme.accentPrimary.copy(alpha = 0.65f), Offset(0f, h * 0.18f), Offset(w * 0.48f, 0f), if (compact) 1.5f else 3f)
    drawLine(theme.accentSecondary.copy(alpha = 0.65f), Offset(w * 0.62f, 0f), Offset(w, h * 0.32f), if (compact) 1.5f else 3f)
    drawStarDust(count = if (compact) 16 else 40, seed = 303, color = theme.accentSecondary.copy(alpha = 0.8f))
}

private fun DrawScope.drawAnimeBurst(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.55f, h * 0.42f)
    val rays = if (compact) 18 else 32
    val maxR = w.coerceAtLeast(h) * 1.2f
    for (i in 0 until rays) {
        val a = (i * (360f / rays)) * PI.toFloat() / 180f
        drawLine(theme.decorSecondary.copy(alpha = 0.12f), c, Offset(c.x + cos(a) * maxR, c.y + sin(a) * maxR), if (compact) 1.5f else 3.2f)
    }
    val petalCount = if (compact) 12 else 26
    for (i in 0 until petalCount) {
        val px = ((i * 73 + 19) % 100) / 100f * w
        val py = ((i * 41 + 11) % 100) / 100f * h
        val pr = (if (compact) 4f else 7.5f) + (i % 3) * 2.5f
        drawOval(theme.decorPrimary.copy(alpha = 0.55f), Offset(px - pr, py - pr * 0.5f), Size(pr * 2f, pr * 1.15f))
    }
}

private fun DrawScope.drawCartoonPop(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawSpeedRays(Offset(w * 0.5f, h * 0.45f), if (compact) 12 else 18, theme.decorPrimary.copy(alpha = 0.16f), Color.Transparent)
    val bubbles = listOf(Triple(0.14f, 0.22f, 0.08f), Triple(0.84f, 0.18f, 0.09f), Triple(0.22f, 0.72f, 0.07f), Triple(0.80f, 0.74f, 0.10f))
    bubbles.forEachIndexed { idx, (fx, fy, fr) ->
        val r = min(w, h) * fr
        val color = if (idx % 2 == 0) theme.accentSecondary else theme.decorSecondary
        drawCircle(color.copy(alpha = 0.28f), r, Offset(w * fx, h * fy))
        drawCircle(color.copy(alpha = 0.65f), r, Offset(w * fx, h * fy), style = Stroke(if (compact) 1.5f else 2.6f))
    }
}

// =========================================================================
// Cartoon Themes (Stylized Original Compose Art)
// =========================================================================

private fun DrawScope.drawOmnitrixHero(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.44f else 0.34f))
    val r = min(w, h) * (if (compact) 0.36f else 0.25f)

    // Subtle hexagonal tech rings & circuit lines
    drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.35f), Color.Transparent), c, r * 1.9f), r * 1.9f, c)
    drawLine(theme.accentPrimary.copy(alpha = 0.28f), Offset(0f, c.y), Offset(w, c.y), if (compact) 1.2f else 2.2f)
    drawLine(theme.accentPrimary.copy(alpha = 0.22f), Offset(c.x, 0f), Offset(c.x, h), if (compact) 1.2f else 2.2f)

    // Outer dark metallic dial ring
    drawCircle(Color(0xFF0A140E), r, c)
    drawCircle(theme.accentPrimary, r, c, style = Stroke(if (compact) 2.6f else 6f))
    drawCircle(Color(0xFF1A2920), r * 0.84f, c, style = Stroke(if (compact) 2f else 4f))

    // Glowing stylized hourglass triangles
    val topTri = Path().apply {
        moveTo(c.x - r * 0.55f, c.y - r * 0.58f)
        lineTo(c.x + r * 0.55f, c.y - r * 0.58f)
        lineTo(c.x, c.y)
        close()
    }
    val botTri = Path().apply {
        moveTo(c.x - r * 0.55f, c.y + r * 0.58f)
        lineTo(c.x + r * 0.55f, c.y + r * 0.58f)
        lineTo(c.x, c.y)
        close()
    }
    drawPath(topTri, theme.decorPrimary.copy(alpha = 0.82f))
    drawPath(botTri, theme.decorPrimary.copy(alpha = 0.82f))
    drawCircle(Color(0xFF06100A), r * 0.16f, c)
    drawStarDust(count = if (compact) 14 else 40, seed = 911, color = theme.accentSecondary.copy(alpha = 0.72f))
}

private fun DrawScope.drawBoboiboyKuasa(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.44f else 0.30f))
    drawSpeedRays(c, if (compact) 14 else 24, theme.decorPrimary.copy(alpha = 0.18f), theme.accentSecondary.copy(alpha = 0.08f))

    // Multi-element swirl arcs (orange fire, yellow bolt, cyan wind)
    val r = min(w, h) * (if (compact) 0.34f else 0.28f)
    drawArc(theme.accentPrimary.copy(alpha = 0.55f), 0f, 110f, false, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f), style = Stroke(if (compact) 3f else 7f, cap = StrokeCap.Round))
    drawArc(theme.accentSecondary.copy(alpha = 0.65f), 125f, 105f, false, Offset(c.x - r * 1.15f, c.y - r * 1.15f), Size(r * 2.3f, r * 2.3f), style = Stroke(if (compact) 2.6f else 6f, cap = StrokeCap.Round))
    drawArc(theme.decorSecondary.copy(alpha = 0.50f), 245f, 95f, false, Offset(c.x - r * 0.9f, c.y - r * 0.9f), Size(r * 1.8f, r * 1.8f), style = Stroke(if (compact) 2.4f else 5f, cap = StrokeCap.Round))

    // Energetic twin lightning bolts
    drawLightningBolt(
        listOf(Offset(w * 0.22f, h * 0.04f), Offset(w * 0.16f, h * 0.22f), Offset(w * 0.27f, h * 0.30f), Offset(w * 0.20f, h * 0.48f)),
        theme.accentSecondary,
        if (compact) 1.5f else 2.8f
    )
    drawLightningBolt(
        listOf(Offset(w * 0.80f, h * 0.10f), Offset(w * 0.74f, h * 0.28f), Offset(w * 0.86f, h * 0.38f), Offset(w * 0.79f, h * 0.56f)),
        theme.decorPrimary,
        if (compact) 1.4f else 2.6f
    )
    drawStarDust(count = if (compact) 14 else 38, seed = 912, color = theme.accentSecondary.copy(alpha = 0.8f))
}

private fun DrawScope.drawUpinIpinCeria(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Cheerful sun glow
    val sun = Offset(w * 0.82f, h * 0.20f)
    val sunR = min(w, h) * (if (compact) 0.18f else 0.11f)
    drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.75f), Color.Transparent), sun, sunR * 2.6f), sunR * 2.6f, sun)
    drawCircle(theme.accentPrimary, sunR, sun)

    // Soft cartoon clouds
    drawCartoonCloud(Offset(w * 0.22f, h * 0.22f), min(w, h) * (if (compact) 0.16f else 0.11f), Color.White.copy(alpha = 0.45f))
    drawCartoonCloud(Offset(w * 0.68f, h * 0.36f), min(w, h) * (if (compact) 0.14f else 0.09f), Color.White.copy(alpha = 0.35f))

    // Rolling cheerful green hills along bottom
    val hill1 = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.78f)
        quadraticTo(w * 0.35f, h * 0.62f, w * 0.72f, h * 0.80f)
        quadraticTo(w * 0.88f, h * 0.72f, w, h * 0.76f)
        lineTo(w, h)
        close()
    }
    drawPath(hill1, Color(0xFF2B6B28).copy(alpha = 0.82f))
    drawSparkleStars(if (compact) 6 else 14, seed = 913, color = theme.accentPrimary.copy(alpha = 0.85f), sizePx = if (compact) 5f else 9f)
}

private fun DrawScope.drawDoraemonSky(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonCloud(Offset(w * 0.20f, h * 0.24f), min(w, h) * (if (compact) 0.18f else 0.13f), Color.White.copy(alpha = 0.50f))
    drawCartoonCloud(Offset(w * 0.78f, h * 0.18f), min(w, h) * (if (compact) 0.16f else 0.11f), Color.White.copy(alpha = 0.42f))

    // Stylized pink magic doorway silhouette
    val dw = min(w, h) * (if (compact) 0.28f else 0.19f)
    val dh = dw * 1.48f
    val dx = w * 0.74f - dw * 0.5f
    val dy = h * (if (compact) 0.42f else 0.34f)
    drawRoundRect(theme.accentSecondary.copy(alpha = 0.35f), Offset(dx, dy), Size(dw, dh), CornerRadius(dw * 0.12f, dw * 0.12f))
    drawRoundRect(theme.accentSecondary.copy(alpha = 0.72f), Offset(dx, dy), Size(dw, dh), CornerRadius(dw * 0.12f, dw * 0.12f), style = Stroke(if (compact) 2f else 4f))
    drawCircle(theme.accentPrimary.copy(alpha = 0.9f), dw * 0.08f, Offset(dx + dw * 0.78f, dy + dh * 0.52f))

    // Golden bell glow emblem
    val bc = Offset(w * 0.28f, h * (if (compact) 0.62f else 0.56f))
    val br = min(w, h) * (if (compact) 0.13f else 0.075f)
    drawCircle(theme.accentPrimary.copy(alpha = 0.85f), br, bc)
    drawLine(Color(0xFF423104), Offset(bc.x - br * 0.92f, bc.y), Offset(bc.x + br * 0.92f, bc.y), if (compact) 2f else 3.5f)
    drawCircle(Color(0xFF423104), br * 0.2f, Offset(bc.x, bc.y + br * 0.32f))
}

private fun DrawScope.drawSpongebobOcean(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Underwater light rays
    val rays = if (compact) 5 else 8
    for (i in 0 until rays) {
        val x0 = w * (0.1f + i * 0.12f)
        drawLine(Color(0x289DF7FF), Offset(x0, 0f), Offset(x0 - w * 0.18f, h * 0.85f), if (compact) 10f else 28f)
    }

    // Tropical glossy ocean bubbles
    val bubbles = listOf(
        Triple(0.18f, 0.22f, 0.07f), Triple(0.32f, 0.38f, 0.045f), Triple(0.78f, 0.26f, 0.08f),
        Triple(0.86f, 0.54f, 0.055f), Triple(0.14f, 0.64f, 0.06f), Triple(0.60f, 0.18f, 0.04f)
    )
    for ((fx, fy, fr) in bubbles) {
        val r = min(w, h) * fr
        val center = Offset(w * fx, h * fy)
        drawCircle(theme.decorSecondary.copy(alpha = 0.20f), r, center)
        drawCircle(Color.White.copy(alpha = 0.62f), r, center, style = Stroke(if (compact) 1.2f else 2.2f))
        drawCircle(Color.White.copy(alpha = 0.7f), r * 0.24f, Offset(center.x - r * 0.32f, center.y - r * 0.30f))
    }

    // Sandy golden seabed + subtle stylized pineapple silhouette
    val sand = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.84f)
        quadraticTo(w * 0.5f, h * 0.76f, w, h * 0.86f)
        lineTo(w, h)
        close()
    }
    drawPath(sand, Color(0xFFC29B26).copy(alpha = 0.45f))

    val px = w * 0.78f
    val py = h * 0.72f
    val pr = min(w, h) * (if (compact) 0.14f else 0.085f)
    drawOval(theme.accentPrimary.copy(alpha = 0.55f), Offset(px - pr * 0.7f, py - pr), Size(pr * 1.4f, pr * 2f))
    // Leaf crown
    val crown = Path().apply {
        moveTo(px, py - pr * 1.55f)
        lineTo(px - pr * 0.35f, py - pr * 0.85f)
        lineTo(px + pr * 0.35f, py - pr * 0.85f)
        close()
    }
    drawPath(crown, Color(0xFF39C94A).copy(alpha = 0.72f))
}

private fun DrawScope.drawNarutoKonoha(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.74f, h * (if (compact) 0.38f else 0.28f))
    val r = min(w, h) * (if (compact) 0.26f else 0.17f)

    // Glowing swirling cyan chakra orb
    drawCircle(Brush.radialGradient(listOf(Color.White, theme.accentSecondary.copy(alpha = 0.8f), Color.Transparent), c, r * 1.7f), r * 1.7f, c)
    for (k in 1..3) {
        drawArc(
            Color.White.copy(alpha = 0.65f),
            startAngle = k * 55f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.35f * k, c.y - r * 0.35f * k),
            size = Size(r * 0.7f * k, r * 0.7f * k),
            style = Stroke(if (compact) 1.4f else 2.6f, cap = StrokeCap.Round)
        )
    }

    // Orange speed slashes + ninja lightning
    drawSpeedRays(Offset(w * 0.25f, h * 0.55f), if (compact) 14 else 22, theme.accentPrimary.copy(alpha = 0.16f), Color.Transparent)
    drawLightningBolt(
        listOf(Offset(w * 0.18f, h * 0.06f), Offset(w * 0.26f, h * 0.22f), Offset(w * 0.15f, h * 0.36f), Offset(w * 0.24f, h * 0.54f)),
        theme.accentSecondary,
        if (compact) 1.4f else 2.4f
    )
}

private fun DrawScope.drawDragonBallSaiyan(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.48f else 0.42f))
    drawSpeedRays(c, if (compact) 16 else 28, theme.accentPrimary.copy(alpha = 0.20f), theme.accentSecondary.copy(alpha = 0.09f))

    // Rising golden aura flame halo
    for (i in 0..4) {
        val fx = w * (0.14f + i * 0.18f)
        val fh = h * (0.38f + (i % 2) * 0.16f)
        val hw = w * 0.16f
        val path = Path().apply {
            moveTo(fx - hw, h)
            quadraticTo(fx - hw * 0.35f, h - fh * 0.6f, fx, h - fh)
            quadraticTo(fx + hw * 0.35f, h - fh * 0.6f, fx + hw, h)
            close()
        }
        drawPath(path, Brush.verticalGradient(listOf(theme.accentPrimary.copy(alpha = 0.38f), Color.Transparent), h - fh, h))
    }

    // Glowing orange sphere with subtle 4-star pattern
    val sc = Offset(w * 0.78f, h * (if (compact) 0.28f else 0.20f))
    val sr = min(w, h) * (if (compact) 0.15f else 0.085f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFEE80), Color(0xFFFF8800), Color(0xFFB33200)), sc, sr), sr, sc)
    drawCircle(Color(0xFFD61F26), sr * 0.16f, Offset(sc.x - sr * 0.28f, sc.y - sr * 0.22f))
    drawCircle(Color(0xFFD61F26), sr * 0.16f, Offset(sc.x + sr * 0.26f, sc.y - sr * 0.20f))
    drawCircle(Color(0xFFD61F26), sr * 0.16f, Offset(sc.x - sr * 0.22f, sc.y + sr * 0.26f))
    drawCircle(Color(0xFFD61F26), sr * 0.16f, Offset(sc.x + sr * 0.24f, sc.y + sr * 0.24f))

    drawLightningBolt(
        listOf(Offset(w * 0.18f, h * 0.12f), Offset(w * 0.24f, h * 0.28f), Offset(w * 0.14f, h * 0.42f)),
        theme.accentSecondary,
        if (compact) 1.3f else 2.4f
    )
}

private fun DrawScope.drawTomJerryClassic(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Classic vintage cartoon concentric rings
    val c = Offset(w * 0.5f, h * 0.46f)
    val maxR = min(w, h) * 0.95f
    for (k in 5 downTo 1) {
        val rr = maxR * (k / 5f)
        drawCircle(
            color = if (k % 2 == 0) theme.accentPrimary.copy(alpha = 0.16f) else theme.accentSecondary.copy(alpha = 0.12f),
            radius = rr,
            center = c
        )
    }
    drawHalftoneDots(if (compact) 16f else 26f, theme.decorSecondary.copy(alpha = 0.06f), if (compact) 1.6f else 2.4f)

    // Playful chase swoosh curve
    val swoosh = Path().apply {
        moveTo(0f, h * 0.72f)
        quadraticTo(w * 0.45f, h * 0.48f, w, h * 0.28f)
    }
    drawPath(swoosh, color = theme.decorSecondary.copy(alpha = 0.35f), style = Stroke(if (compact) 2f else 5f, cap = StrokeCap.Round))
    drawSparkleStars(if (compact) 5 else 10, seed = 918, color = theme.accentPrimary.copy(alpha = 0.75f), sizePx = if (compact) 5f else 9f)
}

private fun DrawScope.drawAvatarElements(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.46f else 0.34f))
    val r = min(w, h) * (if (compact) 0.34f else 0.24f)

    // Four flowing elemental arcs: Water, Fire, Earth, Air
    val sw = if (compact) 3.2f else 7.5f
    drawArc(Color(0xFF3CC7FF).copy(alpha = 0.75f), 0f, 80f, false, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f), style = Stroke(sw, cap = StrokeCap.Round))
    drawArc(Color(0xFFFF4D38).copy(alpha = 0.75f), 90f, 80f, false, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f), style = Stroke(sw, cap = StrokeCap.Round))
    drawArc(Color(0xFF4CD964).copy(alpha = 0.75f), 180f, 80f, false, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f), style = Stroke(sw, cap = StrokeCap.Round))
    drawArc(Color(0xFFFFE5A3).copy(alpha = 0.78f), 270f, 80f, false, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f), style = Stroke(sw, cap = StrokeCap.Round))

    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.32f), Color.Transparent), c, r * 0.85f), r * 0.85f, c)
    drawStarDust(count = if (compact) 16 else 44, seed = 919, color = Color.White.copy(alpha = 0.75f))
}

private fun DrawScope.drawPowerpuffTrio(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Bold dynamic diagonal trio stripes (pink, sky blue, lime green)
    val bandW = w * 0.24f
    val stripeColors = listOf(Color(0xFFFF5FA2).copy(alpha = 0.42f), Color(0xFF40E0FF).copy(alpha = 0.38f), Color(0xFF8CFF3D).copy(alpha = 0.36f))
    stripeColors.forEachIndexed { idx, col ->
        val x0 = w * (0.12f + idx * 0.24f)
        val p = Path().apply {
            moveTo(x0, 0f)
            lineTo(x0 + bandW * 0.85f, 0f)
            lineTo(x0 + bandW * 0.35f, h)
            lineTo(x0 - bandW * 0.5f, h)
            close()
        }
        drawPath(p, col)
    }

    // Playful hearts & sparkles
    drawSparkleStars(if (compact) 8 else 18, seed = 920, color = Color.White.copy(alpha = 0.85f), sizePx = if (compact) 5f else 9f)
    val heartPositions = listOf(0.22f to 0.24f, 0.78f to 0.34f, 0.30f to 0.70f)
    for ((fx, fy) in heartPositions) {
        val hs = min(w, h) * (if (compact) 0.08f else 0.055f)
        drawCircle(theme.accentPrimary.copy(alpha = 0.65f), hs, Offset(w * fx - hs * 0.6f, h * fy))
        drawCircle(theme.accentPrimary.copy(alpha = 0.65f), hs, Offset(w * fx + hs * 0.6f, h * fy))
        val tip = Path().apply {
            moveTo(w * fx - hs * 1.48f, h * fy + hs * 0.25f)
            lineTo(w * fx, h * fy + hs * 1.95f)
            lineTo(w * fx + hs * 1.48f, h * fy + hs * 0.25f)
            close()
        }
        drawPath(tip, theme.accentPrimary.copy(alpha = 0.65f))
    }
}

// =========================================================================
// Film & Action Hero Themes
// =========================================================================

private fun DrawScope.drawIronManArmor(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.44f else 0.30f))
    val r = min(w, h) * (if (compact) 0.30f else 0.20f)

    // Metallic armor panel seams
    drawLine(theme.accentPrimary.copy(alpha = 0.35f), Offset(0f, h * 0.16f), Offset(w * 0.36f, h * 0.30f), if (compact) 1.5f else 3f)
    drawLine(theme.accentPrimary.copy(alpha = 0.35f), Offset(w, h * 0.16f), Offset(w * 0.64f, h * 0.30f), if (compact) 1.5f else 3f)
    drawLine(theme.accentPrimary.copy(alpha = 0.25f), Offset(w * 0.22f, h), Offset(w * 0.40f, h * 0.52f), if (compact) 1.4f else 2.5f)
    drawLine(theme.accentPrimary.copy(alpha = 0.25f), Offset(w * 0.78f, h), Offset(w * 0.60f, h * 0.52f), if (compact) 1.4f else 2.5f)

    // Glowing circular reactor core
    drawCircle(Brush.radialGradient(listOf(Color.White, theme.accentSecondary.copy(alpha = 0.85f), Color.Transparent), c, r * 1.9f), r * 1.9f, c)
    drawCircle(theme.accentSecondary, r, c, style = Stroke(if (compact) 2.5f else 5.5f))
    drawCircle(Color.White.copy(alpha = 0.92f), r * 0.48f, c)
    drawCircle(theme.accentPrimary.copy(alpha = 0.55f), r * 1.28f, c, style = Stroke(if (compact) 1.4f else 2.6f))
    for (k in 0 until 8) {
        val a = k * 45f * PI.toFloat() / 180f
        drawLine(
            theme.accentSecondary.copy(alpha = 0.85f),
            Offset(c.x + cos(a) * r * 0.62f, c.y + sin(a) * r * 0.62f),
            Offset(c.x + cos(a) * r * 0.95f, c.y + sin(a) * r * 0.95f),
            if (compact) 1.6f else 3f
        )
    }
}

private fun DrawScope.drawBatmanGotham(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawStarDust(count = if (compact) 14 else 42, seed = 922, color = Color.White.copy(alpha = 0.45f))

    // Dramatic yellow spotlight beam angling up through clouds
    val beam = Path().apply {
        moveTo(w * 0.48f, h * 0.90f)
        lineTo(w * 0.14f, h * 0.02f)
        lineTo(w * 0.72f, h * 0.02f)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(theme.accentPrimary.copy(alpha = 0.30f), Color.Transparent), 0f, h * 0.9f))

    // Spotlight oval disc
    val sc = Offset(w * 0.44f, h * (if (compact) 0.30f else 0.18f))
    val sr = min(w, h) * (if (compact) 0.22f else 0.14f)
    drawOval(theme.accentPrimary.copy(alpha = 0.32f), Offset(sc.x - sr * 1.25f, sc.y - sr * 0.78f), Size(sr * 2.5f, sr * 1.56f))
    drawOval(theme.accentPrimary.copy(alpha = 0.65f), Offset(sc.x - sr * 1.25f, sc.y - sr * 0.78f), Size(sr * 2.5f, sr * 1.56f), style = Stroke(if (compact) 1.4f else 2.5f))

    // Moody dark Gotham skyline
    drawCitySkyline(h, if (compact) 0.34f else 0.25f, Color(0xFF050608), theme.accentPrimary.copy(alpha = 0.45f), compact, seedShift = 3)
}

private fun DrawScope.drawSupermanKrypton(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.42f else 0.28f))
    drawSpeedRays(c, if (compact) 14 else 24, theme.accentPrimary.copy(alpha = 0.16f), Color.Transparent)

    // Stylized heroic pentagon diamond crest frame (no copyrighted letter)
    val dw = min(w, h) * (if (compact) 0.44f else 0.30f)
    val dh = dw * 0.80f
    val diamond = Path().apply {
        moveTo(c.x - dw * 0.34f, c.y - dh * 0.45f)
        lineTo(c.x + dw * 0.34f, c.y - dh * 0.45f)
        lineTo(c.x + dw * 0.52f, c.y - dh * 0.08f)
        lineTo(c.x, c.y + dh * 0.58f)
        lineTo(c.x - dw * 0.52f, c.y - dh * 0.08f)
        close()
    }
    drawPath(diamond, theme.accentPrimary.copy(alpha = 0.28f))
    drawPath(diamond, theme.accentSecondary.copy(alpha = 0.78f), style = Stroke(if (compact) 2.5f else 5.5f, join = StrokeJoin.Round))
    drawPath(diamond, theme.accentPrimary.copy(alpha = 0.85f), style = Stroke(if (compact) 1.1f else 2.2f, join = StrokeJoin.Round))

    // Crimson hero cape sweeping bottom glow
    val cape = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.72f)
        quadraticTo(w * 0.5f, h * 0.86f, w, h * 0.68f)
        lineTo(w, h)
        close()
    }
    drawPath(cape, theme.accentSecondary.copy(alpha = 0.28f))
}

private fun DrawScope.drawCaptainShield(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.44f else 0.32f))
    val maxR = min(w, h) * (if (compact) 0.40f else 0.29f)

    // Concentric heroic metallic shield rings
    drawCircle(theme.accentPrimary.copy(alpha = 0.42f), maxR, c)
    drawCircle(Color.White.copy(alpha = 0.38f), maxR * 0.78f, c)
    drawCircle(theme.accentPrimary.copy(alpha = 0.46f), maxR * 0.56f, c)
    drawCircle(Color(0xFF0A2463).copy(alpha = 0.78f), maxR * 0.36f, c)

    // Crisp central 5-point star
    drawFivePointStar(c, maxR * 0.26f, maxR * 0.11f, Color.White.copy(alpha = 0.90f))

    // Subtle sheen highlight across shield
    drawLine(Color.White.copy(alpha = 0.22f), Offset(c.x - maxR, c.y - maxR * 0.55f), Offset(c.x + maxR, c.y + maxR * 0.45f), if (compact) 8f else 22f)
}

private fun DrawScope.drawBlackPantherWakanda(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Glowing vibranium diagonal diamond lattice
    val step = if (compact) 26f else 56f
    var x = -h
    while (x < w + h) {
        drawLine(theme.accentPrimary.copy(alpha = 0.18f), Offset(x, 0f), Offset(x + h * 0.75f, h), if (compact) 1.0f else 1.8f)
        drawLine(theme.accentSecondary.copy(alpha = 0.08f), Offset(x, h), Offset(x + h * 0.75f, 0f), if (compact) 0.9f else 1.4f)
        x += step
    }

    // Three sleek silver-purple kinetic claw slash beams
    for (i in 0..2) {
        val sx = w * (0.20f + i * 0.09f)
        drawLine(theme.decorPrimary.copy(alpha = 0.32f), Offset(sx, h * 0.04f), Offset(sx + w * 0.48f, h * 0.62f), if (compact) 4f else 9f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.78f), Offset(sx, h * 0.04f), Offset(sx + w * 0.48f, h * 0.62f), if (compact) 1.2f else 2.2f, cap = StrokeCap.Round)
    }
    drawStarDust(count = if (compact) 18 else 50, seed = 925, color = theme.decorPrimary.copy(alpha = 0.85f))
}

private fun DrawScope.drawStarWarsGalaxy(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawStarDust(count = if (compact) 36 else 110, seed = 926, color = Color.White.copy(alpha = 0.88f))

    // Twin crossed neon laser beams (blue vs crimson)
    val blueStart = Offset(w * 0.12f, h * 0.76f)
    val blueEnd = Offset(w * 0.82f, h * 0.10f)
    drawLine(theme.accentPrimary.copy(alpha = 0.35f), blueStart, blueEnd, if (compact) 6f else 16f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.92f), blueStart, blueEnd, if (compact) 1.8f else 3.6f, cap = StrokeCap.Round)

    val redStart = Offset(w * 0.88f, h * 0.76f)
    val redEnd = Offset(w * 0.18f, h * 0.10f)
    drawLine(theme.accentSecondary.copy(alpha = 0.35f), redStart, redEnd, if (compact) 6f else 16f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.92f), redStart, redEnd, if (compact) 1.8f else 3.6f, cap = StrokeCap.Round)

    // Bright clash flare at intersection
    val mid = Offset(w * 0.5f, h * 0.43f)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), Color.Transparent), mid, min(w, h) * 0.18f), min(w, h) * 0.18f, mid)
}

private fun DrawScope.drawTransformerCybertron(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Angular forged steel armor plates
    val plateLeft = Path().apply {
        moveTo(0f, 0f)
        lineTo(w * 0.36f, 0f)
        lineTo(w * 0.24f, h * 0.45f)
        lineTo(0f, h * 0.62f)
        close()
    }
    val plateRight = Path().apply {
        moveTo(w, 0f)
        lineTo(w * 0.64f, 0f)
        lineTo(w * 0.76f, h * 0.45f)
        lineTo(w, h * 0.62f)
        close()
    }
    drawPath(plateLeft, Color(0xFF28344A).copy(alpha = 0.55f))
    drawPath(plateLeft, theme.decorSecondary.copy(alpha = 0.55f), style = Stroke(if (compact) 1.5f else 3f))
    drawPath(plateRight, Color(0xFF28344A).copy(alpha = 0.55f))
    drawPath(plateRight, theme.accentSecondary.copy(alpha = 0.55f), style = Stroke(if (compact) 1.5f else 3f))

    // Glowing yellow cybernetic power core lines
    drawLine(theme.accentPrimary.copy(alpha = 0.65f), Offset(w * 0.5f, 0f), Offset(w * 0.5f, h * 0.8f), if (compact) 1.4f else 2.6f)
    drawLightningBolt(
        listOf(Offset(w * 0.28f, h * 0.78f), Offset(w * 0.44f, h * 0.62f), Offset(w * 0.56f, h * 0.72f), Offset(w * 0.78f, h * 0.48f)),
        theme.accentPrimary,
        if (compact) 1.3f else 2.4f
    )
    drawStarDust(count = if (compact) 18 else 48, seed = 927, color = theme.accentPrimary.copy(alpha = 0.82f))
}

// =========================================================================
// Extra Classic Themes
// =========================================================================

private fun DrawScope.drawFlameAura(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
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
        drawPath(path, Brush.verticalGradient(listOf(theme.decorSecondary.copy(alpha = 0.28f), theme.decorPrimary.copy(alpha = 0.45f), Color.Transparent), h - flameH, h))
    }
    drawStarDust(count = if (compact) 18 else 48, seed = 404, color = theme.decorSecondary.copy(alpha = 0.78f))
}

private fun DrawScope.drawIceCrystal(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val ribbon = Path().apply {
        moveTo(0f, h * 0.28f)
        quadraticTo(w * 0.3f, h * 0.12f, w * 0.6f, h * 0.26f)
        quadraticTo(w * 0.85f, h * 0.38f, w, h * 0.22f)
    }
    drawPath(ribbon, color = theme.decorSecondary.copy(alpha = 0.26f), style = Stroke(if (compact) 10f else 28f, cap = StrokeCap.Round))
    for ((fx, fy) in listOf(0.18f to 0.22f, 0.76f to 0.28f, 0.28f to 0.72f, 0.82f to 0.76f)) {
        val sr = min(w, h) * (if (compact) 0.12f else 0.08f)
        for (a in 0 until 6) {
            val rad = a * 60f * PI.toFloat() / 180f
            drawLine(theme.decorPrimary.copy(alpha = 0.48f), Offset(w * fx, h * fy), Offset(w * fx + cos(rad) * sr, h * fy + sin(rad) * sr), if (compact) 1.2f else 2.2f)
        }
    }
    drawStarDust(count = if (compact) 20 else 55, seed = 505, color = Color.White.copy(alpha = 0.72f))
}

private fun DrawScope.drawGalaxySwirl(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawCircle(Brush.radialGradient(listOf(theme.decorPrimary.copy(alpha = 0.35f), Color.Transparent), Offset(w * 0.28f, h * 0.28f), w * 0.55f), w * 0.55f, Offset(w * 0.28f, h * 0.28f))
    drawCircle(Brush.radialGradient(listOf(theme.decorSecondary.copy(alpha = 0.28f), Color.Transparent), Offset(w * 0.76f, h * 0.65f), w * 0.52f), w * 0.52f, Offset(w * 0.76f, h * 0.65f))
    val pc = Offset(w * 0.24f, h * 0.32f)
    val pr = min(w, h) * (if (compact) 0.13f else 0.08f)
    drawCircle(Brush.linearGradient(listOf(theme.decorSecondary, theme.decorPrimary)), pr, pc)
    drawOval(Color.White.copy(alpha = 0.5f), Offset(pc.x - pr * 1.9f, pc.y - pr * 0.35f), Size(pr * 3.8f, pr * 0.7f), style = Stroke(if (compact) 1.4f else 2.6f))
    drawStarDust(count = if (compact) 28 else 85, seed = 606, color = Color.White.copy(alpha = 0.85f))
}

private fun DrawScope.drawVaporwaveGrid(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.60f
    val sunCenter = Offset(w * 0.5f, h * 0.38f)
    val sunR = min(w, h) * (if (compact) 0.26f else 0.18f)
    drawCircle(Brush.verticalGradient(listOf(theme.decorPrimary, theme.accentPrimary)), sunR, sunCenter)
    for (s in 1..4) {
        val sliceY = sunCenter.y + sunR * (0.12f + s * 0.18f)
        drawLine(theme.backgroundMid, Offset(sunCenter.x - sunR, sliceY), Offset(sunCenter.x + sunR, sliceY), (if (compact) 1.8f else 3.5f) * s * 0.45f)
    }
    drawPerspectiveGrid(horizonY, if (compact) 6 else 12, theme.decorSecondary.copy(alpha = 0.42f), theme.decorSecondary.copy(alpha = 0.42f), compact)
}

private fun DrawScope.drawEmeraldPulse(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val pulse = Offset(w * 0.5f, h * 0.42f)
    for (k in 1..4) {
        drawCircle(theme.decorPrimary.copy(alpha = 0.18f - k * 0.03f), min(w, h) * (0.22f * k), pulse, style = Stroke(if (compact) 1.2f else 2.2f))
    }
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
    drawSpeedRays(Offset(w * 0.5f, h * 0.36f), if (compact) 12 else 20, theme.decorPrimary.copy(alpha = 0.10f), Color.Transparent)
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
    drawPath(crown, color = theme.decorSecondary.copy(alpha = 0.65f), style = Stroke(if (compact) 1.5f else 2.6f, join = StrokeJoin.Round))
    drawStarDust(count = if (compact) 18 else 52, seed = 808, color = theme.decorSecondary.copy(alpha = 0.85f))
}

// =========================================================================
// Expanded Anime, Cartoon & Hero Action Themes
// =========================================================================

private fun DrawScope.drawOnePieceOcean(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonCloud(Offset(w * 0.22f, h * 0.18f), min(w, h) * (if (compact) 0.16f else 0.11f), Color.White.copy(alpha = 0.35f))
    drawCartoonCloud(Offset(w * 0.78f, h * 0.22f), min(w, h) * (if (compact) 0.18f else 0.12f), Color.White.copy(alpha = 0.30f))
    // Stylized golden straw hat silhouette
    val hx = w * 0.5f
    val hy = h * (if (compact) 0.42f else 0.28f)
    val hr = min(w, h) * (if (compact) 0.22f else 0.14f)
    drawArc(theme.accentPrimary.copy(alpha = 0.75f), 180f, 180f, true, Offset(hx - hr, hy - hr * 0.7f), Size(hr * 2f, hr * 1.4f))
    drawRect(theme.accentSecondary.copy(alpha = 0.85f), Offset(hx - hr * 0.98f, hy - hr * 0.16f), Size(hr * 1.96f, hr * 0.22f))
    drawOval(theme.accentPrimary.copy(alpha = 0.82f), Offset(hx - hr * 1.65f, hy - hr * 0.05f), Size(hr * 3.3f, hr * 0.40f))
    // Stylized ocean waves at bottom
    val wave = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.78f)
        quadraticTo(w * 0.25f, h * 0.68f, w * 0.5f, h * 0.79f)
        quadraticTo(w * 0.75f, h * 0.90f, w, h * 0.74f)
        lineTo(w, h)
        close()
    }
    drawPath(wave, Color(0xFF06396B).copy(alpha = 0.88f))
    drawSparkleStars(if (compact) 6 else 14, seed = 931, color = theme.decorSecondary.copy(alpha = 0.75f), sizePx = if (compact) 4f else 8f)
}

private fun DrawScope.drawDemonSlayerBlade(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Iconic green & black checkered pattern at left/bottom edge
    val cell = min(w, h) * (if (compact) 0.16f else 0.10f)
    val rows = (h / cell).toInt() + 1
    val cols = (w / cell).toInt() + 1
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if ((r + c) % 2 == 0) {
                drawRect(
                    color = theme.accentPrimary.copy(alpha = 0.14f),
                    topLeft = Offset(c * cell, r * cell),
                    size = Size(cell, cell)
                )
            }
        }
    }
    // Sweeping fiery katana flame slash arc
    val slash = Path().apply {
        moveTo(w * 0.06f, h * 0.76f)
        quadraticTo(w * 0.48f, h * 0.28f, w * 0.96f, h * 0.14f)
    }
    drawPath(slash, theme.accentSecondary.copy(alpha = 0.42f), style = Stroke(if (compact) 10f else 24f, cap = StrokeCap.Round))
    drawPath(slash, theme.decorSecondary.copy(alpha = 0.85f), style = Stroke(if (compact) 2.5f else 5.5f, cap = StrokeCap.Round))
    drawStarDust(count = if (compact) 16 else 44, seed = 932, color = theme.accentSecondary.copy(alpha = 0.85f))
}

private fun DrawScope.drawJujutsuCursed(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Twin colliding cyan & crimson cursed energy orbs
    val c1 = Offset(w * 0.30f, h * (if (compact) 0.38f else 0.26f))
    val c2 = Offset(w * 0.70f, h * (if (compact) 0.50f else 0.36f))
    val r = min(w, h) * (if (compact) 0.28f else 0.22f)
    drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.55f), Color.Transparent), c1, r * 1.4f), r * 1.4f, c1)
    drawCircle(Brush.radialGradient(listOf(theme.accentSecondary.copy(alpha = 0.55f), Color.Transparent), c2, r * 1.4f), r * 1.4f, c2)
    drawCircle(theme.decorPrimary.copy(alpha = 0.45f), r * 0.75f, Offset(w * 0.5f, h * 0.34f), style = Stroke(if (compact) 2f else 4f))
    drawLightningBolt(
        listOf(Offset(w * 0.14f, h * 0.08f), Offset(w * 0.34f, h * 0.26f), Offset(w * 0.22f, h * 0.44f), Offset(w * 0.48f, h * 0.62f)),
        theme.accentPrimary,
        if (compact) 1.4f else 2.6f
    )
    drawStarDust(count = if (compact) 18 else 52, seed = 933, color = theme.decorPrimary.copy(alpha = 0.82f))
}

private fun DrawScope.drawAttackTitanWall(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Subtle colossal masonry wall grid lines
    val rowH = h * (if (compact) 0.18f else 0.12f)
    var yy = h * 0.48f
    var rowIdx = 0
    while (yy < h) {
        drawLine(Color(0x38000000), Offset(0f, yy), Offset(w, yy), if (compact) 1.2f else 2.2f)
        val colW = w / 4f
        val offsetX = if (rowIdx % 2 == 0) 0f else colW * 0.5f
        var xx = offsetX
        while (xx < w) {
            drawLine(Color(0x2A000000), Offset(xx, yy), Offset(xx, yy + rowH), if (compact) 1.2f else 2f)
            xx += colW
        }
        yy += rowH
        rowIdx++
    }
    // Stylized twin heroic wing plumes
    val cx = w * 0.5f
    val cy = h * (if (compact) 0.36f else 0.24f)
    val span = min(w, h) * (if (compact) 0.34f else 0.24f)
    val leftWing = Path().apply {
        moveTo(cx, cy + span * 0.35f)
        quadraticTo(cx - span * 0.9f, cy - span * 0.15f, cx - span * 0.6f, cy - span * 0.55f)
        quadraticTo(cx - span * 0.2f, cy - span * 0.18f, cx, cy + span * 0.10f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(cx, cy + span * 0.35f)
        quadraticTo(cx + span * 0.9f, cy - span * 0.15f, cx + span * 0.6f, cy - span * 0.55f)
        quadraticTo(cx + span * 0.2f, cy - span * 0.18f, cx, cy + span * 0.10f)
        close()
    }
    drawPath(leftWing, Color.White.copy(alpha = 0.52f))
    drawPath(rightWing, theme.accentPrimary.copy(alpha = 0.52f))
    drawSparkleStars(if (compact) 6 else 14, seed = 934, color = theme.decorSecondary.copy(alpha = 0.7f), sizePx = if (compact) 4f else 8f)
}

private fun DrawScope.drawMyHeroPlus(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawSpeedRays(Offset(w * 0.5f, h * 0.44f), if (compact) 14 else 24, theme.accentSecondary.copy(alpha = 0.14f), theme.accentPrimary.copy(alpha = 0.08f))
    // Crackling mint-green power lightning arcs
    drawLightningBolt(
        listOf(Offset(w * 0.12f, h * 0.18f), Offset(w * 0.28f, h * 0.32f), Offset(w * 0.18f, h * 0.50f), Offset(w * 0.36f, h * 0.66f)),
        theme.accentPrimary,
        if (compact) 1.5f else 2.8f
    )
    drawLightningBolt(
        listOf(Offset(w * 0.88f, h * 0.12f), Offset(w * 0.74f, h * 0.30f), Offset(w * 0.84f, h * 0.48f), Offset(w * 0.68f, h * 0.68f)),
        theme.decorSecondary,
        if (compact) 1.4f else 2.5f
    )
    drawFivePointStar(Offset(w * 0.5f, h * 0.24f), min(w, h) * 0.10f, min(w, h) * 0.045f, theme.accentSecondary.copy(alpha = 0.72f))
}

private fun DrawScope.drawDetectiveConan(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Iconic keyhole spotlight beam
    val kc = Offset(w * 0.5f, h * (if (compact) 0.38f else 0.26f))
    val kr = min(w, h) * (if (compact) 0.20f else 0.13f)
    drawCircle(theme.accentSecondary.copy(alpha = 0.22f), kr * 1.45f, kc)
    drawCircle(theme.decorSecondary.copy(alpha = 0.45f), kr, kc, style = Stroke(if (compact) 1.8f else 3.2f))
    val keyholeStem = Path().apply {
        moveTo(kc.x - kr * 0.45f, kc.y + kr * 0.7f)
        lineTo(kc.x + kr * 0.45f, kc.y + kr * 0.7f)
        lineTo(kc.x + kr * 0.75f, h)
        lineTo(kc.x - kr * 0.75f, h)
        close()
    }
    drawPath(keyholeStem, theme.accentSecondary.copy(alpha = 0.14f))
    // Stylized red bow-tie badge at bottom-right
    val bx = w * 0.78f
    val by = h * 0.68f
    val bs = min(w, h) * (if (compact) 0.12f else 0.075f)
    val leftBow = Path().apply {
        moveTo(bx, by)
        lineTo(bx - bs * 1.2f, by - bs * 0.7f)
        lineTo(bx - bs * 1.2f, by + bs * 0.7f)
        close()
    }
    val rightBow = Path().apply {
        moveTo(bx, by)
        lineTo(bx + bs * 1.2f, by - bs * 0.7f)
        lineTo(bx + bs * 1.2f, by + bs * 0.7f)
        close()
    }
    drawPath(leftBow, theme.accentPrimary.copy(alpha = 0.78f))
    drawPath(rightBow, theme.accentPrimary.copy(alpha = 0.78f))
    drawCircle(Color(0xFF8C1420), bs * 0.34f, Offset(bx, by))
    drawStarDust(count = if (compact) 14 else 38, seed = 936, color = Color.White.copy(alpha = 0.55f))
}

private fun DrawScope.drawPokemonAdventure(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * (if (compact) 0.46f else 0.32f))
    val r = min(w, h) * (if (compact) 0.32f else 0.22f)
    // Stylized red/white collector sphere emblem
    drawArc(theme.accentSecondary.copy(alpha = 0.68f), 180f, 180f, true, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f))
    drawArc(Color.White.copy(alpha = 0.62f), 0f, 180f, true, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f))
    drawLine(Color(0xFF0E121C), Offset(c.x - r, c.y), Offset(c.x + r, c.y), if (compact) 4f else 9f)
    drawCircle(Color(0xFF0E121C), r * 0.34f, c)
    drawCircle(Color.White.copy(alpha = 0.92f), r * 0.20f, c)
    // Electric yellow zig-zag sparks
    drawLightningBolt(
        listOf(Offset(w * 0.16f, h * 0.14f), Offset(w * 0.24f, h * 0.26f), Offset(w * 0.16f, h * 0.36f)),
        theme.accentPrimary,
        if (compact) 1.5f else 2.6f
    )
    drawLightningBolt(
        listOf(Offset(w * 0.84f, h * 0.18f), Offset(w * 0.76f, h * 0.30f), Offset(w * 0.84f, h * 0.42f)),
        theme.accentPrimary,
        if (compact) 1.5f else 2.6f
    )
}

private fun DrawScope.drawGravityFallsPine(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawStarDust(count = if (compact) 18 else 52, seed = 938, color = theme.decorSecondary.copy(alpha = 0.75f))
    // Mysterious golden floating triangle
    val tc = Offset(w * 0.5f, h * (if (compact) 0.38f else 0.26f))
    val ts = min(w, h) * (if (compact) 0.26f else 0.16f)
    val tri = Path().apply {
        moveTo(tc.x, tc.y - ts * 0.85f)
        lineTo(tc.x + ts * 0.88f, tc.y + ts * 0.65f)
        lineTo(tc.x - ts * 0.88f, tc.y + ts * 0.65f)
        close()
    }
    drawPath(tri, theme.accentPrimary.copy(alpha = 0.24f))
    drawPath(tri, theme.accentPrimary.copy(alpha = 0.85f), style = Stroke(if (compact) 2f else 4f, join = StrokeJoin.Round))
    drawCircle(theme.accentPrimary.copy(alpha = 0.82f), ts * 0.18f, Offset(tc.x, tc.y + ts * 0.16f))
    // Pine forest silhouette along bottom
    val count = if (compact) 6 else 10
    val step = w / count
    for (i in 0 until count) {
        val bx = i * step + step * 0.5f
        val bh = h * (0.24f + (i % 3) * 0.08f)
        val tree = Path().apply {
            moveTo(bx, h - bh)
            lineTo(bx + step * 0.55f, h)
            lineTo(bx - step * 0.55f, h)
            close()
        }
        drawPath(tree, Color(0xFF071611).copy(alpha = 0.85f))
    }
}

private fun DrawScope.drawAdventureTimeLand(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonCloud(Offset(w * 0.24f, h * 0.20f), min(w, h) * (if (compact) 0.18f else 0.12f), Color.White.copy(alpha = 0.45f))
    drawCartoonCloud(Offset(w * 0.78f, h * 0.26f), min(w, h) * (if (compact) 0.16f else 0.11f), Color.White.copy(alpha = 0.36f))
    // Subtle rainbow arc across sky
    val arcR = min(w, h) * 0.62f
    val arcColors = listOf(Color(0xFFFF595E), Color(0xFFFFCA3A), Color(0xFF8AC926), Color(0xFF1982C4))
    arcColors.forEachIndexed { idx, col ->
        val rr = arcR - idx * (if (compact) 4f else 9f)
        drawArc(
            col.copy(alpha = 0.32f),
            195f,
            150f,
            false,
            Offset(w * 0.5f - rr, h * 0.78f - rr),
            Size(rr * 2f, rr * 2f),
            style = Stroke(if (compact) 3.5f else 8f, cap = StrokeCap.Round)
        )
    }
    // Lush candy hills at bottom
    val hill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.80f)
        quadraticTo(w * 0.36f, h * 0.66f, w * 0.72f, h * 0.82f)
        quadraticTo(w * 0.9f, h * 0.75f, w, h * 0.79f)
        lineTo(w, h)
        close()
    }
    drawPath(hill, Color(0xFF1E5E1E).copy(alpha = 0.82f))
}

private fun DrawScope.drawScoobyRetro(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // Psychedelic 70s flower/groove concentric swirls
    val centers = listOf(0.20f to 0.26f, 0.82f to 0.32f, 0.50f to 0.70f)
    centers.forEachIndexed { idx, (fx, fy) ->
        val col = if (idx % 2 == 0) theme.accentPrimary else theme.accentSecondary
        val r = min(w, h) * (if (compact) 0.14f else 0.10f)
        val c = Offset(w * fx, h * fy)
        for (p in 0 until 6) {
            val a = p * 60f * PI.toFloat() / 180f
            drawCircle(col.copy(alpha = 0.32f), r * 0.45f, Offset(c.x + cos(a) * r * 0.6f, c.y + sin(a) * r * 0.6f))
        }
        drawCircle(theme.decorSecondary.copy(alpha = 0.52f), r * 0.32f, c)
    }
    drawStarDust(count = if (compact) 16 else 40, seed = 940, color = theme.accentPrimary.copy(alpha = 0.72f))
}

private fun DrawScope.drawLooneyRings(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.46f)
    val maxR = min(w, h) * 0.82f
    val ringColors = listOf(
        Color(0xFFFFD026),
        Color(0xFFFF881A),
        Color(0xFFE6392E),
        Color(0xFF9E1418),
        Color(0xFF5C0A0E)
    )
    for (i in 0 until 5) {
        val rr = maxR * (1f - i * 0.18f)
        drawCircle(ringColors[i].copy(alpha = 0.52f), rr, c)
    }
    drawCircle(Color(0xFF1F0608).copy(alpha = 0.62f), maxR * 0.22f, c)
    drawSparkleStars(if (compact) 6 else 14, seed = 941, color = theme.accentPrimary.copy(alpha = 0.78f), sizePx = if (compact) 5f else 9f)
}

private fun DrawScope.drawSonicTurbo(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    // High-speed diagonal blue-cyan streaks
    for (i in 0..7) {
        val y0 = h * (i * 0.13f)
        drawLine(
            theme.accentSecondary.copy(alpha = 0.22f),
            Offset(-w * 0.1f, y0 + h * 0.12f),
            Offset(w * 1.1f, y0 - h * 0.12f),
            if (compact) 2.5f else 6f,
            cap = StrokeCap.Round
        )
    }
    // Floating gleaming golden power rings
    val rings = listOf(Triple(0.24f, 0.28f, 0.12f), Triple(0.76f, 0.36f, 0.15f), Triple(0.42f, 0.68f, 0.10f))
    for ((fx, fy, fr) in rings) {
        val r = min(w, h) * fr
        drawCircle(theme.accentPrimary.copy(alpha = 0.86f), r, Offset(w * fx, h * fy), style = Stroke(if (compact) 3.5f else 7.5f))
    }
    drawStarDust(count = if (compact) 14 else 40, seed = 942, color = theme.accentSecondary.copy(alpha = 0.85f))
}

private fun DrawScope.drawHulkGamma(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.44f)
    // Heavy radial gamma impact burst
    drawSpeedRays(c, if (compact) 14 else 22, theme.accentPrimary.copy(alpha = 0.18f), theme.accentSecondary.copy(alpha = 0.10f))
    drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.34f), Color.Transparent), c, min(w, h) * 0.65f), min(w, h) * 0.65f, c)
    // Jagged fracture cracks radiating from impact center
    val crackRays = listOf(
        listOf(c, Offset(w * 0.30f, h * 0.22f), Offset(w * 0.14f, h * 0.14f)),
        listOf(c, Offset(w * 0.72f, h * 0.28f), Offset(w * 0.88f, h * 0.16f)),
        listOf(c, Offset(w * 0.26f, h * 0.68f), Offset(w * 0.08f, h * 0.82f)),
        listOf(c, Offset(w * 0.74f, h * 0.66f), Offset(w * 0.90f, h * 0.86f))
    )
    crackRays.forEach { pts ->
        drawLightningBolt(pts, theme.accentPrimary, if (compact) 1.5f else 2.8f)
    }
}

// =========================================================================
// World Cartoon Collection (20 Deterministic Pure-Compose Vector Styles)
// =========================================================================

private fun DrawScope.drawWorldCartoon(theme: ProfileThemePreset, compact: Boolean) {
    val w = size.width
    val h = size.height
    val seed = theme.artSeed
    val shiftX = ((seed % 7) - 3) * 0.035f
    val cx = w * (0.50f + shiftX)
    val cy = h * (if (compact) 0.44f else 0.30f)
    val m = min(w, h)

    when (theme.artStyle % 20) {
        0 -> {
            // Alchemy / Runic magic circles & sacred triangle
            val r = m * (if (compact) 0.34f else 0.24f)
            val c = Offset(cx, cy)
            drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.28f), Color.Transparent), c, r * 1.6f), r * 1.6f, c)
            drawCircle(theme.accentPrimary.copy(alpha = 0.65f), r, c, style = Stroke(if (compact) 1.5f else 3f))
            drawCircle(theme.accentSecondary.copy(alpha = 0.48f), r * 0.78f, c, style = Stroke(if (compact) 1.1f else 2.2f))
            val tri1 = Path().apply {
                for (k in 0..2) {
                    val a = ((k * 120f - 90f) + (seed % 30)) * PI.toFloat() / 180f
                    val px = c.x + cos(a) * r * 0.92f
                    val py = c.y + sin(a) * r * 0.92f
                    if (k == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            val tri2 = Path().apply {
                for (k in 0..2) {
                    val a = ((k * 120f + 90f) + (seed % 30)) * PI.toFloat() / 180f
                    val px = c.x + cos(a) * r * 0.92f
                    val py = c.y + sin(a) * r * 0.92f
                    if (k == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(tri1, theme.decorPrimary.copy(alpha = 0.58f), style = Stroke(if (compact) 1.2f else 2.2f, join = StrokeJoin.Round))
            drawPath(tri2, theme.decorSecondary.copy(alpha = 0.45f), style = Stroke(if (compact) 1.0f else 1.8f, join = StrokeJoin.Round))
            drawStarDust(count = if (compact) 14 else 40, seed = seed, color = theme.decorPrimary.copy(alpha = 0.72f))
        }
        1 -> {
            // Dynamic speed rays & twin lightning arcs
            drawSpeedRays(Offset(cx, h * 0.44f), if (compact) 14 else 24, theme.accentPrimary.copy(alpha = 0.16f), theme.accentSecondary.copy(alpha = 0.08f))
            drawLightningBolt(
                listOf(Offset(w * 0.16f, h * 0.06f), Offset(w * 0.28f, h * 0.24f), Offset(w * 0.14f, h * 0.42f), Offset(w * 0.26f, h * 0.60f)),
                theme.accentPrimary,
                if (compact) 1.4f else 2.6f
            )
            drawLightningBolt(
                listOf(Offset(w * 0.84f, h * 0.10f), Offset(w * 0.72f, h * 0.30f), Offset(w * 0.86f, h * 0.48f)),
                theme.accentSecondary,
                if (compact) 1.3f else 2.4f
            )
            drawStarDust(count = if (compact) 12 else 34, seed = seed, color = Color.White.copy(alpha = 0.7f))
        }
        2 -> {
            // Cyber perspective grid & diagonal laser beams
            val horizonY = h * (0.58f + ((seed % 5) - 2) * 0.025f)
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, theme.accentPrimary.copy(alpha = 0.18f), theme.accentSecondary.copy(alpha = 0.24f)), horizonY - h * 0.18f, h))
            drawPerspectiveGrid(horizonY, if (compact) 7 else 12, theme.accentSecondary.copy(alpha = 0.34f), theme.accentPrimary.copy(alpha = 0.30f), compact)
            drawLine(theme.accentPrimary.copy(alpha = 0.62f), Offset(0f, h * 0.20f), Offset(w * 0.54f, 0f), if (compact) 1.6f else 3.2f)
            drawLine(theme.accentSecondary.copy(alpha = 0.58f), Offset(w * 0.58f, 0f), Offset(w, h * 0.28f), if (compact) 1.6f else 3.2f)
            drawStarDust(count = if (compact) 14 else 38, seed = seed, color = theme.accentSecondary.copy(alpha = 0.75f))
        }
        3 -> {
            // Twilight city skyline & glowing crescent moon
            drawStarDust(count = if (compact) 18 else 58, seed = seed, color = Color.White.copy(alpha = 0.78f))
            val moonC = Offset(w * (0.76f - shiftX), h * 0.20f)
            val moonR = m * (if (compact) 0.14f else 0.09f)
            drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.45f), Color.Transparent), moonC, moonR * 2.8f), moonR * 2.8f, moonC)
            drawCircle(theme.decorPrimary.copy(alpha = 0.90f), moonR, moonC)
            drawCircle(theme.backgroundTop, moonR * 0.80f, Offset(moonC.x - moonR * 0.32f, moonC.y - moonR * 0.16f))
            drawCitySkyline(h, if (compact) 0.38f else 0.28f, Color(0xFF0A0D18).copy(alpha = 0.86f), theme.accentPrimary.copy(alpha = 0.75f), compact, seedShift = seed % 13)
        }
        4 -> {
            // Floating glowing lanterns & misty water reflection
            val lanternCount = if (compact) 5 else 11
            for (i in 0 until lanternCount) {
                val lx = (((i * 79 + seed * 17) % 88) + 6) / 100f * w
                val ly = (((i * 47 + seed * 29) % 62) + 10) / 100f * h
                val lr = m * (if (compact) 0.048f else 0.032f) * (0.8f + (i % 3) * 0.22f)
                val col = if (i % 2 == 0) theme.accentPrimary else theme.accentSecondary
                drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.45f), Color.Transparent), Offset(lx, ly), lr * 3.0f), lr * 3.0f, Offset(lx, ly))
                drawRoundRect(col.copy(alpha = 0.86f), Offset(lx - lr * 0.65f, ly - lr * 0.85f), Size(lr * 1.3f, lr * 1.7f), CornerRadius(lr * 0.4f, lr * 0.4f))
            }
            val water = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.82f)
                quadraticTo(w * 0.5f, h * 0.74f, w, h * 0.84f)
                lineTo(w, h)
                close()
            }
            drawPath(water, Color(0xFF050A14).copy(alpha = 0.55f))
        }
        5 -> {
            // Swirling twilight sky clouds & shooting comet arc
            drawStarDust(count = if (compact) 20 else 65, seed = seed, color = Color.White.copy(alpha = 0.85f))
            val cometStart = Offset(w * 0.14f, h * 0.14f)
            val cometEnd = Offset(w * 0.84f, h * 0.42f)
            drawLine(Brush.linearGradient(listOf(Color.Transparent, theme.accentPrimary.copy(alpha = 0.75f), Color.White), cometStart, cometEnd), cometStart, cometEnd, if (compact) 3f else 6.5f, cap = StrokeCap.Round)
            drawCircle(theme.accentSecondary.copy(alpha = 0.9f), if (compact) 3.5f else 7f, cometEnd)
            drawCartoonCloud(Offset(w * 0.22f, h * 0.68f), m * (if (compact) 0.18f else 0.12f), Color.White.copy(alpha = 0.22f))
            drawCartoonCloud(Offset(w * 0.78f, h * 0.72f), m * (if (compact) 0.20f else 0.14f), theme.decorSecondary.copy(alpha = 0.18f))
        }
        6 -> {
            // Vintage classic cartoon concentric rings & halftone dots
            val c = Offset(cx, h * 0.46f)
            val maxR = m * 0.88f
            for (k in 5 downTo 1) {
                val col = if (k % 2 == 0) theme.accentPrimary else theme.accentSecondary
                drawCircle(col.copy(alpha = 0.16f + k * 0.02f), maxR * (k / 5f), c)
            }
            drawHalftoneDots(if (compact) 16f else 28f, Color.White.copy(alpha = 0.055f), if (compact) 1.5f else 2.6f)
            drawSparkleStars(if (compact) 5 else 11, seed = seed, color = theme.accentPrimary.copy(alpha = 0.75f), sizePx = if (compact) 4.5f else 8.5f)
        }
        7 -> {
            // High-speed checkered racing accents & sweeping velocity curve
            val cell = m * (if (compact) 0.10f else 0.065f)
            val rows = 3
            val cols = (w / cell).toInt() + 1
            for (r in 0 until rows) {
                for (cIdx in 0 until cols) {
                    if ((r + cIdx) % 2 == 0) {
                        drawRect(Color.White.copy(alpha = 0.16f), Offset(cIdx * cell, h * 0.72f + r * cell), Size(cell, cell))
                    }
                }
            }
            val swoosh = Path().apply {
                moveTo(-w * 0.08f, h * 0.56f)
                quadraticTo(w * 0.46f, h * 0.26f, w * 1.08f, h * 0.14f)
            }
            drawPath(swoosh, theme.accentPrimary.copy(alpha = 0.65f), style = Stroke(if (compact) 4f else 10f, cap = StrokeCap.Round))
            drawPath(swoosh, theme.accentSecondary.copy(alpha = 0.72f), style = Stroke(if (compact) 1.6f else 3.5f, cap = StrokeCap.Round))
        }
        8 -> {
            // Underwater light beams, glossy bubbles & ocean wave
            val rayCount = if (compact) 4 else 7
            for (i in 0 until rayCount) {
                val x0 = w * (0.12f + i * 0.13f)
                drawLine(theme.decorSecondary.copy(alpha = 0.14f), Offset(x0, 0f), Offset(x0 - w * 0.16f, h * 0.85f), if (compact) 9f else 24f)
            }
            for (i in 0..6) {
                val bx = (((i * 67 + seed * 13) % 86) + 7) / 100f * w
                val by = (((i * 53 + seed * 19) % 68) + 12) / 100f * h
                val br = m * (0.042f + (i % 3) * 0.022f)
                drawCircle(theme.decorSecondary.copy(alpha = 0.18f), br, Offset(bx, by))
                drawCircle(Color.White.copy(alpha = 0.55f), br, Offset(bx, by), style = Stroke(if (compact) 1.1f else 2f))
            }
            val wave = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.80f)
                quadraticTo(w * 0.35f, h * 0.70f, w * 0.7f, h * 0.82f)
                quadraticTo(w * 0.86f, h * 0.77f, w, h * 0.80f)
                lineTo(w, h)
                close()
            }
            drawPath(wave, theme.backgroundBottom.copy(alpha = 0.75f))
        }
        9 -> {
            // Mystical forest pines & glowing fireflies
            val count = if (compact) 6 else 10
            val step = w / count
            for (i in 0 until count) {
                val bx = i * step + step * 0.5f
                val bh = h * (0.26f + ((i + seed) % 3) * 0.09f)
                val tree = Path().apply {
                    moveTo(bx, h - bh)
                    lineTo(bx + step * 0.56f, h)
                    lineTo(bx - step * 0.56f, h)
                    close()
                }
                drawPath(tree, Color(0xFF06120B).copy(alpha = 0.82f))
            }
            for (i in 0 until (if (compact) 8 else 20)) {
                val fx = (((i * 83 + seed * 11) % 90) + 5) / 100f * w
                val fy = (((i * 41 + seed * 17) % 66) + 8) / 100f * h
                val fr = if (compact) 2.5f else 5f
                drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.85f), Color.Transparent), Offset(fx, fy), fr * 2.8f), fr * 2.8f, Offset(fx, fy))
                drawCircle(Color.White.copy(alpha = 0.85f), fr * 0.45f, Offset(fx, fy))
            }
        }
        10 -> {
            // Playful pastel clouds, rainbow arc & sparkle stars
            drawCartoonCloud(Offset(w * 0.22f, h * 0.20f), m * (if (compact) 0.17f else 0.12f), Color.White.copy(alpha = 0.36f))
            drawCartoonCloud(Offset(w * 0.78f, h * 0.24f), m * (if (compact) 0.15f else 0.10f), Color.White.copy(alpha = 0.30f))
            val arcR = m * 0.62f
            val rainbow = listOf(theme.accentPrimary, theme.accentSecondary, Color(0xFFFFFFFF), theme.decorPrimary)
            rainbow.forEachIndexed { idx, col ->
                val rr = arcR - idx * (if (compact) 4f else 9f)
                drawArc(col.copy(alpha = 0.28f), 195f, 150f, false, Offset(w * 0.5f - rr, h * 0.80f - rr), Size(rr * 2f, rr * 2f), style = Stroke(if (compact) 3.2f else 7.5f, cap = StrokeCap.Round))
            }
            drawSparkleStars(if (compact) 7 else 16, seed = seed, color = Color.White.copy(alpha = 0.82f), sizePx = if (compact) 4.5f else 8.5f)
        }
        11 -> {
            // Rising flame aura & glowing ember sparks
            val count = if (compact) 5 else 8
            for (i in 0 until count) {
                val baseX = (i + 0.5f) * (w / count)
                val fh = h * (0.36f + ((i + seed) % 3) * 0.12f)
                val hw = w / (count * 0.9f)
                val p = Path().apply {
                    moveTo(baseX - hw, h)
                    quadraticTo(baseX - hw * 0.4f, h - fh * 0.62f, baseX, h - fh)
                    quadraticTo(baseX + hw * 0.42f, h - fh * 0.58f, baseX + hw, h)
                    close()
                }
                drawPath(p, Brush.verticalGradient(listOf(theme.accentSecondary.copy(alpha = 0.30f), theme.accentPrimary.copy(alpha = 0.42f), Color.Transparent), h - fh, h))
            }
            drawStarDust(count = if (compact) 16 else 44, seed = seed, color = theme.accentSecondary.copy(alpha = 0.80f))
        }
        12 -> {
            // Diamond / crystalline lattice & sparkling shards
            val step = if (compact) 28f else 58f
            var x = -h
            while (x < w + h) {
                drawLine(theme.accentPrimary.copy(alpha = 0.16f), Offset(x, 0f), Offset(x + h * 0.72f, h), if (compact) 1.0f else 1.8f)
                drawLine(theme.accentSecondary.copy(alpha = 0.10f), Offset(x, h), Offset(x + h * 0.72f, 0f), if (compact) 0.9f else 1.4f)
                x += step
            }
            val cr = m * (if (compact) 0.18f else 0.12f)
            val c = Offset(cx, cy)
            val diamond = Path().apply {
                moveTo(c.x, c.y - cr)
                lineTo(c.x + cr * 0.78f, c.y)
                lineTo(c.x, c.y + cr)
                lineTo(c.x - cr * 0.78f, c.y)
                close()
            }
            drawPath(diamond, theme.accentPrimary.copy(alpha = 0.24f))
            drawPath(diamond, Color.White.copy(alpha = 0.62f), style = Stroke(if (compact) 1.4f else 2.8f, join = StrokeJoin.Round))
            drawSparkleStars(if (compact) 6 else 14, seed = seed, color = Color.White.copy(alpha = 0.75f), sizePx = if (compact) 4.5f else 8f)
        }
        13 -> {
            // Crossed twin energy blade slashes
            val s1 = Offset(w * 0.10f, h * 0.76f)
            val e1 = Offset(w * 0.88f, h * 0.12f)
            val s2 = Offset(w * 0.90f, h * 0.74f)
            val e2 = Offset(w * 0.12f, h * 0.14f)
            drawLine(theme.accentPrimary.copy(alpha = 0.36f), s1, e1, if (compact) 6f else 16f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.88f), s1, e1, if (compact) 1.6f else 3.2f, cap = StrokeCap.Round)
            drawLine(theme.accentSecondary.copy(alpha = 0.34f), s2, e2, if (compact) 5f else 14f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.80f), s2, e2, if (compact) 1.4f else 2.8f, cap = StrokeCap.Round)
            drawStarDust(count = if (compact) 14 else 38, seed = seed, color = theme.decorPrimary.copy(alpha = 0.78f))
        }
        14 -> {
            // Heroic emblem crest & sweeping cape glow
            val c = Offset(cx, cy)
            val r = m * (if (compact) 0.34f else 0.24f)
            drawSpeedRays(c, if (compact) 12 else 20, theme.accentPrimary.copy(alpha = 0.12f), Color.Transparent)
            drawCircle(theme.accentPrimary.copy(alpha = 0.30f), r, c)
            drawCircle(theme.accentSecondary.copy(alpha = 0.65f), r, c, style = Stroke(if (compact) 2f else 4.5f))
            drawFivePointStar(c, r * 0.52f, r * 0.22f, Color.White.copy(alpha = 0.85f))
            val cape = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.74f)
                quadraticTo(w * 0.5f, h * 0.86f, w, h * 0.70f)
                lineTo(w, h)
                close()
            }
            drawPath(cape, theme.accentPrimary.copy(alpha = 0.24f))
        }
        15 -> {
            // Groovy retro swirls & pop geometric circles
            drawSpeedRays(Offset(w * 0.5f, h * 0.45f), if (compact) 10 else 16, theme.accentPrimary.copy(alpha = 0.14f), Color.Transparent)
            for (i in 0..4) {
                val fx = (((i * 71 + seed * 19) % 82) + 9) / 100f * w
                val fy = (((i * 49 + seed * 23) % 68) + 12) / 100f * h
                val rr = m * (0.075f + (i % 3) * 0.035f)
                val col = if (i % 2 == 0) theme.accentPrimary else theme.accentSecondary
                drawCircle(col.copy(alpha = 0.26f), rr, Offset(fx, fy))
                drawCircle(col.copy(alpha = 0.62f), rr, Offset(fx, fy), style = Stroke(if (compact) 1.5f else 2.8f))
            }
            drawSparkleStars(if (compact) 6 else 12, seed = seed, color = Color.White.copy(alpha = 0.75f), sizePx = if (compact) 4.5f else 8f)
        }
        16 -> {
            // Musical wave ribbons & floating note circles
            val rib1 = Path().apply {
                moveTo(0f, h * 0.34f)
                quadraticTo(w * 0.3f, h * 0.16f, w * 0.62f, h * 0.38f)
                quadraticTo(w * 0.85f, h * 0.52f, w, h * 0.28f)
            }
            val rib2 = Path().apply {
                moveTo(0f, h * 0.56f)
                quadraticTo(w * 0.35f, h * 0.72f, w * 0.72f, h * 0.48f)
                quadraticTo(w * 0.9f, h * 0.38f, w, h * 0.52f)
            }
            drawPath(rib1, theme.accentPrimary.copy(alpha = 0.42f), style = Stroke(if (compact) 3f else 6.5f, cap = StrokeCap.Round))
            drawPath(rib2, theme.accentSecondary.copy(alpha = 0.38f), style = Stroke(if (compact) 2.4f else 5f, cap = StrokeCap.Round))
            for (i in 0..4) {
                val nx = w * (0.16f + i * 0.17f)
                val ny = h * (0.24f + ((i + seed) % 3) * 0.16f)
                drawCircle(theme.decorPrimary.copy(alpha = 0.78f), if (compact) 3.5f else 7f, Offset(nx, ny))
                drawLine(theme.decorPrimary.copy(alpha = 0.78f), Offset(nx + (if (compact) 3f else 6f), ny), Offset(nx + (if (compact) 3f else 6f), ny - (if (compact) 11f else 22f)), if (compact) 1.4f else 2.6f)
            }
        }
        17 -> {
            // Cosmic nebula rings, ringed planet & stardust
            val pc = Offset(w * (0.28f + shiftX), h * 0.30f)
            val pr = m * (if (compact) 0.14f else 0.09f)
            drawCircle(Brush.radialGradient(listOf(theme.accentPrimary.copy(alpha = 0.38f), Color.Transparent), Offset(w * 0.72f, h * 0.58f), w * 0.56f), w * 0.56f, Offset(w * 0.72f, h * 0.58f))
            drawCircle(Brush.linearGradient(listOf(theme.accentSecondary, theme.accentPrimary)), pr, pc)
            drawOval(Color.White.copy(alpha = 0.55f), Offset(pc.x - pr * 1.9f, pc.y - pr * 0.36f), Size(pr * 3.8f, pr * 0.72f), style = Stroke(if (compact) 1.4f else 2.6f))
            drawStarDust(count = if (compact) 24 else 72, seed = seed, color = Color.White.copy(alpha = 0.85f))
        }
        18 -> {
            // Athletic court arcs & fast motion ball streak
            val c = Offset(cx, h * 0.48f)
            val cr = m * 0.36f
            drawCircle(theme.accentPrimary.copy(alpha = 0.24f), cr, c, style = Stroke(if (compact) 2f else 4f))
            drawLine(theme.accentSecondary.copy(alpha = 0.26f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), if (compact) 1.5f else 3f)
            val arcPath = Path().apply {
                moveTo(w * 0.08f, h * 0.72f)
                quadraticTo(w * 0.5f, h * 0.10f, w * 0.86f, h * 0.38f)
            }
            drawPath(arcPath, theme.accentPrimary.copy(alpha = 0.65f), style = Stroke(if (compact) 2.2f else 4.5f, cap = StrokeCap.Round))
            drawCircle(theme.accentPrimary.copy(alpha = 0.90f), m * (if (compact) 0.08f else 0.05f), Offset(w * 0.86f, h * 0.38f))
        }
        else -> {
            // Royal / Nusantara folk diamond tapestry & golden crown sparks
            val step = m * (if (compact) 0.24f else 0.16f)
            var row = 0
            var yy = 0f
            while (yy < h + step) {
                var xx = if (row % 2 == 0) 0f else step * 0.5f
                while (xx < w + step) {
                    val dr = step * 0.34f
                    val dPath = Path().apply {
                        moveTo(xx, yy - dr)
                        lineTo(xx + dr, yy)
                        lineTo(xx, yy + dr)
                        lineTo(xx - dr, yy)
                        close()
                    }
                    drawPath(dPath, theme.accentPrimary.copy(alpha = 0.18f), style = Stroke(if (compact) 1.1f else 2f))
                    drawCircle(theme.accentSecondary.copy(alpha = 0.28f), dr * 0.18f, Offset(xx, yy))
                    xx += step
                }
                yy += step * 0.62f
                row++
            }
            drawSparkleStars(if (compact) 6 else 14, seed = seed, color = theme.accentPrimary.copy(alpha = 0.78f), sizePx = if (compact) 4.5f else 8.5f)
        }
    }
}

// =========================================================================
// Shared Lightweight Drawing Helpers
// =========================================================================

private fun DrawScope.drawSpeedRays(center: Offset, rayCount: Int, colorA: Color, colorB: Color) {
    val maxR = size.width.coerceAtLeast(size.height) * 1.25f
    for (i in 0 until rayCount) {
        val a1 = (i * (360f / rayCount)) * PI.toFloat() / 180f
        val a2 = a1 + (0.045f)
        val path = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x + cos(a1) * maxR, center.y + sin(a1) * maxR)
            lineTo(center.x + cos(a2) * maxR, center.y + sin(a2) * maxR)
            close()
        }
        drawPath(path, if (i % 2 == 0) colorA else colorB)
    }
}

private fun DrawScope.drawHalftoneDots(step: Float, color: Color, baseRadius: Float) {
    val w = size.width
    val h = size.height
    var y = step * 0.5f
    while (y < h) {
        val ratio = (1f - (y / h)).coerceIn(0.15f, 1f)
        var x = step * 0.5f
        while (x < w) {
            drawCircle(color.copy(alpha = color.alpha * ratio), baseRadius * ratio, Offset(x, y))
            x += step
        }
        y += step
    }
}

private fun DrawScope.drawPerspectiveGrid(horizonY: Float, cols: Int, verticalColor: Color, horizontalColor: Color, compact: Boolean) {
    val w = size.width
    val h = size.height
    for (i in -cols..cols) {
        drawLine(verticalColor, Offset(w * 0.5f, horizonY), Offset(w * 0.5f + i * (w / (if (compact) 4f else 6f)), h), if (compact) 1.0f else 1.5f)
    }
    var step = 0.08f
    while (step < 1f) {
        val yy = horizonY + (h - horizonY) * (step * step)
        drawLine(horizontalColor, Offset(0f, yy), Offset(w, yy), if (compact) 1.0f else 1.4f)
        step += 0.16f
    }
}

private fun DrawScope.drawCartoonCloud(center: Offset, scale: Float, color: Color) {
    drawCircle(color, scale * 0.52f, Offset(center.x - scale * 0.45f, center.y + scale * 0.08f))
    drawCircle(color, scale * 0.65f, Offset(center.x, center.y - scale * 0.12f))
    drawCircle(color, scale * 0.50f, Offset(center.x + scale * 0.48f, center.y + scale * 0.10f))
}

private fun DrawScope.drawFivePointStar(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (i * 36f - 90f) * PI.toFloat() / 180f
        val x = center.x + cos(angle) * r
        val y = center.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawSparkleStars(count: Int, seed: Int, color: Color, sizePx: Float) {
    val w = size.width
    val h = size.height
    for (i in 0 until count) {
        val cx = (((i * 83 + seed * 19) % 1000) / 1000f) * w
        val cy = (((i * 59 + seed * 23) % 1000) / 1000f) * h * 0.85f
        drawLine(color, Offset(cx - sizePx, cy), Offset(cx + sizePx, cy), 1.6f, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, cy - sizePx), Offset(cx, cy + sizePx), 1.6f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawLightningBolt(points: List<Offset>, glowColor: Color, strokeBase: Float) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }
    drawPath(path, glowColor.copy(alpha = 0.35f), style = Stroke(strokeBase * 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, Color.White.copy(alpha = 0.92f), style = Stroke(strokeBase, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
        drawRect(buildingColor, Offset(bx, by), Size(bw, bh + 4f))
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
        drawCircle(color.copy(alpha = color.alpha * (0.4f + ((i % 4) * 0.15f))), r, Offset(fx * w, fy * h * 0.85f))
    }
}
