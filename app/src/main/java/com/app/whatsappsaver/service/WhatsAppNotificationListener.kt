package com.app.whatsappsaver.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.app.whatsappsaver.domain.model.DeletedMessage
import com.app.whatsappsaver.domain.repository.MessageRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WhatsAppNotificationListener : NotificationListenerService() {

    @Inject
    lateinit var repository: MessageRepository

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        if (sbn == null) return

        val packageName = sbn.packageName
        if (packageName != "com.whatsapp" && packageName != "com.whatsapp.w4b") return

        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: "مستخدم واتساب"
        val removedText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        if (removedText.contains("تم حذف هذه الرسالة") || removedText.contains("This message was deleted")) {
            scope.launch {
                val deletedMsg = DeletedMessage(
                    senderName = title,
                    messageText = "تم حذف رسالة بواسطة المرسل",
                    timestamp = System.currentTimeMillis(),
                    packageName = packageName
                )
                repository.insertMessage(deletedMsg)
                showDeletedAlertNotification(title)
            }
        }
    }

    private fun showDeletedAlertNotification(sender: String) {
        val channelId = "deleted_messages_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "رسائل واتساب المحذوفة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيه عند اكتشاف رسالة محذوفة من واتساب"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("رسالة محذوفة جديدة!")
            .setContentText("قام $sender بحذف رسالة")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
