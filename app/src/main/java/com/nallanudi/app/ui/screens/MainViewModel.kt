package com.nallanudi.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nallanudi.app.data.local.AppDatabase
import com.nallanudi.app.data.repository.TermRepository
import com.nallanudi.app.domain.model.Subject
import com.nallanudi.app.domain.model.Term
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TermRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TermRepository(database.termDao())
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSubject = MutableStateFlow<Subject?>(null)
    val selectedSubject: StateFlow<Subject?> = _selectedSubject.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val terms: StateFlow<List<Term>> = combine(_searchQuery, _selectedSubject) { query, subject ->
        Pair(query, subject)
    }.flatMapLatest { (query, subject) ->
        repository.searchTerms(query, subject)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val wordOfTheDay: StateFlow<Term> = terms.map { list ->
        if (list.isEmpty()) {
            Term(0, "Loading...", "ಲೋಡಿಂಗ್...", "Please wait.", Subject.GENERAL)
        } else {
            val calendar = java.util.Calendar.getInstance()
            val dayOfYear = calendar.get(java.util.Calendar.DAY_OF_YEAR)
            val index = dayOfYear % list.size
            list[index]
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Term(0, "Loading...", "ಲೋಡಿಂಗ್...", "Please wait.", Subject.GENERAL)
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSubject(subject: Subject?) {
        _selectedSubject.value = if (_selectedSubject.value == subject) null else subject
    }

    fun toggleSave(term: Term) {
        viewModelScope.launch {
            repository.toggleSaveStatus(term)
        }
    }
}
