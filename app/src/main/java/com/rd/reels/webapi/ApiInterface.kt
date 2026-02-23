package com.rd.reels.webapi
import com.rd.reels.model.video.ResponseVideoList
import com.rd.reels.utility.DataClasses
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Url

interface ApiInterface {

    @GET("")
    fun getVideos(
        @Header("Authorization") apiKey: String,
        @Url url: String
    ): Call<ResponseVideoList>
}

