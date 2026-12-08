package smishscan.pipeline

import smishscan.core.Dfa

/**
 * PERSON B. Runs the text and each link through the DFA separately (each starts at q0);
 * smishing if any part is accepted. The caller builds the DFA once and passes it in.
 */
class SmishClassifier(private val dfa: Dfa) {

    fun classify(sms: String): Verdict {
        val parsed = Extractor.extract(sms)
        val matches = ArrayList<Match>()

        // scan() returns only the first rule reached, so each part gives at most one match.
        dfa.scan(Tokenizer.textToSymbols(parsed.text))?.let { matches.add(Match(it, Source.TEXT)) }
        for (link in parsed.links) {
            dfa.scan(Tokenizer.linkToSymbols(link))?.let { matches.add(Match(it, Source.LINK)) }
        }
        return Verdict(matches.isNotEmpty(), matches)
    }
}
