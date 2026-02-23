package com.rd.reels.webapi;

import android.content.Context
import android.util.Log
import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    const val BASE_URL = "https://api.pexels.com/v1/videos/"

    private var retrofit_1: Retrofit? = null

    fun getClient(context: Context): ApiInterface {
        val interceptor = HttpLoggingInterceptor()
        interceptor.level = HttpLoggingInterceptor.Level.BODY
        val gson = GsonBuilder()
            .setLenient()
            .create()
        val interceptor2 = Interceptor { chain ->
            val request = chain.request()
            val response = chain.proceed(request)

            if (response.code == 401) {
                Log.e("IF" + "responseCode", "401 Error")
            } else {
                Log.e("ELSE" + "responseCode", "200")
            }
            response
        }
        val client =
            OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(interceptor)
                .addInterceptor(interceptor2).build()
        if (retrofit_1 == null) {
            retrofit_1 = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(ToStringConverterFactory())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
        }
        return retrofit_1!!.create(ApiInterface::class.java)
    }

}