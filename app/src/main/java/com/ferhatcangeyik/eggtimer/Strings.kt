package com.ferhatcangeyik.eggtimer

import android.content.Context
import java.util.Locale

private const val PREF_SELECTED_LANGUAGE = "selected_language"

enum class AppLanguage(val label: String) {
    TURKISH("Türkçe"),
    ENGLISH("English")
}

/** Seçili dil; kullanıcı henüz seçmediyse telefonun dili. */
fun storedLanguage(context: Context): AppLanguage {
    val saved = eggTimerPreferences(context).getString(PREF_SELECTED_LANGUAGE, null)
    return AppLanguage.entries.firstOrNull { it.name == saved }
        ?: if (Locale.getDefault().language == "tr") AppLanguage.TURKISH else AppLanguage.ENGLISH
}

fun storeLanguage(context: Context, language: AppLanguage) {
    eggTimerPreferences(context).edit()
        .putString(PREF_SELECTED_LANGUAGE, language.name)
        .apply()
}

data class LocalizedStrings(
    val appTitle: String,
    val settings: String,
    val languageLabel: String,
    val privacyPolicy: String,
    val versionLabel: String,
    val close: String,
    val minutes: (Int) -> String,
    val methodQuestion: String,
    val sizeQuestion: String,
    val startTempQuestion: String,
    val startHintBoiling: String,
    val startHintCold: String,
    val start: String,
    val pause: String,
    val resume: String,
    val paused: String,
    val readyAt: (String) -> String,
    val cancel: String,
    val cancelQuestion: String,
    val keepGoing: String,
    val readyTitle: String,
    val iceBathTip: String,
    val silence: String,
    val newEgg: String,
    val test: String,
    val finishedAt: (String) -> String,
    val alarmChannelName: String,
    val finishedChannelName: String,
    val notificationsOff: String,
    val openSettings: String
)

fun localizedStrings(language: AppLanguage): LocalizedStrings = when (language) {
    AppLanguage.TURKISH -> LocalizedStrings(
        appTitle = "Yumurta Zamanlayıcısı",
        settings = "Ayarlar",
        languageLabel = "Dil",
        privacyPolicy = "Gizlilik politikası",
        versionLabel = "Sürüm",
        close = "Kapat",
        minutes = { "$it dk" },
        methodQuestion = "Yumurtayı hangi suya koyuyorsun?",
        sizeQuestion = "Yumurtanın boyu",
        startTempQuestion = "Yumurta nerede duruyordu?",
        startHintBoiling = "Yumurtayı kaynayan suya koyunca başlat.",
        startHintCold = "Yumurta soğuk sudayken, ocağı yakınca başlat.",
        start = "Başlat",
        pause = "Duraklat",
        resume = "Devam et",
        paused = "Duraklatıldı",
        readyAt = { "Hazır olacağı saat: $it" },
        cancel = "İptal et",
        cancelQuestion = "Zamanlayıcı iptal edilsin mi?",
        keepGoing = "Vazgeç",
        readyTitle = "Yumurta hazır!",
        iceBathTip = "Pişmeye devam etmesin diye hemen soğuk suya al.",
        silence = "Sustur",
        newEgg = "Yeni yumurta",
        test = "Test (15 sn)",
        finishedAt = { "Hazır olduğu saat: $it" },
        alarmChannelName = "Yumurta alarmı",
        finishedChannelName = "Biten zamanlayıcı",
        notificationsOff = "Bildirimler kapalı. Uygulamadan çıkarsan alarm çalmaz.",
        openSettings = "Bildirimleri aç"
    )

    AppLanguage.ENGLISH -> LocalizedStrings(
        appTitle = "Egg Timer",
        settings = "Settings",
        languageLabel = "Language",
        privacyPolicy = "Privacy policy",
        versionLabel = "Version",
        close = "Close",
        minutes = { "$it min" },
        methodQuestion = "Which water does the egg go into?",
        sizeQuestion = "Egg size",
        startTempQuestion = "Where was the egg kept?",
        startHintBoiling = "Start when the egg goes into the boiling water.",
        startHintCold = "With the egg in cold water, start when you turn on the heat.",
        start = "Start",
        pause = "Pause",
        resume = "Resume",
        paused = "Paused",
        readyAt = { "Ready at $it" },
        cancel = "Cancel",
        cancelQuestion = "Cancel the timer?",
        keepGoing = "Keep going",
        readyTitle = "Egg is ready!",
        iceBathTip = "Move it to cold water now so it stops cooking.",
        silence = "Silence",
        newEgg = "New egg",
        test = "Test (15 s)",
        finishedAt = { "Ready since $it" },
        alarmChannelName = "Egg alarm",
        finishedChannelName = "Finished timer",
        notificationsOff = "Notifications are off. The alarm won't ring if you leave the app.",
        openSettings = "Turn on notifications"
    )
}
