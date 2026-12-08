package smishscan.pipeline

import smishscan.core.DfaBuilder
import smishscan.core.Rules
import smishscan.core.Sym.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmishClassifierTest {

    private val classifier = SmishClassifier(DfaBuilder.build(Rules.ALL))

    @Test fun textAndLinkBothMatch() {
        val v = classifier.classify("URGENT! Claim your prize http://gcash-promo.xyz")
        assertTrue(v.smishing)
        assertEquals(listOf(Match("R3", Source.TEXT), Match("R6", Source.LINK)), v.matches)
    }

    @Test fun textOnlyWithHarmlessLink() {
        val v = classifier.classify("Please claim your reward at www.example.com")
        assertEquals(listOf(Match("R1", Source.TEXT)), v.matches)
    }

    @Test fun shortLink() {
        val v = classifier.classify("Check https://bit.ly/3xYz")
        assertEquals(listOf(Match("R5", Source.LINK)), v.matches)
    }

    @Test fun xyzInTheMiddleIsSafe() {
        val v = classifier.classify("https://a.xyz.com/login")
        assertFalse(v.smishing)
        assertTrue(v.matches.isEmpty())
    }

    @Test fun normalMessage() = assertFalse(classifier.classify("Hi mom, see you at dinner").smishing)

    @Test fun accountBlocked() =
        assertEquals(listOf(Match("R4", Source.TEXT)), classifier.classify("account blocked").matches)

    @Test fun adjacencyBreaksR4() = assertFalse(classifier.classify("account has been blocked").smishing)

    // Filipino words reach the same symbols as English
    @Test fun filipinoSymbols() {
        assertEquals(listOf(FREE), Tokenizer.textToSymbols("libre"))
        assertEquals(listOf(PRIZE), Tokenizer.textToSymbols("premyo"))
        assertEquals(listOf(CLAIM, YOUR, PRIZE), Tokenizer.textToSymbols("I-claim iyong premyo"))
        assertEquals(listOf(ACCOUNT, BLOCKED), Tokenizer.textToSymbols("account na-block"))
    }

    @Test fun filipinoMessageIsFlagged() =
        assertEquals(listOf(Match("R1", Source.TEXT)), classifier.classify("I-claim iyong premyo ngayon").matches)

    @Test fun filipinoWordOrderIsAKnownMiss() =
        assertFalse(classifier.classify("Ang account mo ay na-block").smishing)

    @Test fun winAFree() = assertEquals("R2", classifier.classify("Win a FREE phone!").matches.single().ruleId)
    @Test fun actNow() = assertEquals("R3", classifier.classify("Act now, offer ends").matches.single().ruleId)
    @Test fun emptyMessage() = assertFalse(classifier.classify("").smishing)
}
