package com.livestreamer.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.livestreamer.app.databinding.ItemVideoBinding
import java.util.concurrent.TimeUnit

class VideoAdapter(
    private val videoList: List<VideoItem>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {
    
    inner class VideoViewHolder(private val binding: ItemVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(videoItem: VideoItem, position: Int) {
            binding.tvVideoName.text = videoItem.name
            binding.tvVideoDuration.text = formatDuration(videoItem.duration)
            binding.tvFileSize.text = "${videoItem.fileSize}MB"
            
            binding.btnDelete.setOnClickListener {
                onDeleteClick(position)
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VideoViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(videoList[position], position)
    }
    
    override fun getItemCount() = videoList.size
    
    private fun formatDuration(millis: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
        return String.format("%d:%02d", minutes, seconds)
    }
}
