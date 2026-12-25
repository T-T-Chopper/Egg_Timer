package com.ferhatcangeyik.eggtimer

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.ferhatcangeyik.eggtimer.ui.theme.EggTimerTheme
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors

class MainActivity : ComponentActivity() {

    private lateinit var timer: TimerController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            // Tam ekranda da ana ekrana dönmek için tek kaydırma yeter
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
            hide(WindowInsetsCompat.Type.systemBars())
        }

        timer = TimerController(this)
        if (savedInstanceState == null) silenceFrom(intent)

        setContent {
            EggTimerTheme {
                EggTimerApp(timer)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        silenceFrom(intent)
    }

    override fun onStart() {
        super.onStart()
        EggAlarm.appVisible = true
        EggAlarm.clearNotification(this)
        timer.refresh()
    }

    override fun onStop() {
        super.onStop()
        // Ekran döndürülürken activity hemen yeniden açılır, uygulama aslında
        // bırakılmamıştır.
        if (isChangingConfigurations) return
        EggAlarm.appVisible = false
        // Alarm çalarken uygulamadan çıkıldıysa sesi bildirim devralır
        timer.session?.let { session ->
            if (session.phase(System.currentTimeMillis()) == TimerPhase.RINGING) {
                EggAlarm.showRinging(this, session)
            }
        }
    }

    /** Çalan bildirime dokunmak alarmı görmüş olmak demektir. */
    private fun silenceFrom(intent: Intent) {
        val endAt = intent.getLongExtra(EXTRA_SILENCE_END_AT, 0L)
        timer.refresh()
        if (endAt != 0L && endAt == timer.session?.endAt) timer.silence()
    }
}

private enum class Screen { INTRO, SETUP, TIMER }

@Composable
fun EggTimerApp(timer: TimerController) {
    val context = LocalContext.current
    val colors = LocalEggColors.current
    var language by remember { mutableStateOf(storedLanguage(context)) }
    val strings = localizedStrings(language)

    var choice by rememberSaveable(stateSaver = CookingChoiceSaver) {
        mutableStateOf(timer.lastChoice)
    }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    // Bekleyen bir zamanlayıcı varken ya da animasyonlar telefonda kapalıyken oynamaz
    var showIntro by rememberSaveable {
        mutableStateOf(timer.session == null && context.animationsEnabled())
    }

    // İzin sonradan ayarlardan da değişebileceği için her dönüşte yeniden okunur
    var notificationsOff by remember { mutableStateOf(!context.notificationsEnabled()) }
    LifecycleStartEffect(Unit) {
        notificationsOff = !context.notificationsEnabled()
        onStopOrDispose { }
    }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { notificationsOff = !context.notificationsEnabled() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val screen = when {
            timer.session != null -> Screen.TIMER
            showIntro -> Screen.INTRO
            else -> Screen.SETUP
        }
        Crossfade(targetState = screen, label = "screen") { current ->
            // Crossfade kapanan ekranı bir an daha çizer; o sırada oturum silinmiş olabilir
            val lastSession = remember { mutableStateOf(timer.session) }
            timer.session?.let { lastSession.value = it }
            val session = lastSession.value

            if (current == Screen.INTRO) {
                IntroScreen(
                    onFinished = { showIntro = false },
                    strings = strings
                )
            } else if (current == Screen.TIMER && session != null) {
                val now = rememberSessionClock(session)
                TimerEffects(session.phase(now), active = timer.session != null)
                TimerScreen(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    session = session,
                    now = now,
                    onPause = timer::pause,
                    onResume = timer::resume,
                    onSilence = timer::silence,
                    onClear = timer::clear,
                    notificationsOff = notificationsOff,
                    onOpenNotificationSettings = context::openNotificationSettings,
                    strings = strings,
                    language = language
                )
            } else if (current == Screen.SETUP) {
                SetupScreen(
                    choice = choice,
                    onChoiceChange = { choice = it },
                    onStart = { totalSeconds ->
                        timer.start(choice, totalSeconds)
                        if (notificationsOff && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onOpenSettings = { showSettings = true },
                    strings = strings,
                    language = language
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            language = language,
            onLanguageSelected = {
                language = it
                storeLanguage(context, it)
            },
            onDismiss = { showSettings = false },
            strings = strings
        )
    }
}

/** Zamanlayıcı ekrandayken: ekranı açık tutar ve süre dolunca alarmı çalar. */
@Composable
private fun TimerEffects(phase: TimerPhase, active: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val isRinging = active && phase == TimerPhase.RINGING
    val keepScreenOn = active && (isRinging || phase == TimerPhase.RUNNING)

    DisposableEffect(keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(isRinging) {
        if (isRinging) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { ringAlarm(context) }
        }
    }
}

/** Kullanıcı telefonun animasyonlarını kapattıysa (erişilebilirlik ayarı) false. */
private fun Context.animationsEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

private fun Context.notificationsEnabled(): Boolean =
    NotificationManagerCompat.from(this).areNotificationsEnabled()

private fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        // Android 8 öncesi aynı ekranı bu eski anahtarlarla açar
        .putExtra("app_package", packageName)
        .putExtra("app_uid", applicationInfo.uid)
    startActivity(intent)
}
