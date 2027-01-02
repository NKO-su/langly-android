package com.langly.langly_android.dictionary.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class ViEnEntry(
    val headword: String,
    val partOfSpeech: String,
    val glosses: List<String>
)

object ViEnDatabase {

    private const val EXACT_QUERY = """
        SELECT headword, pos, gloss
        FROM entries
        WHERE headword = ?
        ORDER BY pos = 'name', id
    """

    private const val SUGGEST_QUERY = """
        SELECT headword
        FROM entries
        WHERE headword_plain = ?
        GROUP BY headword
        ORDER BY MIN(pos = 'name'), headword
        LIMIT 10
    """

    suspend fun findExact(context: Context, headword: String): List<ViEnEntry> =
        query(context, EXACT_QUERY, headword) { cursor ->
            ViEnEntry(
                headword = cursor.getString(0),
                partOfSpeech = cursor.getString(1),
                glosses = cursor.getString(2).split("\n")
            )
        }

    suspend fun findByPlain(context: Context, plain: String): List<String> =
        query(context, SUGGEST_QUERY, plain) { cursor -> cursor.getString(0) }

    private suspend fun <T> query(
        context: Context,
        sql: String,
        argument: String,
        read: (Cursor) -> T
    ): List<T> {
        val state = DictionaryInstaller.state.first { it != DictionaryState.PREPARING }
        if (state != DictionaryState.READY) return emptyList()

        return withContext(Dispatchers.IO) {
            val file = DictionaryInstaller.dictionaryFile(context, DictionaryInstaller.VI_EN_NAME)
            SQLiteDatabase
                .openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
                .use { db ->
                    db.rawQuery(sql, arrayOf(argument)).use { cursor ->
                        buildList {
                            while (cursor.moveToNext()) add(read(cursor))
                        }
                    }
                }
        }
    }
}