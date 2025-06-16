package xyz.blueju.blueshutter.permissions.handler

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import io.mockk.CapturingSlot
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test
import xyz.blueju.blueshutter.permissions.model.PermissionState
import xyz.blueju.blueshutter.permissions.util.PermissionPrefs
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PermissionHandlerImplTest {

    private lateinit var mockkContext: Context
    private lateinit var mockkActivity: Lazy<Activity>
    private lateinit var handler: PermissionHandler

    @Before
    fun setup() {
        mockkObject(PermissionPrefs.Companion)

        mockkContext = mockk(relaxed = true)
        mockkActivity = lazy { mockk(relaxed = true) }
        handler = PermissionHandlerImpl(mockkContext, mockkActivity)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun getPermissionState_ReturnsNeverAsked_IfAnyPermissionsAreNotRequestedBefore() {
        // Given
        val permissions = listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.CAMERA,
        )

        every {
            PermissionPrefs.hasRequestedPermissionBefore(any(), any())
        } returns true

        every {
            PermissionPrefs.hasRequestedPermissionBefore(any(), Manifest.permission.CAMERA)
        } returns false

        // When
        val result = handler.getPermissionState(permissions)

        // Then
        verify(exactly = 4) {
            PermissionPrefs.hasRequestedPermissionBefore(any(), any())
        }
        assertEquals(
            Result.success(PermissionState.NEVER_ASKED),
            result
        )
    }

    @Test
    fun getPermissionState_ReturnsGranted_IfAllPermissionsAreGranted() {
        // Given
        val permissions = listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.CAMERA,
        )

        // Mock all permissions as previously requested
        every {
            PermissionPrefs.hasRequestedPermissionBefore(any(), any())
        } returns true

        every {
            mockkContext.checkSelfPermission(any())
        } returns PackageManager.PERMISSION_GRANTED

        // When
        val result = handler.getPermissionState(permissions)

        // Then
        verify(exactly = 3) {
            mockkContext.checkSelfPermission(any())
        }
        assertEquals(
            Result.success(PermissionState.GRANTED),
            result
        )
    }

    @Test
    fun getPermissionState_ReturnsDenied_IfAnyPermissionsAresDenied() {
        // Given
        val permissions = listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.CAMERA,
        )

        // Mock all permissions as previously requested
        every {
            PermissionPrefs.hasRequestedPermissionBefore(any(), any())
        } returns true

        every {
            mockkContext.checkSelfPermission(any())
        } returns PackageManager.PERMISSION_GRANTED

        every {
            mockkContext.checkSelfPermission(Manifest.permission.CAMERA)
        } returns PackageManager.PERMISSION_DENIED

        // Mock all permissions shouldShowRationale to true
        // This simulates user denying permissions without "Don't ask again"
        every {
            mockkActivity.value.shouldShowRequestPermissionRationale(any())
        } returns true

        // When
        val result = handler.getPermissionState(permissions)

        // Then
        verify(exactly = 3) {
            mockkContext.checkSelfPermission(any())
        }
        assertEquals(
            Result.success(PermissionState.DENIED),
            result
        )
    }

    @Test
    fun getPermissionState_ReturnsSettingsRequired_IfShouldShowRationaleIsFalse() {
        val permissions = listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.CAMERA,
        )
        val activity = mockkActivity.value

        // Mock all permissions as previously requested
        every {
            PermissionPrefs.hasRequestedPermissionBefore(any(), any())
        } returns true

        // Mock all permissions are denied
        every {
            mockkContext.checkSelfPermission(any())
        } returns PackageManager.PERMISSION_DENIED

        every {
            activity.shouldShowRequestPermissionRationale(any())
        } returns true

        every {
            activity.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
        } returns false

        // When
        val result = handler.getPermissionState(permissions)

        // Then
        verify(exactly = 4) {
            activity.shouldShowRequestPermissionRationale(any())
        }
        assertEquals(
            Result.success(PermissionState.SETTINGS_REQUIRED),
            result
        )
    }

    @Test
    fun performPermissionRequest_TriggersActivityCompatRequestPermission() {
        // Given
        var onErrorCalled = false
        val permissions = listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.CAMERA,
        )
        val capturingSlot = CapturingSlot<Array<String>>()

        mockkStatic(ActivityCompat::class)

        every {
            ActivityCompat.requestPermissions(any(), any(), any())
        } answers {}

        // When
        handler.performPermissionRequest(permissions) { onErrorCalled = true }

        // Then
        verify {
            ActivityCompat.requestPermissions(any(), capture(capturingSlot), any())
        }
        assertTrue(capturingSlot.isCaptured)
        assertTrue { permissions.toTypedArray().contentEquals(capturingSlot.captured) }
        assertFalse(onErrorCalled)
    }

    @Test
    fun performPermissionRequest_TriggersOnError_IfErrorOccurs() {
        // Given
        var onErrorCalled = false
        var capturedError: Throwable? = null
        val fakeErrorMessage = "Invalid permission request state."
        val permissions = listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.CAMERA,
        )

        mockkStatic(ActivityCompat::class)

        every {
            ActivityCompat.requestPermissions(any(), any(), any())
        } throws IllegalStateException(fakeErrorMessage)

        // When
        handler.performPermissionRequest(permissions) { throwable ->
            onErrorCalled = true
            capturedError = throwable
        }

        // Then
        verify(exactly = 1) { ActivityCompat.requestPermissions(any(), any(), any()) }
        assertTrue(onErrorCalled)
        assertTrue { capturedError is IllegalStateException }
        assertTrue { capturedError!!.message == fakeErrorMessage }
    }

    @Test
    fun navigateToSystemSettings_TriggersStartActivity() {
        // Given
        var onErrorCalled = false
        // TODO: Test captured intent with robolectric
        // val capturingSlot = CapturingSlot<Intent>()

        every {
            mockkContext.startActivity(any())
        } answers {}

        // When
        handler.navigateToSystemSettings { onErrorCalled = true }

        // Then
        verify { mockkContext.startActivity(any()) }
        assertFalse(onErrorCalled)
    }

    @Test
    fun navigateToSystemSettings_TriggersOnError_IfErrorOccurs() {
        // Given
        var onErrorCalled = false
        var capturedError: Throwable? = null
        val fakeErrorMessage = "Cannot find Activity."

        every {
            mockkContext.startActivity(any())
        } throws IllegalStateException(fakeErrorMessage)

        // When
        handler.navigateToSystemSettings { throwable ->
            onErrorCalled = true
            capturedError = throwable
        }

        verify { mockkContext.startActivity(any()) }
        assertTrue(onErrorCalled)
        assertTrue { capturedError is IllegalStateException }
        assertTrue { capturedError!!.message == fakeErrorMessage }
    }
}