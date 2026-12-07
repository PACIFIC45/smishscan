package smishscan.core

import smishscan.core.Sym.*

/** R1 to R6 from the proposal, written as data. */
object Rules {
    private fun s(vararg x: Sym, repeats: Boolean = false) = Step(x.toSet(), repeats)

    val ALL: List<Rule> = listOf(
        Rule("R1", listOf(listOf(s(CLAIM), s(YOUR), s(PRIZE, REWARD)))),
        Rule("R2", listOf(listOf(s(WIN), s(A), s(FREE)))),
        // "act now" is listed first so the state numbers match Figure 2 (q7 = act, q8 = R3 accepting).
        Rule("R3", listOf(listOf(s(ACT), s(NOW)), listOf(s(URGENT)))),
        Rule("R4", listOf(listOf(s(ACCOUNT), s(BLOCKED, LOCKED, SUSPENDED)))),
        Rule("R5", listOf(listOf(s(HTTP, HTTPS), s(BITLY, TCO)))),
        Rule("R6", listOf(listOf(s(HTTP, HTTPS), s(HOST, repeats = true), s(XYZ, TOP))))
    )
}
