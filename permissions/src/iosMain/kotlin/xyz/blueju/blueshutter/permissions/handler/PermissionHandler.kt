package xyz.blueju.blueshutter.permissions.handler

import xyz.blueju.blueshutter.permissions.model.PermissionState

internal interface PermissionHandler {
    fun getPermissionState(): PermissionState
    suspend fun requestPermission()
}