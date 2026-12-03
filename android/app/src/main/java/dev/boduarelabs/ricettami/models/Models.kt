package dev.boduarelabs.ricettami.models

import org.json.JSONObject

/** Catalogo, ricette e dispensa. Spec: docs/MATCHING.md. */
data class RecipeIngredient(
    val name: String,
    val qty: Double,
    val unit: String,
    val optional: Boolean = false,
)

data class Recipe(
    val id: String,
    val name: String,
    val timeMin: Int,
    val servings: Int,
    val difficulty: String,
    val tags: List<String>,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
    /** Percorso foto negli assets, es. "dishes/carbonara.jpg". */
    val image: String = "",
)

data class PantryItem(
    val name: String,
    val qty: Double = 0.0,
    val unit: String = "",
    /** ISO YYYY-MM-DD oppure null. */
    val expiry: String? = null,
)

enum class ItemState { HAVE, SUB, MISSING }

data class Variant(val insteadOf: String, val use: String)

data class MatchResult(
    val recipe: Recipe,
    val states: Map<String, ItemState>,
    val variants: List<Variant>,
    val shopping: List<RecipeIngredient>,
    val matchPercent: Int,
    /** N. ingredienti HAVE in scadenza entro 3 giorni. */
    val waste: Int,
    val missing: Int,
    val half: Int,
)

data class FoodDb(
    val substitutes: Map<String, List<String>>,
    val recipes: List<Recipe>,
)

/** Legge shared/food_db.json dagli assets. Niente rete, mai. */
fun loadFoodDb(json: String): FoodDb {
    val root = JSONObject(json)
    val subs = mutableMapOf<String, List<String>>()
    val ing = root.getJSONArray("ingredients")
    for (i in 0 until ing.length()) {
        val o = ing.getJSONObject(i)
        val arr = o.optJSONArray("substitutes")
        val list = mutableListOf<String>()
        if (arr != null) for (j in 0 until arr.length()) list.add(arr.getString(j))
        subs[o.getString("name")] = list
    }
    val recipes = mutableListOf<Recipe>()
    val arr = root.getJSONArray("recipes")
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        val ings = mutableListOf<RecipeIngredient>()
        val ia = o.getJSONArray("ingredients")
        for (j in 0 until ia.length()) {
            val io = ia.getJSONObject(j)
            ings.add(RecipeIngredient(io.getString("name"), io.getDouble("qty"),
                io.optString("unit", ""), io.optBoolean("optional", false)))
        }
        val steps = mutableListOf<String>()
        val sa = o.getJSONArray("steps")
        for (j in 0 until sa.length()) steps.add(sa.getString(j))
        val tags = mutableListOf<String>()
        val ta = o.optJSONArray("tags")
        if (ta != null) for (j in 0 until ta.length()) tags.add(ta.getString(j))
        recipes.add(Recipe(o.getString("id"), o.getString("name"), o.getInt("time_min"),
            o.getInt("servings"), o.getString("difficulty"), tags, ings, steps,
            o.optString("image", "")))
    }
    return FoodDb(subs, recipes)
}
