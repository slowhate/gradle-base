package myapps.icons

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object IconSwitcher {

    private const val PREFS = "myapps_icon_prefs"
    private const val KEY = "selected_icon"

    fun getCurrent(context: Context, icons: List<AppIcon>): AppIcon {
        val saved = prefs(context).getString(KEY, null)
        return icons.firstOrNull { it.key == saved } ?: icons.first()
    }

    fun apply(context: Context, icons: List<AppIcon>, key: String) {
        val target = icons.firstOrNull { it.key == key } ?: return
        val pm = context.packageManager

        icons.forEach { icon ->
            val enabled = icon.key == key
            // ENABLED/DISABLED нужно ставить явно, а не только DISABLED всем —
            // иначе после сбоя первого прогона может остаться состояние "все выключены"
            pm.setComponentEnabledSetting(
                ComponentName(context, icon.aliasName),
                if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
        prefs(context).edit().putString(KEY, target.key).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
