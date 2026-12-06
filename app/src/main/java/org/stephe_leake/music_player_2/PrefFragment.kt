//  Abstract :
//
//  Preference User Interface to Stephe's Music Player.
//
//  Copyright (C) 2024 Stephen Leake.  All Rights Reserved.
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

import android.os.Bundle
import android.widget.Toast
import androidx.preference.PreferenceFragmentCompat

class PrefFragment : PreferenceFragmentCompat()
{
   override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?)
   {
       setPreferencesFromResource(R.xml.preferences, rootKey)

       // Reject a bad value here, where the user can fix it, rather than
       // when it is used.
       findPreference<androidx.preference.Preference>(getString(R.string.default_volume_key))
          ?.setOnPreferenceChangeListener { _, newValue ->
             val valid = (newValue.toString().toIntOrNull() ?: 0) < 0
             if (!valid)
                Toast.makeText(requireContext(), R.string.default_volume_invalid, Toast.LENGTH_LONG).show()
             valid
          }

       for (key in listOf(R.string.system_volume_speaker_key,
                          R.string.system_volume_headphones_key,
                          R.string.system_volume_living_room_key,
                          R.string.system_volume_kitchen_key))
          findPreference<androidx.preference.Preference>(getString(key))
             ?.setOnPreferenceChangeListener { _, newValue ->
                val text  = newValue.toString()
                val valid = text.isBlank() || AudioRouting.parseVolumePercent(text) != null
                if (!valid)
                   Toast.makeText(requireContext(), R.string.system_volume_invalid, Toast.LENGTH_LONG).show()
                valid
             }
   }
}
