package com.example.curio.data.user

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.content.IntentCompat
import com.example.curio.CurioApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ShareReceiver(
    private val repoProvider: ((Context) -> ShareRepository)? = null,
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (IntentCompat.getParcelableExtra(
                intent,
                Intent.EXTRA_CHOSEN_COMPONENT,
                ComponentName::class.java,
            ) == null
        ) {
            return
        }

        val discoveryId = intent.getStringExtra(EXTRA_DISCOVERY_ID) ?: return
        val sharedAt = intent.getLongExtra(EXTRA_SHARED_AT, System.currentTimeMillis())

        val repo = repoProvider?.invoke(context)
            ?: (context.applicationContext as? CurioApp)?.container?.shareRepository
            ?: return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repo.recordShare(discoveryId, sharedAt)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_DISCOVERY_ID = "com.example.curio.extra.DISCOVERY_ID"
        const val EXTRA_SHARED_AT = "com.example.curio.extra.SHARED_AT"
    }
}
