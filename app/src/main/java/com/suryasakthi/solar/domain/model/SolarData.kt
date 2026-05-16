package com.suryasakthi.solar.domain.model

data class SolarData(
    val id: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val powerGeneratedKw: Double = 0.0,
    val energyKwh: Double = 0.0,
    val energyConsumedKwh: Double = 0.0,
    val energyExportedKwh: Double = 0.0,
    val batteryPercentage: Int = 0,
    val weatherCondition: String = "Sunny",
    val voltage: Double = 230.0,
    val current: Double = 0.0,
    val temperature: Double = 25.0,
    val kitchenUsageKwh: Double = 0.0,
    val hallUsageKwh: Double = 0.0,
    val bedroomUsageKwh: Double = 0.0,
    val outdoorUsageKwh: Double = 0.0
)
