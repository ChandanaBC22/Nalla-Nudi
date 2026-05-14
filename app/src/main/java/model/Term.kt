package model

import kotlinx.serialization.Serializable

@Serializable
data class Term(
    val english: String,
    val kannada: String,
    val meaning: String,
    val explanationEnglish: String,
    val explanationKannada: String,
    val subject: String
)