# Auto Dripstone (Fabric 1.21.4)

Mod kliencki: otwiera klapę, gdy inny gracz stoi pod wiszącym dripstone.

## Pułapka (od góry)
1. Drewniana klapa w **dolnej połowie** bloku, zamknięta.
2. Pod nią wiszący pointed dripstone (stalaktyt).
3. Pod nim samo powietrze, a niżej przeciwnik.

Im wyżej i im dłuższy stalaktyt, tym większe obrażenia.

## Użycie
- `R` włącza i wyłącza (domyślnie wyłączony).
- Stój do ok. 4,5 kratki od klapy i nie kucaj.
- Reaguje na każdego innego gracza, także znajomych.
- Po zrzuceniu pułapkę ustawiasz ponownie ręcznie.

Używaj tylko na serwerach, które na to pozwalają.

## Budowanie
Wrzuć pliki na GitHub. W zakładce **Actions** pobierz artefakt `auto-dripstone`.
Lokalnie (JDK 21, Gradle 8.12): `gradle build`, plik `.jar` będzie w `build/libs/`.

Do folderu `mods` potrzebne są też Fabric Loader i Fabric API.
