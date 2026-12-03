import SwiftUI

/// Ricettario nero: foto dei piatti, passi sfogliabili, suggerimenti dal frigo.
@main
struct RicettamiApp: App {
    var body: some Scene {
        WindowGroup { ContentView() }
    }
}

private func dishImage(_ path: String) -> UIImage? {
    let base = (path as NSString).deletingPathExtension
    let name = (base as NSString).lastPathComponent
    if let p = Bundle.main.path(forResource: name, ofType: "jpg", inDirectory: "Dishes") {
        return UIImage(contentsOfFile: p)
    }
    return nil
}

struct ContentView: View {
    @State private var ranked: [MatchResult] = []
    @State private var selected: MatchResult?

    var body: some View {
        ZStack {
            Color(red: 11 / 255, green: 11 / 255, blue: 13 / 255).ignoresSafeArea()
            VStack(alignment: .leading, spacing: 4) {
                Text("RICETTAMI  •  dal tuo frigo (\(pantryCount))")
                    .foregroundColor(Color(red: 232 / 255, green: 179 / 255, blue: 75 / 255))
                    .font(.headline).padding(.horizontal)
                Text("Pietanze in base a quel che hai in casa — se manca qualcosa ti suggerisco un'alternativa.")
                    .foregroundColor(.gray).font(.caption).padding(.horizontal).padding(.bottom, 4)
                List(ranked, id: \.recipe.id) { m in
                    Button { selected = m } label: {
                        HStack(spacing: 14) {
                            if let ui = dishImage(m.recipe.image) {
                                Image(uiImage: ui).resizable().scaledToFill()
                                    .frame(width: 110, height: 110).clipShape(RoundedRectangle(cornerRadius: 12))
                            }
                            VStack(alignment: .leading, spacing: 4) {
                                Text(m.recipe.name).foregroundColor(.white).font(.headline)
                                Text("\(m.matchPercent)%  •  \(m.recipe.timeMin) min")
                                    .foregroundColor(Color(red: 232 / 255, green: 179 / 255, blue: 75 / 255))
                                    .font(.caption.bold())
                                Text(subtitle(m)).foregroundColor(.gray).font(.caption)
                            }
                        }
                        .padding(.vertical, 6)
                    }
                    .listRowBackground(Color(red: 11 / 255, green: 11 / 255, blue: 13 / 255))
                }
                .listStyle(.plain)
                .sheet(item: $selected) { m in RecipeDetailView(match: m) }
                .onAppear(perform: load)
            }
        }
    }

    private var pantryCount: Int { PantryStore().load().count }

    private func subtitle(_ m: MatchResult) -> String {
        if m.missing == 0 && m.half == 0 { return "Ce l'hai tutta!" }
        if let v = m.variants.first { return "Alternativa: al posto di \(v.insteadOf) usa \(v.use)" }
        return "Ti manca: " + m.shopping.prefix(2).map(\.name).joined(separator: ", ")
    }

    private func load() {
        guard let url = Bundle.main.url(forResource: "food_db", withExtension: "json"),
              let db = try? loadFoodDb(url: url) else { return }
        var pantry = PantryStore().load()
        if pantry.isEmpty {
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
    @State private var step = 0

    var body: some View {
        ZStack {
            Color(red: 11 / 255, green: 11 / 255, blue: 13 / 255).ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    if let ui = dishImage(match.recipe.image) {
                        Image(uiImage: ui).resizable().scaledToFill()
                            .frame(height: 320).clipped()
                    }
                    VStack(alignment: .leading, spacing: 8) {
                        Text(match.recipe.name).foregroundColor(.white).font(.largeTitle.bold())
                        Text("\(match.recipe.timeMin) min  •  \(match.recipe.servings) porzioni  •  \(match.recipe.difficulty)  •  \(match.matchPercent)% dal tuo frigo")
                            .foregroundColor(Color(red: 232 / 255, green: 179 / 255, blue: 75 / 255)).font(.caption.bold())
                        Text("Ingredienti").foregroundColor(.white).font(.headline).padding(.top, 8)
                        ForEach(match.recipe.ingredients, id: \.name) { ing in
                            Text(ingLine(ing)).foregroundColor(ingColor(ing)).font(.body)
                        }
                        if !match.variants.isEmpty {
                            Text("Alternative dal tuo frigo").foregroundColor(.white).font(.headline).padding(.top, 8)
                            ForEach(match.variants, id: \.insteadOf) {
                                Text("• Al posto di \($0.insteadOf) usa \($0.use)")
                                    .foregroundColor(Color(red: 232 / 255, green: 179 / 255, blue: 75 / 255))
                            }
                        }
                        if !match.shopping.isEmpty {
                            Text("Da comprare").foregroundColor(.white).font(.headline).padding(.top, 8)
                            ForEach(match.shopping, id: \.name) {
                                Text("• \($0.name) \($0.qty, specifier: "%.0f")\($0.unit)").foregroundColor(.red.opacity(0.85))
                            }
                        } else {
                            Text("Ce l'hai tutta — niente spesa!").foregroundColor(.green).bold().padding(.top, 8)
                        }
                        Text("Passi — sfoglia").foregroundColor(.white).font(.headline).padding(.top, 8)
                        // Pagine dei passi con animazione tra una pagina e l'altra.
                        TabView(selection: $step) {
                            ForEach(Array(match.recipe.steps.enumerated()), id: \.offset) { i, s in
                                VStack(spacing: 8) {
                                    Text("Passo \(i + 1) di \(match.recipe.steps.count)")
                                        .foregroundColor(Color(red: 232 / 255, green: 179 / 255, blue: 75 / 255)).font(.caption.bold())
                                    Text(s).foregroundColor(.white).font(.title3).multilineTextAlignment(.center)
                                }
                                .frame(maxWidth: .infinity, minHeight: 220)
                                .tag(i)
                            }
                        }
                        .tabViewStyle(.page(indexDisplayMode: .always))
                        .frame(height: 260)
                    }
                    .padding(.horizontal)
                }
                .padding(.bottom, 32)
            }
        }
    }

    private func state(_ name: String) -> ItemState { match.states[name] ?? .missing }

    private func ingLine(_ ing: RecipeIngredient) -> String {
        switch state(ing.name) {
        case .have: return "✓ \(ing.name) \(ing.qty, specifier: "%.0f")\(ing.unit)"
        case .sub:
            let use = match.variants.first(where: { $0.insteadOf == ing.name })?.use ?? "?"
            return "≈ \(ing.name) → usa \(use)"
        case .missing:
            return "✕ \(ing.name) \(ing.qty, specifier: "%.0f")\(ing.unit)" + (ing.optional ? " (facoltativo)" : "")
        }
    }

    private func ingColor(_ ing: RecipeIngredient) -> Color {
        switch state(ing.name) {
        case .have: return .green.opacity(0.85)
        case .sub: return Color(red: 232 / 255, green: 179 / 255, blue: 75 / 255)
        case .missing: return ing.optional ? .gray : .red.opacity(0.85)
        }
    }
}

extension MatchResult: Identifiable {
    public var id: String { recipe.id }
}
