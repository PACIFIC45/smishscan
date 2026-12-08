package smishscan.ui

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import smishscan.pipeline.Match
import smishscan.pipeline.Source

data class Flagged(
    val id: Long, val sender: String, val body: String,
    val matches: List<Match>, val time: Long, val demo: Boolean
)

/** Flagged messages, newest first, kept on the phone only. */
object Store {
    private fun prefs(c: Context) = c.getSharedPreferences("flagged", Context.MODE_PRIVATE)

    fun all(c: Context): List<Flagged> {
        val array = JSONArray(prefs(c).getString("list", "[]"))
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val m = o.getJSONArray("matches")
            Flagged(
                o.getLong("id"), o.getString("sender"), o.getString("body"),
                (0 until m.length()).map {
                    val x = m.getJSONObject(it)
                    Match(x.getString("rule"), Source.valueOf(x.getString("source")))
                },
                o.getLong("time"), o.getBoolean("demo")
            )
        }
    }

    @Synchronized
    fun add(c: Context, f: Flagged) {
        val array = JSONArray()
        (listOf(f) + all(c)).take(200).forEach { item ->
            val matches = JSONArray()
            item.matches.forEach {
                matches.put(JSONObject().put("rule", it.ruleId).put("source", it.source.name))
            }
            array.put(
                JSONObject().put("id", item.id).put("sender", item.sender).put("body", item.body)
                    .put("matches", matches).put("time", item.time).put("demo", item.demo)
            )
        }
        prefs(c).edit().putString("list", array.toString()).apply()
    }
}
