import SwiftUI

/// Shell: dispensa dimostrativa, classifica ricette, dettaglio con varianti.
@main
struct RicettamiApp: App {
    var body: some Scene {
        WindowGroup { ContentView() }
    }
}

struct ContentView: View {
    @State private var ranked: [MatchResult] = []
    @State private var selected: MatchResult?

    var body: some View {
        NavigationStack {
            List(ranked, id: \.recipe.id) { m in
                Button {
                    selected = m
                } label: {
                    HStack {
                        Text("\(m.matchPercent)%").bold().frame(width: 56, alignment: .leading)
                        VStack(alignment: .leading) {
                            Text(m.recipe.name)
                            Text("\(m.recipe.timeMin) min" + (m.variants.isEmpty ? "" : " · variante"))
                                .font(.caption).foregroundStyle(.secondary)
                        }
                    }
                }
            }
            .navigationTitle("RICETTAMI")
            .sheet(item: $selected) { m in RecipeDetailView(match: m) }
            .onAppear(perform: load)
        }
    }

    private func load() {
        guard let url = Bundle.main.url(forResource: "food_db", withExtension: "json"),
              let db = try? loadFoodDb(url: url) else { return }
        var pantry = PantryStore().load()
        if pantry.isEmpty {
            // Dispensa di esempio al primo avvio.
            for n in ["spaghetti", "aglio", "olio evo", "peperoncino",
                      "uova", "pancetta", "pecorino", "mozzarella", "pomodori"] {
                pantry[n] = PantryItem(name: n, qty: 1, unit: "", expiry: nil)
            }
            pantry["mozzarella"] = PantryItem(name: "mozzarella", qty: 2, unit: "pezzi", expiry: "2026-12-05")
            pantry["pomodori"] = PantryItem(name: "pomodori", qty: 4, unit: "pezzi", expiry: "2026-12-04")
        }
        ranked = Matcher.match(pantry: pantry, db: db)
    }
}

struct RecipeDetailView: View {
    let match: MatchResult

    var body: some View {
        List {
            Section { Text("\(match.matchPercent)% compatibile — \(match.recipe.timeMin) min") }
            if !match.variants.isEmpty {
                Section("Varianti") {
                    ForEach(match.variants, id: \.insteadOf) {
                        Text("Al posto di \($0.insteadOf) usa \($0.use)")
                    }
                }
            }
            if !match.shopping.isEmpty {
                Section("Da comprare") {
                    ForEach(match.shopping, id: \.name) {
                        Text("\($0.name) \($0.qty, specifier: "%.0f")\($0.unit)")
                    }
                }
            } else {
                Section { Text("Ce l'hai tutta!") }
            }
            Section("Passi") {
                ForEach(Array(match.recipe.steps.enumerated()), id: \.offset) { i, s in
                    Text("\(i + 1). \(s)")
                }
            }
        }
        .navigationTitle(match.recipe.name)
    }
}

extension MatchResult: Identifiable {
    public var id: String { recipe.id }
}
