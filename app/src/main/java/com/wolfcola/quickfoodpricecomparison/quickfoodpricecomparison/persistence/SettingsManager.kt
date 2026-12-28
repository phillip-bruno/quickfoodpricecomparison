package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence

import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class SettingsManager(
    context: Context,
    /** Single-threaded, so that the last requested write is also the last write on disk. */
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1)
) : SettingsStore {

    private val appContext = context.applicationContext

    private val preferences by lazy { appContext.getSharedPreferences("settings", Context.MODE_PRIVATE) }

    override suspend fun loadCurrency(): String? = withContext(dispatcher) {
        preferences.getString(KEY_CURRENCY, null)
    }

    override suspend fun saveCurrency(currency: String) = withContext(dispatcher) {
        // commit() instead of apply(), because only commit() reports a failed write.
        if (!preferences.edit().putString(KEY_CURRENCY, currency).commit()) throw IOException("Settings not saved")
    }

    private companion object {
        const val KEY_CURRENCY = "currency"
    }
}
