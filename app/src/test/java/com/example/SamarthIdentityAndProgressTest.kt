package com.example

import com.example.model.LearningLevel
import com.example.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SamarthIdentityAndProgressTest {

    @Test
    fun greetingHeadline_usesActualStudentProfileName() {
        val rahul = UserProfile(userId = "uid_1", displayName = "Rahul")
        val priya = UserProfile(userId = "uid_2", displayName = "  Priya  ")

        assertEquals("Welcome Back, Rahul!", rahul.greetingHeadline())
        assertEquals("Welcome Back, Priya!", priya.greetingHeadline())
    }

    @Test
    fun greetingHeadline_fallsBackToWelcomeStudentWhenNameUnavailable() {
        val emptyProfile = UserProfile(userId = "uid_3", displayName = "")
        val blankProfile = UserProfile(userId = "uid_4", displayName = "   ")

        assertEquals("Welcome, Student!", emptyProfile.greetingHeadline())
        assertEquals("Welcome, Student!", blankProfile.greetingHeadline())
        assertEquals("Student", emptyProfile.certificateDisplayName())
        assertFalse(emptyProfile.greetingHeadline().contains("SAMARTH"))
    }

    @Test
    fun learningLevelAndProgress_computeAccurately() {
        assertEquals(LearningLevel.Beginner, LearningLevel.fromXp(0))
        assertEquals(LearningLevel.Defender, LearningLevel.fromXp(300))
        assertEquals(LearningLevel.Analyst, LearningLevel.fromXp(750))
        assertEquals(LearningLevel.CyberExpert, LearningLevel.fromXp(1200))

        val profile = UserProfile(
            userId = "uid_5",
            completedLessonIds = listOf("m1", "m2", "m3"),
            watchedVideoIds = listOf("m1", "m2", "m3"),
            completedLabIds = listOf("l1", "l2"),
            completedChallengeIds = listOf("c1"),
        )
        // 9 completed out of 6+6+6+4 = 22 -> 41%
        assertEquals(41, profile.overallProgressPercent(6, 6, 6, 4))
    }
}
