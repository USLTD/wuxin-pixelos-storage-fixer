package ge.usltd.storagefixer.workers

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Environment
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.io.SuFile


class StorageFixWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    private val tag = "StorageFix"

    override fun doWork(): Result {
        // Fallback: Check if we actually have Root before trying
        if (!Shell.getShell().isRoot) {
            Log.e(tag, "No Root access granted. Aborting.")
            return Result.failure()
        }

        // Determine mode: "Single App" or "Full Scan"
        val targetPackage = inputData.getString("target_package")

        return try {
            if (targetPackage != null) {
                val targetApplication = applicationContext.packageManager.getApplicationInfo(targetPackage, 0)
                fixSinglePackage(targetApplication)
            } else {
                Log.w(tag, "No target package specified. Skipping.")
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(tag, "Error during storage fix", e)
            Result.retry() // WorkManager will automatically handle backoff/retries
        }
    }

    private fun fixSinglePackage(application: ApplicationInfo) {
        val packageName = application.packageName

        Log.d(tag, "Fixing: $packageName")

        val externalStorage = Environment.getExternalStorageDirectory()

        val basePath = SuFile(externalStorage, "Android/data/$packageName")
        val cacheDir = SuFile(basePath, "cache")

        if (!basePath.mkdirs()) {
            Log.w(tag, "Failed to create base dir for $packageName")
            return
        }

        if (!cacheDir.mkdirs()) {
            Log.w(tag, "Failed to create cache dir for $packageName")
            return
        }

        Log.d(tag, "Successfully created dirs for $packageName")
    }
}
