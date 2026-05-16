package com.suryasakthi.solar.domain.model

data class ActivityLog(
    val id: Int = 0,
    val action: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: LogType = LogType.INFO
)

enum class LogType {
    INFO, SUCCESS, WARNING, ALERT
}
