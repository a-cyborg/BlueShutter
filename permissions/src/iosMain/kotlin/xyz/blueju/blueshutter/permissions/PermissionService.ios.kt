package xyz.blueju.blueshutter.permissions

import xyz.blueju.blueshutter.permissions.model.Permission
import xyz.blueju.blueshutter.permissions.model.PermissionState

actual interface PermissionService {
    actual fun checkPermissions(permissions: List<Permission>): Result<PermissionState>
    actual fun requestPermissions(permissions: List<Permission>)
    actual fun openSystemAppSettings()
}
