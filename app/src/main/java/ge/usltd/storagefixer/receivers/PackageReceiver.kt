package ge.usltd.storagefixer.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import ge.usltd.storagefixer.workers.StorageFixWorker

class PackageReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_PACKAGE_ADDED) {
            return
        }

        if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
            return
        }

        val packageName = intent.data?.encodedSchemeSpecificPart ?: return

        val packageManager = context.packageManager
        val applicationInfo = packageManager.getApplicationInfo(packageName, 0)

        if ((applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) {
            return
        }

        // Create input data to tell Worker which app to fix
        val data = Data.Builder()
            .putString("target_package", packageName)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<StorageFixWorker>()
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
