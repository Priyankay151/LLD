import java.sql.DriverManager.println
import java.util.ArrayList

// Using a data class is more idiomatic in Kotlin for classes that just hold data.
data class SearchResult(val word: String, var popularity: Int)

class TrieNode {
    // Array to store child nodes for each character 'a' through 'z'.
    val children = Array<TrieNode?>(26) { null }
    // This must be 'var' as its value needs to change.
    var isEndOfWord = false

    // List to store the top search results for the prefix ending at this node.
    val topResultsList: ArrayList<SearchResult> = ArrayList()
    // This must be 'var' to be incremented.
    var count = 0
}

class TypeAheadSearch {
    private val root = TrieNode()
    // Define a constant for the maximum number of suggestions.
    companion object {
        const val MAX_SUGGESTIONS = 10
    }

    /**
     * Searches for words with a given prefix and returns the top suggestions.
     */
    fun searchWords(prefix: String): ArrayList<SearchResult> {
        var curr = root
        for (ch in prefix) {
            val index = ch - 'a'
            // If the character path doesn't exist, return an empty list.
            // The elvis operator '?:' provides a concise way to handle the null case.
            curr = curr.children[index] ?: return ArrayList()
        }
        // Return the pre-computed list of top results at the node for the given prefix.
        return curr.topResultsList
    }

    /**
     * Inserts a new word into the Trie.
     * For every prefix of the word, it adds the word to the prefix's suggestion list.
     */
    fun insertNewWord(word: String, initialPopularity: Int = 1) {
        var curr = root
        for (ch in word) {
            val index = ch - 'a'
            // Create a new node if one doesn't exist for the character.
            if (curr.children[index] == null) {
                curr.children[index] = TrieNode()
            }
            // Move to the next node. The '!!' asserts that the node is not null.
            curr = curr.children[index]!!

            // --- Update the top results list for the current prefix ---
            val topWords = curr.topResultsList

            // Add the new word as a SearchResult object.
            topWords.add(SearchResult(word, initialPopularity))

            // Sort the list by popularity in descending order.
            topWords.sortByDescending { it.popularity }

            // Trim the list to ensure it doesn't exceed the maximum size.
            while (topWords.size > MAX_SUGGESTIONS) {
                topWords.removeAt(topWords.size - 1)
            }
        }
        // Mark the end of the word at the final node.
        curr.isEndOfWord = true
        curr.count = initialPopularity
    }

    /**
     * Updates the popularity count of an existing word.
     * This is useful when a user selects a suggested word.
     */
    fun updatePopularity(word: String) {
        var curr = root
        for (ch in word) {
            val index = ch - 'a'
            // If the word doesn't exist in the Trie, we can't update it.
            curr = curr.children[index] ?: return

            val topWords = curr.topResultsList

            // Find the entry for the word in the suggestion list.
            val existingEntry = topWords.find { it.word == word }

            if (existingEntry != null) {
                // If it exists, increment its popularity.
                existingEntry.popularity++
            }
            // If it doesn't exist in the list (e.g., it was previously not popular enough),
            // it won't be added by this function. Use insertNewWord for that.

            // Re-sort the list since a popularity has changed.
            topWords.sortByDescending { it.popularity }

            // No need to trim here, as the size hasn't changed.
        }
        // Increment the final count at the end node as well.
        curr.count++
    }
}

fun main() {
    println("Welcome to the TypeAheadSearch low level design journey with me. Let's begin the journey!!!")

    val typeahead = TypeAheadSearch()

    // Insert some words
    typeahead.insertNewWord("hello", 10)
    typeahead.insertNewWord("help", 8)
    typeahead.insertNewWord("hell", 12)
    typeahead.insertNewWord("hero", 9)
    typeahead.insertNewWord("helmet", 5)

    // Search for a prefix
    val prefix = "he"
    var results = typeahead.searchWords(prefix)
    println("Top suggestions for '$prefix': ${results.map { it.word }}")

    // A user selects "hello", so we update its popularity
    typeahead.updatePopularity("hello")
    typeahead.updatePopularity("hello")

    // Search again, "hello" should be even more prominent now (though it was already first).
    results = typeahead.searchWords(prefix)
    println("Top suggestions for '$prefix' after updates: $results")
}