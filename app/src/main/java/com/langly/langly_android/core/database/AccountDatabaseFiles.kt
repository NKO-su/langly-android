package com.langly.langly_android.core.database

import android.content.Context
import java.io.File
import java.security.MessageDigest

internal object AccountDatabaseFiles {

    private const val LEGACY_NAME = "user_vocab.db"
    private val EXTRA_SUFFIXES = listOf("-wal", "-shm", "-journal")

    fun nameFor(accountKey: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(accountKey.trim().lowercase().toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return "vocab_${hex.take(16)}.db"
    }

    fun claimLegacy(context: Context, targetName: String) {
        val legacy = context.getDatabasePath(LEGACY_NAME)
        val target = context.getDatabasePath(targetName)
        if (!legacy.exists() || target.exists()) return
        if (!legacy.renameTo(target)) return
        for (suffix in EXTRA_SUFFIXES) {
            val from = File(legacy.path + suffix)
            if (from.exists()) from.renameTo(File(target.path + suffix))
        }
    }
}