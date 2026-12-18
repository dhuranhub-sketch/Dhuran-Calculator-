package com.example.data

import kotlinx.coroutines.flow.Flow

interface HistoryStore {
  val entries: Flow<List<HistoryEntity>>

  suspend fun saveCalculation(
    expression: String,
    displayExpression: String,
    resultText: String,
    rawResult: String,
  )

  suspend fun deleteEntry(id: Long)

  suspend fun clearAll()
}

class HistoryRepository(private val historyDao: HistoryDao) : HistoryStore {
  override val entries: Flow<List<HistoryEntity>> = historyDao.observeAll()

  override suspend fun saveCalculation(
    expression: String,
    displayExpression: String,
    resultText: String,
    rawResult: String,
  ) {
    historyDao.insert(
      HistoryEntity(
        expression = expression,
        displayExpression = displayExpression,
        resultText = resultText,
        rawResult = rawResult,
        timestampMillis = System.currentTimeMillis(),
      )
    )
  }

  override suspend fun deleteEntry(id: Long) {
    historyDao.deleteById(id)
  }

  override suspend fun clearAll() {
    historyDao.clearAll()
  }
}
