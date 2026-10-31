package com.example.finincecontrol.ui

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.finincecontrol.ui.theme.KisanHisabTheme
import com.example.finincecontrol.ui.theme.LocalAppFontFamily
import com.example.finincecontrol.ui.theme.appFontFamily
import com.example.finincecontrol.util.LocaleHelper
import java.util.Locale

@Composable
fun LocaleAwareApp(
    viewModel: LocaleViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val languageTag by viewModel.selectedLanguage.collectAsState()
    val context = LocalContext.current
    val currentConfig = LocalConfiguration.current
    val locale = remember(languageTag) { Locale(languageTag) }

    remember(languageTag, context, currentConfig) {
        Locale.setDefault(locale)
        val config = Configuration(currentConfig).apply {
            setLocale(locale)
            setLayoutDirection(Locale.ENGLISH)
        }
        @Suppress("DEPRECATION")
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
        LocaleHelper.persistLanguage(context, languageTag)
        true
    }

    val activeFontFamily = appFontFamily(locale)

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalAppFontFamily provides activeFontFamily
    ) {
        KisanHisabTheme {
            key(languageTag) {
                content()
            }
        }
    }
}
