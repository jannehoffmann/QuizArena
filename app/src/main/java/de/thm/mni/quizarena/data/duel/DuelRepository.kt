package de.thm.mni.quizarena.data.duel

import de.thm.mni.quizarena.data.supabase
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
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

    suspend fun getDuel(duelId: String): Duel =
        supabase.from("duels").select {
            filter { eq("id", duelId) }
        }.decodeSingle<Duel>()

    suspend fun getDuelPlayers(duelId: String): List<Player> =
        supabase.from("duel_players")
            .select(Columns.raw("profile_id, profiles(username), score")) {
                filter { eq("duel_id", duelId) }
                order("created_at", Order.ASCENDING)
            }.decodeList<Player>()

    suspend fun getDuelQuestions(duelId: String): List<Question> =
        supabase.postgrest.rpc(
            "get_duel_questions",
            buildJsonObject { put("p_duel_id", duelId) }
        ).decodeList<Question>()

    suspend fun submitAnswer(duelId: String, answerId: String) {
        supabase.postgrest.rpc("submit_answer", buildJsonObject {
            put("p_duel_id", duelId)
            put("p_answer_id", answerId)
        })
    }

    suspend fun advanceIfTimeout(duelId: String, questionIndex: Int) {
        supabase.postgrest.rpc("advance_if_timeout", buildJsonObject {
            put("p_duel_id", duelId)
            put("p_question_index", questionIndex)
        })
    }
}
