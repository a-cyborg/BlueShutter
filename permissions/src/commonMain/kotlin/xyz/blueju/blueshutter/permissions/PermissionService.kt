package xyz.blueju.blueshutter.permissions

import xyz.blueju.blueshutter.permissions.model.Permission
import xyz.blueju.blueshutter.permissions.model.PermissionState

expect interface PermissionService {
    /**
     * Returns a single [PermissionState] with the highest priority among all permissions.
     * For example, if any permission is denied, it returns DENIED even if others are granted.
     *
     * Priority: SETTINGS_REQUIRED > DENIED > NEVER_ASKED > GRANTED
     *
     * @return [Result]<[PermissionState]>
     */
    fun checkPermissions(permissions: List<Permission>): Result<PermissionState>

    /**
     * Requests the specified permissions.
     *
     * @param permissions A list of permission strings to request.
     */
    fun requestPermissions(permissions: List<Permission>)

    /**
     * Navigates the user to the app-specific settings page in the device's system settings.
     *
     * Typically used when the user has permanently denied a required permission (e.g., selected "Don't ask again"),
     * and the app needs to guide them to manually enable it.
     */
    fun openSystemAppSettings()
}
