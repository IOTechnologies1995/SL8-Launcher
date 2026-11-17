package com.example.ui.components

import java.util.Locale

/**
 * Offline low-latency word prediction and typo correction engine for SL8 Keyboard.
 * Supports prefix completion, fuzzy 1-edit matching, contextual bigrams, and dynamic vocabulary
 * (such as installed app names when searching in the drawer).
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
        "lock", "unlock", "cyan", "silver", "black", "dark", "light", "sound", "haptic",
        "where", "why", "who", "what", "when", "here", "always", "never", "maybe", "really",
        "very", "much", "more", "many", "before", "around", "every", "still", "again", "right",
        "left", "down", "next", "last", "long", "little", "thing", "things", "place", "friend",
        "friends", "family", "love", "happy", "best", "better", "fast", "quick", "easy", "hard",
        "wait", "meet", "meeting", "schedule", "plan", "project", "idea", "question", "answer",
        "let", "keep", "put", "tell", "ask", "try", "feel", "seem", "leave", "play",
        "run", "move", "live", "believe", "bring", "happen", "write", "provide", "sit", "stand",
        "lose", "pay", "include", "continue", "set", "learn", "change", "lead", "understand",
        "watch", "follow", "create", "speak", "read", "allow", "add", "spend", "grow", "walk",
        "win", "offer", "remember", "consider", "appear", "buy", "serve", "expect", "stay",
        "fall", "cut", "reach", "remain", "suggest", "raise", "pass", "sell", "require",
        "report", "decide", "pull", "morning", "afternoon", "soon", "later", "already", "almost",
        "enough", "everything", "everyone", "someone", "something", "nothing", "anything",
        "world", "life", "hand", "part", "child", "eye", "woman", "man", "case", "week",
        "company", "group", "problem", "fact", "money", "point", "story", "night", "water",
        "room", "mother", "area", "book", "lot", "study", "job", "word", "business", "issue",
        "side", "kind", "head", "house", "service", "power", "hour", "game", "line", "end",
        "member", "law", "car", "city", "community", "name", "team", "minute", "kid", "body",
        "information", "back", "parent", "face", "others", "level", "door", "health", "person",
        "art", "history", "party", "result", "reason", "research", "girl", "guy", "moment",
        "air", "teacher", "force", "education", "drive", "account", "login", "password",
        "connect", "connected", "offline", "online", "status", "active", "mode", "custom",
        "default", "crystal", "future", "futuristic", "cyber", "matrix", "control", "device",
        "android", "google", "sl8", "i", "i'm", "i'll", "i've", "it's", "don't", "can't",
        "won't", "didn't", "you're", "we're", "they're", "that's", "what's", "let's"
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

    private val indexedByFirstChar: Map<Char, List<String>> = coreDictionary.groupBy { it.first() }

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
     * Generates up to [limit] suggested words for [textBeforeCursor], prioritizing [extraVocabulary]
     * matches (such as installed app names) alongside English dictionary completions and bigrams.
     */
    fun suggest(
        textBeforeCursor: String,
        extraVocabulary: List<String> = emptyList(),
        limit: Int = 3
    ): List<String> {
        val currentWord = extractCurrentWord(textBeforeCursor)
        if (currentWord.isEmpty()) {
            val previousWord = extractPreviousWord(textBeforeCursor).lowercase(Locale.US)
            val followUps = bigramFollowUps[previousWord]
            if (followUps != null) return followUps.take(limit)
            if (extraVocabulary.isNotEmpty()) {
                return extraVocabulary.distinct().take(limit)
            }
            return defaultStarters.take(limit)
        }

        val queryLower = currentWord.lowercase(Locale.US)
        val isAllUpper = currentWord.length > 1 && currentWord.all { !it.isLetter() || it.isUpperCase() }
        val isTitleCase = currentWord.firstOrNull()?.isUpperCase() == true && !isAllUpper

        val ranked = LinkedHashSet<String>(limit + 2)

        // 1. Dynamic context matches first (e.g. installed apps while filtering drawer)
        if (extraVocabulary.isNotEmpty()) {
            extraVocabulary
                .asSequence()
                .filter { it.startsWith(queryLower, ignoreCase = true) }
                .sortedBy { it.length }
                .take(limit)
                .forEach { ranked.add(it) }

            if (ranked.size < limit) {
                extraVocabulary
                    .asSequence()
                    .filter { !it.startsWith(queryLower, ignoreCase = true) && it.contains(queryLower, ignoreCase = true) }
                    .sortedBy { it.length }
                    .take(limit - ranked.size)
                    .forEach { ranked.add(it) }
            }
        }

        // 2. Pre-indexed dictionary exact & prefix matches (O(1) bucket lookup)
        if (ranked.size < limit) {
            val bucket = indexedByFirstChar[queryLower[0]].orEmpty()
            for (word in bucket) {
                if (word == queryLower || word.startsWith(queryLower)) {
                    ranked.add(formatCasing(word, isAllUpper, isTitleCase))
                    if (ranked.size >= limit) break
                }
            }
        }

        // 3. Typo-tolerant 1-edit fallback when query has >= 2 chars and prefix hits are sparse
        if (queryLower.length >= 2 && ranked.size < limit) {
            for (word in coreDictionary) {
                if (kotlin.math.abs(word.length - queryLower.length) <= 1 && isOneEditAway(queryLower, word)) {
                    ranked.add(formatCasing(word, isAllUpper, isTitleCase))
                    if (ranked.size >= limit) break
                }
            }
        }

        return ranked.take(limit)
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

    private fun isOneEditAway(a: String, b: String): Boolean {
        if (a == b) return true
        val lenDiff = kotlin.math.abs(a.length - b.length)
        if (lenDiff > 1) return false

        var i = 0
        var j = 0
        var edits = 0
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) {
                i++
                j++
            } else {
                edits++
                if (edits > 1) return false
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
        return edits <= 1
    }

    private val defaultQwertyCenters: Map<Char, Pair<Float, Float>> = buildMap {
        "qwertyuiop".forEachIndexed { idx, c -> put(c, ((idx + 0.5f) / 10f) to 0.16f) }
        "asdfghjkl".forEachIndexed { idx, c -> put(c, ((idx + 1.0f) / 10f) to 0.50f) }
        "zxcvbnm".forEachIndexed { idx, c -> put(c, ((idx + 1.85f) / 10f) to 0.84f) }
    }

    /**
     * Computes how many characters precede the cursor for word-by-word backspace deletion
     * (skips trailing whitespace then deletes the contiguous word/symbol run).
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
     * Decodes a continuous QWERTY swipe gesture using visited keys and normalized path coordinates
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

            // Monotonic path alignment along the sampled swipe trajectory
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
                // Sequence fallback when no dense points are passed (e.g. fast synthetic gesture)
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

            // Penalize large word-length mismatch relative to collapsed key turns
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
