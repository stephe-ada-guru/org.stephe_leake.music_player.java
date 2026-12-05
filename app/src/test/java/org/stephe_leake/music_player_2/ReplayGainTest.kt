package org.stephe_leake.music_player_2

import com.google.common.collect.ImmutableList
import androidx.media3.common.Metadata
import androidx.media3.extractor.metadata.id3.TextInformationFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReplayGainTest
{
   @Test
   fun parse_gain()
   {
      assertEquals(10.0,  ReplayGain.parseGainDb("+10.00 dB")!!, 1e-9)
      assertEquals(-4.3,  ReplayGain.parseGainDb("-4.3")!!, 1e-9)
      assertEquals(6.0,   ReplayGain.parseGainDb(" 6 db ")!!, 1e-9)
      assertEquals(-15.0, ReplayGain.parseGainDb("-15")!!, 1e-9)
      assertNull(ReplayGain.parseGainDb(""))
      assertNull(ReplayGain.parseGainDb("loud"))
      assertNull(ReplayGain.parseGainDb("1.0 dB extra"))
   }

   @Test
   fun parse_default_volume()
   {
      assertEquals(-15, ReplayGain.parseDefaultVolumeDb("-15"))
      assertEquals(-1,  ReplayGain.parseDefaultVolumeDb(" -1 "))
      assertNull(ReplayGain.parseDefaultVolumeDb("0"))
      assertNull(ReplayGain.parseDefaultVolumeDb("15"))
      assertNull(ReplayGain.parseDefaultVolumeDb("-1.5"))
      assertNull(ReplayGain.parseDefaultVolumeDb("-"))
      assertNull(ReplayGain.parseDefaultVolumeDb(""))
      assertNull(ReplayGain.parseDefaultVolumeDb("loud"))
   }

   @Test
   fun volume_from_default_and_gain()
   {
      assertEquals(0.1778f, ReplayGain.volume(-15.0, 0.0),  1e-4f)
      assertEquals(1.0f,    ReplayGain.volume(-15.0, 15.0), 1e-6f)
      assertEquals(0.5623f, ReplayGain.volume(-15.0, 10.0), 1e-4f)
      assertEquals(0.1084f, ReplayGain.volume(-15.0, -4.3), 1e-4f)
   }

   @Test
   fun volume_clamped_to_full_scale()
   {
      assertEquals(1.0f, ReplayGain.volume(-15.0, 20.0), 1e-6f)
      assertEquals(1.0f, ReplayGain.volume(3.0, 0.0),    1e-6f)
   }

   @Test
   fun boosted_volume()
   {
      // +3 dB is a factor of 1.4125
      assertEquals(0.2512f, ReplayGain.boostedVolume(0.1778f, 3.0), 1e-4f)
      assertEquals(1.0f,    ReplayGain.boostedVolume(0.9f, 3.0),    1e-6f)
      assertEquals(1.0f,    ReplayGain.boostedVolume(1.0f, 3.0),    1e-6f)
   }

   private fun txxx(description : String, value : String) =
      TextInformationFrame("TXXX", description, ImmutableList.of(value))

   @Test
   fun gain_from_metadata()
   {
      val md = Metadata(
         TextInformationFrame("TIT2", null, ImmutableList.of("title")),
         txxx("OTHER", "+3 dB"),
         txxx("REPLAYGAIN_TRACK_GAIN", "+10.00 dB"))

      assertEquals(10.0, ReplayGain.trackGainDb(md)!!, 1e-9)
   }

   @Test
   fun gain_description_case_insensitive()
   {
      assertEquals(2.5, ReplayGain.trackGainDb(Metadata(txxx("replaygain_track_gain", "2.5 dB")))!!, 1e-9)
   }

   @Test
   fun no_gain()
   {
      assertNull(ReplayGain.trackGainDb(null))
      assertNull(ReplayGain.trackGainDb(Metadata()))
      assertNull(ReplayGain.trackGainDb(Metadata(txxx("OTHER", "+3 dB"))))
      assertNull(ReplayGain.trackGainDb(Metadata(txxx("REPLAYGAIN_TRACK_GAIN", "loud"))))
   }
}
