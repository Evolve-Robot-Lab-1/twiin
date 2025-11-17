package com.evolve.twiin.personality

import com.evolve.twiin.data.model.Message
import com.evolve.twiin.data.model.UserProfile
import com.evolve.twiin.data.repository.TwiinRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PersonalityEngine learns from user's typing patterns and builds a digital twin profile
 */
@Singleton
class PersonalityEngine @Inject constructor(
    private val repository: TwiinRepository,
    private val gson: Gson = Gson()
) {

    /**
     * Analyze user messages and update personality profile
     */
    suspend fun learnFromMessages(messages: List<Message>) {
        val profile = repository.getUserProfileOnce() ?: UserProfile()

        // Extract communication patterns
        val avgLength = messages.map { it.text.length }.average()
        val emojiUsage = messages.count { containsEmoji(it.text) }.toFloat() / messages.size
        val questionUsage = messages.count { it.text.contains("?") }.toFloat() / messages.size
        val exclamationUsage = messages.count { it.text.contains("!") }.toFloat() / messages.size

        // Extract common phrases
        val phrases = extractCommonPhrases(messages)

        // Determine communication style
        val style = determineCommunicationStyle(
            avgLength = avgLength,
            emojiUsage = emojiUsage,
            questionUsage = questionUsage,
            exclamationUsage = exclamationUsage
        )

        // Extract interests/topics
        val interests = extractTopics(messages)

        // Update profile
        val updatedProfile = profile.copy(
            communicationStyle = style,
            commonPhrases = gson.toJson(phrases),
            interests = gson.toJson(interests)
        )

        repository.saveUserProfile(updatedProfile)
    }

    /**
     * Get personalized suggestions based on user's digital twin
     */
    suspend fun personalizeResponse(
        suggestion: String,
        userProfile: UserProfile?
    ): String {
        if (userProfile == null) return suggestion

        var personalized = suggestion

        // Apply communication style
        if (userProfile.communicationStyle.contains("casual", ignoreCase = true)) {
            personalized = makeCasual(personalized)
        } else if (userProfile.communicationStyle.contains("formal", ignoreCase = true)) {
            personalized = makeFormal(personalized)
        }

        // Apply emoji preference
        if (userProfile.communicationStyle.contains("emoji", ignoreCase = true)) {
            personalized = addEmojis(personalized)
        }

        // Use common phrases if applicable
        val commonPhrases: List<String> = try {
            gson.fromJson(userProfile.commonPhrases, object : TypeToken<List<String>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }

        personalized = replaceWithCommonPhrases(personalized, commonPhrases)

        return personalized
    }

    private fun containsEmoji(text: String): Boolean {
        val emojiPattern = "[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+".toRegex()
        return emojiPattern.containsMatchIn(text)
    }

    private fun extractCommonPhrases(messages: List<Message>): List<String> {
        // Extract frequently occurring phrases (3-5 words)
        val phrases = mutableMapOf<String, Int>()

        messages.forEach { message ->
            val words = message.text.split(" ")
            for (i in 0 until words.size - 2) {
                val phrase = words.subList(i, minOf(i + 3, words.size)).joinToString(" ")
                if (phrase.length > 5) {
                    phrases[phrase] = phrases.getOrDefault(phrase, 0) + 1
                }
            }
        }

        return phrases.entries
            .sortedByDescending { it.value }
            .take(10)
            .map { it.key }
    }

    private fun determineCommunicationStyle(
        avgLength: Double,
        emojiUsage: Float,
        questionUsage: Float,
        exclamationUsage: Float
    ): String {
        val styles = mutableListOf<String>()

        // Length-based
        when {
            avgLength < 30 -> styles.add("concise")
            avgLength > 100 -> styles.add("detailed")
            else -> styles.add("moderate")
        }

        // Emoji usage
        if (emojiUsage > 0.3f) {
            styles.add("emoji-heavy")
        }

        // Tone
        when {
            exclamationUsage > 0.2f -> styles.add("enthusiastic")
            questionUsage > 0.3f -> styles.add("inquisitive")
            else -> styles.add("casual")
        }

        return styles.joinToString(", ")
    }

    private fun extractTopics(messages: List<Message>): List<String> {
        // Simple keyword extraction - in production would use NLP
        val commonWords = setOf("the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for")
        val wordFreq = mutableMapOf<String, Int>()

        messages.forEach { message ->
            message.text.lowercase()
                .split(Regex("\\W+"))
                .filter { it.length > 4 && !commonWords.contains(it) }
                .forEach { word ->
                    wordFreq[word] = wordFreq.getOrDefault(word, 0) + 1
                }
        }

        return wordFreq.entries
            .sortedByDescending { it.value }
            .take(20)
            .map { it.key }
    }

    private fun makeCasual(text: String): String {
        return text
            .replace("Hello", "Hey")
            .replace("Thank you", "Thanks")
            .replace("I am", "I'm")
            .replace("cannot", "can't")
    }

    private fun makeFormal(text: String): String {
        return text
            .replace("Hey", "Hello")
            .replace("Thanks", "Thank you")
            .replace("I'm", "I am")
            .replace("can't", "cannot")
    }

    private fun addEmojis(text: String): String {
        // Simple emoji addition based on sentiment
        return when {
            text.contains("good", ignoreCase = true) ||
                    text.contains("great", ignoreCase = true) -> "$text 😊"
            text.contains("love", ignoreCase = true) -> "$text ❤️"
            text.contains("thanks", ignoreCase = true) -> "$text 🙏"
            text.endsWith("!") -> "$text 🎉"
            text.endsWith("?") -> text
            else -> text
        }
    }

    private fun replaceWithCommonPhrases(text: String, commonPhrases: List<String>): String {
        var result = text
        // Replace generic phrases with user's common phrases if they're similar
        // This is a simplified version - real implementation would use fuzzy matching
        return result
    }
}
