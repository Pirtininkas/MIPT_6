# SPEC.md — Meteo Map App (`com.example.mipt_6praktikosdarbas`)

## 1. Tikslas ir apžvalga
Android programėlė (Kotlin + Jetpack Compose), skirta Lietuvos vietovių orų prognozių peržiūrai interaktyviame žemėlapyje naudojant **LHMT (`api.meteo.lt`)** duomenis ir **Firebase Authentication** prieigos kontrolę.

## 2. Technologinis stekas
- **Kalba / UI:** Kotlin, Jetpack Compose (Material 3), `StateFlow` + `ViewModel` (MVVM)
- **DI:** Rankinė DI (`AppContainer` ir `ViewModelProvider.Factory`, be Hilt)
- **Autentifikacija:** Firebase Authentication (Email/Password), Google Services Gradle pluginas, Firebase BoM (`firebase-auth`), `app/google-services.json` (projektas `meteo-map-app-2026`)
- **Žemėlapis:** MapLibre Compose (be mokamo API rakto, viešas žemėlapio stilius / plytelės, pradinis fokusas į Lietuvą)
- **Tinklas ir serializacija:** Retrofit + OkHttp (`AuthInterceptor`) + `kotlinx.serialization`
- **Tikslinė aplinka:** `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`

## 3. Funkciniai reikalavimai

### 3.1. Vartotojų autentifikacija (Firebase Auth)
- **Vienas `AuthScreen`** su režimų perjungimu (**Prisijungti** / **Registruotis**).
- Laukų validacija: galiojantis el. paštas, slaptažodis (min. 6 simboliai), aiškūs klaidos pranešimai lietuvių kalba.
- Prisijungus pereinama į pagrindinį žemėlapio ekraną (`MapScreen`), kurio `TopAppBar` rodo prisijungusio vartotojo el. paštą ir **Atsijungti** mygtuką.

### 3.2. Griežta prieigos kontrolė
- **UI lygmuo:** žemėlapio ekranas ir API kvietimai pasiekiami tik kai `FirebaseAuth.getInstance().currentUser != null`; atsijungus būsena išvaloma ir grąžinama į `AuthScreen`.
- **Tinklo / Repository lygmuo:**
  - OkHttp `AuthInterceptor` prieš kiekvieną užklausą į `api.meteo.lt` tikrina `FirebaseAuth.getInstance().currentUser`; jei `null` — užklausa blokuojama (`IOException` / `SecurityException`).
  - `WeatherRepository` papildomai tikrina `currentUser != null` prieš kviečiant API.

### 3.3. Išorinis API (`https://api.meteo.lt/v1/`)
- **Vietovės:** `GET /v1/places` — vietovių sąrašas ir koordinatės (filtruojama / fokusuojama į `LT` vietoves).
- **Prognozė:** `GET /v1/places/{code}/forecasts/long-term` — pasirinktos vietovės ilgalaikė prognozė.
- **Svarbu:** Prieš kuriant DTO klases, realus JSON atsakymas bus patikrintas per terminalą (`Invoke-RestMethod` / `curl`).
- **Duomenų šaltinio nurodymas:** UI (žemėlapio apačioje / viršuje ir prognozės kortelėje) bei `README.md` aiškiai nurodomas duomenų šaltinis: **Lietuvos hidrometeorologijos tarnyba (`api.meteo.lt`)**.

### 3.4. Žemėlapis, filtravimas ir prognozės kortelė
- **Žemėlapis:** MapLibre Compose su Lietuvos vietovių taškais (marker / circle layer).
- **Filtravimas ir paieška:**
  - Paieškos laukelis pagal vietovės pavadinimą.
  - Filtras pagal administracinį vienetą (`administrativeDivision` — savivaldybę) per `Dropdown` / `FilterChip`.
  - Automatinis pradinis kameros fokusas į Lietuvą.
- **Prognozės kortelė (`ModalBottomSheet`):**
  - Paspaudus tašką žemėlapyje, atidaromas `ModalBottomSheet`, užkraunantis realią prognozę iš `/v1/places/{code}/forecasts/long-term`.
  - Rodoma: vietovės pavadinimas, savivaldybė, dabartinė / artimiausia prognozė (temperatūra, oro sąlygos, vėjas, krituliai), slenkamas artimiausių valandų / dienų sąrašas ir duomenų šaltinio nuoroda (`api.meteo.lt`).
  - Apdorojamos `Loading`, `Success` ir `Error` būsenos su pakartojimo (`Bandyti dar kartą`) galimybe.

## 4. Patikra ir dokumentacija
- Visi pakeitimai atliekami automatiškai be rankinio redagavimo Android Studio.
- Projekto surinkimas patikrinamas su `./gradlew assembleDebug`.
- Sukuriamas `README.md` su paleidimo instrukcija ir privaloma nuoroda į duomenų šaltinį (`api.meteo.lt`).
