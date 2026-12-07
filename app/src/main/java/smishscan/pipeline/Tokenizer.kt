package smishscan.pipeline

import smishscan.core.Sym

/** PERSON B. Converts text and links into DFA input symbols. */
object Tokenizer {

    /** Word-class table: English and Filipino/Taglish words mapped to the same symbol. */
    val WORDS: Map<String, Sym> = mapOf(
        "claim" to Sym.CLAIM, "i-claim" to Sym.CLAIM,
        "your" to Sym.YOUR, "iyong" to Sym.YOUR,
        "prize" to Sym.PRIZE, "premyo" to Sym.PRIZE,
        "reward" to Sym.REWARD, "gantimpala" to Sym.REWARD
        // TODO: add the rest (win, a, free, urgent, act, now, account, blocked, locked, suspended)
    )

    fun textToSymbols(text: String): List<Sym> {
        TODO("Person B: replace punctuation with spaces, split, map via WORDS, unknown -> OTHER")
    }

    fun linkToSymbols(link: String): List<Sym> {
        TODO("Person B: scheme, bit.ly/ and t.co/, host segments, .xyz/.top; drop path/query/port")
    }
}
