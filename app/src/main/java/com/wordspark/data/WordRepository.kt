package com.wordspark.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import java.io.InputStreamReader
import com.wordspark.R
import java.util.Calendar
import java.util.concurrent.TimeUnit
import android.util.Log

class WordRepository(private val context: Context, private val wordDao: WordDao) {
    
    private val prefs = context.getSharedPreferences("WordSparkPrefs", Context.MODE_PRIVATE)

    suspend fun seedDatabaseIfEmpty() {
        if (wordDao.getCount() == 0) {
            try {
                val inputStream = context.resources.openRawResource(R.raw.words)
                val reader = InputStreamReader(inputStream)
                val jsonString = reader.readText()
                val jsonArray = JSONArray(jsonString)
                val words = mutableListOf<Word>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    words.add(Word(
                        word = obj.getString("word"),
                        length = obj.getInt("length"),
                        meaning = obj.getString("meaning"),
                        phonetic = obj.getString("phonetic"),
                        partOfSpeech = obj.getString("partOfSpeech"),
                        example = obj.getString("example")
                    ))
                }
                wordDao.insertWords(words)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun getDailyWords(): List<Word> {
        val todayStr = getTodayDateString()
        val savedWordsStr = prefs.getString("daily_words_$todayStr", null)
        
        if (savedWordsStr != null) {
            val words = savedWordsStr.split(",").mapNotNull { wordDao.getWord(it) }
            if (words.size == 10) return words
        }

        val currentTime = System.currentTimeMillis()
        val sevenDaysAgo = currentTime - TimeUnit.DAYS.toMillis(7)

        val words = mutableListOf<Word>()
        
        // Try to get 3 new 4-letter words and 2 review 4-letter words
        val unseen4 = wordDao.getRandomUnseenWords(4, sevenDaysAgo, 3)
        val review4 = wordDao.getRandomSeenWords(4, sevenDaysAgo, 2)
        words.addAll(unseen4)
        words.addAll(review4)
        
        // Fallback for 4 letter words
        if (words.size < 5) {
            val needed = 5 - words.size
            words.addAll(wordDao.getAnyRandomWords(4, needed))
        }

        // Try to get 3 new 5-letter words and 2 review 5-letter words
        val unseen5 = wordDao.getRandomUnseenWords(5, sevenDaysAgo, 3)
        val review5 = wordDao.getRandomSeenWords(5, sevenDaysAgo, 2)
        words.addAll(unseen5)
        words.addAll(review5)

        // Fallback for 5 letter words
        if (words.size < 10) {
            val needed = 10 - words.size
            words.addAll(wordDao.getAnyRandomWords(5, needed))
        }

        // Distinct and exact count
        val finalWords = words.distinctBy { it.word }.take(10)
        
        // Mark as seen today
        val updatedWords = finalWords.map { it.copy(lastShownDate = currentTime) }
        wordDao.updateWords(updatedWords)

        // Save to prefs
        prefs.edit().putString("daily_words_$todayStr", finalWords.joinToString(",") { it.word }).apply()

        updateStreak()

        return updatedWords
    }
    
    suspend fun getTotalWordsLearned(): Int {
        return wordDao.getSeenWords().size
    }

    fun getStreak(): Int {
        return prefs.getInt("current_streak", 0)
    }

    fun getSpeechRate(): Float {
        return prefs.getFloat("speech_rate", 1.0f)
    }

    fun setSpeechRate(rate: Float) {
        prefs.edit().putFloat("speech_rate", rate).apply()
    }

    private fun updateStreak() {
        val lastSeenDateStr = prefs.getString("last_seen_date", null)
        val todayStr = getTodayDateString()
        if (lastSeenDateStr == null) {
            prefs.edit().putInt("current_streak", 1).putString("last_seen_date", todayStr).apply()
            return
        }
        
        if (lastSeenDateStr != todayStr) {
            val calLast = Calendar.getInstance().apply { timeInMillis = getDateMillisFromString(lastSeenDateStr) }
            val calToday = Calendar.getInstance()
            
            calLast.add(Calendar.DAY_OF_YEAR, 1)
            
            if (calLast.get(Calendar.YEAR) == calToday.get(Calendar.YEAR) && 
                calLast.get(Calendar.DAY_OF_YEAR) == calToday.get(Calendar.DAY_OF_YEAR)) {
                // Consecutive day
                val streak = prefs.getInt("current_streak", 0) + 1
                prefs.edit().putInt("current_streak", streak).putString("last_seen_date", todayStr).apply()
            } else {
                // Streak broken
                prefs.edit().putInt("current_streak", 1).putString("last_seen_date", todayStr).apply()
            }
        }
    }

    private fun getTodayDateString(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
    }
    
    private fun getDateMillisFromString(dateStr: String): Long {
        val parts = dateStr.split("-")
        if (parts.size == 3) {
            val cal = Calendar.getInstance()
            cal.set(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
            return cal.timeInMillis
        }
        return 0L
    }
}
