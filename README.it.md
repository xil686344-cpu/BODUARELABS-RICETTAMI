[🇬🇧 English](README.md) · 🇮🇹 **Italiano** · [🇪🇸 Español](README.es.md) · [🇫🇷 Français](README.fr.md) · [🇩🇪 Deutsch](README.de.md)

# RICETTAMI

![Demo di RICETTAMI: frigo e ricette su misura](docs/demo-ricettami-it.gif)

Il pulisci-frigo anti-spreco: ti consiglia ricette in base agli ingredienti
che hai davvero in casa, con varianti quando manca qualcosa.
Grafica ricettario nero: foto dei piatti, passi spiegati uno per uno con
animazione tra le pagine, e stato di ogni ingrediente (ce l'hai ✓ /
alternativa ≈ / manca ✕).

![Ricette su misura in RICETTAMI](docs/screenshot-ricettami-it.png)

## Come funziona

1. Dichiari cosa hai in frigo (con scadenze).
2. Il motore trova le ricette con copertura massima e meno spesa.
3. Se manca un ingrediente ma hai il sostituto, propone la **variante**.
4. Gli ingredienti in scadenza spingono in alto le loro ricette.
5. La lista della spesa è solo ciò che manca davvero.

## Le tre versioni

- **Android** (`android/`): app Kotlin, dispensa su file, stesso motore, unit test JVM.
- **iOS** (`ios/`): app Swift/SwiftUI, stesso motore, test XCTest.
- Dati comuni: `shared/food_db.json` (20 ricette, sostituzioni oneste).
- Contratto del motore: `docs/MATCHING.md`. Controllo DB in CI.

## Avvio rapido

- Android: apri `android/` in Android Studio e premi Run.
- iOS: apri `ios/` in Xcode (iOS 17+) ed esegui su iPhone vero.
- Test motore Android: `./gradlew :app:testDebugUnitTest`.
- Controllo DB: `python tools/check_db.py`.

## Limiti onesti

Il motore è testato con unit test, ma la prova vera è la tua cucina:
aggiungi le tue ricette di famiglia in `shared/food_db.json`.

## Monterey su Mac Pro 2013 (Trashcan): TIPS e WORKAROUND

Pensato per questo Mac: **Mac Pro 2013 (MacPro6,1, Trashcan) — Xeon 6-core, 64 GB di RAM, doppia AMD FirePro D500 — con macOS Monterey (12.x)**, l'ultimo macOS ufficiale per questa macchina. Catalina resta supportata: sotto trovi note aggiuntive per Monterey.

- **PC su Monterey**: `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` con Python python.org Intel; i test girano senza rete.
- **Android**: compila con Android Studio (versione che supporta ancora Monterey — include già Java/JBR, niente JDK da installare).
- **WORKAROUND iOS**: per `ios/` serve Xcode (max 14.2 su Monterey): ok per sideload personale, le API nuovissime mancano — in alternativa usa la versione `pc/`.

## Licenza

MIT — vedi `LICENSE`.

<p align="center">BoduareLabs ©</p>
