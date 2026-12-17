package com.example.curio.data.user

import android.content.ComponentName
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.domain.ShareEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShareReceiverTest {

    private class FakeShareRepository : ShareRepository {
        val recorded = mutableListOf<ShareEvent>()
        override suspend fun recordShare(discoveryId: String, sharedAt: Long) {
            recorded.add(ShareEvent(discoveryId, sharedAt))
        }

        override fun observeAll(): Flow<List<ShareEvent>> = flowOf(recorded)
        override suspend fun getAll(): List<ShareEvent> = recorded
    }

    @Test
    fun recordsShareOnlyWhenExtraChosenComponentIsPresent() = runBlocking {
        val fakeRepo = FakeShareRepository()
        val receiver = ShareReceiver(repoProvider = { fakeRepo })
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // 1. Intent WITHOUT EXTRA_CHOSEN_COMPONENT
        val intentWithoutChosenComponent = Intent().apply {
            putExtra(ShareReceiver.EXTRA_DISCOVERY_ID, "disc_1")
            putExtra(ShareReceiver.EXTRA_SHARED_AT, 1000L)
        }

        receiver.onReceive(context, intentWithoutChosenComponent)
        kotlinx.coroutines.delay(200)

        assertTrue("Should NOT record share when EXTRA_CHOSEN_COMPONENT is missing", fakeRepo.recorded.isEmpty())

        // 2. Intent WITH EXTRA_CHOSEN_COMPONENT
        val intentWithChosenComponent = Intent().apply {
            putExtra(Intent.EXTRA_CHOSEN_COMPONENT, ComponentName(context, "com.example.curio.MainActivity"))
            putExtra(ShareReceiver.EXTRA_DISCOVERY_ID, "disc_1")
            putExtra(ShareReceiver.EXTRA_SHARED_AT, 1000L)
        }

        receiver.onReceive(context, intentWithChosenComponent)
        kotlinx.coroutines.delay(200)

        assertEquals("Should record 1 share when EXTRA_CHOSEN_COMPONENT is present", 1, fakeRepo.recorded.size)
        assertEquals("disc_1", fakeRepo.recorded.first().discoveryId)
        assertEquals(1000L, fakeRepo.recorded.first().sharedAt)
    }
}
