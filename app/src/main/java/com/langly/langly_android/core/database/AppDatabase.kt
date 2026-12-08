package com.langly.langly_android.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.langly.langly_android.review.data.ReviewGroup
import com.langly.langly_android.review.data.ReviewGroupDao
import com.langly.langly_android.review.data.ReviewWord
import com.langly.langly_android.review.data.ReviewWordDao
import com.langly.langly_android.vocab.data.VocabWord
import com.langly.langly_android.vocab.data.VocabWordDao

@Database(
    entities = [VocabWord::class, ReviewGroup::class, ReviewWord::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vocabWordDao(): VocabWordDao
    abstract fun reviewGroupDao(): ReviewGroupDao
    abstract fun reviewWordDao(): ReviewWordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `review_groups` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`name` TEXT NOT NULL, " +
                            "`nameKey` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_review_groups_nameKey` " +
                            "ON `review_groups` (`nameKey`)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `review_words` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`groupId` INTEGER NOT NULL, " +
                            "`word` TEXT NOT NULL, " +
                            "`wordKey` TEXT NOT NULL, " +
                            "`meaning` TEXT NOT NULL, " +
                            "`status` TEXT NOT NULL, " +
                            "`addedAt` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`groupId`) REFERENCES `review_groups`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_review_words_groupId` " +
                            "ON `review_words` (`groupId`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_review_words_wordKey` " +
                            "ON `review_words` (`wordKey`)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "user_vocab.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}