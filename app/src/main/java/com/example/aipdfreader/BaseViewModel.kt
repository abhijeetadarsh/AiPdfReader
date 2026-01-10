package com.example.aipdfreader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {
    
    protected fun launchCoroutine(
        errorHandler: CoroutineExceptionHandler? = null,
        block: suspend CoroutineScope.() -> Unit
    ) {
        val handler = errorHandler ?: CoroutineExceptionHandler { _, throwable ->
            handleError(throwable)
        }
        viewModelScope.launch(handler, block = block)
    }
    
    protected open fun handleError(throwable: Throwable) {
        // Override in subclasses to handle specific errors
    }
}
