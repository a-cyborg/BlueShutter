package xyz.blueju.blueshutter.permissions.handler

import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBManagerAuthorizationAllowedAlways
import platform.CoreBluetooth.CBManagerAuthorizationNotDetermined
import xyz.blueju.blueshutter.permissions.model.PermissionState

internal class BluetoothPermissionHandler : PermissionHandler {

    override fun getPermissionState(): PermissionState {
        return when (CBCentralManager.authorization) {
            CBManagerAuthorizationNotDetermined -> PermissionState.NEVER_ASKED
            CBManagerAuthorizationAllowedAlways -> PermissionState.GRANTED
            else -> PermissionState.SETTINGS_REQUIRED
        }
    }

    override suspend fun requestPermission() {
        println("[***] Bluetooth asked")
        CBCentralManager().authorization()
    }
}