🇬🇧 **English** · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · [🇫🇷 Français](README.fr.md) · [🇩🇪 Deutsch](README.de.md)

# RICETTAMI

![RICETTAMI demo: fridge and tailored recipes](docs/demo-ricettami-en.gif)

The fridge-cleaner against food waste: it suggests recipes based on the
ingredients you actually have at home, with variants when something is missing.
Black cookbook UI: dish photos, step-by-step pages with animated transitions,
and per-ingredient states (have ✓ / swap ≈ / missing ✕).

![Tailored recipes in RICETTAMI](docs/screenshot-ricettami-en.png)

## How it works

1. Declare what is in your fridge (with expiry dates).
2. The engine finds recipes with top coverage and least shopping.
3. If an ingredient is missing but you hold its substitute, it offers the **variant**.
4. Expiring ingredients push their recipes up the ranking.
5. The shopping list is only what is truly missing.

## The builds

- **Android** (`android/`): Kotlin app, file-based pantry, same engine, JVM unit tests.
- **iOS** (`ios/`): Swift/SwiftUI app, same engine, XCTest tests.
- Shared data: `shared/food_db.json` (20 recipes, honest substitutions).
- Engine contract: `docs/MATCHING.md`. DB check runs in CI.

## Quickstart

- Android: open `android/` in Android Studio and press Run.
- iOS: open `ios/` in Xcode (iOS 17+) and run on a real iPhone.
- Engine tests (Android): `./gradlew :app:testDebugUnitTest`.
- DB check: `python tools/check_db.py`.

## Honest limits

The engine is unit-tested, but the real proof is your kitchen:
add your family recipes to `shared/food_db.json`.

## Monterey on Mac Pro 2013 (Trashcan): TIPS and WORKAROUNDS

Written for this Mac: **Mac Pro 2013 (MacPro6,1, Trashcan) — 6-core Xeon, 64 GB RAM, dual AMD FirePro D500 — running macOS Monterey (12.x)**, the last official macOS for this machine. Catalina is still supported: below are extra notes for Monterey.

- **PC on Monterey**: `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` with python.org Intel Python; tests run with no network.
- **Android**: build with Android Studio (a version that still supports Monterey — it bundles Java/JBR, no JDK to install).
- **WORKAROUND iOS**: `ios/` needs Xcode (max 14.2 on Monterey): fine for personal sideload, newest APIs missing — otherwise use the `pc/` version.

## License

MIT — see `LICENSE`.

<p align="center">BoduareLabs ©</p>

## Linea base di pensiero — metodo "Ruoli, non contenitori" (2026-12-26)
Vedi `METODO-LINEA-BASE.md` nella root di questa repo (testo completo, 8 fasi).
Attivala con: "applica la linea base" / "brainstorming vero" / "non e' il massimo".
Regola: classifica prima i vincoli (H hard / E engineering / C convenzionale / I ignoto), separa i ruoli dai contenitori, prototipo minimo con soglia scritta prima. Ogni "impossibile" va datato: "impossibile con [strumenti] al [data]".
