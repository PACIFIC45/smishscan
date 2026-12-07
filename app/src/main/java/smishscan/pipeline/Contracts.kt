package smishscan.pipeline

// CONTRACT FILE. Do not change without telling the other two members.

enum class Source { TEXT, LINK }

/** An SMS split into its words/text and its links. */
data class ParsedSms(val text: String, val links: List<String>)

/** One rule hit: which rule, and whether it came from the text or a link. */
data class Match(val ruleId: String, val source: Source)

data class Verdict(val smishing: Boolean, val matches: List<Match>)
