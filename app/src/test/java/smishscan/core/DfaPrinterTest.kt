package smishscan.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for DfaPrinter: Dfa.describe() (the state table) and Dfa.toDot() (Figure 2).
 *
 * The expected text below is the DFA built from Rules.ALL. If a rule changes, these tests fail on
 * purpose: regenerate Figure 2 and the state table, then update the expected text.
 */
class DfaPrinterTest {

    private val dfa = DfaBuilder.build(Rules.ALL)

    /** A hand-built 2-state DFA that does not depend on Rules: q0 --claim--> q1 (accepting, rule "X"). */
    private fun tiny(): Dfa {
        val width = Sym.values().size
        val q0 = IntArray(width) { 0 }
        q0[Sym.CLAIM.ordinal] = 1
        val q1 = IntArray(width) { 1 }
        return Dfa(arrayOf(q0, q1), 0, mapOf(1 to "X"))
    }

    // ---------- describe() ----------

    @Test
    fun describeMatchesTheStateTable() {
        val expected = """
            q0 (start)  claim -> q1; win -> q4; act -> q7; urgent -> q8; account -> q9; http://|https:// -> q11
            q1  your -> q2
            q2  prize|reward -> q3
            q3  *R1 matched, absorbing
            q4  a -> q5
            q5  free -> q6
            q6  *R2 matched, absorbing
            q7  now -> q8
            q8  *R3 matched, absorbing
            q9  blocked|locked|suspended -> q10
            q10  *R4 matched, absorbing
            q11  bit.ly/|t.co/ -> q12; host -> q13; .xyz|.top -> q14
            q12  *R5 matched, absorbing
            q13  host -> q13; .xyz|.top -> q14
            q14  *R6 matched, absorbing
        """.trimIndent() + "\n"
        assertEquals(expected, dfa.describe())
    }

    @Test
    fun describeHasOneLinePerState() {
        assertEquals(15, dfa.table.size)
        assertEquals(dfa.table.size, dfa.describe().lines().filter { it.isNotEmpty() }.size)
    }

    @Test
    fun describeOnlyMarksTheStartState() {
        val lines = dfa.describe().lines().filter { it.isNotEmpty() }
        assertEquals(1, lines.count { "(start)" in it })
        assertTrue(lines.first().startsWith("q0 (start)"))
    }

    @Test
    fun describeOmitsRestartTransitionsAndShowsAbsorbingStates() {
        // q1 on every symbol except "your" behaves like q0, so only "your" is listed.
        // The tiny DFA's q1 is accepting, so it is printed as absorbing with no transitions.
        assertEquals("q0 (start)  claim -> q1\nq1  *X matched, absorbing\n", tiny().describe())
    }

    // ---------- toDot() ----------

    @Test
    fun toDotHasHeaderStartArrowAndClosingBrace() {
        val lines = dfa.toDot().lines()
        assertEquals("digraph M {", lines.first())
        assertTrue("  rankdir=LR;" in lines)
        assertTrue("  node [shape=circle];" in lines)
        assertTrue("  _start [shape=point];" in lines)
        assertTrue("  _start -> q0;" in lines)
        assertEquals("}", lines.filter { it.isNotEmpty() }.last())
    }

    @Test
    fun toDotMarksEveryAcceptingStateWithItsRule() {
        val dot = dfa.toDot()
        assertEquals(6, dfa.accepting.size)
        for ((state, rule) in dfa.accepting) {
            // The label holds a literal backslash-n so Graphviz draws "q12" and "R5" on two lines.
            assertTrue(dot.contains("  q$state [shape=doublecircle, label=\"q$state\\n$rule\"];\n"))
        }
        assertEquals(6, dot.lines().count { "doublecircle" in it })
    }

    @Test
    fun toDotUsesTheFigure2StateNumbers() {
        val dot = dfa.toDot()
        // R5 accepts in q12; the host loop is q13 (the old proposal figure had these two swapped).
        assertTrue(dot.contains("  q12 [shape=doublecircle, label=\"q12\\nR5\"];"))
        assertTrue(dot.contains("  q14 [shape=doublecircle, label=\"q14\\nR6\"];"))
        assertTrue(dot.contains("  q13 -> q13 [label=\"host\"];"))
        assertFalse(dot.contains("  q12 -> q12"))
    }

    @Test
    fun toDotHasTheKeyEdges() {
        val lines = dfa.toDot().lines()
        val edges = listOf(
            "  q0 -> q1 [label=\"claim\"];",
            "  q0 -> q8 [label=\"urgent\"];",
            "  q0 -> q11 [label=\"http:// | https://\"];",
            "  q9 -> q10 [label=\"blocked | locked | suspended\"];",
            "  q11 -> q12 [label=\"bit.ly/ | t.co/\"];",
            "  q11 -> q13 [label=\"host\"];",
            "  q11 -> q14 [label=\".xyz | .top\"];",
            "  q13 -> q14 [label=\".xyz | .top\"];"
        )
        for (e in edges) assertTrue("missing edge: $e", e in lines)
    }

    @Test
    fun toDotHasNoEdgesLeavingAnAcceptingState() {
        val lines = dfa.toDot().lines()
        for (state in dfa.accepting.keys) {
            assertTrue("q$state should be absorbing", lines.none { it.startsWith("  q$state -> ") })
        }
    }

    @Test
    fun toDotHasSeventeenTransitionEdges() {
        // Edges drawn for Figure 2, not counting the arrow from the start marker.
        val edges = dfa.toDot().lines().filter { " -> q" in it && !it.contains("_start") }
        assertEquals(17, edges.size)
    }

    @Test
    fun toDotOfTheTinyDfaIsExact() {
        val expected = """
            digraph M {
              rankdir=LR;
              node [shape=circle];
              _start [shape=point];
              _start -> q0;
              q1 [shape=doublecircle, label="q1\nX"];
              q0 -> q1 [label="claim"];
            }
        """.trimIndent() + "\n"
        assertEquals(expected, tiny().toDot())
    }
}
