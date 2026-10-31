package com.example.finincecontrol.data.repository

import com.example.finincecontrol.data.local.dao.CategoryDao
import com.example.finincecontrol.data.local.dao.TransactionDao
import com.example.finincecontrol.data.local.database.DatabaseSeeder
import com.example.finincecontrol.data.local.entity.CategoryEntity
import com.example.finincecontrol.domain.model.CategoryType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

interface CategoryRepository {
    fun getAllCategories(): Flow<List<CategoryEntity>>
    fun getCategoriesByType(type: CategoryType): Flow<List<CategoryEntity>>
    suspend fun getCategoryById(id: Long): CategoryEntity?
    suspend fun insertCategory(category: CategoryEntity): Long
    suspend fun updateCategory(category: CategoryEntity): Int
    suspend fun deleteCategory(category: CategoryEntity): Int
}

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) : CategoryRepository {

    private val seedScope = CoroutineScope(Dispatchers.IO)
    private var isSeeded = false

    override fun getAllCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getAllCategories().onStart {
            if (!isSeeded) {
                isSeeded = true
                seedScope.launch {
                    try {
                        if (categoryDao.getCategoryById(1) == null) {
                            DatabaseSeeder.seedDefaultCategories(categoryDao, transactionDao)
                        }
                    } catch (_: Exception) {}
                }
            }
        }

    override fun getCategoriesByType(type: CategoryType): Flow<List<CategoryEntity>> =
        categoryDao.getCategoriesByType(type)

    override suspend fun getCategoryById(id: Long): CategoryEntity? =
        categoryDao.getCategoryById(id)

    override suspend fun insertCategory(category: CategoryEntity): Long =
        categoryDao.insertCategory(category)

    override suspend fun updateCategory(category: CategoryEntity): Int =
        categoryDao.updateCategory(category)

    override suspend fun deleteCategory(category: CategoryEntity): Int =
        categoryDao.deleteCategory(category)
}
