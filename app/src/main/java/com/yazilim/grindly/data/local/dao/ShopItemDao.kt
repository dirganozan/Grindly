package com.yazilim.grindly.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yazilim.grindly.data.local.entity.ShopItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopItemDao {
    @Query("SELECT * FROM shop_items ORDER BY costGold ASC")
    fun observeAll(): Flow<List<ShopItemEntity>>

    @Query("SELECT * FROM shop_items WHERE id = :itemId LIMIT 1")
    suspend fun getById(itemId: String): ShopItemEntity?

    @Query("SELECT COUNT(*) FROM shop_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<ShopItemEntity>)

    @Query("UPDATE shop_items SET isPurchased = :purchased WHERE id = :itemId")
    suspend fun setPurchased(itemId: String, purchased: Boolean)
}
