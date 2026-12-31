# Architecture Documentation

## 1. Purpose and Scope
Curio is an Android application whose learning features work offline (accounts and the forum need internet), turning vertical swipes into a finite, structured daily feed of educational discoveries across themes and topics. Developer A's core architectural domain encompasses view tracking and event recording, day plan generation, bonus discovery selection, user activity snapshots, achievement evaluation, knowledge tree growth modeling, progress calculation, fresh-first feed reordering, past-day read-only views, and Detail screen reading time tracking.

## 2. Layers
- **UI Presentation**: Jetpack Compose screens (`FeedScreen`, `DetailScreen`, `AchievementsScreen`, `LibraryScreen`, `ProgressScreen`, `SettingsScreen`, `SourcesScreen`, `TreeScreen`) driven by ViewModels (`FeedViewModel`, `DetailViewModel`, `ProgressViewModel`, `AchievementsViewModel`, `SettingsViewModel`, `TreeScreenViewModel`, `TreeViewModel`).
- **Repositories & Data Sources**: Room DAOs and repositories (`DayPlanRepository`, `ProgressRepository`, `BonusRepository`, `UserActivityRepository`, `AchievementRepository`, `FreshnessRepository`), DataStore settings (`PreferencesSettingsStore`, `PreferencesTreeVisitStore`), and bundled JSON assets via `ContentIndex`.
- **Pure Domain**: Stateless logic (`DetailReadingTracker`, `TopicSelector`, `FeedComposer`, `FeedAssembler`, `FeedDateResolver`, `FreshFirst`, `ProgressCalculator`, `ShakeBonusSelector`, `TreeBuilder`, `TreeExplainer`, `TreeGrowth`, `AchievementEvaluator`, `ViewEventRecorder`).

- **Accounts and Forum**: `AccountRepository` and `ForumRepository` are domain interfaces, implemented by `FirebaseAccountRepository` and `FirestoreForumRepository`. New posts are saved as `pending`; Cloud Functions in `backend/functions` check them and set the final status and the counters.
- **Hardware**: `TiltSensor`, `ShakeSensor`, `LightSensor` and `VibrationMotor` wrap the device; the decisions are pure classes (`TiltIntegrator`, `ShakeDetector`, `AutoDarkDecider`, `VibrationPattern`).
- **Recommender**: in Guided mode `FeedRecommender` picks the topic from interests, unfinished and recent topics, and one optional review card per day.
- **Known exceptions**: in `domain/`, `Account.kt` and `Forum.kt` use the Android annotation `@StringRes`, and `BadgeTreeLayout.kt` uses `AchievementVisuals` from the UI layer.

## 3. Data Flow Diagram

```mermaid
flowchart LR
  UI[Compose screens] --> VM[ViewModels]
  VM --> Repo[Repositories]
  Repo --> DB[(Room: view_event, day_choice, saved_discovery, achievement_unlock, quiz_answer, share_event)]
  Repo --> Dom[Pure domain: recorder, selector, calculator, evaluator, tree builder]
  Prefs[(Preferences: theme, mode, onboarding, treeLastVisitedAt)] --> VM
  Content[(Bundled JSON via ContentIndex)] --> Dom
  Feed[FeedViewModel] --> Q[TouchQueue] --> DB
  DB --> Snap[ActivitySnapshot]
  Snap --> Badges[AchievementEvaluator and tracker]
  Snap --> Tree[TreeBuilder, TreeExplainer, TreeGrowth]
  Tree --> TreeUI[Tree card and Tree screen]
```

## 4. Persisted Data
- **Room Entities (`version = 4`, `exportSchema = true`, migrations 1→2→3→4)**:
  - `view_event`: `discoveryId`, `date`, `firstViewedAt`, `dwellMs`, `completed`, `skipped`, `source`, `detailDwellMs` (PrimaryKey: `discoveryId`, `date`).
  - `day_choice`: `date`, `themeId`, `topicId`, `mode`, `reason` (PrimaryKey: `date`).
  - `saved_discovery`: `discoveryId`, `savedAt`, `note` (PrimaryKey: `discoveryId`).
  - `achievement_unlock`: `achievementId`, `unlockedAt`, `notifiedAt`, `seenAt` (PrimaryKey: `achievementId`).
  - `quiz_answer`: `discoveryId`, `date`, `correct`, `answeredAt`.
  - `share_event`: the shared card and the time of the share.
- **Preferences DataStore**: Settings store (theme, daily mode, appearance, haptics, shake, tilt) and tree visits store.

## 5. Rules of the Product
- **Completion**: A discovery is completed after 3 seconds on screen in the feed, or when opened in Detail, or when saved.
- **Day Completion**: A day is complete only with the 6 discoveries of its topic completed on that day, wherever they were opened. Bonus and review cards do not count.
- **Source Priority**: `FEED` > `BONUS` > `DETAIL`; dwell times add up.
- **Past Days**: Past days with stored choices open read-only; progress cannot be modified.
- **Badges**: Unlocked once based on distinct discoveries in `ActivitySnapshot`.
- **Knowledge Tree**: Built dynamically from `ActivitySnapshot` and rendered in UI.
- **Surprise Avoidance**: In Surprise mode, `TopicSelector.surprise` and `DayPlanRepository.ensureToday` avoid yesterday's stored topic to prevent consecutive duplicate topics.

## 6. Product Constants
- `DAILY_FEED_SIZE`: 6
- `COMPLETE_AT_MS`: 3,000L
- `SKIP_BELOW_MS`: 1,500L
- `EXPLORED_AT`: 3
- `MAX_BONUS_PER_DAY`: 3
- `CHECKPOINT_MS`: 3,000L
- `MAX_DELTA_MS`: 120,000L
- `TopicConfig.SURPRISE_AVOIDS_YESTERDAY`: true

## 7. Time and Randomness
`java.time.Clock` is injected into repositories and ViewModels. Pure domain logic never accesses system time or unseeded random sources.

## 8. Testing Strategy
Tested via JUnit unit tests (domain and ViewModels) and instrumented Room / integration tests (`AndroidTest`).

## 9. Extension Points
Adding new badges or themes follows modular domain extension rules without altering core architecture.

## 10. Known Limitations
Refer to `docs/OPEN_DECISIONS.md`.
