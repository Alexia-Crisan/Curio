package com.example.curio.data.user

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomMigrationTest {
    @Test
    fun migrate2To3() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dbFile = context.getDatabasePath("test-mig.db")
        dbFile.delete()

        val helper = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory().create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbFile.absolutePath)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `saved_discovery` (`discoveryId` TEXT NOT NULL PRIMARY KEY, `savedAt` INTEGER NOT NULL, `note` TEXT)")
                    }
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )
        val supportDb = helper.writableDatabase
        supportDb.execSQL("INSERT INTO saved_discovery (discoveryId, savedAt, note) VALUES ('d1', 1000, 'test')")
        supportDb.close()

        val migratedDb = Room.databaseBuilder(context, CurioDatabase::class.java, "test-mig.db")
            .addMigrations(CurioDatabase.MIGRATION_2_3)
            .build()
        migratedDb.openHelper.writableDatabase.let { db ->
            val cursor = db.query("SELECT * FROM quiz_answer")
            assertTrue(cursor.count >= 0)
            cursor.close()
        }
        migratedDb.close()
        dbFile.delete()
    }
}
