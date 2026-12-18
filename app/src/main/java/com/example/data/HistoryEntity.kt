package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class HistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val expression: String,
  val displayExpression: String,
  val resultText: String,
  val rawResult: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)
