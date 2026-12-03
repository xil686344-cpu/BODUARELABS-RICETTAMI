[🇬🇧 English](README.md) · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · 🇫🇷 **Français** · [🇩🇪 Deutsch](README.de.md)

# RICETTAMI

![Démo de RICETTAMI : frigo et recettes sur mesure](docs/demo-ricettami-fr.gif)

Le vide-frigo anti-gaspillage : il suggère des recettes avec les ingrédients
que tu as vraiment chez toi, avec variantes quand il manque quelque chose.
Interface livre de cuisine noir : photos des plats, étapes une par une avec
animation entre les pages, et état de chaque ingrédient (tu l'as ✓ /
alternative ≈ / manque ✕).

![Recettes sur mesure dans RICETTAMI](docs/screenshot-ricettami-fr.png)

## Fonctionnement

1. Déclare ce qu'il y a dans ton frigo (avec dates limites).
2. Le moteur trouve les recettes à couverture max et courses min.
3. S'il manque un ingrédient mais que tu as son substitut, il propose la **variante**.
4. Les ingrédients proches de la date poussent leurs recettes vers le haut.
5. La liste de courses n'est que ce qui manque vraiment.

## Les versions

- **Android** (`android/`) : app Kotlin, garde-manger en fichier, même moteur, tests JVM.
- **iOS** (`ios/`) : app Swift/SwiftUI, même moteur, tests XCTest.
- Données communes : `shared/food_db.json` (20 recettes, substitutions honnêtes).
- Contrat du moteur : `docs/MATCHING.md`. Contrôle de la BD en CI.

## Démarrage rapide

- Android : ouvre `android/` dans Android Studio et lance Run.
- iOS : ouvre `ios/` dans Xcode (iOS 17+) et exécute sur un vrai iPhone.
- Tests du moteur (Android) : `./gradlew :app:testDebugUnitTest`.
- Contrôle de la BD : `python tools/check_db.py`.

## Limites honnêtes

Le moteur a des tests unitaires, mais la vraie preuve c'est ta cuisine :
ajoute tes recettes de famille dans `shared/food_db.json`.

## Monterey sur Mac Pro 2013 (Trashcan) : TIPS et SOLUTIONS

Pensé pour ce Mac : **Mac Pro 2013 (MacPro6,1, Trashcan) — Xeon 6 cœurs, 64 Go de RAM, double AMD FirePro D500 — sous macOS Monterey (12.x)**, le dernier macOS officiel pour cette machine. Catalina reste pris en charge : ci-dessous des notes pour Monterey.

- **PC sur Monterey** : `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` avec Python Intel de python.org ; les tests tournent sans réseau.
- **Android** : compile avec Android Studio (version supportant encore Monterey — Java/JBR inclus, rien à installer).
- **WORKAROUND iOS** : `ios/` exige Xcode (max 14.2 sur Monterey) : OK pour sideload perso, les toutes dernières API manquent — sinon utilise la version `pc/`.

## Licence

MIT — voir `LICENSE`.

<p align="center">BoduareLabs ©</p>
