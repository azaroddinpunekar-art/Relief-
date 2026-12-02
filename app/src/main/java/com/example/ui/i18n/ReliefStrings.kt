package com.example.ui.i18n

import com.example.data.preferences.AppLanguage

fun tr(en: String, hi: String, language: AppLanguage): String =
    if (language == AppLanguage.HINDI) hi else en
