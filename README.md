# Meteo Žemėlapis (`com.example.mipt_6praktikosdarbas`)

Android programėlė (Kotlin + Jetpack Compose), skirta Lietuvos vietovių orų prognozių peržiūrai interaktyviame žemėlapyje. Programėlė naudoja **Lietuvos hidrometeorologijos tarnybos (`api.meteo.lt`)** duomenis ir **Firebase Authentication** prieigos kontrolę.

---

## Pagrindinės funkcijos

- **Vartotojų autentifikacija:** registracija, prisijungimas ir atsijungimas naudojant el. paštą bei slaptažodį (Firebase Authentication).
- **Interaktyvus žemėlapis:** Lietuvos vietovių atvaizdavimas MapLibre žemėlapyje su pradiniu fokusavimu į Lietuvą.
- **Vietovių paieška ir filtravimas:** greita paieška pagal vietovės pavadinimą ir filtravimas pagal savivaldybę (`administrativeDivision`).
- **Orų prognozės peržiūra:** paspaudus vietovės tašką žemėlapyje, atidaroma prognozės kortelė (`ModalBottomSheet`) su artimiausia bei ilgalaike orų prognoze (temperatūra, oro sąlygos, vėjas, krituliai) ir būsenų (`Loading`, `Success`, `Error`) apdorojimu.

---

## Naudotos technologijos ir versijos

Visos bibliotekų ir įrankių versijos pagal `gradle/libs.versions.toml`:

| Komponentas | Technologija / Biblioteka | Versija |
| :--- | :--- | :--- |
| **Kalba ir surinkimas** | Kotlin | `2.2.10` |
| **Android Gradle Plugin** | AGP | `9.4.1` |
| **UI** | Jetpack Compose BoM (Material 3, Material Icons Extended) | `2026.02.01` |
| **AndroidX** | `core-ktx` | `1.19.1` |
| | `lifecycle-runtime-ktx` / `lifecycle-viewmodel-compose` | `2.11.1` |
| | `activity-compose` | `1.13.0` |
| **Autentifikacija** | Firebase BoM (`firebase-auth`) | `34.12.0` |
| | Google Services Gradle Plugin | `4.4.4` |
| **Žemėlapis** | MapLibre Compose | `0.12.1` |
| **Tinklas ir duomenys** | Retrofit (`retrofit`, `converter-kotlinx-serialization`) | `2.11.0` |
| | OkHttp | `4.12.0` |
| | `kotlinx-serialization-json` | `1.9.0` |
| **Architektūra** | MVVM (`StateFlow` + `ViewModel`), rankinė DI (`AppContainer`) | — |
| **Tikslinė aplinka** | `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37` | — |

---

## Duomenų ir žemėlapio šaltiniai

- **Orų duomenų šaltinis:** Lietuvos hidrometeorologijos tarnyba (`api.meteo.lt`) — `https://api.meteo.lt/v1/`
- **Žemėlapio šaltinis:** OpenFreeMap (`https://tiles.openfreemap.org/styles/liberty`) / OpenStreetMap

---

## Paleidimo instrukcija (žingsnis po žingsnio)

### 1. Firebase projekto paruošimas
1. Atsidarykite [Firebase Console](https://console.firebase.google.com/) ir sukurkite naują projektą (arba pasirinkite esamą).
2. Pridėkite Android programėlę su tiksliu paketo pavadinimu (`package name`):
   ```
   com.example.mipt_6praktikosdarbas
   ```
3. Atsisiųskite sugeneruotą `google-services.json` failą ir įkelkite jį į projekto `app/` katalogą (`app/google-services.json`).
4. Firebase Console skiltyje **Authentication → Sign-in method** įjunkite **Email/Password** prisijungimo būdą.

> [!NOTE]
> **Žemėlapiui API rakto nereikia:** MapLibre Compose naudoja viešą OpenFreeMap stilių (`https://tiles.openfreemap.org/styles/liberty`), todėl jokio papildomo žemėlapio API rakto registruoti ar konfigūruoti nereikia.

### 2. Projekto paleidimas per Android Studio
1. Atidarykite projektą **Android Studio** aplinkoje.
2. Palaukite arba paspauskite **Sync Project with Gradle Files** (`Sync`), kad Gradle atsisiųstų visas priklausomybes.
3. Pasirinkite Android emuliatorių arba prijungtą fizinį įrenginį (su Android 7.0 / API 24 arba naujesne versija).
4. Paspauskite **Run** (`Shift + F10`), kad programėlė būtų surinkta ir paleista.

---

## Kaip naudotis programėle

1. **Registracija:** Pirmą kartą atidarius programėlę, perjunkite režimą į **Registruotis**, įveskite galiojantį el. paštą bei slaptažodį (mažiausiai 6 simboliai) ir sukurkite paskyrą.
2. **Prisijungimas:** Jei paskyrą jau turite, įveskite el. paštą ir slaptažodį prisijungimo lange (`AuthScreen`).
3. **Žemėlapio taškai:** Prisijungus atidaromas žemėlapio ekranas (`MapScreen`), kuriame matomi Lietuvos vietovių taškai.
4. **Paieška ir filtras:** Viršuje esančiame paieškos laukelyje galite įvesti vietovės pavadinimą, o šalia esančiu filtru pasirinkti konkrečią savivaldybę.
5. **Prognozės kortelė:** Paspaudus bet kurį vietovės tašką žemėlapyje, apačioje atsidaro prognozės kortelė (`ForecastBottomSheet`) su detalia orų informacija ir artimiausių valandų/dienų prognoze.
6. **Atsijungimas:** Viršutinėje juostoje (`TopAppBar`) rodomas jūsų el. paštas ir mygtukas **Atsijungti**, kurį paspaudus sesija nutraukiama ir grįžtama į prisijungimo ekraną.

---

## Svarbi pastaba apie saugumą

Programėlėje įgyvendinta griežta prieigos kontrolė keliuose sluoksniuose:
- **UI lygmenyje:** žemėlapio ekranas ir duomenų užkrovimas pasiekiami tik tada, kai yra aktyvus prisijungęs vartotojas (`FirebaseAuth.getInstance().currentUser != null`). Atsijungus duomenys išvalomi ir vartotojas grąžinamas į `AuthScreen`.
- **`WeatherRepository` ir `AuthInterceptor` lygmenyje:** prieš kiekvieną užklausą į `api.meteo.lt` tiek `WeatherRepository`, tiek OkHttp `AuthInterceptor` papildomai patikrina, ar vartotojas yra prisijungęs. Neprisijungusio vartotojo užklausos yra nedelsiant blokuojamos (`SecurityException` / `IOException`).
