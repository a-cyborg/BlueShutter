package xyz.blueju.blueshutter.permissions

import android.Manifest
import io.mockk.CapturingSlot
import io.mockk.Runs
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import xyz.blueju.blueshutter.permissions.handler.PermissionHandler
import xyz.blueju.blueshutter.permissions.model.Permission
import xyz.blueju.blueshutter.permissions.model.PermissionState
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PermissionServiceImplTest {

    private lateinit var mockPermissionHandler: PermissionHandler
    private lateinit var service: PermissionService

    private val permissions = listOf(Permission.CAMERA)

    @Before
    fun setup() {
        mockPermissionHandler = mockk()
        service = PermissionServiceImpl()

        startKoin {
            modules(
                module {
                    factory<PermissionHandler> {
                        mockPermissionHandler
                    }
                },
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
        clearAllMocks()
    }

    @Test
    fun checkPermissions_TriggersHandlerGetPermissionsState() {
        // Given
        val capturingSlot = CapturingSlot<List<String>>()
        val permissions = listOf(Permission.CAMERA)

        every {
            mockPermissionHandler.getPermissionState(any())
        } returns Result.success(PermissionState.NEVER_ASKED)

        // When
        val result = service.checkPermissions(permissions)

        // Then
        verify { mockPermissionHandler.getPermissionState(capture(capturingSlot)) }
        assertTrue(capturingSlot.isCaptured)
        assertEquals(
            listOf(Manifest.permission.CAMERA),
            capturingSlot.captured
        )
        assertEquals(
            Result.success(PermissionState.NEVER_ASKED),
            result
        )
    }

    @Test
    fun requestPermissions_TriggersHandlerPerformPermissionRequest() = runTest {
        // Given
        val permission = listOf(Permission.BLUETOOTH)
        val capturingSlot = CapturingSlot<List<String>>()

        every {
            mockPermissionHandler.performPermissionRequest(capture(capturingSlot), any())
        } just Runs

        // When
        service.requestPermissions(permission)

        // Then
        verify { mockPermissionHandler.performPermissionRequest(any(), any()) }
        assertTrue(capturingSlot.isCaptured)
        assertEquals(
            listOf(Manifest.permission.BLUETOOTH),
            capturingSlot.captured
        )
    }

    @Test
    fun openSystemAppSettings_TriggersHandlerNavigateToSystemSettings() {
        // Given
        every {
            mockPermissionHandler.navigateToSystemSettings(any())
        } just Runs

        // When
        service.openSystemAppSettings()

        // Then
        verify { mockPermissionHandler.navigateToSystemSettings(any()) }
    }
}
