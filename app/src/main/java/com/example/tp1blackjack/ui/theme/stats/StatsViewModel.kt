package com.example.tp1blackjack.ui.theme.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp1blackjack.data.repository.DeckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StatsViewModel(private val repo: DeckRepository) : ViewModel() {

    private val _stats = MutableStateFlow<Map<String, Int>>(emptyMap())
    val stats: StateFlow<Map<String, Int>> = _stats

    fun loadStats() {
        viewModelScope.launch {
            val list = repo.getStats()
            _stats.value = list.associate { it.value to it.count }
        }
    }
}