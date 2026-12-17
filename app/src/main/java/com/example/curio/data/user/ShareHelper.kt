package com.example.curio.data.user

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.curio.R
import com.example.curio.domain.ShareTextBuilder

object ShareHelper {
    fun shareDiscovery(
        context: Context,
        discoveryId: String,
        title: String,
        body: String?,
        sourceUrl: String,
        sharedAt: Long = System.currentTimeMillis(),
    ) {
        val tagline = context.getString(R.string.share_tagline)
        val shareText = ShareTextBuilder.buildShareText(title, body, sourceUrl, tagline)

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val receiverIntent = Intent(context, ShareReceiver::class.java).apply {
            putExtra(ShareReceiver.EXTRA_DISCOVERY_ID, discoveryId)
            putExtra(ShareReceiver.EXTRA_SHARED_AT, sharedAt)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            discoveryId.hashCode(),
            receiverIntent,
            flags,
        )

        val chooserIntent = Intent.createChooser(
            sendIntent,
            title,
            pendingIntent.intentSender,
        )
        if (context !is Activity) {
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooserIntent)
    }
}
