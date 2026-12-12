package com.ketabkhaneh.app

import com.ketabkhaneh.app.core.EnvironmentTimeResolver
import com.ketabkhaneh.app.database.AmbientSoundId
import com.ketabkhaneh.app.database.AnimationIntensity
import com.ketabkhaneh.app.database.AppThemeMode
import com.ketabkhaneh.app.database.EnvironmentTimePhase
import com.ketabkhaneh.app.database.ReadingWorld
import com.ketabkhaneh.app.designsystem.DarkAcademiaColors
import com.ketabkhaneh.app.designsystem.LightParchmentColors
import com.ketabkhaneh.app.designsystem.ReadingWorldCatalog
import com.ketabkhaneh.app.settings.AppPreferences
import com.ketabkhaneh.app.settings.defaultEnabledMapFor
import com.ketabkhaneh.app.settings.defaultVolumeMapFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingWorldTest {

    @Test
    fun freshInstallDefaultsToDarkThemeWithMagicalLibrary() {
        val defaults = AppPreferences()
        assertEquals(AppThemeMode.DARK, defaults.themeMode)
        assertEquals(ReadingWorld.MAGICAL_LIBRARY, defaults.readingWorld)
        assertFalse(defaults.onboardingCompleted)
    }

    @Test
    fun globalThemeTracksThemeModeIndependentlyOfReadingWorld() {
        for (world in ReadingWorld.entries) {
            for (phase in EnvironmentTimePhase.entries) {
                val darkCfg = ReadingWorldCatalog.resolve(world, AppThemeMode.DARK, phase)
                val lightCfg = ReadingWorldCatalog.resolve(world, AppThemeMode.LIGHT, phase)

                assertTrue(darkCfg.colors.isDark)
                assertFalse(lightCfg.colors.isDark)
                // World identity (envColors & hero artwork) stays fixed regardless of global Light/Dark toggle
                assertEquals(darkCfg.envColors, lightCfg.envColors)
                assertEquals(darkCfg.heroDrawableRes, lightCfg.heroDrawableRes)
            }
        }
    }

    @Test
    fun magicalLibraryPreservesOriginalDarkAndLightGlobalPalettesAndFixedIdentity() {
        val darkResolved = ReadingWorldCatalog.resolve(ReadingWorld.MAGICAL_LIBRARY, AppThemeMode.DARK, EnvironmentTimePhase.DAY)
        val lightResolved = ReadingWorldCatalog.resolve(ReadingWorld.MAGICAL_LIBRARY, AppThemeMode.LIGHT, EnvironmentTimePhase.NIGHT)

        assertEquals(DarkAcademiaColors, darkResolved.colors)
        assertEquals(LightParchmentColors, lightResolved.colors)
        assertEquals(DarkAcademiaColors, darkResolved.envColors)
        assertEquals(DarkAcademiaColors, lightResolved.envColors)
        assertEquals(darkResolved.heroDrawableRes, lightResolved.heroDrawableRes)
    }

    @Test
    fun rainyReadingRoomSwitchesAutomaticallyByLocalTimeNotAppTheme() {
        val rainyDayInDarkMode = ReadingWorldCatalog.resolve(
            ReadingWorld.RAINY_READING_ROOM,
            AppThemeMode.DARK,
            EnvironmentTimePhase.DAY
        )
        val rainyDayInLightMode = ReadingWorldCatalog.resolve(
            ReadingWorld.RAINY_READING_ROOM,
            AppThemeMode.LIGHT,
            EnvironmentTimePhase.DAY
        )
        val rainyNightInLightMode = ReadingWorldCatalog.resolve(
            ReadingWorld.RAINY_READING_ROOM,
            AppThemeMode.LIGHT,
            EnvironmentTimePhase.NIGHT
        )

        assertEquals(rainyDayInDarkMode.heroDrawableRes, rainyDayInLightMode.heroDrawableRes)
        assertEquals(rainyDayInDarkMode.envColors, rainyDayInLightMode.envColors)
        assertNotEquals(rainyDayInLightMode.heroDrawableRes, rainyNightInLightMode.heroDrawableRes)
        assertNotEquals(rainyDayInLightMode.envColors, rainyNightInLightMode.envColors)
        assertEquals(R.drawable.hero_rainy_library_light, rainyDayInLightMode.heroDrawableRes)
        assertEquals(R.drawable.hero_rainy_library_dark, rainyNightInLightMode.heroDrawableRes)
    }

    @Test
    fun nightObservatoryIsPermanentlyNightAcrossAllClocksAndGlobalThemes() {
        val obsDayLight = ReadingWorldCatalog.resolve(
            ReadingWorld.NIGHT_OBSERVATORY,
            AppThemeMode.LIGHT,
            EnvironmentTimePhase.DAY
        )
        val obsNightDark = ReadingWorldCatalog.resolve(
            ReadingWorld.NIGHT_OBSERVATORY,
            AppThemeMode.DARK,
            EnvironmentTimePhase.NIGHT
        )

        assertEquals(EnvironmentTimePhase.NIGHT, obsDayLight.timePhase)
        assertEquals(EnvironmentTimePhase.NIGHT, obsNightDark.timePhase)
        assertEquals(R.drawable.hero_observatory_dark, obsDayLight.heroDrawableRes)
        assertEquals(obsNightDark.heroDrawableRes, obsDayLight.heroDrawableRes)
        assertEquals(obsNightDark.envColors, obsDayLight.envColors)
    }

    @Test
    fun offlineEnvironmentTimeResolverCoversDayEveningAndNightAcrossSeasons() {
        // Midday in winter and summer is DAY
        assertEquals(EnvironmentTimePhase.DAY, EnvironmentTimeResolver.resolveForMinuteOfDay(10, 12 * 60))
        assertEquals(EnvironmentTimePhase.DAY, EnvironmentTimeResolver.resolveForMinuteOfDay(175, 12 * 60))
        // Midnight and pre-dawn are NIGHT
        assertEquals(EnvironmentTimePhase.NIGHT, EnvironmentTimeResolver.resolveForMinuteOfDay(10, 2 * 60))
        assertEquals(EnvironmentTimePhase.NIGHT, EnvironmentTimeResolver.resolveForMinuteOfDay(175, 23 * 60))
        // Late winter afternoon around 17:00 transitions into EVENING
        assertEquals(EnvironmentTimePhase.EVENING, EnvironmentTimeResolver.resolveForMinuteOfDay(355, 16 * 60 + 50))
    }

    @Test
    fun everyWorldHasValidDistinctPaletteAndDefaultSoundscape() {
        val darkBackgrounds = ReadingWorld.entries.map {
            ReadingWorldCatalog.resolve(it, AppThemeMode.DARK, EnvironmentTimePhase.NIGHT).colors.background
        }.toSet()
        val envBackgrounds = ReadingWorld.entries.map {
            ReadingWorldCatalog.resolve(it, AppThemeMode.LIGHT, EnvironmentTimePhase.DAY).envColors.background
        }.toSet()

        assertEquals(4, darkBackgrounds.size)
        assertEquals(4, envBackgrounds.size)

        for (world in ReadingWorld.entries) {
            val preset = ReadingWorldCatalog.defaultSoundscapeFor(world)
            assertTrue(preset.isNotEmpty())
            assertTrue(preset.any { it.enabledByDefault })
            preset.forEach { channel ->
                assertTrue(channel.defaultVolume in 0.0f..1.0f)
            }
            val enabledMap = defaultEnabledMapFor(world)
            val volumeMap = defaultVolumeMapFor(world)
            assertEquals(AmbientSoundId.entries.size, enabledMap.size)
            assertEquals(AmbientSoundId.entries.size, volumeMap.size)
        }
    }

    @Test
    fun safeDefaultsDoNotAutoPlayOrEnableLightningFlash() {
        val defaults = AppPreferences()
        assertEquals(AnimationIntensity.FULL, defaults.animationIntensity)
        assertTrue(defaults.particlesEnabled)
        assertTrue(defaults.lightingEffectsEnabled)
        assertTrue(defaults.rainIntensity in 0.25f..1.0f)
        assertFalse(defaults.ambientAudioPlaying)
        assertFalse(defaults.rainLightningEnabled)
        assertTrue(defaults.worldAnimationsEnabled)
        assertNotEquals(0f, defaults.ambientMasterVolume)
    }

    @Test
    fun animationIntensityLevelsAreMonotonicallyOrdered() {
        assertEquals(0f, AnimationIntensity.OFF.scale, 0.001f)
        assertTrue(AnimationIntensity.SUBTLE.scale > AnimationIntensity.OFF.scale)
        assertTrue(AnimationIntensity.FULL.scale > AnimationIntensity.SUBTLE.scale)
        assertEquals(1f, AnimationIntensity.FULL.scale, 0.001f)
    }
}
