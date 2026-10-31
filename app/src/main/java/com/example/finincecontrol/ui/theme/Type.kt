package com.example.finincecontrol.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.finincecontrol.R
import java.util.Locale

val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val notoSansFontName = GoogleFont("Noto Sans")
val notoSansDevanagariFontName = GoogleFont("Noto Sans Devanagari")
val notoNastaliqUrduFontName = GoogleFont("Noto Nastaliq Urdu")

val NotoSansFontFamily = FontFamily(
    Font(googleFont = notoSansFontName, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = notoSansFontName, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = notoSansFontName, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val NotoSansDevanagariFontFamily = FontFamily(
    Font(googleFont = notoSansDevanagariFontName, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = notoSansDevanagariFontName, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = notoSansDevanagariFontName, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val NotoNastaliqUrduFontFamily = FontFamily(
    Font(googleFont = notoNastaliqUrduFontName, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = notoNastaliqUrduFontName, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val LocalAppFontFamily = staticCompositionLocalOf<FontFamily> {
    NotoSansFontFamily
}

fun appFontFamily(locale: Locale): FontFamily {
    return when (locale.language) {
        "ur" -> NotoNastaliqUrduFontFamily
        "ne", "hi" -> NotoSansDevanagariFontFamily
        else -> NotoSansFontFamily
    }
}

@Composable
fun getAppTypography(locale: Locale): Typography {
    val family = appFontFamily(locale)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    )
}
