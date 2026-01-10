package com.example.aipdfreader.utils

object Constants {
    const val DATABASE_NAME = "aipdfreader_database"
    const val PREFS_NAME = "aipdfreader_prefs"
    
    // Highlight colors
    const val HIGHLIGHT_COLOR_YELLOW = 0xFFFFEB3B.toInt()
    const val HIGHLIGHT_COLOR_GREEN = 0xFF4CAF50.toInt()
    const val HIGHLIGHT_COLOR_BLUE = 0xFF2196F3.toInt()
    const val HIGHLIGHT_COLOR_PINK = 0xFFE91E63.toInt()
    const val HIGHLIGHT_COLOR_ORANGE = 0xFFFF9800.toInt()
    const val HIGHLIGHT_COLOR_PURPLE = 0xFF9C27B0.toInt()
    
    val HIGHLIGHT_COLORS = listOf(
        HIGHLIGHT_COLOR_YELLOW,
        HIGHLIGHT_COLOR_GREEN,
        HIGHLIGHT_COLOR_BLUE,
        HIGHLIGHT_COLOR_PINK,
        HIGHLIGHT_COLOR_ORANGE,
        HIGHLIGHT_COLOR_PURPLE
    )
    
    // Preferences keys
    const val PREF_DEFAULT_VIEW_MODE = "default_view_mode"
    const val PREF_THEME = "theme"
    const val PREF_DEFAULT_HIGHLIGHT_COLOR = "default_highlight_color"
    const val PREF_KEEP_SCREEN_ON = "keep_screen_on"
    const val PREF_ANTHROPIC_API_KEY = "anthropic_api_key"
    
    // View modes
    const val VIEW_MODE_SINGLE = "single"
    const val VIEW_MODE_CONTINUOUS = "continuous"
    const val VIEW_MODE_FACING = "facing"
}
