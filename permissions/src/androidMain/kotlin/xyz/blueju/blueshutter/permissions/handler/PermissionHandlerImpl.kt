package xyz.blueju.blueshutter.permissions.handler

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import xyz.blueju.blueshutter.permissions.model.PermissionState
import xyz.blueju.blueshutter.permissions.util.PermissionPrefs

internal class PermissionHandlerImpl(
    private val context: Context,
    private val activity: Lazy<Activity>,
) : PermissionHandler {

    override fun getPermissionState(permissions: List<String>): Result<PermissionState> {
        try {
            val state = permissions
                .map(::checkPermission)
                .maxBy { it.priority }

            return Result.success(state)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override fun performPermissionRequest(permissions: List<String>, onError: (Throwable) -> Unit) {
        try {
            ActivityCompat.requestPermissions(
                activity.value,
                permissions.toTypedArray(),
                100
            )
        } catch (t: Throwable) {
            onError(t)
        }

        permissions.forEach {
            PermissionPrefs.markPermissionRequested(context, it)
        }
    }

    override fun navigateToSystemSettings(onError: (Throwable) -> Unit) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                setData("package:${context.packageName}".toUri())
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
        } catch (t: Throwable) {
            onError(t)
        }
    }

    private fun checkPermission(permission: String): PermissionState =
        if (isFirstTimeRequesting(permission)) {
            PermissionState.NEVER_ASKED
        } else if (isGranted(permission)) {
            PermissionState.GRANTED
        } else if (shouldShowRationale(permission)) {
            PermissionState.DENIED
        } else {
            PermissionState.SETTINGS_REQUIRED
        }

    private fun isFirstTimeRequesting(permission: String): Boolean =
        !PermissionPrefs.hasRequestedPermissionBefore(context, permission)

    private fun isGranted(permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun shouldShowRationale(permission: String): Boolean =
        activity.value.shouldShowRequestPermissionRationale(permission)
}
