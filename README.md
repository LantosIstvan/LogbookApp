# Logbook App (Android)

Pilóta napló alkalmazás, amellyel **repüléseket**, **lajstromozott gépeket** és **profiladatokat** lehet nyilvántartani. Az app Room alapú lokális adatbázist használ, Material Design felülettel és Jetpack Navigation keretrendszerrel.

## Fő funkciók

- **Napló (Logbook):** repülések listázása, rendezés „Legújabb / Legrégebbi” szerint, összesített repült idő megjelenítése.
- **Új repülés rögzítése:** gép kiválasztása, induló/érkező repülőtér, időpontok, ATO, oktató pilóta stb. mezők. Az időtartam automatikus számítása.
- **Lajstrom (Aircrafts):** repülőgépek felvitele (lajstrom, típus, modell), szerkesztése és – ha nincs hivatkozott repülés – törlése.
- **Profil:** személyes adatok (név, születési dátum, elérhetőségek, profilkép URI) kezelése.

A főbb könyvtárak/függőségek verzióit a `gradle/libs.versions.toml` határozza meg.

## Fordítás és futtatás

Android Studio-ból:

1. `File > Open...` és válaszd ki a projekt gyökerét.
2. Várd meg a szinkront, majd válaszd ki a **app** modult és egy futtatási eszközt/emulátort.
3. **Run ▶** (debug) vagy **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Navigáció és képernyők

- **MainActivity**: NavHost + Bottom/Top app bar integráció.
- **LogbookFragment**: repülések listája, `RecyclerView` + elválasztók, Snackbar visszajelzések.
- **NewFlightFragment**: űrlap a repülés rögzítéséhez (gép `Spinner`, repterek, indulás/érkezés, időtartam számoló, mentés gomb).
- **AircraftFragment / AddAircraftFragment**: gépek listája + felvitel/szerkesztés.
- **ProfileFragment**: személyes adatok módosítása, profilkép URI tárolása (Glide megjelenítéshez).

## Környezeti megjegyzések

- **Min SDK 26**: Android 8.0 fölött támogatott.
- **Target/Compile SDK 36**: a legújabb SDK-val fordul; győződj meg róla, hogy az **SDK 36** telepítve van.
- **Engedélyek**: az app nem kér különleges runtime engedélyeket (lokális adatbázis, alapvető I/O).
