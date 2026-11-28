package com.example.ui.components

import java.util.Locale

enum class Sl8SuggestionType {
    PREDICTION,
    SPELL_CORRECTION,
    CONFIRM_TYPED,
    ADD_TO_DICTIONARY
}

data class Sl8SuggestionItem(
    val word: String,
    val isSpellCorrection: Boolean = false,
    val type: Sl8SuggestionType = if (isSpellCorrection) {
        Sl8SuggestionType.SPELL_CORRECTION
    } else {
        Sl8SuggestionType.PREDICTION
    }
)

/**
 * Offline low-latency word prediction, Damerau-Levenshtein spell checker, personal dictionary
 * integration, and swipe decoder for SL8 Cyber Keyboard.
 */
object Sl8WordSuggester {

    private val coreDictionary: List<String> = listOf(
        "the", "and", "that", "have", "for", "not", "with", "you", "this", "but",
        "his", "from", "they", "say", "her", "she", "will", "one", "all", "would",
        "there", "their", "what", "out", "about", "who", "get", "which", "when", "make",
        "can", "like", "time", "just", "him", "know", "take", "people", "into", "year",
        "your", "good", "some", "could", "them", "see", "other", "than", "then", "now",
        "look", "only", "come", "its", "over", "think", "also", "back", "after", "use",
        "two", "how", "our", "work", "first", "well", "way", "even", "new", "want",
        "because", "any", "these", "give", "day", "most", "yes", "no", "ok", "okay",
        "hello", "hey", "hi", "thanks", "thank", "please", "sorry", "sure", "great", "nice",
        "awesome", "cool", "perfect", "ready", "done", "going", "need", "help", "find", "check",
        "open", "close", "launch", "start", "stop", "send", "call", "text", "message", "email",
        "today", "tomorrow", "tonight", "yesterday", "morning", "evening", "week", "month",
        "home", "work", "school", "office", "phone", "screen", "system", "settings", "camera",
        "gallery", "photos", "music", "video", "browser", "search", "notes", "calendar", "clock",
        "alarm", "timer", "weather", "maps", "location", "wifi", "network", "battery", "signal",
        "update", "install", "download", "upload", "share", "save", "delete", "remove", "edit",
        "create", "build", "code", "file", "folder", "app", "apps", "launcher", "keyboard",
        "cyan", "white", "grey", "gray", "silver", "black", "dark", "light", "sound", "haptic",
        "where", "why", "here", "always", "never", "maybe", "really", "very", "much", "more",
        "many", "before", "around", "every", "still", "again", "right", "left", "down", "next",
        "last", "long", "little", "thing", "things", "place", "friend", "friends", "family",
        "love", "happy", "best", "better", "fast", "quick", "easy", "hard", "wait", "meet",
        "meeting", "schedule", "plan", "project", "idea", "question", "answer", "let", "keep",
        "put", "tell", "ask", "try", "feel", "seem", "leave", "play", "run", "move", "live",
        "believe", "bring", "happen", "write", "provide", "sit", "stand", "lose", "pay", "include",
        "continue", "set", "learn", "change", "lead", "understand", "watch", "follow", "speak",
        "read", "allow", "add", "spend", "grow", "walk", "win", "offer", "remember", "consider",
        "appear", "buy", "serve", "expect", "stay", "fall", "cut", "reach", "remain", "suggest",
        "raise", "pass", "sell", "require", "report", "decide", "pull", "afternoon", "soon",
        "later", "already", "almost", "enough", "everything", "everyone", "someone", "something",
        "nothing", "anything", "world", "life", "hand", "part", "child", "eye", "woman", "man",
        "case", "company", "group", "problem", "fact", "money", "point", "story", "night", "water",
        "room", "mother", "area", "book", "lot", "study", "job", "word", "business", "issue",
        "side", "kind", "head", "house", "service", "power", "hour", "game", "line", "end",
        "member", "law", "car", "city", "community", "name", "team", "minute", "kid", "body",
        "information", "parent", "face", "others", "level", "door", "health", "person", "art",
        "history", "party", "result", "reason", "research", "girl", "guy", "moment", "air",
        "teacher", "force", "education", "drive", "account", "login", "password", "connect",
        "connected", "offline", "online", "status", "active", "mode", "custom", "default",
        "crystal", "future", "futuristic", "cyber", "matrix", "control", "device", "android",
        "google", "sl8", "receive", "separate", "definitely", "friend", "calendar", "weather",
        "notification", "widget", "widgets", "wallpaper", "transparent", "glass", "floating",
        "typing", "swipe", "voice", "spell", "language", "layout", "country", "carrier", "island",
        "playing", "pause", "volume", "track", "audio", "stream", "display", "theme", "sharp",
        "i", "i'm", "i'll", "i've", "it's", "don't", "can't", "won't", "didn't", "you're",
        "we're", "they're", "that's", "what's", "let's", "doesn't", "isn't", "aren't", "wasn't"
    ).distinct()

    private val commonTypos: Map<String, String> = mapOf(
        "teh" to "the",
        "adn" to "and",
        "taht" to "that",
        "waht" to "what",
        "whta" to "what",
        "hte" to "the",
        "recieve" to "receive",
        "seperate" to "separate",
        "definately" to "definitely",
        "freind" to "friend",
        "becuase" to "because",
        "becasue" to "because",
        "tomorow" to "tomorrow",
        "tommorow" to "tomorrow",
        "keybord" to "keyboard",
        "keybaord" to "keyboard",
        "wether" to "weather",
        "weathr" to "weather",
        "helo" to "hello",
        "hllo" to "hello",
        "thansk" to "thanks",
        "thx" to "thanks",
        "pls" to "please",
        "plz" to "please",
        "messege" to "message",
        "mesage" to "message",
        "camra" to "camera",
        "setings" to "settings",
        "widgt" to "widget",
        "foldr" to "folder",
        "lancher" to "launcher",
        "notificaton" to "notification",
        "wallpapr" to "wallpaper",
        "im" to "I'm",
        "dont" to "don't",
        "cant" to "can't",
        "wont" to "won't",
        "didnt" to "didn't",
        "youre" to "you're",
        "thats" to "that's",
        "whats" to "what's",
        "lets" to "let's"
    )

    private val bigramFollowUps: Map<String, List<String>> = mapOf(
        "i" to listOf("am", "will", "have", "think"),
        "you" to listOf("are", "can", "have", "want"),
        "we" to listOf("are", "can", "will", "need"),
        "they" to listOf("are", "will", "have", "can"),
        "it" to listOf("is", "was", "will", "looks"),
        "this" to listOf("is", "looks", "works", "will"),
        "that" to listOf("is", "was", "looks", "sounds"),
        "how" to listOf("are", "is", "do", "about"),
        "what" to listOf("is", "are", "do", "time"),
        "where" to listOf("is", "are", "did", "can"),
        "thank" to listOf("you", "you!", "goodness"),
        "thanks" to listOf("for", "so", "again"),
        "good" to listOf("morning", "night", "idea", "job"),
        "see" to listOf("you", "if", "what", "how"),
        "on" to listOf("my", "the", "your", "time"),
        "in" to listOf("the", "a", "my", "this"),
        "to" to listOf("the", "be", "do", "see"),
        "for" to listOf("the", "you", "me", "sure"),
        "are" to listOf("you", "we", "they", "here"),
        "let's" to listOf("go", "check", "do", "meet"),
        "please" to listOf("check", "send", "let", "help"),
        "open" to listOf("the", "settings", "camera", "browser"),
        "hello" to listOf("there", "everyone", "world", "friend")
    )

    private val defaultStarters = listOf("I", "The", "Hello", "Please")

    private val dictionarySet: Set<String> = coreDictionary.toHashSet()
    private val indexedByFirstChar: Map<Char, List<String>> = coreDictionary.groupBy { it.first() }

    /**
     * Checks whether [word] is already known in the built-in or user's personal dictionary.
     */
    fun isKnownWord(word: String, customDictionary: Set<String> = emptySet()): Boolean {
        val lower = word.trim().lowercase(Locale.US)
        if (lower.isEmpty()) return false
        return dictionarySet.contains(lower) ||
            customDictionary.any { it.equals(lower, ignoreCase = true) }
    }

    /**
     * Extracts the active partial token immediately preceding the cursor.
     */
    fun extractCurrentWord(textBeforeCursor: String): String {
        if (textBeforeCursor.isEmpty()) return ""
        val sb = StringBuilder()
        for (i in textBeforeCursor.length - 1 downTo 0) {
            val c = textBeforeCursor[i]
            if (c.isLetterOrDigit() || c == '\'') {
                sb.append(c)
            } else {
                break
            }
        }
        return sb.reverse().toString()
    }

    /**
     * Returns an automatic spell-check correction when [word] is a clear typo or contraction
     * omission, or null if the word is already valid, saved in [customDictionary], or ambiguous.
     */
    fun autoCorrectWord(
        word: String,
        customDictionary: Set<String> = emptySet()
    ): String? {
        if (word.length < 2 || word.any { it.isDigit() }) return null
        val lower = word.lowercase(Locale.US)
        if (isKnownWord(lower, customDictionary)) return null

        val isAllUpper = word.length > 1 && word.all { !it.isLetter() || it.isUpperCase() }
        val isTitleCase = word.firstOrNull()?.isUpperCase() == true && !isAllUpper

        commonTypos[lower]?.let { direct ->
            return formatCasing(direct, isAllUpper, isTitleCase)
        }

        // Only auto-correct words >= 3 chars via single Damerau-Levenshtein transposition/edit
        if (lower.length < 3) return null
        val match = findSpellCheckMatches(lower, customDictionary = customDictionary, limit = 1)
            .firstOrNull() ?: return null
        return formatCasing(match, isAllUpper, isTitleCase)
    }

    /**
     * Generates structured suggestions including a verbatim confirm / add-to-dictionary chip
     * so users can always confirm their exact typed word or add custom terms to their dictionary.
     */
    fun suggestRich(
        textBeforeCursor: String,
        extraVocabulary: List<String> = emptyList(),
        customDictionary: Set<String> = emptySet(),
        spellCheckEnabled: Boolean = true,
        limit: Int = 3
    ): List<Sl8SuggestionItem> {
        val currentWord = extractCurrentWord(textBeforeCursor)
        if (currentWord.isEmpty()) {
            val previousWord = extractPreviousWord(textBeforeCursor).lowercase(Locale.US)
            val followUps = bigramFollowUps[previousWord]
            if (followUps != null) return followUps.take(limit).map { Sl8SuggestionItem(it) }
            if (extraVocabulary.isNotEmpty()) {
                return extraVocabulary.distinct().take(limit).map { Sl8SuggestionItem(it) }
            }
            return defaultStarters.take(limit).map { Sl8SuggestionItem(it) }
        }

        val queryLower = currentWord.lowercase(Locale.US)
        val isAllUpper = currentWord.length > 1 && currentWord.all { !it.isLetter() || it.isUpperCase() }
        val isTitleCase = currentWord.firstOrNull()?.isUpperCase() == true && !isAllUpper

        val ranked = ArrayList<Sl8SuggestionItem>(limit + 2)
        val seen = HashSet<String>(limit + 4)

        fun push(word: String, type: Sl8SuggestionType) {
            val key = word.lowercase(Locale.US)
            if (seen.add(key)) {
                ranked.add(
                    Sl8SuggestionItem(
                        word = word,
                        isSpellCorrection = type == Sl8SuggestionType.SPELL_CORRECTION,
                        type = type
                    )
                )
            }
        }

        // 0. Always give the user a direct verbatim Confirm or Confirm + Add-to-Dictionary chip
        val known = isKnownWord(currentWord, customDictionary)
        val canSaveToDictionary = !known && currentWord.length >= 2 && currentWord.any { it.isLetter() }
        push(
            word = currentWord,
            type = if (canSaveToDictionary) {
                Sl8SuggestionType.ADD_TO_DICTIONARY
            } else {
                Sl8SuggestionType.CONFIRM_TYPED
            }
        )

        // 1. Direct known typo / contraction spell check when spell check is enabled and not user-saved
        if (spellCheckEnabled && !known && ranked.size < limit) {
            commonTypos[queryLower]?.let { fix ->
                push(formatCasing(fix, isAllUpper, isTitleCase), Sl8SuggestionType.SPELL_CORRECTION)
            }
        }

        // 2. Personal Dictionary prefix matches (prioritized right after confirm/typo)
        if (customDictionary.isNotEmpty() && ranked.size < limit) {
            customDictionary
                .asSequence()
                .filter { it.startsWith(queryLower, ignoreCase = true) && !it.equals(currentWord, ignoreCase = true) }
                .sortedBy { it.length }
                .take(limit - ranked.size)
                .forEach { push(it, Sl8SuggestionType.PREDICTION) }
        }

        // 3. Dynamic context matches (e.g., installed apps)
        if (extraVocabulary.isNotEmpty() && ranked.size < limit) {
            extraVocabulary
                .asSequence()
                .filter { it.startsWith(queryLower, ignoreCase = true) }
                .sortedBy { it.length }
                .take(limit - ranked.size)
                .forEach { push(it, Sl8SuggestionType.PREDICTION) }

            if (ranked.size < limit) {
                extraVocabulary
                    .asSequence()
                    .filter { !it.startsWith(queryLower, ignoreCase = true) && it.contains(queryLower, ignoreCase = true) }
                    .sortedBy { it.length }
                    .take(limit - ranked.size)
                    .forEach { push(it, Sl8SuggestionType.PREDICTION) }
            }
        }

        // 4. Exact & prefix dictionary matches
        if (ranked.size < limit) {
            val bucket = indexedByFirstChar[queryLower[0]].orEmpty()
            for (word in bucket) {
                if (word == queryLower || word.startsWith(queryLower)) {
                    push(formatCasing(word, isAllUpper, isTitleCase), Sl8SuggestionType.PREDICTION)
                    if (ranked.size >= limit) break
                }
            }
        }

        // 5. Damerau-Levenshtein spell check (adjacent swaps, missing/extra/wrong letter)
        if (spellCheckEnabled && !known && queryLower.length >= 2 && ranked.size < limit) {
            val corrections = findSpellCheckMatches(
                queryLower = queryLower,
                customDictionary = customDictionary,
                limit = limit - ranked.size
            )
            corrections.forEach { word ->
                push(formatCasing(word, isAllUpper, isTitleCase), Sl8SuggestionType.SPELL_CORRECTION)
            }
        }

        return ranked.take(limit)
    }

    /**
     * Plain word list convenience wrapper.
     */
    fun suggest(
        textBeforeCursor: String,
        extraVocabulary: List<String> = emptyList(),
        customDictionary: Set<String> = emptySet(),
        spellCheckEnabled: Boolean = true,
        limit: Int = 3
    ): List<String> {
        return suggestRich(
            textBeforeCursor = textBeforeCursor,
            extraVocabulary = extraVocabulary,
            customDictionary = customDictionary,
            spellCheckEnabled = spellCheckEnabled,
            limit = limit
        ).map { it.word }
    }

    private fun findSpellCheckMatches(
        queryLower: String,
        customDictionary: Set<String> = emptySet(),
        limit: Int
    ): List<String> {
        val candidates = ArrayList<Pair<String, Int>>()
        for (word in customDictionary) {
            val lower = word.lowercase(Locale.US)
            val lenDiff = kotlin.math.abs(lower.length - queryLower.length)
            if (lenDiff > 1) continue
            val score = damerauOneEditScore(queryLower, lower)
            if (score <= 2) {
                val firstCharPenalty = if (lower.firstOrNull() == queryLower.firstOrNull()) 0 else 1
                candidates.add(word to (score * 2 + firstCharPenalty))
            }
        }
        for (word in coreDictionary) {
            val lenDiff = kotlin.math.abs(word.length - queryLower.length)
            if (lenDiff > 1) continue
            val score = damerauOneEditScore(queryLower, word)
            if (score <= 2) {
                // Prefer matching first letter and transposition fixes
                val firstCharPenalty = if (word.firstOrNull() == queryLower.firstOrNull()) 0 else 1
                candidates.add(word to (score * 2 + firstCharPenalty))
            }
        }
        return candidates
            .sortedBy { it.second }
            .map { it.first }
            .distinctBy { it.lowercase(Locale.US) }
            .take(limit)
    }

    /**
     * Returns 0 for exact match, 1 for adjacent transposition (e.g. "teh" -> "the"),
     * 2 for single insertion/deletion/substitution, or Int.MAX_VALUE otherwise.
     */
    private fun damerauOneEditScore(a: String, b: String): Int {
        if (a == b) return 0
        val lenDiff = kotlin.math.abs(a.length - b.length)
        if (lenDiff > 1) return Int.MAX_VALUE

        // Check single adjacent transposition first (most common fast-typing typo)
        if (a.length == b.length) {
            var diffIdx = -1
            for (i in a.indices) {
                if (a[i] != b[i]) {
                    diffIdx = i
                    break
                }
            }
            if (diffIdx >= 0 && diffIdx + 1 < a.length &&
                a[diffIdx] == b[diffIdx + 1] && a[diffIdx + 1] == b[diffIdx]
            ) {
                var restEqual = true
                for (k in diffIdx + 2 until a.length) {
                    if (a[k] != b[k]) {
                        restEqual = false
                        break
                    }
                }
                if (restEqual) return 1
            }
        }

        // Standard 1-edit check (insert/delete/substitute)
        var i = 0
        var j = 0
        var edits = 0
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) {
                i++
                j++
            } else {
                edits++
                if (edits > 1) return Int.MAX_VALUE
                when {
                    a.length > b.length -> i++
                    b.length > a.length -> j++
                    else -> {
                        i++
                        j++
                    }
                }
            }
        }
        if (i < a.length || j < b.length) edits++
        return if (edits <= 1) 2 else Int.MAX_VALUE
    }

    private fun extractPreviousWord(textBeforeCursor: String): String {
        val trimmed = textBeforeCursor.trimEnd()
        if (trimmed.isEmpty()) return ""
        return extractCurrentWord(trimmed)
    }

    private fun formatCasing(word: String, isAllUpper: Boolean, isTitleCase: Boolean): String {
        return when {
            word == "i" || word.startsWith("i'") -> word.replaceFirstChar { it.uppercase(Locale.US) }
            isAllUpper -> word.uppercase(Locale.US)
            isTitleCase -> word.replaceFirstChar { it.uppercase(Locale.US) }
            else -> word
        }
    }

    private val defaultQwertyCenters: Map<Char, Pair<Float, Float>> = buildMap {
        "qwertyuiop".forEachIndexed { idx, c -> put(c, ((idx + 0.5f) / 10f) to 0.16f) }
        "asdfghjkl".forEachIndexed { idx, c -> put(c, ((idx + 1.0f) / 10f) to 0.50f) }
        "zxcvbnm".forEachIndexed { idx, c -> put(c, ((idx + 1.85f) / 10f) to 0.84f) }
    }

    /**
     * Computes how many characters precede the cursor for word-by-word backspace deletion.
     */
    fun computeWordDeleteCount(textBeforeCursor: String): Int {
        if (textBeforeCursor.isEmpty()) return 0
        var idx = textBeforeCursor.length
        while (idx > 0 && textBeforeCursor[idx - 1].isWhitespace()) {
            idx--
        }
        while (idx > 0 && !textBeforeCursor[idx - 1].isWhitespace()) {
            idx--
        }
        return (textBeforeCursor.length - idx).coerceAtLeast(1)
    }

    /**
     * Decodes a continuous swipe gesture using visited keys and normalized path coordinates
     * against [extraVocabulary] and [coreDictionary], returning up to [limit] ranked matches.
     */
    fun decodeSwipePath(
        visitedKeys: List<Char>,
        normalizedPoints: List<Pair<Float, Float>>,
        keyCenters: Map<Char, Pair<Float, Float>> = defaultQwertyCenters,
        extraVocabulary: List<String> = emptyList(),
        limit: Int = 3
    ): List<String> {
        val collapsed = mutableListOf<Char>()
        for (raw in visitedKeys) {
            val c = raw.lowercaseChar()
            if (collapsed.lastOrNull() != c) {
                collapsed.add(c)
            }
        }
        if (collapsed.isEmpty()) return emptyList()
        if (collapsed.size == 1) return listOf(collapsed.first().toString())

        val centers = keyCenters.ifEmpty { defaultQwertyCenters }
        val startPoint = normalizedPoints.firstOrNull() ?: centers[collapsed.first()] ?: (0.5f to 0.5f)
        val endPoint = normalizedPoints.lastOrNull() ?: centers[collapsed.last()] ?: (0.5f to 0.5f)
        val startChar = collapsed.first()
        val endChar = collapsed.last()

        val sampledPath: List<Pair<Float, Float>> = if (normalizedPoints.size <= 24) {
            normalizedPoints
        } else {
            val step = (normalizedPoints.size - 1) / 23f
            (0..23).map { k -> normalizedPoints[(k * step).toInt().coerceIn(normalizedPoints.indices)] }
        }

        val candidates = LinkedHashSet<String>(coreDictionary.size + extraVocabulary.size)
        extraVocabulary.forEach { raw ->
            val clean = raw.trim().lowercase(Locale.US)
            if (clean.length >= 2 && clean.all { it.isLetter() }) candidates.add(clean)
        }
        coreDictionary.forEach { word ->
            if (word.length >= 2 && word.all { it.isLetter() }) candidates.add(word)
        }

        val scored = ArrayList<Pair<String, Float>>()
        for (word in candidates) {
            val firstCenter = centers[word.first()] ?: continue
            val lastCenter = centers[word.last()] ?: continue
            val startDist = dist(firstCenter, startPoint)
            val endDist = dist(lastCenter, endPoint)
            if (startDist > 0.28f || endDist > 0.28f) continue

            var pathCursor = 0
            var totalPenalty = startDist * 1.4f + endDist * 1.4f
            if (word.first() != startChar) totalPenalty += 0.14f
            if (word.last() != endChar) totalPenalty += 0.14f

            if (sampledPath.isNotEmpty()) {
                for (ch in word) {
                    val keyPos = centers[ch] ?: continue
                    var bestD = Float.MAX_VALUE
                    var bestIdx = pathCursor
                    val searchStart = (pathCursor - 1).coerceAtLeast(0)
                    for (pIdx in searchStart until sampledPath.size) {
                        val d = dist(keyPos, sampledPath[pIdx])
                        if (d < bestD) {
                            bestD = d
                            bestIdx = pIdx
                        }
                    }
                    totalPenalty += bestD
                    pathCursor = bestIdx
                }
            } else {
                var vIdx = 0
                for (ch in word) {
                    var found = false
                    for (k in vIdx until collapsed.size) {
                        if (collapsed[k] == ch) {
                            vIdx = k
                            found = true
                            break
                        }
                    }
                    if (!found) totalPenalty += 0.22f
                }
            }

            totalPenalty += kotlin.math.abs(word.length - collapsed.size) * 0.03f
            if (extraVocabulary.any { it.equals(word, ignoreCase = true) }) {
                totalPenalty -= 0.08f
            }
            scored.add(word to (totalPenalty / word.length.coerceAtLeast(1)))
        }

        val results = scored.sortedBy { it.second }.map { it.first }.distinct().take(limit).toMutableList()
        if (results.isEmpty()) {
            results.add(collapsed.joinToString(""))
        }
        return results
    }

    private fun dist(a: Pair<Float, Float>, b: Pair<Float, Float>): Float {
        val dx = a.first - b.first
        val dy = a.second - b.second
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}
