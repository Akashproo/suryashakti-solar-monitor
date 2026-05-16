package com.suryasakthi.solar.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SolarDataStore @Inject constructor(@ApplicationContext context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("solar_prefs", Context.MODE_PRIVATE)

    fun saveData(
        power: String,
        energy: String,
        usage: String,
        kitchen: String,
        bedroom: String,
        bathroom: String,
        office: String
    ) {
        prefs.edit().apply {
            putString("current_power", power)
            putString("today_energy", energy)
            putString("solar_usage", usage)
            putString("usage_kitchen", kitchen)
            putString("usage_bedroom", bedroom)
            putString("usage_bathroom", bathroom)
            putString("usage_office", office)
            apply()
        }
    }

    fun getData(): Map<String, String> {
        return mapOf(
            "current_power" to (prefs.getString("current_power", "0.0") ?: "0.0"),
            "today_energy" to (prefs.getString("today_energy", "0.0") ?: "0.0"),
            "solar_usage" to (prefs.getString("solar_usage", "0") ?: "0"),
            "usage_kitchen" to (prefs.getString("usage_kitchen", "0") ?: "0"),
            "usage_bedroom" to (prefs.getString("usage_bedroom", "0") ?: "0"),
            "usage_bathroom" to (prefs.getString("usage_bathroom", "0") ?: "0"),
            "usage_office" to (prefs.getString("usage_office", "0") ?: "0")
        )
    }
}
