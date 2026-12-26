package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data

import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FoodSearchTest {

    private fun food(name: String, category: String = "", vararg synonyms: String) =
        FoodDensity(foodName = name, gMl = 1.0, category = category, synonyms = synonyms.toList())

    private fun search(query: String, vararg foods: FoodDensity) =
        FoodSearch.search(foods.toList(), query).map { it.foodName }

    /** The real list. Gradle runs unit tests in the app/ folder. */
    private val bundledFoods =
        FoodDensityRepository.parseCsv(File("src/main/assets/food_density.csv").inputStream())

    private fun searchBundled(query: String) = FoodSearch.search(bundledFoods, query).map { it.foodName }

    @Test
    fun `words match in any order`() {
        val foods = arrayOf(food("Bread flour"), food("Rye flour"), food("Breadcrumbs, dry"))
        assertEquals(listOf("Bread flour"), search("flour bread", *foods))
        assertEquals(listOf("Bread flour"), search("bread flour", *foods))
    }

    @Test
    fun `every word must match`() {
        assertEquals(emptyList<String>(), search("bread zzz", food("Bread flour")))
    }

    @Test
    fun `words can match across the name, a synonym and the category`() {
        val yogurt = food("Yogurt, plain", "Dairy and eggs", "yoghurt")
        assertEquals(listOf("Yogurt, plain"), search("dairy plain yoghurt", yogurt))
    }

    @Test
    fun `an empty query or only punctuation finds nothing`() {
        for (query in listOf("", "   ", "-", ", ,")) {
            assertEquals("query '$query'", emptyList<String>(), search(query, food("Water")))
        }
    }

    @Test
    fun `case, punctuation and extra spaces do not matter`() {
        assertEquals(listOf("All-purpose flour"), search("  ALL purpose,flour ", food("All-purpose flour")))
        assertEquals(listOf("Milk, 2%"), search("2% milk", food("Milk, 2%")))
    }

    @Test
    fun `singular and plural words match each other`() {
        assertEquals(listOf("Strawberries, whole"), search("strawberry", food("Strawberries, whole")))
        assertEquals(listOf("Potatoes, diced"), search("potato", food("Potatoes, diced")))
        assertEquals(listOf("Garlic powder"), search("powders", food("Garlic powder")))
    }

    @Test
    fun `a word matches at each letter while the user types it`() {
        val typed = "strawberries"
        for (length in 1..typed.length) {
            val query = typed.take(length)
            assertEquals("query '$query'", listOf("Strawberries, whole"), search(query, food("Strawberries, whole")))
        }
    }

    @Test
    fun `results go from the best match to the weakest match`() {
        val worstToBest = arrayOf(
            food("Cream", category = "Milk products"),
            food("Buttermilk"),
            food("Kefir", synonyms = arrayOf("milky drink")),
            food("Milkshake"),
            food("Oat drink", synonyms = arrayOf("oat milk")),
            food("Milk chocolate"),
            food("Soy milk, plain"),
            food("Milk, whole")
        )
        assertEquals(worstToBest.map { it.foodName }.reversed(), search("milk", *worstToBest))
    }

    @Test
    fun `equal matches stay in list order`() {
        val foods = arrayOf(food("Milk, whole"), food("Milk, 2%"), food("Milk, skim"))
        assertEquals(foods.map { it.foodName }, search("milk", *foods))
    }

    @Test
    fun `common searches put the expected food first in the bundled list`() {
        val expected = mapOf(
            "flour bread" to "Bread flour",
            "oil olive" to "Olive oil",
            "ap flour" to "All-purpose flour",
            "corn flour" to "Cornstarch",
            "yoghurt" to "Yogurt, plain",
            "bbq" to "Barbecue sauce",
            "butter" to "Butter",
            "milk" to "Milk, whole",
            "apple" to "Apples, sliced",
            "onion" to "Onions, chopped",
            "egg" to "Eggs, without shell",
            "rice" to "White rice, long grain, dry",
            "salt" to "Salt",
            "strawberry" to "Strawberries, whole",
            "peanut butter" to "Peanut butter, smooth",
            "brown sugar" to "Brown sugar, packed",
            "beef" to "Ground beef",
            "beef mince" to "Ground beef",
            "chicken" to "Chicken, whole",
            "steak" to "Beef steak",
            "prawn" to "Shrimp",
            "bread" to "White bread",
            "coffee" to "Coffee, ground",
            "crisps" to "Potato chips",
            "aubergine" to "Eggplant, cubed",
            "scallion" to "Green onions, chopped",
            "peach" to "Peaches, sliced",
            "swiss cheese" to "Swiss cheese, shredded"
        )
        assertEquals(expected, expected.mapValues { (query, _) -> searchBundled(query).firstOrNull() })
    }

    @Test
    fun `every bundled food is first or equal first for its own name, and its synonyms find it`() {
        for (food in bundledFoods) {
            assertEquals(food.foodName, searchBundled(food.foodName).first())
            for (synonym in food.synonyms) {
                assertTrue("'$synonym' finds ${food.foodName}", food.foodName in searchBundled(synonym))
            }
        }
    }
}
