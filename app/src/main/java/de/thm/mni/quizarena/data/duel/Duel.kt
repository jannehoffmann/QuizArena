package de.thm.mni.quizarena.data.duel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Duel(
    val id: String,
    val code: String,
    val status: String,
    @SerialName("created_by") val createdBy: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("max_number_of_players") val maxNumberOfPlayers: Int,
    @SerialName("current_question_index") val currentQuestionIndex: Int,
    @SerialName("current_question_started_at") val currentQuestionStartedAt: String? = null
)