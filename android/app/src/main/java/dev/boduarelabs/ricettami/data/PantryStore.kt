package dev.boduarelabs.ricettami.data

import android.content.Context
import dev.boduarelabs.ricettami.models.PantryItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Dispensa su file JSON interno. Solo disco locale, niente rete. */
class PantryStore(ctx: Context) {
    private val file = File(ctx.filesDir, "pantry.json")

    fun load(): MutableMap<String, PantryItem> {
        if (!file.exists()) return mutableMapOf()
        val out = mutableMapOf<String, PantryItem>()
        try {
            val arr = JSONArray(file.readText())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out[o.getString("name")] = PantryItem(
                    o.getString("name"),
                    o.optDouble("qty", 0.0),
                    o.optString("unit", ""),
                    if (o.isNull("expiry")) null else o.optString("expiry"))
            }
        } catch (_: Exception) { /* file corrotto: si riparte vuoti */ }
        return out
    }

    fun save(pantry: Map<String, PantryItem>) {
        val arr = JSONArray()
        for ((_, item) in pantry) {
            val o = JSONObject()
            o.put("name", item.name)
            o.put("qty", item.qty)
            o.put("unit", item.unit)
            if (item.expiry != null) o.put("expiry", item.expiry) else o.put("expiry", JSONObject.NULL)
            arr.put(o)
        }
        file.writeText(arr.toString())
    }
}
