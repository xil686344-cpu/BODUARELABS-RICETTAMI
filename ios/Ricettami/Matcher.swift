import Foundation

/// Motore pulisci-frigo. Puro e testabile: oggi è un parametro. Spec: docs/MATCHING.md.
public enum Matcher {
    public static func match(pantry: [String: PantryItem], db: FoodDb,
                             today: Date = Date()) -> [MatchResult] {
        db.recipes.map { score(recipe: $0, pantry: pantry,
                              substitutes: db.substitutes, today: today) }
            .sorted {
                if $0.missing != $1.missing { return $0.missing < $1.missing }
                if $0.half != $1.half { return $0.half < $1.half }
                if $0.waste != $1.waste { return $0.waste > $1.waste }
                return $0.recipe.timeMin < $1.recipe.timeMin
            }
    }

    public static func score(recipe: Recipe, pantry: [String: PantryItem],
                             substitutes: [String: [String]], today: Date) -> MatchResult {
        var states: [String: ItemState] = [:]
        var variants: [Variant] = []
        var have = 0
        var half = 0
        var waste = 0
        let cal = Calendar.current
        for ing in recipe.ingredients {
            if let item = pantry[ing.name] {
                states[ing.name] = .have
                if !ing.optional {
                    have += 1
                    if let exp = item.expiry,
                       let date = ISO8601DateFormatter().date(from: exp + "T00:00:00Z") {
                        let days = cal.dateComponents([.day], from: today, to: date).day ?? 99
                        if days >= 0 && days <= 3 { waste += 1 }
                    }
                }
            } else if !ing.optional {
                if let sub = substitutes[ing.name]?.first(where: { pantry[$0] != nil }) {
                    states[ing.name] = .sub
                    variants.append(Variant(insteadOf: ing.name, use: sub))
                    half += 1
                } else {
                    states[ing.name] = .missing
                }
            }
        }
        let total = max(1, recipe.ingredients.filter { !$0.optional }.count)
        let missing = total - have - half
        let percent = Int((Double(have) + 0.5 * Double(half)) / Double(total) * 100.0)
        let shopping = recipe.ingredients.filter {
            !$0.optional && states[$0.name] == .missing
        }
        return MatchResult(recipe: recipe, states: states, variants: variants,
                           shopping: shopping, matchPercent: percent,
                           waste: waste, missing: missing, half: half)
    }
}
