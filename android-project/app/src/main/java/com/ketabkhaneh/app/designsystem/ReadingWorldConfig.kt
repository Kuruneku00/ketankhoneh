package com.ketabkhaneh.app.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.ketabkhaneh.app.R
import com.ketabkhaneh.app.core.EnvironmentTimeResolver
import com.ketabkhaneh.app.database.AmbientSoundId
import com.ketabkhaneh.app.database.AppThemeMode
import com.ketabkhaneh.app.database.EnvironmentTimePhase
import com.ketabkhaneh.app.database.ReadingWorld

@Immutable
data class SoundPresetChannel(
    val soundId: AmbientSoundId,
    val enabledByDefault: Boolean,
    val defaultVolume: Float
)

/**
 * Separates two independent visual layers:
 * 1) [colors]: Global application appearance (Dark default / Light) harmonized gently with the world's accents.
 * 2) [envColors]: The Reading World's own fixed visual identity + automatic environmental time state,
 *    never overwritten by the global Light/Dark toggle.
 */
@Immutable
data class ReadingWorldVisualConfig(
    val world: ReadingWorld,
    val timePhase: EnvironmentTimePhase,
    val effectiveTimeLabelFa: String,
    val colors: KetabkhanehColors,
    val envColors: KetabkhanehColors,
    @DrawableRes val heroDrawableRes: Int,
    val ambientGlowColor: Color,
    val secondaryGlowColor: Color,
    val defaultSoundscape: List<SoundPresetChannel>
)

// --- Fixed World Environmental Identities (independent of global Light/Dark preference) ---

private val MagicalEnvironmentColors = DarkAcademiaColors

private val RainyDayEnvironmentColors = KetabkhanehColors(
    background = Color(0xFF283543),
    surface = Color(0xFF314152),
    elevatedSurface = Color(0xFF3D5064),
    primaryGold = Color(0xFFE0A960),
    softGold = Color(0xFFAEC5DA),
    mutedLavender = Color(0xFF7D9BB8),
    primaryText = Color(0xFFF2F6FA),
    secondaryText = Color(0xFFC5D4E2),
    hairlineBorder = Color(0x36AEC5DA),
    success = Color(0xFF73B091),
    danger = Color(0xFFD67A7A),
    isDark = true
)

private val RainyNightEnvironmentColors = KetabkhanehColors(
    background = Color(0xFF10161F),
    surface = Color(0xFF18212E),
    elevatedSurface = Color(0xFF212D3E),
    primaryGold = Color(0xFFD69F58),
    softGold = Color(0xFF9FB4C9),
    mutedLavender = Color(0xFF6B849E),
    primaryText = Color(0xFFEDF2F7),
    secondaryText = Color(0xFFA7B6C8),
    hairlineBorder = Color(0x289FB4C9),
    success = Color(0xFF6BA387),
    danger = Color(0xFFC96F6F),
    isDark = true
)

private val ClassicStudyDayEnvColors = KetabkhanehColors(
    background = Color(0xFF211A14),
    surface = Color(0xFF2D241C),
    elevatedSurface = Color(0xFF3A2E24),
    primaryGold = Color(0xFFD6AF6B),
    softGold = Color(0xFFB48F55),
    mutedLavender = Color(0xFF997E63),
    primaryText = Color(0xFFF7EFE4),
    secondaryText = Color(0xFFCEBFA9),
    hairlineBorder = Color(0x2ED6AF6B),
    success = Color(0xFF75A37B),
    danger = Color(0xFFC9736B),
    isDark = true
)

private val ClassicStudyNightEnvColors = KetabkhanehColors(
    background = Color(0xFF191410),
    surface = Color(0xFF241D17),
    elevatedSurface = Color(0xFF30261E),
    primaryGold = Color(0xFFCCA35E),
    softGold = Color(0xFFA8834B),
    mutedLavender = Color(0xFF8C735B),
    primaryText = Color(0xFFF5ECE0),
    secondaryText = Color(0xFFC2B29F),
    hairlineBorder = Color(0x28CCA35E),
    success = Color(0xFF709C75),
    danger = Color(0xFFC46C65),
    isDark = true
)

private val ObservatoryPermanentNightColors = KetabkhanehColors(
    background = Color(0xFF0E1222),
    surface = Color(0xFF161C33),
    elevatedSurface = Color(0xFF1F2744),
    primaryGold = Color(0xFFD9BA73),
    softGold = Color(0xFF9D8ED6),
    mutedLavender = Color(0xFF8174BA),
    primaryText = Color(0xFFEEF2FF),
    secondaryText = Color(0xFFA8B2D1),
    hairlineBorder = Color(0x2A9D8ED6),
    success = Color(0xFF6AA493),
    danger = Color(0xFFCB6E7A),
    isDark = true
)

// --- Global App Theme Surfaces (Dark default / Light) harmonized with world accents ---

private fun resolveGlobalAppColors(world: ReadingWorld, themeMode: AppThemeMode): KetabkhanehColors {
    if (themeMode == AppThemeMode.DARK) {
        return when (world) {
            ReadingWorld.MAGICAL_LIBRARY -> DarkAcademiaColors
            ReadingWorld.RAINY_READING_ROOM -> RainyNightEnvironmentColors
            ReadingWorld.CLASSIC_STUDY -> ClassicStudyNightEnvColors
            ReadingWorld.NIGHT_OBSERVATORY -> ObservatoryPermanentNightColors
        }
    }
    // Ordinary Light Theme surfaces (Light Parchment readability) accented delicately per world
    return when (world) {
        ReadingWorld.MAGICAL_LIBRARY -> LightParchmentColors
        ReadingWorld.RAINY_READING_ROOM -> LightParchmentColors.copy(
            primaryGold = Color(0xFF8E6330),
            softGold = Color(0xFF5D768E),
            mutedLavender = Color(0xFF6A7D91)
        )
        ReadingWorld.CLASSIC_STUDY -> LightParchmentColors.copy(
            primaryGold = Color(0xFF946B34),
            softGold = Color(0xFFB38B52),
            mutedLavender = Color(0xFF7D6B57)
        )
        ReadingWorld.NIGHT_OBSERVATORY -> LightParchmentColors.copy(
            primaryGold = Color(0xFF8B6C39),
            softGold = Color(0xFF6E5FA8),
            mutedLavender = Color(0xFF7568A6)
        )
    }
}

object ReadingWorldCatalog {

    fun defaultSoundscapeFor(world: ReadingWorld): List<SoundPresetChannel> = when (world) {
        ReadingWorld.MAGICAL_LIBRARY -> listOf(
            SoundPresetChannel(AmbientSoundId.LIBRARY_QUIET, true, 0.45f),
            SoundPresetChannel(AmbientSoundId.FIREPLACE, true, 0.30f),
            SoundPresetChannel(AmbientSoundId.PAGE_TURN, false, 0.22f),
            SoundPresetChannel(AmbientSoundId.INSTRUMENTAL, false, 0.25f)
        )
        ReadingWorld.RAINY_READING_ROOM -> listOf(
            SoundPresetChannel(AmbientSoundId.RAIN, true, 0.55f),
            SoundPresetChannel(AmbientSoundId.FIREPLACE, true, 0.35f),
            SoundPresetChannel(AmbientSoundId.WIND, true, 0.22f),
            SoundPresetChannel(AmbientSoundId.THUNDER, false, 0.22f),
            SoundPresetChannel(AmbientSoundId.PAGE_TURN, false, 0.18f)
        )
        ReadingWorld.CLASSIC_STUDY -> listOf(
            SoundPresetChannel(AmbientSoundId.LIBRARY_QUIET, true, 0.40f),
            SoundPresetChannel(AmbientSoundId.CLOCK_TICK, true, 0.32f),
            SoundPresetChannel(AmbientSoundId.PAGE_TURN, false, 0.25f),
            SoundPresetChannel(AmbientSoundId.FIREPLACE, false, 0.25f),
            SoundPresetChannel(AmbientSoundId.INSTRUMENTAL, false, 0.22f)
        )
        ReadingWorld.NIGHT_OBSERVATORY -> listOf(
            SoundPresetChannel(AmbientSoundId.WIND, true, 0.42f),
            SoundPresetChannel(AmbientSoundId.LIBRARY_QUIET, true, 0.32f),
            SoundPresetChannel(AmbientSoundId.INSTRUMENTAL, false, 0.28f),
            SoundPresetChannel(AmbientSoundId.PAGE_TURN, false, 0.18f)
        )
    }

    fun resolve(
        world: ReadingWorld,
        themeMode: AppThemeMode,
        timePhase: EnvironmentTimePhase = EnvironmentTimePhase.NIGHT
    ): ReadingWorldVisualConfig {
        val globalColors = resolveGlobalAppColors(world, themeMode)
        val timeLabel = EnvironmentTimeResolver.describeWorldTimeStateFa(world, timePhase)

        return when (world) {
            // World A — Fixed twilight warm magical identity regardless of time or global Light/Dark
            ReadingWorld.MAGICAL_LIBRARY -> ReadingWorldVisualConfig(
                world = world,
                timePhase = timePhase,
                effectiveTimeLabelFa = timeLabel,
                colors = globalColors,
                envColors = MagicalEnvironmentColors,
                heroDrawableRes = R.drawable.hero_grand_library,
                ambientGlowColor = Color(0xFFC6A15B),
                secondaryGlowColor = Color(0xFF8E819F),
                defaultSoundscape = defaultSoundscapeFor(world)
            )
            // World B — Automatic Day/Night states from local device time, never altering global themeMode
            ReadingWorld.RAINY_READING_ROOM -> {
                val isNight = EnvironmentTimeResolver.isRainyNight(timePhase)
                ReadingWorldVisualConfig(
                    world = world,
                    timePhase = timePhase,
                    effectiveTimeLabelFa = timeLabel,
                    colors = globalColors,
                    envColors = if (isNight) RainyNightEnvironmentColors else RainyDayEnvironmentColors,
                    heroDrawableRes = if (isNight) R.drawable.hero_rainy_library_dark else R.drawable.hero_rainy_library_light,
                    ambientGlowColor = if (isNight) Color(0xFF6B92B8) else Color(0xFF93B3D0),
                    secondaryGlowColor = if (isNight) Color(0xFFD69F58) else Color(0xFFE0A960),
                    defaultSoundscape = defaultSoundscapeFor(world)
                )
            }
            // World C — Fixed warm antique academic identity with subtle Day/Evening/Night lighting
            ReadingWorld.CLASSIC_STUDY -> {
                val env = if (timePhase == EnvironmentTimePhase.DAY) ClassicStudyDayEnvColors else ClassicStudyNightEnvColors
                val glow = when (timePhase) {
                    EnvironmentTimePhase.DAY -> Color(0xFFDDC8A2)
                    EnvironmentTimePhase.EVENING -> Color(0xFFD8A054)
                    EnvironmentTimePhase.NIGHT -> Color(0xFFBE8D4B)
                }
                ReadingWorldVisualConfig(
                    world = world,
                    timePhase = timePhase,
                    effectiveTimeLabelFa = timeLabel,
                    colors = globalColors,
                    envColors = env,
                    heroDrawableRes = R.drawable.hero_classic_study_dark,
                    ambientGlowColor = glow,
                    secondaryGlowColor = Color(0xFF8C735B),
                    defaultSoundscape = defaultSoundscapeFor(world)
                )
            }
            // World D — Permanent midnight astronomical observatory regardless of clock or Light/Dark
            ReadingWorld.NIGHT_OBSERVATORY -> ReadingWorldVisualConfig(
                world = world,
                timePhase = EnvironmentTimePhase.NIGHT,
                effectiveTimeLabelFa = timeLabel,
                colors = globalColors,
                envColors = ObservatoryPermanentNightColors,
                heroDrawableRes = R.drawable.hero_observatory_dark,
                ambientGlowColor = Color(0xFF9D8ED6),
                secondaryGlowColor = Color(0xFFD9BA73),
                defaultSoundscape = defaultSoundscapeFor(world)
            )
        }
    }
}

val LocalReadingWorldConfig = staticCompositionLocalOf {
    ReadingWorldCatalog.resolve(ReadingWorld.MAGICAL_LIBRARY, AppThemeMode.DARK, EnvironmentTimePhase.NIGHT)
}
