package com.langly.langly_android

import android.app.Application
import com.langly.langly_android.auth.data.TokenManager
import com.langly.langly_android.dictionary.data.DictionaryInstaller
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LanglyApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        TokenManager.init(applicationContext)

        appScope.launch {
            DictionaryInstaller.ensureInstalled(applicationContext)
        }
    }
}