package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel

import android.app.Application
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.ConversionUnit
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodGroup
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSymbol
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSystem
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence.HistoryCodec
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeDocuments
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeFoodDensitySource
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeHistoryStore
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeSettingsStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The fakes (in testutil/Fakes.kt) are shared with the Robolectric UI tests. */
@ExperimentalCoroutinesApi
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val water = FoodDensity(foodName = "Water", gMl = 1.0, category = "Beverages")
    private val milk = FoodDensity(foodName = "Milk", gMl = 1.03, category = "Dairy")

    private fun newViewModel(
        items: List<FoodDensity> = listOf(water, milk),
        history: FakeHistoryStore = FakeHistoryStore(),
        settings: FakeSettingsStore = FakeSettingsStore(),
        documents: FakeDocuments = FakeDocuments(),
        legacyItems: List<FoodDensity> = emptyList()
    ) = MainViewModel(
        application = Application(),
        repository = FakeFoodDensitySource(items, legacyItems),
        historyStore = history,
        settings = settings,
        documents = documents
    )

    @Test
    fun `exposes the single-argument constructor AndroidViewModelFactory looks up`() {
        // Exactly the lookup ViewModelProvider.AndroidViewModelFactory performs before
        // instantiating the ViewModel. Kotlin default arguments do not emit this constructor,
        // so without an explicit one the app crashes at startup with NoSuchMethodException.
        assertNotNull(MainViewModel::class.java.getConstructor(Application::class.java))
    }

    @Test
    fun `performConversion populates the results and opens the result screen`() {
        val viewModel = newViewModel()
        viewModel.onFoodItemDirectlySelected(water)
        viewModel.onPriceChanged("10")

        viewModel.performConversion()

        val state = viewModel.uiState.value
        assertEquals(10.0, state.result!!.prices.getValue(ConversionUnit(UnitSymbol.KG, 1.0)), 0.0)
        assertEquals(0.01, state.result.prices.getValue(ConversionUnit(UnitSymbol.G, 1.0)), 0.0)
        assertTrue(state.showResult)
    }

    @Test
    fun `performConversion without a selected food sets an error until a food is selected`() {
        val viewModel = newViewModel()
        viewModel.onPriceChanged("10")

        viewModel.performConversion()

        assertNull(viewModel.uiState.value.result)
        assertEquals("Select a food", viewModel.uiState.value.foodError)

        viewModel.onFoodItemDirectlySelected(water)

        assertNull(viewModel.uiState.value.foodError)
    }

    @Test
    fun `performConversion reports a missing food and a bad price together`() {
        val viewModel = newViewModel()
        viewModel.onPriceChanged("abc")

        viewModel.performConversion()

        assertNotNull(viewModel.uiState.value.foodError)
        assertNotNull(viewModel.uiState.value.priceError)
    }

    @Test
    fun `the currency is loaded on start and saved when it changes`() {
        val settings = FakeSettingsStore(initialCurrency = "€")
        val viewModel = newViewModel(settings = settings)
        assertEquals("€", viewModel.uiState.value.currency)

        viewModel.onCurrencyChanged("CHF")

        assertEquals("CHF", settings.currency)
        assertEquals("CHF", newViewModel(settings = settings).uiState.value.currency)
    }

    @Test
    fun `without a saved currency the symbol is a dollar sign`() {
        assertEquals("$", newViewModel().uiState.value.currency)
    }

    @Test
    fun `the note field opens for a history entry with a note only`() {
        val withNote = HistoryEntry("Price per kilogram", "2", "Water", "tap")
        val without = HistoryEntry("Price per kilogram", "3", "Milk", "")
        val viewModel = newViewModel(history = FakeHistoryStore(initial = listOf(withNote, without)))

        viewModel.onHistoryItemSelected(withNote)
        assertTrue(viewModel.uiState.value.noteOpen)

        viewModel.onHistoryItemSelected(without)
        assertFalse(viewModel.uiState.value.noteOpen)
    }

    @Test
    fun `the note field stays open when the user deletes the text`() {
        val viewModel = newViewModel()
        viewModel.onAddNote()
        viewModel.onCommentChanged("a")
        viewModel.onCommentChanged("")

        assertTrue(viewModel.uiState.value.noteOpen)
    }

    @Test
    fun `performConversion saves an entry to history`() {
        val history = FakeHistoryStore()
        val viewModel = newViewModel(history = history)
        viewModel.onFoodItemDirectlySelected(water)
        viewModel.onPriceChanged("10")

        viewModel.performConversion()

        assertEquals(1, history.saved.size)
        assertEquals("Water", history.saved[0].densitySelection)
        assertEquals(history.saved, viewModel.uiState.value.history)
    }

    @Test
    fun `invalid price sets an error instead of converting or saving history`() {
        for (bad in listOf("-5", "", "abc", "NaN", "Infinity")) {
            val history = FakeHistoryStore()
            val viewModel = newViewModel(history = history)
            viewModel.onFoodItemDirectlySelected(water)
            viewModel.onPriceChanged(bad)

            viewModel.performConversion()

            val state = viewModel.uiState.value
            assertNotNull("error for '$bad'", state.priceError)
            assertNull("result for '$bad'", state.result)
            assertTrue("history for '$bad'", history.saved.isEmpty())
        }
    }

    @Test
    fun `editing the price clears the error`() {
        val viewModel = newViewModel()
        viewModel.onFoodItemDirectlySelected(water)
        viewModel.onPriceChanged("-5")
        viewModel.performConversion()

        viewModel.onPriceChanged("5")

        assertNull(viewModel.uiState.value.priceError)
    }

    @Test
    fun `selecting a history entry with a negative price does not crash`() {
        val bad = HistoryEntry("Price per kilogram", "-5", "Water", "")
        val viewModel = newViewModel(history = FakeHistoryStore(initial = listOf(bad)))

        viewModel.onHistoryItemSelected(bad)

        assertNotNull(viewModel.uiState.value.priceError)
        assertNull(viewModel.uiState.value.result)
    }

    @Test
    fun `resetInput clears conversion state but keeps currency, unit system and history`() {
        val viewModel = newViewModel()
        viewModel.onCurrencyChanged("€")
        viewModel.onFoodItemDirectlySelected(water)
        viewModel.onPriceChanged("10")
        viewModel.performConversion()
        viewModel.onUnitSystemSelected(UnitSystem.US)

        viewModel.resetInput()

        val state = viewModel.uiState.value
        assertEquals("1", state.price)
        assertEquals("€", state.currency)
        assertNull(state.selectedFood)
        assertNull(state.result)
        assertFalse(state.showClearButton)
        assertFalse(state.showResult)
        assertEquals(UnitSystem.US, state.unitSystem)
        assertEquals(1, state.history.size)
    }

    @Test
    fun `onEditInput closes the result and keeps each input`() {
        val viewModel = newViewModel()
        viewModel.onFoodItemDirectlySelected(water)
        viewModel.onPriceChanged("10")
        viewModel.onUnitSelected(3)
        viewModel.onCommentChanged("tap")
        viewModel.performConversion()

        viewModel.onEditInput()

        val state = viewModel.uiState.value
        assertFalse(state.showResult)
        assertEquals("10", state.price)
        assertEquals(3, state.selectedUnitIndex)
        assertEquals(water, state.selectedFood)
        assertEquals("tap", state.comment)
    }

    @Test
    fun `the clear button shows only when the form has data`() {
        assertFalse(newViewModel().uiState.value.showClearButton)
        val changes = listOf<MainViewModel.() -> Unit>(
            { onPriceChanged("2") }, { onUnitSelected(1) }, { onFoodSearchQueryChanged("w") }, { onAddNote() }
        )
        for (change in changes) {
            assertTrue(newViewModel().apply(change).uiState.value.showClearButton)
        }
    }

    @Test
    fun `a history entry with an unknown food goes to the form with an error, not to an old result`() {
        val good = HistoryEntry("Price per kilogram", "2", "Water", "")
        val unknown = HistoryEntry("Price per kilogram", "3", "Unicorn", "")
        val viewModel = newViewModel(history = FakeHistoryStore(initial = listOf(good, unknown)))
        viewModel.onHistoryItemSelected(good)

        viewModel.onHistoryItemSelected(unknown)

        assertFalse(viewModel.uiState.value.showResult)
        assertNotNull(viewModel.uiState.value.foodError)
    }

    @Test
    fun `clearHistory delegates to the history store`() {
        val history = FakeHistoryStore(initial = listOf(HistoryEntry("kg", "10", "Water", "")))
        val viewModel = newViewModel(history = history)

        viewModel.clearHistory()

        assertTrue(history.cleared)
        assertTrue(viewModel.uiState.value.history.isEmpty())
        assertEquals(UiMessage("History cleared", canUndoClear = true), viewModel.uiState.value.message)
    }

    @Test
    fun `undoClearHistory restores and saves the entries, before a conversion made after the clear`() {
        val old = HistoryEntry("Price per kilogram", "2", "Water", "tap")
        val history = FakeHistoryStore(initial = listOf(old))
        val viewModel = newViewModel(history = history)
        viewModel.clearHistory()
        viewModel.onFoodItemDirectlySelected(milk)
        viewModel.performConversion()

        viewModel.undoClearHistory()

        assertEquals(listOf("Water", "Milk"), viewModel.uiState.value.history.map { it.densitySelection })
        assertEquals(viewModel.uiState.value.history, history.saved)
    }

    @Test
    fun `recent entries are the three newest, newest first`() {
        val history = (1..5).map { HistoryEntry("Price per kilogram", "$it", "Water", "") }
        val viewModel = newViewModel(history = FakeHistoryStore(initial = history))

        assertEquals(listOf("5", "4", "3"), viewModel.uiState.value.recentEntries.map { it.unitValue })
    }

    @Test
    fun `a selected history entry closes the history and opens the result`() {
        val entry = HistoryEntry("Price per kilogram", "2", "Water", "")
        val viewModel = newViewModel(history = FakeHistoryStore(initial = listOf(entry)))
        viewModel.onOpenHistory()
        assertTrue(viewModel.uiState.value.showHistory)

        viewModel.onHistoryItemSelected(entry)

        assertFalse(viewModel.uiState.value.showHistory)
        assertTrue(viewModel.uiState.value.showResult)
    }

    @Test
    fun `food search filters by name and category, case-insensitively`() {
        val viewModel = newViewModel()

        viewModel.onFoodSearchQueryChanged("dairy")

        assertEquals(listOf(milk), viewModel.uiState.value.foodSearchResults)
    }

    @Test
    fun `food search matches synonyms, case-insensitively`() {
        val yogurt = FoodDensity(foodName = "Yogurt", gMl = 1.036, synonyms = listOf("Yoghurt"))
        val viewModel = newViewModel(items = listOf(water, yogurt))

        viewModel.onFoodSearchQueryChanged("yoGHurt")

        assertEquals(listOf(yogurt), viewModel.uiState.value.foodSearchResults)
    }

    @Test
    fun `food search does not show legacy foods`() {
        val legacy = FoodDensity(foodName = "water, mineralwater", gMl = 1.037)
        val viewModel = newViewModel(legacyItems = listOf(legacy))

        viewModel.onFoodSearchQueryChanged("water")

        assertEquals(listOf(water), viewModel.uiState.value.foodSearchResults)
    }

    @Test
    fun `selecting a history entry with a legacy food name converts with the legacy density`() {
        val legacy = FoodDensity(foodName = "oil, vegetable, olive", gMl = 0.918)
        val entry = HistoryEntry("Price per kilogram", "10", legacy.foodName, "")
        val viewModel = newViewModel(
            history = FakeHistoryStore(initial = listOf(entry)),
            legacyItems = listOf(legacy)
        )

        viewModel.onHistoryItemSelected(entry)

        val state = viewModel.uiState.value
        assertEquals(legacy, state.selectedFood)
        assertNotNull(state.result)
        assertEquals(listOf(entry), state.history)
    }

    @Test
    fun `food groups are in alphabetical order, keep the food order, and survive a reset`() {
        val cream = FoodDensity(foodName = "Cream", gMl = 1.0, category = "Dairy")
        val other = FoodDensity(foodName = "Other", gMl = 1.0)
        val viewModel = newViewModel(items = listOf(milk, other, water, cream))
        val expected = listOf(FoodGroup("Beverages", listOf(water)), FoodGroup("Dairy", listOf(milk, cream)))

        assertEquals(expected, viewModel.uiState.value.foodGroups)
        viewModel.resetInput()
        assertEquals(expected, viewModel.uiState.value.foodGroups)
    }

    @Test
    fun `recent foods are the newest history foods, without repeats, legacy foods or more than three`() {
        val foods = (1..7).map { FoodDensity(foodName = "Food $it", gMl = 1.0, category = "Any") }
        val names = listOf("Food 1", "Food 2", "Food 3", "Food 4", "Food 5", "Food 6", "old food", "Food 2", "Food 6")
        val history = names.mapIndexed { i, name -> HistoryEntry("Price per kilogram", "$i", name, "") }
        val viewModel = newViewModel(
            items = foods,
            history = FakeHistoryStore(initial = history),
            legacyItems = listOf(FoodDensity(foodName = "old food", gMl = 1.0, category = "Any"))
        )

        assertEquals(
            listOf("Food 6", "Food 2", "Food 5"),
            viewModel.uiState.value.recentFoods.map { it.foodName }
        )
    }

    @Test
    fun `selecting a food directly clears the search results`() {
        val viewModel = newViewModel()
        viewModel.onFoodSearchQueryChanged("wat")

        viewModel.onFoodItemDirectlySelected(water)

        val state = viewModel.uiState.value
        assertEquals(water, state.selectedFood)
        assertEquals("Water", state.foodSearchQuery)
        assertTrue(state.foodSearchResults.isEmpty())
    }

    @Test
    fun `history is loaded from the store on start`() {
        val entry = HistoryEntry("Price per kilogram", "2", "Water", "")
        val viewModel = newViewModel(history = FakeHistoryStore(initial = listOf(entry)))

        assertEquals(listOf(entry), viewModel.uiState.value.history)
    }

    @Test
    fun `export writes the current history as json`() {
        val entry = HistoryEntry("Price per kilogram", "2", "Water", "")
        val documents = FakeDocuments()
        val viewModel = newViewModel(history = FakeHistoryStore(initial = listOf(entry)), documents = documents)

        viewModel.exportHistory("content://out")

        assertEquals(listOf(entry), HistoryCodec.decode(String(documents.files.getValue("content://out"))))
        assertEquals("History exported", viewModel.uiState.value.message?.text)
    }

    @Test
    fun `import merges without duplicates, saves, and reports the count`() {
        val existing = HistoryEntry("Price per kilogram", "2", "Water", "")
        val fresh = HistoryEntry("Price per gram", "1", "Milk", "")
        val history = FakeHistoryStore(initial = listOf(existing))
        val documents = FakeDocuments().apply {
            files["content://in"] = HistoryCodec.encode(listOf(existing, fresh)).toByteArray()
        }
        val viewModel = newViewModel(history = history, documents = documents)

        viewModel.importHistory("content://in")

        assertEquals(listOf(existing, fresh), viewModel.uiState.value.history)
        assertEquals(listOf(existing, fresh), history.saved)
        assertEquals("Imported 1 new entry", viewModel.uiState.value.message?.text)
    }

    @Test
    fun `importing an invalid file leaves history alone and reports an error`() {
        val existing = HistoryEntry("Price per kilogram", "2", "Water", "")
        val documents = FakeDocuments().apply { files["content://in"] = "not json".toByteArray() }
        val viewModel = newViewModel(history = FakeHistoryStore(initial = listOf(existing)), documents = documents)

        viewModel.importHistory("content://in")

        assertEquals(listOf(existing), viewModel.uiState.value.history)
        assertEquals("Couldn't read that file as history", viewModel.uiState.value.message?.text)
    }

    @Test
    fun `onMessageShown clears the message`() {
        val viewModel = newViewModel()
        viewModel.exportHistory("content://out")

        viewModel.onMessageShown()

        assertNull(viewModel.uiState.value.message?.text)
    }
}
