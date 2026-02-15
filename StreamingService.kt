package com.livestreamer.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import kotlinx.coroutines.*
import java.io.File

class StreamingService : Service() {
    
    private var streamingJob: Job? = null
    private var currentVideoIndex = 0
    private var videoList = mutableListOf<VideoItem>()
    private var rtmpUrl = ""
    private var isStreaming = false
    private var currentSession: FFmpegSession? = null
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_STREAM -> {
                rtmpUrl = intent.getStringExtra(EXTRA_RTMP_URL) ?: ""
                videoList = intent.getParcelableArrayListExtra<VideoItem>(EXTRA_VIDEO_LIST)
                    ?.toMutableList() ?: mutableListOf()
                
                if (rtmpUrl.isNotEmpty() && videoList.isNotEmpty()) {
                    startForeground(NOTIFICATION_ID, createNotification("स्ट्रीमिंग सुरू होत आहे..."))
                    startStreamingLoop()
                }
            }
            ACTION_STOP_STREAM -> {
                stopStreamingLoop()
                stopForeground(true)
                stopSelf()
            }
        }
        
        return START_STICKY
    }
    
    private fun startStreamingLoop() {
        isStreaming = true
        currentVideoIndex = 0
        
        streamingJob = CoroutineScope(Dispatchers.IO).launch {
            while (isStreaming && videoList.isNotEmpty()) {
                val videoItem = videoList[currentVideoIndex]
                streamVideo(videoItem)
                
                // पुढच्या व्हिडिओवर जा
                currentVideoIndex = (currentVideoIndex + 1) % videoList.size
                
                // थोडा विलंब (1 सेकंद)
                delay(1000)
            }
        }
    }
    
    private suspend fun streamVideo(videoItem: VideoItem) {
        withContext(Dispatchers.Main) {
            updateNotification("स्ट्रीमिंग: ${videoItem.name}")
        }
        
        try {
            // Stored video path directly use करा
            val videoPath = videoItem.uri.path ?: return
            
            val file = File(videoPath)
            if (!file.exists()) {
                withContext(Dispatchers.Main) {
                    updateNotification("Error: व्हिडिओ फाईल सापडली नाही")
                }
                return
            }
            
            // FFmpeg कमांड तयार करा
            val command = buildFFmpegCommand(videoPath, rtmpUrl)
            
            // FFmpeg सेशन चालवा
            currentSession = FFmpegKit.execute(command)
            
            val returnCode = currentSession?.returnCode
            
            if (ReturnCode.isSuccess(returnCode)) {
                // व्हिडिओ यशस्वीरित्या stream झाला
            } else {
                // Error handling
                withContext(Dispatchers.Main) {
                    updateNotification("त्रुटी: व्हिडिओ stream करता आला नाही")
                }
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                updateNotification("Error: ${e.message}")
            }
        }
    }
    
    private fun buildFFmpegCommand(inputPath: String, rtmpUrl: String): String {
        return "-re -i \"$inputPath\" " +
                "-c:v libx264 -preset ultrafast -tune zerolatency " +
                "-b:v 2500k -maxrate 2500k -bufsize 5000k " +
                "-pix_fmt yuv420p -g 50 -c:a aac -b:a 128k -ar 44100 " +
                "-f flv \"$rtmpUrl\""
    }
    
    private fun stopStreamingLoop() {
        isStreaming = false
        currentSession?.cancel()
        streamingJob?.cancel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Live Streaming",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "24/7 Live Streaming Notification"
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(contentText: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("24/7 Live Stream")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
    
    private fun updateNotification(contentText: String) {
        val notification = createNotification(contentText)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        stopStreamingLoop()
    }
    
    companion object {
        const val ACTION_START_STREAM = "ACTION_START_STREAM"
        const val ACTION_STOP_STREAM = "ACTION_STOP_STREAM"
        const val EXTRA_RTMP_URL = "EXTRA_RTMP_URL"
        const val EXTRA_VIDEO_LIST = "EXTRA_VIDEO_LIST"
        
        private const val CHANNEL_ID = "live_streaming_channel"
        private const val NOTIFICATION_ID = 1
    }
}
