package com.langly.langly_android.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.langly.langly_android.review.data.ReviewGroup
import com.langly.langly_android.review.data.ReviewGroupDao
import com.langly.langly_android.review.data.ReviewLog
import com.langly.langly_android.review.data.ReviewLogDao
import com.langly.langly_android.review.data.ReviewWord
import com.langly.langly_android.review.data.ReviewWordDao
import com.langly.langly_android.vocab.data.VocabWord
import com.langly.langly_android.vocab.data.VocabWordDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [VocabWord::class, ReviewGroup::class, ReviewWord::class, ReviewLog::class],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vocabWordDao(): VocabWordDao
    abstract fun reviewGroupDao(): ReviewGroupDao
    abstract fun reviewWordDao(): ReviewWordDao
    abstract fun reviewLogDao(): ReviewLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        @Volatile
        private var currentKey: String? = null

        private val lock = Any()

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

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS review_words")
                db.execSQL(
                    "CREATE TABLE review_words (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "groupId INTEGER NOT NULL, " +
                            "sourceWordId INTEGER NOT NULL, " +
                            "status TEXT NOT NULL, " +
                            "easeFactor REAL NOT NULL, " +
                            "intervalDays INTEGER NOT NULL, " +
                            "repetitions INTEGER NOT NULL, " +
                            "dueAt INTEGER NOT NULL, " +
                            "addedAt INTEGER NOT NULL, " +
                            "FOREIGN KEY(groupId) REFERENCES review_groups(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(sourceWordId) REFERENCES vocab_words(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL("CREATE INDEX index_review_words_groupId ON review_words(groupId)")
                db.execSQL("CREATE UNIQUE INDEX index_review_words_sourceWordId ON review_words(sourceWordId)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `review_logs` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`reviewWordId` INTEGER NOT NULL, " +
                            "`reviewedAt` INTEGER NOT NULL, " +
                            "`level` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`reviewWordId`) REFERENCES `review_words`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_review_logs_reviewWordId` " +
                            "ON `review_logs` (`reviewWordId`)"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `review_logs_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `reviewWordId` INTEGER NOT NULL, `reviewedAt` INTEGER NOT NULL, `level` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "INSERT INTO `review_logs_new` (`id`, `reviewWordId`, `reviewedAt`, `level`) SELECT `id`, `reviewWordId`, `reviewedAt`, `level` FROM `review_logs`"
                )
                db.execSQL(
                    "DROP TABLE `review_logs`"
                )
                db.execSQL(
                    "ALTER TABLE `review_logs_new` RENAME TO `review_logs`"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_review_logs_reviewWordId` ON `review_logs` (`reviewWordId`)"
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `review_logs` ADD COLUMN `completed` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `review_words` ADD COLUMN `state` TEXT NOT NULL DEFAULT 'LEARNING'")
                db.execSQL("ALTER TABLE `review_words` ADD COLUMN `step` INTEGER DEFAULT 0")
                db.execSQL("ALTER TABLE `review_words` ADD COLUMN `stability` REAL")
                db.execSQL("ALTER TABLE `review_words` ADD COLUMN `difficulty` REAL")
                db.execSQL("ALTER TABLE `review_words` ADD COLUMN `lastReviewAt` INTEGER")
                db.execSQL(
                    "UPDATE `review_words` SET " +
                            "`state` = 'REVIEW', " +
                            "`step` = NULL, " +
                            "`stability` = `intervalDays`, " +
                            "`difficulty` = 5.0, " +
                            "`lastReviewAt` = `dueAt` - `intervalDays` * 86400000 " +
                            "WHERE `intervalDays` > 0"
                )
            }
        }

        fun isOpenFor(accountKey: String): Boolean = synchronized(lock) {
            INSTANCE != null && currentKey == accountKey
        }

        suspend fun openFor(context: Context, accountKey: String) {
            withContext(Dispatchers.IO) {
                val appContext = context.applicationContext
                val dbName = AccountDatabaseFiles.nameFor(accountKey)
                synchronized(lock) {
                    if (INSTANCE != null && currentKey == accountKey) return@synchronized
                    INSTANCE?.close()
                    AccountDatabaseFiles.claimLegacy(appContext, dbName)
                    INSTANCE = Room.databaseBuilder(appContext, AppDatabase::class.java, dbName)
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                        .build()
                    currentKey = accountKey
                }
            }
        }

        fun closeCurrent() {
            synchronized(lock) {
                INSTANCE?.close()
                INSTANCE = null
                currentKey = null
            }
        }

        @Suppress("UNUSED_PARAMETER")
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: error("Chưa có tài khoản nào đang mở database")
    }
}