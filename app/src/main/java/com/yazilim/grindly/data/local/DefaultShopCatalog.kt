package com.yazilim.grindly.data.local

import com.yazilim.grindly.data.local.entity.ShopItemEntity
import com.yazilim.grindly.domain.model.ItemType

object DefaultShopCatalog {
    const val ITEM_POTION_HP = "potion_hp"
    const val ITEM_STREAK_SHIELD = "streak_shield"

    const val ITEM_TITLE_SHADOW_MONK = "title_shadow_monk"
    const val ITEM_TITLE_IRON_WILL = "title_iron_will"
    const val ITEM_TITLE_CODE_MAGE = "title_code_mage"
    const val ITEM_TITLE_OBSIDIAN_LORD = "title_obsidian_lord"

    const val ITEM_FRAME_EMERALD = "frame_emerald"
    const val ITEM_FRAME_GILDED = "frame_gilded"
    const val ITEM_FRAME_MYSTIC_PULSE = "frame_mystic_pulse"
    const val ITEM_FRAME_OBSIDIAN_CROWN = "frame_obsidian_crown"

    val defaultItems: List<ShopItemEntity> = listOf(
        ShopItemEntity(
            id = ITEM_POTION_HP,
            name = "Health Potion",
            description = "Restores +30 HP immediately.",
            type = ItemType.POTION_HP,
            costGold = 40,
            isPurchased = false,
            isProOnly = false
        ),
        ShopItemEntity(
            id = ITEM_STREAK_SHIELD,
            name = "Streak Shield",
            description = "Protects your streak for 1 missed day.",
            type = ItemType.STREAK_SHIELD,
            costGold = 100,
            isPurchased = false,
            isProOnly = false
        ),
        ShopItemEntity(
            id = ITEM_TITLE_SHADOW_MONK,
            name = "Shadow Monk",
            description = "Title earned by quiet, relentless focus.",
            type = ItemType.TITLE,
            costGold = 150,
            isPurchased = false,
            isProOnly = false
        ),
        ShopItemEntity(
            id = ITEM_TITLE_IRON_WILL,
            name = "Iron Will",
            description = "Title for heroes who never break a chain.",
            type = ItemType.TITLE,
            costGold = 250,
            isPurchased = false,
            isProOnly = false
        ),
        ShopItemEntity(
            id = ITEM_TITLE_CODE_MAGE,
            name = "Code Archmage",
            description = "Title for masters of intellect and deep work.",
            type = ItemType.TITLE,
            costGold = 350,
            isPurchased = false,
            isProOnly = false
        ),
        ShopItemEntity(
            id = ITEM_TITLE_OBSIDIAN_LORD,
            name = "Obsidian Sovereign",
            description = "Exclusive Grindly Pro mythic title.",
            type = ItemType.TITLE,
            costGold = 500,
            isPurchased = false,
            isProOnly = true
        ),
        ShopItemEntity(
            id = ITEM_FRAME_EMERALD,
            name = "Emerald Aura",
            description = "Sage emerald crest surrounding your avatar.",
            type = ItemType.AVATAR_FRAME,
            costGold = 180,
            isPurchased = false,
            isProOnly = false
        ),
        ShopItemEntity(
            id = ITEM_FRAME_GILDED,
            name = "Gilded Crest",
            description = "Warm amber gold border for seasoned heroes.",
            type = ItemType.AVATAR_FRAME,
            costGold = 280,
            isPurchased = false,
            isProOnly = false
        ),
        ShopItemEntity(
            id = ITEM_FRAME_MYSTIC_PULSE,
            name = "Mystic Pulse",
            description = "Animated indigo aura frame (Grindly Pro).",
            type = ItemType.AVATAR_FRAME,
            costGold = 380,
            isPurchased = false,
            isProOnly = true
        ),
        ShopItemEntity(
            id = ITEM_FRAME_OBSIDIAN_CROWN,
            name = "Obsidian Crown",
            description = "Animated royal obsidian-gold frame (Grindly Pro).",
            type = ItemType.AVATAR_FRAME,
            costGold = 500,
            isPurchased = false,
            isProOnly = true
        )
    )
}
