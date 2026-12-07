package smishscan.core

import smishscan.core.Sym.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** PERSON A. These fail until DfaBuilder is implemented. Make them pass. */
class DfaTest {
    private lateinit var dfa: Dfa

    @Before fun setUp() { dfa = DfaBuilder.build(Rules.ALL) }

    @Test fun hasFifteenStates() = assertEquals(15, dfa.table.size)
    @Test fun everyStateHasOneTransitionPerSymbol() =
        dfa.table.forEach { assertEquals(Sym.values().size, it.size) }

    @Test fun r1() = assertEquals("R1", dfa.scan(listOf(CLAIM, YOUR, PRIZE)))
    @Test fun r2() = assertEquals("R2", dfa.scan(listOf(WIN, A, FREE)))
    @Test fun r3Urgent() = assertEquals("R3", dfa.scan(listOf(URGENT)))
    @Test fun r3ActNow() = assertEquals("R3", dfa.scan(listOf(ACT, NOW)))
    @Test fun r4() = assertEquals("R4", dfa.scan(listOf(ACCOUNT, BLOCKED)))
    @Test fun r4Suspended() = assertEquals("R4", dfa.scan(listOf(ACCOUNT, SUSPENDED)))
    @Test fun r5() = assertEquals("R5", dfa.scan(listOf(HTTP, BITLY)))
    @Test fun r6() = assertEquals("R6", dfa.scan(listOf(HTTP, HOST, HOST, XYZ)))
    @Test fun r6NoHost() = assertEquals("R6", dfa.scan(listOf(HTTPS, TOP)))

    @Test fun restartAfterPartialMatch() =
        assertEquals("R1", dfa.scan(listOf(OTHER, CLAIM, CLAIM, YOUR, REWARD)))
    @Test fun safeMessage() = assertNull(dfa.scan(listOf(OTHER, OTHER, YOUR, OTHER)))
}
