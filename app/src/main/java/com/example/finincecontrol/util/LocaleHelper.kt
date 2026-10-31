package com.example.finincecontrol.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {
    private const val PREFS_NAME = "app_locale_prefs"
    private const val KEY_LANG = "selected_language"

    fun getPersistedLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANG, "ne") ?: "ne"
    }

    fun persistLanguage(context: Context, languageTag: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANG, languageTag).apply()
    }

    fun applyLanguageContext(context: Context): Context {
        val tag = getPersistedLanguage(context)
        val locale = Locale(tag)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(Locale.ENGLISH)
        }
        return context.createConfigurationContext(config)
    }

    fun setLocale(context: Context, languageTag: String) {
        persistLanguage(context, languageTag)
    }

    fun getCurrentLanguageTag(context: Context): String {
        return getPersistedLanguage(context)
    }
}
