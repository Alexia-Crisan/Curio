# Curio 1.0: demo script (10 minutes)

## 1. The day before

- **Phone A** has the debug app and the demo data. It is used for everything on screen.
- **Phone B** has the signed release app, as a spare and for the moderator.
- Both: charged, animations on, "Do not disturb" on, Wi-Fi known, phone data as a backup.
- Forum accounts, from `backend/functions` (the password stays in the terminal):

  ```powershell
  $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\keys\curio-admin.json"
  $env:DEMO_PASSWORD = Read-Host "Password for the demo accounts"
  node scripts/seed-demo.mjs --project curio-65354
  Remove-Item Env:DEMO_PASSWORD
  ```

- Phone A: sign in as `ana@curio.test`. Phone B: sign in as `moderator@curio.test`.
- Record a 2-minute video of the forum part. Play it if the internet fails.

## 2. Ten minutes before

On phone A choose the theme Space and the mode Guided, then prepare the day:

```powershell
adb shell am start -n com.example.curio/com.example.curio.debug.DebugDemoActivity --es preset demo_day
adb shell am force-stop com.example.curio
```

Wait two seconds between the two commands. The preset **replaces the learning data on that phone** with two complete days, a third topic started, a wrong answer from yesterday and a saved card with a note.

Turn airplane mode **on**. Lock the rotation.

## 3. The feed (3 min, airplane mode)

| Do | Say |
|---|---|
| Open Curio | The app picks one topic a day and says why: it continues a topic I started. |
| Swipe through the cards | Six cards, each with a source. A card counts after 3 seconds. |
| Tilt on the "Pe scurt" card | The gyroscope shows a hidden detail. Without a gyroscope you drag or press the button. |
| Answer the quiz, save a card | Saved cards and notes are in the Library. |
| Shake twice | The accelerometer brings a bonus card. Wait 3 seconds: a badge unlocks. |
| Show the review card | I got this wrong yesterday, so it comes back today. |

## 4. A complete day (1 min)

Finish the six cards. The phone vibrates and shows the celebration with three days in a row. Open Progress: the calendar, then the knowledge tree and the badges.

## 5. Light sensor and language (1 min)

- Settings, "Theme from light": cover the sensor for 3 seconds, then hold it to a lamp for 3 seconds.
- Change the language to English and back.

## 6. The forum (4 min, airplane mode off)

| Do | Expect |
|---|---|
| Open the forum, Space | Approved discussions |
| Post about yesterday's football match | Rejected as off-topic within about 30 seconds |
| Post a question with the number `0722 123 456` | Held for a moderator. The language model never receives it |
| Phone B: Moderation, approve it | It appears on phone A, and the badge "First thread" unlocks if it is the first one |
| Open an English discussion, "See translation" | Translated on the phone |

While waiting for the check, explain the three layers: fixed rules, language model, people.

Use an invented number that nobody has. Delete the post after the demo.

## 7. Privacy (1 min)

- Learning data stays on the phone.
- E-mail addresses are only in Firebase Authentication, not in forum documents.
- The server looks for personal data before any AI call and does not send such posts to the AI.
- The key of the language model is in Google Cloud Secret Manager.

## 8. If something fails

| Problem | Do |
|---|---|
| No internet | Play the recorded video of the forum |
| The check takes too long | Show Ana's older posts and the rejected post of `radu@curio.test` |
| A sensor does not react | Drag the tilt card; on an emulator use Extended controls, Virtual sensors |
| The app closes | Open it again: progress is kept |

## 9. After the demo

```powershell
adb shell am start -n com.example.curio/com.example.curio.debug.DebugDemoActivity --es preset fresh
cd backend\functions
node scripts/seed-demo.mjs --project curio-65354 --reset
```

The reset removes the demo accounts, the moderator included.

Other presets: `fresh`, `almost_there` (one card before the badge Curious Mind) and `two_themes`.
