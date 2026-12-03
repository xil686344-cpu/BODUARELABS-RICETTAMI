# RICETTAMI — consegne per la prossima IA

Pulisci-frigo anti-spreco: consiglia ricette in base a ciò che hai in casa,
con varianti per sostituzione e lista spesa solo del mancante. Android + iOS,
tutto locale.

## Requisiti principali

- Dispensa con quantità e scadenze, modificabile a mano.
- Classifica per copertura (pochi mancanti prima), varianti da sostituzioni
  presenti, boost anti-spreco per scadenze entro 3 giorni.
- Mai promettere cene col 50% degli ingredienti mancanti: sotto soglia,
  le ricette scendono in fondo con la spesa chiara.
- Database ricette condiviso e validato in CI (`tools/check_db.py`).

## Priorità di implementazione

1. Motore + unit test su entrambe le piattaforme (fatto, contratto in MATCHING.md).
2. Android: selettore scadenze con date picker, lista spesa esportabile.
3. iOS: notifiche "usa il X prima del Y", widget lista spesa.
4. Foto ingredienti: valutare riconoscimento da camera solo on-device.
5. Allargare il DB oltre le 20 ricette solo con validazione CI verde.

Non dichiarare l'app "pronta" finché non è provata cucinando davvero:
dispensa vera, scadenze vere, cena vera.
