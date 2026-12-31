# Test record, version 1.0

Fill in the result (OK, or what happened), the date and your initials. If a check fails, fix it and add a new date next to the old one.

**Commit tested:** ____ · **Phones:** 1. ____ (Android __) · 2. ____ (Android __)

## 1. Automated tests

| Command | Result | Date |
|---|---|---|
| `.\gradlew.bat testDebugUnitTest` | | |
| `.\gradlew.bat connectedDebugAndroidTest` | | |
| `.\gradlew.bat lintDebug` | | |
| `npm test` in `backend/functions` | | |
| `npm test` in `backend` (Firestore rules) | | |
| `py -m unittest discover -s tests -t .` in `tools/ingest` | | |
| `py tools\content_report.py` | | |
| GitHub: jobs `build`, `backend`, `tools` on `main` | | |

## 2. Success criteria

Copy the results into section 1.1 of `CURIO_requirements_and_diagrams.md`.

| # | How to measure | Target | Phone 1 | Phone 2 |
|---|---|---|---|---|
| SC1 | Fresh install, airplane mode, use every learning screen | All work | | |
| SC2 | Force-stop, then open 5 times. Time from the tap to the first card, median | Under 2 s | | |
| SC3a | 10 separate shakes over several days or after a reset (at most 3 bonus cards a day; the message also counts as detected) | 10 of 10 | | |
| SC3b | Walk 2 minutes with the feed open | 0 bonus cards | | |
| SC4 | Tilt the "Pe scurt" card; then turn "Tilt cards" off and drag | No visible lag; same detail | | |
| SC5 | `ProgressCalculatorTest`, `ProgressReviewTest` | Pass | | |
| SC6 | `py tools\content_report.py` | 84 daily cards, 0 errors | | |
| SC7 | Section 3, both phones | No crash | | |
| SC8 | Section 5 | 4 of 5 people | | |

For SC2 you can also run `adb shell am start -S -W com.example.curio/.MainActivity` and read `TotalTime`. It measures the first frame, not the first card, so note which one you used.

## 3. Release app, on each phone

| # | Check | Phone 1 | Phone 2 |
|---|---|---|---|
| 1 | Fresh install: onboarding, first card | | |
| 2 | Six cards, quiz, picture, video, celebration | | |
| 3 | Details of a picture, a video and a quiz card | | |
| 4 | Tilt, shake, light sensor, vibration | | |
| 5 | Save, note, Library, history | | |
| 6 | Calendar, past day, badges, tree | | |
| 7 | Share a card; cancel a share | | |
| 8 | English, then Romanian again | | |
| 9 | Largest font on every screen: no text is cut | | |
| 10 | TalkBack: feed, Details, badges, forum | | |
| 11 | Reset progress: everything is empty | | |
| 12 | Install over the previous version: data is kept | | |
| 13 | All of 1 to 7 in airplane mode | | |

## 4. Forum and accounts, on the real project

Before you start: rules, indexes and functions are deployed from `main`. You need one normal account and one moderator.

| # | Do | Expect | Result | Date |
|---|---|---|---|---|
| 1 | Register with a new address | An e-mail arrives; posting is refused until you confirm | | |
| 2 | Space: "De ce are Saturn inele?" | Approved within about 30 s | | |
| 3 | Space: a football result | Rejected, off-topic | | |
| 4 | Space: a fact without a source | Held, no source | | |
| 5 | Space: a fact with a NASA link that supports it | Approved | | |
| 6 | A post with `0722 123 456` | Held, personal data | | |
| 7 | A **reply** with the same number | Held, visible in the moderator queue | | |
| 8 | The moderator approves 6 and 7 | Both public; reply count and badges go up | | |
| 9 | The moderator rejects a post | The author sees "Respinsă" and the reason | | |
| 10 | Three accounts report the same post | Held again | | |
| 11 | Edit an approved post | Back to review | | |
| 12 | Forgotten password, known and unknown address | The same message; the link works | | |
| 13 | Delete the normal account | Hidden posts are gone; public ones show "Utilizator șters" | | |

## 5. Five classmates (SC8)

Give each person the phone and say only: "Try this app for one day." Do not help. The next day ask: "What do you remember?"

| Person | Finished the 6 cards? | Facts remembered the next day | Where they got stuck | What they liked |
|---|---|---|---|---|
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |
| 4 | | | | |
| 5 | | | | |

Write numbers or first letters, not names.
