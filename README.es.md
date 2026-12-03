[🇬🇧 English](README.md) · [🇮🇹 Italiano](README.it.md) · 🇪🇸 **Español** · [🇫🇷 Français](README.fr.md) · [🇩🇪 Deutsch](README.de.md)

# RICETTAMI

![Demostración de RICETTAMI: nevera y recetas a medida](docs/demo-ricettami-es.gif)

El limpia-neveras contra el desperdicio: te sugiere recetas con los
ingredientes que tienes de verdad en casa, con variantes si falta algo.
Interfaz de recetario negro: fotos de los platos, pasos uno por uno con
animación entre páginas y estado de cada ingrediente (tienes ✓ /
alternativa ≈ / falta ✕).

![Recetas a medida en RICETTAMI](docs/screenshot-ricettami-es.png)

## Cómo funciona

1. Declara lo que tienes en la nevera (con caducidades).
2. El motor encuentra las recetas con máxima cobertura y mínima compra.
3. Si falta un ingrediente pero tienes el sustituto, propone la **variante**.
4. Los ingredientes por caducar impulsan sus recetas hacia arriba.
5. La lista de la compra es solo lo que falta de verdad.

## Las versiones

- **Android** (`android/`): app Kotlin, despensa en archivo, mismo motor, pruebas JVM.
- **iOS** (`ios/`): app Swift/SwiftUI, mismo motor, pruebas XCTest.
- Datos comunes: `shared/food_db.json` (20 recetas, sustituciones honestas).
- Contrato del motor: `docs/MATCHING.md`. Control de la BD en CI.

## Inicio rápido

- Android: abre `android/` en Android Studio y pulsa Run.
- iOS: abre `ios/` en Xcode (iOS 17+) y ejecuta en un iPhone real.
- Pruebas del motor (Android): `./gradlew :app:testDebugUnitTest`.
- Control de la BD: `python tools/check_db.py`.

## Límites honestos

El motor tiene pruebas unitarias, pero la prueba real es tu cocina:
añade tus recetas familiares a `shared/food_db.json`.

## Monterey en Mac Pro 2013 (Trashcan): TIPS y SOLUCIONES

Pensado para este Mac: **Mac Pro 2013 (MacPro6,1, Trashcan) — Xeon de 6 núcleos, 64 GB de RAM, doble AMD FirePro D500 — con macOS Monterey (12.x)**, el último macOS oficial para esta máquina. Catalina sigue siendo compatible: abajo hay notas adicionales para Monterey.

- **PC en Monterey**: `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` con Python Intel de python.org; los tests corren sin red.
- **Android**: compila con Android Studio (versión que aún soporte Monterey — ya trae Java/JBR, nada que instalar).
- **WORKAROUND iOS**: `ios/` necesita Xcode (máx. 14.2 en Monterey): vale para sideload personal, faltan las API más nuevas — si no, usa la versión `pc/`.

## Licencia

MIT — ver `LICENSE`.

<p align="center">BoduareLabs ©</p>
