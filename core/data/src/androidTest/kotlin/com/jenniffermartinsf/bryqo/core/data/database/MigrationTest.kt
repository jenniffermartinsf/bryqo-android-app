package com.jenniffermartinsf.bryqo.core.data.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), BryqoDatabase::class.java)

    @Test
    fun migration1To2SeedsTheHistoryFromTheCurrentStreak() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                INSERT INTO user_state (id, displayName, experience, goal, dailyGoalMinutes, accountCreatedAt,
                    completedLessonIds, xp, streakDays, earnedMaterials, hearts, heartsUpdatedAt, lastActivityDate,
                    earnedAchievementIds, perfectLessonCount, streakFreezeCount, dailyMinutesStudied, dailyXpEarned)
                VALUES (0, 'Jenni', 'learning', 'interviews', 10, 0, '["l1"]', 50, 2, '[]', 5, 0, '2026-12-12',
                    '[]', 0, 1, 0, 15)
                """.trimIndent(),
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 2, true, Migrations.MIGRATION_1_2)

        db.query("SELECT activityDates, xp FROM user_state WHERE id = 0").use { cursor ->
            cursor.moveToFirst()
            assertEquals("""["2026-12-11","2026-12-12"]""", cursor.getString(0))
            assertEquals(50, cursor.getInt(1))
        }
    }

    @Test
    fun migration1To2LeavesAnEmptyHistoryWithoutStreak() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                INSERT INTO user_state (id, completedLessonIds, xp, streakDays, earnedMaterials, hearts,
                    heartsUpdatedAt, earnedAchievementIds, perfectLessonCount, streakFreezeCount,
                    dailyMinutesStudied, dailyXpEarned)
                VALUES (0, '[]', 0, 0, '[]', 5, 0, '[]', 0, 1, 0, 0)
                """.trimIndent(),
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 2, true, Migrations.MIGRATION_1_2)

        db.query("SELECT activityDates FROM user_state").use { cursor ->
            cursor.moveToFirst()
            assertEquals("[]", cursor.getString(0))
        }
    }

    @Test
    fun migration2To3SeedsTheXpOfTheLastStudyDay() {
        helper.createDatabase(TEST_DB, 2).apply {
            execSQL(
                """
                INSERT INTO user_state (id, completedLessonIds, xp, streakDays, earnedMaterials, hearts,
                    heartsUpdatedAt, lastActivityDate, earnedAchievementIds, perfectLessonCount, streakFreezeCount,
                    dailyMinutesStudied, dailyXpEarned, activityDates)
                VALUES (0, '["l1"]', 70, 2, '[]', 5, 0, '2026-12-13', '[]', 0, 1, 0, 20, '["2026-12-13"]')
                """.trimIndent(),
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 3, true, Migrations.MIGRATION_2_3)

        db.query("SELECT xpByDate FROM user_state WHERE id = 0").use { cursor ->
            cursor.moveToFirst()
            assertEquals("""{"2026-12-13":20}""", cursor.getString(0))
        }
    }

    @Test
    fun migration3To4KeepsTheReviewsAndStartsWithoutPractice() {
        helper.createDatabase(TEST_DB, 3).apply {
            execSQL("INSERT INTO lesson_review VALUES ('l1', 2, 2.5, 6, 0, 0)")
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 4, true, Migrations.MIGRATION_3_4)

        listOf("lesson_review" to 1, "practice_answer" to 0, "lesson_mastery" to 0, "training_day" to 0)
            .forEach { (table, rows) ->
                db.query("SELECT COUNT(*) FROM $table").use { cursor ->
                    cursor.moveToFirst()
                    assertEquals(table, rows, cursor.getInt(0))
                }
            }
    }

    @Test
    fun migration4To5KeepsTheMasteryAndStartsWithoutChallenges() {
        helper.createDatabase(TEST_DB, 4).apply {
            execSQL("INSERT INTO lesson_mastery VALUES ('l1', 2)")
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 5, true, Migrations.MIGRATION_4_5)

        listOf("lesson_mastery" to 1, "challenge_progress" to 0).forEach { (table, rows) ->
            db.query("SELECT COUNT(*) FROM $table").use { cursor ->
                cursor.moveToFirst()
                assertEquals(table, rows, cursor.getInt(0))
            }
        }
    }

    @Test
    fun allMigrationsRunFromTheFirstVersion() {
        helper.createDatabase(TEST_DB, 1).close()
        helper.runMigrationsAndValidate(TEST_DB, 5, true, *Migrations.ALL).close()
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
