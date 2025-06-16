package xyz.blueju.blueshutter.permissions.handler

import xyz.blueju.blueshutter.permissions.model.PermissionState

interface PermissionHandler {
    fun getPermissionState(
        permissions: List<String>
    ): Result<PermissionState>

    fun performPermissionRequest(
        permissions: List<String>,
        onError: (Throwable) -> Unit
    )

    fun navigateToSystemSettings(
        onError: (Throwable) -> Unit
    )
}
