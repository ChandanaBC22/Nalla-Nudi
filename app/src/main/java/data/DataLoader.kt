package data

import android.content.Context
import kotlinx.serialization.json.Json
import model.Term

object DataLoader {
    fun loadTerms(context: Context): List<Term> {
        return try {
            val jsonString = context.assets.open("terms.json").bufferedReader().use { it.readText() }
            Json.decodeFromString<List<Term>>(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}