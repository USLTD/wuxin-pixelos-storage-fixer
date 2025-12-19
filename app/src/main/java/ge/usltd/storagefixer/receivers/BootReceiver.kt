package ge.usltd.storagefixer.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ge.usltd.storagefixer.services.PackageListenerService

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val serviceIntent = Intent(context, PackageListenerService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}