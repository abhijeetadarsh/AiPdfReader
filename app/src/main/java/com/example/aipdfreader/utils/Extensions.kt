package com.example.aipdfreader.utils

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.fragment.app.Fragment

/**
 * Extension functions for common operations
 */

fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Fragment.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    requireContext().showToast(message, duration)
}

fun Uri.getFileName(context: Context): String {
    var result = ""
    if (scheme == "content") {
        context.contentResolver.query(this, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    result = cursor.getString(nameIndex)
                }
            }
        }
    }
    if (result.isEmpty()) {
        result = path?.let {
            val cut = it.lastIndexOf('/')
            if (cut != -1) {
                it.substring(cut + 1)
            } else {
                it
            }
        } ?: "Unknown"
    }
    return result
}

fun Long.formatFileSize(): String {
    val kb = this / 1024
    val mb = kb / 1024
    val gb = mb / 1024
    
    return when {
        gb > 0 -> String.format("%.2f GB", gb.toFloat())
        mb > 0 -> String.format("%.2f MB", mb.toFloat())
        kb > 0 -> String.format("%.2f KB", kb.toFloat())
        else -> "$this B"
    }
}

fun Long.formatDate(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    
    return when {
        days > 0 -> "$days day${if (days > 1) "s" else ""} ago"
        hours > 0 -> "$hours hour${if (hours > 1) "s" else ""} ago"
        minutes > 0 -> "$minutes minute${if (minutes > 1) "s" else ""} ago"
        else -> "Just now"
    }
}

fun Uri.hasReadPermission(context: Context): Boolean {
    return try {
        context.contentResolver.openFileDescriptor(this, "r")?.use { true } ?: false
    } catch (e: SecurityException) {
        false
    } catch (e: Exception) {
        false
    }
}
