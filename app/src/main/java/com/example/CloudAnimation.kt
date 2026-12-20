package com.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Volumetric puff node that composes an organic cumulus cloud billow.
 */
private data class VolumetricPuff(
    val relX: Float,        // Horizontal offset relative to cloud width (-0.45 to +0.45)
    val relY: Float,        // Vertical offset relative to cloud height (-0.35 to +0.20)
    val radiusRatio: Float, // Relative radius of the puff dome (0.28 to 0.58)
    val alphaScale: Float = 1.0f
)

/**
 * High-craft volumetric cloud cluster specification.
 */
private data class RealCloudCluster(
    val id: Int,
    val initialXFraction: Float,
    val yFraction: Float,
    val widthFraction: Float,
    val heightRatio: Float,
    val speedPerSecond: Float,
    val baseAlpha: Float,
    val parallaxLayer: Int, // 0 = high/distant, 1 = midground, 2 = low/foreground
    val puffs: List<VolumetricPuff>
)

private data class CloudAtmosphericPalette(
    val topHighlight: Color,
    val midTone: Color,
    val bottomShadow: Color,
    val baseOpacity: Float,
    val internalGlow: Color? = null
)

/**
 * Realistic Weather-Responsive Volumetric Cloud Engine on Jetpack Compose Canvas.
 * Generates photorealistic, multi-layered, drifting clouds tailored to:
 * - Sunny (delicate high-altitude wispy cirrus streaks)
 * - Partly Cloudy (fluffy, sunlit 3D cumulus clouds with warm golden-hour adaptation)
 * - Cloudy / Overcast (dense rolling stratocumulus deck with atmospheric depth)
 * - Rainy (damp, heavy nimbostratus rain canopy with moisture undertones)
 * - Heavy Rain (dark churning tempest clouds with brooding contrast)
 * - Thunderstorm (towering cumulonimbus billows with internal intra-cloud lightning flash)
 * - Snow (soft, cold winter stratus clouds with frosted ice-blue shading)
 * - Fog (low-hanging rolling mist vapor bands)
 * - Night / Moonlight (luminous nocturnal clouds with silver-cyan lunar edge glow)
 */
@Composable
fun RealisticCloudCanvas(
    animationTimeSeconds: Float,
    cloudDensity: Float, // 0.20f = light wisps, 0.65f = partly cloudy, 1.0f = overcast/storm
    isStormClouds: Boolean,
    isNightClouds: Boolean,
    isDarkTheme: Boolean,
    config: WeatherAnimationConfig,
    modifier: Modifier = Modifier,
    scene: RealisticWeatherScene? = null,
    isGoldenHour: Boolean = false
) {
    // Generate organic 3D cloud clusters with varied cumulus billow structures
    val cloudClusters = remember {
        listOf(
            // Cluster 0: Hero midground cumulus (wide, majestic, central)
            RealCloudCluster(
                id = 0,
                initialXFraction = 0.08f,
                yFraction = 0.12f,
                widthFraction = 0.72f,
                heightRatio = 0.40f,
                speedPerSecond = 0.009f,
                baseAlpha = 0.88f,
                parallaxLayer = 1,
                puffs = listOf(
                    VolumetricPuff(-0.30f, 0.02f, 0.38f, 0.90f),
                    VolumetricPuff(-0.16f, -0.16f, 0.46f, 0.95f),
                    VolumetricPuff(0.04f, -0.26f, 0.52f, 1.00f),
                    VolumetricPuff(0.22f, -0.12f, 0.44f, 0.95f),
                    VolumetricPuff(0.35f, 0.04f, 0.36f, 0.85f),
                    VolumetricPuff(-0.04f, -0.04f, 0.48f, 0.95f)
                )
            ),
            // Cluster 1: Distant background cloud (slower drift, higher altitude)
            RealCloudCluster(
                id = 1,
                initialXFraction = 0.62f,
                yFraction = 0.06f,
                widthFraction = 0.54f,
                heightRatio = 0.36f,
                speedPerSecond = 0.005f,
                baseAlpha = 0.68f,
                parallaxLayer = 0,
                puffs = listOf(
                    VolumetricPuff(-0.25f, 0.01f, 0.35f, 0.85f),
                    VolumetricPuff(-0.08f, -0.15f, 0.42f, 0.92f),
                    VolumetricPuff(0.12f, -0.20f, 0.45f, 0.95f),
                    VolumetricPuff(0.28f, -0.02f, 0.34f, 0.80f)
                )
            ),
            // Cluster 2: Floating lower-mid cumulus (rich volume)
            RealCloudCluster(
                id = 2,
                initialXFraction = 0.38f,
                yFraction = 0.22f,
                widthFraction = 0.66f,
                heightRatio = 0.42f,
                speedPerSecond = 0.012f,
                baseAlpha = 0.82f,
                parallaxLayer = 1,
                puffs = listOf(
                    VolumetricPuff(-0.28f, 0.02f, 0.36f, 0.88f),
                    VolumetricPuff(-0.12f, -0.18f, 0.48f, 0.98f),
                    VolumetricPuff(0.08f, -0.22f, 0.50f, 1.00f),
                    VolumetricPuff(0.26f, -0.08f, 0.42f, 0.90f),
                    VolumetricPuff(0.36f, 0.05f, 0.32f, 0.80f)
                )
            ),
            // Cluster 3: Subtle low atmospheric cloud (faster scud/drift)
            RealCloudCluster(
                id = 3,
                initialXFraction = 0.84f,
                yFraction = 0.32f,
                widthFraction = 0.58f,
                heightRatio = 0.34f,
                speedPerSecond = 0.015f,
                baseAlpha = 0.64f,
                parallaxLayer = 2,
                puffs = listOf(
                    VolumetricPuff(-0.24f, 0.00f, 0.34f, 0.85f),
                    VolumetricPuff(-0.06f, -0.12f, 0.42f, 0.90f),
                    VolumetricPuff(0.14f, -0.15f, 0.44f, 0.92f),
                    VolumetricPuff(0.30f, 0.02f, 0.32f, 0.80f)
                )
            ),
            // Cluster 4: High sweeping bank (adds canopy depth for cloudy/overcast)
            RealCloudCluster(
                id = 4,
                initialXFraction = 0.20f,
                yFraction = 0.04f,
                widthFraction = 0.82f,
                heightRatio = 0.38f,
                speedPerSecond = 0.007f,
                baseAlpha = 0.74f,
                parallaxLayer = 0,
                puffs = listOf(
                    VolumetricPuff(-0.35f, 0.04f, 0.36f, 0.85f),
                    VolumetricPuff(-0.18f, -0.14f, 0.46f, 0.92f),
                    VolumetricPuff(0.02f, -0.24f, 0.52f, 0.98f),
                    VolumetricPuff(0.20f, -0.16f, 0.48f, 0.94f),
                    VolumetricPuff(0.36f, 0.02f, 0.38f, 0.88f)
                )
            ),
            // Cluster 5: Mid-horizon filler for overcast/rain density
            RealCloudCluster(
                id = 5,
                initialXFraction = 0.52f,
                yFraction = 0.18f,
                widthFraction = 0.68f,
                heightRatio = 0.38f,
                speedPerSecond = 0.011f,
                baseAlpha = 0.78f,
                parallaxLayer = 1,
                puffs = listOf(
                    VolumetricPuff(-0.26f, 0.02f, 0.36f, 0.88f),
                    VolumetricPuff(-0.10f, -0.16f, 0.44f, 0.95f),
                    VolumetricPuff(0.10f, -0.20f, 0.48f, 0.98f),
                    VolumetricPuff(0.28f, -0.06f, 0.40f, 0.88f)
                )
            )
        )
    }

    val effectiveScene = scene ?: when {
        isStormClouds -> RealisticWeatherScene.THUNDERSTORM
        isNightClouds -> RealisticWeatherScene.NIGHT_SKY
        cloudDensity >= 0.9f -> RealisticWeatherScene.CLOUDY
        cloudDensity >= 0.5f -> RealisticWeatherScene.PARTLY_CLOUDY
        else -> RealisticWeatherScene.SUNNY
    }

    val activeCloudCount = when (effectiveScene) {
        RealisticWeatherScene.SUNNY -> 2 // High cirrus wisps
        RealisticWeatherScene.PARTLY_CLOUDY -> 3
        RealisticWeatherScene.CLOUDY, RealisticWeatherScene.RAINY -> 5
        RealisticWeatherScene.HEAVY_RAIN, RealisticWeatherScene.THUNDERSTORM -> 6
        RealisticWeatherScene.SNOW -> 4
        RealisticWeatherScene.FOG -> 3
        RealisticWeatherScene.NIGHT_SKY, RealisticWeatherScene.CLEAR_MOONLIGHT -> 3
    }.let { count ->
        (count * config.particleDensityMultiplier).roundToInt().coerceIn(1, cloudClusters.size)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val palette = resolveCloudPalette(
            scene = effectiveScene,
            isGoldenHour = isGoldenHour,
            isDarkTheme = isDarkTheme,
            timeSeconds = animationTimeSeconds
        )

        // 1. Scene-specific atmospheric cloud canopy / wisps
        when (effectiveScene) {
            RealisticWeatherScene.SUNNY -> {
                // High-altitude delicate wispy cirrus streaks
                drawCirrusWisps(
                    w = w,
                    h = h,
                    timeSeconds = animationTimeSeconds,
                    isGoldenHour = isGoldenHour,
                    isDarkTheme = isDarkTheme
                )
            }
            RealisticWeatherScene.CLOUDY,
            RealisticWeatherScene.RAINY,
            RealisticWeatherScene.HEAVY_RAIN,
            RealisticWeatherScene.THUNDERSTORM -> {
                // Dense overcast upper ceiling canopy providing dramatic atmospheric coverage
                drawOvercastCanopyDeck(
                    w = w,
                    h = h,
                    timeSeconds = animationTimeSeconds,
                    palette = palette,
                    isStormy = isStormClouds || effectiveScene == RealisticWeatherScene.THUNDERSTORM
                )
            }
            RealisticWeatherScene.FOG -> {
                // Horizontal rolling vapor mist layers
                drawRollingMistLayers(
                    w = w,
                    h = h,
                    timeSeconds = animationTimeSeconds,
                    isDarkTheme = isDarkTheme
                )
            }
            else -> Unit
        }

        // 2. Multi-layered 3D volumetric cumulus billows
        if (effectiveScene != RealisticWeatherScene.SUNNY && effectiveScene != RealisticWeatherScene.FOG) {
            drawVolumetricCloudClusters(
                w = w,
                h = h,
                timeSeconds = animationTimeSeconds,
                clusters = cloudClusters.take(activeCloudCount),
                palette = palette,
                cloudDensity = cloudDensity
            )
        }
    }
}

/**
 * Resolves authentic lighting, highlights, mid-tones and underside ambient shadows for each weather scene.
 */
private fun resolveCloudPalette(
    scene: RealisticWeatherScene,
    isGoldenHour: Boolean,
    isDarkTheme: Boolean,
    timeSeconds: Float
): CloudAtmosphericPalette {
    if (isGoldenHour) {
        return CloudAtmosphericPalette(
            topHighlight = Color(0xFFFFEDD5),      // Warm sunlit peach/coral
            midTone = Color(0xFFFED7AA),           // Golden sunset cloud body
            bottomShadow = Color(0xFF6B21A8).copy(alpha = 0.45f), // Twilight violet shadow
            baseOpacity = 0.52f
        )
    }

    return when (scene) {
        RealisticWeatherScene.SUNNY -> CloudAtmosphericPalette(
            topHighlight = Color(0xFFFFFFFF),
            midTone = Color(0xFFF8FAFC),
            bottomShadow = Color(0xFFBAE6FD).copy(alpha = 0.35f),
            baseOpacity = if (isDarkTheme) 0.22f else 0.38f
        )
        RealisticWeatherScene.PARTLY_CLOUDY -> CloudAtmosphericPalette(
            topHighlight = Color(0xFFFFFFFF),       // Sunlit brilliant white
            midTone = Color(0xFFF1F5F9),            // Pure cumulus body
            bottomShadow = Color(0xFF94A3B8),       // Atmospheric blue-gray underside
            baseOpacity = if (isDarkTheme) 0.42f else 0.58f
        )
        RealisticWeatherScene.CLOUDY -> CloudAtmosphericPalette(
            topHighlight = Color(0xFFE2E8F0),       // Luminous silver-gray highland
            midTone = Color(0xFFCBD5E1),            // Stratocumulus body
            bottomShadow = Color(0xFF475569),       // Heavy underside shadow
            baseOpacity = if (isDarkTheme) 0.56f else 0.72f
        )
        RealisticWeatherScene.RAINY -> CloudAtmosphericPalette(
            topHighlight = Color(0xFF94A3B8),       // Damp silver-slate
            midTone = Color(0xFF64748B),            // Moisture-laden rain cloud
            bottomShadow = Color(0xFF1E293B),       // Brooding cobalt-navy base
            baseOpacity = 0.65f
        )
        RealisticWeatherScene.HEAVY_RAIN -> CloudAtmosphericPalette(
            topHighlight = Color(0xFF64748B),       // Dark stormy slate
            midTone = Color(0xFF334155),            // Churning storm belly
            bottomShadow = Color(0xFF0F172A),       // Pitch-navy base
            baseOpacity = 0.76f
        )
        RealisticWeatherScene.THUNDERSTORM -> {
            // Intra-cloud lightning flash pulse (soft periodic illumination)
            val cycle = (timeSeconds % 5.5f)
            val isFlashing = (cycle in 1.8f..2.02f) || (cycle in 2.15f..2.28f)
            val flashHighlight = if (isFlashing) Color(0xFFEDE9FE) else Color(0xFF64748B)
            val flashMidtone = if (isFlashing) Color(0xFFA78BFA) else Color(0xFF2E1065)

            CloudAtmosphericPalette(
                topHighlight = flashHighlight,
                midTone = flashMidtone,
                bottomShadow = Color(0xFF0A071B),
                baseOpacity = if (isFlashing) 0.85f else 0.74f,
                internalGlow = if (isFlashing) Color(0xFFC084FC).copy(alpha = 0.55f) else null
            )
        }
        RealisticWeatherScene.SNOW -> CloudAtmosphericPalette(
            topHighlight = Color(0xFFFFFFFF),       // Cold frosted white
            midTone = Color(0xFFE2E8F0),            // Winter stratus body
            bottomShadow = Color(0xFF94A3B8),       // Icy lavender-gray shadow
            baseOpacity = 0.55f
        )
        RealisticWeatherScene.FOG -> CloudAtmosphericPalette(
            topHighlight = Color(0xFFE2E8F0),
            midTone = Color(0xFFCBD5E1),
            bottomShadow = Color(0xFF64748B),
            baseOpacity = 0.45f
        )
        RealisticWeatherScene.NIGHT_SKY, RealisticWeatherScene.CLEAR_MOONLIGHT -> CloudAtmosphericPalette(
            topHighlight = Color(0xFFBAE6FD).copy(alpha = 0.85f), // Lunar cyan-silver rim
            midTone = Color(0xFF1E293B),                          // Midnight slate body
            bottomShadow = Color(0xFF090D1A),                     // Cosmic abyss base
            baseOpacity = 0.36f
        )
    }
}

/**
 * Renders multi-layered 3D volumetric cumulus billows with organic dome puffs and soft base condensation.
 */
private fun DrawScope.drawVolumetricCloudClusters(
    w: Float,
    h: Float,
    timeSeconds: Float,
    clusters: List<RealCloudCluster>,
    palette: CloudAtmosphericPalette,
    cloudDensity: Float
) {
    clusters.forEach { cluster ->
        val travelSpan = w * (1.2f + cluster.widthFraction)
        val rawX = (cluster.initialXFraction * w + timeSeconds * cluster.speedPerSecond * w) % travelSpan
        val currentCenterX = rawX - (cluster.widthFraction * w * 0.5f)
        val currentCenterY = h * cluster.yFraction

        val cloudWidth = w * cluster.widthFraction
        val cloudHeight = cloudWidth * cluster.heightRatio

        val clusterAlpha = (palette.baseOpacity * cluster.baseAlpha * (0.65f + cloudDensity * 0.35f))
            .coerceIn(0.08f, 0.85f)

        // A. Optional internal lightning glow for thunderstorms
        if (palette.internalGlow != null) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.internalGlow,
                        Color.Transparent
                    ),
                    center = Offset(currentCenterX, currentCenterY),
                    radius = cloudWidth * 0.45f
                ),
                radius = cloudWidth * 0.45f,
                center = Offset(currentCenterX, currentCenterY)
            )
        }

        // B. Base Flat Condensation Foundation (horizontal atmospheric boundary)
        val baseWidth = cloudWidth * 0.86f
        val baseHeight = cloudHeight * 0.46f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    palette.midTone.copy(alpha = clusterAlpha * 0.85f),
                    palette.bottomShadow.copy(alpha = clusterAlpha * 0.95f),
                    Color.Transparent
                ),
                startY = currentCenterY,
                endY = currentCenterY + baseHeight
            ),
            topLeft = Offset(currentCenterX - baseWidth * 0.5f, currentCenterY - baseHeight * 0.2f),
            size = Size(baseWidth, baseHeight),
            cornerRadius = CornerRadius(baseHeight * 0.4f, baseHeight * 0.4f)
        )

        // C. Billowing Volumetric Cumulus Puffs (top-down lighting gradient on each dome)
        cluster.puffs.forEach { puff ->
            val domeCenterX = currentCenterX + (puff.relX * cloudWidth)
            val domeCenterY = currentCenterY + (puff.relY * cloudHeight)
            val domeRadius = cloudHeight * puff.radiusRatio
            val domeAlpha = (clusterAlpha * puff.alphaScale).coerceIn(0.05f, 0.90f)

            // Light comes from above: gradient center is slightly elevated
            val lightCenter = Offset(domeCenterX, domeCenterY - domeRadius * 0.28f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.topHighlight.copy(alpha = domeAlpha * 0.95f),
                        palette.midTone.copy(alpha = domeAlpha * 0.82f),
                        palette.bottomShadow.copy(alpha = domeAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = lightCenter,
                    radius = domeRadius * 1.08f
                ),
                radius = domeRadius,
                center = Offset(domeCenterX, domeCenterY)
            )
        }
    }
}

/**
 * Renders high-altitude wispy cirrus streaks for Sunny & Fair conditions.
 */
private fun DrawScope.drawCirrusWisps(
    w: Float,
    h: Float,
    timeSeconds: Float,
    isGoldenHour: Boolean,
    isDarkTheme: Boolean
) {
    val wispColor = if (isGoldenHour) {
        Color(0xFFFED7AA).copy(alpha = 0.28f)
    } else if (isDarkTheme) {
        Color(0xFFBAE6FD).copy(alpha = 0.16f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.25f)
    }

    val wisps = listOf(
        Triple(0.08f, 0.05f, 0.65f),
        Triple(0.45f, 0.12f, 0.55f),
        Triple(0.18f, 0.18f, 0.70f)
    )

    wisps.forEachIndexed { idx, (initX, yFrac, lenFrac) ->
        val drift = (initX * w + timeSeconds * (4.dp.toPx() + idx * 1.5f)) % (w * 1.5f) - (w * 0.25f)
        val cy = h * yFrac
        val length = w * lenFrac

        val path = Path().apply {
            moveTo(drift, cy)
            quadraticTo(
                drift + length * 0.45f,
                cy - 12.dp.toPx() * (if (idx % 2 == 0) 1f else -1f),
                drift + length,
                cy + 6.dp.toPx()
            )
        }

        drawPath(
            path = path,
            color = wispColor,
            style = Stroke(
                width = 5.dp.toPx() + (idx * 2.dp.toPx()),
                cap = StrokeCap.Round
            )
        )
    }
}

/**
 * Dense layered stratocumulus deck covering the upper sky for Cloudy/Rainy/Storm conditions.
 */
private fun DrawScope.drawOvercastCanopyDeck(
    w: Float,
    h: Float,
    timeSeconds: Float,
    palette: CloudAtmosphericPalette,
    isStormy: Boolean
) {
    val deckHeight = h * (if (isStormy) 0.44f else 0.38f)
    val waveOffset = sin(timeSeconds * 0.18f) * 10.dp.toPx()

    // Smooth gradient atmospheric cloud deck
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.bottomShadow.copy(alpha = if (isStormy) 0.68f else 0.52f),
                palette.midTone.copy(alpha = if (isStormy) 0.48f else 0.36f),
                Color.Transparent
            ),
            startY = 0f,
            endY = deckHeight + waveOffset
        ),
        topLeft = Offset.Zero,
        size = Size(w, deckHeight + waveOffset)
    )

    // Rolling stratocumulus billow puffs across the lower edge of the deck
    val puffCount = 5
    val stepW = w / (puffCount - 1)
    for (i in 0 until puffCount) {
        val px = i * stepW + (sin(timeSeconds * 0.22f + i * 1.2f) * 14.dp.toPx())
        val py = deckHeight * 0.68f + (sin(timeSeconds * 0.15f + i * 0.8f) * 8.dp.toPx())
        val r = w * 0.26f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.topHighlight.copy(alpha = 0.28f),
                    palette.midTone.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = Offset(px, py - r * 0.2f),
                radius = r
            ),
            radius = r,
            center = Offset(px, py)
        )
    }
}

/**
 * Low-altitude rolling horizontal vapor bands for Fog & Mist conditions.
 */
private fun DrawScope.drawRollingMistLayers(
    w: Float,
    h: Float,
    timeSeconds: Float,
    isDarkTheme: Boolean
) {
    val mistColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFFCBD5E1)

    val layers = listOf(
        Pair(0.24f, 0.012f),
        Pair(0.38f, -0.009f),
        Pair(0.55f, 0.015f)
    )

    layers.forEachIndexed { idx, (yFrac, speed) ->
        val travel = (timeSeconds * speed * w) % w
        val cy = h * yFrac
        val bandH = 46.dp.toPx() + idx * 16.dp.toPx()

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    mistColor.copy(alpha = 0.18f + idx * 0.05f),
                    Color.Transparent
                ),
                startY = cy - bandH * 0.5f,
                endY = cy + bandH * 0.5f
            ),
            topLeft = Offset(-w * 0.2f + travel, cy - bandH * 0.5f),
            size = Size(w * 1.4f, bandH),
            cornerRadius = CornerRadius(bandH * 0.5f, bandH * 0.5f)
        )
    }
}
