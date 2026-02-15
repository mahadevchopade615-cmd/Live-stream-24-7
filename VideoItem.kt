package com.livestreamer.app

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class VideoItem(
    val uri: Uri,
    val name: String,
    val duration: Long,
    val fileSize: Long = 0 // MB मध्ये
) : Parcelable
