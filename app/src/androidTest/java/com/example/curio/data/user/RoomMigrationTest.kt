package com.example.curio.data.user

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomMigrationTest {
    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        CurioDatabase::class.java.canonicalName,
    )

    @Test
    fun migrate1To2() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL("INSERT INTO view_event (discoveryId, date, firstViewedAt, dwellMs, completed, skipped, source, detailDwellMs) VALUES ('d1', '2026-03-01', 1000, 2000, 1, 0, 'FEED', 0)")
            execSQL("INSERT INTO day_choice (date, themeId, topicId, mode) VALUES ('2026-03-01', 'theme1', 'topic1', 'GUIDED')")
            execSQL("INSERT INTO saved_discovery (discoveryId, savedAt) VALUES ('d1', 1000)")
            execSQL("INSERT INTO achievement_unlock (achievementId, unlockedAt, notifiedAt, seenAt) VALUES ('a1', 1000, NULL, NULL)")
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(TEST_DB, 2, true, CurioDatabase.MIGRATION_1_2)

        listOf("view_event", "day_choice", "achievement_unlock").forEach { table ->
            migratedDb.query("SELECT * FROM $table").use { cursor ->
                assertEquals(1, cursor.count)
            }
        }
        migratedDb.query("SELECT * FROM saved_discovery").use { cursor ->
            assertEquals(1, cursor.count)
            cursor.moveToFirst()
            val noteIndex = cursor.getColumnIndex("note")
            assertTrue(noteIndex >= 0)
            assertTrue(cursor.isNull(noteIndex))
        }
    }

    @Test
    fun migrate2To3() {
        helper.createDatabase(TEST_DB, 2).apply {
            execSQL("INSERT INTO view_event (discoveryId, date, firstViewedAt, dwellMs, completed, skipped, source, detailDwellMs) VALUES ('d1', '2026-03-01', 1000, 2000, 1, 0, 'FEED', 0)")
            execSQL("INSERT INTO day_choice (date, themeId, topicId, mode) VALUES ('2026-03-01', 'theme1', 'topic1', 'GUIDED')")
            execSQL("INSERT INTO saved_discovery (discoveryId, savedAt, note) VALUES ('d1', 1000, 'my note')")
            execSQL("INSERT INTO achievement_unlock (achievementId, unlockedAt, notifiedAt, seenAt) VALUES ('a1', 1000, NULL, NULL)")
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(TEST_DB, 3, true, CurioDatabase.MIGRATION_2_3)

        migratedDb.query("SELECT * FROM view_event").use { cursor ->
            assertEquals(1, cursor.count)
        }
        migratedDb.query("SELECT * FROM day_choice").use { cursor ->
            assertEquals(1, cursor.count)
            cursor.moveToFirst()
            val reasonIndex = cursor.getColumnIndex("reason")
            assertTrue(reasonIndex >= 0)
            assertTrue(cursor.isNull(reasonIndex))
        }
        migratedDb.query("SELECT * FROM saved_discovery").use { cursor ->
            assertEquals(1, cursor.count)
            cursor.moveToFirst()
            val noteIndex = cursor.getColumnIndex("note")
            assertEquals("my note", cursor.getString(noteIndex))
        }
        migratedDb.query("SELECT * FROM achievement_unlock").use { cursor ->
            assertEquals(1, cursor.count)
        }
        migratedDb.query("SELECT * FROM quiz_answer").use { cursor ->
            assertEquals(0, cursor.count)
        }
    }

    @Test
    fun migrate3To4() {
        helper.createDatabase(TEST_DB, 3).apply {
            execSQL("INSERT INTO view_event (discoveryId, date, firstViewedAt, dwellMs, completed, skipped, source, detailDwellMs) VALUES ('d1', '2026-03-01', 1000, 2000, 1, 0, 'FEED', 0)")
            execSQL("INSERT INTO day_choice (date, themeId, topicId, mode, reason) VALUES ('2026-03-01', 'theme1', 'topic1', 'GUIDED', 'my reason')")
            execSQL("INSERT INTO saved_discovery (discoveryId, savedAt, note) VALUES ('d1', 1000, 'my note')")
            execSQL("INSERT INTO achievement_unlock (achievementId, unlockedAt, notifiedAt, seenAt) VALUES ('a1', 1000, NULL, NULL)")
            execSQL("INSERT INTO quiz_answer (discoveryId, date, correct, answeredAt) VALUES ('d1', '2026-03-01', 1, 1000)")
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(TEST_DB, 4, true, CurioDatabase.MIGRATION_3_4)

        migratedDb.query("SELECT * FROM view_event").use { cursor ->
            assertEquals(1, cursor.count)
        }
        migratedDb.query("SELECT * FROM day_choice").use { cursor ->
            assertEquals(1, cursor.count)
        }
        migratedDb.query("SELECT * FROM saved_discovery").use { cursor ->
            assertEquals(1, cursor.count)
        }
        migratedDb.query("SELECT * FROM achievement_unlock").use { cursor ->
            assertEquals(1, cursor.count)
        }
        migratedDb.query("SELECT * FROM quiz_answer").use { cursor ->
            assertEquals(1, cursor.count)
        }
        migratedDb.query("SELECT * FROM share_event").use { cursor ->
            assertEquals(0, cursor.count)
        }
    }

    @Test
    fun openAfterMigration() {
        helper.createDatabase(TEST_DB, 2).apply {
            execSQL("INSERT INTO view_event (discoveryId, date, firstViewedAt, dwellMs, completed, skipped, source, detailDwellMs) VALUES ('d1', '2026-03-01', 1000, 2000, 1, 0, 'FEED', 0)")
            execSQL("INSERT INTO day_choice (date, themeId, topicId, mode) VALUES ('2026-03-01', 'theme1', 'topic1', 'GUIDED')")
            execSQL("INSERT INTO saved_discovery (discoveryId, savedAt, note) VALUES ('d1', 1000, 'my note')")
            execSQL("INSERT INTO achievement_unlock (achievementId, unlockedAt, notifiedAt, seenAt) VALUES ('a1', 1000, NULL, NULL)")
            close()
        }

        helper.runMigrationsAndValidate(TEST_DB, 3, true, CurioDatabase.MIGRATION_2_3)
        helper.runMigrationsAndValidate(TEST_DB, 4, true, CurioDatabase.MIGRATION_3_4)

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val realDb = Room.databaseBuilder(context, CurioDatabase::class.java, TEST_DB)
            .addMigrations(CurioDatabase.MIGRATION_1_2, CurioDatabase.MIGRATION_2_3, CurioDatabase.MIGRATION_3_4)
            .build()

        runBlocking {
            assertEquals(1, realDb.viewEventDao().getAll().size)
            assertEquals(1, realDb.dayChoiceDao().getAll().size)
            assertEquals(1, realDb.savedDao().getIds().size)
            assertEquals(1, realDb.achievementDao().getAll().size)
            assertTrue(realDb.quizAnswerDao().all().isEmpty())
            assertTrue(realDb.shareEventDao().getAll().isEmpty())
        }

        realDb.close()
    }
}
