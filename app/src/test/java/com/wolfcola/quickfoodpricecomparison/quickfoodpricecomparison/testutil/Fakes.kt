package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil

import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.FoodDensitySource
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence.DocumentAccess
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence.HistoryStore
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence.SettingsStore
import java.io.IOException

/**
 * In-memory stand-ins for MainViewModel's Context-backed dependencies, shared by the plain JVM
 * ViewModel tests and the Robolectric UI tests. They are only possible because MainViewModel
 * takes these seams as constructor parameters.
 */

val WATER = FoodDensity(foodName = "Water", gMl = 1.0, category = "Beverages")
val MILK = FoodDensity(foodName = "Milk", gMl = 1.03, biblioId = "USDA", category = "Dairy")
val FLOUR = FoodDensity(foodName = "Flour, wheat", gMl = 0.59, biblioId = "FAO", category = "Cereals")
/** Has no density, so it has only mass prices. Not in TEST_FOODS. */
val BEEF = FoodDensity(foodName = "Ground beef", gMl = null, category = "Meat")
val TEST_FOODS = listOf(WATER, MILK, FLOUR)

class FakeFoodDensitySource(
    private val items: List<FoodDensity> = TEST_FOODS,
    private val legacyItems: List<FoodDensity> = emptyList()
) : FoodDensitySource {
    override suspend fun loadFoodDensities(): List<FoodDensity> = items

    override suspend fun loadLegacyFoodDensities(): List<FoodDensity> = legacyItems
}

class FakeHistoryStore(initial: List<HistoryEntry> = emptyList()) : HistoryStore {
    var saved: List<HistoryEntry> = initial
        private set
    var cleared = false
        private set

    /** When true, save() throws, as a full disk would. */
    var failSave = false

    override suspend fun load(): List<HistoryEntry> = saved

    override suspend fun save(entries: List<HistoryEntry>) {
        if (failSave) throw IOException("disk full")
        saved = entries
    }

    override suspend fun clear() {
        cleared = true
        saved = emptyList()
    }
}

class FakeSettingsStore(initialCurrency: String? = null) : SettingsStore {
    var currency: String? = initialCurrency
        private set

    override suspend fun loadCurrency(): String? = currency

    override suspend fun saveCurrency(currency: String) {
        this.currency = currency
    }
}

class FakeDocuments : DocumentAccess {
    val files = mutableMapOf<String, ByteArray>()

    /** When true, write() throws, as a revoked document permission would. */
    var failWrite = false

    override suspend fun read(uri: String): ByteArray = files[uri] ?: throw IOException("missing $uri")

    override suspend fun write(uri: String, bytes: ByteArray) {
        if (failWrite) throw IOException("can't write $uri")
        files[uri] = bytes
    }
}
