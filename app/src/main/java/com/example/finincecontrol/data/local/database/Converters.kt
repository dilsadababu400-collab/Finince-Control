package com.example.finincecontrol.data.local.database

import androidx.room.TypeConverter
import com.example.finincecontrol.domain.model.CategoryType

class Converters {
    @TypeConverter
    fun fromCategoryType(value: CategoryType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toCategoryType(value: String?): CategoryType? {
        return value?.let { CategoryType.valueOf(it) }
    }
}
