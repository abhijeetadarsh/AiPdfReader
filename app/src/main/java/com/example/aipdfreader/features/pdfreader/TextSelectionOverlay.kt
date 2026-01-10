package com.example.aipdfreader.features.pdfreader

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import com.artifex.mupdf.viewer.MuPDFCore

class TextSelectionOverlay(
    context: Context,
    private val mupdfCore: MuPDFCore?,
    private val getCurrentPage: () -> Int,
    private val getPageScale: () -> Float
) : View(context) {
    
    private val selectionPaint = Paint().apply {
        color = 0x3300FF00 // Semi-transparent green
        style = Paint.Style.FILL
    }
    
    private var selectionStart: PointF? = null
    private var selectionEnd: PointF? = null
    private var isSelecting = false
    private var onTextSelected: ((String, RectF, Int) -> Unit)? = null
    
    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onLongPress(e: MotionEvent) {
            startSelection(e.x, e.y)
        }
        
        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            if (isSelecting) {
                updateSelection(e2.x, e2.y)
                return true
            }
            return false
        }
    })
    
    fun setOnTextSelectedListener(listener: (String, RectF, Int) -> Unit) {
        onTextSelected = listener
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled = gestureDetector.onTouchEvent(event)
        
        when (event.action) {
            MotionEvent.ACTION_UP -> {
                if (isSelecting) {
                    finishSelection()
                }
            }
        }
        return handled || isSelecting
    }
    
    private fun startSelection(x: Float, y: Float) {
        isSelecting = true
        selectionStart = PointF(x, y)
        selectionEnd = PointF(x, y)
        invalidate()
    }
    
    private fun updateSelection(x: Float, y: Float) {
        selectionEnd = PointF(x, y)
        invalidate()
    }
    
    private fun finishSelection() {
        if (selectionStart != null && selectionEnd != null && mupdfCore != null) {
            val rect = RectF(
                minOf(selectionStart!!.x, selectionEnd!!.x),
                minOf(selectionStart!!.y, selectionEnd!!.y),
                maxOf(selectionStart!!.x, selectionEnd!!.x),
                maxOf(selectionStart!!.y, selectionEnd!!.y)
            )
            
            // Convert view coordinates to page coordinates
            val scale = getPageScale()
            val pageNumber = getCurrentPage()
            val pageX0 = rect.left / scale
            val pageY0 = rect.top / scale
            val pageX1 = rect.right / scale
            val pageY1 = rect.bottom / scale
            
            // Extract text from selection area using MuPDF
            // Note: Text extraction may need refinement based on actual MuPDF API
            val selectedText = mupdfCore.extractTextFromPage(pageNumber, pageX0, pageY0, pageX1, pageY1)
            
            if (selectedText.isNotEmpty()) {
                onTextSelected?.invoke(selectedText.trim(), rect, pageNumber)
            } else {
                // If text extraction fails, still show menu with placeholder
                // User can manually type or we can improve extraction later
                onTextSelected?.invoke("", rect, pageNumber)
            }
        }
        
        clearSelection()
    }
    
    fun clearSelection() {
        isSelecting = false
        selectionStart = null
        selectionEnd = null
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (selectionStart != null && selectionEnd != null) {
            val rect = RectF(
                minOf(selectionStart!!.x, selectionEnd!!.x),
                minOf(selectionStart!!.y, selectionEnd!!.y),
                maxOf(selectionStart!!.x, selectionEnd!!.x),
                maxOf(selectionStart!!.y, selectionEnd!!.y)
            )
            canvas.drawRect(rect, selectionPaint)
        }
    }
}
