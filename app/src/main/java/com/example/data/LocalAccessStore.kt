package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight on-device persistence for students' instantly unlocked suggestions.
 * No student account or login required; files remain unlocked across app restarts.
 */
class LocalAccessStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _unlockedItems = MutableStateFlow(loadUnlockedItems())
    val unlockedItems: StateFlow<List<UnlockedItem>> = _unlockedItems.asStateFlow()

    fun saveUnlockedItem(suggestion: Suggestion, trxId: String = "") {
        val current = _unlockedItems.value.toMutableList()
        if (current.any { it.suggestionId == suggestion.id }) return
        val newItem = UnlockedItem(
            id = suggestion.id,
            suggestionId = suggestion.id,
            title = suggestion.title,
            className = suggestion.className,
            type = suggestion.type,
            price = suggestion.price,
            paymentId = trxId,
            fileUrl = suggestion.fileUrl,
            description = suggestion.description,
        )
        current.add(0, newItem)
        _unlockedItems.value = current
        persistUnlockedItems(current)
    }

    private fun loadUnlockedItems(): List<UnlockedItem> {
        val raw = prefs.getString(KEY_UNLOCKED, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("suggestionId")
                    if (id.isBlank()) continue
                    add(
                        UnlockedItem(
                            id = id,
                            suggestionId = id,
                            title = obj.optString("title"),
                            className = obj.optString("className", "এসএসসি"),
                            type = obj.optString("type", "PDF"),
                            price = obj.optLong("price", 0L),
                            paymentId = obj.optString("paymentId"),
                            fileUrl = obj.optString("fileUrl"),
                            description = obj.optString("description"),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistUnlockedItems(items: List<UnlockedItem>) {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("suggestionId", item.suggestionId)
                put("title", item.title)
                put("className", item.className)
                put("type", item.type)
                put("price", item.price)
                put("paymentId", item.paymentId)
                put("fileUrl", item.fileUrl)
                put("description", item.description)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_UNLOCKED, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "ccs_academy_local_access"
        const val KEY_UNLOCKED = "unlocked_items_json"
    }
}
