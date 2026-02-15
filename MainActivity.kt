package com.livestreamer.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.livestreamer.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val videoList = mutableListOf<VideoItem>()
    private lateinit var videoAdapter: VideoAdapter
    private var isStreaming = false
    
    private val pickVideos = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                addVideoToList(uri)
            }
            Toast.makeText(this, "${uris.size} व्हिडिओ जोडले", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        setupClickListeners()
        checkPermissions()
    }
    
    private fun setupRecyclerView() {
        videoAdapter = VideoAdapter(videoList) { position ->
            removeVideo(position)
        }
        binding.recyclerViewVideos.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = videoAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.btnSelectVideos.setOnClickListener {
            pickVideos.launch("video/*")
        }
        
        binding.btnStartStream.setOnClickListener {
            if (videoList.isEmpty()) {
                Toast.makeText(this, "कृपया व्हिडिओ निवडा", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val rtmpUrl = binding.etRtmpUrl.text.toString().trim()
            val streamKey = binding.etStreamKey.text.toString().trim()
            
            if (rtmpUrl.isEmpty() || streamKey.isEmpty()) {
                Toast.makeText(this, "कृपया RTMP URL आणि Stream Key भरा", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            startStreaming(rtmpUrl, streamKey)
        }
        
        binding.btnStopStream.setOnClickListener {
            stopStreaming()
        }
        
        binding.btnClearAll.setOnClickListener {
            clearAllVideos()
        }
    }
    
    private fun addVideoToList(uri: Uri) {
        // व्हिडिओ कॉपी करण्यासाठी progress दाखवा
        binding.tvStatus.text = "व्हिडिओ कॉपी होत आहे..."
        
        Thread {
            try {
                // व्हिडिओची माहिती मिळवा
                val cursor = contentResolver.query(uri, null, null, null, null)
                var displayName = "video_${System.currentTimeMillis()}.mp4"
                var duration = 0L
                
                cursor?.use {
                    if (it.moveToFirst()) {
                        displayName = it.getString(
                            it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                        )
                        duration = it.getLong(
                            it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                        )
                    }
                }
                
                // व्हिडिओ internal storage मध्ये कॉपी करा
                val videoDir = File(filesDir, "stored_videos")
                if (!videoDir.exists()) {
                    videoDir.mkdirs()
                }
                
                val destinationFile = File(videoDir, displayName)
                
                contentResolver.openInputStream(uri)?.use { input ->
                    destinationFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                
                val storedUri = Uri.fromFile(destinationFile)
                val fileSize = destinationFile.length() / (1024 * 1024) // MB मध्ये
                
                runOnUiThread {
                    videoList.add(VideoItem(storedUri, displayName, duration, fileSize))
                    videoAdapter.notifyItemInserted(videoList.size - 1)
                    updateVideoCount()
                    updateStorageInfo()
                    binding.tvStatus.text = "स्थिती: स्ट्रीमिंग बंद आहे"
                    Toast.makeText(
                        this,
                        "व्हिडिओ saved: ${displayName} (${fileSize}MB)",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    binding.tvStatus.text = "स्थिती: स्ट्रीमिंग बंद आहे"
                }
            }
        }.start()
    }
    
    private fun removeVideo(position: Int) {
        if (position < videoList.size) {
            val videoItem = videoList[position]
            
            // File delete करा
            try {
                val file = File(videoItem.uri.path ?: "")
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            videoList.removeAt(position)
            videoAdapter.notifyItemRemoved(position)
            updateVideoCount()
            updateStorageInfo()
        }
    }
    
    private fun clearAllVideos() {
        // Stored videos delete करा
        videoList.forEach { videoItem ->
            try {
                val file = File(videoItem.uri.path ?: "")
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        videoList.clear()
        videoAdapter.notifyDataSetChanged()
        updateVideoCount()
        updateStorageInfo()
        Toast.makeText(this, "सर्व व्हिडिओ डिलीट झाले", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateVideoCount() {
        binding.tvVideoCount.text = "एकूण व्हिडिओ: ${videoList.size}"
    }
    
    private fun updateStorageInfo() {
        val totalSize = videoList.sumOf { it.fileSize }
        binding.tvStorageInfo.text = "एकूण स्टोरेज: ${totalSize}MB"
    }
    
    private fun startStreaming(rtmpUrl: String, streamKey: String) {
        val fullUrl = "$rtmpUrl/$streamKey"
        
        val intent = Intent(this, StreamingService::class.java).apply {
            action = StreamingService.ACTION_START_STREAM
            putExtra(StreamingService.EXTRA_RTMP_URL, fullUrl)
            putParcelableArrayListExtra(
                StreamingService.EXTRA_VIDEO_LIST,
                ArrayList(videoList)
            )
        }
        
        ContextCompat.startForegroundService(this, intent)
        
        isStreaming = true
        updateUIForStreaming(true)
        Toast.makeText(this, "स्ट्रीमिंग सुरू झाले", Toast.LENGTH_SHORT).show()
    }
    
    private fun stopStreaming() {
        val intent = Intent(this, StreamingService::class.java).apply {
            action = StreamingService.ACTION_STOP_STREAM
        }
        startService(intent)
        
        isStreaming = false
        updateUIForStreaming(false)
        Toast.makeText(this, "स्ट्रीमिंग थांबले", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateUIForStreaming(streaming: Boolean) {
        binding.btnStartStream.isEnabled = !streaming
        binding.btnStopStream.isEnabled = streaming
        binding.btnSelectVideos.isEnabled = !streaming
        binding.btnClearAll.isEnabled = !streaming
        binding.etRtmpUrl.isEnabled = !streaming
        binding.etStreamKey.isEnabled = !streaming
        
        binding.tvStatus.text = if (streaming) {
            "स्थिती: लाइव्ह स्ट्रीमिंग चालू आहे 🔴"
        } else {
            "स्थिती: स्ट्रीमिंग बंद आहे"
        }
    }
    
    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_VIDEO
        )
        
        val permissionsToRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                REQUEST_PERMISSIONS
            )
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "परवानग्या मिळाल्या", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "परवानग्या आवश्यक आहेत", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    companion object {
        private const val REQUEST_PERMISSIONS = 100
    }
}
