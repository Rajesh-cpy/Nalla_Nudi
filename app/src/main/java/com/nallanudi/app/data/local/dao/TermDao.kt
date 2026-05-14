package com.nallanudi.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nallanudi.app.data.local.entity.TermEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TermDao {
    @Query("SELECT * FROM terms")
    fun getAllTerms(): Flow<List<TermEntity>>

    @Query("SELECT * FROM terms WHERE englishTerm LIKE '%' || :searchQuery || '%' OR kannadaTranslation LIKE '%' || :searchQuery || '%'")
    fun searchTerms(searchQuery: String): Flow<List<TermEntity>>
    
    @Query("SELECT * FROM terms WHERE subject = :subjectName AND (englishTerm LIKE '%' || :searchQuery || '%' OR kannadaTranslation LIKE '%' || :searchQuery || '%')")
    fun searchTermsBySubject(searchQuery: String, subjectName: String): Flow<List<TermEntity>>

    @Update
    suspend fun updateTerm(term: TermEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(terms: List<TermEntity>)
    
    @Query("SELECT COUNT(*) FROM terms")
    suspend fun getTermCount(): Int
}
