package com.rd.reels

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rd.reels.databinding.ActivityMainBinding
import com.rd.reels.model.video.ResponseVideoList
import com.rd.reels.model.video.Videos
import com.rd.reels.utility.DataClasses
import com.rd.reels.utility.ServerUtility
import com.rd.reels.webapi.ApiClient
import com.rd.source.adapter.AdapterVideo
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AdapterVideo
    lateinit var dialog: Dialog

    private var arrayListData = ArrayList<Videos>()
    val context = this

    val apiKey = "t2UbiqFvzqoZJkMMoilsC87Bcs55WPuxfj7YRLCrmmeYOcrVEslac1Vq"
    var page = 1
    val dataPerPage = 7
    var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dialog = Dialog(context)

        init()
    }

    fun init() {
        adapter = AdapterVideo(arrayListData, context)
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        getData()

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val firstVisible = layoutManager.findFirstVisibleItemPosition()
                val lastVisible = layoutManager.findLastVisibleItemPosition()

                if (firstVisible == RecyclerView.NO_POSITION) return

                var playPosition = firstVisible

                // 🔥 Prefer fully visible item if exists
                val fullyVisible = layoutManager.findFirstCompletelyVisibleItemPosition()
                if (fullyVisible != RecyclerView.NO_POSITION) {
                    playPosition = fullyVisible
                }

                adapter.pauseAll()
                adapter.play(playPosition)

                // 📌 Pagination trigger at bottom
                val visibleCount = layoutManager.childCount
                val totalCount = layoutManager.itemCount

                if (!isLoading && (firstVisible + visibleCount >= totalCount - 1)) {
                    getData()
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)

                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val pos = layoutManager.findFirstCompletelyVisibleItemPosition()
                    if (pos != RecyclerView.NO_POSITION) {
                        adapter.pauseAll()
                        adapter.play(pos)
                    }
                }
            }
        })
    }

//    fun getData() {
//        if (isLoading) return
//        isLoading = true  // for pagination
//
//        ServerUtility.showProgress(dialog)
//        try {
//            ApiClient.getClient(context)
//                .getVideos(
//                    apiKey,
//                    ApiClient.BASE_URL + "popular?page=" + page + "&per_page=" + dataPerPage
//                )
//                .enqueue(object :
//                    Callback<ResponseVideoList> {
//                    override fun onResponse(
//                        call: Call<ResponseVideoList>,
//                        response: Response<ResponseVideoList>
//                    ) {
//                        Log.e("RAW", response.errorBody()?.string() ?: response.body().toString())
//
//                        ServerUtility.hideProgress(dialog)
//                        isLoading = false
//                        try {
//                            if (response.body() != null) {
//                                val newData = response.body()!!
//                                page = newData.page ?: (0) + 1
//                                arrayListData.addAll(newData.videos)
//                                adapter.notifyDataSetChanged()
//                                Log.e("PAGINATION", "Loaded size = ${arrayListData.size}")
//                            }
//                        } catch (e: Exception) {
//                            e.printStackTrace()
//                        }
//                    }
//
//                    override fun onFailure(
//                        call: Call<ResponseVideoList>,
//                        t: Throwable
//                    ) {
//                        ServerUtility.hideProgress(dialog)
//                        Log.e("TAG", "onFailure: " + t.printStackTrace())
//                        t.printStackTrace()
//                    }
//                })
//        } catch (e: Exception) {
//            ServerUtility.hideProgress(dialog)
//            e.printStackTrace()
//        }
//    }

    fun getData() {
        if (isLoading) return
        isLoading = true

        ServerUtility.showProgress(dialog)

        try {
            ApiClient.getClient(context)
                .getVideos(
                    apiKey,
                    ApiClient.BASE_URL + "popular?page=" + page + "&per_page=" + dataPerPage
                )
                .enqueue(object : Callback<ResponseVideoList> {

                    override fun onResponse(
                        call: Call<ResponseVideoList>,
                        response: Response<ResponseVideoList>
                    ) {
                        ServerUtility.hideProgress(dialog)
                        isLoading = false

                        if (response.isSuccessful && response.body() != null) {
                            val newData = response.body()!!
                            val startPosition = arrayListData.size
                            page = (newData.page ?: 0) + 1
                            arrayListData.addAll(newData.videos)

                            adapter.notifyItemRangeInserted(
                                startPosition,
                                newData.videos.size
                            )

                            Log.e("PAGINATION", "Loaded size = ${arrayListData.size}")
                        }
                    }

                    override fun onFailure(
                        call: Call<ResponseVideoList>,
                        t: Throwable
                    ) {
                        ServerUtility.hideProgress(dialog)
                        isLoading = false
                        t.printStackTrace()
                    }
                })

        } catch (e: Exception) {
            ServerUtility.hideProgress(dialog)
            isLoading = false
            e.printStackTrace()
        }
    }
}