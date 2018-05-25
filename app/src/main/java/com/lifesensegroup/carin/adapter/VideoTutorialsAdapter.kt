package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.TutorialVideo
import com.lifesensegroup.carin.view.VideoPlayer
import kotlinx.android.synthetic.main.cell_tutorial_video.view.*

class VideoTutorialsAdapter(val context: Context, val videoList: List<TutorialVideo>) : RecyclerView.Adapter<VideoTutorialsAdapter.ViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cell_tutorial_video, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return videoList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val video = videoList[position]

        holder.tvTitle.text = video.title
        holder.btnPlay.setOnClickListener {
            val i = Intent(context.applicationContext, VideoPlayer::class.java)
            i.putExtra("uri", video.link)
            context.startActivity(i)
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle = view.tvTitle
        val btnPlay = view.btnPlay
    }

}