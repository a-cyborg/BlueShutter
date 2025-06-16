package xyz.blueju.blueshutter.permissions

import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import xyz.blueju.blueshutter.permissions.handler.PermissionHandler
import xyz.blueju.blueshutter.permissions.model.Permission
import xyz.blueju.blueshutter.permissions.model.PermissionState
import xyz.blueju.blueshutter.permissions.util.getPlatformPermission
import java.lang.ref.WeakReference

internal class PermissionServiceImpl : PermissionService, KoinComponent {

    private var _handlerRef: WeakReference<PermissionHandler>? = null
    private val permissionHandler: PermissionHandler
        get() = getHandler()

    private fun getHandler(): PermissionHandler {
        val oldHandler = _handlerRef?.get()

        return if (oldHandler != null) {
            oldHandler
        } else {
            val newHandler: PermissionHandler = get()
            _handlerRef = WeakReference(newHandler)

            newHandler
        }
    }

    override fun checkPermissions(permissions: List<Permission>): Result<PermissionState> =
        permissionHandler.getPermissionState(
            permissions.toPlatformPermissions()
        )

    override fun requestPermissions(permissions: List<Permission>) {
        permissionHandler.performPermissionRequest(
            permissions.toPlatformPermissions()
        ) { _ -> }
    }

    override fun openSystemAppSettings() {
        permissionHandler.navigateToSystemSettings { _ -> }
    }

    private fun List<Permission>.toPlatformPermissions(): List<String> =
        fold(mutableListOf()) { acc, permission ->
            acc.addAll(permission.getPlatformPermission())
            acc
        }
}
