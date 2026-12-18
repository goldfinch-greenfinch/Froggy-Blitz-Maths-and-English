# Froggy Blitz: Maths & English

An offline-first, adaptive Android learning game built for UK primary-school children (Reception to Year 6, ages 4–11).

- **Package ID:** `com.froggyblitz.app.jxdyyp`
- **Current Release:** `3.2` (`baseVersionCode = 5`, auto-incremented per GitHub Actions run)
- **Min / Target SDK:** Android 7.0 (API 24) / Android 16 (API 36)

## Highlights

- **Adaptive Maths & English:** 74 UK primary curriculum topics (34 Maths + 40 English covering phonics, spelling, grammar, punctuation, vocabulary, and reading) that dynamically adapt to each child's Maths Age and English Age.
- **Interactive Learning:** Visual diagrams, phonics sound buttons, letter-tile scrambles, sentence builders, and optional on-device UK read-aloud audio.
- **Custom Frogs & Pond World:** Multiple local profiles, Frog Creator, Mystery Pond Shop, Wardrobe outfits, pond pets, biomes, rare frog skins, bonus pond mini-games, and a 36-stamp Frog Stamp Book.
- **100% On-Device & Child-Safe:** Completely offline using local Room storage — no adverts, no analytics/trackers, no in-app purchases, and no accounts required. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) (also published from `docs/index.html`).

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3
- **Architecture:** MVVM with `ViewModel`, Kotlin Coroutines & `StateFlow`, Navigation Compose
- **Persistence:** Room (SQLite) via KSP
- **Testing:** JUnit 4, Coroutines Test, Robolectric
- **Build System:** Gradle 9.3 (Kotlin DSL), AGP 9.1, JDK 21

## Local Development

Ensure JDK 21 and the Android SDK are installed, then run:

```bash
# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Run Android Lint
./gradlew :app:lintDebug

# Build debug APK (requires debug.keystore in project root)
./gradlew :app:assembleDebug

# Build signed release AAB
KEYSTORE_PATH=/path/to/my-upload-key.jks \
STORE_PASSWORD=... \
KEY_PASSWORD=... \
./gradlew :app:bundleRelease
```

## CI/CD & Google Play Releases (GitHub Actions)

### 1. Continuous Integration (`.github/workflows/android-ci.yml`)
Runs automatically on every push to `main`/`master` and on pull requests:
- Generates a temporary CI debug keystore if `debug.keystore.base64` is not present.
- Runs `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`.
- Uploads `app-debug.apk` as a workflow artifact.

### 2. Google Play Release (`.github/workflows/play-store-release.yml`)
Runs automatically on pushes to `main` (uploading to the `internal` testing track) or manually from the **Actions** tab on `main` (choose `track`—including deliberate `production` releases—`status`, and whether to upload to Play Console):
- Runs unit tests and builds a signed `app-release.aab`.
- Saves `froggy-blitz-release-aab` as a downloadable workflow artifact.
- Authenticates keyless via GitHub Actions OIDC and Google Workload Identity Federation (no JSON service account key secret needed) and uploads the `.aab` alongside localized release notes from `play-store/whatsnew/` to Google Play Console for `com.froggyblitz.app.jxdyyp`.

### 3. Google Play Store Listing as Code (`.github/workflows/play-store-listing.yml`)
Validates store metadata and graphics on pull requests, and automatically syncs changes under `play-store/` (`details.json`, `listings/**`, and `images/**`) to Google Play Console on pushes to `main` (or on demand via `workflow_dispatch` with dry-run and stage-only options) via the same keyless OIDC setup.

#### Required GitHub Repository Secrets
Add these under **Settings → Secrets and variables → Actions**:

| Secret | Purpose |
| --- | --- |
| `KEYSTORE_BASE64` | Base64-encoded upload keystore (`.jks`) containing key alias `upload` |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Key password for alias `upload` |

Store listing files, graphics, and instructions live in [play-store/STORE_LISTING.md](play-store/STORE_LISTING.md).
