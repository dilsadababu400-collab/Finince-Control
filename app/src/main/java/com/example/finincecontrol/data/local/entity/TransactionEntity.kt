package com.example.finincecontrol.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.finincecontrol.data.local.database.Converters
import com.example.finincecontrol.domain.model.CategoryType

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["categoryId"])]
)
@TypeConverters(Converters::class)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: CategoryType,
    val categoryId: Long,
    val amount: Double,
    val date: Long,
    val season: String = "धान सिजन",
    val year: String = "२०८३",
    val note: String? = null,
    val lenderName: String? = null,
    val receiptPhotoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
