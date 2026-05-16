package com.suryasakthi.solar.domain.model

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val panelCapacityKwp: Double = 0.0,
    val tariffRate: Double = 0.0,
    val location: String = ""
)
