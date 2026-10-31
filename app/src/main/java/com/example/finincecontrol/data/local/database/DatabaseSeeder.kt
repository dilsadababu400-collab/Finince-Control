package com.example.finincecontrol.data.local.database

import com.example.finincecontrol.data.local.dao.CategoryDao
import com.example.finincecontrol.data.local.dao.TransactionDao
import com.example.finincecontrol.data.local.entity.CategoryEntity
import com.example.finincecontrol.data.local.entity.TransactionEntity
import com.example.finincecontrol.domain.model.CategoryType

object DatabaseSeeder {
    suspend fun seedDefaultCategories(
        categoryDao: CategoryDao,
        transactionDao: TransactionDao? = null
    ) {
        val categories = listOf(
            // INCOME
            CategoryEntity(id = 1, nameKey = "cat_paddy", type = CategoryType.INCOME, iconName = "agriculture"),
            CategoryEntity(id = 2, nameKey = "cat_maize", type = CategoryType.INCOME, iconName = "nutrition"),
            CategoryEntity(id = 3, nameKey = "cat_jute", type = CategoryType.INCOME, iconName = "inventory_2"),
            CategoryEntity(id = 4, nameKey = "cat_wheat", type = CategoryType.INCOME, iconName = "agriculture"),
            CategoryEntity(id = 5, nameKey = "cat_vegetable", type = CategoryType.INCOME, iconName = "egg_alt"),
            CategoryEntity(id = 6, nameKey = "cat_remittance", type = CategoryType.INCOME, iconName = "payments"),
            CategoryEntity(id = 7, nameKey = "cat_labor_income", type = CategoryType.INCOME, iconName = "engineering"),
            CategoryEntity(id = 8, nameKey = "cat_other_income", type = CategoryType.INCOME, iconName = "lightbulb"),

            // EXPENSE Parents
            CategoryEntity(id = 9, nameKey = "cat_fertilizer", type = CategoryType.EXPENSE, iconName = "potted_plant"),
            CategoryEntity(id = 10, nameKey = "cat_labor", type = CategoryType.EXPENSE, iconName = "engineering"),
            CategoryEntity(id = 11, nameKey = "cat_tractor", type = CategoryType.EXPENSE, iconName = "local_shipping"),
            CategoryEntity(id = 12, nameKey = "cat_household", type = CategoryType.EXPENSE, iconName = "cottage"),

            // EXPENSE Children
            CategoryEntity(id = 13, nameKey = "cat_groceries", type = CategoryType.EXPENSE, parentId = 12, iconName = "shopping_bag"),
            CategoryEntity(id = 14, nameKey = "cat_medical", type = CategoryType.EXPENSE, parentId = 12, iconName = "medical_services"),
            CategoryEntity(id = 15, nameKey = "cat_school", type = CategoryType.EXPENSE, parentId = 12, iconName = "school"),
            CategoryEntity(id = 16, nameKey = "cat_other_household", type = CategoryType.EXPENSE, parentId = 12, iconName = "inventory_2"),

            // LOAN
            CategoryEntity(id = 17, nameKey = "cat_moneylender", type = CategoryType.LOAN, iconName = "handshake"),
            CategoryEntity(id = 18, nameKey = "cat_bank", type = CategoryType.LOAN, iconName = "payments"),
            CategoryEntity(id = 19, nameKey = "cat_relative", type = CategoryType.LOAN, iconName = "handshake"),
            CategoryEntity(id = 20, nameKey = "cat_other_loan", type = CategoryType.LOAN, iconName = "lightbulb")
        )
        categoryDao.insertCategories(categories)

        transactionDao?.let { dao ->
            val now = System.currentTimeMillis()
            val dayInMillis = 86400000L
            val sampleTransactions = listOf(
                TransactionEntity(
                    id = 1,
                    type = CategoryType.INCOME,
                    categoryId = 1,
                    amount = 45000.0,
                    date = now - (dayInMillis * 1),
                    season = "धान सिजन",
                    year = "२०८३",
                    note = "धान बिक्री - किश्त १"
                ),
                TransactionEntity(
                    id = 2,
                    type = CategoryType.INCOME,
                    categoryId = 6,
                    amount = 25000.0,
                    date = now - (dayInMillis * 3),
                    season = "धान सिजन",
                    year = "२०८३",
                    note = "परदेशबाट आएको (Remittance)"
                ),
                TransactionEntity(
                    id = 3,
                    type = CategoryType.EXPENSE,
                    categoryId = 9,
                    amount = 22000.0,
                    date = now - (dayInMillis * 2),
                    season = "धान सिजन",
                    year = "२०८३",
                    note = "खाद र बीउ (Fertilizer & seed)"
                ),
                TransactionEntity(
                    id = 4,
                    type = CategoryType.EXPENSE,
                    categoryId = 13,
                    amount = 7500.0,
                    date = now - (dayInMillis * 4),
                    season = "धान सिजन",
                    year = "२०८३",
                    note = "किराना सामान (Groceries)"
                ),
                TransactionEntity(
                    id = 5,
                    type = CategoryType.LOAN,
                    categoryId = 17,
                    amount = 12000.0,
                    date = now - (dayInMillis * 5),
                    season = "धान सिजन",
                    year = "२०८३",
                    note = "स्थानीय साहूकार कर्जा",
                    lenderName = "रामप्रसाद साहुजी"
                ),
                TransactionEntity(
                    id = 6,
                    type = CategoryType.INCOME,
                    categoryId = 3,
                    amount = 38000.0,
                    date = now - (dayInMillis * 2),
                    season = "जूट सिजन",
                    year = "२०८३",
                    note = "जूट बिक्री (Jute sales)"
                ),
                TransactionEntity(
                    id = 7,
                    type = CategoryType.EXPENSE,
                    categoryId = 10,
                    amount = 12500.0,
                    date = now - (dayInMillis * 3),
                    season = "जूट सिजन",
                    year = "२०८३",
                    note = "जूट काट्ने र धुने मजदूरी (Labor)"
                )
            )
            for (tx in sampleTransactions) {
                dao.insertTransaction(tx)
            }
        }
    }
}
