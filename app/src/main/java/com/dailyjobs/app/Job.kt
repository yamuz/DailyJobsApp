package com.dailyjobs.app

import java.io.Serializable

data class Job(
    val id: Int,
    val name: String,
    val hour: Int,
    val minute: Int
) : Serializable {
    fun getTimeString(): String {
        return String.format("%02d:%02d", hour, minute)
    }
}
