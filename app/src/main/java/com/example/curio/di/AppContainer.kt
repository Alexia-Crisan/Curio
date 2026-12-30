package com.example.curio.di

import android.content.Context
import com.example.curio.data.RealClock
import com.example.curio.data.content.ContentBootstrap
import com.example.curio.data.fake.FakeDiscoveryRepository
import com.example.curio.data.fake.FakeInteractionRepository
import com.example.curio.data.settings.PreferencesSettingsStore
import com.example.curio.data.settings.PreferencesTreeVisitStore
import com.example.curio.data.settings.SettingsRepository
import com.example.curio.data.translate.LanguageDetector
import com.example.curio.data.translate.MlKitLanguageDetector
import com.example.curio.data.translate.MlKitTextTranslator
import com.example.curio.data.translate.TextTranslator
import com.example.curio.data.user.AchievementRepository
import com.example.curio.data.user.AchievementTracker
import com.example.curio.data.user.BonusRepository
import com.example.curio.data.user.CurioDatabase
import com.example.curio.data.user.DayPlanRepository
import com.example.curio.data.user.FreshnessRepository
import com.example.curio.data.user.ProgressRepository
import com.example.curio.data.user.SignalsRepository
import com.example.curio.data.user.UserActivityDetailSaves
import com.example.curio.data.user.UserActivityRepository
import com.example.curio.domain.AchievementSource
import com.example.curio.domain.Clock
import com.example.curio.domain.ContentIndex
import com.example.curio.domain.CurrentThemeSource
import com.example.curio.domain.DailyModeSource
import com.example.curio.domain.DetailSaves
import com.example.curio.domain.DiscoveryRepository
import com.example.curio.domain.FreshnessSource
import com.example.curio.domain.InteractionRepository
import com.example.curio.domain.ProgressResetter
import com.example.curio.domain.SavedNotes
import com.example.curio.domain.SettingsStore
import com.example.curio.domain.Theme
import com.example.curio.domain.TouchQueue
import com.example.curio.domain.TreeVisitStore
import com.example.curio.data.account.FirebaseAccountRepository
import com.example.curio.data.forum.FirestoreForumRepository
import com.example.curio.domain.AccountRepository
import com.example.curio.domain.ForumRepository
import com.example.curio.hardware.LightSensor
import com.example.curio.hardware.ShakeSensor
import com.example.curio.hardware.TiltSensor
import com.example.curio.hardware.VibrationMotor
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val javaClock: java.time.Clock = java.time.Clock.systemDefaultZone()
    val clock: Clock = RealClock()

    val discoveryRepository: DiscoveryRepository = FakeDiscoveryRepository()
    val interactionRepository: InteractionRepository = FakeInteractionRepository()
    val settingsRepository: SettingsRepository = SettingsRepository(context)
    val accounts: AccountRepository = FirebaseAccountRepository(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance())
    val forumRepository: ForumRepository = FirestoreForumRepository(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance())
    val languageDetector: LanguageDetector = MlKitLanguageDetector()
    val textTranslator: TextTranslator = MlKitTextTranslator()
    val shakeSensor: ShakeSensor = ShakeSensor(context)
    val tiltSensor: TiltSensor = TiltSensor(context)
    val vibrationMotor: VibrationMotor = VibrationMotor(context)
    val lightSensor: LightSensor = LightSensor(context)

    val database: CurioDatabase = CurioDatabase.create(context)
    val contentIndex: ContentIndex = ContentBootstrap.index(context)

    val shareRepository: com.example.curio.data.user.ShareRepository = com.example.curio.data.user.RealShareRepository(database)
    val dayPlans: DayPlanRepository = DayPlanRepository(database, contentIndex, javaClock)
    val signalsRepository: SignalsRepository = SignalsRepository(database)
    val progress: ProgressRepository = ProgressRepository(database, contentIndex.membership)
    val bonus: BonusRepository = BonusRepository(database, contentIndex.discoveries, javaClock)
    val userActivity: UserActivityRepository = UserActivityRepository(database, contentIndex, javaClock)
    val achievements: AchievementRepository = AchievementRepository(
        database,
        userActivity,
        contentIndex,
        javaClock,
        forumStats = accounts.currentUser.map { it?.stats }.distinctUntilChanged(),
    )
    val achievementSource: AchievementSource get() = achievements
    val achievementTracker: AchievementTracker = AchievementTracker(appScope, userActivity, achievements)
    val detailSaves: DetailSaves = UserActivityDetailSaves(userActivity)
    val savedNotes: SavedNotes get() = userActivity

    val settingsStore: SettingsStore = PreferencesSettingsStore(settingsRepository)
    val treeVisits: TreeVisitStore = PreferencesTreeVisitStore(settingsRepository, appScope)
    val freshness: FreshnessSource = FreshnessRepository(database)
    val progressResetter = ProgressResetter {
        userActivity.resetAll()
        treeVisits.clear()
    }
    val currentTheme: CurrentThemeSource = CurrentThemeSource { settingsStore.observe().map { it.themeId }.distinctUntilChanged() }
    val dailyMode: DailyModeSource = DailyModeSource { settingsStore.observe().map { it.mode }.distinctUntilChanged() }
    val availableThemes: List<Theme> get() = contentIndex.themes

    val touchQueue: TouchQueue = TouchQueue(appScope) { touch -> database.viewEventDao().record(touch) }
}
