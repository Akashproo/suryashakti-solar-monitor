package com.suryasakthi.solar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.suryasakthi.solar.domain.model.Appliance

@Entity(tableName = "appliances")
data class ApplianceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val powerRatingWatts: Double,
    val usageHours: Double,
    val category: String, // Room or Type
    val iconName: String,
    val isOn: Boolean = false
)

fun ApplianceEntity.toDomain() = Appliance(
    id = id,
    name = name,
    powerRatingWatts = powerRatingWatts,
    usageHours = usageHours,
    category = category,
    iconName = iconName,
    isOn = isOn
)

fun Appliance.toEntity() = ApplianceEntity(
    id = id,
    name = name,
    powerRatingWatts = powerRatingWatts,
    usageHours = usageHours,
    category = category,
    iconName = iconName,
    isOn = isOn
)
