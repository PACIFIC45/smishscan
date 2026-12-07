package smishscan.core

/**
 * Direct DFA construction (proposal, "Building the DFA directly from the patterns").
 *
 * No regular expressions, no NFA, no epsilon-transitions. States are created straight from the
 * rule patterns, then the transition function is completed with the restart rule.
 *
 * Steps (the numbers match the proposal):
 *  1. One start state q0 (always state 0).
 *  2. Each pattern adds a chain of states. All alternative symbols of a step lead to the same next state.
 *  3. The state after a rule's last step is accepting and tagged with the rule id.
 *     Patterns of the same rule end in the same accepting state (R3: "act now" and "urgent").
 *  4. Patterns that start with the same step share that state (R5 and R6 share the scheme state).
 *  5. A repeating step becomes a self-loop, and the step after it can also be reached by skipping it.
 *  6. Restart rule: a missing transition behaves as q0 would. Accepting states are absorbing.
 */
object DfaBuilder {

    private const val UNSET = -1

    fun build(rules: List<Rule>): Dfa {
        checkRestartIsSound(rules)

        val width = Sym.values().size
        val rows = ArrayList<IntArray>()               // rows[state][symbol.ordinal] = next state
        val accepting = LinkedHashMap<Int, String>()   // accepting state -> rule id
        val acceptOf = HashMap<String, Int>()          // rule id -> its accepting state

        fun newState(): Int {
            rows.add(IntArray(width) { UNSET })
            return rows.size - 1
        }

        val start = newState()                         // step 1

        for (rule in rules) {
            for (pattern in rule.patterns) {
                require(pattern.isNotEmpty()) { "${rule.id}: empty pattern" }
                require(!pattern.last().repeats) { "${rule.id}: the last step cannot repeat" }

                // States from which the next step's symbols may be read.
                // More than one only right after a repeating step (it may be skipped).
                var frontier = listOf(start)

                pattern.forEachIndexed { i, step ->
                    val isLast = i == pattern.lastIndex

                    // Transitions that already exist for this step (from earlier rules).
                    val existing = frontier
                        .flatMap { f -> step.symbols.map { x -> rows[f][x.ordinal] } }
                        .filter { it != UNSET }
                        .toSet()

                    val target: Int = when {
                        isLast -> {                                           // step 3
                            val t = acceptOf[rule.id] ?: newState().also {
                                acceptOf[rule.id] = it
                                accepting[it] = rule.id
                            }
                            require(existing.all { it == t }) {
                                "${rule.id}: conflicts with an earlier rule at step ${i + 1}"
                            }
                            t
                        }
                        existing.isEmpty() -> newState()                      // step 2
                        existing.size == 1 -> existing.single().also {        // step 4: share the state
                            require(it !in accepting) {
                                "${rule.id}: an earlier rule already ends where this one continues"
                            }
                        }
                        else -> throw IllegalArgumentException(
                            "${rule.id}: ambiguous step ${i + 1} (symbols already lead to different states)"
                        )
                    }

                    for (f in frontier) for (x in step.symbols) {
                        val old = rows[f][x.ordinal]
                        require(old == UNSET || old == target) {
                            "${rule.id}: conflicting transition from q$f on $x"
                        }
                        rows[f][x.ordinal] = target
                    }

                    frontier = if (step.repeats) {                            // step 5
                        for (x in step.symbols) rows[target][x.ordinal] = target
                        (frontier + target).distinct()
                    } else {
                        listOf(target)
                    }
                }
            }
        }

        // Step 6: complete the transition function with the restart rule.
        for (x in 0 until width) if (rows[start][x] == UNSET) rows[start][x] = start
        for (s in rows.indices) {
            if (s in accepting) {
                rows[s].fill(s)                                               // absorbing
            } else {
                for (x in 0 until width) if (rows[s][x] == UNSET) rows[s][x] = rows[start][x]
            }
        }

        return Dfa(rows.toTypedArray(), start, accepting)
    }

    /**
     * The restart rule is only correct if a symbol that begins a rule never appears later in any
     * pattern. Otherwise a failed partial match could hide the start of another match.
     * (This is the argument the proposal gives for Rules.ALL.)
     */
    private fun checkRestartIsSound(rules: List<Rule>) {
        val patterns = rules.flatMap { it.patterns }
        require(patterns.none { it.isEmpty() || it.first().repeats }) {
            "A pattern cannot be empty or start with a repeating step"
        }
        val starters = patterns.flatMap { it.first().symbols }.toSet()
        for (p in patterns) for (step in p.drop(1)) {
            val clash = step.symbols.intersect(starters)
            require(clash.isEmpty()) {
                "Restart rule is unsound: $clash begins a rule but also appears inside a pattern"
            }
        }
    }
}
