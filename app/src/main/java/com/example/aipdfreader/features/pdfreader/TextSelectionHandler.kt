package com.example.aipdfreader.features.pdfreader

import android.graphics.PointF
import android.graphics.RectF
import android.view.MotionEvent
import com.artifex.mupdf.viewer.MuPDFCore

data class SelectedText(
    val text: String,
    val pageNumber: Int,
    val bounds: RectF,
    val startPoint: PointF,
    val endPoint: PointF
)

class TextSelectionHandler(
    private val core: MuPDFCore,
    private val onTextSelected: (SelectedText) -> Unit
) {
    
    private var isSelecting = false
    private var startPoint: PointF? = null
    private var currentPage: Int = 0
    
    fun handleLongPress(event: MotionEvent, pageNumber: Int, viewToPageScale: Float): Boolean {
        isSelecting = true
        currentPage = pageNumber
        startPoint = PointF(event.x / viewToPageScale, event.y / viewToPageScale)
        return true
    }
    
    fun handleMove(event: MotionEvent, pageNumber: Int, viewToPageScale: Float) {
        if (!isSelecting || startPoint == null) return
        
        val endPoint = PointF(event.x / viewToPageScale, event.y / viewToPageScale)
        selectTextInRange(currentPage, startPoint!!, endPoint)
    }
    
    fun handleUp(event: MotionEvent, pageNumber: Int, viewToPageScale: Float) {
        if (!isSelecting) return
        
        val endPoint = PointF(event.x / viewToPageScale, event.y / viewToPageScale)
        if (startPoint != null) {
            selectTextInRange(currentPage, startPoint!!, endPoint)
        }
        
        isSelecting = false
        startPoint = null
    }
    
    private fun selectTextInRange(pageNumber: Int, start: PointF, end: PointF) {
        try {
            // Extract text using MuPDFCore's extractTextFromPage method
            val text = core.extractTextFromPage(
                pageNumber,
                minOf(start.x, end.x),
                minOf(start.y, end.y),
                maxOf(start.x, end.x),
                maxOf(start.y, end.y)
            )
            
            val bounds = RectF(
                minOf(start.x, end.x),
                minOf(start.y, end.y),
                maxOf(start.x, end.x),
                maxOf(start.y, end.y)
            )
            
            if (text.isNotEmpty()) {
                onTextSelected(SelectedText(text, pageNumber, bounds, start, end))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun cancelSelection() {
        isSelecting = false
        startPoint = null
    }
}