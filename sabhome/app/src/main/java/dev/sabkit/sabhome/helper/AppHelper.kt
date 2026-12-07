package dev.sabkit.sabhome.helper

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.os.Build
import android.widget.Toast
import dev.sabkit.sabhome.R

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable?
)

object AppHelper {

    fun getInstalledApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
        val appList = mutableListOf<AppInfo>()

        for (info in resolveInfos) {
            val pkg = info.activityInfo.packageName
            val activity = info.activityInfo.name
            val label = info.loadLabel(pm).toString()
            val icon = info.loadIcon(pm)

            if (pkg != context.packageName) {
                appList.add(
                    AppInfo(
                        packageName = pkg,
                        activityName = activity,
                        label = label,
                        icon = icon
                    )
                )
            }
        }

        return appList.sortedBy { it.label.lowercase() }
    }

    fun launchApp(context: Context, packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            Toast.makeText(context, "Application non installée ($packageName)", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchSabkitApp(context: Context, appId: String) {
        val pkg = when (appId) {
            "sabbox" -> "dev.sabkit.sabbox"
            "sabbrain" -> "dev.sabkit.sabbrain"
            "sabprompter" -> "dev.sabkit.sabprompter"
            "sabnotes" -> "dev.sabkit.sabnotes"
            else -> "dev.sabkit.sabbox"
        }
        launchApp(context, pkg)
    }

    fun applySablabWallpaperToLockScreen(context: Context): Boolean {
        return try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            val bitmap = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.sabhome_wallpaper
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM)
            } else {
                wallpaperManager.setBitmap(bitmap)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
