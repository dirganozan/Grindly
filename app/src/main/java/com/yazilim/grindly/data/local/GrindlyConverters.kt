package com.yazilim.grindly.data.local

import androidx.room.TypeConverter
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.ItemType
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory

class GrindlyConverters {
    @TypeConverter
    fun fromQuestType(value: QuestType): String = value.name

    @TypeConverter
    fun toQuestType(value: String): QuestType = QuestType.valueOf(value)

    @TypeConverter
    fun fromDifficulty(value: Difficulty): String = value.name

    @TypeConverter
    fun toDifficulty(value: String): Difficulty = Difficulty.valueOf(value)

    @TypeConverter
    fun fromStatCategory(value: StatCategory): String = value.name

    @TypeConverter
    fun toStatCategory(value: String): StatCategory = StatCategory.valueOf(value)

    @TypeConverter
    fun fromItemType(value: ItemType): String = value.name

    @TypeConverter
    fun toItemType(value: String): ItemType = ItemType.valueOf(value)
}
