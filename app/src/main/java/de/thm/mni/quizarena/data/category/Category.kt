package de.thm.mni.quizarena.data.category

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String
)
