package com.example.curio.feature.forum

import com.example.curio.data.translate.LanguageDetector
import com.example.curio.data.translate.TextTranslator
import com.example.curio.domain.ContentIndex
import com.example.curio.domain.Thread
import com.example.curio.testing.FakeAccountRepository
import com.example.curio.testing.FakeForumRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class FakeLanguageDetector(private val detected: String = "en") : LanguageDetector {
    override suspend fun detect(text: String): String = detected
}

class FakeTextTranslator(private val translated: String = "Translated text") : TextTranslator {
    override suspend fun isModelReady(from: String, to: String): Boolean = true
    override suspend fun translate(text: String, from: String, to: String): String = translated
}

class FakeErrorTextTranslator : TextTranslator {
    override suspend fun isModelReady(from: String, to: String): Boolean = true
    override suspend fun translate(text: String, from: String, to: String): String {
        throw RuntimeException("Translation error")
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ThreadViewModelTranslationTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val fakeThread = Thread(
        id = "t1",
        themeId = "space",
        authorUid = "u1",
        authorName = "Alice",
        title = "Title",
        body = "Hello world",
        sourceUrl = null,
        status = "approved",
        moderationReason = null,
        replyCount = 0,
        createdAt = 1000L,
    )

    private val fakeForumRepo = FakeForumRepository().apply {
        threadsFlow.value = listOf(fakeThread)
    }

    private val fakeAccountRepo = FakeAccountRepository()
    private val fakeContentIndex = ContentIndex(emptyList(), emptyList())

    @Test
    fun translationAndToggleOriginalWorks() = runTest {
        val vm = ThreadViewModel(
            forumRepository = fakeForumRepo,
            accounts = fakeAccountRepo,
            languageDetector = FakeLanguageDetector("en"),
            textTranslator = FakeTextTranslator("Salut lume"),
            contentIndex = fakeContentIndex,
            threadId = "t1"
        )

        assertEquals("en", vm.uiState.value.detectedLanguages["t1"])

        vm.translatePost("t1", "Hello world")

        val info = vm.uiState.value.translations["t1"]
        assertNotNull(info)
        assertEquals(TranslateStatus.Translated, info?.status)
        assertEquals("Salut lume", info?.translatedText)

        vm.toggleOriginal("t1")
        assertEquals(true, vm.uiState.value.translations["t1"]?.showOriginal)

        vm.toggleOriginal("t1")
        assertEquals(false, vm.uiState.value.translations["t1"]?.showOriginal)
    }

    @Test
    fun translatorErrorShowsErrorState() = runTest {
        val vm = ThreadViewModel(
            forumRepository = fakeForumRepo,
            accounts = fakeAccountRepo,
            languageDetector = FakeLanguageDetector("en"),
            textTranslator = FakeErrorTextTranslator(),
            contentIndex = fakeContentIndex,
            threadId = "t1"
        )

        vm.translatePost("t1", "Hello world")

        val info = vm.uiState.value.translations["t1"]
        assertEquals(TranslateStatus.Error, info?.status)
        assertNotNull(info?.errorMessageRes)
    }
}
