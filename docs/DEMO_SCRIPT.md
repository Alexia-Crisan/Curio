# Curio 1.0 Demo Script (10 Minutes)

## 1. Before the Demo (5 min)
- **Environment:** Phone charged, system animations enabled, airplane mode turned on for offline parts.
- **Demo Presets (ADB):**
  - Fresh state: `adb shell am start -n com.example.curio/com.example.curio.debug.DebugDemoActivity --es preset fresh`
  - Almost there state: `adb shell am start -n com.example.curio/com.example.curio.debug.DebugDemoActivity --es preset almost_there`
  - Two themes state: `adb shell am start -n com.example.curio/com.example.curio.debug.DebugDemoActivity --es preset two_themes`
- **Forum Demo Accounts:** Seeded test accounts (`ana@curio.test`, `radu@curio.test`, etc. with verified emails) created via `seed-demo.mjs`.

## 2. Scene 1: Daily Feed & Personal Discovery (2 min)
- **Feed & Reason Line:** Open the app; point out the daily feed with 6 cards and the personalized "why this" recommendation line.
- **Tilt & Shake:** Tilt a knowledge card past 15° to reveal the hidden detail. Shake the device twice to discover a bonus card (on the emulator: Extended controls → Virtual sensors).
- **Quiz & Library:** Answer a quiz card and tap the heart icon to save the card. Add a personal note in the Detail view and verify it appears in the Library tab.

## 3. Scene 2: Day Complete Celebration & Progress (1 min)
- **Day Complete:** Swipe through the remaining cards. 3 seconds after the 6th card, the haptic vibration pulse plays and the celebration overlay pops up with confetti, topic title, and streak counter ("🔥 3 days in a row").
- **Progress & Tree:** Tap "See progress" to view the calendar and open the interactive Knowledge Tree showing leaves and stage progression.

## 4. Scene 3: Hardware Integration (Light Sensor) (1 min)
- **Ambient Light Sensor:** Navigate to Settings. Cover the light sensor for 3 seconds or shine a lamp for 3 seconds to demonstrate automatic switching between light and dark themes.

## 5. Scene 4: Sharing & Bilingual Support (1 min)
- **Sharing:** Tap share on a discovery card and choose a target app to trigger the sharing flow and Messenger badge unlock.
- **Language Switch:** Switch system/app language to English in Settings. Show that menus, content cards, and forum threads support English (with forum "See translation").

## 6. Scene 5: Community Forum & AI Moderation (3 min)
- **User Authentication & Email Verification:** Sign in with a test account (`ana@curio.test`). Explain that posting requires email verification (`verified()` security rules).
- **On-Topic Moderation & Personal Data Guard:**
  - Submit an off-topic post (e.g. sports score) -> automatically rejected (`off_topic`).
  - Submit a post containing a phone number (`0722 123 456`) -> intercepted before any AI call and held for review (`personal_data`).
- **Moderator Queue:** Switch to a moderator account (`role: "moderator"`), open the Moderator queue, and approve the held post. Show that social counters (`stats.threadsApproved`) update instantly on the server.

## 7. Scene 6: Privacy & Trust Summary (1 min)
- **Data Minimization:** Summarize that user emails reside strictly in Firebase Authentication and never in Firestore.
- **AI Safety:** Explain that personal data is detected on our server before any AI call, and such posts are never sent to the AI, and the Anthropic key lives securely in Google Cloud Secret Manager.

## 8. After the Demo
- Reset demo state using `adb shell am start -n com.example.curio/com.example.curio.debug.DebugDemoActivity --es preset fresh` (or run `node scripts/seed-demo.mjs --project curio-65354 --reset`).
