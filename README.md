# 💱 Currency Converter – JavaFX

Aplikacja desktopowa do przeliczania walut napisana w JavaFX z live API, trybem offline, wykresem historycznym i ulubionymi parami.

## Wymagania

- **Java 17+** (JDK 17 lub nowszy)
- **Maven 3.8+**

Sprawdź wersję:
```bash
java -version
mvn -version
```

## Uruchomienie

```bash
# Klonowanie / rozpakowanie projektu
cd currency-converter

# Uruchom bezpośrednio przez Maven (pobierze JavaFX automatycznie)
mvn javafx:run
```

## Budowanie pliku JAR

```bash
mvn clean package
```
Plik `currency-converter-1.0.0.jar` pojawi się w folderze `target/`.

> **Uwaga:** JavaFX wymaga specjalnej konfiguracji do uruchomienia jako standalone JAR.  
> Zalecane uruchamianie przez `mvn javafx:run`.

## Funkcjonalności

### ✅ MVP
- **Przeliczanie walut** – 17 walut (PLN, EUR, USD, GBP, CHF, JPY i więcej)
- **Live kursy** – API: `open.er-api.com` (darmowe, bez klucza)
- **Auto-przeliczanie** – wynik aktualizuje się podczas pisania
- **Przycisk Zamień (⇄)** – zamienia waluty miejscami jednym kliknięciem

### 📦 Tryb Offline
- Kursy są automatycznie zapisywane lokalnie do `~/.currency-converter/cache/`
- Przy braku internetu app ładuje ostatnie pobrane kursy z pliku JSON
- Statusbar informuje czy kursy są aktualne czy z cache

### 📈 Wykres Historyczny
- Zakładka **Wykres** pokazuje 30-dniową historię kursu
- Dane historyczne zapisywane przy każdym pobraniu kursów live
- LineChart z JavaFX

### ⭐ Ulubione Pary
- Dodaj dowolną parę walut do ulubionych przyciskiem ☆
- Ulubione zapisują się do `~/.currency-converter/favorites.json`
- Kliknij dwukrotnie ulubioną parę, aby ją załadować do konwertera

## Struktura projektu

```
currency-converter/
├── pom.xml
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/currencyapp/
    │       ├── MainApp.java              # Entry point
    │       ├── controller/
    │       │   └── MainController.java   # Logika UI
    │       ├── model/
    │       │   ├── Currency.java
    │       │   ├── ExchangeRateResult.java
    │       │   └── FavoritePair.java
    │       ├── service/
    │       │   ├── ExchangeRateService.java  # API + fallback
    │       │   └── FavoritesService.java     # Zapis ulubionych
    │       └── util/
    │           ├── CacheManager.java     # Cache JSON offline
    │           └── CurrencyData.java     # Lista walut
    └── resources/com/currencyapp/
        ├── main.fxml                     # Layout UI
        └── styles.css                    # Dark theme
```

## API

Używamy **open.er-api.com** (darmowe, bez rejestracji):
```
GET https://open.er-api.com/v6/latest/EUR
```

Jeśli chcesz prawdziwe dane historyczne, zarejestruj się na:
- https://exchangerate-api.com (darmowy plan: 1500 req/mies)
- https://fixer.io (darmowy plan z kluczem)

Zmień `API_URL` w `ExchangeRateService.java`.
