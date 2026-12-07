package smishscan.pipeline

import smishscan.core.Sym.*
import org.junit.Assert.assertEquals
import org.junit.Test

/** PERSON B. These fail until Tokenizer is implemented. Add more cases from the dataset. */
class PipelineTest {
    @Test fun linkXyz() = assertEquals(listOf(HTTP, HOST, XYZ), Tokenizer.linkToSymbols("http://gcash-promo.xyz"))
    @Test fun linkWww() = assertEquals(listOf(HTTP, HOST, HOST, XYZ), Tokenizer.linkToSymbols("www.gcash-promo.xyz"))
    @Test fun linkShort() = assertEquals(listOf(HTTP, BITLY), Tokenizer.linkToSymbols("bit.ly/3xYz"))
    @Test fun xyzNotLastPart() = assertEquals(listOf(HTTPS, HOST, HOST, HOST), Tokenizer.linkToSymbols("https://a.xyz.com/login"))
    @Test fun punctuation() = assertEquals(listOf(URGENT, CLAIM, YOUR, PRIZE), Tokenizer.textToSymbols("URGENT!!! Claim your prize."))
}
