//  Abstract :
//
//  Per-file gain from an ID3 TXXX:REPLAYGAIN_TRACK_GAIN tag.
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

import androidx.media3.common.Metadata
import androidx.media3.extractor.metadata.id3.TextInformationFrame
import kotlin.math.pow

object ReplayGain
{
   const val trackGainDescription : String = "REPLAYGAIN_TRACK_GAIN"

   private val gainRegex = Regex("""^\s*([+-]?(?:\d+\.?\d*|\.\d+))\s*(?:dB)?\s*$""", RegexOption.IGNORE_CASE)

   // Parse a gain in dB, with optional sign and optional "dB" suffix:
   // "+10.00 dB", "-4.3", "6 db". Returns null if invalid.
   fun parseGainDb(text : String) : Double?
   {
      val match = gainRegex.matchEntire(text) ?: return null
      return match.groupValues[1].toDoubleOrNull()
   }

   // Linear ExoPlayer volume for a file with gain trackGainDb (0.0 if
   // the file has no tag) when the default volume is defaultDb.
   // ExoPlayer.setVolume cannot exceed 1.0 (0 dB), so we clamp there.
   fun volume(defaultDb : Double, trackGainDb : Double) : Float
   {
      val db = minOf(defaultDb + trackGainDb, 0.0)
      return 10.0.pow(db / 20.0).toFloat()
   }

   // The value of the first TXXX:REPLAYGAIN_TRACK_GAIN frame in
   // metadata, in dB. Null if there is none, or it is invalid.
   fun trackGainDb(metadata : Metadata?) : Double?
   {
      if (metadata == null) return null

      for (i in 0 until metadata.length())
      {
         val entry = metadata.get(i)
         if (entry is TextInformationFrame &&
             entry.id == "TXXX" &&
             entry.description.equals(trackGainDescription, ignoreCase = true))
         {
            val text = entry.values.firstOrNull() ?: return null
            return parseGainDb(text)
         }
      }
      return null
   }
}
