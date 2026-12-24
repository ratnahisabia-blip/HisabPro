package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
  fun observeAll(): Flow<List<TransactionEntity>>

  @Query("SELECT id FROM transactions")
  suspend fun getAllIds(): List<String>

  @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
  suspend fun getAllOnce(): List<TransactionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(transaction: TransactionEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAllIgnoreConflicts(transactions: List<TransactionEntity>): List<Long>

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM transactions")
  suspend fun deleteAll()
}
