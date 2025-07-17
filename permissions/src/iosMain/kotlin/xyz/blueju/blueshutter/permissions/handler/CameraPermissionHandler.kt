package xyz.blueju.blueshutter.permissions.handler

import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.requestAccessForMediaType
import xyz.blueju.blueshutter.permissions.model.PermissionState

internal class CameraPermissionHandler : PermissionHandler {
    override fun getPermissionState(): PermissionState =
        when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
            AVAuthorizationStatusAuthorized -> PermissionState.GRANTED
            AVAuthorizationStatusNotDetermined -> PermissionState.NEVER_ASKED
            AVAuthorizationStatusDenied,
            AVAuthorizationStatusRestricted -> PermissionState.SETTINGS_REQUIRED
            else -> PermissionState.SETTINGS_REQUIRED
        }

    override suspend fun requestPermission() {
        AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { _ -> }
    }
}