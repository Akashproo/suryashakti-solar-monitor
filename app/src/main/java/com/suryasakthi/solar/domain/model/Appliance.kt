package com.suryasakthi.solar.domain.model

data class Appliance(
    val id: Int = 0,
    val name: String,
    val powerRatingWatts: Double,
    val usageHours: Double,
    val category: String,
    val iconName: String,
    val isOn: Boolean = false
) {
    val energyConsumedKwh: Double
        get() = (powerRatingWatts * usageHours) / 1000.0
}
