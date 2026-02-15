# 24/7 YouTube Live Streamer App

## वैशिष्ट्ये (Features)

✅ Gallery मधील व्हिडिओ निवडा
✅ एकाधिक व्हिडिओ लिस्ट मध्ये जोडा
✅ YouTube वर 24/7 continuous live streaming
✅ Background मध्ये streaming चालू राहते
✅ व्हिडिओ automatically loop होतात
✅ Notification द्वारे status track करा

## आवश्यक गोष्टी (Requirements)

1. **Android Studio** (latest version)
2. **Android SDK** (API 24 किंवा त्याहून अधिक)
3. **YouTube Channel** with live streaming enabled
4. **Stream Key** YouTube मधून

## YouTube Stream Key कसा मिळवावा

1. YouTube Studio मध्ये जा (https://studio.youtube.com)
2. **Create** → **Go Live** वर क्लिक करा
3. **Streaming Software** निवडा
4. **Stream Key** आणि **RTMP URL** copy करा:
   - Server URL: `rtmp://a.rtmp.youtube.com/live2`
   - Stream Key: तुमची unique key

## App Setup

### 1. Project Open करा
```bash
# Android Studio मध्ये project open करा
File → Open → YouTubeLiveStreamer folder निवडा
```

### 2. Dependencies Sync करा
- Gradle sync automatically होईल
- किंवा: File → Sync Project with Gradle Files

### 3. App Build करा
- Build → Make Project
- किंवा Ctrl+F9 (Windows/Linux) / Cmd+F9 (Mac)

### 4. App Run करा
- Android device connect करा किंवा emulator start करा
- Run → Run 'app'
- किंवा Shift+F10

## App कसा वापरायचा

### Step 1: Video निवडा
1. **"व्हिडिओ निवडा"** बटन दाबा
2. Gallery मधून एक किंवा अनेक व्हिडिओ निवडा
3. निवडलेले व्हिडिओ लिस्ट मध्ये दिसतील

### Step 2: YouTube Settings भरा
1. **RTMP URL** भरा: `rtmp://a.rtmp.youtube.com/live2`
2. **Stream Key** भरा (YouTube मधून मिळवलेली)

### Step 3: Streaming सुरू करा
1. **"स्ट्रीम सुरू करा"** बटन दाबा
2. App background मध्ये streaming सुरू करेल
3. Notification मध्ये status दिसेल

### Step 4: Streaming थांबवा
- जेव्हा streaming थांबवायची असेल तेव्हा **"स्ट्रीम थांबवा"** दाबा

## महत्वाच्या सूचना

⚠️ **Internet Connection**: Strong WiFi किंवा 4G/5G आवश्यक
⚠️ **Battery**: Streaming साठी device charge वर ठेवा
⚠️ **Storage**: Gallery मध्ये पुरेसे व्हिडिओ असणे आवश्यक
⚠️ **Permissions**: App ला video access permission द्या

## Streaming Quality Settings

App automatically हे settings वापरते:
- **Video Bitrate**: 2500 kbps
- **Audio Bitrate**: 128 kbps
- **Video Codec**: H.264
- **Audio Codec**: AAC
- **Frame Rate**: Original video च्या frame rate

## Troubleshooting

### Problem: Stream connect होत नाही
- Stream Key चेक करा
- Internet connection चेक करा
- YouTube मध्ये live streaming enabled आहे का ते चेक करा

### Problem: Video play होत नाही
- Video format support आहे का चेक करा (MP4 recommended)
- File corruption नाही ना चेक करा

### Problem: App crash होते
- Permissions दिले आहेत का चेक करा
- Sufficient storage आहे का चेक करा

## Technical Details

### वापरलेली Technologies:
- **Kotlin** - Programming Language
- **FFmpeg Kit** - Video encoding & streaming
- **Material Design** - UI Components
- **Coroutines** - Background processing
- **RTMP Protocol** - Live streaming

### File Structure:
```
YouTubeLiveStreamer/
├── app/
│   ├── src/main/
│   │   ├── java/com/livestreamer/app/
│   │   │   ├── MainActivity.kt
│   │   │   ├── StreamingService.kt
│   │   │   ├── VideoItem.kt
│   │   │   └── VideoAdapter.kt
│   │   ├── res/
│   │   │   └── layout/
│   │   │       ├── activity_main.xml
│   │   │       └── item_video.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## Future Enhancements (भविष्यातील सुधारणा)

- [ ] Custom bitrate settings
- [ ] Schedule streaming
- [ ] Multiple platform support
- [ ] Cloud storage integration
- [ ] Analytics dashboard

## Support

समस्या असल्यास किंवा मदतीसाठी:
- GitHub Issues create करा
- Documentation वाचा
- Community support मिळवा

## License

This project is open source and available for personal and commercial use.

---

**Made with ❤️ for 24/7 Live Streamers**
