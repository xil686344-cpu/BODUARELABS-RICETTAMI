# RICETTAMI — come il motore sceglie (contratto unico Android + iOS)

## Input

- Dispensa: `{nome_ingrediente → (quantità, scadenza?)}`. La scadenza è una data
  ISO (`YYYY-MM-DD`) o assente. `oggi` è sempre iniettabile (test!).
- Ricette: `shared/food_db.json`. Ogni ingrediente ha `optional` (default false).
  Ogni ricetta ha `image` (es. `"dishes/carbonara.jpg"`) + `steps` non vuoti.

## Foto dei piatti (bundled, niente rete)

- Sorgenti: `assets/dishes/*.jpg` (20 foto stile ricettario, fondo scuro).
- Android: copia in `android/app/src/main/assets/dishes/`, carica con
  `assets.open(recipe.image)`.
- iOS: copia in `ios/Ricettami/Dishes/`, aggiungi la cartella al target
  Xcode e carica con `Bundle.main.path(forResource:ofType:inDirectory:)`.
- CI (`tools/check_db.py`): fallisce se `image` manca o il file non esiste.

## Regola di stato (identica ovunque)

Per ogni ingrediente non-opzionale della ricetta:

- **HAVE** se in dispensa.
- **SUB** se manca ma un suo sostituto (da `substitutes`) è in dispensa.
- **MISSING** altrimenti. Gli opzionali mancanti non penalizzano mai.

`missing` = n. MISSING · `half` = n. SUB · `have` = n. HAVE.
`coverage = (have + 0.5 × half) / totale_non_opzionali` → percentuale arrotondata.

## Anti-spreco

`waste` = n. ingredienti HAVE in scadenza entro 3 giorni (`0 ≤ scadenza − oggi ≤ 3`).
Le ricette che svuotano il frigo salgono in classifica.

## Ordinamento (identico ovunque)

1. `missing` crescente — prima chi richiede meno spesa.
2. `half` crescente — poi chi chiede meno varianti.
3. `waste` decrescente — poi chi salva più scadenze.
4. `time_min` crescente — a pari merito, la più veloce.

## Varianti e spesa

- Ogni SUB genera una variante: "Al posto di X usa Y" (primo sostituto presente).
- La lista spesa di una ricetta = MISSING con quantità della ricetta.

## Onestà

Copertura 100% = "ce l'hai tutta". Sotto il 50% la ricetta scende in fondo:
mai promessa una cena con metà ingredienti mancanti.
