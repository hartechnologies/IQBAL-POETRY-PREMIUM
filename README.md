# IQBAL'S POETRY PREMIUM BY H.A.R. Technologies

An offline-first Android reader for Allama Muhammad Iqbal's Urdu and Persian poetry.

## App features
- Offline catalogue of original Urdu and Persian verse
- Search poem titles and poem text
- Filter by language and collection
- Dedicated reading screen with adjustable text size
- Local favourites and recent reading history
- Light/dark appearance toggle
- Share a selected poem using Android's share sheet
- H.A.R. branded launcher icon
- No audio and no network permission

## Poetry catalogue and sources
The Android build imports original Urdu/Persian verse from the 11 collection folders in the public Iqbal Demystified dataset. Its README identifies Iqbal Academy Pakistan as the major source of the data and the International Iqbal Society as a supporting project partner:
https://github.com/AzeemGhumman/iqbal-demystified-dataset

Only poem headings and original Urdu/Persian verse are imported. English translations, commentary, explanatory notes, audio links and community content are deliberately excluded. The source dataset has 1,440 poem YAML records; the build script checks the generated catalogue and fails rather than packaging an unexpectedly small partial import.

Iqbal Academy Pakistan's Iqbal Cyber Library terms state that the Works of Iqbal are free from copyright with effect from 1 January 1989, while IAP publications and editorial material have separate restrictions:
https://www.iqbalcyberlibrary.net/en/termofuse.php

The catalogue importer is at `tools/import_iqbal_dataset.py`. GitHub Actions checks out the source dataset, generates the bundled JSON asset, then builds the offline APK. The app does not fetch poetry from the internet at runtime.

## Build
Push to `main` or manually run **Build Android APK** from GitHub Actions. The workflow uploads `app-debug.apk` as the `Iqbals-Poetry-Premium-debug-apk` artifact.

## Important editorial note
The app presents the original verse as a reading catalogue. It does not include modern English translations or copyrighted editorial commentary. Textual accuracy should be reviewed against authoritative editions before a public release.
