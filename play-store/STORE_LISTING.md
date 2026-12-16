# Froggy Blitz — Google Play Store Listing Pack

Use the ready-to-paste copy and checklist below when setting up or updating **Froggy Blitz** (`com.froggyblitz.app.jxdyyp`) in Google Play Console.

## Release Info (Next Release)

- **Version Code:** `4`
- **Version Name:** `3.1`
- **What's New (≤ 500 chars):**
  ```
  • Polished pond mini-games (Slot Machine, Treasure Chests, Lucky Lily Pads, Frog Hop & Tadpole Wheel) for smoother, bug-free play
  • Improved Android Back navigation during pond bonus games
  • Equipped rare frog skins now appear consistently on Progress and Session Summary screens
  • Improved audio reliability, Dark Mode legibility, and touch-target accessibility
  ```

## Store Listing Copy

- **App launcher name:** `Froggy Blitz` *(12 chars)*
- **Play Store title (29 / 30 chars):**
  `Froggy Blitz: Maths & English`
- **Short description (72 / 80 chars):**
  `Adaptive UK primary Maths & English game for ages 4–11. Build your pond!`
- **Full description:**
  ```
  Froggy Blitz is a fast-paced, adaptive learning game built for UK primary-school children (Reception to Year 6, ages 4–11).

  Hop into quick-fire Maths Blitz and English Blitz rounds that automatically adapt to each child's level! Covering 68 UK primary curriculum topics across Maths and English, Froggy Blitz builds lasting confidence through visual diagrams, interactive phonics and sentence builders, on-device UK read-aloud audio, and playful pond rewards.

  KEY FEATURES
  • Adaptive Maths & English: Questions dynamically adjust across 34 Maths topics and 34 English topics (phonics, spelling, grammar, punctuation, vocabulary, and reading) to grow each child's Maths Age and English Age.
  • Visual & Hands-On Learning: Crisp diagrams, phonics sound buttons, letter-tile scrambles, sentence builders, and optional offline UK read-aloud support.
  • Custom Frogs & Pond World: Create your own frog, spend earned stars in the Mystery Pond Shop, dress up in the Frog Wardrobe, and unlock pond pets, biomes, and rare frog skins.
  • Frog Stamp Book & Bonus Mini-Games: Earn surprise pond encounters (Lily-Pad Spinner, Sunken Treasure Chests, Lucky Lily Pads, Risk-or-Keep Frog Hop, and the Hot-Streak Tadpole Wheel) to collect 36 real and mythic frog stamps with an interactive croak soundboard.
  • Multiple Local Profiles: Ideal for siblings — each explorer gets their own custom frog, progress history, and clear parent-friendly stats.
  • Built for Children & Privacy: 100% offline and on-device. No adverts, no tracking, no in-app purchases, and no account required.
  ```
- **App icon (512×512 PNG):** Ready at `play-store/icon-512.png`
- **Category:** Education (or Educational Games)

## Play Console Policy Declarations

- **Data safety:** Does your app collect or share any of the required user data types? → **No**
- **Advertising ID / Ads:** Contains ads? → **No**
- **Target audience:** Select primary-school age groups (ages 4–11) and complete the **Families Policy** declaration.
- **Privacy Policy URL:** Enable GitHub Pages on this repository using the `/docs` folder — your Privacy Policy (`docs/index.html`) will be live at `https://<your-github-username>.github.io/<repo-name>/`.
- **App access:** All functionality is available without special access (no login needed).

## Automated Deployment via GitHub Actions

Once you push this project to GitHub and upload your **first** `.aab` manually in Play Console, future releases deploy automatically via `.github/workflows/play-store-release.yml`.

Add these 4 repository secrets in **GitHub → Settings → Secrets and variables → Actions**:
1. `KEYSTORE_BASE64` — Base64 string of your upload keystore (`my-upload-key.jks`, alias `upload`)
2. `STORE_PASSWORD` — Keystore password
3. `KEY_PASSWORD` — Key password for alias `upload`
4. `PLAY_SERVICE_ACCOUNT_JSON` — JSON key for a Google Cloud Service Account linked in **Play Console → Users and permissions** with Release Manager permissions
