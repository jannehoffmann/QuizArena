package de.thm.mni.quizarena.data.duel

import de.thm.mni.quizarena.data.supabase
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object DuelRepository {

    suspend fun createDuel(categoryId: String, numberOfPlayers: Int = 2): Duel =
        supabase.postgrest.rpc(
            "create_duel",
            buildJsonObject {
                put("p_category_id", categoryId)
                put("p_number_of_players", numberOfPlayers)
            }
        ).decodeAs<Duel>()

    suspend fun joinDuel(code: String): Duel =
        supabase.postgrest.rpc("join_duel", buildJsonObject { put("p_code", code) })
            .decodeAs<Duel>()
}