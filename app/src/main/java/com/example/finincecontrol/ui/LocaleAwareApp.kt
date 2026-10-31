package com.example.finincecontrol.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.finincecontrol.ui.theme.KisanHisabTheme
import com.example.finincecontrol.ui.theme.LocalAppFontFamily
import com.example.finincecontrol.ui.theme.appFontFamily
import java.util.Locale

@Composable
fun LocaleAwareApp(
    viewModel: LocaleViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val languageTag by viewModel.selectedLanguage.collectAsState()
    val locale = Locale(languageTag)

    val isRtl = languageTag == "ur"
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val activeFontFamily = appFontFamily(locale)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppFontFamily provides activeFontFamily
    ) {
        KisanHisabTheme {
            content()
        }
    }
}
