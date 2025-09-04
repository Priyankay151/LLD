/**
 * Simple TypeAhead Search System in Kotlin
 * This version uses very basic syntax that's easy to understand
 */

// Simple class to store a word and how popular it is
class SearchResult {
    var word: String = ""
    var popularity: Int = 0
    
    // Constructor to create a SearchResult
    constructor(wordText: String, popularityScore: Int) {
        word = wordText
        popularity = popularityScore
    }
}

// Simple tree node for our search structure
class TrieNode {
    // Array to store children nodes (one for each letter a-z)
    var children: Array<TrieNode?> = arrayOfNulls(26)
    
    // Is this the end of a complete word?
    var isEndOfWord: Boolean = false
    
    // How popular is this word (if it's a complete word)
    var popularity: Int = 0
    
    // List to store popular words that start with this prefix
    var topWords: ArrayList<SearchResult> = ArrayList()
    
    // Maximum number of suggestions to store
    var maxSuggestions: Int = 10
    
    // Add a word to this node's suggestion list
    fun addWord(wordText: String, wordPopularity: Int) {
        // Create a new search result
        var newResult = SearchResult(wordText, wordPopularity)
        
        // Add it to our list
        topWords.add(newResult)
        
        // Sort the list by popularity (highest first)
        sortWordsByPopularity()
        
        // Keep only top suggestions
        if (topWords.size > maxSuggestions) {
            // Remove the least popular words
            while (topWords.size > maxSuggestions) {
                topWords.removeAt(topWords.size - 1)
            }
        }
    }
    
    // Sort words by popularity (highest first)
    fun sortWordsByPopularity() {
        // Simple bubble sort (easy to understand)
        for (i in 0 until topWords.size) {
            for (j in 0 until topWords.size - 1) {
                var word1 = topWords[j]
                var word2 = topWords[j + 1]
                
                // If word1 is less popular than word2, swap them
                if (word1.popularity < word2.popularity) {
                    topWords[j] = word2
                    topWords[j + 1] = word1
                }
                // If same popularity, sort alphabetically
                else if (word1.popularity == word2.popularity) {
                    if (word1.word > word2.word) {
                        topWords[j] = word2
                        topWords[j + 1] = word1
                    }
                }
            }
        }
    }
    
    // Get list of suggested words
    fun getSuggestions(): ArrayList<String> {
        var suggestions = ArrayList<String>()
        
        // Add each word to our suggestions list
        for (i in 0 until topWords.size) {
            suggestions.add(topWords[i].word)
        }
        
        return suggestions
    }
    
    // Update popularity of a specific word
    fun updateWordPopularity(wordText: String, newPopularity: Int) {
        // Find and remove the old entry
        for (i in 0 until topWords.size) {
            if (topWords[i].word == wordText) {
                topWords.removeAt(i)
                break
            }
        }
        
        // Add the word with new popularity
        addWord(wordText, newPopularity)
    }
}

// Main search system class
class SimpleTypeAheadSearch {
    // Root of our tree structure
    var root: TrieNode = TrieNode()
    
    // Map to store word popularities for quick lookup
    var wordPopularities: HashMap<String, Int> = HashMap()
    
    // Add a word to our search system
    fun insertWord(word: String, popularity: Int) {
        // Convert to lowercase and remove extra spaces
        var cleanWord = word.lowercase().trim()
        
        // Don't add empty words
        if (cleanWord.isEmpty()) {
            return
        }
        
        // Store the word's popularity
        wordPopularities[cleanWord] = popularity
        
        // Start from the root of our tree
        var currentNode = root
        
        // Go through each letter in the word
        for (i in 0 until cleanWord.length) {
            var letter = cleanWord[i]
            
            // Skip non-alphabetic characters
            if (letter < 'a' || letter > 'z') {
                continue
            }
            
            // Convert letter to array index (a=0, b=1, c=2, etc.)
            var letterIndex = letter - 'a'
            
            // If no node exists for this letter, create one
            if (currentNode.children[letterIndex] == null) {
                currentNode.children[letterIndex] = TrieNode()
            }
            
            // Move to the next node
            currentNode = currentNode.children[letterIndex]!!
            
            // Add this complete word to current node's suggestions
            currentNode.addWord(cleanWord, popularity)
        }
        
        // Mark this node as the end of a complete word
        currentNode.isEndOfWord = true
        currentNode.popularity = popularity
    }
    
    // Search for suggestions based on what user typed
    fun searchSuggestions(prefix: String, maxResults: Int): ArrayList<String> {
        // Handle empty input
        if (prefix.isEmpty()) {
            return ArrayList<String>()
        }
        
        // Convert to lowercase and remove spaces
        var cleanPrefix = prefix.lowercase().trim()
        
        // Start from root
        var currentNode = root
        
        // Navigate to the node representing our prefix
        for (i in 0 until cleanPrefix.length) {
            var letter = cleanPrefix[i]
            
            // Skip non-alphabetic characters
            if (letter < 'a' || letter > 'z') {
                continue
            }
            
            // Convert letter to index
            var letterIndex = letter - 'a'
            
            // If path doesn't exist, no suggestions found
            if (currentNode.children[letterIndex] == null) {
                return ArrayList<String>()
            }
            
            // Move to next node
            currentNode = currentNode.children[letterIndex]!!
        }
        
        // Get suggestions from this node
        var allSuggestions = currentNode.getSuggestions()
        var limitedSuggestions = ArrayList<String>()
        
        // Limit results to maxResults
        var count = 0
        for (i in 0 until allSuggestions.size) {
            if (count >= maxResults) {
                break
            }
            limitedSuggestions.add(allSuggestions[i])
            count++
        }
        
        return limitedSuggestions
    }
    
    // Update popularity when user clicks on a suggestion
    fun clickOnWord(word: String) {
        // Convert to lowercase
        var cleanWord = word.lowercase().trim()
        
        // Check if word exists in our system
        if (wordPopularities.containsKey(cleanWord)) {
            // Get current popularity
            var currentPopularity = wordPopularities[cleanWord]!!
            
            // Increase popularity by 1
            var newPopularity = currentPopularity + 1
            
            // Update the word with new popularity
            insertWord(cleanWord, newPopularity)
        }
    }
    
    // Get total number of words in system
    fun getTotalWords(): Int {
        return wordPopularities.size
    }
    
    // Get popularity of a specific word
    fun getWordPopularity(word: String): Int {
        var cleanWord = word.lowercase().trim()
        
        if (wordPopularities.containsKey(cleanWord)) {
            return wordPopularities[cleanWord]!!
        } else {
            return 0
        }
    }
    
    // Remove a word from system
    fun removeWord(word: String) {
        var cleanWord = word.lowercase().trim()
        wordPopularities.remove(cleanWord)
        // Note: Word still exists in tree structure until we rebuild
    }
}

// Test our search system
fun main() {
    println("=== Simple TypeAhead Search Demo ===")
    println()
    
    // Create our search system
    var searchEngine = SimpleTypeAheadSearch()
    
    // Add some test words with their popularity scores
    println("1. Adding words to search system...")
    
    searchEngine.insertWord("apple", 1000)
    searchEngine.insertWord("application", 800)
    searchEngine.insertWord("apply", 600)
    searchEngine.insertWord("appreciate", 400)
    searchEngine.insertWord("approach", 300)
    searchEngine.insertWord("banana", 900)
    searchEngine.insertWord("band", 500)
    searchEngine.insertWord("bank", 1200)
    searchEngine.insertWord("car", 1500)
    searchEngine.insertWord("card", 1100)
    searchEngine.insertWord("care", 900)
    searchEngine.insertWord("cat", 800)
    searchEngine.insertWord("career", 600)
    
    println("   Added " + searchEngine.getTotalWords() + " words")
    println()
    
    // Test searching
    println("2. Testing search functionality:")
    
    // Search for words starting with "ap"
    var apSuggestions = searchEngine.searchSuggestions("ap", 5)
    print("   Typing 'ap': ")
    for (i in 0 until apSuggestions.size) {
        print(apSuggestions[i])
        if (i < apSuggestions.size - 1) {
            print(", ")
        }
    }
    println()
    
    // Search for words starting with "ca"
    var caSuggestions = searchEngine.searchSuggestions("ca", 5)
    print("   Typing 'ca': ")
    for (i in 0 until caSuggestions.size) {
        print(caSuggestions[i])
        if (i < caSuggestions.size - 1) {
            print(", ")
        }
    }
    println()
    
    // Search for words starting with "ban"
    var banSuggestions = searchEngine.searchSuggestions("ban", 3)
    print("   Typing 'ban': ")
    for (i in 0 until banSuggestions.size) {
        print(banSuggestions[i])
        if (i < banSuggestions.size - 1) {
            print(", ")
        }
    }
    println()
    println()
    
    // Test popularity updates
    println("3. Testing popularity updates:")
    println("   Before clicking: 'apply' has popularity " + searchEngine.getWordPopularity("apply"))
    
    // Simulate user clicking on "apply" 5 times
    for (i in 1..5) {
        searchEngine.clickOnWord("apply")
    }
    
    println("   After 5 clicks: 'apply' has popularity " + searchEngine.getWordPopularity("apply"))
    
    // Search again to see updated results
    var updatedApSuggestions = searchEngine.searchSuggestions("ap", 5)
    print("   New suggestions for 'ap': ")
    for (i in 0 until updatedApSuggestions.size) {
        print(updatedApSuggestions[i])
        if (i < updatedApSuggestions.size - 1) {
            print(", ")
        }
    }
    println()
    println()
    
    // Test case insensitivity
    println("4. Testing case insensitivity:")
    var upperCaseSuggestions = searchEngine.searchSuggestions("AP", 3)
    print("   Typing 'AP' (uppercase): ")
    for (i in 0 until upperCaseSuggestions.size) {
        print(upperCaseSuggestions[i])
        if (i < upperCaseSuggestions.size - 1) {
            print(", ")
        }
    }
    println()
    println()
    
    // Test edge cases
    println("5. Testing edge cases:")
    
    var emptySuggestions = searchEngine.searchSuggestions("", 5)
    println("   Empty input: " + emptySuggestions.size + " results")
    
    var noMatchSuggestions = searchEngine.searchSuggestions("xyz", 5)
    println("   Non-existent prefix 'xyz': " + noMatchSuggestions.size + " results")
    
    println()
    println("=== Demo completed! ===")
    println()
    println("How it works:")
    println("1. We use a tree structure where each letter leads to the next")
    println("2. Each node stores popular words that start with that prefix")
    println("3. When searching, we follow the letters and get cached results")
    println("4. Results are sorted by popularity (most popular first)")
    println("5. User clicks update popularity scores in real-time")
}