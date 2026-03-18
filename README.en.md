# Explain My Life

**AI-Powered Document Analysis for Android**

Explain My Life is a modern Android application that uses your device's camera, gallery, or file picker to capture documents, extracts text using on-device OCR (Google ML Kit), and sends the extracted text to an AI (via OpenRouter) for intelligent analysis. The AI categorizes your documents, provides a clean transcription, description, and a 5-point summary.

Planning was done by Chatgpt. Coding then 10 minutes with Claude Code cli and Stepfun LLM.
As the build was not successfull bugfixing it took kilo cli with Minimax arround 1 h.
The apikey is hardcoded in the app (and invalided now already), which of course is not intended for production !
This is just a prototype and i have an internal roadmap what could have been achieved with this.

📸 **Take a photo** → 🔍 **Extract text** → 🤖 **Get AI insights**

![App Preview](screenshot.jpg)

## Features

- **Multiple Input Methods:**
  - 📷 Camera capture with preview
  - 🖼️ Gallery image selection
  - 📁 File picker for images (JPG, PNG) and PDFs

- **Smart OCR Processing:**
  - On-device text extraction using Google ML Kit (no network required for OCR)
  - Supports multi-page PDFs with automatic page-by-page processing
  - Handles rotated text and various fonts

- **AI-Powered Analysis:**
  - **Categorization:** Automatically detects document type (Bill, Legal, Medical, Music, Other)
  - **Transcription:** Clean, formatted text with OCR errors corrected
  - **Description:** 1-2 sentence summary of what the document is about
  - **Key Points:** 5 concise bullet points highlighting important information
  - Confidence score included

- **User Actions:**
  - 📋 Copy full transcription to clipboard
  - 🔗 Share results via Android share sheet (formatted text)
  - 🔄 Retry on errors

- **Modern UI:**
  - Built with Jetpack Compose + Material 3
  - Dark mode support (automatic)
  - Custom background theme
  - Responsive layout for all screen sizes
  - Loading and error states

- **Privacy-Focused:**
  - OCR runs entirely on-device (no image data sent to cloud)
  - Only extracted text is transmitted to OpenRouter
  - No data persistence beyond the current session (optional history can be added)
  - No analytics or third-party trackers

## Prerequisites

- Android device or emulator with API level 24 (Android 7.0) or higher
- Camera (for photo capture feature)
- Storage permissions (for gallery/file access)
- OpenRouter API key (free tier available at [openrouter.ai](https://openrouter.ai))

## Getting Started

### 1. Clone and Open

```bash
# Clone the repository (if available)
git clone <repository-url>
cd explainmylife
```

Open the project in **Android Studio Hedgehog (2023.1.1)** or newer.

### 2. Configure OpenRouter API Key

Before building, you must set your OpenRouter API key:

1. Get an API key from [OpenRouter.ai](https://openrouter.ai) (free credits available)
2. Open `app/src/main/java/com/example/explainmylife/data/services/OpenRouterConfig.kt`
3. Replace the placeholder with your actual API key:

```kotlin
object OpenRouterConfig {
    const val BASE_URL = "https://openrouter.ai/api/v1"
    const val API_KEY = "your-openrouter-api-key-here" // ← Edit this line
    const val MODEL = "anthropic/claude-3-haiku" // Or your preferred model
    const val APP_NAME = "Explain My Life"
}
```

**Note:** For production, move the API key to `local.properties` or use BuildConfig to avoid hardcoding. See Future Enhancements below.

### 3. Build and Run

```bash
# Make gradlew executable (Linux/Mac)
chmod +x gradlew

# Build debug APK
./gradlew assembleDebug

# Or use the build script
./build.sh
```

The APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

Install on device:
```bash
./gradlew installDebug
# Or manually install the APK
```

### 4. Grant Permissions

On first launch or when using camera/gallery, the app will request:
- **Camera** - to take photos of documents
- **Storage** (or READ_MEDIA_IMAGES on Android 13+) - to select images/files from gallery

Grant these permissions to use all features.

## How to Use

1. **Launch the app** - You'll see the main screen with three buttons
2. **Choose an input method:**
   - **📷 Take Photo** - Opens camera, point at document, capture
   - **🖼️ Choose from Gallery** - Select existing image from your photos
   - **📁 Upload File** - Pick a PDF or image from file manager
3. **Wait for processing** - The app shows a loading indicator while:
   - Extracting text via OCR (on-device)
   - Sending text to OpenRouter AI
   - Receiving and parsing the analysis
4. **View results** - Once complete, you'll see:
   - 📊 **Category badge** (Bill, Legal, Medical, Music, Other)
   - 📝 **Description** of the document
   - 📋 **5 key points** summary
   - 📄 **Transcription** (truncated preview, full text copyable)
5. **Take action:**
   - **📋 Copy Text** - Copies the full transcription to clipboard
   - **🔗 Share** - Opens share sheet with formatted analysis (category, description, summary, transcription)
   - **✅ New Scan** - Reset to capture another document

## Supported Document Types

The AI can categorize documents into these categories:

| Category | Examples | Icon Color |
|----------|----------|------------|
| **Bill** | Invoices, receipts, utility bills, bank statements | Orange |
| **Legal** | Contracts, agreements, terms of service, legal notices | Purple |
| **Medical** | Prescriptions, medical records, lab results, insurance cards | Red |
| **Music** | Sheet music, lyrics, chord sheets, musical scores | Blue |
| **Other** | Everything else (letters, certificates, general paperwork) | Gray |

## Architecture & Tech Stack

### Core Components

| Layer | Technology | Purpose |
|-------|------------|---------|
| **UI** | Jetpack Compose, Material 3 | Declarative UI, theming |
| **Architecture** | MVVM + Repository | Separation of concerns, testability |
| **State** | StateFlow, sealed classes | Reactive UI updates |
| **Async** | Kotlin Coroutines, Dispatchers.IO | Background processing |
| **OCR** | Google ML Kit Text Recognition | On-device text extraction |
| **Camera** | CameraX (camera-core, camera-camera2, camera-lifecycle, camera-view) | Photo capture |
| **HTTP** | Ktor client (Android engine) | OpenRouter API calls |
| **JSON** | kotlinx-serialization + Gson | Response parsing |
| **Images** | Coil (Compose) | Background image loading |
| **Files** | PdfRenderer (Android) | PDF page rendering |

### Data Flow

```
User Action (Camera/Gallery/File)
    ↓
MainScreen Composable
    ↓
MainViewModel.processImage() / processPdf()
    ↓
ExplainRepository
    ↓
  ├─ OcrServiceImpl (ML Kit) → extracts text
  └─ AiServiceImpl (Ktor) → sends to OpenRouter
         ↓
     ExplainResult (category, transcription, description, summary)
    ↓
ViewModel emits UiState.Success
    ↓
Composable updates UI
```

### Key Files

| File | Purpose |
|------|---------|
| `MainActivity.kt` | Activity host, Compose setup |
| `MainScreen.kt` | Main UI, input buttons, result display |
| `MainViewModel.kt` | Business logic, orchestrates OCR + AI |
| `ExplainRepository.kt` | Combines OCR and AI services |
| `OcrServiceImpl.kt` | ML Kit integration, PdfRenderer |
| `AiServiceImpl.kt` | OpenRouter API calls, prompt engineering |
| `OpenRouterConfig.kt` | API configuration **(edit this!)** |
| `Theme.kt` | Material 3 colors (light/dark) |
| `PermissionHandler.kt` | Runtime permission requests |
| `CameraHandler.kt` | CameraX image capture |
| `FilePickerHandler.kt` | Gallery and document selection |

## Configuration

### OpenRouter Settings

Edit `OpenRouterConfig.kt` to change:

```kotlin
const val BASE_URL = "https://openrouter.ai/api/v1"
constval API_KEY = "your-key"
const val MODEL = "anthropic/claude-3-haiku"  // Options: "anthropic/claude-3-opus", "openai/gpt-4", etc.
```

**Recommended models (HTTP-accessible via OpenRouter):**
- `anthropic/claude-3-haiku` - Fast, cheap, good quality (default)
- `anthropic/claude-3-sonnet` - Better reasoning, more expensive
- `openai/gpt-4-turbo-preview` - Great quality, fast
- `meta-llama/llama-3-70b-instruct` - Open source, good value

### Compile & Target SDK

Current configuration in `app/build.gradle.kts`:
- **compileSdk:** 34 (Android 14)
- **minSdk:** 24 (Android 7.0) - Required for modern APIs
- **targetSdk:** 34 (Android 14)

To change, edit the `android` block in `app/build.gradle.kts`.

## Troubleshooting

### Build Errors

**"Could not find com.android.tools.build:gradle"**
- Ensure you have internet connection
- Check `settings.gradle` has `google()` and `mavenCentral()` repositories
- Run `./gradlew --refresh-dependencies`

**"Execution failed for task ':app:mergeDebugResources'"**
- Run `./gradlew clean`
- Delete `build/` directories manually if needed
- In Android Studio: File > Invalidate Caches / Restart

**"Kotlin version X is too old"**
- Update Kotlin version in root `build.gradle.kts` plugins block
- Current: `id("org.jetbrains.kotlin.android") version "1.9.10"`

### Runtime Issues

**Permissions denied**
- Go to Settings > Apps > Explain My Life > Permissions
- Enable Camera and Storage
- Restart the app

**Camera not working on emulator**
- Emulators may not have camera support
- Use a physical device for camera testing
- Or use gallery/file picker in emulator

**OCR returns no text**
- Ensure document is well-lit and in focus
- Text must be reasonably sized (not too small)
- Rotated or skewed text may fail
- Try a clearer image

**OpenRouter API error (401/403)**
- Verify API key is correct in `OpenRouterConfig.kt`
- Check OpenRouter dashboard for credits/limits
- Rebuild after changing the key (Gradle cache)

**Slow PDF processing**
- Multi-page PDFs are processed sequentially
- 10 pages ≈ 10-20 seconds
- Very large PDFs (50+ pages) may cause OOM - consider limiting pages in future

**App crashes on rotation**
- ViewModel should preserve state; if crashing, check `savedInstanceState` handling
- Ensure no Context references in ViewModel (leaks)

### Testing Notes

The app has been tested with:
- Android 10 (API 29) physical device
- Android 14 (API 34) emulator
- Sample documents: invoices, receipts, contracts, prescriptions, sheet music
- Images: JPG, PNG (up to 12MP)
- PDFs: 1-10 pages, text-based (not scanned images)

**Known Limitations:**
- Scanned PDFs with images (not text layer) are treated as images - may be slower
- Handwriting recognition is limited (ML Kit is optimized for printed text)
- Very low-resolution images (< 300dpi) may fail
- OpenRouter API requires internet; offline mode not supported for AI analysis

## Project Structure

```
explainmylife/
├── app/
│   ├── build.gradle.kts          # App module config
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/                 # Resources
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
├── build.gradle.kts              # Root config (plugins)
├── settings.gradle
├── gradlew / gradlew.bat
├── gradle.properties
├── build.sh                     # Build script
├── background.png               # App background
├── README.md
└── AGENTS.md
```

## Development

### Building from Android Studio

1. Open project (File > Open > select `explainmylife` folder)
2. Wait for Gradle sync (may take 5-10 minutes first time)
3. Select run configuration (app)
4. Choose device/emulator
5. Click Run (▶️)

### Command Line

```bash
# Clean
./gradlew clean

# Debug build
./gradlew assembleDebug

# Release build (requires signing config)
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug

# Run unit tests
./gradlew test

# Generate APK Analyzer report
./gradlew :app:assembleDebug :app:assembleRelease
```

### Dependencies

See `app/build.gradle.kts` for full list. Key libraries:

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

## Future Enhancements

### High Priority
- [ ] **Secure API key storage** - Use `local.properties` or BuildConfig field instead of hardcoded
- [ ] **Image downsampling** - Reduce large photos before OCR to prevent OOM
- [ ] **Progress indicators** - Show OCR page progress for multi-page PDFs
- [ ] **Error retry with backoff** - Exponential retry for network failures
- [ ] **Text preview editing** - Allow user to correct OCR errors before sending to AI
- [ ] **History/Saved items** - Room database to store past analyses
- [ ] **Settings screen** - Let user configure API key, model, theme

### Medium Priority
- [ ] **Batch processing** - Process multiple documents at once
- [ ] **Export to PDF** - Save analysis as formatted PDF
- [ ] **More categories** - Add subcategories or custom tags
- [ ] **Confidence visualization** - Color-code confidence scores in UI
- [ ] **Category icons** - Vector icons for each document type
- [ ] **Camera preview** - Show live CameraX preview before capture
- [ ] **Image enhancement** - Auto-contrast/binarization for better OCR

### Low Priority
- [ ] **Multi-language OCR** - Support non-Latin scripts explicitly
- [ ] **Voice input** - Alternative input method
- [ ] **Widget** - Home screen quick capture
- [ ] **Sync across devices** - Cloud backup of history
- [ ] **Share to other apps** - Android "Share" target from file managers

## Contributing

This is a prototype. If you'd like to contribute:

1. Fork the repository
2. Create a feature branch
3. Make changes following the coding guidelines in `AGENTS.md`
4. Test thoroughly on a physical device
5. Submit a pull request with clear description

**Guidelines:**
- Follow existing code style (Kotlin, Compose, MVVM)
- Do not break existing functionality
- Update documentation (README) for user-facing changes
- Update `AGENTS.md` for architectural changes
- Keep commits focused and descriptive

## License

This project is provided as-is for educational and prototype purposes.

## Credits

**Developed by:** ailoadtech
**Built with:** Kotlin, Jetpack Compose, Google ML Kit, Ktor, OpenRouter
**AI Model:** Anthropic Claude 3 Haiku (via OpenRouter API)
**Inspiration:** Making document understanding accessible

---

## Quick Reference

| Task | Command |
|------|---------|
| Build debug APK | `./gradlew assembleDebug` |
| Install on device | `./gradlew installDebug` |
| Clean build | `./gradlew clean assembleDebug` |
| View APK location | `ls app/build/outputs/apk/debug/` |
| Sync dependencies | `./gradlew --refresh-dependencies` |
| Run unit tests | `./gradlew test` |

**ABOUT**
Made with joy and Claude Code CLI with stepfun 3.5 flash free in 60 minutes and 0 Euro.
This is a "Zero Code" mobile project fully generated by AI as a prototype. You can hire me.

## Screenshots

![App Screenshot](screenshot.jpg)
*Main interface - choose your input method*

![Analysis Result](analysis.jpg)
*AI analysis showing category, description, and key points*

![Transcription View](transcription.jpg)
*Full transcription with copy and share options*
