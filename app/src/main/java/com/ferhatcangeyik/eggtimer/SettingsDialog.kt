package com.ferhatcangeyik.eggtimer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors

@Composable
fun SettingsDialog(
    language: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
    strings: LocalizedStrings
) {
    val colors = LocalEggColors.current
    val uriHandler = LocalUriHandler.current
    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.settings, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = strings.languageLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.body,
                    modifier = Modifier.padding(bottom = 7.dp)
                )
                SegmentedChoice(
                    options = AppLanguage.entries,
                    selected = language,
                    onSelected = onLanguageSelected,
                    label = { it.label }
                )
                TextButton(
                    // Tarayıcısı olmayan bir cihazda çökmesin
                    onClick = { runCatching { uriHandler.openUri(privacyPolicyUrl) } },
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text(strings.privacyPolicy, fontSize = 16.sp)
                }
                Text(
                    text = "${strings.versionLabel} ${BuildConfig.VERSION_NAME}",
                    fontSize = 14.sp,
                    color = colors.muted,
                    modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}
