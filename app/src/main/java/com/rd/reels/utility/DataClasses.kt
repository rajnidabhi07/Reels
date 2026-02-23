package com.rd.reels.utility

import com.google.gson.annotations.SerializedName

object DataClasses {
    data class VideoItem(
        val title: String,
        val videoURL: String
    )
}