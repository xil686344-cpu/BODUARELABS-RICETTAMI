import Foundation

/// Catalogo, ricette e dispensa. Spec: docs/MATCHING.md.
public struct RecipeIngredient: Codable {
    public let name: String
    public let qty: Double
    public let unit: String
    public let optional: Bool
}

public struct Recipe: Codable {
    public let id: String
    public let name: String
    public let timeMin: Int
    public let servings: Int
    public let difficulty: String
    public let tags: [String]
    public let ingredients: [RecipeIngredient]
    public let steps: [String]
    /// Foto del piatto, es. "dishes/carbonara.jpg" (cartella Dishes nel bundle).
    public let image: String

    private enum CodingKeys: String, CodingKey {
        case id, name, servings, difficulty, tags, ingredients, steps, image
        case timeMin = "time_min"
    }
}

public struct PantryItem: Codable {
    public let name: String
    public let qty: Double
    public let unit: String
    /// ISO YYYY-MM-DD oppure nil.
    public let expiry: String?
}

public enum ItemState { case have, sub, missing }

public struct Variant { public let insteadOf: String; public let use: String }

public struct MatchResult {
    public let recipe: Recipe
    public let states: [String: ItemState]
    public let variants: [Variant]
    public let shopping: [RecipeIngredient]
    public let matchPercent: Int
    public let waste: Int
    public let missing: Int
    public let half: Int
}

public struct FoodDb {
    public let substitutes: [String: [String]]
    public let recipes: [Recipe]
}

/// Legge shared/food_db.json dal bundle. Niente rete, mai.
public func loadFoodDb(url: URL) throws -> FoodDb {
    struct Raw: Codable {
        struct Ing: Codable { let name: String; let substitutes: [String] }
        let ingredients: [Ing]
        let recipes: [Recipe]
    }
    let raw = try JSONDecoder().decode(Raw.self, from: Data(contentsOf: url))
    var subs: [String: [String]] = [:]
    for i in raw.ingredients { subs[i.name] = i.substitutes }
    return FoodDb(substitutes: subs, recipes: raw.recipes)
}
