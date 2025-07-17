package xyz.blueju.blueshutter.permissions

import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import platform.Foundation.NSDictionary
import platform.Foundation.NSURL
import platform.Foundation.dictionary
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import xyz.blueju.blueshutter.permissions.handler.PermissionHandlerFactory
import xyz.blueju.blueshutter.permissions.model.Permission
import xyz.blueju.blueshutter.permissions.model.PermissionState

internal class PermissionServiceImpl : PermissionService {
    private val scope = MainScope()

    override fun checkPermissions(permissions: List<Permission>): Result<PermissionState> {
        val state = permissions
            .map { PermissionHandlerFactory.create(it).getPermissionState() }
            .maxBy { it.priority }

        return Result.success(state)
    }


    override fun requestPermissions(permissions: List<Permission>) {
        scope.launch {
            permissions.forEach {
                PermissionHandlerFactory.create(it).requestPermission()
            }
        }.invokeOnCompletion {
            scope.cancel()
        }
    }

    override fun openSystemAppSettings() {
        val settingsUrl = NSURL(string = UIApplicationOpenSettingsURLString)
        val sharedApp = UIApplication.sharedApplication

        if (sharedApp.canOpenURL(settingsUrl)) {
            sharedApp.openURL(
                settingsUrl,
                options = NSDictionary.dictionary(),
                completionHandler = null
            )
        }
    }
}
