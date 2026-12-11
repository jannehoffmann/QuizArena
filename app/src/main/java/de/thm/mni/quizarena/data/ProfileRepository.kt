package de.thm.mni.quizarena.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    val username: String
)

object ProfileRepository {
    fun currentEmail(): String? =
        supabase.auth.currentUserOrNull()?.email

    suspend fun loadOwnProfile(): Profile {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Nicht eingeloggt")
        return supabase.from("profiles")
            .select {
                filter { eq("id", userId) }
            }
            .decodeSingle<Profile>()
    }
}