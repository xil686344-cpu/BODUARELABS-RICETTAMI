import Foundation

/// Dispensa su JSON nei Documenti. Solo disco locale, niente rete.
public final class PantryStore {
    private let file: URL

    public init(file: URL? = nil) {
        let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        self.file = file ?? dir.appendingPathComponent("pantry.json")
    }

    public func load() -> [String: PantryItem] {
        guard let data = try? Data(contentsOf: file),
              let items = try? JSONDecoder().decode([PantryItem].self, from: data) else {
            return [:]
        }
        return Dictionary(uniqueKeysWithValues: items.map { ($0.name, $0) })
    }

    public func save(_ pantry: [String: PantryItem]) {
        try? JSONEncoder().encode(Array(pantry.values)).write(to: file)
    }
}
