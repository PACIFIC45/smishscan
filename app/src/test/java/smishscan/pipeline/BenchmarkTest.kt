package smishscan.pipeline

import smishscan.core.DfaBuilder
import smishscan.core.Rules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

/**
 * Benchmark: detection rate / false positives, and scan time vs message length.
 * Runs on the laptop (plain JUnit). Run it and read the markdown tables in the test output.
 * CSV format in data/: label,language,message  (label "smishing" = smishing, anything else = normal).
 */
class BenchmarkTest {

    private val classifier = SmishClassifier(DfaBuilder.build(Rules.ALL))

    private data class Row(val label: String, val language: String, val message: String)

    private class Tally {
        var smish = 0; var caught = 0; var normal = 0; var falsePos = 0
    }

    // Small built-in set, used only if data/ has no CSV rows (last one is a known Filipino word-order miss).
    private val builtIn = listOf(
        Row("smishing", "english", "URGENT! Claim your prize http://gcash-promo.xyz"),
        Row("smishing", "english", "Win a free iPhone! Tap bit.ly/abc123"),
        Row("smishing", "english", "Your account blocked, verify at https://bank-login.top"),
        Row("smishing", "english", "Act now or lose your load"),
        Row("smishing", "filipino", "I-claim iyong premyo sa http://promo-gcash.xyz"),
        Row("smishing", "filipino", "Madalian! Ang iyong account ay na-suspend"),
        Row("smishing", "filipino", "Ang account mo ay na-block"),
        Row("normal", "english", "Hi mom, see you at dinner"),
        Row("normal", "english", "Meeting moved to 3pm, see https://www.pup.edu.ph/schedule"),
        Row("normal", "english", "Your OTP is 123456. Do not share it."),
        Row("normal", "filipino", "Salamat po! Kita tayo bukas"),
        Row("normal", "filipino", "Kumusta ka na? Libre ka ba mamaya?")
    )

    /** Looks for CSV files in data/ from the module folder (Gradle) or the project root. */
    private fun loadRows(): Pair<List<Row>, String> {
        for (dir in listOf("data", "../data", "../../data")) {
            val files = File(dir).listFiles()?.filter { it.isFile && it.extension == "csv" } ?: continue
            val rows = ArrayList<Row>()
            for (file in files) for (line in file.readLines()) {
                if (line.isBlank()) continue
                val parts = line.split(",", limit = 3)      // the message itself may contain commas
                if (parts.size < 3) continue
                val label = parts[0].trim().lowercase()
                if (label == "label") continue              // header row
                rows.add(Row(label, parts[1].trim().lowercase(), parts[2].trim().removeSurrounding("\"")))
            }
            if (rows.isNotEmpty()) return rows to "data/ (${files.size} file(s), ${rows.size} messages)"
        }
        return builtIn to "built-in fallback list (${builtIn.size} messages)"
    }

    private fun pct(a: Int, b: Int) = if (b == 0) "n/a" else "%.1f%%".format(Locale.US, 100.0 * a / b)

    @Test fun detectionAndFalsePositives() {
        val (rows, source) = loadRows()
        val perLanguage = sortedMapOf<String, Tally>()
        val overall = Tally()

        for (row in rows) {
            val flagged = classifier.classify(row.message).smishing
            for (t in listOf(overall, perLanguage.getOrPut(row.language) { Tally() })) {
                if (row.label == "smishing") { t.smish++; if (flagged) t.caught++ }
                else { t.normal++; if (flagged) t.falsePos++ }
            }
        }

        println("\n### Detection (source: $source)\n")
        println("| Language | Smishing | Detected | Detection rate | Normal | False positives | FP rate |")
        println("|---|---|---|---|---|---|---|")
        for ((lang, t) in perLanguage + ("ALL" to overall)) {
            println("| $lang | ${t.smish} | ${t.caught} | ${pct(t.caught, t.smish)} | ${t.normal} | ${t.falsePos} | ${pct(t.falsePos, t.normal)} |")
        }
        assertTrue(rows.isNotEmpty())
    }

    // Harmless sentence: none of its words is a rule symbol (note "at" is not "a").
    private val safeSentence = "see you at dinner tonight, please bring the notes. "

    private fun safeMessage(length: Int): String {
        val sb = StringBuilder()
        while (sb.length < length) sb.append(safeSentence)
        return sb.substring(0, length)
    }

    @Test fun scanTimeVsLength() {
        repeat(300) { classifier.classify(safeMessage(1_000)) }      // warm up the JIT

        println("\n### Scan time vs message length\n")
        println("| Length (chars) | Runs | Avg time (µs) | ns per char |")
        println("|---|---|---|---|")
        for (length in listOf(100, 1_000, 10_000, 100_000)) {
            val message = safeMessage(length)
            val runs = (2_000_000 / length).coerceIn(10, 2_000)
            repeat(5) { classifier.classify(message) }               // warm-up for this size
            var flagged = 0
            val start = System.nanoTime()
            repeat(runs) { if (classifier.classify(message).smishing) flagged++ }
            val avg = (System.nanoTime() - start).toDouble() / runs
            assertTrue("safe message should not be flagged", flagged == 0)
            println("| $length | $runs | ${"%.2f".format(Locale.US, avg / 1000.0)} | ${"%.1f".format(Locale.US, avg / length)} |")
            assertTrue(avg > 0)
        }
        // If growth is roughly linear, "ns per char" stays about the same across rows.
    }
}
