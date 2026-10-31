package com.example.finincecontrol.data.repository

import com.example.finincecontrol.data.local.dao.TransactionDao
import com.example.finincecontrol.data.local.entity.TransactionEntity
import com.example.finincecontrol.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    fun getTransactionsBetween(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>
    fun getTransactionsByType(type: CategoryType): Flow<List<TransactionEntity>>
    suspend fun getTransactionCountForCategory(categoryId: Long): Int
    suspend fun insertTransaction(transaction: TransactionEntity): Long
    suspend fun updateTransaction(transaction: TransactionEntity): Int
    suspend fun deleteTransaction(transaction: TransactionEntity): Int
}

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {
    override fun getAllTransactions(): Flow<List<TransactionEntity>> =
        transactionDao.getAllTransactions()

    override fun getTransactionsBetween(startDate: Long, endDate: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsBetween(startDate, endDate)

    override fun getTransactionsByType(type: CategoryType): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByType(type)

    override suspend fun getTransactionCountForCategory(categoryId: Long): Int =
        transactionDao.getTransactionCountForCategory(categoryId)

    override suspend fun insertTransaction(transaction: TransactionEntity): Long =
        transactionDao.insertTransaction(transaction)

    override suspend fun updateTransaction(transaction: TransactionEntity): Int =
        transactionDao.updateTransaction(transaction)

    override suspend fun deleteTransaction(transaction: TransactionEntity): Int =
        transactionDao.deleteTransaction(transaction)
}
