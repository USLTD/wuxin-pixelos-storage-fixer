package ge.usltd.storagefixer.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationCompat
import ge.usltd.storagefixer.R
import ge.usltd.storagefixer.receivers.PackageReceiver

class PackageListenerService : Service() {

    private lateinit var packageReceiver: PackageReceiver

    override fun onCreate() {
        super.onCreate()
        packageReceiver = PackageReceiver()
        val intentFilter = IntentFilter(Intent.ACTION_PACKAGE_ADDED)
        intentFilter.addDataScheme("package")
        registerReceiver(packageReceiver, intentFilter)

        val channelId = "storage_fixer"
        val channel = NotificationChannel(channelId, "Storage Fixer", NotificationManager.IMPORTANCE_MIN)
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .build()

        startForeground(1, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(packageReceiver)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
