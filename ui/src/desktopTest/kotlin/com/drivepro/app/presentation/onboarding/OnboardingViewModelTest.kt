package com.drivepro.app.presentation.onboarding

import com.drivepro.app.core.common.AppError
import com.drivepro.app.core.common.AppResult
import com.drivepro.app.core.telegram.TelegramAuthState
import com.drivepro.app.core.telegram.TelegramCredentials
import com.drivepro.app.domain.model.DriveChannel
import com.drivepro.app.domain.repository.ChannelRepository
import com.drivepro.app.domain.repository.TelegramAuthRepository
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.presentation.platform.PlatformCapabilities
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_api_hash_invalid
import com.drivepro.app.resources.onboarding_api_id_invalid
import com.drivepro.app.resources.onboarding_api_keys_rejected
import com.drivepro.app.testing.unused
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a failed drive refresh is shown instead of creating a duplicate drive`() = runTest(dispatcher) {
        val auth = FakeAuth()
        val channels = FakeChannels(
            refreshResult = AppResult.Failure(
                AppError.TelegramError(408, "Telegram did not respond")
            )
        )
        val viewModel = OnboardingViewModel(
            telegramAuthRepository = auth,
            settingsRepository = unused(),
            syncRepository = unused(),
            maintenanceScheduler = unused(),
            channelRepository = channels,
            standardFolderPaths = unused(),
            platformCapabilities = FakeCapabilities
        )

        auth.state.value = TelegramAuthState.Ready
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(OnboardingStep.CHANNEL_SELECT, state.step)
        assertNotNull(state.error)
        assertEquals(0, channels.createCalls)
    }


    private fun onboarding(auth: TelegramAuthRepository) = OnboardingViewModel(
        telegramAuthRepository = auth,
        settingsRepository = unused(),
        syncRepository = unused(),
        maintenanceScheduler = unused(),
        channelRepository = unused(),
        standardFolderPaths = unused(),
        platformCapabilities = FakeCapabilities
    )

    @Test
    fun `an api id that is not a number never reaches telegram`() = runTest(dispatcher) {
        val auth = RecordingAuth()
        val viewModel = onboarding(auth)

        viewModel.submitCredentials("abc", "0123456789abcdef0123456789abcdef")
        advanceUntilIdle()

        val error = viewModel.uiState.value.error
        assertTrue(error is UiText.Resource)
        assertEquals(
            Res.string.onboarding_api_id_invalid,
            (error as UiText.Resource).resource
        )
        assertEquals(0, auth.configureCalls)
    }

    @Test
    fun `a short api hash never reaches telegram`() = runTest(dispatcher) {
        val auth = RecordingAuth()
        val viewModel = onboarding(auth)

        viewModel.submitCredentials("1234567", "0123456789abcdef")
        advanceUntilIdle()

        val error = viewModel.uiState.value.error
        assertTrue(error is UiText.Resource)
        assertEquals(
            Res.string.onboarding_api_hash_invalid,
            (error as UiText.Resource).resource
        )
        assertEquals(0, auth.configureCalls)
    }

    @Test
    fun `valid keys are handed to telegram trimmed`() = runTest(dispatcher) {
        val auth = RecordingAuth()
        val viewModel = onboarding(auth)

        viewModel.submitCredentials(" 1234567 ", " 0123456789ABCDEF0123456789ABCDEF ")
        advanceUntilIdle()

        assertEquals(1, auth.configureCalls)
        assertEquals(1234567, auth.lastCredentials?.apiId)
        assertEquals("0123456789ABCDEF0123456789ABCDEF", auth.lastCredentials?.apiHash)
    }

    @Test
    fun `telegram rejecting the keys reads plainly and keeps the raw text as details`() =
        runTest(dispatcher) {
            val auth = RecordingAuth()
            val viewModel = onboarding(auth)

            auth.state.value = TelegramAuthState.Failed("API_ID_INVALID")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.error is UiText.Resource)
            assertEquals(
                Res.string.onboarding_api_keys_rejected,
                (state.error as UiText.Resource).resource
            )
            assertEquals("API_ID_INVALID", state.errorDetail)
        }

    private class FakeAuth : TelegramAuthRepository by unused() {
        val state = MutableStateFlow<TelegramAuthState>(TelegramAuthState.Initializing)
        override val authState: StateFlow<TelegramAuthState> = state
    }

    private class RecordingAuth : TelegramAuthRepository by unused() {
        val state = MutableStateFlow<TelegramAuthState>(TelegramAuthState.Initializing)
        override val authState: StateFlow<TelegramAuthState> = state
        var configureCalls = 0
        var lastCredentials: TelegramCredentials? = null

        override suspend fun configure(credentials: TelegramCredentials): AppResult<Unit> {
            configureCalls++
            lastCredentials = credentials
            return AppResult.Success(Unit)
        }
    }

    private class FakeChannels(
        private val refreshResult: AppResult<List<DriveChannel>>
    ) : ChannelRepository by unused() {
        var createCalls = 0

        override suspend fun refresh(): AppResult<List<DriveChannel>> = refreshResult

        override suspend fun create(label: String): AppResult<DriveChannel> {
            createCalls++
            return AppResult.Failure(AppError.LastDriveRemaining)
        }
    }

    private object FakeCapabilities : PlatformCapabilities {
        override val supportsAutoBackup = false
        override val supportsBackupConditions = false
        override val supportsNotificationSettings = false
        override val detectsMeteredNetworks = false
        override val supportsBackgroundPlayback = false
        override val supportsStartWithComputer = false
        override val requiresPermissions = false
        override val supportsPullToRefresh = false
        override val supportsAppLock = false
        override val usesRemoteControl = false
        override val supportsScreenCaptureBlocking = false
        override val supportsDynamicColor = false
        override val usesPointerSelection = false
    }
}
