package com.nik.carradio.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nik.carradio.core.Band
import com.nik.carradio.core.Cap
import com.nik.carradio.core.CruiseTint
import com.nik.carradio.core.RadioController
import com.nik.carradio.core.ScreenStyle
import com.nik.carradio.core.Station
import com.nik.carradio.core.StationStore
import com.nik.carradio.core.TunerOpt
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Google Play screenshots, rendered from the real screens into app/build/screenshots/store/:
 *   ./gradlew :app:testGithubDebugUnitTest --tests com.nik.carradio.ui.StoreScreenshotTest -Pscreenshots=1
 * Phone: 360×640 dp at xxhdpi = 1080×1920 px. Head unit: 853×480 dp at hdpi = 1280×720 px.
 * Station names and radio text are made up, so no real station or artist shows on the listing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class StoreScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Before fun setUp() {
        assumeTrue("set -Pscreenshots=1", System.getProperty("screenshots").orEmpty().isNotEmpty())
        RadioController.update {
            it.copy(backendId = "fyt", backendName = "FYT / Syu MCU tuner", powered = true, band = Band.FM, freqKhz = 101_600,
                caps = setOf(Cap.TUNE, Cap.SEEK, Cap.STEP, Cap.BAND_AM, Cap.SCAN, Cap.RDS), stationName = "Coastline FM",
                radioText = "Now playing: Open Road – The Night Drivers", stereo = true, tp = true, af = true, loc = false,
                opts = mapOf(TunerOpt.TA to true, TunerOpt.AF to true, TunerOpt.LOCAL to false, TunerOpt.STEREO to true),
                status = "Playing via MCU tuner", error = null)
        }
        val names = listOf("Coastline FM" to 101_600, "Desert Beat" to 95_300, "Harbour Talk" to 88_800, "Skyline 104" to 104_100,
            "Classic Gold" to 97_700, "Night Owl Radio" to 106_900, "Traffic & News" to 90_400, "Easy Drive" to 99_200)
        StationStore.update { d ->
            d.copy(stations = names.mapIndexed { i, (n, f) -> Station(i + 1L, Band.FM, f, name = n, favourite = i < 6, position = i, verified = true) })
        }
    }

    private fun capture(name: String, style: ScreenStyle = ScreenStyle.MODERN, content: @Composable () -> Unit = { AppRoot() }) {
        val scheme = if (style == ScreenStyle.CRUISE) cruiseScheme(CruiseTint.AMBER) else themeById("ocean").scheme()
        compose.setContent {
            CompositionLocalProvider(LocalScreenStyle provides style) {
                MaterialTheme(colorScheme = scheme) { Surface(color = scheme.background) { content() } }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/store/$name.png")
    }

    private fun history() = listOf("Open Road – The Night Drivers", "Saltwater – Blue Harbour", "Traffic: slow near the airport junction")
        .forEach { t -> RadioController.update { it.copy(radioText = t) } }

    @Config(qualifiers = "w360dp-h640dp-port-xxhdpi")
    @Test fun phone1Radio() = capture("phone_1_radio")

    @Config(qualifiers = "w360dp-h640dp-port-xxhdpi")
    @Test fun phone2Stations() = capture("phone_2_stations") { StationsScreen() }

    @Config(qualifiers = "w360dp-h640dp-port-xxhdpi")
    @Test fun phone3NightCruise() = capture("phone_3_night_cruise", ScreenStyle.CRUISE)

    @Config(qualifiers = "w360dp-h640dp-port-xxhdpi")
    @Test fun phone4Classic() = capture("phone_4_classic", ScreenStyle.CLASSIC)

    @Config(qualifiers = "w360dp-h640dp-port-xxhdpi")
    @Test fun phone5SongHistory() { history(); capture("phone_5_song_history") { SongHistoryDialog {} } }

    @Config(qualifiers = "w853dp-h480dp-land-hdpi")
    @Test fun headUnit1Radio() = capture("headunit_1_radio")

    @Config(qualifiers = "w853dp-h480dp-land-hdpi")
    @Test fun headUnit2Stations() = capture("headunit_2_stations") { StationsScreen() }

    @Config(qualifiers = "w853dp-h480dp-land-hdpi")
    @Test fun headUnit3NightCruise() = capture("headunit_3_night_cruise", ScreenStyle.CRUISE)

    @Config(qualifiers = "w853dp-h480dp-land-hdpi")
    @Test fun headUnit4Classic() = capture("headunit_4_classic", ScreenStyle.CLASSIC)
}
