import XCTest
@testable import Ricettami

/// Il motore decide come dice docs/MATCHING.md.
final class MatcherTests: XCTestCase {
    private func carbonara() -> Recipe {
        Recipe(id: "carbonara", name: "Carbonara", timeMin: 25, servings: 2,
               difficulty: "facile", tags: [],
               ingredients: [
                RecipeIngredient(name: "rigatoni", qty: 320, unit: "g", optional: false),
                RecipeIngredient(name: "guanciale", qty: 150, unit: "g", optional: false),
                RecipeIngredient(name: "uova", qty: 3, unit: "pezzi", optional: false),
                RecipeIngredient(name: "pecorino", qty: 50, unit: "g", optional: false),
                RecipeIngredient(name: "pepe", qty: 1, unit: "q.b.", optional: false),
               ], steps: ["x"])
    }

    private var subs: [String: [String]] {
        ["guanciale": ["pancetta"], "pecorino": ["parmigiano"]]
    }

    private func day(_ iso: String) -> Date {
        ISO8601DateFormatter().date(from: iso + "T00:00:00Z")!
    }

    private func pantry(_ names: [String]) -> [String: PantryItem] {
        Dictionary(uniqueKeysWithValues: names.map {
            ($0, PantryItem(name: $0, qty: 1, unit: "", expiry: nil))
        })
    }

    func testFullPantryIs100Percent() {
        let m = Matcher.score(recipe: carbonara(),
                              pantry: pantry(["rigatoni", "guanciale", "uova", "pecorino", "pepe"]),
                              substitutes: subs, today: day("2026-12-03"))
        XCTAssertEqual(m.matchPercent, 100)
        XCTAssertEqual(m.missing, 0)
        XCTAssertTrue(m.shopping.isEmpty)
    }

    func testSubstituteCountsHalf() {
        let m = Matcher.score(recipe: carbonara(),
                              pantry: pantry(["rigatoni", "pancetta", "uova", "pecorino", "pepe"]),
                              substitutes: subs, today: day("2026-12-03"))
        XCTAssertEqual(m.states["guanciale"], .sub)
        XCTAssertEqual(m.matchPercent, 90)
        XCTAssertEqual(m.variants.first?.use, "pancetta")
    }

    func testExpiringItemsBoostWaste() {
        var p = pantry(["rigatoni", "guanciale", "uova", "pecorino", "pepe"])
        p["guanciale"] = PantryItem(name: "guanciale", qty: 1, unit: "g", expiry: "2026-12-04")
        let m = Matcher.score(recipe: carbonara(), pantry: p,
                              substitutes: subs, today: day("2026-12-03"))
        XCTAssertEqual(m.waste, 1)
    }
}
