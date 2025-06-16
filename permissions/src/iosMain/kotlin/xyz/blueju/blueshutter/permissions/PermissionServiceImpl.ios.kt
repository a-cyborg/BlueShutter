package xyz.blueju.blueshutter.permissions

import xyz.blueju.blueshutter.permissions.model.Permission
import xyz.blueju.blueshutter.permissions.model.PermissionState

internal class PermissionServiceImpl : PermissionService {
    override fun checkPermissions(permissions: List<Permission>): Result<PermissionState> {
        return Result.failure(NotImplementedError())
    }

    override fun requestPermissions(permissions: List<Permission>) { }

    override fun openSystemAppSettings() { }

}
