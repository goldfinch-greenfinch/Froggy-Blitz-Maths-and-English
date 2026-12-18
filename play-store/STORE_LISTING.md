# Froggy Blitz — Google Play Store Listing as Code

**Froggy Blitz** (`com.froggyblitz.app.jxdyyp`) manages its Google Play Store presence directly from Git and syncs automatically through GitHub Actions (`.github/workflows/play-store-listing.yml`) using keyless OIDC authentication.

## Repository Layout

```text
play-store/
├── details.json                         # Contact email, website (and optional defaultLanguage / contactPhone)
├── listings/
│   ├── en-GB/                           # UK English store listing (primary)
│   │   ├── title.txt                    # ≤ 30 chars (no emojis, ALL CAPS, or promotional buzzwords)
│   │   ├── short_description.txt        # ≤ 80 chars
│   │   └── full_description.txt         # ≤ 4,000 chars
│   └── en-US/                           # US English store listing
│       ├── title.txt
│       ├── short_description.txt
│       └── full_description.txt
├── images/                              # Shared store graphics (or add per-locale overrides under listings/<locale>/images/)
│   ├── icon/icon-512.png                # 512×512 PNG (≤ 1 MB)
│   ├── featureGraphic/feature-graphic.png  # 1024×500 24-bit PNG (no alpha)
│   ├── phoneScreenshots/                # 6 phone screenshots (01..06, 1236×2400 24-bit PNG)
│   ├── sevenInchScreenshots/            # 6 7-inch tablet screenshots (01..06, 1200×1920 24-bit PNG)
│   └── tenInchScreenshots/              # 6 10-inch tablet screenshots (01..06, 1600×2560 24-bit PNG)
├── whatsnew/                            # Release notes automatically attached by play-store-release.yml
│   ├── whatsnew-en-GB                   # ≤ 500 chars (no file extension)
│   └── whatsnew-en-US                   # ≤ 500 chars (no file extension)
└── scripts/
    ├── requirements.txt
    └── sync_play_store.py               # Offline validator + Google Play Developer API v3 sync
```

## Regenerating Phone & Tablet Screenshots from Code

All 18 screenshots (phone, 7-inch tablet, and 10-inch tablet) in `play-store/images/` are rendered directly from the real Jetpack Compose UI using Robolectric Native Graphics (`PlayStoreScreenshotGeneratorTest`). To regenerate them after UI changes:

```bash
GENERATE_STORE_SCREENSHOTS=true ./gradlew :app:testDebugUnitTest --rerun-tasks --tests "com.example.PlayStoreScreenshotGeneratorTest"
for f in play-store/images/*Screenshots/*.png; do convert "$f" -alpha off -strip "PNG24:$f"; done
python3 play-store/scripts/sync_play_store.py --validate-only
```

## How Automation Works

1. **Pull Requests:** Changing anything under `play-store/` runs offline validation (`--validate-only`) checking character limits, Play metadata policy rules, JSON validity, and exact image dimensions/formats.
2. **Merge to `main`:** Editing `details.json`, `listings/**`, or `images/**` automatically syncs your text metadata, contact details, and changed graphics (detected via SHA-256) to Google Play Console.
   - Empty screenshot folders are skipped automatically, so existing Play Console screenshots are never wiped.
   - To add a YouTube promo video for a locale, create `play-store/listings/<locale>/video.txt` with the URL.
3. **Manual Runs:** From **GitHub → Actions → Sync Froggy Blitz Play Store Listing**, you can run a `dry_run` (validates against the Play API without committing), `skip_images`, `force_images`, or `changes_not_sent_for_review` (stages changes in Play Console for manual review submission).
4. **Release Notes:** `.github/workflows/play-store-release.yml` automatically uploads `play-store/whatsnew/whatsnew-<locale>` alongside every AAB release.

## Local Validation

Run anytime before committing:

```bash
python3 play-store/scripts/sync_play_store.py --validate-only
```

## One-Time Play Console Policy Declarations (Manual in Console)

These Play Console compliance forms cannot be set via the Publishing API and remain managed in the Console UI:

- **Data safety:** Collects or shares user data? → **No**
- **Ads:** Contains ads? → **No**
- **Target audience:** Ages 4–11 (**Families Policy** declaration)
- **Privacy Policy URL:** `https://goldfinch-greenfinch.github.io/Froggy-Blitz-Maths-and-English/` (served from `docs/index.html`)
- **Category:** Education (or Educational Games)
- **App access:** All functionality available without special access
