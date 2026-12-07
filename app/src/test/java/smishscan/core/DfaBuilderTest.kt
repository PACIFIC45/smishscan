package smishscan.core

import smishscan.core.Sym.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Extra tests for DfaBuilder: the proposal's worked examples and the safety checks. */
class DfaBuilderTest {

    private val full = DfaBuilder.build(Rules.ALL)

    @Test fun r4OnlyMatchesTheProposalTable() {
        // Proposal example: states A=0, B=1, C=2 over account / blocked / locked / other.
        val r4 = Rules.ALL.first { it.id == "R4" }
        val d = DfaBuilder.build(listOf(r4))
        assertEquals(3, d.table.size)
        assertEquals(1, d.table[0][ACCOUNT.ordinal]); assertEquals(0, d.table[0][BLOCKED.ordinal])
        assertEquals(0, d.table[0][OTHER.ordinal])
        assertEquals(1, d.table[1][ACCOUNT.ordinal]); assertEquals(2, d.table[1][BLOCKED.ordinal])
        assertEquals(2, d.table[1][LOCKED.ordinal]);  assertEquals(0, d.table[1][OTHER.ordinal])
        assertEquals(mapOf(2 to "R4"), d.accepting)
    }

    @Test fun acceptingStatesMatchTheProposal() =
        // R1 q3, R2 q6, R3 q8, R4 q10. (R5 and R6 are q12 and q14 here; the proposal's Figure 2 has q13 and q12 swapped.)
        assertEquals(mapOf(3 to "R1", 6 to "R2", 8 to "R3", 10 to "R4", 12 to "R5", 14 to "R6"), full.accepting)

    @Test fun claimInsideAPartialMatchRestartsAtQ1() =
        assertEquals(1, full.table[2][CLAIM.ordinal])          // proposal: reading claim in q2 leads to q1

    @Test fun acceptingStatesAreAbsorbing() =
        full.accepting.keys.forEach { s -> assertTrue(full.table[s].all { it == s }) }

    @Test fun allTransitionsPointToRealStates() =
        full.table.forEach { row -> assertTrue(row.all { it in full.table.indices }) }

    @Test fun conflictingRulesAreRejected() {
        val a = Rule("RA", listOf(listOf(Step(setOf(CLAIM)), Step(setOf(YOUR)))))
        val b = Rule("RB", listOf(listOf(Step(setOf(CLAIM))))) // ends where RA continues
        assertTrue(runCatching { DfaBuilder.build(listOf(a, b)) }.isFailure)
    }

    @Test fun unsoundRestartIsRejected() {
        // "claim" starts R1 but also appears inside this pattern
        val bad = Rule("RX", listOf(listOf(Step(setOf(WIN)), Step(setOf(CLAIM)))))
        assertTrue(runCatching { DfaBuilder.build(listOf(Rules.ALL.first(), bad)) }.isFailure)
    }
}
