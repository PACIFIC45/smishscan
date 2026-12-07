package smishscan.pipeline

import smishscan.core.Dfa

/** PERSON B. Runs the text and each link through the DFA separately; smishing if any part is accepted. */
class SmishClassifier(private val dfa: Dfa) {
    fun classify(sms: String): Verdict {
        TODO("Person B: Extractor -> Tokenizer -> dfa.scan, collect Match(ruleId, Source)")
    }
}
