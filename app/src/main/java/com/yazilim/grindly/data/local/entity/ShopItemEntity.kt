package com.yazilim.grindly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yazilim.grindly.domain.model.ItemType

@Entity(tableName = "shop_items")
data class ShopItemEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val type: ItemType,
    val costGold: Int,
    val isPurchased: Boolean = false,
    val isProOnly: Boolean = false
)
