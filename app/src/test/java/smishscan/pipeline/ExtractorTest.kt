package smishscan.pipeline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtractorTest {

    @Test fun exampleFromSpec() =
        assertEquals(
            ParsedSms("urgent! claim your prize", listOf("http://gcash-promo.xyz")),
            Extractor.extract("URGENT! Claim your prize http://gcash-promo.xyz")
        )

    // The four link examples
    @Test fun schemeXyz() = assertEquals(listOf("http://gcash-promo.xyz"), Extractor.extract("http://gcash-promo.xyz").links)
    @Test fun wwwGetsDefaultScheme() = assertEquals(listOf("http://www.gcash-promo.xyz"), Extractor.extract("www.gcash-promo.xyz").links)
    @Test fun shortLinkKeepsOnlyHost() = assertEquals(listOf("http://bit.ly"), Extractor.extract("bit.ly/3xYz").links)
    @Test fun httpsPathDropped() = assertEquals(listOf("https://a.xyz.com"), Extractor.extract("https://a.xyz.com/login").links)

    @Test fun trailingPunctuation() =
        assertEquals(ParsedSms("", listOf("http://gcash-promo.xyz")), Extractor.extract("http://gcash-promo.xyz."))

    @Test fun surroundingBrackets() =
        assertEquals(listOf("http://www.x.top"), Extractor.extract("see (www.x.top)!").links)

    @Test fun uppercaseInput() =
        assertEquals(ParsedSms("go", listOf("https://bit.ly")), Extractor.extract("GO HTTPS://BIT.LY/ABC"))

    @Test fun linkInTheMiddle() =
        assertEquals(ParsedSms("visit now please", listOf("http://a.xyz")), Extractor.extract("Visit http://a.xyz now please"))

    @Test fun noLinks() =
        assertEquals(ParsedSms("hi mom, see you at dinner", emptyList()), Extractor.extract("Hi mom, see you at dinner"))

    @Test fun portAndQueryDropped() =
        assertEquals(listOf("http://a.xyz"), Extractor.extract("http://a.xyz:8080/x?y=1#z").links)

    @Test fun tcoWithoutScheme() = assertEquals(listOf("http://t.co"), Extractor.extract("t.co/abc").links)

    @Test fun bareExtensionIsNotALink() = assertTrue(Extractor.extract("see .xyz today").links.isEmpty())

    @Test fun ordinaryDomainWithoutSchemeIsNotALink() =
        assertTrue(Extractor.extract("visit example.com today").links.isEmpty())

    @Test fun twoLinksKeepOrder() =
        assertEquals(listOf("http://bit.ly", "http://a.top"), Extractor.extract("bit.ly/1 and a.top/2").links)

    @Test fun newlinesAndTabsSplitWords() =
        assertEquals("a b c", Extractor.extract("a\nb\tc").text)

    @Test fun emptyMessage() = assertEquals(ParsedSms("", emptyList()), Extractor.extract(""))
}
