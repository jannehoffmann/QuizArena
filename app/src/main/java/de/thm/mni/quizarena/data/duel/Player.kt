package de.thm.mni.quizarena.data.duel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Player(
    @SerialName("profile_id") val profileId: String,
    val profiles: ProfileName,
    val score: Int
)

@Serializable
data class ProfileName(val username: String)