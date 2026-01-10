package com.example.aipdfreader.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        Constants.PREFS_NAME,
        Context.MODE_PRIVATE
    )
    
    var defaultViewMode: String
        get() = prefs.getString(Constants.PREF_DEFAULT_VIEW_MODE, Constants.VIEW_MODE_CONTINUOUS) ?: Constants.VIEW_MODE_CONTINUOUS
        set(value) = prefs.edit { putString(Constants.PREF_DEFAULT_VIEW_MODE, value) }
    
    var theme: String
        get() = prefs.getString(Constants.PREF_THEME, "auto") ?: "auto"
        set(value) = prefs.edit { putString(Constants.PREF_THEME, value) }
    
    var defaultHighlightColor: Int
        get() = prefs.getInt(Constants.PREF_DEFAULT_HIGHLIGHT_COLOR, Constants.HIGHLIGHT_COLOR_YELLOW)
        set(value) = prefs.edit { putInt(Constants.PREF_DEFAULT_HIGHLIGHT_COLOR, value) }
    
    var keepScreenOn: Boolean
        get() = prefs.getBoolean(Constants.PREF_KEEP_SCREEN_ON, false)
        set(value) = prefs.edit { putBoolean(Constants.PREF_KEEP_SCREEN_ON, value) }
    
    var anthropicApiKey: String?
        get() = prefs.getString(Constants.PREF_ANTHROPIC_API_KEY, null)
        set(value) = prefs.edit { 
            if (value != null) {
                putString(Constants.PREF_ANTHROPIC_API_KEY, value)
            } else {
                remove(Constants.PREF_ANTHROPIC_API_KEY)
            }
        }
}
