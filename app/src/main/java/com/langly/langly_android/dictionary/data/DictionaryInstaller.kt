package com.langly.langly_android.dictionary.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

enum class DictionaryState { PREPARING, READY, FAILED }

object DictionaryInstaller {

    const val EN_VI_NAME = "dictionary_en_vi.db"
    const val VI_EN_NAME = "dictionary_vi_en.db"

    private val versions = mapOf(EN_VI_NAME to 1, VI_EN_NAME to 1)

    private val _state = MutableStateFlow(DictionaryState.PREPARING)
    val state: StateFlow<DictionaryState> = _state.asStateFlow()

    fun dictionaryFile(context: Context, name: String = EN_VI_NAME): File {
        return context.getDatabasePath(name)
    }

    private fun installedVersion(context: Context, name: String): Int {
        val file = dictionaryFile(context, name)
        if (!file.exists()) return 0
        return try {
            SQLiteDatabase
                .openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
                .use { db -> db.version }
        } catch (e: SQLiteException) {
            0
        }
    }

    private fun copyFromAssets(context: Context, name: String) {
        val main = dictionaryFile(context, name)
        val tmp = File(main.path + ".tmp")

        main.parentFile?.mkdirs()
        if (tmp.exists()) tmp.delete()

        context.assets.open(name).use { input ->
            FileOutputStream(tmp).use { output ->
                input.copyTo(output)
            }
        }

        if (main.exists()) main.delete()
        if (!tmp.renameTo(main)) {
            throw IOException("Cannot rename ${tmp.path} to ${main.path}")
        }
    }

    suspend fun ensureInstalled(context: Context) {
        try {
            withContext(Dispatchers.IO) {
                versions.forEach { (name, version) ->
                    if (installedVersion(context, name) < version) {
                        copyFromAssets(context, name)
                    }
                }
            }
            _state.value = DictionaryState.READY
        } catch (e: Exception) {
            Log.e("Dictionary", "Install failed", e)
            _state.value = DictionaryState.FAILED
        }
    }
}