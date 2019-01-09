package com.lifesensegroup.carin.adapter

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.VideoTutorialNew
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.VideoPlayer
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.cell_tutorial_video_new.view.*
import org.jetbrains.anko.startActivity

class VideoTutorialsAdapterNew(val context: Context, val videoTutorialsList: List<VideoTutorialNew>) : RecyclerView.Adapter<VideoTutorialsAdapterNew.MyViewHolder>(){

    override fun getItemCount(): Int {
        return videoTutorialsList.count()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cell_tutorial_video_new, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val video = videoTutorialsList[position]

        holder.tvTitle.text = video.title
        holder.btnPlay.setOnClickListener {
            if(Utils.isConnectedToInternet()) {
                context.startActivity<VideoPlayer>("uri" to video.link)
            } else {
                Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
            }
        }
        Picasso.get().load(video.thumb).into(holder.imgThumb)
    }

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle = view.tvTitle
        val btnPlay = view.btnPlay
        val imgThumb = view.imgThumb
    }
}