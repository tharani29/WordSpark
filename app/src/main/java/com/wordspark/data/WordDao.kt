package com.wordspark.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WordDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWords(words: List<Word>)

    @Update
    suspend fun updateWords(words: List<Word>)

    @Query("SELECT * FROM words WHERE word = :word LIMIT 1")
    suspend fun getWord(word: String): Word?

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getCount(): Int

    @Query("SELECT * FROM words WHERE length = :length AND lastShownDate < :cutoffDate ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomUnseenWords(length: Int, cutoffDate: Long, limit: Int): List<Word>
    
    @Query("SELECT * FROM words WHERE length = :length AND lastShownDate > 0 AND lastShownDate < :cutoffDate ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomSeenWords(length: Int, cutoffDate: Long, limit: Int): List<Word>

    @Query("SELECT * FROM words WHERE length = :length ORDER BY RANDOM() LIMIT :limit")
    suspend fun getAnyRandomWords(length: Int, limit: Int): List<Word>

    @Query("SELECT * FROM words WHERE lastShownDate > 0 ORDER BY lastShownDate DESC")
    suspend fun getSeenWords(): List<Word>
}
