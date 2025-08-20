import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager

object AppUtils {

    private const val PREFS_NAME = "app_prefs"
    private const val KEY_LAST_VERSION = "last_version_code"

    fun isFirstTimeInstalled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastVersionCode = prefs.getInt(KEY_LAST_VERSION, -1)

        val currentVersionCode = try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.longVersionCode.toInt() // Use .versionCode for older APIs
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            return false
        }

        return if (lastVersionCode == -1) {
            // First time installing
            prefs.edit().putInt(KEY_LAST_VERSION, currentVersionCode).apply()
            true
        } else {
            false
        }
    }

    fun isAppUpdated(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastVersionCode = prefs.getInt(KEY_LAST_VERSION, -1)

        val currentVersionCode = try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.longVersionCode.toInt()
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            return false
        }

        return if (lastVersionCode != -1 && lastVersionCode != currentVersionCode) {
            // App was updated
            prefs.edit().putInt(KEY_LAST_VERSION, currentVersionCode).apply()
            true
        } else {
            false
        }
    }
}
