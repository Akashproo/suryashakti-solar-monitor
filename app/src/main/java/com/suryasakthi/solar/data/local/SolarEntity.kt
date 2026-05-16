package com.suryasakthi.solar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solar_data")
data class SolarEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val powerGeneratedKw: Double,
    val energyKwh: Double,
    val voltage: Double,
    val current: Double,
    val temperature: Double,
    val energyConsumedKwh: Double,
    val energyExportedKwh: Double,
    val batteryPercentage: Int,
    val weatherCondition: String,
    val kitchenUsageKwh: Double = 0.0,
    val hallUsageKwh: Double = 0.0,
    val bedroomUsageKwh: Double = 0.0,
    val outdoorUsageKwh: Double = 0.0
)
