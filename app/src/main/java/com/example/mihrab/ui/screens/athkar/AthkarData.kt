package com.example.mihrab.ui.screens.athkar

import android.content.res.AssetManager
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.mihrab.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import java.io.IOException

internal enum class AthkarMode(
    val assetName: String,
    @get:StringRes val title: Int,
    @get:DrawableRes val banner: Int
) {
    Morning("morning_athkar", R.string.morning_title, R.drawable.morning_banner),
    Evening("evening_athkar", R.string.evening_title, R.drawable.evening_banner)
}

internal data class Athkar(
    val id: String?,
    val text: String,
    val count: String?,
    val reference: String?
)

internal enum class AthkarTextIssue { Missing, Invalid, Incomplete }

internal data class AthkarReading(
    val entries: List<Athkar> = emptyList(),
    val isLoading: Boolean = true,
    val issue: AthkarTextIssue? = null
)

internal fun loadAthkar(assets: AssetManager, mode: AthkarMode): AthkarReading {
    return try {
        val json = assets.open("${mode.assetName}.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONTokener(json.removePrefix("\uFEFF")).nextValue()
        val items = when (root) {
            is JSONArray -> root
            is JSONObject -> root.optJSONArray("athkar")
                ?: root.optJSONArray("items")
                ?: root.optJSONArray("data")
                ?: root.keys().asSequence().mapNotNull(root::optJSONArray).singleOrNull()
            else -> null
        } ?: return AthkarReading(isLoading = false, issue = AthkarTextIssue.Invalid)

        val entries = (0 until items.length()).mapNotNull { index ->
            val item = items.optJSONObject(index) ?: return@mapNotNull null
            val text = (item.opt("text") as? String)?.takeIf(String::isNotBlank)
                ?: return@mapNotNull null
            Athkar(item.field("id"), text, item.field("count"), item.field("reference"))
        }
        val issue = when {
            entries.isEmpty() -> AthkarTextIssue.Invalid
            entries.size < items.length() -> AthkarTextIssue.Incomplete
            else -> null
        }
        AthkarReading(entries, isLoading = false, issue = issue)
    } catch (_: IOException) {
        AthkarReading(isLoading = false, issue = AthkarTextIssue.Missing)
    } catch (_: JSONException) {
        AthkarReading(isLoading = false, issue = AthkarTextIssue.Invalid)
    }
}

private fun JSONObject.field(name: String): String? = when (val value = opt(name)) {
    is String -> value.takeIf(String::isNotBlank)
    is Number -> value.toString()
    else -> null
}
