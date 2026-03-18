# AGENTS.md

## Project Overview

**Project Name:** Explain My Life - AI-Powered Document Analyzer

**Purpose:** A modern Android application that uses camera, gallery, or file uploads to capture documents, extracts text via OCR (Google ML Kit), and provides AI-powered analysis including categorization, transcription, description, and summaries. The app demonstrates advanced Android development with Jetpack Compose, CameraX, and OpenRouter API integration.

**Main Technologies:**
- **Language:** Kotlin (100%)
- **Build System:** Gradle with Kotlin DSL (build.gradle.kts)
- **UI Framework:** Jetpack Compose + Material 3
- **Architecture:** MVVM + Repository pattern
- **Target Platform:** Android API 24-34
- **Key Components:**
  - CameraX for camera capture
  - ML Kit Text Recognition for OCR
  - Ktor for OpenRouter API calls
  - Kotlin Coroutines & Flow for async
  - StateFlow for state management

**High-Level Architecture:**
- Single-activity Compose app (`MainActivity`)
- Repository pattern separating data sources (OCR, AI)
- ViewModel with StateFlow for UI state
- Services layer for OCR and AI operations
- Handlers for camera, file picking, permissions
- Material 3 theming with custom colors

---

## Repository Structure

```
explainmylife/
├── .git/                      # Git repository (auto-generated)
├── .gradle/                   # Gradle cache (auto-generated)
├── app/                       # Main application module
│   ├── build.gradle.kts      # App-level Gradle configuration (Kotlin DSL)
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml    # App permissions, FileProvider
│           ├── res/                   # Resources (drawables, values, xml)
│           │   ├── drawable/          # App icons, background image
│           │   ├── mipmap-*/          # Launcher icons
│           │   ├── values/            # strings.xml, styles.xml
│           │   └── xml/               # file_paths.xml (FileProvider)
│           └── java/com/example/explainmylife/
│               ├── MainActivity.kt
│               ├── data/
│               │   ├── model/
│               │   │   ├── DocumentType.kt
│               │   │   ├── ExplainResult.kt
│               │   │   └── UiState.kt
│               │   ├── repository/
│               │   │   ├── ExplainRepository.kt
│               │   │   ├── OcrService.kt
│               │   │   └── AiService.kt
│               │   └── services/
│               │       ├── OcrServiceImpl.kt
│               │       ├── AiServiceImpl.kt
│               │       ├── ApiModels.kt
│               │       └── OpenRouterConfig.kt
│               ├── ui/
│               │   ├── screens/
│               │   │   └── MainScreen.kt
│               │   ├── components/
│               │   │   ├── ActionButtons.kt
│               │   │   ├── CategoryBadge.kt
│               │   │   ├── LoadingScreen.kt
│               │   │   └── ResultCard.kt
│               │   ├── theme/
│               │   │   └── Theme.kt
│               │   └── viewmodel/
│               │       ├── MainViewModel.kt
│               │       └── MainViewModelFactory.kt
│               ├── handlers/
│               │   ├── CameraHandler.kt
│               │   ├── FilePickerHandler.kt
│               │   ├── PermissionHandler.kt
│               │   └── FileProviderHelper.kt
│               └── utils/
│                   ├── ClipboardUtils.kt
│                   ├── FileUtils.kt
│                   └── ShareUtils.kt
├── build.gradle.kts           # Project-level Gradle (plugins only)
├── settings.gradle            # Project settings and module inclusion
├── gradlew                    # Unix Gradle wrapper script (executable)
├── gradlew.bat                # Windows Gradle wrapper script
├── gradle/                    # Gradle wrapper distribution
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── gradle.properties         # Project-wide Gradle settings
├── README.md                 # User-facing documentation
├── AGENTS.md                 # This file (agent guidelines)
└── background.png            # App background image
```

**Core Logic Locations:**
- Main UI: `app/src/main/java/com/example/explainmylife/ui/screens/MainScreen.kt`
- Business Logic: `app/src/main/java/com/example/explainmylife/ui/viewmodel/MainViewModel.kt`
- Data Layer: `app/src/main/java/com/example/explainmylife/data/`
- Services: `app/src/main/java/com/example/explainmylife/data/services/`

**Configuration Files:**
- `app/build.gradle.kts` - Dependencies, SDK versions, Compose config
- `build.gradle.kts` (root) - Plugins and classpath
- `settings.gradle` - Project settings
- `gradle.properties` - Gradle properties (JVM target, AndroidX)
- `app/src/main/AndroidManifest.xml` - Permissions, FileProvider, activity config
- `app/src/main/res/values/strings.xml` - All UI strings
- `app/src/main/res/xml/file_paths.xml` - FileProvider paths
- `app/src/main/java/com/example/explainmylife/data/services/OpenRouterConfig.kt` - **API key configuration**

---

## Development Workflow

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK with API level 34 installed
- Gradle 8.0+ wrapper included

### First-Time Setup

1. **Configure OpenRouter API Key:**
   Edit `app/src/main/java/com/example/explainmylife/data/services/OpenRouterConfig.kt`:
   ```kotlin
   const val API_KEY = "your-actual-openrouter-api-key-here"
   ```

2. **Ensure Gradle wrapper is executable:**
   ```bash
   chmod +x gradlew
   ```

3. **Sync project in Android Studio:**
   - Open project in Android Studio
   - Wait for Gradle sync to complete
   - If sync fails, run `./gradlew --refresh-dependencies`

### Building

```bash
# Debug build
./gradlew assembleDebug

# Build and install on connected device/emulator
./gradlew installDebug

# Clean build
./gradlew clean assembleDebug

# Using build script
./build.sh
```

**Output:**
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release.apk`

### Running Tests

**Current Status:** No tests exist. The project relies on manual testing.

If adding tests:
```bash
# Unit tests (JVM)
./gradlew test

# Instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest
```

---

## Coding Guidelines

### Language & Style
- **Kotlin Version:** 1.9.10
- **Code Formatting:** Standard Android/Kotlin conventions. Use 4 spaces for indentation.
- **Line Length:** Target 100-120 characters.
- **Imports:** Organize automatically in Android Studio (Code > Optimize Imports). Order: `kotlinx.*`, `androidx.*`, `android.*`, `java.*`, third-party, project.
- **Trailing Commas:** Use for multi-line collections and function parameters.

### Naming Conventions
- **Classes/Interfaces:** `UpperCamelCase` (e.g., `MainViewModel`, `ExplainRepository`)
- **Objects:** `UpperCamelCase` (e.g., `OpenRouterConfig`)
- **Methods/Functions:** `lowerCamelCase` (e.g., `processImage()`, `extractText()`)
- **Properties/Variables:** `lowerCamelCase` for mutable (`var`), prefer `val` for immutables
- **Constants:** `UPPER_SNAKE_CASE` for `const val` in objects/companions
- **Packages:** All lowercase (e.g., `com.example.explainmylife`)
- **Files:** Match the primary class name (e.g., `MainViewModel.kt` contains `MainViewModel`)

### Kotlin Specific
- Prefer expression bodies for simple functions: `fun foo() = bar`
- Use string templates instead of concatenation: `"Hello $name"`
- Use nullable types only when necessary; prefer non-null with `?.let` or `elvis`
- For collections, prefer immutable types (`List`, `Map`, `Set`) over mutable
- Use `sealed class` for restricted type hierarchies (like `UiState`)
- Use `data class` for model classes with equals/hashCode/toString
- Prefer `coroutineScope` or `supervisorScope` for structured concurrency
- Use `Result` type for operations that can fail

### Compose Guidelines
- Use Material 3 components (`androidx.compose.material3.*`)
- Prefer `@Composable` functions with minimal parameters; use state hoisting
- Use `Modifier` for layout, styling, and interaction
- Follow single-responsibility: each composable should do one thing well
- Use descriptive names: `ResultCard`, `LoadingScreen`, `CategoryBadge`
- Extract reusable UI into separate composables
- Use `remember` and `derivedStateOf` for expensive calculations
- Handle accessibility: contentDescription, semantics

### Error Handling
- Use `Result<T>` for suspend functions that can fail (OCR, API calls)
- Log errors using `Log.e(TAG, "message", exception)` or Timber in production
- Show user-friendly messages in UI (no stack traces)
- Avoid empty catch blocks; at minimum log the error
- Use `try-catch` in ViewModel coroutines and emit `UiState.Error`
- For network errors, implement retry logic with exponential backoff (future)

### Android Specific
- Use Activity Result API (`rememberLauncherForActivityResult`) - no deprecated `onActivityResult`
- Use FileProvider for sharing file URIs with camera app
- Request runtime permissions (CAMERA, READ_MEDIA_*) for Android 6.0+
- Handle configuration changes via ViewModel (state survives rotation)
- Use `Dispatchers.IO` for I/O operations (OCR, file reading, network)
- Use `Dispatchers.Main` for UI updates
- Keep heavy work off the main thread; never block UI

### Architecture Rules
- **Separation of Concerns:**
  - UI (Composables) → ViewModel → Repository → Services
  - UI does NOT call services directly
  - ViewModel does NOT hold Context references
- **State Management:** ViewModel exposes `StateFlow<UiState>`; UI collects with `collectAsState()`
- **Dependencies:** Services injected via constructor (Repository pattern)
- **Data Flow:** One-directional (UI events → ViewModel → Repository → Services → results flow back)

---

## What Agents SHOULD Modify

- `app/src/main/java/com/example/explainmylife/data/` - Models, repository, services
- `app/src/main/java/com/example/explainmylife/ui/` - All UI code (screens, components, theme, viewmodel)
- `app/src/main/java/com/example/explainmylife/handlers/` - Camera, file picker, permissions
- `app/src/main/java/com/example/explainmylife/utils/` - Utility functions
- `app/build.gradle.kts` - Dependencies, SDK versions, build types, Compose config
- `build.gradle.kts` (root) - Plugin versions, repositories
- `settings.gradle` - Project settings (rootProject.name, includes)
- `gradle.properties` - Gradle properties (JVM target, AndroidX)
- `app/src/main/AndroidManifest.xml` - Permissions, components, FileProvider
- `app/src/main/res/` - String resources, colors, styles, drawables, xml configs
- `README.md` - User documentation (keep in sync with features)
- `AGENTS.md` - If workflows or conventions change
- `build.sh` - Build script (ensure it works with current setup)

### What Agents MUST NOT Modify

- **Do NOT alter** `.git/` directory or git internals
- **Do NOT commit** generated build artifacts: `build/`, `.gradle/`, APKs, `.apk` files
- **Do NOT modify** Gradle wrapper files (`gradle/wrapper/*`) unless updating wrapper version explicitly
- **Do NOT change** project structure/package names without explicit instruction
- **Do NOT add** new modules without explicit approval
- **Do NOT share** or commit API keys, secrets, or credentials (see Security section)
- **Do NOT downgrade** SDK versions or dependencies without good reason
- **Do NOT remove** existing functionality without discussing with user

---

## Configuration Details

### OpenRouter API
- **Config File:** `OpenRouterConfig.kt`
- **Base URL:** `https://openrouter.ai/api/v1`
- **Default Model:** `anthropic/claude-3-haiku` (can be changed in config)
- **API Key:** **Must be set manually** before building/running
- **Authentication:** Bearer token in `Authorization` header
- **Prompt Engineering:** System prompt instructs AI to return JSON with `category`, `transcription`, `description`, `summary`, `confidence`

### Permissions Required
- `CAMERA` - For taking photos
- `READ_MEDIA_IMAGES` (API 33+) or `READ_EXTERNAL_STORAGE` (legacy) - For gallery/file access
- `WRITE_EXTERNAL_STORAGE` (legacy, API 28 and below) - For camera file output
- `INTERNET` - For OpenRouter API calls

### Supported File Types
- Images: JPG, PNG, GIF, WebP (tested with JPG/PNG)
- PDF: All PDFs (rendered page-by-page via `PdfRenderer`)

### OCR Processing
- Uses Google ML Kit Text Recognition (on-device, no network)
- Processes bitmaps via `InputImage.fromBitmap()`
- For PDFs: renders each page to bitmap with `PdfRenderer`, runs OCR on each, concatenates results
- Limitations: Small text, rotated text, poor image quality reduce accuracy

### AI Analysis
- Sends extracted text to OpenRouter with system prompt
- Expected JSON response mapped to `ExplainResult` data class
- Fallback category inference if JSON parsing fails
- Timeout: 60s total (15s connect, 30s socket, 60s request)

---

## Testing Strategy

### Manual Testing Checklist

**Camera Flow:**
- [ ] App launches without crash
- [ ] Camera permission requested on first camera use
- [ ] Permission denied shows dialog with "Grant Permissions" button
- [ ] Taking photo saves image and returns to app
- [ ] Image preview displayed after capture
- [ ] OCR processes image (may take 2-5 seconds)
- [ ] AI result displayed with category badge

**Gallery Flow:**
- [ ] "Choose from Gallery" opens system picker
- [ ] Selecting image starts processing
- [ ] Supported image types (JPG, PNG) work
- [ ] Invalid selection shows error state

**File Picker (PDF):**
- [ ] "Upload File" opens document picker
- [ ] PDF selected, reading completes
- [ ] Multi-page PDFs processed (progress may be slow)
- [ ] Text extracted from all pages

**OCR Accuracy:**
- [ ] Clear documents: high-quality transcription
- [ ] Handwritten: limited accuracy (expected)
- [ ] Skewed/rotated: partial extraction
- [ ] Low resolution: may fail or produce garbled text

**AI Analysis:**
- [ ] Bills (invoices, receipts) categorized as "bill"
- [ ] Legal documents (contracts) categorized as "legal"
- [ ] Medical documents (prescriptions) categorized as "medical"
- [ ] Sheet music categorized as "music"
- [ ] Other documents fallback to "other"
- [ ] Summary has 5 bullet points
- [ ] Description is 1-2 sentences

**UI/UX:**
- [ ] Material 3 theme applied correctly
- [ ] Dark mode supported (tests automatically if system dark)
- [ ] Background image displays with semi-transparent overlay
- [ ] Loading state shows progress indicator
- [ ] Error state shows message and retry button
- [ ] Copy button copies full transcription to clipboard
- [ ] Share button opens Android share sheet with formatted text
- [ ] "New Scan" button resets to initial state

**Edge Cases:**
- [ ] Blank image (no text) shows "No text found" error
- [ ] Network failure shows error with retry
- [ ] Invalid API response shows descriptive error
- [ ] Very large PDF (>10 pages) processes but may be slow
- [ ] App survives rotation (ViewModel preserves state)

### Performance Considerations
- **Image Downsampling:** Images are loaded at full resolution; large photos (>4K) may cause OOM. Future: downsample to max 2048px.
- **PDF Processing:** Each page rendered sequentially; show progress indicator for multi-page docs.
- **OCR Speed:** On-device, typically 1-3 seconds per image; 2-5 seconds for 10-page PDF.
- **Network Latency:** OpenRouter call adds 2-10 seconds depending on model and network.
- **Memory:** Bitmaps and PDF bitmaps should be recycled after use (implemented in OcrService).

---

## Security & Safety

### API Key Management
- **Never commit** OpenRouter API key to version control
- For shared/development: use `local.properties` or environment variables (TODO)
- For production: consider backend proxy to avoid exposing API key in client
- Current implementation: **hardcoded placeholder** in `OpenRouterConfig.kt`
- **Before any release:** Implement secure key storage (e.g., Android Keystore, build config field)

### FileProvider Security
- Uses exclusive `external-files-path` for app-specific storage
- Images saved to `context.getExternalFilesDirs("Pictures")` (private to app)
- URI permissions granted temporarily via `grantUriPermissions=true`
- No global file system exposure

### Data Privacy
- App does **not** store documents locally beyond processing session
- OCR runs **on-device**; no image data leaves device before text extraction
- Only extracted text is sent to OpenRouter API (not the image)
- No analytics, crash reporting, or third-party trackers
- User data is not persisted (future: optional history with encryption)

### Web/Network Security
- Uses HTTPS for OpenRouter API
- Validates SSL certificates via default Ktor engine
- No WebView component (avoids XSS risks)
- No JavaScript execution on external content (only AI response parsing)
- AI response JSON parsed with `kotlinx.serialization` (type-safe)

### Dependency Policy
- Only stable libraries from Google (AndroidX), JetBrains (Kotlin), or well-known OSS (Ktor, Coil)
- Specific versions pinned (no dynamic `+` selectors)
- Review licenses: All dependencies are Apache 2.0 or MIT (permissive)
- Keep dependencies updated but avoid major version jumps without testing

---

## Adding New Features

### Example: Add Confidence Display
1. Update `ExplainResult` model if needed (already has `confidence: Float?`)
2. In `ResultCard.kt`, add a Text composable showing confidence percentage
3. Format as `"Confidence: ${(result.confidence * 100).toInt()}%"` or `"N/A"` if null
4. Style with appropriate color (green for high >80%, yellow for medium, red for low <50%)
5. Update `README.md` under "Features" to mention confidence display

### Example: Add Category Icons
1. Add vector drawable resources: `ic_category_bill.xml`, `ic_category_legal.xml`, etc.
2. Extend `DocumentType` enum to include icon resource ID: `@DrawableRes val iconRes`
3. Update `CategoryBadge` composable to include `Icon` before text
4. Use `painterResource` to load drawable
5. Test all category icons appear correctly

### Example: Add History (Room Database)
1. Add Room dependencies (`androidx.room:room-ktx`)
2. Create `HistoryEntity` data class with fields: id, category, transcription, timestamp, etc.
3. Create `HistoryDao` with `@Query`, `@Insert`, `@Delete`
4. Create `AppDatabase` singleton
5. Add `HistoryRepository` to data layer
6. Inject into `MainViewModel` (update factory)
7. In `MainViewModel`, on successful analysis, save to history
8. Create `HistoryScreen` composable with `LazyColumn` of past entries
9. Add navigation (using `NavHost` and `NavController`)
10. Update `AGENTS.md` and `README.md` accordingly

---

## Build Script (build.sh)

The included `build.sh` performs a clean build and outputs the APK path:
```bash
chmod +x build.sh
./build.sh
```

It runs:
1. `./gradlew clean assembleDebug`
2. Echoes APK location
3. Changes to APK directory (optional)

**For CI/CD:** Add `./gradlew test` after build to run unit tests.

---

## Dependency Versions

Current key versions (see `app/build.gradle.kts` for full list):
- Kotlin: 1.9.10
- Compile SDK: 34
- Min SDK: 24
- Target SDK: 34
- Compose BOM: 2023.10.01
- Material 3: from BOM
- CameraX: 1.3.0
- ML Kit Text Recognition: 20.0.0
- Ktor: 2.3.5
- Kotlinx Serialization: 1.6.0
- Coroutines: 1.7.3
- Coil (Compose): 2.5.0
- Lifecycle ViewModel Compose: from lifecycle 2.7.0

---

## Troubleshooting

**Build fails with "Could not resolve all files":**
- Run `./gradlew --refresh-dependencies`
- Check internet connection
- Verify `google()` and `mavenCentral()` repositories in `settings.gradle`

**"Execution failed for task ':app:mergeDebugResources'"**:
- Clean build: `./gradlew clean`
- Invalidate caches in Android Studio: File > Invalidate Caches
- Check for duplicate resources

**Camera crashes on some devices:**
- CameraX should handle device fragmentation, but some devices have bugs
- Ensure FileProvider paths are correct
- Test on physical device; emulator may not have camera

**PDF processing fails:**
- `PdfRenderer` requires API 21+ (minSdk is 24, so OK)
- Corrupted PDFs will throw exceptions (caught and show error)
- Very large PDFs may OOM - limit pages in production

**OCR returns no text:**
- Image may be too dark, blurry, or rotated
- Try enhancing image contrast/quality before capture
- Check camera focus; ensure document is well-lit

**OpenRouter API "401 Unauthorized":**
- API key not set or incorrect in `OpenRouterConfig.kt`
- Rebuild after editing config (Gradle may cache)
- Verify API key has credits and correct model access

**Network errors (timeout, connection failed):**
- Check device/emulator has internet
- OpenRouter may be rate limiting - check dashboard
- Consider adding exponential backoff retry

---

## Final Notes for Agents

- This is a modern, Compose-based Android app. All code is Kotlin, no Java.
- The architecture is clean (MVVM + Repository). Maintain separation of concerns.
- The AI API integration is simple but functional. Could be improved with:
  - Proper error handling and retry logic
  - Streaming responses (not currently needed)
  - Rate limiting and caching
- The codebase is relatively small (~2,000 lines). Keep it that way - avoid overengineering.
- If asked to add features, first assess whether they fit the core app purpose: **document capture → OCR → AI analysis**.
- Always test on a physical device if possible (camera, file picker work better).
- When modifying, follow existing patterns (e.g., use ` UiState` sealed class for states, `Result<T>` for service calls).
- Update this `AGENTS.md` if you change the architecture, build process, or add new tech stack components.

---

*Created for: Explain My Life Android app*
*Last updated: 2026-03-17*
*Architecture: MVVM + Repository, Jetpack Compose, Google ML Kit, Ktor/OpenRouter*
