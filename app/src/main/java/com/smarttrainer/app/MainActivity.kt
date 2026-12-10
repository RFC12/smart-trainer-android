package com.smarttrainer.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smarttrainer.app.data.repo.AppRepository
import com.smarttrainer.app.data.repo.Settings
import com.smarttrainer.app.platform.VoiceCoach
import com.smarttrainer.app.ui.AppRoot
import com.smarttrainer.app.ui.screens.LockScreen
import com.smarttrainer.app.ui.theme.LocalReduceMotion
import com.smarttrainer.app.ui.theme.SmartTrainerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject lateinit var repo: AppRepository
    @Inject lateinit var voice: VoiceCoach

    private var unlocked by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        unlocked = savedInstanceState?.getBoolean("unlocked") ?: false
        voice.ensureInit()
        setContent {
            val settings by repo.settings.collectAsStateWithLifecycle(initialValue = null)
            val active by repo.activeWorkout.collectAsStateWithLifecycle(initialValue = null)
            val s = settings
            LaunchedEffect(s, active) {
                val keep = s?.keepScreenOn == true && active != null
                if (keep) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                if (s != null) { voice.enabled = s.voiceEnabled; voice.rate = s.voiceRate; voice.volume = s.voiceVolume }
            }
            SmartTrainerTheme(dark = s?.darkTheme ?: true) {
                CompositionLocalProvider(LocalReduceMotion provides (s?.reduceMotion ?: false)) {
                    if (s == null) return@CompositionLocalProvider
                    if (s.biometricLock && !unlocked) LockScreen(onUnlock = ::authenticate)
                    else AppRoot(s)
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("unlocked", unlocked)
    }

    fun authenticate() {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (BiometricManager.from(this).canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            unlocked = true; return
        }
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { unlocked = true }
        })
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(R.string.app_name))
                .setSubtitle(getString(R.string.lock_subtitle))
                .setAllowedAuthenticators(authenticators)
                .build()
        )
    }

    override fun onDestroy() {
        if (isFinishing) voice.shutdown()
        super.onDestroy()
    }
}
