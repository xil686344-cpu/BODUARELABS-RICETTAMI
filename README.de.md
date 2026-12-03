[🇬🇧 English](README.md) · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · [🇫🇷 Français](README.fr.md) · 🇩🇪 **Deutsch**

# RICETTAMI

![RICETTAMI-Demo: Kühlschrank und Rezepte nach Maß](docs/demo-ricettami-de.gif)

Der Kühlschrank-Retter gegen Verschwendung: empfiehlt Rezepte aus den Zutaten,
die du wirklich zu Hause hast, mit Varianten wenn etwas fehlt.
Schwarze Kochbuch-Optik: Fotos der Gerichte, Schritte einzeln erklärt mit
Animation zwischen den Seiten, und Status jeder Zutat (hast du ✓ /
Ersatz ≈ / fehlt ✕).

![Rezepte nach Maß in RICETTAMI](docs/screenshot-ricettami-de.png)

## Funktionsweise

1. Deklariere, was im Kühlschrank ist (mit Ablaufdaten).
2. Die Engine findet Rezepte mit max. Abdeckung und min. Einkauf.
3. Fehlt eine Zutat, aber du hast den Ersatz, schlägt sie die **Variante** vor.
4. Bald ablaufende Zutaten schieben ihre Rezepte nach oben.
5. Die Einkaufsliste ist nur das, was wirklich fehlt.

## Die Versionen

- **Android** (`android/`) : Kotlin-App, Vorrat in Datei, gleiche Engine, JVM-Tests.
- **iOS** (`ios/`) : Swift/SwiftUI-App, gleiche Engine, XCTest-Tests.
- Gemeinsame Daten: `shared/food_db.json` (20 Rezepte, ehrliche Ersetzungen).
- Vertrag der Engine: `docs/MATCHING.md`. DB-Check in CI.

## Schnellstart

- Android: öffne `android/` in Android Studio und drücke Run.
- iOS: öffne `ios/` in Xcode (iOS 17+) und starte auf einem echten iPhone.
- Engine-Tests (Android): `./gradlew :app:testDebugUnitTest`.
- DB-Check: `python tools/check_db.py`.

## Ehrliche Grenzen

Die Engine hat Unit-Tests, aber der echte Beweis ist deine Küche:
füge deine Familienrezepte in `shared/food_db.json` hinzu.

## Monterey auf Mac Pro 2013 (Trashcan): TIPPS und WORKAROUNDS

Gedacht für diesen Mac: **Mac Pro 2013 (MacPro6,1, Trashcan) — 6-Kern-Xeon, 64 GB RAM, doppelte AMD FirePro D500 — mit macOS Monterey (12.x)**, dem letzten offiziellen macOS für dieses Gerät. Catalina wird weiterhin unterstützt: unten zusätzliche Hinweise für Monterey.

- **PC auf Monterey**: `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` mit Intel-Python von python.org; Tests laufen ohne Netz.
- **Android**: Mit Android Studio bauen (Version mit Monterey-Support — Java/JBR inklusive, kein JDK nötig).
- **WORKAROUND iOS**: `ios/` braucht Xcode (max. 14.2 auf Monterey): Für persönlichen Sideload OK, neueste APIs fehlen — sonst die `pc/`-Version nutzen.

## Lizenz

MIT — siehe `LICENSE`.

<p align="center">BoduareLabs ©</p>
