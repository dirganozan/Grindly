package com.yazilim.grindly.domain.model

enum class StatCategory {
    STR,
    INT,
    DIS,
    FOC
}

enum class Difficulty(
    val xpReward: Int,
    val goldReward: Int,
    val statPoints: Int
) {
    EASY(xpReward = 15, goldReward = 5, statPoints = 1),
    MEDIUM(xpReward = 30, goldReward = 10, statPoints = 2),
    HARD(xpReward = 50, goldReward = 20, statPoints = 3)
}

enum class QuestType {
    DAILY,
    ONE_TIME
}

enum class ItemType {
    POTION_HP,
    STREAK_SHIELD,
    AVATAR_FRAME,
    TITLE
}
