package com.example.aipdfreader.features.home.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.aipdfreader.data.database.entities.PdfDocument
import com.example.aipdfreader.databinding.ItemPdfCardBinding
import com.example.aipdfreader.utils.formatDate
import com.example.aipdfreader.utils.formatFileSize

class PdfListAdapter(
    private val onItemClick: (PdfDocument) -> Unit
) : ListAdapter<PdfDocument, PdfListAdapter.PdfViewHolder>(PdfDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PdfViewHolder {
        val binding = ItemPdfCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PdfViewHolder(binding, onItemClick)
    }
    
    override fun onBindViewHolder(holder: PdfViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class PdfViewHolder(
        private val binding: ItemPdfCardBinding,
        private val onItemClick: (PdfDocument) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(document: PdfDocument) {
            binding.apply {
                textPdfName.text = document.name
                textPages.text = root.context.getString(
                    com.example.aipdfreader.R.string.pages,
                    document.totalPages
                )
                textFileSize.text = "• ${document.fileSize.formatFileSize()}"
                textLastOpened.text = root.context.getString(
                    com.example.aipdfreader.R.string.last_opened,
                    document.lastOpened.formatDate()
                )
                
                // TODO: Load thumbnail when implemented
                imageThumbnail.setImageResource(android.R.drawable.ic_menu_view)
                
                root.setOnClickListener {
                    onItemClick(document)
                }
            }
        }
    }
    
    private class PdfDiffCallback : DiffUtil.ItemCallback<PdfDocument>() {
        override fun areItemsTheSame(oldItem: PdfDocument, newItem: PdfDocument): Boolean {
            return oldItem.uri == newItem.uri
        }
        
        override fun areContentsTheSame(oldItem: PdfDocument, newItem: PdfDocument): Boolean {
            return oldItem == newItem
        }
    }
}
