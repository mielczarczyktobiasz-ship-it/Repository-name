# AutoBoat (Fabric 1.21.4)

Gotowy projekt moda do Minecrafta 1.21.4 (Fabric) do automatycznego sterowania lodka po nagranej trasie.

## Jak skompilowac do pliku .jar?
1. Rozpakuj ten plik `.zip` do wybranego folderu.
2. Otworz **IntelliJ IDEA** (Community lub Ultimate) -> `Open` -> wybierz plik `build.gradle`.
3. Poczekaj, az program pobierze biblioteki (Gradle sync).
4. W prawym panelu **Gradle** uruchom zadanie: `autoboat -> Tasks -> build -> build` (lub w terminalu wpisz `gradle build` / `./gradlew build`, jesli uzywasz wrappera).
5. Gotowy plik `.jar` znajdziesz w folderze `build/libs/`. Wrzuć go do folderu `mods` razem z **Fabric API** na wersji 1.21.4.

## Sterowanie w grze
- **`G`** — rozpoczyna / konczy nagrywanie trasy (przejedz tor raz recznie w lodce).
- **`R`** — wlacza / wylacza autopilota.

Uwaga: Uzywaj moda wylacznie na wlasnym swiecie singleplayer lub serwerach, gdzie regulamin na to pozwala.
