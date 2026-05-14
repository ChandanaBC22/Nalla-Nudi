package data

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import model.Term

object DictionaryApi {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { 
                ignoreUnknownKeys = true 
                coerceInputValues = true
            })
        }
    }

    private suspend fun translateToKannada(text: String): String {
        return try {
            val response: MyMemoryResponse = client.get("https://api.mymemory.translated.net/get") {
                parameter("q", text)
                parameter("langpair", "en|kn")
            }.body()
            response.responseData.translatedText
        } catch (e: Exception) {
            e.printStackTrace()
            "ಅನುವಾದ ಲಭ್ಯವಿಲ್ಲ (Translation Error)"
        }
    }

    suspend fun fetchWordOnline(word: String, subject: String): Term? {
        return try {
            // 1. Fetch English definition
            val response: List<OnlineWord> = client.get("https://api.dictionaryapi.dev/api/v2/entries/en/$word").body()
            val data = response.firstOrNull()
            
            if (data != null) {
                val englishMeaning = data.meanings.firstOrNull()?.definitions?.firstOrNull()?.definition ?: "No meaning found"
                
                // 2. Automatically Translate to Kannada
                val kannadaWord = translateToKannada(data.word)
                val kannadaMeaning = translateToKannada(englishMeaning)

                Term(
                    english = data.word.replaceFirstChar { it.uppercase() },
                    kannada = kannadaWord,
                    meaning = englishMeaning,
                    explanationEnglish = "Fetched from Global Dictionary.",
                    explanationKannada = kannadaMeaning,
                    subject = subject
                )
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

@Serializable
data class MyMemoryResponse(val responseData: ResponseData)

@Serializable
data class ResponseData(val translatedText: String)

@Serializable
data class OnlineWord(
    val word: String, 
    val meanings: List<OnlineMeaning>
)

@Serializable
data class OnlineMeaning(
    val definitions: List<OnlineDefinition>
)

@Serializable
data class OnlineDefinition(
    val definition: String
)
