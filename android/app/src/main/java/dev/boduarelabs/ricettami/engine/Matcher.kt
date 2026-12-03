package dev.boduarelabs.ricettami.engine

import dev.boduarelabs.ricettami.models.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Motore pulisci-frigo. Puro e testabile: oggi è un parametro. Spec: docs/MATCHING.md. */
object Matcher {

    fun match(
        pantry: Map<String, PantryItem>,
        db: FoodDb,
        today: LocalDate = LocalDate.now(),
    ): List<MatchResult> {
        return db.recipes.map { score(it, pantry, db.substitutes, today) }
            .sortedWith(compareBy<MatchResult> { it.missing }
                .thenBy { it.half }
                .thenByDescending { it.waste }
                .thenBy { it.recipe.timeMin })
    }

    fun score(
        recipe: Recipe,
        pantry: Map<String, PantryItem>,
        substitutes: Map<String, List<String>>,
        today: LocalDate,
    ): MatchResult {
        val states = mutableMapOf<String, ItemState>()
        val variants = mutableListOf<Variant>()
        var have = 0
        var half = 0
        var waste = 0
        for (ing in recipe.ingredients) {
            val item = pantry[ing.name]
            when {
                item != null -> {
                    states[ing.name] = ItemState.HAVE
                    if (!ing.optional) {
                        have++
                        item.expiry?.let { exp ->
                            try {
                                val days = ChronoUnit.DAYS.between(today, LocalDate.parse(exp))
                                if (days in 0..3) waste++
                            } catch (_: Exception) { /* data invalida: ignorata */ }
                            Unit
                        }
                    }
                }
                else -> {
                    val sub = substitutes[ing.name].orEmpty().firstOrNull { pantry.containsKey(it) }
                    if (sub != null && !ing.optional) {
                        states[ing.name] = ItemState.SUB
                        variants.add(Variant(ing.name, sub))
                        half++
                    } else if (!ing.optional) {
                        states[ing.name] = ItemState.MISSING
                    }
                }
            }
        }
        val total = recipe.ingredients.count { !it.optional }.coerceAtLeast(1)
        val missing = total - have - half
        val percent = ((have + 0.5 * half) / total * 100).toInt()
        val shopping = recipe.ingredients.filter {
            !it.optional && states[it.name] == ItemState.MISSING
        }
        return MatchResult(recipe, states, variants, shopping, percent, waste, missing, half)
    }
}
