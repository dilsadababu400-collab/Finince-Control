package com.example.finincecontrol.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.finincecontrol.data.local.database.Converters
import com.example.finincecontrol.domain.model.CategoryType

@Entity(tableName = "categories")
@TypeConverters(Converters::class)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nameKey: String,
    val type: CategoryType,
    val parentId: Long? = null,
    val iconName: String,
    val isDefault: Boolean = true,
    val customName: String? = null
)
