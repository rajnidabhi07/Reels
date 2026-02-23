package com.rd.reels.model.video

import com.google.gson.annotations.SerializedName


data class ResponseVideoList (

  @SerializedName("page"          ) var page         : Int?              = null,
  @SerializedName("per_page"      ) var perPage      : Int?              = null,
  @SerializedName("videos"        ) var videos       : ArrayList<Videos> = arrayListOf(),
  @SerializedName("total_results" ) var totalResults : Int?              = null,
  @SerializedName("next_page"     ) var nextPage     : String?           = null,
  @SerializedName("url"           ) var url          : String?           = null

)