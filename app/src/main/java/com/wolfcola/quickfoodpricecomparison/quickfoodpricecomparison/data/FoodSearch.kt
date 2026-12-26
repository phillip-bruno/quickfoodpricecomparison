package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data

import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity

/**
 * Finds foods for the text that the user types. A food matches when each query word is in its
 * name, a synonym or its category, in any order. The best matches come first. Foods that match
 * equally well stay in the order of the list.
 */
object FoodSearch {

    fun search(foods: List<FoodDensity>, query: String): List<FoodDensity> {
        val queryWords = wordsOf(query)
        if (queryWords.isEmpty()) return emptyList()
        return foods
            .mapNotNull { food -> rank(food, queryWords)?.let { food to it } }
            .sortedBy { (_, rank) -> rank }
            .map { (food, _) -> food }
    }

    /** A lower rank is a better match. Null means that the food does not match. */
    private fun rank(food: FoodDensity, query: List<Word>): Int? {
        // The text before the comma says what the food is: "Milk" in "Milk, whole".
        val mainName = wordsOf(food.foodName.substringBefore(','))
        val name = wordsOf(food.foodName)
        val nameAndSynonyms = name + food.synonyms.flatMap { wordsOf(it) }

        return when {
            mainName.sameAs(query) || name.sameAs(query) -> 0
            // The last words are the food type: "rice" finds "White rice" before "Rice flour".
            mainName.takeLast(query.size).sameAs(query) -> 1
            query.allIn(name, Word::isSameAs) -> 2
            query.allIn(nameAndSynonyms, Word::isSameAs) -> 3
            query.allIn(name, Word::startsWith) -> 4
            query.allIn(nameAndSynonyms, Word::startsWith) -> 5
            query.allIn(nameAndSynonyms, Word::contains) -> 6
            query.allIn(nameAndSynonyms + wordsOf(food.category), Word::contains) -> 7
            else -> null
        }
    }

    private val separators = Regex("[^\\p{L}\\p{N}]+")

    private fun wordsOf(text: String): List<Word> =
        text.lowercase().split(separators).filter { it.isNotEmpty() }.map { Word(it) }

    private fun List<Word>.sameAs(other: List<Word>): Boolean =
        size == other.size && zip(other).all { (a, b) -> a.isSameAs(b) }

    private fun List<Word>.allIn(foodWords: List<Word>, matches: Word.(Word) -> Boolean): Boolean =
        all { queryWord -> foodWords.any { it.matches(queryWord) } }

    private class Word(private val text: String) {
        /** Lets "strawberry" find "Strawberries". Simple English rules are sufficient here. */
        private val singular: String = when {
            text.length <= 3 -> text
            text.endsWith("ies") -> text.dropLast(3) + "y"
            text.endsWith("oes") -> text.dropLast(2)
            text.endsWith("s") && !text.endsWith("ss") && !text.endsWith("us") -> text.dropLast(1)
            else -> text
        }

        fun isSameAs(other: Word): Boolean = singular == other.singular

        fun startsWith(other: Word): Boolean = isSameAs(other) || text.startsWith(other.text)

        fun contains(other: Word): Boolean = isSameAs(other) || text.contains(other.text)
    }
}
