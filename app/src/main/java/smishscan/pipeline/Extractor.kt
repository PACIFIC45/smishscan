package smishscan.pipeline

/**
 * PERSON B. Splits an SMS into text and links using plain string operations
 * (split, startsWith, substringBefore). No regex.
 * See "input preparation rules" in the proposal.
 */
object Extractor {
    fun extract(sms: String): ParsedSms {
        TODO("Person B: lowercase, split on whitespace, detect links, remove links from text")
    }
}
