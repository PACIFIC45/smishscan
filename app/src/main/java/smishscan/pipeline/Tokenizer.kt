package smishscan.pipeline

import smishscan.core.Sym

/** PERSON B. Converts text and links into DFA input symbols. */
object Tokenizer {

    /**
     * Word-class table: English and Filipino/Taglish words map to the SAME symbol,
     * so the DFA itself stays English-only (new symbols would change the DFA).
     * Known limitation: Filipino word order differs from English ("ang account mo ay na-block"),
     * and the DFA needs the symbols side by side, so some Filipino sentences are missed.
     * To extend: just add a "word" to Sym line below; keys must be lowercase.
     */
    val WORDS: Map<String, Sym> = mapOf(
        // R1: claim your prize/reward
        "claim" to Sym.CLAIM, "i-claim" to Sym.CLAIM, "kunin" to Sym.CLAIM,
        "your" to Sym.YOUR, "iyong" to Sym.YOUR, "inyong" to Sym.YOUR, "yong" to Sym.YOUR,
        "prize" to Sym.PRIZE, "premyo" to Sym.PRIZE,
        "reward" to Sym.REWARD, "gantimpala" to Sym.REWARD,
        // R2: win a free
        "win" to Sym.WIN, "manalo" to Sym.WIN, "nanalo" to Sym.WIN,
        "a" to Sym.A,
        "free" to Sym.FREE, "libre" to Sym.FREE,
        // R3: urgent / act now
        "urgent" to Sym.URGENT, "madalian" to Sym.URGENT, "agarang" to Sym.URGENT,
        "act" to Sym.ACT, "kumilos" to Sym.ACT,
        "now" to Sym.NOW, "ngayon" to Sym.NOW,
        // R4: account blocked/locked/suspended
        "account" to Sym.ACCOUNT,
        "blocked" to Sym.BLOCKED, "na-block" to Sym.BLOCKED, "hinarang" to Sym.BLOCKED,
        "locked" to Sym.LOCKED, "na-lock" to Sym.LOCKED,
        "suspended" to Sym.SUSPENDED, "na-suspend" to Sym.SUSPENDED
    )

    /** Lowercase, punctuation -> spaces (hyphens stay for "i-claim"), split, map; unknown -> OTHER. */
    fun textToSymbols(text: String): List<Sym> {
        val cleaned = text.lowercase()
            .map { if (it.isLetterOrDigit() || it == '-') it else ' ' }
            .joinToString("")
        return cleaned.split(' ')
            .filter { it.isNotEmpty() }
            .map { word ->
                // Strip stray edge hyphens ("--claim"), but a lone "-" stays a word (OTHER)
                // so it still breaks adjacency instead of vanishing.
                WORDS[word.trim('-')] ?: Sym.OTHER
            }
    }

    /**
     * Works on a full URL, a scheme-less link, or the Extractor's scheme+host form.
     * Scheme first, then bit.ly/ or t.co/ if the host is exactly that, otherwise one HOST
     * per label, with the last label turned into XYZ or TOP.
     */
    fun linkToSymbols(link: String): List<Sym> {
        val lower = link.lowercase()
        val scheme = if (lower.startsWith("https://")) Sym.HTTPS else Sym.HTTP
        val host = Extractor.hostOf(lower)

        if (host == "bit.ly") return listOf(scheme, Sym.BITLY)
        if (host == "t.co") return listOf(scheme, Sym.TCO)

        val parts = host.split('.').filter { it.isNotEmpty() }
        val symbols = ArrayList<Sym>()
        symbols.add(scheme)
        parts.forEachIndexed { i, part ->
            // Assumption: a lone label "xyz" (no dot) is just a host name, not the extension.
            val isLast = i == parts.lastIndex && parts.size > 1
            symbols.add(
                when {
                    isLast && part == "xyz" -> Sym.XYZ
                    isLast && part == "top" -> Sym.TOP
                    else -> Sym.HOST
                }
            )
        }
        return symbols
    }
}
