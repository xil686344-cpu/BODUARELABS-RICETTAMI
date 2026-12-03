package dev.boduarelabs.ricettami

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dev.boduarelabs.ricettami.data.PantryStore
import dev.boduarelabs.ricettami.engine.Matcher
import dev.boduarelabs.ricettami.models.MatchResult
import dev.boduarelabs.ricettami.models.loadFoodDb

/** Shell: dispensa dimostrativa, classifica ricette, dettaglio con varianti. */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = loadFoodDb(assets.open("food_db.json").bufferedReader().readText())
        val pantry = PantryStore(this).load().ifEmpty {
            // Dispensa di esempio al primo avvio.
            mutableMapOf(
                "spaghetti" to dev.boduarelabs.ricettami.models.PantryItem("spaghetti", 500.0, "g"),
                "aglio" to dev.boduarelabs.ricettami.models.PantryItem("aglio", 3.0, "spicchi"),
                "olio evo" to dev.boduarelabs.ricettami.models.PantryItem("olio evo", 500.0, "ml"),
                "peperoncino" to dev.boduarelabs.ricettami.models.PantryItem("peperoncino", 2.0, "pezzi"),
                "uova" to dev.boduarelabs.ricettami.models.PantryItem("uova", 6.0, "pezzi"),
                "pancetta" to dev.boduarelabs.ricettami.models.PantryItem("pancetta", 150.0, "g"),
                "pecorino" to dev.boduarelabs.ricettami.models.PantryItem("pecorino", 100.0, "g"),
                "mozzarella" to dev.boduarelabs.ricettami.models.PantryItem("mozzarella", 2.0, "pezzi", "2026-12-05"),
                "pomodori" to dev.boduarelabs.ricettami.models.PantryItem("pomodori", 4.0, "pezzi", "2026-12-04"),
            )
        }
        val ranked = Matcher.match(pantry, db)

        val title = TextView(this).apply {
            text = "RICETTAMI — hai ${pantry.size} ingredienti"
            textSize = 20f
        }
        val list = RecyclerView(this).apply { layoutManager = LinearLayoutManager(this@MainActivity) }
        list.adapter = ResultAdapter(ranked) { showDetail(it) }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(title)
            addView(list)
        }
        setContentView(layout)
    }

    private fun showDetail(m: MatchResult) {
        val variants = m.variants.joinToString("\n") { "• Al posto di ${it.insteadOf} usa ${it.use}" }
        val shopping = m.shopping.joinToString("\n") { "• ${it.name} ${it.qty.toInt()}${it.unit}" }
        val detail = android.widget.TextView(this).apply {
            text = "${m.recipe.name} — ${m.matchPercent}%\n" +
                (if (variants.isNotEmpty()) "Varianti:\n$variants\n" else "") +
                (if (shopping.isNotEmpty()) "Da comprare:\n$shopping" else "Ce l'hai tutta!")
            textSize = 16f
            setPadding(32, 32, 32, 32)
        }
        setContentView(detail)
    }
}
