package com.nallanudi.app.domain.model

data class Term(
    val id: Int = 0,
    val englishTerm: String,
    val kannadaTranslation: String,
    val example: String,
    val subject: Subject,
    val isSaved: Boolean = false
)

enum class Subject {
    SCIENCE, MATH, COMMERCE, GENERAL
}
