//  Abstract :
//
//  Classify the current audio output, and compute the system volume
//  for it.
//
//  Copyright (C) 2026 Stephen Leake.  All Rights Reserved.
//
//  This program is free software; you can redistribute it and/or
//  modify it under terms of the GNU General Public License as
//  published by the Free Software Foundation; either version 3, or
//  (at your option) any later version. This program is distributed in
//  the hope that it will be useful, but WITHOUT ANY WARRANTY; without
//  even the implied warranty of MERCHANTABILITY or FITNESS FOR A
//  PARTICULAR PURPOSE. See the GNU General Public License for more
//  details. You should have received a copy of the GNU General Public
//  License distributed with this program; see file COPYING. If not,
//  write to the Free Software Foundation, 51 Franklin Street, Suite
//  500, Boston, MA 02110-1335, USA.

package org.stephe_leake.music_player_2

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import androidx.preference.PreferenceManager

enum class AudioRoute(val key : String)
{
   Speaker("speaker"),
   Headphones("headphones"),
   LivingRoom("living_room"),
   Kitchen("kitchen")
}

// AudioDeviceInfo, reduced to what classification needs.
data class OutputDevice(val type : Int, val name : String)

object AudioRouting
{
   private val builtinTypes = setOf(
      AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
      AudioDeviceInfo.TYPE_BUILTIN_EARPIECE,
      AudioDeviceInfo.TYPE_TELEPHONY)

   private val headphoneTypes = setOf(
      AudioDeviceInfo.TYPE_WIRED_HEADSET,
      AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
      AudioDeviceInfo.TYPE_USB_HEADSET,
      AudioDeviceInfo.TYPE_BLE_HEADSET,
      AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
      AudioDeviceInfo.TYPE_HEARING_AID)

   private val usbTypes = setOf(
      AudioDeviceInfo.TYPE_USB_HEADSET,
      AudioDeviceInfo.TYPE_USB_DEVICE,
      AudioDeviceInfo.TYPE_USB_ACCESSORY)

   // The route for the connected output devices, or null if there is an
   // external device we do not know about (HDMI, ...).
   // livingRoomName is the Bluetooth device name of the living room
   // receiver; blank means there is none.
   // kitchenName is the name of the kitchen USB audio adapter; blank
   // means any USB audio device is the kitchen.
   fun classify(devices : List<OutputDevice>, livingRoomName : String, kitchenName : String) : AudioRoute?
   {
      val external = devices.filter { it.type !in builtinTypes }

      if (external.isEmpty()) return AudioRoute.Speaker

      if (livingRoomName.isNotBlank() &&
          external.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP &&
                         it.name.equals(livingRoomName.trim(), ignoreCase = true) })
         return AudioRoute.LivingRoom

      if (external.any { it.type in usbTypes &&
                         (kitchenName.isBlank() || it.name.equals(kitchenName.trim(), ignoreCase = true)) })
         return AudioRoute.Kitchen

      if (external.any { it.type in headphoneTypes }) return AudioRoute.Headphones

      return null
   }

   // The route for the currently connected outputs, per preferences.
   fun currentRoute(context : Context) : AudioRoute?
   {
      val prefs        = PreferenceManager.getDefaultSharedPreferences(context)
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

      val livingRoomName = prefs.getString(
         context.getString(R.string.living_room_device_key),
         context.getString(R.string.living_room_device_default))!!
      val kitchenName = prefs.getString(context.getString(R.string.kitchen_device_key), "")!!

      val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
         .map { OutputDevice(it.type, it.productName.toString()) }

      return classify(devices, livingRoomName, kitchenName)
   }

   // String resource id of the system volume preference key for route.
   fun volumePrefKey(route : AudioRoute) : Int =
      when (route)
      {
         AudioRoute.Speaker    -> R.string.system_volume_speaker_key
         AudioRoute.Headphones -> R.string.system_volume_headphones_key
         AudioRoute.LivingRoom -> R.string.system_volume_living_room_key
         AudioRoute.Kitchen    -> R.string.system_volume_kitchen_key
      }

   // Parse a system volume preference: a percent of maximum, 0 .. 100.
   // Returns null if invalid. (A blank preference means "do not
   // change"; callers check for that first.)
   fun parseVolumePercent(text : String) : Int?
   {
      val percent = text.trim().toIntOrNull() ?: return null
      return if (percent in 0..100) percent else null
   }

   // AudioManager stream volume index for percent of maxIndex.
   fun volumeIndex(percent : Int, maxIndex : Int) : Int =
      Math.round(percent * maxIndex / 100.0f).coerceIn(0, maxIndex)
}
