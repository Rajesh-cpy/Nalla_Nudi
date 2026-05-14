package com.nallanudi.app.data.repository

import com.nallanudi.app.data.local.dao.TermDao
import com.nallanudi.app.data.local.entity.toEntity
import com.nallanudi.app.domain.model.Subject
import com.nallanudi.app.domain.model.Term
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TermRepository(private val termDao: TermDao) {

    fun searchTerms(query: String, subject: Subject?): Flow<List<Term>> {
        val entitiesFlow = if (subject != null) {
            termDao.searchTermsBySubject(query, subject.name)
        } else {
            termDao.searchTerms(query)
        }
        
        return entitiesFlow.map { entities -> 
            entities.map { it.toDomainModel() } 
        }
    }

    suspend fun toggleSaveStatus(term: Term) {
        val updatedEntity = term.copy(isSaved = !term.isSaved).toEntity()
        termDao.updateTerm(updatedEntity)
    }
}
