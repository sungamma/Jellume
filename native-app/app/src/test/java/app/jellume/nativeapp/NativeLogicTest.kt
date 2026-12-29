package app.jellume.nativeapp

import app.jellume.nativeapp.data.DolbyVision
import app.jellume.nativeapp.data.MediaSource
import app.jellume.nativeapp.data.MediaStream
import app.jellume.nativeapp.data.Ticks
import app.jellume.nativeapp.player.EngineKind
import app.jellume.nativeapp.player.EngineSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NativeLogicTest {
    private fun source(rangeType: String? = null, dvProfile: Int? = null,
                       infinite: Boolean = false) = MediaSource(
        id = "s1", isInfiniteStream = infinite,
        streams = listOf(MediaStream(index = 0, type = "Video",
            videoRangeType = rangeType, dvProfile = dvProfile)),
    )

    @Test fun dolbyVisionDetected() {
        assertTrue(DolbyVision.isDolbyVision(source("DOVI")))
        assertTrue(DolbyVision.isDolbyVision(source("DOVIWithHDR10")))
        assertTrue(DolbyVision.isDolbyVision(source("DOVIWithHLG")))
        assertTrue(DolbyVision.isDolbyVision(source(null, dvProfile = 7)))
        assertTrue(DolbyVision.isDolbyVision(source(null, dvProfile = 8)))
    }

    @Test fun nonDolbyVisionStaysMpv() {
        assertFalse(DolbyVision.isDolbyVision(source("HDR10")))
        assertFalse(DolbyVision.isDolbyVision(source("HDR10Plus")))
        assertFalse(DolbyVision.isDolbyVision(source("SDR")))
        assertFalse(DolbyVision.isDolbyVision(source(null)))
        assertFalse(DolbyVision.isDolbyVision(null))
        assertFalse(DolbyVision.isDolbyVision(source("DOVI", infinite = true)))
    }

    @Test fun engineSelection() {
        assertEquals(EngineKind.DV, EngineSelector.select(source("DOVIWithHDR10")))
        assertEquals(EngineKind.MPV, EngineSelector.select(source("HDR10")))
        assertEquals(EngineKind.MPV, EngineSelector.select(null))
    }

    @Test fun ticksConversion() {
        assertEquals(10_000L, Ticks.msToTicks(1))
        assertEquals(1_000L, Ticks.ticksToMs(10_000_000L))
        assertEquals(3_723_000L, Ticks.ticksToMs(Ticks.msToTicks(3_723_000L)))
        assertEquals("1:02:03", Ticks.formatMs(3_723_000L))
        assertEquals("2:05", Ticks.formatMs(125_000L))
    }
}
