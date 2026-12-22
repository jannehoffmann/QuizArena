package de.thm.mni.quizarena.data.duel

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Question(
    @SerialName("question_id") val id: String,
    @SerialName("question_text") val text: String,
    val answers: List<Answer> = emptyList()
)

@Serializable
data class Answer(
    val id: String,
    @SerialName("answer_text") val text: String,
    @SerialName("is_correct") val isCorrect: Boolean
)
