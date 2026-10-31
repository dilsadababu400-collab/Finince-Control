package com.example.finincecontrol.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.finincecontrol.data.local.dao.CategoryDao
import com.example.finincecontrol.data.local.dao.TransactionDao
import com.example.finincecontrol.data.local.database.AppDatabase
import com.example.finincecontrol.data.repository.CategoryRepository
import com.example.finincecontrol.data.repository.CategoryRepositoryImpl
import com.example.finincecontrol.data.repository.TransactionRepository
import com.example.finincecontrol.data.repository.TransactionRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import androidx.room.migration.Migration
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN season TEXT NOT NULL DEFAULT 'धान सिजन'")
            db.execSQL("ALTER TABLE transactions ADD COLUMN year TEXT NOT NULL DEFAULT '२०८३'")
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "kisan_hisab.db"
        )
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(
        categoryDao: CategoryDao,
        transactionDao: TransactionDao
    ): CategoryRepository {
        return CategoryRepositoryImpl(categoryDao, transactionDao)
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao
    ): TransactionRepository {
        return TransactionRepositoryImpl(transactionDao)
    }
}
