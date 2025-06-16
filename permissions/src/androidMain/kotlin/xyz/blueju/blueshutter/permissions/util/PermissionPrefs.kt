package xyz.blueju.blueshutter.permissions.util

import android.content.Context
import androidx.core.content.edit

class PermissionPrefs private constructor() {
    companion object {
        private const val PERMISSION_PREFS = "permission_prefs"

        private fun Context.getPermissionPrefs() =
            getSharedPreferences(
                PERMISSION_PREFS,
                Context.MODE_PRIVATE
            )

        private fun getPrefsKey(permission: String): String =
            "requested_$permission"

        fun hasRequestedPermissionBefore(context: Context, permission: String): Boolean =
            context.getPermissionPrefs()
                .getBoolean(
                    getPrefsKey(permission),
                    false
                )

        fun markPermissionRequested(context: Context, permission: String) {
            context.getPermissionPrefs()
                .edit {
                    putBoolean(
                        getPrefsKey(permission),
                        true
                    )
                }
        }
    }
}
