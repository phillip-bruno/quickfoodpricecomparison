package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence

/**
 * Seam between MainViewModel and the saved settings, so tests can supply an in-memory fake
 * instead of a real SettingsManager (which needs a Context and touches disk).
 */
interface SettingsStore {
    /** Null when the user has not set a currency symbol. */
    suspend fun loadCurrency(): String?
    suspend fun saveCurrency(currency: String)
}
