package dev.boduarelabs.ricettami

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import dev.boduarelabs.ricettami.data.PantryStore
import dev.boduarelabs.ricettami.engine.Matcher
import dev.boduarelabs.ricettami.models.FoodDb
import dev.boduarelabs.ricettami.models.MatchResult
import dev.boduarelabs.ricettami.models.loadFoodDb

/** Ricettario nero: foto dei piatti, passi sfogliabili, suggerimenti dal frigo. */
class MainActivity : AppCompatActivity() {

    private lateinit var db: FoodDb
    private var ranked: List<MatchResult> = emptyList()
    private var pantryCount = 0

    private fun bg(v: View, c: String = "#0B0B0D"): View {
        v.setBackgroundColor(Color.parseColor(c)); return v
    }

    private fun txt(s: String, size: Float, color: String, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = s; textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun dishBitmap(path: String): Bitmap? {
        return try {
            assets.open(path).use { BitmapFactory.decodeStream(it) }
        } catch (_: Exception) { null }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = loadFoodDb(assets.open("food_db.json").bufferedReader().readText())
        val pantry = PantryStore(this).load().ifEmpty {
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
        ranked = Matcher.match(pantry, db)
        pantryCount = pantry.size
        showList()
    }

    private fun showList() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        bg(root)
        val top = txt("RICETTAMI  •  dal tuo frigo ($pantryCount)", 15f, "#E8B34B", true).apply {
            setPadding(32, 48, 32, 12)
        }
        val sub = txt("Pietanze in base a quel che hai in casa — se manca qualcosa ti suggerisco un'alternativa.", 13f, "#9A9AA2").apply {
            setPadding(32, 0, 32, 16)
        }
        val list = RecyclerView(this).apply { layoutManager = LinearLayoutManager(this@MainActivity) }
        list.adapter = DishAdapter(ranked) { showDetail(it) }
        root.addView(top); root.addView(sub); root.addView(list)
        setContentView(root)
    }

    private inner class DishAdapter(
        private val items: List<MatchResult>,
        private val onTap: (MatchResult) -> Unit,
    ) : RecyclerView.Adapter<DishAdapter.H>() {
        inner class H(val row: LinearLayout, val img: ImageView, val t1: TextView, val t2: TextView, val t3: TextView) :
            RecyclerView.ViewHolder(row)

        override fun onCreateViewHolder(p: ViewGroup, v: Int): H {
            val row = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(24, 20, 24, 20)
            }
            val img = ImageView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(220, 220).apply { marginEnd = 28 }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            val col = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL }
            val t1 = txt("", 18f, "#FFFFFF", true)
            val t2 = txt("", 13f, "#E8B34B", true)
            val t3 = txt("", 12f, "#9A9AA2")
            col.addView(t1); col.addView(t2); col.addView(t3)
            row.addView(img); row.addView(col)
            return H(row, img, t1, t2, t3)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(h: H, pos: Int) {
            val m = items[pos]
            dishBitmap(m.recipe.image)?.let { h.img.setImageBitmap(it) }
            h.t1.text = m.recipe.name
            h.t2.text = "${m.matchPercent}%  •  ${m.recipe.timeMin} min"
            h.t3.text = when {
                m.missing == 0 && m.half == 0 -> "Ce l'hai tutta!"
                m.variants.isNotEmpty() -> "Alternativa: al posto di ${m.variants[0].insteadOf} usa ${m.variants[0].use}"
                else -> "Ti manca: ${m.shopping.take(2).joinToString { it.name }}"
            }
            h.row.setOnClickListener { onTap(m) }
        }
    }

    private inner class StepAdapter(private val steps: List<String>) :
        RecyclerView.Adapter<StepAdapter.S>() {
        inner class S(val t: TextView) : RecyclerView.ViewHolder(t)
        override fun onCreateViewHolder(p: ViewGroup, v: Int): S {
            return S(txt("", 17f, "#FFFFFF").apply {
                setPadding(48, 64, 48, 64); gravity = Gravity.CENTER
            })
        }
        override fun getItemCount() = steps.size
        override fun onBindViewHolder(h: S, pos: Int) {
            h.t.text = "Passo ${pos + 1} di ${steps.size}\n\n${steps[pos]}"
        }
    }

    private fun showDetail(m: MatchResult) {
        val r = m.recipe
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(0, 0, 0, 48)
        }
        bg(scroll); bg(col)
        val img = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 640)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        dishBitmap(r.image)?.let { img.setImageBitmap(it) }
        col.addView(img)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(36, 28, 36, 0)
        }
        body.addView(txt(r.name, 26f, "#FFFFFF", true))
        body.addView(txt("${r.timeMin} min  •  ${r.servings} porzioni  •  ${r.difficulty}  •  ${m.matchPercent}% dal tuo frigo", 13f, "#E8B34B", true))
        body.addView(txt("\nIngredienti", 16f, "#FFFFFF", true))
        for (ing in r.ingredients) {
            val line = when (m.states[ing.name]) {
                dev.boduarelabs.ricettami.models.ItemState.HAVE ->
                    "✓ ${ing.name} ${ing.qty.toInt()}${ing.unit}"
                dev.boduarelabs.ricettami.models.ItemState.SUB ->
                    "≈ ${ing.name} → usa ${m.variants.find { it.insteadOf == ing.name }?.use}"
                else -> "✕ ${ing.name} ${ing.qty.toInt()}${ing.unit}" +
                    (if (ing.optional) " (facoltativo)" else "")
            }
            val color = when (m.states[ing.name]) {
                dev.boduarelabs.ricettami.models.ItemState.HAVE -> "#7DE6A3"
                dev.boduarelabs.ricettami.models.ItemState.SUB -> "#E8B34B"
                else -> if (ing.optional) "#9A9AA2" else "#FF7A7A"
            }
            body.addView(txt(line, 14f, color))
        }
        if (m.variants.isNotEmpty()) {
            body.addView(txt("\nAlternative dal tuo frigo", 16f, "#FFFFFF", true))
            for (v in m.variants)
                body.addView(txt("• Al posto di ${v.insteadOf} usa ${v.use}", 14f, "#E8B34B"))
        }
        if (m.shopping.isNotEmpty()) {
            body.addView(txt("\nDa comprare", 16f, "#FFFFFF", true))
            for (s in m.shopping)
                body.addView(txt("• ${s.name} ${s.qty.toInt()}${s.unit}", 14f, "#FF7A7A"))
        } else {
            body.addView(txt("\nCe l'hai tutta — niente spesa!", 14f, "#7DE6A3", true))
        }
        body.addView(txt("\nPassi — sfoglia", 16f, "#FFFFFF", true))
        val pager = ViewPager2(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 560)
            adapter = StepAdapter(r.steps)
            // Animazione tra una pagina e l'altra: dissolvenza + zoom.
            setPageTransformer { page, pos ->
                page.alpha = (1 - kotlin.math.abs(pos)).coerceIn(0f, 1f)
                val s = 0.85f + (1 - kotlin.math.abs(pos)) * 0.15f
                page.scaleX = s; page.scaleY = s
            }
        }
        val dots = txt("●".repeat(1), 12f, "#E8B34B").apply { gravity = Gravity.CENTER }
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(p: Int) {
                dots.text = r.steps.indices.joinToString(" ") { if (it == p) "●" else "○" }
            }
        })
        dots.text = r.steps.indices.joinToString(" ") { if (it == 0) "●" else "○" }
        body.addView(pager); body.addView(dots)
        val back = Button(this).apply { text = "← Tutte le ricette" }
        back.setOnClickListener { showList() }
        body.addView(back)
        col.addView(body)
        scroll.addView(col)
        setContentView(scroll)
    }
}
