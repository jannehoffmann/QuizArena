package de.thm.mni.quizarena.data.category

import de.thm.mni.quizarena.data.supabase
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

object CategoryRepository {
    suspend fun getCategories(): List<Category> =
        supabase.from("categories")
            .select(columns = Columns.list("id", "name"))
            .decodeList<Category>()
            .sortedBy { it.name }

    suspend fun getCategory(categoryId: String): Category =
        supabase.from("categories")
            .select(columns = Columns.list("id", "name")) {
                filter { eq("id", categoryId) }
            }
            .decodeSingle<Category>()
}
