package com.example.aipdfreader

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.viewbinding.ViewBinding

abstract class BaseActivity<VB : ViewBinding, VM : BaseViewModel> : AppCompatActivity() {
    
    protected lateinit var binding: VB
    protected lateinit var viewModel: VM
    
    protected abstract fun getViewBinding(): VB
    protected abstract fun getViewModelClass(): Class<VM>
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = getViewBinding()
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[getViewModelClass()]
        setupObservers()
        setupUI()
    }
    
    protected open fun setupObservers() {
        // Override in subclasses to observe ViewModel LiveData
    }
    
    protected open fun setupUI() {
        // Override in subclasses to set up UI components
    }
}
