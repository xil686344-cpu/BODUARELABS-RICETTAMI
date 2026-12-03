"""Controllo coerenza di shared/food_db.json. Solo stdlib, gira in CI."""
import json
import sys
from pathlib import Path

db = json.loads((Path(__file__).resolve().parent.parent / "shared" / "food_db.json").read_text(encoding="utf-8"))
errors: list[str] = []

catalog = {i["name"]: i for i in db["ingredients"]}
if len(catalog) != len(db["ingredients"]):
    errors.append("ingredienti duplicati nel catalogo")

for sub_list in [i.get("substitutes", []) for i in db["ingredients"]]:
    for s in sub_list:
        if s not in catalog:
            errors.append(f"sostituto sconosciuto: {s}")

seen_ids: set[str] = set()
for r in db["recipes"]:
    for field in ["id", "name", "time_min", "servings", "ingredients", "steps", "image"]:
        if field not in r:
            errors.append(f"ricetta {r.get('id', '?')}: manca {field}")
    if not r.get("steps"):
        errors.append(f"ricetta {r.get('id', '?')}: passi vuoti")
    img = Path(__file__).resolve().parent.parent / "android" / "app" / "src" / "main" / "assets" / r.get("image", "")
    if not str(r.get("image", "")).startswith("dishes/") or not img.is_file():
        errors.append(f"ricetta {r.get('id', '?')}: immagine mancante {r.get('image', '')}")
    if r["id"] in seen_ids:
        errors.append(f"id duplicato: {r['id']}")
    seen_ids.add(r["id"])
    for ing in r.get("ingredients", []):
        if ing["name"] not in catalog:
            errors.append(f"ricetta {r['id']}: ingrediente sconosciuto {ing['name']}")
        if ing.get("qty", 0) <= 0:
            errors.append(f"ricetta {r['id']}: qty non valida per {ing['name']}")

if errors:
    print("food_db KO:")
    for e in errors:
        print(" -", e)
    sys.exit(1)
print(f"food_db OK: {len(catalog)} ingredienti, {len(db['recipes'])} ricette.")
