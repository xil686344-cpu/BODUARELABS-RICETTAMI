package dev.boduarelabs.ricettami.engine

import dev.boduarelabs.ricettami.models.ItemState
import dev.boduarelabs.ricettami.models.PantryItem
import dev.boduarelabs.ricettami.models.Recipe
import dev.boduarelabs.ricettami.models.RecipeIngredient
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

/** Il motore decide come dice docs/MATCHING.md. */
class MatcherTest {
    private val carbonara = Recipe("carbonara", "Carbonara", 25, 2, "facile", listOf(),
        listOf(
            RecipeIngredient("rigatoni", 320.0, "g"),
            RecipeIngredient("guanciale", 150.0, "g"),
            RecipeIngredient("uova", 3.0, "pezzi"),
            RecipeIngredient("pecorino", 50.0, "g"),
            RecipeIngredient("pepe", 1.0, "q.b."),
        ), listOf("x"))
    private val subs = mapOf("guanciale" to listOf("pancetta"), "pecorino" to listOf("parmigiano"))
    private val today = LocalDate.of(2026, 12, 3)

    private fun pantry(vararg items: PantryItem) = items.associateBy { it.name }

    @Test
    fun fullPantryIs100Percent() {
        val p = pantry(PantryItem("rigatoni"), PantryItem("guanciale"), PantryItem("uova"),
            PantryItem("pecorino"), PantryItem("pepe"))
        val m = Matcher.score(carbonara, p, subs, today)
        assertEquals(100, m.matchPercent)
        assertEquals(0, m.missing)
        assertTrue(m.shopping.isEmpty())
    }

    @Test
    fun substituteCountsHalf() {
        val p = pantry(PantryItem("rigatoni"), PantryItem("pancetta"), PantryItem("uova"),
            PantryItem("pecorino"), PantryItem("pepe"))
        val m = Matcher.score(carbonara, p, subs, today)
        assertEquals(ItemState.SUB, m.states["guanciale"])
        assertEquals(90, m.matchPercent) // (4 + 0.5) / 5
        assertEquals(1, m.variants.size)
        assertEquals("pancetta", m.variants[0].use)
    }

    @Test
    fun expiringItemsBoostRank() {
        val fresh = pantry(PantryItem("rigatoni"), PantryItem("guanciale"), PantryItem("uova"),
            PantryItem("pecorino"), PantryItem("pepe"))
        val stale = pantry(PantryItem("rigatoni"), PantryItem("guanciale", expiry = "2026-12-04"),
            PantryItem("uova"), PantryItem("pecorino"), PantryItem("pepe"))
        assertEquals(0, Matcher.score(carbonara, fresh, subs, today).waste)
        assertEquals(1, Matcher.score(carbonara, stale, subs, today).waste)
    }

    @Test
    fun missingSortsLast() {
        val poor = carbonara.copy(id = "vuota", name = "Vuota")
        val db = dev.boduarelabs.ricettami.models.FoodDb(subs, listOf(poor, carbonara))
        val p = pantry(PantryItem("rigatoni"), PantryItem("guanciale"), PantryItem("uova"),
            PantryItem("pecorino"), PantryItem("pepe"))
        val ranked = Matcher.match(p, db, today)
        assertEquals(2, ranked.size)
        assertEquals("carbonara", ranked.first().recipe.id)
        assertEquals(100, ranked.first().matchPercent)
    }
}
