# Curio

Curio is an adaptive Android discovery and learning app. Its learning features work offline. It delivers one daily feed of bite-sized educational cards, helping users cultivate lifelong curiosity habits through curated themes in Space and Art.

## Features
- **Daily Feed:** 6 cards per day with a personalized topic selection, featuring a "why this" explanation line and optional daily review cards.
- **Hardware Integration:** Tilt cards (gyroscope), shake-to-discover bonus cards (accelerometer), haptic vibration feedback on day completion, and automatic dark mode switching via the ambient light sensor.
- **Library & Notes:** Saved bookmarks and personal journal notes for any discovery.
- **Progress & Knowledge Tree:** Interactive progress calendar, 12 unlockable achievement badges (3 of them for the forum), and a growing visual knowledge tree.
- **Sharing & Social:** Card sharing with Messenger badge integration.
- **Bilingual (RO/EN):** Full Romanian and English interface and content localization.
- **Community Forum:** User registration, email verification, profile privacy, secure Firestore rules, automated server-side moderation (Cloud Functions + Anthropic AI with on-topic and personal data checks), and community thread/reply discussions.

## Building the Project
1. Open the project folder in **Android Studio** (Koala or newer).
2. Ensure **JDK 17** is configured in Project Structure.
3. Sync project with Gradle files.

## Running Tests
- **Android Unit Tests:** `./gradlew testDebugUnitTest`
- **Android Instrumented Tests:** `./gradlew connectedDebugAndroidTest`
- **Backend Firestore Rules & Functions Tests:** `npm test` inside `backend/` and `backend/functions/`
- **Content Ingestion & Translation Tools:** `py -m unittest discover -s tests -t .` inside `tools/ingest/`

## Firebase & Secrets Configuration
- **Firebase Project:** `curio-65354`
- **Not in Repository:** API keys, Firebase service account `.json` keys, and `.secret.local` files are strictly excluded from version control.
- **Public Client Config:** `google-services.json` is public client metadata and is included in `app/`.
- **Secret Manager:** The Anthropic AI API key is securely stored in Google Cloud Secret Manager and accessed exclusively by Cloud Functions.

## Privacy Summary
- **Learning data:** Progress, saved cards, notes and answers stay on the phone. They are excluded from cloud backup.
- **Authentication:** User email addresses reside exclusively in Firebase Authentication and are never stored in Firestore documents.
- **Forum Privacy:** User profiles (`users/{uid}`) are readable only by their respective owners and moderators.
- **Data Moderation & Filtering:** Personal data (emails, phone numbers, CNPs) is detected on the server by fixed rules, before any AI call. Such posts are held for a moderator and never sent to the AI.
- **Offline:** Cards, pictures, videos, notes and progress work without internet. Accounts, the forum and downloading the translation model need a connection.
