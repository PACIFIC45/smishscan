package smishscan.pipeline

/**
 * PERSON B. Splits an SMS into text and links using plain string operations.
 * No regex anywhere (proposal rule).
 */
object Extractor {

    // Punctuation trimmed from both ends of a word before the link check,
    // so "http://x.xyz." and "(www.x.top)" still count as links.
    private const val EDGE_PUNCTUATION = "()[]\"',.;:!?"

    fun extract(sms: String): ParsedSms {
        // Turn tabs/newlines into plain spaces first, then split on ' ' only.
        val flat = sms.lowercase().map { if (it.isWhitespace()) ' ' else it }.joinToString("")
        val words = flat.split(' ').filter { it.isNotEmpty() }

        val textWords = ArrayList<String>()
        val links = ArrayList<String>()

        for (word in words) {
            val core = word.trim { it in EDGE_PUNCTUATION }
            if (isLink(core)) links.add(normalize(core)) else textWords.add(word)
        }
        return ParsedSms(textWords.joinToString(" "), links)
    }

    /** A word is a link by its scheme/prefix, or by its host (bit.ly, t.co, *.xyz, *.top). */
    private fun isLink(core: String): Boolean {
        if (core.startsWith("http://") || core.startsWith("https://") || core.startsWith("www.")) return true
        val host = hostOf(core)
        return host == "bit.ly" || host == "t.co" || hasExtension(host, ".xyz") || hasExtension(host, ".top")
    }

    // Needs at least one label before the extension, so a bare ".xyz" is not a link.
    private fun hasExtension(host: String, ext: String) = host.endsWith(ext) && host.length > ext.length

    /** Keep only scheme + host: "https://a.xyz.com/login" -> "https://a.xyz.com". Default scheme is http://. */
    private fun normalize(core: String): String {
        val scheme = if (core.startsWith("https://")) "https://" else "http://"
        return scheme + hostOf(core)
    }

    /**
     * Host of a link: drop the scheme, then everything from the first / ? or #,
     * then any user-info before '@' (a common trick: "http://bank.com@evil.xyz") and the :port.
     * Shared with Tokenizer.linkToSymbols so both agree on what the host is.
     */
    internal fun hostOf(link: String): String {
        val lower = link.lowercase()
        val noScheme = when {
            lower.startsWith("https://") -> lower.substring("https://".length)
            lower.startsWith("http://") -> lower.substring("http://".length)
            else -> lower
        }
        val cut = noScheme.indexOfAny(charArrayOf('/', '?', '#'))
        val authority = if (cut >= 0) noScheme.substring(0, cut) else noScheme
        return authority.substringAfterLast('@').substringBefore(':')
    }
}
