package com.langly.langly_android.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.langly.langly_android.vocab.data.VocabWord
import com.langly.langly_android.vocab.data.VocabWordDao

@Database(
    entities = [VocabWord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vocabWordDao(): VocabWordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "user_vocab.db"
                ).build().also { INSTANCE = it }
            }
    }
}