package com.phoesai.projectwaifu.core.learn.memory

/**
 * Lightweight Burmese (`my-MM`) and English preference/biography extractor for Master's profile.
 *
 * Detects explicit statements such as:
 * - "ငါ ငါးဟင်းမကြိုက်ဘူး" -> preference: "Master ငါးဟင်းမကြိုက်ဘူး"
 * - "ငါ ကော်ဖီကြိုက်တယ်" -> preference: "Master ကော်ဖီကြိုက်တယ်"
 * - "ငါ့နာမည် က ..." / "ငါ ရန်ကုန်မှာ နေတယ်" -> fact
 * - "နောက်ဆို မြန်မာလိုပဲ ပြော" -> procedure
 *
 * Runs locally with zero network calls and writes directly into the encrypted [MemoryStore].
 */
object BurmeseBiographyExtractor {

    private val NEGATIVE_PREFERENCE_PATTERNS = listOf(
        Regex("""(?:ငါ|ကျွန်တော်|ကျွန်မ|ကိုယ်|Master)\s+([^\n။!?]{1,40}?)\s*(မကြိုက်ဘူး|မကြိုက်ပါ|မစားဘူး|မသောက်ဘူး|မလိုချင်ဘူး)"""),
        Regex("""(?i)\bi\s+(?:don'?t\s+like|hate|dislike)\s+([^.!?\n]{1,40})"""),
    )

    private val POSITIVE_PREFERENCE_PATTERNS = listOf(
        Regex("""(?:ငါ|ကျွန်တော်|ကျွန်မ|ကိုယ်|Master)\s+([^\n။!?]{1,40}?)\s*(ကြိုက်တယ်|အရမ်းကြိုက်တယ်|နှစ်သက်တယ်|ကြိုက်နှစ်သက်တယ်)"""),
        Regex("""(?i)\bi\s+(?:really\s+)?(?:like|love|prefer)\s+([^.!?\n]{1,40})"""),
    )

    private val FACT_PATTERNS = listOf(
        Regex("""(?:ငါ့နာမည်|ကျွန်တော့်နာမည်|ကျွန်မနာမည်)\s*(?:က|သည်)?\s*([^\n။!?]{1,30})"""),
        Regex("""(?:ငါ|ကျွန်တော်|ကျွန်မ|ကိုယ်)\s+([^\n။!?]{1,40}?)\s*(မှာနေတယ်|မှာ\s*နေတယ်|လုပ်တယ်|အလုပ်လုပ်တယ်)"""),
    )

    private val PROCEDURE_PATTERNS = listOf(
        Regex("""(?:နောက်ဆို|အမြဲ|ဒီလိုပဲ|နောက်ပိုင်း)\s*([^\n။!?]{2,60}?(?:ပြောပါ|ပြော|လုပ်ပါ|လုပ်|ဖြေပါ|ဖြေ))"""),
    )

    data class ExtractedEntry(
        val kind: MemoryKind,
        val content: String,
        val keywords: List<String>,
        val quote: String,
    )

    /** Pure extraction helper for unit tests and chat ingestion. */
    fun extractEntries(utterance: String): List<ExtractedEntry> {
        val trimmed = utterance.trim()
        if (trimmed.isEmpty()) return emptyList()
        val results = mutableListOf<ExtractedEntry>()

        for (regex in NEGATIVE_PREFERENCE_PATTERNS) {
            regex.findAll(trimmed).forEach { m ->
                val topic = m.groupValues[1].trim()
                val verb = m.groupValues.getOrNull(2)?.trim().orEmpty()
                if (topic.isNotEmpty()) {
                    val content = if (verb.isNotEmpty()) {
                        "Master $topic $verb"
                    } else {
                        "Master dislikes $topic"
                    }
                    results += ExtractedEntry(
                        kind = MemoryKind.preference,
                        content = content,
                        keywords = buildKeywords(topic, "preference", "dislike"),
                        quote = m.value.trim(),
                    )
                }
            }
        }

        for (regex in POSITIVE_PREFERENCE_PATTERNS) {
            regex.findAll(trimmed).forEach { m ->
                val topic = m.groupValues[1].trim()
                val verb = m.groupValues.getOrNull(2)?.trim().orEmpty()
                if (topic.isNotEmpty()) {
                    val content = if (verb.isNotEmpty()) {
                        "Master $topic $verb"
                    } else {
                        "Master likes $topic"
                    }
                    results += ExtractedEntry(
                        kind = MemoryKind.preference,
                        content = content,
                        keywords = buildKeywords(topic, "preference", "like"),
                        quote = m.value.trim(),
                    )
                }
            }
        }

        for (regex in FACT_PATTERNS) {
            regex.findAll(trimmed).forEach { m ->
                val detail = m.groupValues[1].trim()
                if (detail.isNotEmpty()) {
                    results += ExtractedEntry(
                        kind = MemoryKind.fact,
                        content = "Master: ${m.value.trim()}",
                        keywords = buildKeywords(detail, "biography", "fact"),
                        quote = m.value.trim(),
                    )
                }
            }
        }

        for (regex in PROCEDURE_PATTERNS) {
            regex.findAll(trimmed).forEach { m ->
                val rule = m.groupValues[1].trim()
                if (rule.isNotEmpty()) {
                    results += ExtractedEntry(
                        kind = MemoryKind.procedure,
                        content = rule,
                        keywords = buildKeywords(rule, "procedure", "rule"),
                        quote = m.value.trim(),
                    )
                }
            }
        }

        return results.distinctBy { it.content }
    }

    /**
     * Extracts biography/preference items from [utterance] and persists any non-duplicate
     * entries into [store] using [source].
     */
    fun recordToStore(
        utterance: String,
        store: MemoryStore,
        source: (quote: String) -> MemorySource,
    ): List<Change> {
        val entries = extractEntries(utterance)
        if (entries.isEmpty()) return emptyList()
        val existing = store.items.value.map { it.content.lowercase() }.toSet()
        return entries.mapNotNull { entry ->
            if (entry.content.lowercase() in existing) return@mapNotNull null
            store.add(
                kind = entry.kind,
                content = entry.content,
                keywords = entry.keywords,
                source = source(entry.quote),
                userAsked = true,
            ).getOrNull()
        }
    }

    private fun buildKeywords(topic: String, vararg tags: String): List<String> {
        val tokens = topic.split(Regex("""[\s,၊။]+"""))
            .map { it.trim() }
            .filter { it.length >= 2 }
        return (tokens + tags).distinct().take(8)
    }
}
