package com.suryasakthi.solar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.suryasakthi.solar.domain.model.ActivityLog
import com.suryasakthi.solar.domain.model.LogType

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val action: String,
    val timestamp: Long,
    val type: String
)

fun ActivityLogEntity.toDomain() = ActivityLog(
    id = id,
    action = action,
    timestamp = timestamp,
    type = LogType.valueOf(type)
)

fun ActivityLog.toEntity() = ActivityLogEntity(
    id = id,
    action = action,
    timestamp = timestamp,
    type = type.name
)
