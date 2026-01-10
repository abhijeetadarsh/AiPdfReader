package com.example.aipdfreader // <--- MAKE SURE THIS MATCHES YOUR PACKAGE

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.artifex.mupdf.viewer.DocumentActivity // <--- This comes from the module

class MainActivity : AppCompatActivity() {

    // 1. Create the File Picker Launcher
    private val openPdfLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                launchPdfViewer(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Simple UI: Just a button in the center
        // (You can use XML layout if you prefer, but this is faster for testing)
        val button = Button(this).apply {
            text = "Select PDF to Read"
            setOnClickListener {
                openFilePicker()
            }
        }
        setContentView(button)
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf" // Only show PDFs
        }
        openPdfLauncher.launch(intent)
    }

    private fun launchPdfViewer(uri: Uri) {
        // 2. Launch the MuPDF Activity
        val intent = Intent(this, DocumentActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = uri
            // These flags grant read permission to the viewer activity
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(intent)
    }
}
