package com.nallanudi.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nallanudi.app.domain.model.Subject
import com.nallanudi.app.domain.model.Term

@Entity(tableName = "terms")
data class TermEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val englishTerm: String,
    val kannadaTranslation: String,
    val example: String,
    val subject: String,
    val isSaved: Boolean = false
) {
    fun toDomainModel(): Term {
        return Term(
            id = id,
            englishTerm = englishTerm,
            kannadaTranslation = kannadaTranslation,
            example = example,
            subject = Subject.valueOf(subject),
            isSaved = isSaved
        )
    }
}

fun Term.toEntity(): TermEntity {
    return TermEntity(
        id = id,
        englishTerm = englishTerm,
        kannadaTranslation = kannadaTranslation,
        example = example,
        subject = subject.name,
        isSaved = isSaved
    )
}
