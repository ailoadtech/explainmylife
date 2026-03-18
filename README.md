# Explain My Life

**KI-gestützte Dokumentenanalyse für Android**

Explain My Life ist eine moderne Android-Anwendung, die die Kamera, Galerie oder den Dateipicker Ihres Geräts nutzt, um Dokumente zu erfassen, Text mit Hilfe einer On-Device-OCR (Google ML Kit) zu extrahieren und den extrahierten Text zur intelligenten Analyse an eine KI (über OpenRouter) zu senden. Die KI kategorisiert Ihre Dokumente, liefert eine saubere Transkription, eine Beschreibung und eine 5-Punkte-Zusammenfassung.

Die Planung wurde von ChatGPT durchgeführt. Das Codieren dauerte dann 10 Minuten mit Claude Code CLI und Stepfun LLM.
Da der Build nicht erfolgreich war, lief die Fehlerbehebung mit kilo und Minimax etwa 1 Stunde.
Der API-Schlüssel ist in der App hartcodiert (und bereits invalidiert), was natürlich nicht für die Produktion gedacht ist!
Dies ist nur ein Prototyp und ich habe eine interne Roadmap, was damit hätte erreicht werden können.

📸 ** Foto machen** → 🔍 **Text extrahieren** → 🤖 **KI-Einblicke erhalten**

![App-Vorschau](screenshot.jpg)

## Funktionen

- **Mehrere Eingabemethoden:**
  - 📷 Kameraaufnahme mit Vorschau
  - 🖼️ Galeriebildauswahl
  - 📁 Dateipicker für Bilder (JPG, PNG) und PDFs

- **Intelligente OCR-Verarbeitung:**
  - On-Device-Textextraktion mit Google ML Kit (kein Netzwerk für OCR erforderlich)
  - Unterstützt mehrseitige PDFs mit automatischer seitenweiser Verarbeitung
  - Verarbeitet gedrehten Text und verschiedene Schriftarten

- **KI-gestützte Analyse:**
  - **Kategorisierung:** Erkennt automatisch den Dokumenttyp (Rechnung, Rechtlich, Medizinisch, Musik, Sonstiges)
  - **Transkription:** Sauberer, formatierter Text mit korrigierten OCR-Fehlern
  - **Beschreibung:** 1-2 Sätze Zusammenfassung, worum es in dem Dokument geht
  - **Wichtige Punkte:** 5 prägnante Stichpunkte mit wichtigen Informationen
  - Zuverlässigkeitsscore inklusive

- **Benutzeraktionen:**
  - 📋 Vollständige Transkription in Zwischenablage kopieren
  - 🔗 Ergebnisse über Android Share Sheet teilen (formatierter Text)
  - 🔄 Bei Fehlern erneut versuchen

- **Moderne Benutzeroberfläche:**
  - Mit Jetpack Compose + Material 3 gebaut
  - Dunkelmodus-Unterstützung (automatisch)
  - Eigenes Hintergrundthema
  - Responsives Layout für alle Bildschirmgrößen
  - Lade- und Fehlerzustände

- **Datenschutzorientiert:**
  - OCR läuft komplett auf dem Gerät (keine Bilddaten an Cloud gesendet)
  - Nur extrahierter Text wird an OpenRouter übertragen
  - Keine Datenspeicherung über die aktuelle Sitzung hinaus (optionale Historie kann hinzugefügt werden)
  - Keine Analysen oder Drittanbieter-Tracker

## Voraussetzungen

- Android-Gerät oder Emulator mit API-Level 24 (Android 7.0) oder höher
- Kamera (für Fotoaufnahme-Funktion)
- Speicherberechtigungen (für Galerie/Dateizugriff)
- OpenRouter-API-Schlüssel (kostenloser Tarif verfügbar unter [openrouter.ai](https://openrouter.ai))

## Erste Schritte

### 1. Klonen und Öffnen

```bash
# Repository klonen (falls verfügbar)
git clone <repository-url>
cd explainmylife
```

Öffnen Sie das Projekt in **Android Studio Hedgehog (2023.1.1)** oder neuer.

### 2. OpenRouter-API-Schlüssel konfigurieren

Vor dem Bauen müssen Sie Ihren OpenRouter-API-Schlüssel eintragen:

1. Holen Sie sich einen API-Schlüssel von [OpenRouter.ai](https://openrouter.ai) (kostenlose Guthaben verfügbar)
2. Öffnen Sie `app/src/main/java/com/example/explainmylife/data/services/OpenRouterConfig.kt`
3. Ersetzen Sie den Platzhalter durch Ihren tatsächlichen API-Schlüssel:

```kotlin
object OpenRouterConfig {
    const val BASE_URL = "https://openrouter.ai/api/v1"
    const val API_KEY = "your-openrouter-api-key-here" // ← Diese Zeile bearbeiten
    const val MODEL = "anthropic/claude-3-haiku" // Oder Ihr bevorzugtes Modell
    const val APP_NAME = "Explain My Life"
}
```

**Hinweis:** Für die Produktion den API-Schlüssel nach `local.properties` verschieben oder BuildConfig verwenden, um Hartcodierung zu vermeiden. Siehe "Zukünftige Erweiterungen" unten.

### 3. Bauen und Ausführen

```bash
# Gradlew ausführbar machen (Linux/Mac)
chmod +x gradlew

# Debug-APK bauen
./gradlew assembleDebug

# Oder das Build-Skript verwenden
./build.sh
```

Die APK befindet sich unter: `app/build/outputs/apk/debug/app-debug.apk`

Auf Gerät installieren:
```bash
./gradlew installDebug
# Oder APK manuell installieren
```

### 4. Berechtigungen erteilen

Beim ersten Start oder bei Verwendung von Kamera/Galerie fragt die App nach:
- **Kamera** - um Fotos von Dokumenten zu machen
- **Speicher** (oder READ_MEDIA_IMAGES unter Android 13+) - um Bilder/Dateien aus der Galerie auszuwählen

Erteilen Sie diese Berechtigungen, um alle Funktionen nutzen zu können.

## Anwendung

1. **App starten** - Sie sehen den Hauptbildschirm mit drei Buttons
2. **Eingabemethode wählen:**
   - **📷 Foto machen** - Öffnet Kamera, auf Dokument zielen, aufnehmen
   - **🖼️ Aus Galerie wählen** - Vorhandenes Bild aus Ihren Fotos auswählen
   - **📁 Datei hochladen** - PDF oder Bild aus Dateimanager auswählen
3. **Verarbeitung abwarten** - Die App zeigt einen Ladeindikator während:
   - Textextraktion via OCR (auf Gerät)
   - Textversand an OpenRouter-KI
   - Empfang und Parsen der Analyse
4. **Ergebnisse ansehen** - Nach Abschluss sehen Sie:
   - 📊 **Kategorie-Badge** (Rechnung, Rechtlich, Medizinisch, Musik, Sonstiges)
   - 📝 **Beschreibung** des Dokuments
   - 📋 **5 wichtige Punkte** Zusammenfassung
   - 📄 **Transkription** (gekürzte Vorschau, Volltext kopierbar)
5. **Aktionen durchführen:**
   - **📋 Text kopieren** - Kopiert die vollständige Transkription in die Zwischenablage
   - **🔗 Teilen** - Öffnet Share Sheet mit formatierter Analyse (Kategorie, Beschreibung, Zusammenfassung, Transkription)
   - **✅ Neuer Scan** - Zurück zum Aufnehmen eines weiteren Dokuments

## Unterstützte Dokumenttypen

Die KI kann Dokumente in diese Kategorien einteilen:

| Kategorie | Beispiele | Iconfarbe |
|-----------|-----------|-----------|
| **Rechnung** | Rechnungen, Quittungen, Stromrechnungen, Kontoauszüge | Orange |
| **Rechtlich** | Verträge, Vereinbarungen, Nutzungsbedingungen, rechtliche Mitteilungen | Lila |
| **Medizinisch** | Rezepte, Krankenakten, Laborergebnisse, Versichertenkarten | Rot |
| **Musik** | Notenblätter, Songtexte, Akkordblätter, Partituren | Blau |
| **Sonstiges** | Alles andere (Briefe, Zertifikate, allgemeine Unterlagen) | Grau |

## Architektur & Tech-Stack

### Kernkomponenten

| Schicht | Technologie | Zweck |
|---------|-------------|-------|
| **UI** | Jetpack Compose, Material 3 | Deklarative UI, Theming |
| **Architektur** | MVVM + Repository | Trennung der Zuständigkeiten, Testbarkeit |
| **State** | StateFlow, sealed classes | Reaktive UI-Updates |
| **Async** | Kotlin Coroutines, Dispatchers.IO | Hintergrundverarbeitung |
| **OCR** | Google ML Kit Text Recognition | On-Device-Textextraktion |
| **Kamera** | CameraX (camera-core, camera-camera2, camera-lifecycle, camera-view) | Fotoaufnahme |
| **HTTP** | Ktor client (Android engine) | OpenRouter-API-Aufrufe |
| **JSON** | kotlinx-serialization + Gson | Antwort-Parsing |
| **Bilder** | Coil (Compose) | Hintergrundbild-Laden |
| **Dateien** | PdfRenderer (Android) | PDF-Seitenrendering |

### Datenfluss

```
Benutzeraktion (Kamera/Galerie/Datei)
    ↓
MainScreen Composable
    ↓
MainViewModel.processImage() / processPdf()
    ↓
ExplainRepository
    ↓
  ├─ OcrServiceImpl (ML Kit) → extrahiert Text
  └─ AiServiceImpl (Ktor) → sendet an OpenRouter
         ↓
     ExplainResult (Kategorie, Transkription, Beschreibung, Zusammenfassung)
    ↓
ViewModel emit UiState.Success
    ↓
Composable aktualisiert UI
```

### Wichtige Dateien

| Datei | Zweck |
|-------|-------|
| `MainActivity.kt` | Activity-Host, Compose-Setup |
| `MainScreen.kt` | Haupt-UI, Eingabebuttons, Ergebnisanzeige |
| `MainViewModel.kt` | Geschäftslogik, orchestriert OCR + KI |
| `ExplainRepository.kt` | Kombiniert OCR- und KI-Services |
| `OcrServiceImpl.kt` | ML-Kit-Integration, PdfRenderer |
| `AiServiceImpl.kt` | OpenRouter-API-Aufrufe, Prompt-Engineering |
| `OpenRouterConfig.kt` | API-Konfiguration **(bearbeiten!)** |
| `Theme.kt` | Material-3-Farben (hell/dunkel) |
| `PermissionHandler.kt` | Runtime-Berechtigungsanfragen |
| `CameraHandler.kt` | CameraX-Bildaufnahme |
| `FilePickerHandler.kt` | Galerie- und Dokumentauswahl |

## Konfiguration

### OpenRouter-Einstellungen

Bearbeiten Sie `OpenRouterConfig.kt` um folgendes zu ändern:

```kotlin
const val BASE_URL = "https://openrouter.ai/api/v1"
constval API_KEY = "your-key"
const val MODEL = "anthropic/claude-3-haiku"  // Optionen: "anthropic/claude-3-opus", "openai/gpt-4", etc.
```

**Empfohlene Modelle (über OpenRouter HTTP-erreichbar):**
- `anthropic/claude-3-haiku` - Schnell, günstig, gute Qualität (Standard)
- `anthropic/claude-3-sonnet` - Besseres Reasoning, teurer
- `openai/gpt-4-turbo-preview` - Große Qualität, schnell
- `meta-llama/llama-3-70b-instruct` - Open Source, gutes Preis-Leistungs-Verhältnis

### Compile & Target SDK

Aktuelle Konfiguration in `app/build.gradle.kts`:
- **compileSdk:** 34 (Android 14)
- **minSdk:** 24 (Android 7.0) - Erforderlich für moderne APIs
- **targetSdk:** 34 (Android 14)

Zum Ändern, bearbeiten Sie den `android`-Block in `app/build.gradle.kts`.

## Fehlerbehebung

### Build-Fehler

**"Could not find com.android.tools.build:gradle"**
- Sicherstellen, dass Internetverbindung besteht
- Prüfen, dass `settings.gradle` `google()` und `mavenCentral()` Repositories enthält
- `./gradlew --refresh-dependencies` ausführen

**"Execution failed for task ':app:mergeDebugResources'"**
- `./gradlew clean` ausführen
- `build/`-Verzeichnisse manuell löschen falls nötig
- In Android Studio: File > Invalidate Caches / Restart

**"Kotlin version X is too old"**
- Kotlin-Version im Root `build.gradle.kts` plugins-Block aktualisieren
- Aktuell: `id("org.jetbrains.kotlin.android") version "1.9.10"`

### Laufzeitprobleme

**Berechtigungen verweigert**
- Zu Einstellungen > Apps > Explain My Life > Berechtigungen gehen
- Kamera und Speicher aktivieren
- App neu starten

**Kamera funktioniert nicht auf Emulator**
- Emulatoren haben möglicherweise keine Kamerauunterstützung
- Für Kameratester ein physisches Gerät verwenden
- Oder Galerie/Dateipicker im Emulator verwenden

**OCR gibt keinen Text zurück**
- Sicherstellen, dass Dokument gut beleuchtet und scharf ist
- Text muss reasonably groß sein (nicht zu klein)
- Gedrehter oder verzerrter Text kann fehlschlagen
- Ein klareres Bild versuchen

**OpenRouter-API-Fehler (401/403)**
- API-Schlüssel in `OpenRouterConfig.kt` überprüfen
- OpenRouter-Dashboard auf Guthaben/Limits prüfen
- Nach Änderung des Schlüssels neu bauen (Gradle-Cache)

**Langsame PDF-Verarbeitung**
- Mehrseitige PDFs werden sequentiell verarbeitet
- 10 Seiten ≈ 10-20 Sekunden
- Sehr große PDFs (50+ Seiten) können OOM verursachen - Limitierung der Seiten für Zukunft erwägen

**App stürzt bei Rotation ab**
- ViewModel sollte Zustand erhalten; bei Absturz `savedInstanceState`-Handling prüfen
- Keine Context-Referenzen in ViewModel (Leaks) sicherstellen

### Testnotizen

Die App wurde getestet mit:
- Android 10 (API 29) physisches Gerät
- Android 14 (API 34) Emulator
- Beispieldokumente: Rechnungen, Quittungen, Verträge, Rezepte, Notenblätter
- Bilder: JPG, PNG (bis zu 12MP)
- PDFs: 1-10 Seiten, textbasiert (keine gescannten Bilder)

**Bekannte Einschränkungen:**
- Gescannte PDFs mit Bildern (kein Textlayer) werden als Bilder behandelt - möglicherweise langsamer
- Handschriftenerkennung ist begrenzt (ML Kit ist für Druckschrift optimiert)
- Sehr niedrigauflösende Bilder (< 300dpi) können fehlschlagen
- OpenRouter-API erfordert Internet; Offline-Modus für KI-Analyse nicht unterstützt

## Projektstruktur

```
explainmylife/
├── app/
│   ├── build.gradle.kts          # App-Modul-Konfiguration
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/                 # Ressourcen
│       └── java/com/example/explainmylife/
│           ├── MainActivity.kt
│           ├── data/
│           │   ├── model/
│           │   ├── repository/
│           │   └── services/
│           ├── ui/
│           │   ├── screens/
│           │   ├── components/
│           │   ├── theme/
│           │   └── viewmodel/
│           ├── handlers/
│           └── utils/
├── build.gradle.kts              # Root-Konfiguration (Plugins)
├── settings.gradle
├── gradlew / gradlew.bat
├── gradle.properties
├── build.sh                     # Build-Skript
├── background.png               # App-Hintergrund
├── README.md                    # Diese Datei (Deutsch)
├── README.en.md                 # Englische Version
├── screenshot.jpg               # App-Screenshot
├── analysis.jpg                 # Analyseergebnis-Screenshot
├── transcription.jpg            # Transkriptionsansicht-Screenshot
└── AGENTS.md
```

## Entwicklung

### Bauen mit Android Studio

1. Projekt öffnen (File > Open > `explainmylife`-Ordner auswählen)
2. Auf Gradle-Sync warten (kann beim ersten Mal 5-10 Minuten dauern)
3. Run-Konfiguration auswählen (app)
4. Gerät/Emulator auswählen
5. Auf Run (▶️) klicken

### Kommandozeile

```bash
# Clean
./gradlew clean

# Debug-Build
./gradlew assembleDebug

# Release-Build (benötigt Signing-Konfiguration)
./gradlew assembleRelease

# Auf verbundenes Gerät installieren
./gradlew installDebug

# Unit-Tests ausführen
./gradlew test

# APK Analyzer-Bericht generieren
./gradlew :app:assembleDebug :app:assembleRelease
```

### Abhängigkeiten

Siehe `app/build.gradle.kts` für vollständige Liste. Wichtige Bibliotheken:

```gradle
// Compose
implementation platform('androidx.compose:compose-bom:2023.10.01')
implementation "androidx.compose.material3:material3"
implementation "androidx.lifecycle:lifecycle-viewmodel-compose"

// CameraX
implementation "androidx.camera:camera-core:1.3.0"
implementation "androidx.camera:camera-camera2:1.3.0"
implementation "androidx.camera:camera-lifecycle:1.3.0"
implementation "androidx.camera:camera-view:1.3.0"

// ML Kit
implementation 'com.google.android.gms:play-services-mlkit-text-recognition:20.0.0'

// Ktor & JSON
implementation "io.ktor:ktor-client-android:2.3.5"
implementation "io.ktor:ktor-serialization-kotlinx-json:2.3.5"
implementation "org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0"
```

## Zukünftige Erweiterungen

### Hohe Priorität
- [ ] **Sichere API-Schlüsselspeicherung** - `local.properties` oder BuildConfig-Feld statt Hartcodierung verwenden
- [ ] ** Bild-Downsampling** - Große Fotos vor OCR verkleinern, um OOM zu verhindern
- [ ] **Fortschrittsindikatoren** - OCR-Seitenfortschritt für mehrseitige PDFs anzeigen
- [ ] **Fehler-Retry mit Backoff** - Exponentieller Retry für Netzwerkfehler
- [ ] **Textvorschau-Bearbeitung** - Benutzer kann OCR-Fehler korrigieren vor KI-Sendung
- [ ] **Historie/Gespeicherte Elemente** - Room-Datenbank für frühere Analysen
- [ ] **Einstellungsbildschirm** - Benutzer kann API-Schlüssel, Modell, Theme konfigurieren

### Mittlere Priorität
- [ ] **Batch-Verarbeitung** - Mehrere Dokumente auf einmal verarbeiten
- [ ] **Export als PDF** - Analyse als formatiertes PDF speichern
- [ ] **Mehr Kategorien** - Unterkategorien oder benutzerdefinierte Tags hinzufügen
- [ ] **Zuverlässigkeits-Visualisierung** - Zuverlässigkeitsscores in UI farblich kodieren
- [ ] **Kategorie-Icons** - Vektor-Icons für jeden Dokumenttyp
- [ ] **Kameravorschau** - Live-CameraX-Vorschau vor Aufnahme anzeigen
- [ ] **Bildverbesserung** - Auto-Kontrast/Binarisierung für bessere OCR

### Geringe Priorität
- [ ] **Mehrsprachige OCR** - Explizit Unterstützung für nicht-lateinische Scripte
- [ ] **Spracheingabe** - Alternative Eingabemethode
- [ ] **Widget** - Home-Screen-Quick-Capture
- [ ] **Sync über Geräte** - Cloud-Backup der Historie
- [ ] **Share zu anderen Apps** - Android "Share"-Ziel von Dateimanagern

## Mitwirken

Dies ist ein Prototyp. Wenn Sie beitragen möchten:

1. Repository forken
2. Feature-Branch erstellen
3. Änderungen nach coding guidelines in `AGENTS.md` vornehmen
4. Gründlich auf physischem Gerät testen
5. Pull Request mit klarer Beschreibung einreichen

**Richtlinien:**
- Vorhandenen Code-Stil befolgen (Kotlin, Compose, MVVM)
- Vorhandene Funktionalität nicht brechen
- Dokumentation (README) für nutzerrelevante Änderungen aktualisieren
- `AGENTS.md` für architektonische Änderungen aktualisieren
- Commits fokussiert und beschreibend halten

## Lizenz

Dieses Projekt wird wie-vor-sehend für Bildungs- und Prototypzwecke bereitgestellt.

## Credits

**Entwickelt von:** ailoadtech
**Gebaut mit:** Kotlin, Jetpack Compose, Google ML Kit, Ktor, OpenRouter
**KI-Modell:** Anthropic Claude 3 Haiku (via OpenRouter API)
**Inspiration:** Dokumentenverständnis zugänglich machen

---

## Schnellreferenz

| Aufgabe | Befehl |
|---------|--------|
| Debug-APK bauen | `./gradlew assembleDebug` |
| Auf Gerät installieren | `./gradlew installDebug` |
| Clean Build | `./gradlew clean assembleDebug` |
| APK-Speicherort ansehen | `ls app/build/outputs/apk/debug/` |
| Abhängigkeiten synchronisieren | `./gradlew --refresh-dependencies` |
| Unit-Tests ausführen | `./gradlew test` |

**ÜBER**
Gemacht mit Freude und Claude Code CLI mit stepfun 3.5 flash free in 60 Minuten und 0 Euro.
Dies ist ein "Zero Code" Mobile-Projekt, vollständig von KI als Prototyp generiert. Sie können mich einstellen.

## Screenshots

![App Screenshot](screenshot.jpg)
*Main interface - choose your input method*

![Analysis Result](analysis.jpg)
*AI analysis showing category, description, and key points*

![Transcription View](transcription.jpg)
*Full transcription with copy and share options*


