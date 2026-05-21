package com.wordspark

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wordspark.data.Word
import com.wordspark.data.WordDatabase
import com.wordspark.data.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class MainViewModel(private val repository: WordRepository) : ViewModel() {

    private val _dailyWords = MutableStateFlow<List<Word>>(emptyList())
    val dailyWords: StateFlow<List<Word>> = _dailyWords.asStateFlow()

    private val _streak = MutableStateFlow(0)
    val streak: StateFlow<Int> = _streak.asStateFlow()
    
    private val _totalWordsLearned = MutableStateFlow(0)
    val totalWordsLearned: StateFlow<Int> = _totalWordsLearned.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _speechRate = MutableStateFlow(repository.getSpeechRate())
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private var tts: TextToSpeech? = null

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
            loadDailyWords()
        }
    }

    fun setTextToSpeech(textToSpeech: TextToSpeech) {
        tts = textToSpeech
        tts?.setSpeechRate(_speechRate.value)
    }

    fun updateSpeechRate(rate: Float) {
        _speechRate.value = rate
        repository.setSpeechRate(rate)
        tts?.setSpeechRate(rate)
    }

    fun playAudio(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun playWordAndMeaning(word: Word) {
        viewModelScope.launch {
            // Speak the word
            tts?.speak(word.word, TextToSpeech.QUEUE_FLUSH, null, null)
            delay(2000)
            
            // Speak the meaning
            tts?.speak("Meaning: ${word.meaning}", TextToSpeech.QUEUE_ADD, null, null)
            delay(2000)
            
            // Speak the example sentence
            if (word.example.isNotEmpty()) {
                tts?.speak("Example: ${word.example}", TextToSpeech.QUEUE_ADD, null, null)
            }
        }
    }

    private fun loadDailyWords() {
        viewModelScope.launch {
            _isLoading.value = true
            _dailyWords.value = repository.getDailyWords()
            _streak.value = repository.getStreak()
            _totalWordsLearned.value = repository.getTotalWordsLearned()
            _isLoading.value = false
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                val database = WordDatabase.getDatabase(context)
                val repository = WordRepository(context, database.wordDao())
                return MainViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
