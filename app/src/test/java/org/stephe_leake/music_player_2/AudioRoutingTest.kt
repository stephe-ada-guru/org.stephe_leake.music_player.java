package org.stephe_leake.music_player_2

import android.media.AudioDeviceInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AudioRoutingTest
{
   private val speaker   = OutputDevice(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, "Phone")
   private val wired     = OutputDevice(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, "Headphones")
   private val earbuds   = OutputDevice(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, "Buds")
   private val livingRm  = OutputDevice(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, "RF-BTR319")
   private val hdmi      = OutputDevice(AudioDeviceInfo.TYPE_HDMI, "TV")
   private val usb       = OutputDevice(AudioDeviceInfo.TYPE_USB_HEADSET, "USB-C Adapter")
   private val name      = "RF-BTR319"

   @Test
   fun classify()
   {
      assertEquals(AudioRoute.Speaker,    AudioRouting.classify(listOf(speaker), name, ""))
      assertEquals(AudioRoute.Headphones, AudioRouting.classify(listOf(speaker, wired), name, ""))
      assertEquals(AudioRoute.Headphones, AudioRouting.classify(listOf(speaker, earbuds), name, ""))
      assertEquals(AudioRoute.LivingRoom, AudioRouting.classify(listOf(speaker, livingRm), name, ""))
      assertEquals(AudioRoute.LivingRoom, AudioRouting.classify(listOf(speaker, wired, livingRm), " rf-btr319 ", ""))
      assertNull(AudioRouting.classify(listOf(speaker, hdmi), name, ""))
   }

   @Test
   fun classify_no_living_room_name()
   {
      assertEquals(AudioRoute.Headphones, AudioRouting.classify(listOf(speaker, livingRm), "", ""))
   }

   @Test
   fun classify_kitchen()
   {
      // blank kitchen name: any USB audio device
      assertEquals(AudioRoute.Kitchen,    AudioRouting.classify(listOf(speaker, usb), name, ""))
      assertEquals(AudioRoute.Kitchen,    AudioRouting.classify(listOf(speaker, usb), name, "usb-c adapter"))
      assertEquals(AudioRoute.Headphones, AudioRouting.classify(listOf(speaker, usb), name, "Other"))
      assertEquals(AudioRoute.LivingRoom, AudioRouting.classify(listOf(speaker, usb, livingRm), name, ""))
   }

   @Test
   fun parse_volume_percent()
   {
      assertEquals(0,   AudioRouting.parseVolumePercent("0"))
      assertEquals(60,  AudioRouting.parseVolumePercent(" 60 "))
      assertEquals(100, AudioRouting.parseVolumePercent("100"))
      assertNull(AudioRouting.parseVolumePercent("101"))
      assertNull(AudioRouting.parseVolumePercent("-1"))
      assertNull(AudioRouting.parseVolumePercent("loud"))
      assertNull(AudioRouting.parseVolumePercent(""))
   }

   @Test
   fun volume_index()
   {
      assertEquals(0,  AudioRouting.volumeIndex(0, 15))
      assertEquals(9,  AudioRouting.volumeIndex(60, 15))
      assertEquals(15, AudioRouting.volumeIndex(100, 15))
      assertEquals(8,  AudioRouting.volumeIndex(50, 15))
   }
}
