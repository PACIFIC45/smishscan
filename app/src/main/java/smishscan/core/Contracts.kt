package smishscan.core

// CONTRACT FILE. Do not change without telling the other two members.

/** The input alphabet (Sigma). Adding a symbol means rebuilding the DFA. */
enum class Sym {
    CLAIM, YOUR, PRIZE, REWARD, WIN, A, FREE, URGENT, ACT, NOW,
    ACCOUNT, BLOCKED, LOCKED, SUSPENDED,
    HTTP, HTTPS, BITLY, TCO, HOST, XYZ, TOP, OTHER
}

/** One step of a pattern: any symbol in [symbols]; if [repeats], the step may occur zero or more times. */
data class Step(val symbols: Set<Sym>, val repeats: Boolean = false)

/** A rule has one or more alternative patterns (R3 has two: "urgent" and "act now"). */
data class Rule(val id: String, val patterns: List<List<Step>>)

/**
 * The finished DFA. table[state][symbol.ordinal] = next state.
 * accepting maps an accepting state to its rule id, e.g. 3 -> "R1".
 */
class Dfa(
    val table: Array<IntArray>,
    val start: Int,
    val accepting: Map<Int, String>
) {
    /** Reads symbols once, left to right. Returns the rule id of the first accepting state reached, or null. */
    fun scan(symbols: List<Sym>): String? {
        var state = start
        for (s in symbols) {
            state = table[state][s.ordinal]
            accepting[state]?.let { return it }
        }
        return null
    }
}
