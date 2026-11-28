# KitBot (Fabric 1.21.11)

Mod kliencki: co 65 s (zmienne w GUI) wykonuje cykl:

1. `/kit` -> okno **ZESTAWY** -> klik slot 12 (beczka)
2. okno **PODGLAD ZESTAWU** -> klik slot 50 (zielony item)
3. shift-klik: zlote jabłka (refy), zaklete jabłka (koxy), perly -> ekwipunek, zamkniecie okna
4. `/sklep` -> okno **SKLEP** (3 rzedy) -> klik slot 11 (sztabka zlota)
5. okno **SKLEP** (6 rzedow) -> shift + PPM na refach, koxach i perlach z ekwipunku, zamkniecie okna

**GUI: klawisz `J`** (do zmiany w ustawieniach sterowania). Bot po starcie gry jest wylaczony.

## Config
`config/kitbot.json` - sloty, tytuly okien, komendy, lista itemow, opoznienia.

## Budowanie
- GitHub: push, a workflow *build* sam zbuduje `.jar` (zakladka Actions -> Artifacts).
- Lokalnie: JDK 21 + Gradle 8.14+, `gradle build`, jar w `build/libs/`.

Uwaga: uzywanie automatow moze lamac regulamin serwera i skonczyc sie banem.
