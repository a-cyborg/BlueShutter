package xyz.blueju.blueshutter.permissions.handler

import xyz.blueju.blueshutter.permissions.model.Permission
import xyz.blueju.blueshutter.permissions.model.Permission.*

internal class PermissionHandlerFactory {
    companion object {
        fun create(permission: Permission) = when(permission) {
            BLUETOOTH -> BluetoothPermissionHandler()
            CAMERA -> CameraPermissionHandler()
        }
    }
}