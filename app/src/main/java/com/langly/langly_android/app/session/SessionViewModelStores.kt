package com.langly.langly_android.app.session

import androidx.activity.ComponentActivity
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras

class SessionViewModelStores : ViewModel() {

    private val stores = HashMap<String, ViewModelStore>()

    fun storeFor(accountKey: String): ViewModelStore =
        stores.getOrPut(accountKey) { ViewModelStore() }

    fun clearExcept(accountKey: String?) {
        val iterator = stores.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key != accountKey) {
                entry.value.clear()
                iterator.remove()
            }
        }
    }

    override fun onCleared() {
        clearExcept(null)
    }
}

internal class SessionViewModelStoreOwner(
    override val viewModelStore: ViewModelStore,
    private val parent: ComponentActivity
) : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {

    override val defaultViewModelProviderFactory: ViewModelProvider.Factory
        get() = parent.defaultViewModelProviderFactory

    override val defaultViewModelCreationExtras: CreationExtras
        get() = parent.defaultViewModelCreationExtras
}