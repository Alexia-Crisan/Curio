# Personalised Topic Selection & Optional Review Card Implementation Plan

Implement personalized topic selection (Guided mode) and daily review cards, on-device, deterministic, and explainable, while preserving core daily completion, streaks, and tree progression.

## User Review Required

> [!IMPORTANT]
> - Room database version will be incremented from 2 to 3, adding the `quiz_answer` table via a non-destructive migration (`MIGRATION_2_3`).
> - `TopicConfig.PLACEHOLDER_TOPIC_ID` and related parameters in `TopicSelector` will be completely removed.

## Proposed Changes

### Database & Signals
#### [MODIFY] [CurioDatabase.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/data/user/CurioDatabase.kt)
- Add `QuizAnswerEntity` / `QuizAnswerDao`.
- Define `MIGRATION_2_3` creating `quiz_answer` table.
- Update `@Database` entities and version to 3.

#### [NEW] [QuizAnswerEntity.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/data/user/QuizAnswerEntity.kt)
- Define Room entity for `quiz_answer` (`discoveryId`, `date`, `correct`, `answeredAt`).

#### [NEW] [QuizAnswerDao.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/data/user/QuizAnswerDao.kt)
- Define DAO methods to record and query quiz answers.

#### [MODIFY] [DayChoice.kt / DayChoiceEntity.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/domain/)
- Store pick reason in `DayChoice` and `DayChoiceEntity` so historical days and repo peeks preserve the reason.

#### [NEW] [UserSignalsBuilder.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/data/user/UserSignalsBuilder.kt)
- Build pure `UserSignals` data class from repositories (view events, saved discoveries, notes, quiz answers).

### Domain Logic
#### [MODIFY] [TopicSelector.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/domain/TopicSelector.kt)
- Remove `PLACEHOLDER_TOPIC_ID`, parameter, and its check in `select`.

#### [NEW] [FeedRecommender.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/domain/FeedRecommender.kt)
- Implement pure domain logic for `pickTopic` and `reviewCard`, including scoring rules, exploration days, tie-breaking, and overdue review schedule.

#### [MODIFY] [FeedAssembler.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/domain/FeedAssembler.kt)
- Add `FeedItemKind.REVIEW` for optional 7th item.

#### [MODIFY] [ProgressCalculator.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/domain/ProgressCalculator.kt)
- Ensure review items are ignored in completion calculations.

### Wiring & Repositories
#### [MODIFY] [DayPlanRepository.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/data/user/DayPlanRepository.kt)
- Integrate `FeedRecommender.pickTopic` for GUIDED mode, saving pick reason.

#### [MODIFY] [FeedViewModel.kt & DetailViewModel.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/feature/)
- Record quiz answers and detail reading events.

### UI & Strings
#### [MODIFY] [strings.xml / values-en/strings.xml](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/res/)
- Add localized strings for pick reasons and review card label ("Recapitulare" / "Review").

#### [MODIFY] [FeedCards.kt / FeedScreen.kt](file:///C:/Users/HP/StudioProjects/Curio/app/src/main/java/com/example/curio/feature/feed/)
- Show reason line under the label of the first card of the day and on the review card, updating content descriptions for accessibility.

## Verification Plan

### Automated Tests
- Room migration test (`MIGRATION_2_3`).
- `FeedRecommenderTest` (scoring, exploration, tie-breaking, repeatability).
- Review schedule tests (1/3/7 day intervals, completion stop, max one per day).
- `FeedAssemblerTest` (review item doesn't affect completion).
- Compose UI test for reason line.
- Run `./gradlew testDebugUnitTest`.
