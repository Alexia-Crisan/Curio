package com.example.curio.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

enum class AppLanguage(val tag: String) {
    RO("ro"),
    EN("en");

    companion object {
        fun fromTag(tag: String?): AppLanguage = if (tag == "en") EN else RO
    }
}

fun current(): AppLanguage = AppLanguage.fromTag(AppCompatDelegate.getApplicationLocales()[0]?.language)

fun apply(lang: AppLanguage) = AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang.tag))

fun ensureDefault() {
    if (AppCompatDelegate.getApplicationLocales().isEmpty) apply(AppLanguage.RO)
}
