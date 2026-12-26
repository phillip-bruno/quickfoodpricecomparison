package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Checks the real CSV assets, because the parser silently skips rows that are not valid. */
@RunWith(RobolectricTestRunner::class)
class BundledFoodListsTest {

    private val repository = FoodDensityRepository(ApplicationProvider.getApplicationContext<Application>())

    @Test
    fun `the food list loads every row and has unique names`() = runBlocking {
        val foods = repository.loadFoodDensities()

        assertEquals(314, foods.size)
        assertEquals(foods.size, foods.distinctBy { it.foodName.lowercase() }.size)
    }

    @Test
    fun `the expected number of foods have a density`() = runBlocking {
        // An empty density is valid, so without this check a lost value causes no error.
        assertEquals(217, repository.loadFoodDensities().count { it.gMl != null })
    }

    @Test
    fun `the legacy list is complete and shares no names with the food list`() = runBlocking {
        val names = repository.loadFoodDensities().map { it.foodName }.toSet()
        val legacy = repository.loadLegacyFoodDensities()

        assertEquals(534, legacy.size)
        // A shared name would change the density that an old history entry uses.
        assertEquals(emptySet<String>(), names intersect legacy.map { it.foodName }.toSet())
    }
}
