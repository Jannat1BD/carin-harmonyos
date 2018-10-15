package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.VideoTutorial
import com.lifesensegroup.carin.view.VideoPlayer
import kotlinx.android.synthetic.main.cell_tutorial_video.view.*

class VideoTutorialsAdapter(val context: Context, val videoTutorialsList: List<VideoTutorial>) : RecyclerView.Adapter<VideoTutorialsAdapter.MyViewHolder>(){

    override fun getItemCount(): Int {
        return videoTutorialsList.count()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cell_tutorial_video, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val video = videoTutorialsList[position]

        holder.tvTitle.text = video.title
        holder.btnPlay.setOnClickListener {
            val cm = App.context().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val netInfo = cm.activeNetworkInfo
            if(netInfo != null && netInfo.isConnected) {
                val i = Intent(context.applicationContext, VideoPlayer::class.java)
                i.putExtra("uri", video.link)
                context.startActivity(i)
            } else {
                Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
            }
        }
    }

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle = view.tvTitle
        val btnPlay = view.btnPlay
    }
}