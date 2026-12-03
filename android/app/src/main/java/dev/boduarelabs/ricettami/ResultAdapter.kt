package dev.boduarelabs.ricettami

import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.boduarelabs.ricettami.models.MatchResult

class ResultAdapter(
    private val items: List<MatchResult>,
    private val onTap: (MatchResult) -> Unit,
) : RecyclerView.Adapter<ResultAdapter.Holder>() {
    class Holder(val view: TextView) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = TextView(parent.context).apply {
            textSize = 17f
            setPadding(32, 28, 32, 28)
        }
        return Holder(v)
    }

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val m = items[pos]
        val flag = if (m.variants.isNotEmpty()) " (variante)" else ""
        h.view.text = "${m.matchPercent}% — ${m.recipe.name} (${m.recipe.timeMin} min)$flag"
        h.view.setOnClickListener { onTap(m) }
    }

    override fun getItemCount() = items.size
}
