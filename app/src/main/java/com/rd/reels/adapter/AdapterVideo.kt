package com.rd.source.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.rd.reels.MainActivity
import com.rd.reels.databinding.CellVideoBinding
import com.rd.reels.model.video.Videos
import com.rd.reels.utility.DataClasses

class AdapterVideo (var items: ArrayList<Videos>, var context: MainActivity):
        RecyclerView.Adapter<AdapterVideo.ViewHolder>() {
    private val players = mutableMapOf<Int, ExoPlayer>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(context)
        val binding = CellVideoBinding.inflate(inflater, parent, false)

        return ViewHolder(binding)
    }

    inner class ViewHolder(val binding: CellVideoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        val player = ExoPlayer.Builder(context).build()
        holder.binding.playerView.player = player

        val sdVideo = item.videoFiles.firstOrNull { it.quality == "sd" }
        val videoUrl = sdVideo?.link ?: item.videoFiles.first().link
        val mediaItem = MediaItem.fromUri(videoUrl.toString())

        player.setMediaItem(mediaItem)
        player.prepare()

        players[position] = player
    }

    fun play(position: Int) {
        if (position < 0 || position >= itemCount) return
        players[position]?.playWhenReady = true
    }

    fun pauseAll() {
        players.values.forEach {
            it.playWhenReady = false
        }
    }

    override fun onViewRecycled(holder: ViewHolder) {
        val pos = holder.bindingAdapterPosition
        if (pos != RecyclerView.NO_POSITION) {
            players[pos]?.release()
            players.remove(pos)
        }
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int {
        return items.size
    }
}