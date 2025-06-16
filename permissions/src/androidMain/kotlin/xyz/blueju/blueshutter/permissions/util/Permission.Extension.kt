package xyz.blueju.blueshutter.permissions.util

import android.Manifest
import android.os.Build
import xyz.blueju.blueshutter.permissions.model.Permission

fun Permission.getPlatformPermission(): List<String> =
    when(this) {
        Permission.BLUETOOTH -> getBluetoothPermissions()
        Permission.CAMERA -> getCameraPermissions()
    }

private fun getBluetoothPermissions(): List<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        listOf(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            )
    } else {
        listOf(
            Manifest.permission.BLUETOOTH,
        )
    }

private fun getCameraPermissions(): List<String> = listOf(
        Manifest.permission.CAMERA
    )
