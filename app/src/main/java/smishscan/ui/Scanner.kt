package smishscan.ui

import smishscan.core.DfaBuilder
import smishscan.core.Rules
import smishscan.pipeline.Match
import smishscan.pipeline.SmishClassifier
import smishscan.pipeline.Verdict

/** The only place the UI touches the classifier. */
object Scanner {
    private val classifier by lazy { SmishClassifier(DfaBuilder.build(Rules.ALL)) }

    data class Result(val verdict: Verdict, val demo: Boolean = false)
    fun scan(body: String): Result = Result(classifier.classify(body))

    private val NAMES = mapOf(
        "R1" to "Claim your prize or reward",
        "R2" to "Win a free item",
        "R3" to "Urgent or act now",
        "R4" to "Account blocked, locked or suspended",
        "R5" to "Shortened link",
        "R6" to "Link to a .xyz or .top site"
    )

    fun describe(m: Match): String =
        "${m.ruleId}: ${NAMES[m.ruleId] ?: "Unknown rule"} (found in ${m.source.name.lowercase()})"
}
