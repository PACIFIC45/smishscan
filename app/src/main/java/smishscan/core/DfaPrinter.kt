package smishscan.core

/** Output helpers for the documentation: the state table and Figure 2. */

/** One line per state listing only the transitions that are NOT the restart rule (like the proposal's table). */
fun Dfa.describe(): String = buildString {
    for (s in table.indices) {
        append("q$s")
        if (s == start) append(" (start)")
        val rule = accepting[s]
        if (rule != null) {
            append("  *$rule matched, absorbing\n")
        } else {
            append("  ")
            append(listedTransitions(s).joinToString("; ") { (syms, to) -> "${syms.joinToString("|") { it.label() }} -> q$to" })
            append('\n')
        }
    }
}

/** Graphviz DOT source for the transition diagram. Paste it into https://dreampuf.github.io/GraphvizOnline/ */
fun Dfa.toDot(): String = buildString {
    appendLine("digraph M {")
    appendLine("  rankdir=LR;")
    appendLine("  node [shape=circle];")
    appendLine("  _start [shape=point];")
    appendLine("  _start -> q$start;")
    for ((s, rule) in accepting) appendLine("  q$s [shape=doublecircle, label=\"q$s\\n$rule\"];")
    for (s in table.indices) {
        if (s in accepting) continue
        for ((syms, to) in listedTransitions(s)) {
            appendLine("  q$s -> q$to [label=\"${syms.joinToString(" | ") { it.label() }}\"];")
        }
    }
    appendLine("}")
}

/** Transitions of state [s] that differ from what the restart rule would do, grouped by target. */
private fun Dfa.listedTransitions(s: Int): List<Pair<List<Sym>, Int>> {
    val restart = { x: Int -> if (s == start) start else table[start][x] }
    return Sym.values()
        .filter { table[s][it.ordinal] != restart(it.ordinal) }
        .groupBy { table[s][it.ordinal] }
        .map { (to, syms) -> syms to to }
        .sortedBy { it.second }
}

private fun Sym.label(): String = when (this) {
    Sym.HTTP -> "http://"
    Sym.HTTPS -> "https://"
    Sym.BITLY -> "bit.ly/"
    Sym.TCO -> "t.co/"
    Sym.XYZ -> ".xyz"
    Sym.TOP -> ".top"
    else -> name.lowercase()
}
