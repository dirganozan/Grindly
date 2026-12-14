package com.yazilim.grindly.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserProfileEntitySecurityTest {

    @Test
    fun `unlockedItemIdSet parses empty and deduplicates sorted unlocked cosmetics per user`() {
        val emptyProfile = UserProfileEntity(uid = "user_a")
        assertTrue(emptyProfile.unlockedItemIdSet().isEmpty())

        val updated = emptyProfile
            .withUnlockedItem("title_shadow_monk")
            .withUnlockedItem("frame_emerald")
            .withUnlockedItem("title_shadow_monk")

        assertEquals(setOf("frame_emerald", "title_shadow_monk"), updated.unlockedItemIdSet())
        assertEquals("frame_emerald,title_shadow_monk", updated.unlockedItemIds)

        // Separate user profile remains completely isolated
        val userB = UserProfileEntity(uid = "user_b")
        assertTrue(userB.unlockedItemIdSet().isEmpty())
    }
}
